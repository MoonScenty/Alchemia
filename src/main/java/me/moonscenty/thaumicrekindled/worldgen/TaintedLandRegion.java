package me.moonscenty.thaumicrekindled.worldgen;

import java.util.function.Consumer;

import com.mojang.datafixers.util.Pair;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;

// Vanilla layout with tainted land where plains would be, plains being the land both of the original's
// climates share; the region's weight is in the config.
public class TaintedLandRegion extends Region {
    public TaintedLandRegion(int weight) {
        super(ThaumicRekindled.id("tainted_land"), RegionType.OVERWORLD, weight);
    }

    @Override
    public void addBiomes(Registry<Biome> registry,
            Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        addModifiedVanillaOverworldBiomes(mapper, builder -> builder.replaceBiome(Biomes.PLAINS,
                ModBiomes.TAINTED_LAND));
    }
}
