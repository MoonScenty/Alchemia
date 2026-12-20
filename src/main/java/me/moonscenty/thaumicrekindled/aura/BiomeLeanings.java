package me.moonscenty.thaumicrekindled.aura;

import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.Tags;

// TC4 BiomeHandler: aura level and aspect per biome type, by the tags that stand in for its types
public final class BiomeLeanings {
    public static final int ORDINARY = 100;

    public record Leaning(TagKey<Biome> where, int level, @Nullable Holder<Aspect> aspect) {
    }

    public static final List<Leaning> ALL = List.of(
            new Leaning(Tags.Biomes.IS_AQUATIC, 100, ModAspects.WATER),
            new Leaning(BiomeTags.IS_OCEAN, 120, ModAspects.WATER),
            new Leaning(BiomeTags.IS_RIVER, 100, ModAspects.WATER),
            new Leaning(Tags.Biomes.IS_WET, 80, ModAspects.WATER),
            new Leaning(Tags.Biomes.IS_HOT, 100, ModAspects.FIRE),
            new Leaning(Tags.Biomes.IS_DESERT, 100, ModAspects.FIRE),
            new Leaning(BiomeTags.IS_NETHER, 120, ModAspects.FIRE),
            new Leaning(BiomeTags.IS_BADLANDS, 80, ModAspects.FIRE),
            new Leaning(Tags.Biomes.IS_DENSE_VEGETATION, 100, ModAspects.ORDER),
            new Leaning(Tags.Biomes.IS_SNOWY, 80, ModAspects.ORDER),
            new Leaning(Tags.Biomes.IS_COLD, 80, ModAspects.ORDER),
            new Leaning(Tags.Biomes.IS_ICY, 100, ModAspects.ORDER),
            new Leaning(Tags.Biomes.IS_MUSHROOM, 140, ModAspects.ORDER),
            new Leaning(Tags.Biomes.IS_CONIFEROUS_TREE, 100, ModAspects.EARTH),
            new Leaning(Tags.Biomes.IS_FOREST, 120, ModAspects.EARTH),
            new Leaning(Tags.Biomes.IS_SANDY, 80, ModAspects.EARTH),
            new Leaning(BiomeTags.IS_BEACH, 80, ModAspects.EARTH),
            new Leaning(BiomeTags.IS_SAVANNA, 80, ModAspects.AIR),
            new Leaning(BiomeTags.IS_MOUNTAIN, 100, ModAspects.AIR),
            new Leaning(BiomeTags.IS_HILL, 120, ModAspects.AIR),
            new Leaning(Tags.Biomes.IS_PLAINS, 80, ModAspects.AIR),
            new Leaning(Tags.Biomes.IS_DRY, 80, ModAspects.ENTROPY),
            new Leaning(Tags.Biomes.IS_SPARSE_VEGETATION, 80, ModAspects.ENTROPY),
            new Leaning(Tags.Biomes.IS_SWAMP, 120, ModAspects.ENTROPY),
            new Leaning(Tags.Biomes.IS_WASTELAND, 80, ModAspects.ENTROPY),
            new Leaning(BiomeTags.IS_JUNGLE, 100, ModAspects.PLANT),
            new Leaning(Tags.Biomes.IS_LUSH, 100, ModAspects.PLANT),
            new Leaning(Tags.Biomes.IS_MAGICAL, 100, null),
            new Leaning(BiomeTags.IS_END, 80, ModAspects.VOID),
            new Leaning(Tags.Biomes.IS_SPOOKY, 80, ModAspects.SOUL),
            new Leaning(Tags.Biomes.IS_DEAD, 50, ModAspects.DEATH));

    private BiomeLeanings() {
    }

    private static List<Leaning> of(Holder<Biome> biome) {
        return ALL.stream().filter(leaning -> biome.is(leaning.where())).toList();
    }

    // original getBiomeAura: the mean over the biome's types, 100 when it has none
    public static int aura(Holder<Biome> biome) {
        List<Leaning> found = of(biome);
        return found.isEmpty() ? ORDINARY : found.stream().mapToInt(Leaning::level).sum() / found.size();
    }

    // original getRandomBiomeTag: one of the biome's types at random; magical land has none
    @Nullable
    public static Holder<Aspect> anyOf(Holder<Biome> biome, RandomSource random) {
        List<Leaning> found = of(biome);
        return found.isEmpty() ? null : found.get(random.nextInt(found.size())).aspect();
    }
}
