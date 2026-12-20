package me.moonscenty.thaumicrekindled.worldgen;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.block.taint.TaintSpread;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

// original BiomeGenTaint.decorateSpecial: fibres on the grass, then on the first open air up from the depths
public class TaintedLandFloorFeature extends Feature<NoneFeatureConfiguration> {
    public TaintedLandFloorFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos corner = new BlockPos(context.origin().getX() & ~15, 0, context.origin().getZ() & ~15);
        boolean any = false;
        for (int attempt = 0; attempt < 10; attempt++) {
            BlockPos top = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE_WG,
                    corner.offset(random.nextInt(16), 0, random.nextInt(16))).below();
            BlockState there = level.getBlockState(top);
            if (there.isAir()) {
                continue;
            }
            if (there.is(Blocks.GRASS_BLOCK)) {
                any |= fibre(level, top.above());
            } else if (there.canBeReplaced() && level.getBlockState(top.below()).is(Blocks.GRASS_BLOCK)) {
                any |= fibre(level, top);
            }
        }
        for (int attempt = 0; attempt < 8; attempt++) {
            BlockPos open = firstOpen(level, corner.offset(random.nextInt(16), 0, random.nextInt(16)));
            if (open != null && level.getBlockState(open).isAir() && TaintSpread.besideSolid(level, open)) {
                any |= fibre(level, open);
            }
        }
        return any;
    }

    // original getFirstUncoveredBlockHeight: up from ten over the floor to the first air
    private static BlockPos firstOpen(WorldGenLevel level, BlockPos column) {
        int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, column.getX(), column.getZ());
        for (int y = level.getMinBuildHeight() + 10; y <= top; y++) {
            BlockPos at = column.atY(y + 1);
            if (level.getBlockState(at).isAir()) {
                return at;
            }
        }
        return null;
    }

    private static boolean fibre(WorldGenLevel level, BlockPos at) {
        return level.setBlock(at, TaintSpread.fibres(level, at), Block.UPDATE_CLIENTS);
    }
}
