package me.moonscenty.thaumicrekindled.worldgen;

import java.util.Optional;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aura.BiomeLeanings;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;

// original ThaumcraftWorldGenerator.generateSurface: eight veins of six a chunk, in plain stone
public class InfusedStoneFeature extends Feature<NoneFeatureConfiguration> {
    private static final int VEINS = 8;
    private static final int VEIN_SIZE = 6;
    private static final CrystalType[] TYPES = CrystalType.values();

    public InfusedStoneFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos corner = context.origin();
        boolean placed = false;
        for (int i = 0; i < VEINS; i++) {
            int x = corner.getX() + random.nextInt(16);
            int z = corner.getZ() + random.nextInt(16);
            int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            BlockPos at = new BlockPos(x, random.nextInt(Math.max(5, surface - 5)), z);
            CrystalType type = pick(level, at, random);
            placed |= vein(level, context.chunkGenerator(), random, at, type);
        }
        return placed;
    }

    public static boolean vein(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos at,
            CrystalType type) {
        OreConfiguration ore = new OreConfiguration(new BlockMatchTest(Blocks.STONE),
                ModBlocks.INFUSED_STONES.get(type).get().defaultBlockState(), VEIN_SIZE);
        return Feature.ORE.place(new FeaturePlaceContext<>(Optional.empty(), level, generator, random, at, ore));
    }

    private static CrystalType pick(WorldGenLevel level, BlockPos at, RandomSource random) {
        CrystalType type = TYPES[random.nextInt(TYPES.length)];
        if (random.nextInt(3) == 0) {
            Holder<Aspect> leaning = BiomeLeanings.anyOf(level.getBiome(at), random);
            if (leaning == null) {
                return TYPES[random.nextInt(TYPES.length)];
            }
            for (CrystalType each : TYPES) {
                if (each.aspect().value() == leaning.value()) {
                    return each;
                }
            }
        }
        return type;
    }
}
