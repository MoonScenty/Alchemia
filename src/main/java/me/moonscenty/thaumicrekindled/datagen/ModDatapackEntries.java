package me.moonscenty.thaumicrekindled.datagen;

import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.worldgen.ModWorldgen;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModDatapackEntries {
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.CONFIGURED_FEATURE, ModWorldgen::bootstrapConfigured)
            .add(Registries.PLACED_FEATURE, ModWorldgen::bootstrapPlaced)
            .add(Registries.BIOME, me.moonscenty.thaumicrekindled.worldgen.ModBiomes::bootstrap)
            .add(Registries.DIMENSION_TYPE, me.moonscenty.thaumicrekindled.outer.OuterLandsData::dimensionType)
            .add(Registries.LEVEL_STEM, me.moonscenty.thaumicrekindled.outer.OuterLandsData::levelStem)
            .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModWorldgen::bootstrapBiomeModifiers)
            .add(ModResearch.CATEGORY_KEY, ModResearchProvider::categories)
            .add(ModResearch.ENTRY_KEY, ModResearchProvider::entries)
            .add(Registries.DAMAGE_TYPE, me.moonscenty.thaumicrekindled.registry.ModDamageTypes::bootstrap)
            .add(Registries.ENCHANTMENT, me.moonscenty.thaumicrekindled.enchantment.ModEnchantments::bootstrap);

    private ModDatapackEntries() {
    }
}
