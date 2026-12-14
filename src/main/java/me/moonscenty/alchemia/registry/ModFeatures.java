package me.moonscenty.alchemia.registry;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.worldgen.InfusedStoneFeature;
import me.moonscenty.alchemia.worldgen.SurfaceFeature;
import me.moonscenty.alchemia.worldgen.BigTreeTrunkPlacer;
import me.moonscenty.alchemia.worldgen.SilverwoodTrunkPlacer;
import me.moonscenty.alchemia.worldgen.SphereFoliagePlacer;
import me.moonscenty.alchemia.worldgen.NodeInTreeDecorator;
import me.moonscenty.alchemia.worldgen.UndergrowthDecorator;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, Alchemia.MODID);

    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACERS = DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, Alchemia.MODID);
    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACERS = DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE, Alchemia.MODID);

    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<BigTreeTrunkPlacer>> BIG_TREE_TRUNK = TRUNK_PLACERS.register("big_tree",
            () -> new TrunkPlacerType<>(BigTreeTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<SilverwoodTrunkPlacer>> SILVERWOOD_TRUNK = TRUNK_PLACERS.register("silverwood",
            () -> new TrunkPlacerType<>(SilverwoodTrunkPlacer.CODEC));
    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<SphereFoliagePlacer>> SPHERE_FOLIAGE = FOLIAGE_PLACERS.register("sphere",
            () -> new FoliagePlacerType<>(SphereFoliagePlacer.CODEC));

    public static final DeferredRegister<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>> PLACEMENTS =
            DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, Alchemia.MODID);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>,
            net.minecraft.world.level.levelgen.placement.PlacementModifierType<me.moonscenty.alchemia.worldgen.BelowSurfacePlacement>> BELOW_SURFACE =
            PLACEMENTS.register("below_surface", () -> () -> me.moonscenty.alchemia.worldgen.BelowSurfacePlacement.CODEC);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>,
            net.minecraft.world.level.levelgen.placement.PlacementModifierType<me.moonscenty.alchemia.worldgen.WorldgenSwitch>> WORLDGEN_SWITCH =
            PLACEMENTS.register("worldgen_switch", () -> () -> me.moonscenty.alchemia.worldgen.WorldgenSwitch.CODEC);
    public static final DeferredHolder<net.minecraft.world.level.levelgen.placement.PlacementModifierType<?>,
            net.minecraft.world.level.levelgen.placement.PlacementModifierType<me.moonscenty.alchemia.worldgen.AroundHeightPlacement>> AROUND_HEIGHT =
            PLACEMENTS.register("around_height", () -> () -> me.moonscenty.alchemia.worldgen.AroundHeightPlacement.CODEC);

    public static final DeferredRegister<TreeDecoratorType<?>> TREE_DECORATORS = DeferredRegister.create(Registries.TREE_DECORATOR_TYPE, Alchemia.MODID);
    public static final DeferredHolder<TreeDecoratorType<?>, TreeDecoratorType<UndergrowthDecorator>> UNDERGROWTH = TREE_DECORATORS.register("undergrowth",
            () -> new TreeDecoratorType<>(UndergrowthDecorator.CODEC));
    public static final DeferredHolder<TreeDecoratorType<?>, TreeDecoratorType<NodeInTreeDecorator>> NODE_IN_TREE = TREE_DECORATORS.register("node_in_tree",
            () -> new TreeDecoratorType<>(NodeInTreeDecorator.CODEC));
    public static final DeferredHolder<TreeDecoratorType<?>, TreeDecoratorType<me.moonscenty.alchemia.worldgen.SpiderNestDecorator>> SPIDER_NEST =
            TREE_DECORATORS.register("spider_nest",
                    () -> new TreeDecoratorType<>(me.moonscenty.alchemia.worldgen.SpiderNestDecorator.CODEC));

    public static final DeferredRegister<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.BiomeModifier>> BIOME_MODIFIERS =
            DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Alchemia.MODID);
    public static final DeferredHolder<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.BiomeModifier>,
            com.mojang.serialization.MapCodec<me.moonscenty.alchemia.worldgen.HalloweenSpawnsModifier>> HALLOWEEN_SPAWNS =
            BIOME_MODIFIERS.register("halloween_spawns", () -> me.moonscenty.alchemia.worldgen.HalloweenSpawnsModifier.CODEC);
    public static final DeferredHolder<com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.world.BiomeModifier>,
            com.mojang.serialization.MapCodec<me.moonscenty.alchemia.worldgen.BlueForestModifier>> BLUE_FOREST =
            BIOME_MODIFIERS.register("blue_forest", () -> me.moonscenty.alchemia.worldgen.BlueForestModifier.CODEC);

    public static final DeferredHolder<Feature<?>, InfusedStoneFeature> INFUSED_STONE = FEATURES.register("infused_stone",
            () -> new InfusedStoneFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, me.moonscenty.alchemia.worldgen.EldritchRingFeature> ELDRITCH_RING =
            FEATURES.register("eldritch_ring",
                    () -> new me.moonscenty.alchemia.worldgen.EldritchRingFeature(NoneFeatureConfiguration.CODEC));
    public static final net.neoforged.neoforge.registries.DeferredRegister<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.chunk.ChunkGenerator>> CHUNK_GENERATORS =
            net.neoforged.neoforge.registries.DeferredRegister.create(
                    net.minecraft.core.registries.Registries.CHUNK_GENERATOR, me.moonscenty.alchemia.Alchemia.MODID);
    public static final DeferredHolder<com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.chunk.ChunkGenerator>, com.mojang.serialization.MapCodec<me.moonscenty.alchemia.outer.OuterLandsChunkGenerator>> OUTER_LANDS =
            CHUNK_GENERATORS.register("outer_lands", () -> me.moonscenty.alchemia.outer.OuterLandsChunkGenerator.CODEC);
    public static final DeferredHolder<Feature<?>, me.moonscenty.alchemia.worldgen.MoundFeature> MOUND =
            FEATURES.register("mound",
                    () -> new me.moonscenty.alchemia.worldgen.MoundFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, SurfaceFeature> SURFACE = FEATURES.register("surface",
            () -> new SurfaceFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, me.moonscenty.alchemia.worldgen.ManaPodFeature> MANA_POD =
            FEATURES.register("mana_pod",
                    () -> new me.moonscenty.alchemia.worldgen.ManaPodFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, me.moonscenty.alchemia.worldgen.HilltopStonesFeature>
            HILLTOP_STONES = FEATURES.register("hilltop_stones",
                    () -> new me.moonscenty.alchemia.worldgen.HilltopStonesFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, me.moonscenty.alchemia.worldgen.ObsidianTotemFeature>
            OBSIDIAN_TOTEM = FEATURES.register("obsidian_totem",
                    () -> new me.moonscenty.alchemia.worldgen.ObsidianTotemFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, me.moonscenty.alchemia.worldgen.TaintedLandFloorFeature>
            TAINTED_LAND_FIBRES = FEATURES.register("tainted_land_fibres",
                    () -> new me.moonscenty.alchemia.worldgen.TaintedLandFloorFeature(NoneFeatureConfiguration.CODEC));
    public static final DeferredHolder<Feature<?>, me.moonscenty.alchemia.worldgen.MagicalForestFloorFeature>
            VISHROOMS_BY_TREES = FEATURES.register("vishrooms_by_trees",
                    () -> new me.moonscenty.alchemia.worldgen.MagicalForestFloorFeature(NoneFeatureConfiguration.CODEC));
}
