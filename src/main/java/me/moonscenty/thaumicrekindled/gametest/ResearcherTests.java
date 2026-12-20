package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;
import java.util.Optional;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.menu.ResearchTableMenu;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.research.HexGrid;
import me.moonscenty.thaumicrekindled.research.ResearchNote;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class ResearcherTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final int TRIES = 400;
    private static final int PLENTY = 1000;
    private static final HexGrid.Hex WRITTEN = HexGrid.CENTRE;

    private static ResearchNote note(boolean written) {
        return new ResearchNote(ResourceLocation.parse("thaumicrekindled:test"),
                List.of(ResearchNote.Cell.pinned(new HexGrid.Hex(-1, 0), ModAspects.EARTH),
                        written ? new ResearchNote.Cell(WRITTEN, Optional.of(ModAspects.AIR), false)
                                : ResearchNote.Cell.blank(WRITTEN),
                        ResearchNote.Cell.pinned(new HexGrid.Hex(1, 0), ModAspects.EARTH)),
                false, 0);
    }

    private static ResearchTableMenu table(Player player, ResearchNote note) {
        SimpleContainer desk = new SimpleContainer(2);
        desk.setItem(ResearchTableMenu.SLOT_TOOLS, new ItemStack(ModItems.SCRIBING_TOOLS.get()));
        ItemStack sheet = new ItemStack(ModItems.RESEARCH_NOTES.get());
        if (note != null) {
            sheet.set(ModDataComponents.RESEARCH_NOTE.get(), note);
        }
        desk.setItem(ResearchTableMenu.SLOT_NOTES, sheet);
        return new ResearchTableMenu(0, player.getInventory(), desk, ContainerLevelAccess.NULL, BlockPos.ZERO);
    }

    private static Player researcher(GameTestHelper helper, ResourceLocation... research) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        PlayerKnowledge knowledge = PlayerKnowledge.of(player).withPoints(ModAspects.AIR, PLENTY);
        for (ResourceLocation done : research) {
            knowledge = knowledge.withResearch(done);
        }
        player.setData(ModAttachments.KNOWLEDGE, knowledge);
        return player;
    }

    private static int air(Player player) {
        return PlayerKnowledge.of(player).points(ModAspects.AIR);
    }

    private static int givenBack(Player player) {
        int before = air(player);
        for (int tried = 0; tried < TRIES; tried++) {
            table(player, note(true)).place(player, WRITTEN, Optional.empty());
        }
        return air(player) - before;
    }

    private static int free(Player player) {
        int before = air(player);
        for (int tried = 0; tried < TRIES; tried++) {
            table(player, note(false)).place(player, WRITTEN, Optional.of(ModAspects.AIR));
        }
        return TRIES - (before - air(player));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void rubbingOutGivesBackForAResearcher(GameTestHelper helper) {
        helper.assertValueEqual(givenBack(researcher(helper)), 0, "nothing comes back to a novice");
        int expert = givenBack(researcher(helper, ResearchTableMenu.RESEARCHER_1));
        helper.assertTrue(expert > TRIES / 8 && expert < TRIES * 3 / 8, "a quarter or so to an expert: " + expert);
        int master = givenBack(researcher(helper, ResearchTableMenu.RESEARCHER_1, ResearchTableMenu.RESEARCHER_2));
        helper.assertTrue(master > TRIES * 3 / 8 && master < TRIES * 3 / 4, "a half or more to a master: " + master);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void aMasterSometimesWritesForFree(GameTestHelper helper) {
        helper.assertValueEqual(free(researcher(helper, ResearchTableMenu.RESEARCHER_1)), 0,
                "an expert pays every time");
        int master = free(researcher(helper, ResearchTableMenu.RESEARCHER_1, ResearchTableMenu.RESEARCHER_2));
        helper.assertTrue(master > TRIES / 40 && master < TRIES * 3 / 20, "a tenth or so to a master: " + master);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void writingNeedsAPoint(GameTestHelper helper) {
        Player broke = researcher(helper);
        broke.setData(ModAttachments.KNOWLEDGE, PlayerKnowledge.of(broke).withPoints(ModAspects.AIR, -PLENTY));
        ResearchTableMenu table = table(broke, note(false));
        table.place(broke, WRITTEN, Optional.of(ModAspects.AIR));
        helper.assertTrue(table.note().cellAt(WRITTEN).orElseThrow().isEmpty(), "with no points nothing is written");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void mixingSpendsBothParts(GameTestHelper helper) {
        Player player = researcher(helper);
        player.setData(ModAttachments.KNOWLEDGE, PlayerKnowledge.of(player).withPoints(ModAspects.WATER, 1));
        ResearchTableMenu table = table(player, null);
        table.mix(player, ModAspects.AIR, ModAspects.WATER);
        PlayerKnowledge known = PlayerKnowledge.of(player);
        helper.assertValueEqual(known.points(ModAspects.AIR), PLENTY - 1, "one air for the mix");
        helper.assertValueEqual(known.points(ModAspects.WATER), 0, "one water for the mix");
        helper.assertTrue(known.knows(ModAspects.WEATHER), "the mix should be discovered");
        helper.assertValueEqual(known.points(ModAspects.WEATHER), 3, "a new aspect comes with a little extra");

        table.mix(player, ModAspects.AIR, ModAspects.WATER);
        helper.assertValueEqual(PlayerKnowledge.of(player).points(ModAspects.AIR), PLENTY - 1,
                "with no water left nothing is mixed");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPairThatMakesNothingIsStillSpent(GameTestHelper helper) {
        Player player = researcher(helper);
        ResearchTableMenu table = table(player, null);
        table.mix(player, ModAspects.AIR, ModAspects.AIR);
        helper.assertValueEqual(PlayerKnowledge.of(player).points(ModAspects.AIR), PLENTY - 2,
                "both halves of a failed mix are used up");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aFragmentGivesEveryPrimal(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack fragment = new ItemStack(ModItems.KNOWLEDGE_FRAGMENT.get());
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, fragment);
        fragment.use(helper.getLevel(), player, net.minecraft.world.InteractionHand.MAIN_HAND);
        for (var primal : ModAspects.primals()) {
            int points = PlayerKnowledge.of(player).points(primal);
            helper.assertTrue(points >= 1 && points <= 2, "one or two of " + primal.value().tag() + ": " + points);
        }
        helper.assertTrue(player.getMainHandItem().isEmpty(), "for the fragment");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aSolvedNoteCanBeCopied(GameTestHelper helper) {
        var entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        ResourceLocation id = ThaumicRekindled.id("research_dupe");
        var entry = entries.get(id);
        Player player = researcher(helper, ResearchTableMenu.RESEARCH_DUPE);
        PlayerKnowledge rich = PlayerKnowledge.of(player);
        for (var aspect : entry.requirements().sortedByName()) {
            rich = rich.withPoints(aspect, entry.requirements().get(aspect) + 1);
        }
        player.setData(ModAttachments.KNOWLEDGE, rich);
        player.getInventory().add(new ItemStack(Items.PAPER, 2));
        player.getInventory().add(new ItemStack(Items.INK_SAC, 2));

        ResearchTableMenu table = table(player, new ResearchNote(id, List.of(), true, 0));
        table.copy(player);
        helper.assertValueEqual(notesHeld(player), 1, "one copy made");
        helper.assertValueEqual(table.noteStack().getCount(), 1, "the original stays on the table");
        helper.assertValueEqual(table.note().copies(), 1, "and counted");
        for (var aspect : entry.requirements().sortedByName()) {
            helper.assertValueEqual(PlayerKnowledge.of(player).points(aspect), 1, "paid in full");
        }
        table.copy(player);
        helper.assertValueEqual(notesHeld(player), 1, "the second copy costs more than is left");
        helper.succeed();
    }

    private static int notesHeld(Player player) {
        int held = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(me.moonscenty.thaumicrekindled.registry.ModItems.RESEARCH_NOTES.get())) {
                held += stack.getCount();
            }
        }
        return held;
    }
}
