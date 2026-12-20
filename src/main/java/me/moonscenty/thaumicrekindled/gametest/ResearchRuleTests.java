package me.moonscenty.thaumicrekindled.gametest;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.NoteGeneration;
import me.moonscenty.thaumicrekindled.research.NoteRequests;
import me.moonscenty.thaumicrekindled.research.ResearchCategory;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import me.moonscenty.thaumicrekindled.research.ResearchNote;
import me.moonscenty.thaumicrekindled.research.ResearchPurchase;
import me.moonscenty.thaumicrekindled.research.StartingResearch;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class ResearchRuleTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static ServerPlayer reader(GameTestHelper helper, String... known) {
        ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "reader" + helper.getLevel().random.nextInt(100000)));
        PlayerKnowledge knowledge = PlayerKnowledge.of(player);
        for (String id : known) {
            knowledge = knowledge.withResearch(id.contains(":") ? ResourceLocation.parse(id) : ThaumicRekindled.id(id));
        }
        player.setData(ModAttachments.KNOWLEDGE, knowledge);
        return player;
    }

    private static Registry<ResearchEntry> entries(GameTestHelper helper) {
        return helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
    }

    private static boolean knows(ServerPlayer player, String id) {
        return PlayerKnowledge.of(player).hasResearch(ThaumicRekindled.id(id));
    }

    @GameTest(template = TEMPLATE)
    public static void secondaryResearchIsBoughtWithPoints(GameTestHelper helper) {
        ResearchEntry jar = entries(helper).get(ThaumicRekindled.id("jar_void"));
        helper.assertTrue(jar.secondary(), "the void jar is secondary research");

        ServerPlayer poor = reader(helper, "jar_label");
        helper.assertFalse(ResearchPurchase.buy(poor, ThaumicRekindled.id("jar_void")), "no points are not enough");
        helper.assertFalse(knows(poor, "jar_void"), "so nothing is learned");

        ServerPlayer rich = reader(helper, "jar_label");
        PlayerKnowledge stocked = PlayerKnowledge.of(rich);
        for (var aspect : jar.requirements().sortedByName()) {
            stocked = stocked.withPoints(aspect, jar.requirements().get(aspect) + 2);
        }
        rich.setData(me.moonscenty.thaumicrekindled.player.ModAttachments.KNOWLEDGE, stocked);
        helper.assertTrue(ResearchPurchase.buy(rich, ThaumicRekindled.id("jar_void")), "enough points are");
        helper.assertTrue(knows(rich, "jar_void"), "and it is learned");
        for (var aspect : jar.requirements().sortedByName()) {
            helper.assertValueEqual(PlayerKnowledge.of(rich).points(aspect), 2, "for what it asks");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void secondaryResearchTakesNoNote(GameTestHelper helper) {
        ServerPlayer player = reader(helper, "jar_label");
        PlayerKnowledge knowledge = PlayerKnowledge.of(player);
        for (var aspect : entries(helper).get(ThaumicRekindled.id("jar_void")).requirements().sortedByName()) {
            knowledge = knowledge.withAspects(me.moonscenty.thaumicrekindled.aspect.AspectList.of(aspect, 1));
        }
        helper.assertFalse(NoteRequests.isReady(knowledge, ThaumicRekindled.id("jar_void"),
                entries(helper).get(ThaumicRekindled.id("jar_void"))), "no note for what is bought");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theOriginalsStartingResearchIsKnownAtOnce(GameTestHelper helper) {
        PlayerKnowledge start = StartingResearch.fold(PlayerKnowledge.of(reader(helper)), entries(helper));
        for (String id : new String[] {"crucible", "warp", "arcane_stone", "basic_thaumaturgy"}) {
            helper.assertTrue(start.hasResearch(ThaumicRekindled.id(id)), id + " should be known from the start");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aNewPlayerHoldsFifteenToNineteenOfEachPrimal(GameTestHelper helper) {
        PlayerKnowledge start = StartingResearch.firstPoints(PlayerKnowledge.fresh(),
                net.minecraft.util.RandomSource.create(7L));
        for (var primal : me.moonscenty.thaumicrekindled.registry.ModAspects.primals()) {
            int held = start.points(primal);
            helper.assertTrue(held >= 15 && held <= 19, primal.getRegisteredName() + " holds " + held);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theEldritchTabOpensLater(GameTestHelper helper) {
        Registry<ResearchCategory> tabs = helper.getLevel().registryAccess().registryOrThrow(ModResearch.CATEGORY_KEY);
        PlayerKnowledge fresh = PlayerKnowledge.of(reader(helper));
        helper.assertFalse(tabs.get(ModResearch.ELDRITCH).isOpenTo(fresh), "the eldritch is closed at first");
        helper.assertTrue(tabs.get(ModResearch.ALCHEMY).isOpenTo(fresh), "alchemy is not");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theSimplestNotesAreNeverTorn(GameTestHelper helper) {
        ResearchEntry amber = entries(helper).get(ThaumicRekindled.id("focus_fire"));
        helper.assertValueEqual(amber.complexity(), 1, "the fire focus is the simplest kind");
        Set<Integer> sizes = new HashSet<>();
        RandomSource random = RandomSource.create(1L);
        for (int i = 0; i < 20; i++) {
            sizes.add(NoteGeneration.draw(ThaumicRekindled.id("focus_fire"), amber, random).cells().size());
        }
        helper.assertValueEqual(sizes.size(), 1, "every board should be whole");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aSolvedNoteNeedsItsParentsKnown(GameTestHelper helper) {
        ServerPlayer player = reader(helper);
        ItemStack note = new ItemStack(ModItems.RESEARCH_NOTES.get());
        note.set(ModDataComponents.RESEARCH_NOTE.get(),
                new ResearchNote(ThaumicRekindled.id("jar_void"), java.util.List.of(), true, 0));
        player.setItemInHand(InteractionHand.MAIN_HAND, note);
        note.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertFalse(knows(player, "jar_void"), "without the jar label it cannot be understood");
        helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "and the note is kept");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theAltarIsDrawn(GameTestHelper helper) {
        ResearchEntry infusion = entries(helper).get(ThaumicRekindled.id("infusion"));
        var built = infusion.pages().stream().filter(page -> page instanceof me.moonscenty.thaumicrekindled.research.ResearchPage.Construct)
                .map(page -> (me.moonscenty.thaumicrekindled.research.ResearchPage.Construct) page).toList();
        helper.assertValueEqual(built.size(), 1, "one altar is drawn");
        helper.assertValueEqual(built.get(0).blocks().size(), 27, "three blocks a side");
        PlayerKnowledge fresh = PlayerKnowledge.of(reader(helper));
        helper.assertValueEqual(infusion.pagesFor(fresh::hasResearch).stream()
                .filter(page -> page instanceof me.moonscenty.thaumicrekindled.research.ResearchPage.Construct).count(), 1L,
                "shown to anybody who reads the entry");
        helper.succeed();
    }
}
