package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.taint.FluxGooBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class FluxGooTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HERE = new BlockPos(8, 6, 8);

    private static BlockState goo(int depth) {
        return FluxGooBlock.of(ModBlocks.FLUX_GOO.get(), depth);
    }

    private static void flow(GameTestHelper helper, int rounds) {
        RandomSource random = RandomSource.create(1L);
        for (int round = 0; round < rounds; round++) {
            for (BlockPos at : BlockPos.betweenClosed(HERE.offset(-4, -4, -4), HERE.offset(4, 2, 4))) {
                BlockState state = helper.getBlockState(at);
                if (state.is(ModBlocks.FLUX_GOO.get())) {
                    state.tick(helper.getLevel(), helper.absolutePos(at), random);
                }
            }
        }
    }

    private static int volume(GameTestHelper helper) {
        int total = 0;
        for (BlockPos at : BlockPos.betweenClosed(HERE.offset(-4, -4, -4), HERE.offset(4, 2, 4))) {
            BlockState state = helper.getBlockState(at);
            if (state.is(ModBlocks.FLUX_GOO.get())) {
                total += state.getValue(FluxGooBlock.LEVEL) + 1;
            }
        }
        return total;
    }

    @GameTest(template = TEMPLATE)
    public static void gooRunsDownhill(GameTestHelper helper) {
        helper.setBlock(HERE.below(3), Blocks.STONE);
        helper.setBlock(HERE, goo(FluxGooBlock.FULL));

        flow(helper, 4);
        helper.assertBlockPresent(Blocks.AIR, HERE);
        helper.assertBlockPresent(ModBlocks.FLUX_GOO.get(), HERE.below(2));
        helper.assertTrue(volume(helper) == FluxGooBlock.FULL + 1, "falling should not change how much there is");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void gooLevelsOutWithoutMakingMoreOfItself(GameTestHelper helper) {
        for (BlockPos floor : BlockPos.betweenClosed(HERE.offset(-4, -1, -4), HERE.offset(4, -1, 4))) {
            helper.setBlock(floor, Blocks.STONE);
        }
        helper.setBlock(HERE, goo(FluxGooBlock.FULL));
        int before = volume(helper);

        flow(helper, 30);
        int spread = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (helper.getBlockState(HERE.relative(side)).is(ModBlocks.FLUX_GOO.get())) {
                spread++;
            }
        }
        helper.assertTrue(spread > 0, "a full puddle on a flat floor should have run out sideways");
        helper.assertTrue(helper.getBlockState(HERE).getValue(FluxGooBlock.LEVEL) < FluxGooBlock.FULL,
                "and be shallower for it");
        helper.assertTrue(volume(helper) == before, "flowing should neither make goo nor lose it: " + before + " -> " + volume(helper));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aFilmOfGooDriesAway(GameTestHelper helper) {
        helper.setBlock(HERE.below(), Blocks.STONE);
        helper.setBlock(HERE, goo(0));

        RandomSource random = RandomSource.create(2L);
        for (int i = 0; i < 1000 && helper.getBlockState(HERE).is(ModBlocks.FLUX_GOO.get()); i++) {
            helper.getBlockState(HERE).randomTick(helper.getLevel(), helper.absolutePos(HERE), random);
        }
        helper.assertBlockPresent(Blocks.AIR, HERE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void thinGooBreathesOutGas(GameTestHelper helper) {
        helper.setBlock(HERE.below(), Blocks.STONE);
        RandomSource random = RandomSource.create(3L);
        for (int i = 0; i < 5000 && !helper.getBlockState(HERE.above()).is(ModBlocks.FLUX_GAS.get()); i++) {
            BlockState there = helper.getBlockState(HERE);
            if (!there.is(ModBlocks.FLUX_GOO.get()) || there.getValue(FluxGooBlock.LEVEL) != 1) {
                helper.setBlock(HERE, goo(1));
            }
            helper.getBlockState(HERE).randomTick(helper.getLevel(), helper.absolutePos(HERE), random);
        }
        helper.assertBlockPresent(ModBlocks.FLUX_GAS.get(), HERE.above());
        helper.assertTrue(helper.getBlockState(HERE).getValue(FluxGooBlock.LEVEL) == 0, "as it thins");
        helper.succeed();
    }
}
