package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.NoteRequests;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import me.moonscenty.thaumicrekindled.research.ScanTarget;
import me.moonscenty.thaumicrekindled.research.Scanning;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class HiddenResearchTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void hiddenResearchWaitsToBeFound(GameTestHelper helper) {
        ResourceLocation id = ThaumicRekindled.id("bone_bow");
        ResearchEntry bow = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY).get(id);
        helper.assertTrue(bow != null && bow.flags().hidden(), "the bone bow is hidden");

        PlayerKnowledge knowledge = PlayerKnowledge.fresh();
        for (var aspect : bow.requirements().sortedByName()) {
            knowledge = knowledge.withAspect(aspect);
        }
        helper.assertFalse(bow.isShownTo(knowledge, id), "not in the book until found");
        helper.assertFalse(NoteRequests.isReady(knowledge, id, bow), "and not to be taken up");
        knowledge = knowledge.withResearch(ResearchEntry.found(id));
        helper.assertTrue(bow.isShownTo(knowledge, id), "in the book once found");
        helper.assertTrue(NoteRequests.isReady(knowledge, id, bow), "and ready to be taken up");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void scanningABoneFindsTheBow(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ScanTarget bone = new ScanTarget.OfItem(new ItemStack(Items.BONE));
        player.setData(ModAttachments.KNOWLEDGE, PlayerKnowledge.fresh());
        Scanning.scan(player, bone);
        helper.assertTrue(Scanning.hasAnythingToTeach(player, bone),
                "an aspect whose parts are unknown cannot be made sense of yet");

        PlayerKnowledge learned = PlayerKnowledge.fresh();
        for (var aspect : ModAspects.REGISTRY.holders().toList()) {
            learned = learned.withAspect(aspect);
        }
        player.setData(ModAttachments.KNOWLEDGE, learned);
        var waiting = me.moonscenty.thaumicrekindled.research.Clues.waitingOn(player, bone, bone.aspects());
        helper.assertTrue(waiting.contains(ThaumicRekindled.id("bone_bow")), "the bone points to the bow");
        helper.assertFalse(Scanning.scan(player, bone).isEmpty(), "a reader who knows the parts learns from it");
        PlayerKnowledge after = PlayerKnowledge.of(player);
        helper.assertValueEqual(waiting.stream().filter(id -> after.hasResearch(ResearchEntry.found(id))).count(), 1L,
                "and one of what it points to is found");
        helper.assertFalse(Scanning.hasAnythingToTeach(player, bone), "and a thing is only read once");
        helper.assertTrue(Scanning.scan(player, bone).isEmpty(), "so a second look teaches nothing");
        helper.succeed();
    }
}
