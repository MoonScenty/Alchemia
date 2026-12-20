package me.moonscenty.thaumicrekindled.gametest;

import java.util.HashSet;
import java.util.Set;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.block.ResearchTableBlock;
import me.moonscenty.thaumicrekindled.block.entity.ResearchTableBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.NoteRequests;
import me.moonscenty.thaumicrekindled.research.ResearchCategory;
import me.moonscenty.thaumicrekindled.research.ResearchCompletion;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import me.moonscenty.thaumicrekindled.research.ScanTarget;
import me.moonscenty.thaumicrekindled.research.StartingResearch;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class ResearchTests {
    private static final String TEMPLATE = "empty_32x40x32";
    // handed out by rites, warp and the portal rather than studied
    private static final Set<String> GIVEN = Set.of("crimson", "eldritch_minor", "eldritch_major", "enter_outer");

    @GameTest(template = TEMPLATE)
    public static void thePackLoadsEveryBranchOfStudy(GameTestHelper helper) {
        Registry<ResearchCategory> categories = helper.getLevel().registryAccess().registryOrThrow(ModResearch.CATEGORY_KEY);
        helper.assertTrue(categories.size() == 6, "there should be six branches of study, loaded " + categories.size());
        helper.assertTrue(categories.containsKey(ModResearch.THAUMATURGY.location()), "thaumaturgy should be among them");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void somethingStartsUnlocked(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        long open = entries.stream().filter(ResearchEntry::autoUnlock).count();
        helper.assertTrue(open > 0, "no entry starts unlocked, so the book would open on nothing readable");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void startingResearchIsHandedOutOnceOnly(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        PlayerKnowledge fresh = PlayerKnowledge.fresh();
        helper.assertTrue(fresh.completedResearch().isEmpty(), "a new reader should have finished nothing");

        PlayerKnowledge once = StartingResearch.fold(fresh, entries);
        long expected = entries.stream().filter(ResearchEntry::autoUnlock).count();
        helper.assertTrue(once.completedResearch().size() == expected,
                "expected " + expected + " entries handed over, got " + once.completedResearch().size());

        PlayerKnowledge twice = StartingResearch.fold(once, entries);
        helper.assertTrue(twice == once, "a second login should change nothing, so the same knowledge comes back");
        helper.assertTrue(once.pool().equals(fresh.pool()),
                "handing over research must not touch which aspects are known");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void forgettingOneHalfKeepsTheOther(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        PlayerKnowledge full = StartingResearch.fold(PlayerKnowledge.fresh(), entries)
                .withAspects(AspectList.of(ModAspects.METAL, 1));

        PlayerKnowledge noResearch = full.withoutResearch();
        helper.assertTrue(noResearch.completedResearch().isEmpty(), "the research should be gone");
        helper.assertTrue(noResearch.knows(ModAspects.METAL), "the aspects should have stayed");

        PlayerKnowledge noAspects = full.withoutAspects();
        helper.assertTrue(!noAspects.knows(ModAspects.METAL), "the learned aspect should be gone");
        helper.assertTrue(noAspects.completedResearch().equals(full.completedResearch()), "the research should have stayed");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void everyEntryPointsSomewhereReal(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        Registry<ResearchCategory> categories = helper.getLevel().registryAccess().registryOrThrow(ModResearch.CATEGORY_KEY);
        helper.assertTrue(entries.size() > 0, "no research was loaded at all");

        for (ResourceLocation id : entries.keySet()) {
            ResearchEntry entry = entries.get(id);
            helper.assertTrue(categories.containsKey(entry.category().location()),
                    id + " belongs to a branch that does not exist: " + entry.category().location());
            for (ResourceLocation parent : entry.parents()) {
                helper.assertTrue(entries.containsKey(parent), id + " lists a parent that does not exist: " + parent);
                helper.assertTrue(!parent.equals(id), id + " is its own parent");
            }
        }
        ThaumicRekindled.LOGGER.info("{} research entries loaded across {} branches", entries.size(), categories.size());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void somethingIsReachableFromTheStart(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        PlayerKnowledge fresh = PlayerKnowledge.fresh();

        boolean anyOpen = entries.entrySet().stream()
                .anyMatch(entry -> entry.getValue().isAvailableTo(fresh));
        helper.assertTrue(anyOpen, "a brand new player should have at least one entry open to them");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void scanningReadsWhatAThingIsMadeOf(GameTestHelper helper) {
        ScanTarget iron = new ScanTarget.OfItem(new ItemStack(Items.IRON_INGOT));
        AspectList aspects = iron.aspects();
        helper.assertTrue(aspects.get(ModAspects.METAL) == 4, "an iron ingot should read as metallum 4, read " + aspects);

        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        ScanTarget ore = new ScanTarget.OfBlock(helper.getLevel(), pos, ModBlocks.AMBER_ORE.get().defaultBlockState());
        helper.assertTrue(ore.aspects().get(ModAspects.TRAP) > 0, "amber ore should read as vinculum, read " + ore.aspects());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void blocksWithNoItemStillReadAsSomething(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(BlockPos.ZERO);
        ScanTarget cap = new ScanTarget.OfBlock(helper.getLevel(), pos, ModBlocks.ELDRITCH_CAP.get().defaultBlockState());
        helper.assertValueEqual(cap.aspects().get(ModAspects.VOID), 4, "a capstone reads as vacuos 4");
        ScanTarget portal = new ScanTarget.OfBlock(helper.getLevel(), pos,
                ModBlocks.ELDRITCH_PORTAL.get().defaultBlockState());
        helper.assertValueEqual(portal.aspects().get(ModAspects.TRAVEL), 8, "the portal reads as iter 8");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theDeskShowsWhatIsLeftOnIt(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.RESEARCH_TABLE.get());
        ResearchTableBlockEntity table = (ResearchTableBlockEntity) helper.getBlockEntity(pos);

        helper.assertTrue(!helper.getBlockState(pos).getValue(ResearchTableBlock.HAS_TOOLS), "a bare desk shows nothing");

        table.put(ResearchTableBlockEntity.SLOT_TOOLS, new ItemStack(ModItems.SCRIBING_TOOLS.get()));
        helper.assertTrue(helper.getBlockState(pos).getValue(ResearchTableBlock.HAS_TOOLS), "the inkwell should have appeared");
        helper.assertTrue(!helper.getBlockState(pos).getValue(ResearchTableBlock.HAS_NOTES), "but not the note");

        table.put(ResearchTableBlockEntity.SLOT_NOTES, new ItemStack(ModItems.RESEARCH_NOTES.get()));
        helper.assertTrue(helper.getBlockState(pos).getValue(ResearchTableBlock.HAS_NOTES), "the note should have appeared too");

        table.put(ResearchTableBlockEntity.SLOT_TOOLS, ItemStack.EMPTY);
        helper.assertTrue(!helper.getBlockState(pos).getValue(ResearchTableBlock.HAS_TOOLS), "taking the tools back clears the inkwell");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theDeskIsFussyAboutWhatGoesOnIt(GameTestHelper helper) {
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos, ModBlocks.RESEARCH_TABLE.get());
        ResearchTableBlockEntity table = (ResearchTableBlockEntity) helper.getBlockEntity(pos);

        helper.assertTrue(table.accepts(ResearchTableBlockEntity.SLOT_TOOLS, new ItemStack(ModItems.SCRIBING_TOOLS.get())),
                "scribing tools belong in the tool slot");
        helper.assertTrue(!table.accepts(ResearchTableBlockEntity.SLOT_TOOLS, new ItemStack(Items.DIAMOND)),
                "a diamond does not");
        helper.assertTrue(!table.accepts(ResearchTableBlockEntity.SLOT_NOTES, new ItemStack(ModItems.SCRIBING_TOOLS.get())),
                "and the tools do not go in the note slot either");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void inkRunsOutEventually(GameTestHelper helper) {
        BlockPos pos = new BlockPos(6, 1, 6);
        helper.setBlock(pos, ModBlocks.RESEARCH_TABLE.get());
        ResearchTableBlockEntity table = (ResearchTableBlockEntity) helper.getBlockEntity(pos);

        helper.assertTrue(!table.useInk(), "an empty desk has no ink to spend");

        ItemStack tools = new ItemStack(ModItems.SCRIBING_TOOLS.get());
        int capacity = tools.getMaxDamage();
        table.put(ResearchTableBlockEntity.SLOT_TOOLS, tools);

        for (int used = 1; used <= capacity; used++) {
            helper.assertTrue(table.useInk(), "the ink gave out early, after " + used);
        }
        helper.assertValueEqual(capacity, 100, "a hundred points of ink");
        helper.assertTrue(!table.useInk(), "and not one more");
        helper.assertTrue(table.get(ResearchTableBlockEntity.SLOT_TOOLS).is(ModItems.SCRIBING_TOOLS.get()),
                "the dry tools stay where they are, to be refilled");
        helper.assertTrue(helper.getBlockState(pos).getValue(ResearchTableBlock.HAS_TOOLS), "and so does the inkwell");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void someParentsAreKnownWithoutALine(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        ResearchEntry manipulation = entries.get(ThaumicRekindled.id("focal_manipulation"));
        PlayerKnowledge fire = PlayerKnowledge.fresh().withResearch(ThaumicRekindled.id("focus_fire"))
                .withResearch(ThaumicRekindled.id("vis_power"));
        helper.assertFalse(manipulation.isAvailableTo(fire), "infusion is wanted too");
        helper.assertTrue(manipulation.isAvailableTo(fire.withResearch(ThaumicRekindled.id("infusion"))), "and then it opens");
        helper.assertTrue(manipulation.parents().equals(java.util.List.of(ThaumicRekindled.id("vis_power"))),
                "with a line drawn only from vis power");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void everyEntryCanBeEarned(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        Set<ResourceLocation> earned = new HashSet<>();
        for (ResourceLocation id : entries.keySet()) {
            ResearchEntry entry = entries.get(id);
            if (entry.autoUnlock() || GIVEN.contains(id.getPath())) {
                earned.add(id);
            }
        }

        boolean grew = true;
        while (grew) {
            grew = false;
            for (ResourceLocation id : entries.keySet()) {
                ResearchEntry entry = entries.get(id);
                if (!earned.contains(id) && (!entry.requirements().isEmpty() || entry.secondary())
                        && waitsOnly(entry, earned)) {
                    grew |= earned.add(id);
                }
                if (earned.contains(id)) {
                    grew |= earned.addAll(entry.siblings());
                }
            }
        }

        Set<ResourceLocation> stranded = new HashSet<>(entries.keySet());
        stranded.removeAll(earned);
        helper.assertTrue(stranded.isEmpty(), "no way to ever finish " + stranded);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aSiblingIsReadyTheMomentItsKinIsLearned(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        for (ResourceLocation id : entries.keySet()) {
            ResearchEntry entry = entries.get(id);
            Set<ResourceLocation> known = new HashSet<>(entry.parents());
            known.addAll(entry.hiddenParents());
            known.add(id);
            for (ResourceLocation sibling : entry.siblings()) {
                helper.assertTrue(entries.containsKey(sibling), id + " lists a sibling that does not exist: " + sibling);
                helper.assertTrue(waitsOnly(entries.get(sibling), known), sibling + " waits on more than " + id);
            }
        }
        helper.succeed();
    }

    private static boolean waitsOnly(ResearchEntry entry, Set<ResourceLocation> known) {
        return known.containsAll(entry.parents()) && known.containsAll(entry.hiddenParents());
    }

    @GameTest(template = TEMPLATE)
    public static void thePrimalCharmIsKnownFromTheStart(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        helper.assertTrue(StartingResearch.fold(PlayerKnowledge.fresh(), entries).hasResearch(ThaumicRekindled.id("basic_artiface")),
                "the root of artifice comes free");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theJarsFollowDistillation(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (String parent : new String[] {"nitor", "alumentum"}) {
            player.setData(ModAttachments.KNOWLEDGE, PlayerKnowledge.of(player).withResearch(ThaumicRekindled.id(parent)));
        }
        helper.assertTrue(ResearchCompletion.complete(player, ThaumicRekindled.id("distil_essentia")), "learnt");
        helper.assertTrue(PlayerKnowledge.of(player).hasResearch(ThaumicRekindled.id("jar_label")), "the jars come with it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void readingTheBookPaysSiblingsStillOwed(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setData(ModAttachments.KNOWLEDGE, PlayerKnowledge.of(player).withResearch(ThaumicRekindled.id("distil_essentia")));

        ModItems.THAUMONOMICON.get().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(PlayerKnowledge.of(player).hasResearch(ThaumicRekindled.id("jar_label")),
                "an old reader still gets the jars");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anEntryWithNothingToStudyTakesNoNote(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        ResourceLocation jars = ThaumicRekindled.id("jar_label");
        PlayerKnowledge knowledge = PlayerKnowledge.fresh().withResearch(ThaumicRekindled.id("distil_essentia"));
        helper.assertTrue(entries.get(jars).isAvailableTo(knowledge), "its parents are known");
        helper.assertFalse(NoteRequests.isReady(knowledge, jars, entries.get(jars)), "but no note can be drawn");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theBoreFollowsExcavationAndInfusion(GameTestHelper helper) {
        Registry<ResearchEntry> entries = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        helper.assertValueEqual(entries.get(ThaumicRekindled.id("arcane_bore")).parents(),
                java.util.List.of(ThaumicRekindled.id("focus_excavation"), ThaumicRekindled.id("infusion")), "the original's parents");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void everyArcaneRecipeWantsResearch(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager().getRecipes();
        for (var holder : recipes) {
            if (holder.value() instanceof me.moonscenty.thaumicrekindled.crafting.ArcaneShapedRecipe
                    || holder.value() instanceof me.moonscenty.thaumicrekindled.crafting.ArcaneShapelessRecipe) {
                var research = ((me.moonscenty.thaumicrekindled.crafting.ArcaneRecipe) holder.value()).research();
                helper.assertTrue(research.isPresent(), holder.id() + " can be made without any research");
            }
        }
        helper.succeed();
    }
}
