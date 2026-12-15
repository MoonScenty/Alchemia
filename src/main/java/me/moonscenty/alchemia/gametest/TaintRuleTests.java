package me.moonscenty.alchemia.gametest;

import java.util.List;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.block.taint.TaintFibreBlock;
import me.moonscenty.alchemia.block.taint.TaintSpread;
import me.moonscenty.alchemia.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Alchemia.MODID)
@PrefixGameTestTemplate(false)
public class TaintRuleTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HERE = new BlockPos(8, 8, 8);

    private static void tick(GameTestHelper helper, BlockPos at, long seed) {
        BlockPos where = helper.absolutePos(at);
        helper.getLevel().getBlockState(where).randomTick(helper.getLevel(), where, RandomSource.create(seed));
    }

    private static List<FallingBlockEntity> falling(GameTestHelper helper) {
        return helper.getLevel().getEntitiesOfClass(FallingBlockEntity.class, helper.getBounds().inflate(2.0));
    }

    private static ItemStack enchanted(GameTestHelper helper, net.minecraft.resources.ResourceKey<
            net.minecraft.world.item.enchantment.Enchantment> which) {
        ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);
        tool.enchant(helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(which), 1);
        return tool;
    }

    private static List<ItemStack> drops(GameTestHelper helper, Block block, ItemStack tool) {
        BlockPos where = helper.absolutePos(HERE);
        return Block.getDrops(block.defaultBlockState(), helper.getLevel(), where, null, null, tool);
    }

    @GameTest(template = TEMPLATE)
    public static void crustWaitsForARandomTickToFall(GameTestHelper helper) {
        TaintLand.paint(helper, HERE);
        helper.setBlock(HERE, ModBlocks.TAINT_CRUST.get());
        helper.runAfterDelay(10, () -> {
            helper.assertBlockPresent(ModBlocks.TAINT_CRUST.get(), HERE);
            tick(helper, HERE, 1L);
            helper.assertBlockPresent(Blocks.AIR, HERE);
            helper.assertTrue(falling(helper).size() == 1, "it should be falling now");
            helper.assertFalse(falling(helper).get(0).dropItem, "and it should never come back as an item");
            falling(helper).get(0).discard();
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void crustHangsOnBesideWood(GameTestHelper helper) {
        TaintLand.paint(helper, HERE);
        helper.setBlock(HERE, ModBlocks.TAINT_CRUST.get());
        helper.setBlock(HERE.east(), Blocks.OAK_LOG);
        tick(helper, HERE, 2L);
        helper.assertBlockPresent(ModBlocks.TAINT_CRUST.get(), HERE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void taintBurnsAndGlowsAsTheOriginal(GameTestHelper helper) {
        BlockPos where = helper.absolutePos(HERE);
        BlockState fibre = ModBlocks.TAINT_FIBRE.get().defaultBlockState();
        helper.assertValueEqual(fibre.getFlammability(helper.getLevel(), where, Direction.UP), 0, "fibres do not burn");
        helper.assertValueEqual(TaintFibreBlock.lightOf(fibre.setValue(TaintFibreBlock.GROWTH, TaintFibreBlock.PLANT)), 8,
                "the plant glows");
        helper.assertValueEqual(TaintFibreBlock.lightOf(fibre.setValue(TaintFibreBlock.GROWTH, TaintFibreBlock.MATURE)),
                10, "and a stalk bearing a spore");
        helper.succeed();
    }

    // no tool is right for the original's taint, so it gives nothing; the tables keep what its code meant
    @GameTest(template = TEMPLATE)
    public static void taintedGroundKeepsTheOriginalsDrops(GameTestHelper helper) {
        for (Block block : List.of(ModBlocks.TAINT_SOIL.get(), ModBlocks.TAINT_CRUST.get(), ModBlocks.FLESH_BLOCK.get(),
                ModBlocks.TAINT_FIBRE.get())) {
            BlockState state = block.defaultBlockState();
            helper.assertTrue(state.requiresCorrectToolForDrops()
                    && !new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(state)
                    && !new ItemStack(Items.DIAMOND_SHOVEL).isCorrectToolForDrops(state)
                    && !new ItemStack(Items.DIAMOND_HOE).isCorrectToolForDrops(state), block + " suits no tool");
        }
        ItemStack silk = enchanted(helper, Enchantments.SILK_TOUCH);
        for (Block block : List.of(ModBlocks.TAINT_SOIL.get(), ModBlocks.TAINT_CRUST.get())) {
            List<ItemStack> kept = drops(helper, block, silk);
            helper.assertTrue(kept.size() == 1 && kept.get(0).is(block.asItem()), block + " should come away whole");
        }
        List<ItemStack> soil = drops(helper, ModBlocks.TAINT_SOIL.get(), ItemStack.EMPTY);
        helper.assertTrue(soil.size() == 1 && soil.get(0).is(Items.DIRT), "plain soil is dirt");
        helper.assertTrue(drops(helper, ModBlocks.TAINT_CRUST.get(), ItemStack.EMPTY).isEmpty(), "plain crust nothing");
        List<ItemStack> flesh = drops(helper, ModBlocks.FLESH_BLOCK.get(), ItemStack.EMPTY);
        helper.assertTrue(flesh.size() == 1 && flesh.get(0).is(Items.ROTTEN_FLESH) && flesh.get(0).getCount() == 9,
                "flesh is nine rotten flesh");
        helper.succeed();
    }

    private static void hem(GameTestHelper helper, Block block) {
        TaintLand.paint(helper, HERE);
        helper.setBlock(HERE, block);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            helper.setBlock(HERE.relative(side), ModBlocks.TAINT_SOIL.get());
        }
        helper.setBlock(HERE.below(), ModBlocks.TAINT_SOIL.get());
        TaintSpread.spread(helper.getLevel(), helper.absolutePos(HERE), RandomSource.create(9L));
    }

    @GameTest(template = TEMPLATE)
    public static void woolIsLeftAlone(GameTestHelper helper) {
        hem(helper, Blocks.WHITE_WOOL);
        helper.assertBlockPresent(Blocks.WHITE_WOOL, HERE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void hayRotsToSoil(GameTestHelper helper) {
        hem(helper, Blocks.HAY_BLOCK);
        helper.assertBlockPresent(ModBlocks.TAINT_SOIL.get(), HERE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void shortGrassTurnsToFibresButSugarCaneStands(GameTestHelper helper) {
        TaintLand.paint(helper, HERE);
        helper.setBlock(HERE, Blocks.DIRT);
        helper.setBlock(HERE.east(), Blocks.SAND);
        helper.setBlock(HERE.east(2), Blocks.WATER);
        helper.setBlock(HERE.above(), Blocks.SHORT_GRASS);
        helper.setBlock(HERE.east().above(), Blocks.SUGAR_CANE);
        TaintSpread.spread(helper.getLevel(), helper.absolutePos(HERE.above()), RandomSource.create(11L));
        TaintSpread.spread(helper.getLevel(), helper.absolutePos(HERE.east().above()), RandomSource.create(11L));
        helper.assertBlockPresent(ModBlocks.TAINT_FIBRE.get(), HERE.above());
        helper.assertBlockPresent(Blocks.SUGAR_CANE, HERE.east().above());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theGrownFibresAreItemsOfTheirOwn(GameTestHelper helper) {
        var aspects = me.moonscenty.alchemia.aspect.Aspects.of(TaintFibreBlock.grown(TaintFibreBlock.GRASS));
        helper.assertValueEqual(aspects.get(me.moonscenty.alchemia.registry.ModAspects.PLANT), 1, "grass is a plant");
        helper.assertValueEqual(aspects.get(me.moonscenty.alchemia.registry.ModAspects.LIFE), 0, "and not bare fibre");
        var stalk = me.moonscenty.alchemia.aspect.Aspects.of(TaintFibreBlock.grown(TaintFibreBlock.STALK));
        helper.assertValueEqual(stalk.get(me.moonscenty.alchemia.registry.ModAspects.BEAST), 1, "a stalk is half beast");
        helper.assertValueEqual(TaintFibreBlock.growthOf(new ItemStack(ModBlocks.TAINT_FIBRE.get())), 0,
                "a plain fibre item grows nothing");
        helper.assertValueEqual(TaintFibreBlock.grown(TaintFibreBlock.PLANT).getDescriptionId(),
                "block.alchemia.taint_fibre.2", "each is named apart");
        helper.succeed();
    }
}
