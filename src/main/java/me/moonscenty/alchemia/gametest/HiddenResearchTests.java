package me.moonscenty.alchemia.gametest;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.player.ModAttachments;
import me.moonscenty.alchemia.player.PlayerKnowledge;
import me.moonscenty.alchemia.research.ModResearch;
import me.moonscenty.alchemia.research.NoteRequests;
import me.moonscenty.alchemia.research.ResearchEntry;
import me.moonscenty.alchemia.research.ScanTarget;
import me.moonscenty.alchemia.research.Scanning;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Alchemia.MODID)
@PrefixGameTestTemplate(false)
public class HiddenResearchTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void hiddenResearchWaitsToBeFound(GameTestHelper helper) {
        ResourceLocation id = Alchemia.id("bone_bow");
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
        player.setData(ModAttachments.KNOWLEDGE, PlayerKnowledge.fresh());
        ResourceLocation found = ResearchEntry.found(Alchemia.id("bone_bow"));
        ScanTarget bone = new ScanTarget.OfItem(new ItemStack(Items.BONE));
        for (int scan = 0; scan < 10 && Scanning.hasAnythingToTeach(player, bone); scan++) {
            Scanning.scan(player, bone);
        }
        helper.assertTrue(PlayerKnowledge.of(player).hasResearch(found), "the bone leads to the bow");
        helper.assertFalse(Scanning.hasAnythingToTeach(player, bone), "and in the end there is nothing more in it");
        helper.succeed();
    }
}
