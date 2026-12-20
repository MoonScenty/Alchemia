package me.moonscenty.thaumicrekindled.worldgen;

import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.aura.node.NodeGeneration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

// TC4 generateSurface: a node over each scattered feature, else 1 in 36 a wild one; then in the overworld one of
// mound (1 in 150), ring (1 in 66) or hilltop stones (1 in 40), and a totem if nothing else came of the chunk
public class SurfaceFeature extends Feature<NoneFeatureConfiguration> {
    // the original's MapGenScatteredFeature
    private static final Set<ResourceKey<Structure>> TEMPLES = Set.of(BuiltinStructures.DESERT_PYRAMID,
            BuiltinStructures.JUNGLE_TEMPLE, BuiltinStructures.SWAMP_HUT);

    public SurfaceFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        boolean made = WorldgenSwitch.Setting.AURA_NODES.on() && aura(level, random, origin);
        if (!WorldgenSwitch.Setting.STRUCTURES.on() || level.getLevel().dimension() != Level.OVERWORLD
                || context.chunkGenerator() instanceof FlatLevelSource) {
            return made;
        }
        int x = origin.getX() + random.nextInt(16);
        int z = origin.getZ() + random.nextInt(16);
        // original getHeightValue counts only light-blocking blocks, so grass, flowers and snow are skipped
        BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        ChunkGenerator generator = context.chunkGenerator();
        NoneFeatureConfiguration none = NoneFeatureConfiguration.INSTANCE;
        if (random.nextInt(150) == 0) {
            made |= ModFeatures.MOUND.get().place(none, level, generator, random, top);
        } else if (random.nextInt(66) == 0) {
            made |= ModFeatures.ELDRITCH_RING.get().place(none, level, generator, random, top);
        } else if (random.nextInt(40) == 0) {
            made |= ModFeatures.HILLTOP_STONES.get().place(none, level, generator, random, top);
        }
        // original generateTotem: only on new land
        if (!made && !WorldgenSwitch.regenerating() && random.nextInt(NodeGeneration.nodeRarity() * 10) == 0) {
            int tx = origin.getX() + random.nextInt(16);
            int tz = origin.getZ() + random.nextInt(16);
            made = ModFeatures.OBSIDIAN_TOTEM.get().place(none, level, generator, random,
                    new BlockPos(tx, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, tx, tz), tz));
        }
        return made;
    }

    private static boolean aura(WorldGenLevel level, RandomSource random, BlockPos origin) {
        BlockPos temple = templeIn(level, origin);
        if (temple != null) {
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, temple.getX(), temple.getZ()) + 3;
            NodeGeneration.createRandomNodeAt(level, new BlockPos(temple.getX(), y, temple.getZ()), random, false,
                    false, false);
            // original: the wild-node step after it answers false, so a totem may still come of this chunk
            return false;
        }
        return wild(level, random, origin);
    }

    // original generateWildNodes
    private static boolean wild(WorldGenLevel level, RandomSource random, BlockPos origin) {
        if (random.nextInt(NodeGeneration.nodeRarity()) != 0) {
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
