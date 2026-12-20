package me.moonscenty.thaumicrekindled.worldgen;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlock;
import me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

// original WorldGenManaPods: climb from height 64, wandering sideways through anything solid,
// and hang a half-grown pod under the first log met over open air
public class ManaPodFeature extends Feature<NoneFeatureConfiguration> {
    private static final int FROM = 64;
    private static final int UP_TO = 128;

    public ManaPodFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int startX = context.origin().getX();
        int startZ = context.origin().getZ();
        int x = startX;
        int z = startZ;
        for (int y = FROM; y < Math.min(UP_TO, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z)); y++) {
            BlockPos at = new BlockPos(x, y, z);
            if (level.isEmptyBlock(at) && level.isEmptyBlock(at.below())) {
                if (ManaPodBlock.canHang(level, at)) {
                    // placed half grown, then grown once more
                    int age = Math.min(ManaPodBlock.RIPE, 3 + random.nextInt(5));
                    level.setBlock(at, ModBlocks.MANA_POD.get().defaultBlockState().setValue(ManaPodBlock.AGE, age),
                            Block.UPDATE_CLIENTS);
                    if (level.getBlockEntity(at) instanceof ManaPodBlockEntity pod) {
                        pod.setAspect(ManaPodBlockEntity.ripened(level, at, null, age, random));
                    }
                    return true;
                }
            } else {
                x = startX + random.nextInt(4) - random.nextInt(4);
                z = startZ + random.nextInt(4) - random.nextInt(4);
            }
        }
        return false;
    }
}
