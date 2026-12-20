package me.moonscenty.thaumicrekindled.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

// original blue_magical_forest: the old blue grass and leaves
public record BlueForestModifier(HolderSet<Biome> biomes) implements BiomeModifier {
    public static final MapCodec<BlueForestModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(BlueForestModifier::biomes))
            .apply(instance, BlueForestModifier::new));
    public static final int GRASS = 0x66AACC;
    public static final int FOLIAGE = 0x77CCEE;

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.MODIFY && biomes.contains(biome) && ThaumicRekindledConfig.BLUE_MAGICAL_FOREST.get()) {
            builder.getSpecialEffects().grassColorOverride(GRASS).foliageColorOverride(FOLIAGE);
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return ModFeatures.BLUE_FOREST.get();
    }
}
