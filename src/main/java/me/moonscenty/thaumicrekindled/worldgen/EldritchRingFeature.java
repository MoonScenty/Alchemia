package me.moonscenty.thaumicrekindled.worldgen;

import me.moonscenty.thaumicrekindled.outer.Labyrinth;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.block.BannerBlockEntity;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchAltarBlockEntity;
import me.moonscenty.thaumicrekindled.outer.OuterBlocks;
import me.moonscenty.thaumicrekindled.aura.node.NodeGeneration;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class EldritchRingFeature extends Feature<NoneFeatureConfiguration> {
    public EldritchRingFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        // the ground block, not the air above it
        BlockPos o = context.origin().below();
        int width = 11 + random.nextInt(6) * 2;
        int height = 11 + random.nextInt(6) * 2;
        for (int[] at : new int[][] {{-3, -3}, {0, 0}, {3, 0}, {3, 3}, {0, 3}}) {
            if (!ground(level, o.offset(at[0], 0, at[1]))) {
                return false;
            }
        }
        // original: no ring where its maze would run into another
        Labyrinth labyrinth = Labyrinth.current();
        if (labyrinth != null && labyrinth.inRange(o.getX() >> 4, o.getZ() >> 4, width, height)) {
            return false;
        }
        // original: a slab five deep, a quarter obsidian, the rest tile, cleared four above; corners left
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) == 3 && Math.abs(dz) == 3) {
                    continue;
                }
                for (int dy = -4; dy <= 4; dy++) {
                    BlockPos at = o.offset(dx, dy, dz);
                    if (dy <= 0) {
                        set(level, at, random.nextInt(4) == 0 ? Blocks.OBSIDIAN.defaultBlockState()
                                : ModBlocks.OBSIDIAN_TILE.get().defaultBlockState());
                    } else {
                        set(level, at, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        set(level, o, ModBlocks.OBSIDIAN_TILE.get().defaultBlockState());
        set(level, o.above(), ModBlocks.ELDRITCH_ALTAR.get().defaultBlockState());
        OuterBlocks.obelisk(o.above(3), (at, state) -> set(level, at, state));
        int kind = random.nextInt(10);
        if (level.getBlockEntity(o.above()) instanceof EldritchAltarBlockEntity altar) {
            if (kind >= 1 && kind <= 4) {
                altar.setSpawner(true, 0);
                banner(level, o.offset(0, 1, -3), 0);
                banner(level, o.offset(3, 1, 0), 4);
                banner(level, o.offset(0, 1, 3), 8);
                banner(level, o.offset(-3, 1, 0), 12);
            } else if (kind == 6 || kind == 7) {
                altar.setSpawner(true, 1);
            }
        }
        for (int[] cap : new int[][] {{3, 1}, {3, -1}, {-3, 1}, {-3, -1}, {1, 3}, {-1, 3}, {1, -3}, {-1, -3}}) {
            set(level, o.offset(cap[0], 0, cap[1]), ModBlocks.OBSIDIAN_TILE.get().defaultBlockState());
            set(level, o.offset(cap[0], 1, cap[1]), ModBlocks.ELDRITCH_CAP.get().defaultBlockState());
        }
        NodeGeneration.createRandomNodeAt(level, o.above(2), random, false, true, false);
        if (labyrinth != null) {
            labyrinth.startMaze(o.above(), width, height, random.nextLong());
        }
        return true;
    }

    private static void banner(WorldGenLevel level, BlockPos at, int facing) {
        set(level, at, ModBlocks.BANNER.get().defaultBlockState());
        if (level.getBlockEntity(at) instanceof BannerBlockEntity banner) {
            banner.hang(facing, false);
        }
    }

    private static void set(WorldGenLevel level, BlockPos at, BlockState state) {
        level.setBlock(at, state, Block.UPDATE_CLIENTS);
    }

    // original LocationIsValidSpawn: the first air at most two up; the block under it, or under snow or grass, must fit
    static boolean ground(WorldGenLevel level, BlockPos at) {
        int up = 0;
        while (!level.getBlockState(at.above(up)).isAir()) {
            if (++up > 2) {
                return false;
            }
        }
        BlockPos top = at.above(up - 1);
        BlockState there = level.getBlockState(top);
        if (fits(there)) {
            return true;
        }
        return (there.is(Blocks.SNOW) || there.is(Blocks.SHORT_GRASS) || there.is(Blocks.FERN))
                && fits(level.getBlockState(top.below()));
    }

    // stone, sand, packed ice, grass, gravel and dirt, the 1.7.10 blocks with their metadata kinds
    private static boolean fits(BlockState state) {
        return state.is(Blocks.STONE) || state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)
                || state.is(Blocks.PACKED_ICE) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.GRAVEL)
                || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PODZOL);
    }
}
