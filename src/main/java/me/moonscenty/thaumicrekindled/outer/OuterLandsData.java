package me.moonscenty.thaumicrekindled.outer;

import java.util.OptionalLong;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.worldgen.ModBiomes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;

public final class OuterLandsData {
    private OuterLandsData() {
    }

    public static void dimensionType(BootstrapContext<DimensionType> context) {
        context.register(OuterLands.TYPE, new DimensionType(OptionalLong.of(6000L), false, false, false, false, 1.0,
                false, false, 0, 128, 128, BlockTags.INFINIBURN_OVERWORLD, ThaumicRekindled.id("outer_lands"), 0.0F,
                new DimensionType.MonsterSettings(false, false, UniformInt.of(0, 7), 0)));
    }

    public static void levelStem(BootstrapContext<LevelStem> context) {
        var types = context.lookup(Registries.DIMENSION_TYPE);
        var biomes = context.lookup(Registries.BIOME);
        context.register(OuterLands.STEM, new LevelStem(types.getOrThrow(OuterLands.TYPE),
                new OuterLandsChunkGenerator(new FixedBiomeSource(biomes.getOrThrow(ModBiomes.ELDRITCH)))));
    }
}
