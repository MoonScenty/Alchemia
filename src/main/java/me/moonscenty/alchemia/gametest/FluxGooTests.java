package me.moonscenty.alchemia.gametest;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.aura.AuraChunk;
import me.moonscenty.alchemia.aura.AuraGeneration;
import me.moonscenty.alchemia.aura.AuraHandler;
import me.moonscenty.alchemia.aura.ModAuraAttachment;
import me.moonscenty.alchemia.block.taint.FluxGooBlock;
import me.moonscenty.alchemia.registry.ModAspects;
import me.moonscenty.alchemia.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Alchemia.MODID)
@PrefixGameTestTemplate(false)
public class FluxGooTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HERE = new BlockPos(8, 6, 8);
    private static final int BASE = AuraGeneration.BASE;

    private static void flux(GameTestHelper helper, int amount) {
        helper.getLevel().getChunkAt(helper.absolutePos(HERE)).setData(ModAuraAttachment.AURA,
                new AuraChunk(BASE, AspectList.EMPTY.add(ModAspects.TAINT, amount)));
    }

    private static int fluxLeft(GameTestHelper helper) {
        return AuraHandler.get(helper.getLevel(), helper.absolutePos(HERE), ModAspects.TAINT);
    }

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
    public static void aFilmOfGooDriesIntoFluxOrFibres(GameTestHelper helper) {
        flux(helper, 0);
        helper.setBlock(HERE.below(), Blocks.STONE);
        helper.setBlock(HERE, goo(0));

        RandomSource random = RandomSource.create(2L);
        for (int i = 0; i < 100 && helper.getBlockState(HERE).is(ModBlocks.FLUX_GOO.get()); i++) {
            helper.getBlockState(HERE).randomTick(helper.getLevel(), helper.absolutePos(HERE), random);
        }
        BlockState left = helper.getBlockState(HERE);
        boolean fibres = left.is(ModBlocks.TAINT_FIBRE.get());
        helper.assertTrue(fibres || left.isAir(), "the film should have dried to fibres or nothing, is " + left);
        helper.assertTrue(fibres || fluxLeft(helper) > 0, "and if to nothing, its flux should be in the air");
        helper.succeed();
    }

}
