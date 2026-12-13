package me.moonscenty.alchemia.worldgen;

import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;

import me.moonscenty.alchemia.aura.node.NodeGeneration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

// TC4 generateSurface aura part: a node over each scattered feature, else 1 in 36 a wild one
public class NodeFeature extends Feature<NoneFeatureConfiguration> {
    // the original's MapGenScatteredFeature
    private static final Set<ResourceKey<Structure>> TEMPLES = Set.of(BuiltinStructures.DESERT_PYRAMID,
            BuiltinStructures.JUNGLE_TEMPLE, BuiltinStructures.SWAMP_HUT);

    public NodeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        BlockPos temple = templeIn(level, origin);
        if (temple != null) {
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, temple.getX(), temple.getZ()) + 3;
            NodeGeneration.createRandomNodeAt(level, new BlockPos(temple.getX(), y, temple.getZ()), random, false,
                    false, false);
            return true;
        }
        return wild(level, random, origin);
    }

    // original generateWildNodes
    private static boolean wild(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (random.nextInt(NodeGeneration.NODE_RARITY) != 0) {
            return false;
        }
        int x = origin.getX() + random.nextInt(16);
        int z = origin.getZ() + random.nextInt(16);
        int bottom = level.getMinBuildHeight();
        int q = firstUncovered(level, x, z);
        if (q < bottom + 2) {
            q = level.getSeaLevel() + random.nextInt(64) - 32 + firstUncovered(level, x, z);
        }
        if (q < bottom + 2) {
            q = bottom + 32 + random.nextInt(64);
        }
        if (level.isEmptyBlock(new BlockPos(x, q + 1, z))) {
            q++;
        }
        int lift = random.nextInt(4);
        BlockState above = level.getBlockState(new BlockPos(x, q + lift, z));
        if (above.isAir() || above.canBeReplaced()) {
            q += lift;
        }
        if (q >= level.getMaxBuildHeight()) {
            return false;
        }
        NodeGeneration.createRandomNodeAt(level, new BlockPos(x, q, z), random, false, false, false);
        return true;
    }

    // original Utils.getFirstUncoveredY: climbs from near the floor to the first air
    private static int firstUncovered(WorldGenLevel level, int x, int z) {
        int y = level.getMinBuildHeight() + 5;
        while (y < level.getMaxBuildHeight() - 1 && !level.isEmptyBlock(new BlockPos(x, y + 1, z))) {
            y++;
        }
        return y;
    }

    private static BlockPos templeIn(WorldGenLevel level, BlockPos origin) {
        var structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        for (Map.Entry<Structure, StructureStart> entry : level.getChunk(origin).getAllStarts().entrySet()) {
            StructureStart start = entry.getValue();
            if (start.isValid() && structures.getResourceKey(entry.getKey()).filter(TEMPLES::contains).isPresent()) {
                return start.getPieces().getFirst().getBoundingBox().getCenter();
            }
        }
        return null;
    }
}
