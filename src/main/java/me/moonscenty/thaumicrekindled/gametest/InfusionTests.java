package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.entity.ArcanePedestalBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.InfusionMatrixBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.crafting.InfusionInput;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.registries.DeferredBlock;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class InfusionTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos MATRIX = new BlockPos(8, 6, 8);

    private static ArcanePedestalBlockEntity stand(GameTestHelper helper, BlockPos at, ItemStack holding) {
        helper.setBlock(at, ModBlocks.ARCANE_PEDESTAL.get());
        ArcanePedestalBlockEntity stand =
                (ArcanePedestalBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
        stand.hold(holding);
        return stand;
    }

    private static void jar(GameTestHelper helper, BlockPos at, Holder<me.moonscenty.thaumicrekindled.aspect.Aspect> aspect,
            int amount) {
        helper.setBlock(at, ModBlocks.JAR.get());
        JarBlockEntity jar = (JarBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
        for (int one = 0; one < amount; one++) {
            jar.accept(aspect);
        }
    }

    private static Player scholar(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setData(ModAttachments.KNOWLEDGE,
                PlayerKnowledge.of(player).withResearch(ThaumicRekindled.id("rod_obsidian"))
                        .withResearch(ThaumicRekindled.id("infusion")));
        return player;
    }

    private static ItemStack wand() {
        return me.moonscenty.thaumicrekindled.item.WandItem.brimming(
                me.moonscenty.thaumicrekindled.item.WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.GOLD));
    }

    private static void altar(GameTestHelper helper) {
        helper.setBlock(MATRIX, Blocks.AIR);
        helper.setBlock(MATRIX, ModBlocks.INFUSION_MATRIX.get());
        for (int east = -1; east <= 1; east += 2) {
            for (int south = -1; south <= 1; south += 2) {
                helper.setBlock(MATRIX.offset(east, -2, south), ModBlocks.ARCANE_STONE_BRICKS.block().get());
                helper.setBlock(MATRIX.offset(east, -1, south), ModBlocks.ARCANE_STONE.get());
            }
        }
    }

    private static void under(GameTestHelper helper, DeferredBlock<net.minecraft.world.level.block.Block> stone) {
        for (int east = -1; east <= 1; east += 2) {
            for (int south = -1; south <= 1; south += 2) {
                helper.setBlock(MATRIX.offset(east, -3, south), stone.get());
            }
        }
    }

    private static InfusionMatrixBlockEntity laidOut(GameTestHelper helper) {
        altar(helper);
        stand(helper, MATRIX.below(2), new ItemStack(Items.OBSIDIAN));
        stand(helper, MATRIX.offset(2, -2, 0), new ItemStack(ModItems.BALANCED_SHARD.get()));
        stand(helper, MATRIX.offset(-2, -2, 0),
                new ItemStack(ModItems.SHARDS.get(me.moonscenty.thaumicrekindled.block.CrystalType.EARTH).get()));

        jar(helper, MATRIX.offset(0, -2, 3), ModAspects.EARTH, 16);
        jar(helper, MATRIX.offset(0, -2, -3), ModAspects.MAGIC, 16);
        jar(helper, MATRIX.offset(3, -2, 3), ModAspects.DARKNESS, 16);
        return (InfusionMatrixBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(MATRIX));
    }

    private static void run(GameTestHelper helper, InfusionMatrixBlockEntity matrix, int turns) {
        BlockPos at = helper.absolutePos(MATRIX);
        for (int tick = 0; tick < turns * InfusionMatrixBlockEntity.CYCLE + turns; tick++) {
            InfusionMatrixBlockEntity.tick(helper.getLevel(), at, helper.getLevel().getBlockState(at), matrix);
        }
    }

    @GameTest(template = TEMPLATE)
    public static void theFirstTouchWakesTheAltar(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player player = scholar(helper);

        helper.assertTrue(!matrix.awake(), "a matrix hung over loose stone is asleep");
        helper.assertValueEqual(matrix.wake(player, wand()), InfusionMatrixBlockEntity.Woken.WOKEN, "the wand woke it");
        helper.assertTrue(matrix.awake(), "and it is awake");
        helper.assertBlockPresent(ModBlocks.ARCANE_PILLAR.get(), MATRIX.offset(1, -2, 1));
        helper.assertBlockPresent(ModBlocks.ARCANE_PILLAR.get(), MATRIX.offset(1, -1, 1));

        helper.assertValueEqual(matrix.wake(player, wand()), InfusionMatrixBlockEntity.Woken.STARTED,
                "and the touch after that starts the working");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void breakingOneCornerPutsItToSleep(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        matrix.wake(scholar(helper), wand());
        helper.setBlock(MATRIX.offset(1, -2, 1), Blocks.AIR);

        run(helper, matrix, 2);
        helper.assertTrue(!matrix.awake(), "the altar went back to sleep");
        helper.assertBlockPresent(Blocks.AIR, MATRIX.offset(1, -1, 1));
        helper.assertItemEntityPresent(ModBlocks.ARCANE_STONE.get().asItem(), MATRIX.offset(1, -1, 1), 2.0);
        helper.assertBlockPresent(ModBlocks.ARCANE_PILLAR.get(), MATRIX.offset(-1, -2, -1));
        helper.assertBlockPresent(ModBlocks.ARCANE_PILLAR.get(), MATRIX.offset(-1, -1, -1));
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void itWillNotWakeWithoutAnAltar(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        helper.setBlock(MATRIX.offset(1, -2, 1), Blocks.AIR);

        helper.assertValueEqual(matrix.wake(scholar(helper), wand()), InfusionMatrixBlockEntity.Woken.UNBUILT,
                "three corners is not an altar");
        helper.assertTrue(!matrix.awake(), "so it stayed asleep");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void formingTheAltarTakesResearchVisAndRoom(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player novice = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertValueEqual(matrix.wake(novice, wand()), InfusionMatrixBlockEntity.Woken.UNPAID,
                "without the infusion research nothing happens");

        ItemStack poor = me.moonscenty.thaumicrekindled.item.WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.GOLD);
        helper.assertValueEqual(matrix.wake(scholar(helper), poor), InfusionMatrixBlockEntity.Woken.UNPAID,
                "nor with an empty wand");

        helper.setBlock(MATRIX.offset(1, -1, 0), Blocks.STONE);
        helper.assertValueEqual(matrix.wake(scholar(helper), wand()), InfusionMatrixBlockEntity.Woken.UNBUILT,
                "the cells between the corners must be clear");
        helper.setBlock(MATRIX.offset(1, -1, 0), Blocks.AIR);

        ItemStack full = wand();
        me.moonscenty.thaumicrekindled.item.WandItem holder = (me.moonscenty.thaumicrekindled.item.WandItem) full.getItem();
        int before = holder.held(full, ModAspects.FIRE);
        helper.assertValueEqual(matrix.wake(scholar(helper), full), InfusionMatrixBlockEntity.Woken.WOKEN, "woken");
        helper.assertTrue(before - holder.held(full, ModAspects.FIRE) >= 20,
                "and it cost the wand about 25 fire, less the cap's discount");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void breakingTheAltarHaltsTheWorking(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player player = scholar(helper);
        matrix.wake(player, wand());
        matrix.wake(player, wand());
        helper.assertTrue(matrix.busy(), "the working started");

        helper.setBlock(MATRIX.offset(-1, -2, 1), Blocks.AIR);
        run(helper, matrix, 2);
        helper.assertTrue(!matrix.awake(), "the stones went back to sleep");
        helper.assertTrue(matrix.busy(), "but the working only halted, as in the original");

        helper.setBlock(MATRIX.offset(-1, -2, 1), ModBlocks.ARCANE_PILLAR.get().defaultBlockState());
        helper.setBlock(MATRIX.offset(-1, -1, 1), ModBlocks.ARCANE_PILLAR.get().defaultBlockState()
                .setValue(me.moonscenty.thaumicrekindled.block.ArcanePillarBlock.TOP, true));
        helper.assertValueEqual(matrix.wake(player, wand()), InfusionMatrixBlockEntity.Woken.WOKEN,
                "standing pillars again wake it");
        helper.assertTrue(matrix.busy(), "picks the working up where it stopped");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void oneStabiliserPairTakesAPointOffALopsidedRing(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        stand(helper, MATRIX.offset(0, -2, 3), new ItemStack(Items.IRON_INGOT));
        helper.assertValueEqual(matrix.symmetry(helper.getLevel()), 3, "one loaded pedestal unpaired");

        helper.setBlock(MATRIX.offset(4, -2, 1), Blocks.SKELETON_SKULL);
        helper.setBlock(MATRIX.offset(-4, -2, -1), Blocks.SKELETON_SKULL);
        helper.assertValueEqual(matrix.symmetry(helper.getLevel()), 2,
                "three less two tenths is two, as the original truncates the sum");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aLopsidedRingIsWhatGoesWrong(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        helper.assertValueEqual(matrix.symmetry(helper.getLevel()), 0, "two pedestals facing each other are even");

        stand(helper, MATRIX.offset(0, -2, 3), new ItemStack(Items.IRON_INGOT));
        helper.assertTrue(matrix.symmetry(helper.getLevel()) > 0, "a third with nothing opposite it is not");

        stand(helper, MATRIX.offset(0, -2, -3), new ItemStack(Items.IRON_INGOT));
        helper.assertValueEqual(matrix.symmetry(helper.getLevel()), 0, "and its opposite number settles it again");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void skullsInPairsHoldItSteady(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        helper.assertValueEqual(matrix.symmetry(helper.getLevel()), 0, "nothing about it yet");

        for (int pair = 0; pair < 10; pair++) {
            helper.setBlock(MATRIX.offset(3 + pair, -2, 4), Blocks.SKELETON_SKULL);
            helper.setBlock(MATRIX.offset(-3 - pair, -2, -4), Blocks.SKELETON_SKULL);
        }
        helper.assertValueEqual(matrix.symmetry(helper.getLevel()), -2, "twenty paired skulls are worth two points");

        helper.setBlock(MATRIX.offset(0, -2, 5), Blocks.SKELETON_SKULL);
        helper.assertValueEqual(matrix.symmetry(helper.getLevel()), -1,
                "and one on its own puts a little back on");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theRingMakesTheWorkingDangerous(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player player = scholar(helper);
        stand(helper, MATRIX.offset(0, -2, 3), new ItemStack(Items.IRON_INGOT));

        matrix.wake(player, wand());
        matrix.start(player);
        helper.assertTrue(!matrix.busy(), "a ring with a stray ingot on it is not a recipe");

        helper.setBlock(MATRIX.offset(0, -2, 3), Blocks.AIR);
        stand(helper, MATRIX.offset(0, -2, 3), ItemStack.EMPTY);
        matrix.start(player);
        helper.assertTrue(matrix.busy(), "an empty pedestal is not an ingredient");
        helper.assertTrue(matrix.instability() > 3, "but it is a lopsided ring, and the working knows it");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void itFindsTheRing(GameTestHelper helper) {
        helper.setBlock(MATRIX, ModBlocks.INFUSION_MATRIX.get());
        stand(helper, MATRIX.offset(3, -1, 0), ItemStack.EMPTY);
        stand(helper, MATRIX.offset(3, -4, 0), ItemStack.EMPTY);
        stand(helper, MATRIX.offset(0, -2, -5), ItemStack.EMPTY);

        var found = InfusionMatrixBlockEntity.around(helper.getLevel(), helper.absolutePos(MATRIX));
        helper.assertValueEqual(found.size(), 2, "two columns, however many pedestals are stacked in one");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aMissedDrinkLeavesTheJarsAloneForAWhile(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player player = scholar(helper);
        matrix.wake(player, wand());
        matrix.start(player);
        for (BlockPos at : java.util.List.of(MATRIX.offset(0, -2, 3), MATRIX.offset(0, -2, -3),
                MATRIX.offset(3, -2, 3))) {
            helper.setBlock(at, Blocks.AIR);
        }
        run(helper, matrix, 1);
        AspectList before = matrix.owed();

        jar(helper, MATRIX.offset(0, -2, 3), ModAspects.EARTH, 16);
        jar(helper, MATRIX.offset(0, -2, -3), ModAspects.MAGIC, 16);
        jar(helper, MATRIX.offset(3, -2, 3), ModAspects.DARKNESS, 16);
        run(helper, matrix, 2);
        helper.assertValueEqual(matrix.owed().total(), before.total(),
                "the jars put back are not sought until ten seconds have passed");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void itStartsOnWhatIsLaidOut(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player player = scholar(helper);
        matrix.wake(player, wand());
        helper.assertTrue(matrix.start(player), "the working was laid out right");
        helper.assertTrue(matrix.busy(), "so it started");
        helper.assertTrue(!matrix.owed().isEmpty(), "and it owes for it");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void itWantsTheResearchDone(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        matrix.wake(scholar(helper), wand());
        helper.assertTrue(!matrix.start(helper.makeMockPlayer(GameType.SURVIVAL)),
                "nobody makes a rod by accident");
        helper.assertTrue(!matrix.busy(), "and nothing started");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void itDrinksAndFinishes(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player player = scholar(helper);
        matrix.wake(player, wand());
        matrix.start(player);
        matrix.steady();

        run(helper, matrix, 20);

        ArcanePedestalBlockEntity under =
                (ArcanePedestalBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(MATRIX.below(2)));
        helper.assertTrue(under.held().is(ModItems.WAND_RODS.get("obsidian").get()),
                "the obsidian became a rod");
        helper.assertTrue(!matrix.busy(), "and the matrix went still");

        ArcanePedestalBlockEntity ring = (ArcanePedestalBlockEntity) helper.getLevel()
                .getBlockEntity(helper.absolutePos(MATRIX.offset(2, -2, 0)));
        helper.assertTrue(ring.held().isEmpty(), "the ring was eaten");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void takingTheWorkAwayEndsIt(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player player = scholar(helper);
        matrix.wake(player, wand());
        matrix.start(player);
        helper.setBlock(MATRIX.below(2), Blocks.AIR);

        run(helper, matrix, 1);
        helper.assertTrue(!matrix.busy(), "with nothing to work on there is no working");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theLastTwoCapsAreFinishedOnTheAltar(GameTestHelper helper) {
        helper.assertTrue(
                ModWandParts.CAPS.keySet().stream().noneMatch(
                        at -> at.getPath().endsWith("_inert")),
                "a casting is not registered as a cap");

        altar(helper);
        stand(helper, MATRIX.below(2), new ItemStack(ModItems.INERT_CAPS.get("thaumium").get()));
        stand(helper, MATRIX.offset(2, -2, 0), new ItemStack(ModItems.SALIS_MUNDUS.get()));
        stand(helper, MATRIX.offset(-2, -2, 0), new ItemStack(ModItems.SALIS_MUNDUS.get()));
        stand(helper, MATRIX.offset(0, -2, 2), new ItemStack(ModItems.SALIS_MUNDUS.get()));
        jar(helper, MATRIX.offset(0, -2, -3), ModAspects.ENERGY, 32);
        jar(helper, MATRIX.offset(3, -2, 3), ModAspects.AURA, 32);

        InfusionMatrixBlockEntity matrix =
                (InfusionMatrixBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(MATRIX));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setData(ModAttachments.KNOWLEDGE,
                PlayerKnowledge.of(player).withResearch(ThaumicRekindled.id("cap_thaumium"))
                        .withResearch(ThaumicRekindled.id("infusion")));
        matrix.wake(player, wand());
        helper.assertValueEqual(matrix.wake(player, wand()), InfusionMatrixBlockEntity.Woken.STARTED,
                "the altar took the casting and the salis round it");
        matrix.steady();

        run(helper, matrix, 40);
        ArcanePedestalBlockEntity under =
                (ArcanePedestalBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(MATRIX.below(2)));
        helper.assertTrue(under.held().is(ModItems.WAND_CAPS.get("thaumium").get()),
                "and what is left on the pedestal is the finished cap, not the casting: " + under.held());
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void theRingMustStayToTheEnd(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player player = scholar(helper);
        matrix.wake(player, wand());
        matrix.start(player);
        matrix.steady();
        run(helper, matrix, 12);
        stand(helper, MATRIX.offset(2, -2, 0), ItemStack.EMPTY);
        stand(helper, MATRIX.offset(-2, -2, 0), ItemStack.EMPTY);
        matrix.steady();
        run(helper, matrix, 12);

        ArcanePedestalBlockEntity under =
                (ArcanePedestalBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(MATRIX.below(2)));
        helper.assertTrue(under.held().is(Items.OBSIDIAN), "nothing was made without the ring");
        helper.assertTrue(matrix.busy(), "and the work is still waiting on it");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void swappingTheWorkEndsIt(GameTestHelper helper) {
        InfusionMatrixBlockEntity matrix = laidOut(helper);
        Player player = scholar(helper);
        matrix.wake(player, wand());
        matrix.start(player);
        stand(helper, MATRIX.below(2), new ItemStack(Items.STONE));
        run(helper, matrix, 1);
        helper.assertTrue(!matrix.busy(), "a different thing is not the working's to finish");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void enchantingCostsMoreOnAWorkedTool(GameTestHelper helper) {
        var recipe = (me.moonscenty.thaumicrekindled.crafting.InfusionRecipe) helper.getLevel().getRecipeManager()
                .byKey(ThaumicRekindled.id("infusion_enchantment_fortune")).orElseThrow().value();
        var enchantments = helper.getLevel().registryAccess()
                .registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        ItemStack plain = new ItemStack(Items.IRON_PICKAXE);
        ItemStack sturdy = plain.copy();
        sturdy.enchant(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.UNBREAKING), 3);
        ItemStack lucky = plain.copy();
        lucky.enchant(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FORTUNE), 1);
        helper.assertValueEqual(recipe.essentiaFor(plain).get(ModAspects.GREED), 8, "the plain price");
        helper.assertValueEqual(recipe.essentiaFor(sturdy).get(ModAspects.GREED), 10,
                "a tenth more for each level of something else");
        helper.assertValueEqual(recipe.essentiaFor(lucky).get(ModAspects.GREED), 16, "twice for the second level");
        helper.assertValueEqual(recipe.instabilityFor(sturdy), 4, "half the levels held shake it more");
        helper.assertValueEqual(recipe.experienceFor(plain, helper.getLevel().registryAccess()), 5,
                "a third of the table's least cost");
        helper.assertValueEqual(recipe.experienceFor(lucky, helper.getLevel().registryAccess()), 10,
                "again for each level held");
        quiet(helper);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void enchantingKeepsTheTablesRules(GameTestHelper helper) {
        var recipe = (me.moonscenty.thaumicrekindled.crafting.InfusionRecipe) helper.getLevel().getRecipeManager()
                .byKey(ThaumicRekindled.id("infusion_enchantment_fortune")).orElseThrow().value();
        var enchantments = helper.getLevel().registryAccess()
                .registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        java.util.List<ItemStack> ring = java.util.List.of(new ItemStack(Items.IRON_PICKAXE),
                new ItemStack(Items.DIAMOND), new ItemStack(ModItems.SALIS_MUNDUS.get()));
        ItemStack plain = new ItemStack(Items.DIAMOND_PICKAXE);
        helper.assertTrue(recipe.matches(new InfusionInput(plain, ring), helper.getLevel()), "a pickaxe takes it");
        ItemStack silky = plain.copy();
        silky.enchant(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH), 1);
        helper.assertFalse(recipe.matches(new InfusionInput(silky, ring), helper.getLevel()),
                "but not beside silk touch");
        ItemStack full = plain.copy();
        full.enchant(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FORTUNE), 3);
        helper.assertFalse(recipe.matches(new InfusionInput(full, ring), helper.getLevel()), "nor past the top");
        helper.assertFalse(recipe.matches(new InfusionInput(new ItemStack(Items.IRON_SWORD), ring),
                helper.getLevel()), "nor on a sword");

        ItemStack made = recipe.assemble(new InfusionInput(plain, ring), helper.getLevel().registryAccess());
        helper.assertValueEqual(made.getEnchantments().getLevel(enchantments
                .getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FORTUNE)), 1, "one level on");
        quiet(helper);
        helper.succeed();
    }

    // the space is cleared after a test; a matrix still working would blow up beside the next one
    private static void quiet(GameTestHelper helper) {
        if (helper.getLevel().getBlockEntity(helper.absolutePos(MATRIX)) instanceof InfusionMatrixBlockEntity matrix
                && matrix.busy()) {
            var registries = helper.getLevel().registryAccess();
            net.minecraft.nbt.CompoundTag tag = matrix.saveCustomOnly(registries);
            tag.remove("working");
            matrix.loadCustomOnly(tag, registries);
        }
    }
}
