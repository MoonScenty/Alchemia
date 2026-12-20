package me.moonscenty.thaumicrekindled.worldgen;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class MagicalForestFloorFeature extends Feature<NoneFeatureConfiguration> {
    public MagicalForestFloorFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos corner = new BlockPos(context.origin().getX() & ~15, 0, context.origin().getZ() & ~15);
        return vishrooms(level, random, corner);
    }

    private static boolean vishrooms(WorldGenLevel level, RandomSource random, BlockPos corner) {
        boolean any = false;
        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos at = grass(level, corner.offset(random.nextInt(16), 0, random.nextInt(16)), 50);
            if (at != null && level.getBlockState(at.above()).canBeReplaced() && besideWood(level, at.above())) {
                level.setBlock(at.above(), ModBlocks.VISHROOM.get().defaultBlockState(), 2);
                any = true;
            }
        }
        return any;
    }

    private static BlockPos grass(WorldGenLevel level, BlockPos column, int floor) {
        BlockPos at = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG, column);
        while (at.getY() > floor && !level.getBlockState(at).is(Blocks.GRASS_BLOCK)) {
            at = at.below();
        }
        return level.getBlockState(at).is(Blocks.GRASS_BLOCK) ? at : null;
    }

    private static boolean besideWood(WorldGenLevel level, BlockPos at) {
        for (BlockPos near : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1))) {
            if (!near.equals(at) && level.getBlockState(near).is(BlockTags.LOGS)) {
                return true;
            }
        }
        return false;
    }
}
