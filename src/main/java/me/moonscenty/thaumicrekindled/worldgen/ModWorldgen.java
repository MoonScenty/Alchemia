package me.moonscenty.thaumicrekindled.worldgen;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.feature.configurations.RandomFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomBooleanFeatureConfiguration;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.data.worldgen.features.MiscOverworldFeatures;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.ReplaceBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModWorldgen {
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_AMBER = configured("ore_amber");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_CINNABAR = configured("ore_cinnabar");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_INFUSED_STONE = configured("ore_infused_stone");

    public static final ResourceKey<ConfiguredFeature<?, ?>> CINDERPEARL_PATCH = configured("cinderpearl_patch");
    public static final ResourceKey<PlacedFeature> CINDERPEARL_PATCH_PLACED = placed("cinderpearl_patch");
    public static final ResourceKey<BiomeModifier> ADD_CINDERPEARL = biomeModifier("add_cinderpearl");

    public static final ResourceKey<ConfiguredFeature<?, ?>> GREATWOOD_TREE = configured("greatwood_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> WILD_GREATWOOD_TREE = configured("wild_greatwood_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERWOOD_TREE = configured("silverwood_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TALL_SILVERWOOD_TREE = configured("tall_silverwood_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAPLING_SILVERWOOD_TREE = configured("sapling_silverwood_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> BIG_MAGIC_TREE = configured("big_magic_tree");

    public static final ResourceKey<PlacedFeature> GREATWOOD_TREE_PLACED = placed("greatwood_tree");
    public static final ResourceKey<PlacedFeature> SOME_GREATWOOD_TREE_PLACED = placed("some_greatwood_tree");
    public static final ResourceKey<PlacedFeature> LITTLE_GREATWOOD_TREE_PLACED = placed("little_greatwood_tree");
    public static final ResourceKey<PlacedFeature> SILVERWOOD_TREE_PLACED = placed("silverwood_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SURFACE = configured("surface");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ELDRITCH_RING = configured("eldritch_ring");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MOUND = configured("mound");
    public static final ResourceKey<PlacedFeature> SURFACE_PLACED = placed("surface");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANA_PODS = configured("mana_pods");
    public static final ResourceKey<PlacedFeature> MANA_PODS_PLACED = placed("mana_pods");
    public static final ResourceKey<ConfiguredFeature<?, ?>> HILLTOP_STONES = configured("hilltop_stones");
    public static final ResourceKey<ConfiguredFeature<?, ?>> OBSIDIAN_TOTEM = configured("obsidian_totem");
    public static final ResourceKey<PlacedFeature> ORE_AMBER_PLACED = placed("ore_amber");
    public static final ResourceKey<PlacedFeature> ORE_CINNABAR_PLACED = placed("ore_cinnabar");
    public static final ResourceKey<PlacedFeature> ORE_INFUSED_STONE_PLACED = placed("ore_infused_stone");

    public static final ResourceKey<ConfiguredFeature<?, ?>> MAGICAL_FOREST_TREES = configured("magical_forest_trees");
    public static final ResourceKey<PlacedFeature> MAGICAL_FOREST_TREES_PLACED = placed("magical_forest_trees");
    public static final ResourceKey<PlacedFeature> MAGICAL_FOREST_ROCKS_PLACED = placed("magical_forest_rocks");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAGICAL_FOREST_MUSHROOMS =
            configured("magical_forest_mushrooms");
    public static final ResourceKey<PlacedFeature> MAGICAL_FOREST_MUSHROOMS_PLACED = placed("magical_forest_mushrooms");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAGICAL_FOREST_FLOWERS = configured("magical_forest_flowers");
    public static final ResourceKey<PlacedFeature> MAGICAL_FOREST_FLOWERS_PLACED = placed("magical_forest_flowers");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAGICAL_FOREST_GRASS = configured("magical_forest_grass");
    public static final ResourceKey<PlacedFeature> MAGICAL_FOREST_GRASS_PLACED = placed("magical_forest_grass");
    public static final ResourceKey<PlacedFeature> MAGICAL_FOREST_LILIES_PLACED = placed("magical_forest_lilies");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEW_BROWN_MUSHROOMS = configured("few_brown_mushrooms");
    public static final ResourceKey<PlacedFeature> MAGICAL_FOREST_BROWN_MUSHROOMS_PLACED =
            placed("magical_forest_brown_mushrooms");
    public static final ResourceKey<ConfiguredFeature<?, ?>> FEW_RED_MUSHROOMS = configured("few_red_mushrooms");
    public static final ResourceKey<PlacedFeature> MAGICAL_FOREST_RED_MUSHROOMS_PLACED =
            placed("magical_forest_red_mushrooms");
    public static final ResourceKey<ConfiguredFeature<?, ?>> VISHROOMS_BY_TREES = configured("vishrooms_by_trees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TAINTED_LAND_TREES = configured("tainted_land_trees");
    public static final ResourceKey<PlacedFeature> TAINTED_LAND_TREES_PLACED = placed("tainted_land_trees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TAINT_BLOB = configured("taint_blob");
    public static final ResourceKey<PlacedFeature> TAINT_BLOB_PLACED = placed("taint_blob");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TAINTED_LAND_FIBRES = configured("tainted_land_fibres");
    public static final ResourceKey<PlacedFeature> TAINTED_LAND_FIBRES_PLACED = placed("tainted_land_fibres");
    public static final ResourceKey<ConfiguredFeature<?, ?>> TAINTED_LAND_GRASS = configured("tainted_land_grass");
    public static final ResourceKey<PlacedFeature> TAINTED_LAND_GRASS_PLACED = placed("tainted_land_grass");
    public static final ResourceKey<PlacedFeature> VISHROOMS_BY_TREES_PLACED = placed("vishrooms_by_trees");

    public static final ResourceKey<BiomeModifier> ADD_ORES = biomeModifier("add_ores");
    public static final ResourceKey<BiomeModifier> ADD_SURFACE = biomeModifier("add_surface");
    public static final ResourceKey<BiomeModifier> ADD_GREATWOOD = biomeModifier("add_greatwood");
    public static final ResourceKey<BiomeModifier> ADD_SOME_GREATWOOD = biomeModifier("add_some_greatwood");
    public static final ResourceKey<BiomeModifier> ADD_LITTLE_GREATWOOD = biomeModifier("add_little_greatwood");
    public static final ResourceKey<BiomeModifier> ADD_SILVERWOOD = biomeModifier("add_silverwood");
    public static final ResourceKey<BiomeModifier> SPAWN_ANGRY_ZOMBIES = biomeModifier("spawn_angry_zombies");
    public static final ResourceKey<BiomeModifier> SPAWN_FIREBATS = biomeModifier("spawn_firebats");
    public static final ResourceKey<BiomeModifier> SPAWN_HALLOWEEN_FIREBATS = biomeModifier("spawn_halloween_firebats");
    public static final ResourceKey<BiomeModifier> BLUE_FOREST = biomeModifier("blue_forest");
    public static final ResourceKey<BiomeModifier> SPAWN_WISPS = biomeModifier("spawn_wisps");
    public static final ResourceKey<BiomeModifier> SPAWN_PECHS = biomeModifier("spawn_pechs");

    public static void bootstrapConfigured(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // original's ores are single blocks, and only in plain stone
        BlockMatchTest stone = new BlockMatchTest(Blocks.STONE);
        BlockMatchTest deepslate = new BlockMatchTest(Blocks.DEEPSLATE);
        context.register(ORE_AMBER, new ConfiguredFeature<>(Feature.REPLACE_SINGLE_BLOCK, new ReplaceBlockConfiguration(List.of(
                OreConfiguration.target(stone, ModBlocks.AMBER_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslate, ModBlocks.DEEPSLATE_AMBER_ORE.get().defaultBlockState())))));
        context.register(ORE_CINNABAR, new ConfiguredFeature<>(Feature.REPLACE_SINGLE_BLOCK, new ReplaceBlockConfiguration(List.of(
                OreConfiguration.target(stone, ModBlocks.CINNABAR_ORE.get().defaultBlockState()),
                OreConfiguration.target(deepslate, ModBlocks.DEEPSLATE_CINNABAR_ORE.get().defaultBlockState())))));

        // greatwood 12-22 tall with several leaf balls; silverwood 7-10 tall with one tall canopy
        context.register(GREATWOOD_TREE, new ConfiguredFeature<>(Feature.TREE, greatwood().build()));
        // original: one wild greatwood in 8 shelters a spider nest, never one grown from a sapling
        context.register(WILD_GREATWOOD_TREE, new ConfiguredFeature<>(Feature.TREE, greatwood()
                .decorators(List.of(new SpiderNestDecorator(1.0F / 8.0F))).build()));
        // original's silverwood is 7-10 tall, 8-12 inside the magical forest, 7-11 from a sapling and flowerless
        context.register(SILVERWOOD_TREE, silverwood(new SilverwoodTrunkPlacer(7, 3, 0), true));
        context.register(TALL_SILVERWOOD_TREE, silverwood(new SilverwoodTrunkPlacer(8, 4, 0), true));
        context.register(SAPLING_SILVERWOOD_TREE, silverwood(new SilverwoodTrunkPlacer(7, 4, 0), false));

        // original's big magic tree: fancy-oak growth, 11-22 to the crown, leaf balls three layers deep
        context.register(BIG_MAGIC_TREE, new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new BigTreeTrunkPlacer(9, 11, 0, new BigTreeTrunkPlacer.Shape(1, 0.6618, 0.381, 1.0, List.of(1.0), 3,
                        true, 2)),
                BlockStateProvider.simple(Blocks.OAK_LEAVES),
                new net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer(ConstantInt.of(2),
                        ConstantInt.of(2), 2),
                new TwoLayersFeatureSize(0, 0, 0, java.util.OptionalInt.of(4))).ignoreVines().build()));

        context.register(CINDERPEARL_PATCH, new ConfiguredFeature<>(Feature.FLOWER, FeatureUtils.simpleRandomPatchConfiguration(18,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(BlockStateProvider.simple(ModBlocks.CINDERPEARL.get()))))));

        context.register(SURFACE, new ConfiguredFeature<>(ModFeatures.SURFACE.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(ELDRITCH_RING, new ConfiguredFeature<>(ModFeatures.ELDRITCH_RING.get(),
                NoneFeatureConfiguration.INSTANCE));
        context.register(MOUND, new ConfiguredFeature<>(ModFeatures.MOUND.get(), NoneFeatureConfiguration.INSTANCE));
        context.register(MANA_PODS, new ConfiguredFeature<>(ModFeatures.MANA_POD.get(),
                NoneFeatureConfiguration.INSTANCE));
        context.register(HILLTOP_STONES, new ConfiguredFeature<>(ModFeatures.HILLTOP_STONES.get(),
                NoneFeatureConfiguration.INSTANCE));
        context.register(OBSIDIAN_TOTEM, new ConfiguredFeature<>(ModFeatures.OBSIDIAN_TOTEM.get(),
                NoneFeatureConfiguration.INSTANCE));

        // mostly big magic trees; 1 in 10 of the rest greatwood, 1 in 14 overall silverwood
        HolderGetter<ConfiguredFeature<?, ?>> features = context.lookup(Registries.CONFIGURED_FEATURE);
        context.register(MAGICAL_FOREST_TREES, new ConfiguredFeature<>(Feature.RANDOM_SELECTOR,
                new RandomFeatureConfiguration(List.of(
                        new WeightedPlacedFeature(PlacementUtils.inlinePlaced(
                                features.getOrThrow(TALL_SILVERWOOD_TREE),
                                PlacementUtils.filteredByBlockSurvival(ModBlocks.SILVERWOOD.sapling().get())),
                                1.0F / 14.0F),
                        new WeightedPlacedFeature(PlacementUtils.inlinePlaced(
                                features.getOrThrow(WILD_GREATWOOD_TREE),
                                PlacementUtils.filteredByBlockSurvival(ModBlocks.GREATWOOD.sapling().get())),
                                0.1F)),
                        PlacementUtils.inlinePlaced(
                                features.getOrThrow(BIG_MAGIC_TREE),
                                PlacementUtils.filteredByBlockSurvival(Blocks.OAK_SAPLING)))));
        context.register(MAGICAL_FOREST_MUSHROOMS, new ConfiguredFeature<>(Feature.RANDOM_BOOLEAN_SELECTOR,
                new RandomBooleanFeatureConfiguration(
                        PlacementUtils.inlinePlaced(features.getOrThrow(
                                TreeFeatures.HUGE_BROWN_MUSHROOM)),
                        PlacementUtils.inlinePlaced(features.getOrThrow(
                                TreeFeatures.HUGE_RED_MUSHROOM)))));
        // original BiomeGenMagicalForest: only the nine red_flower kinds, 64 tries a patch
        var flowers = net.minecraft.util.random.SimpleWeightedRandomList.<net.minecraft.world.level.block.state.BlockState>builder();
        for (Block flower : new Block[] {Blocks.POPPY, Blocks.BLUE_ORCHID, Blocks.ALLIUM, Blocks.AZURE_BLUET,
                Blocks.RED_TULIP, Blocks.ORANGE_TULIP, Blocks.WHITE_TULIP, Blocks.PINK_TULIP, Blocks.OXEYE_DAISY}) {
            flowers.add(flower.defaultBlockState(), 1);
        }
        context.register(MAGICAL_FOREST_FLOWERS, new ConfiguredFeature<>(Feature.FLOWER, patch(64,
                new net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider(flowers))));
        // original WorldGenTallGrass: 128 tries, a fern patch one time in four
        context.register(MAGICAL_FOREST_GRASS, new ConfiguredFeature<>(Feature.RANDOM_SELECTOR,
                new RandomFeatureConfiguration(List.of(new WeightedPlacedFeature(PlacementUtils.inlinePlaced(
                        Feature.RANDOM_PATCH, patch(128, BlockStateProvider.simple(Blocks.FERN))), 0.25F)),
                        PlacementUtils.inlinePlaced(Feature.RANDOM_PATCH,
                                patch(128, BlockStateProvider.simple(Blocks.SHORT_GRASS))))));
        context.register(FEW_BROWN_MUSHROOMS, new ConfiguredFeature<>(Feature.RANDOM_PATCH,
                patch(64, BlockStateProvider.simple(Blocks.BROWN_MUSHROOM))));
        context.register(FEW_RED_MUSHROOMS, new ConfiguredFeature<>(Feature.RANDOM_PATCH,
                patch(64, BlockStateProvider.simple(Blocks.RED_MUSHROOM))));
        context.register(VISHROOMS_BY_TREES, new ConfiguredFeature<>(ModFeatures.VISHROOMS_BY_TREES.get(),
                NoneFeatureConfiguration.INSTANCE));

        // original BiomeGenTaint: a big magic tree 1 in 8, otherwise the plain oak or 1 in 10 the big oak
        context.register(TAINTED_LAND_TREES, new ConfiguredFeature<>(Feature.RANDOM_SELECTOR,
                new RandomFeatureConfiguration(List.of(
                        new WeightedPlacedFeature(PlacementUtils.inlinePlaced(
                                features.getOrThrow(BIG_MAGIC_TREE),
                                PlacementUtils.filteredByBlockSurvival(Blocks.OAK_SAPLING)),
                                1.0F / 8.0F),
                        new WeightedPlacedFeature(PlacementUtils.inlinePlaced(
                                features.getOrThrow(TreeFeatures.FANCY_OAK),
                                PlacementUtils.filteredByBlockSurvival(Blocks.OAK_SAPLING)),
                                0.1F)),
                        PlacementUtils.inlinePlaced(
                                features.getOrThrow(TreeFeatures.OAK),
                                PlacementUtils.filteredByBlockSurvival(Blocks.OAK_SAPLING)))));
        context.register(TAINT_BLOB, new ConfiguredFeature<>(Feature.FOREST_ROCK,
                new net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration(
                        ModBlocks.TAINT_CRUST.get().defaultBlockState())));
        context.register(TAINTED_LAND_FIBRES, new ConfiguredFeature<>(ModFeatures.TAINTED_LAND_FIBRES.get(),
                NoneFeatureConfiguration.INSTANCE));
        // original grassPerChunk 2, each a 1.7.10 tall grass patch of 128 tries
        context.register(TAINTED_LAND_GRASS, new ConfiguredFeature<>(Feature.RANDOM_PATCH,
                FeatureUtils.simplePatchConfiguration(Feature.SIMPLE_BLOCK,
                        new SimpleBlockConfiguration(BlockStateProvider.simple(Blocks.SHORT_GRASS)), List.of(), 128)));

        context.register(ORE_INFUSED_STONE, new ConfiguredFeature<>(ModFeatures.INFUSED_STONE.get(),
                NoneFeatureConfiguration.INSTANCE));
    }

    private static TreeConfiguration.TreeConfigurationBuilder greatwood() {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(ModBlocks.GREATWOOD.log().get()),
                // original: 11-21 high, the big-tree crown grown twice, the second wider and stacked on top
                new BigTreeTrunkPlacer(11, 10, 0, new BigTreeTrunkPlacer.Shape(2, 0.618, 0.38, 0.9,
                        List.of(1.2, 1.66), 4, false, 0)),
                BlockStateProvider.simple(ModBlocks.GREATWOOD.leaves().get()),
                new net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer(ConstantInt.of(2),
                        ConstantInt.of(3), 3),
                new TwoLayersFeatureSize(1, 1, 2)).ignoreVines();
    }

    private static ConfiguredFeature<?, ?> silverwood(SilverwoodTrunkPlacer trunk, boolean flowers) {
        List<net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator> decorators = flowers
                ? List.of(new UndergrowthDecorator(BlockStateProvider.simple(ModBlocks.SHIMMERLEAF.get()),
                        me.moonscenty.thaumicrekindled.registry.ModTags.Blocks.SHIMMERLEAF_GROUND, 18, 8),
                        NodeInTreeDecorator.INSTANCE)
                : List.of(NodeInTreeDecorator.INSTANCE);
        return new ConfiguredFeature<>(Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(ModBlocks.SILVERWOOD.log().get()),
                trunk,
                BlockStateProvider.simple(ModBlocks.SILVERWOOD.leaves().get()),
                new SphereFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 1, 2))
                // about one silverwood in three gets a small pure node in its trunk
                .decorators(decorators)
                .ignoreVines().build());
    }

    public static void bootstrapPlaced(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);

        // original's ores: 20 amber up to 24 under the surface, 18 cinnabar at Y 0-50
        context.register(ORE_AMBER_PLACED, new PlacedFeature(configured.getOrThrow(ORE_AMBER),
                List.of(new WorldgenSwitch(WorldgenSwitch.Setting.AMBER_ORE), CountPlacement.of(20), InSquarePlacement.spread(),
                        new BelowSurfacePlacement(24))));
        context.register(ORE_CINNABAR_PLACED, new PlacedFeature(configured.getOrThrow(ORE_CINNABAR),
                List.of(new WorldgenSwitch(WorldgenSwitch.Setting.CINNABAR_ORE), CountPlacement.of(18), InSquarePlacement.spread(),
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0), VerticalAnchor.absolute(50)))));

        // original generateVegetation: cinderpearl comes with the trees, under the same setting
        context.register(CINDERPEARL_PATCH_PLACED, new PlacedFeature(configured.getOrThrow(CINDERPEARL_PATCH),
                List.of(new WorldgenSwitch(WorldgenSwitch.Setting.TREES), RarityFilter.onAverageOnceEvery(30), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));

        // original's 1 in 25 chunks times the biome's greatwood chance (1, 0.5 or 0.2), silverwood 1 in 60
        context.register(GREATWOOD_TREE_PLACED, new PlacedFeature(configured.getOrThrow(WILD_GREATWOOD_TREE),
                tree(25, ModBlocks.GREATWOOD.sapling().get())));
        context.register(SOME_GREATWOOD_TREE_PLACED, new PlacedFeature(configured.getOrThrow(WILD_GREATWOOD_TREE),
                tree(50, ModBlocks.GREATWOOD.sapling().get())));
        context.register(LITTLE_GREATWOOD_TREE_PLACED, new PlacedFeature(configured.getOrThrow(WILD_GREATWOOD_TREE),
                tree(125, ModBlocks.GREATWOOD.sapling().get())));
        context.register(SILVERWOOD_TREE_PLACED, new PlacedFeature(configured.getOrThrow(SILVERWOOD_TREE),
                tree(60, ModBlocks.SILVERWOOD.sapling().get())));

        context.register(SURFACE_PLACED, new PlacedFeature(configured.getOrThrow(SURFACE), List.of()));
        // original BiomeGenMagicalForest.decorate: ten tries a chunk
        context.register(MANA_PODS_PLACED, new PlacedFeature(configured.getOrThrow(MANA_PODS),
                List.of(net.minecraft.world.level.levelgen.placement.CountPlacement.of(10),
                        InSquarePlacement.spread(), BiomeFilter.biome())));

        // original's density
        context.register(MAGICAL_FOREST_TREES_PLACED, new PlacedFeature(configured.getOrThrow(MAGICAL_FOREST_TREES),
                VegetationPlacements.treePlacement(
                        PlacementUtils.countExtra(2, 0.1F, 1))));
        context.register(MAGICAL_FOREST_ROCKS_PLACED, new PlacedFeature(configured.getOrThrow(
                MiscOverworldFeatures.FOREST_ROCK),
                List.of(CountPlacement.of(UniformInt.of(0, 2)),
                        InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        // original's 16 tries a chunk at 1 in 40
        context.register(MAGICAL_FOREST_MUSHROOMS_PLACED, new PlacedFeature(configured.getOrThrow(
                MAGICAL_FOREST_MUSHROOMS), List.of(CountPlacement.of(16), RarityFilter.onAverageOnceEvery(40),
                        InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        // 1.7's decorator drew a height under twice the ground's (flowers: under it plus 32), so most
        // patches missed the ground; grass fell down to it, but only from above, about half the time
        context.register(MAGICAL_FOREST_FLOWERS_PLACED, new PlacedFeature(configured.getOrThrow(MAGICAL_FOREST_FLOWERS),
                List.of(CountPlacement.of(10), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP,
                        anyHeight(31), BiomeFilter.biome())));
        context.register(MAGICAL_FOREST_GRASS_PLACED, new PlacedFeature(configured.getOrThrow(MAGICAL_FOREST_GRASS),
                List.of(CountPlacement.of(12), RarityFilter.onAverageOnceEvery(2), InSquarePlacement.spread(),
                        net.minecraft.world.level.levelgen.placement.HeightmapPlacement.onHeightmap(
                                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES),
                        BiomeFilter.biome())));
        context.register(MAGICAL_FOREST_LILIES_PLACED, new PlacedFeature(configured.getOrThrow(
                net.minecraft.data.worldgen.features.VegetationFeatures.PATCH_WATERLILY),
                List.of(CountPlacement.of(6), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        anyHeight(63), BiomeFilter.biome())));
        // original mushroomsPerChunk 6: brown one in four at the ground, red one in eight at any height
        context.register(MAGICAL_FOREST_BROWN_MUSHROOMS_PLACED, new PlacedFeature(configured.getOrThrow(
                FEW_BROWN_MUSHROOMS), List.of(CountPlacement.of(6), RarityFilter.onAverageOnceEvery(4),
                        InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        context.register(MAGICAL_FOREST_RED_MUSHROOMS_PLACED, new PlacedFeature(configured.getOrThrow(
                FEW_RED_MUSHROOMS), List.of(CountPlacement.of(6), RarityFilter.onAverageOnceEvery(8),
                        InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, anyHeight(63), BiomeFilter.biome())));
        context.register(VISHROOMS_BY_TREES_PLACED, new PlacedFeature(configured.getOrThrow(VISHROOMS_BY_TREES),
                List.of(BiomeFilter.biome())));

        context.register(TAINTED_LAND_TREES_PLACED, new PlacedFeature(configured.getOrThrow(TAINTED_LAND_TREES),
                VegetationPlacements.treePlacement(PlacementUtils.countExtra(2, 0.1F, 1))));
        context.register(TAINT_BLOB_PLACED, new PlacedFeature(configured.getOrThrow(TAINT_BLOB),
                List.of(CountPlacement.of(UniformInt.of(0, 2)),
                        InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP, BiomeFilter.biome())));
        context.register(TAINTED_LAND_FIBRES_PLACED, new PlacedFeature(configured.getOrThrow(TAINTED_LAND_FIBRES),
                List.of(BiomeFilter.biome())));
        context.register(TAINTED_LAND_GRASS_PLACED, new PlacedFeature(configured.getOrThrow(TAINTED_LAND_GRASS),
                List.of(CountPlacement.of(2), InSquarePlacement.spread(), PlacementUtils.HEIGHTMAP_WORLD_SURFACE,
                        BiomeFilter.biome())));

        context.register(ORE_INFUSED_STONE_PLACED, new PlacedFeature(configured.getOrThrow(ORE_INFUSED_STONE),
                List.of(new WorldgenSwitch(WorldgenSwitch.Setting.INFUSED_STONE))));
    }

    public static void bootstrapBiomeModifiers(BootstrapContext<BiomeModifier> context) {
        HolderGetter<PlacedFeature> placed = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<Biome> biomes = context.lookup(Registries.BIOME);
        HolderSet<Biome> withOres = biomes.getOrThrow(ModTags.Biomes.HAS_ORES);

        context.register(ADD_ORES, new BiomeModifiers.AddFeaturesBiomeModifier(withOres,
                HolderSet.direct(placed.getOrThrow(ORE_AMBER_PLACED), placed.getOrThrow(ORE_CINNABAR_PLACED),
                        placed.getOrThrow(ORE_INFUSED_STONE_PLACED)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_GREATWOOD, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(ModTags.Biomes.HAS_GREATWOOD),
                HolderSet.direct(placed.getOrThrow(GREATWOOD_TREE_PLACED)), GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_SOME_GREATWOOD, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(ModTags.Biomes.HAS_SOME_GREATWOOD),
                HolderSet.direct(placed.getOrThrow(SOME_GREATWOOD_TREE_PLACED)), GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_LITTLE_GREATWOOD, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(ModTags.Biomes.HAS_LITTLE_GREATWOOD),
                HolderSet.direct(placed.getOrThrow(LITTLE_GREATWOOD_TREE_PLACED)), GenerationStep.Decoration.VEGETAL_DECORATION));
        context.register(ADD_SILVERWOOD, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(ModTags.Biomes.HAS_SILVERWOOD),
                HolderSet.direct(placed.getOrThrow(SILVERWOOD_TREE_PLACED)), GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(ADD_CINDERPEARL, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(ModTags.Biomes.HAS_CINDERPEARL),
                HolderSet.direct(placed.getOrThrow(CINDERPEARL_PATCH_PLACED)), GenerationStep.Decoration.VEGETAL_DECORATION));


        context.register(ADD_SURFACE, new BiomeModifiers.AddFeaturesBiomeModifier(biomes.getOrThrow(ModTags.Biomes.HAS_NODES),
                HolderSet.direct(placed.getOrThrow(SURFACE_PLACED)), GenerationStep.Decoration.TOP_LAYER_MODIFICATION));


        // original's spawns
        context.register(SPAWN_ANGRY_ZOMBIES, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(ModTags.Biomes.HAS_ANGRY_ZOMBIES),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        me.moonscenty.thaumicrekindled.registry.ModEntities.ANGRY_ZOMBIE.get(), 10, 1, 1)));
        context.register(SPAWN_FIREBATS, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_NETHER),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        me.moonscenty.thaumicrekindled.registry.ModEntities.FIRE_BAT.get(), 10, 1, 2)));
        context.register(BLUE_FOREST, new BlueForestModifier(HolderSet.direct(biomes.getOrThrow(ModBiomes.MAGICAL_FOREST))));
        // original: on 31 October fire bats join the angry zombies' lands
        context.register(SPAWN_HALLOWEEN_FIREBATS, new HalloweenSpawnsModifier(
                biomes.getOrThrow(ModTags.Biomes.HAS_ANGRY_ZOMBIES),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        me.moonscenty.thaumicrekindled.registry.ModEntities.FIRE_BAT.get(), 5, 1, 2)));
        context.register(SPAWN_WISPS, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(BiomeTags.IS_NETHER),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        me.moonscenty.thaumicrekindled.registry.ModEntities.WISP.get(), 5, 1, 1)));
        context.register(SPAWN_PECHS, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(
                biomes.getOrThrow(ModTags.Biomes.HAS_PECHS),
                new net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData(
                        me.moonscenty.thaumicrekindled.registry.ModEntities.PECH.get(), 10, 1, 1)));
    }

    private static List<PlacementModifier> tree(int rarity, Block sapling) {
        return List.of(new WorldgenSwitch(WorldgenSwitch.Setting.TREES), RarityFilter.onAverageOnceEvery(rarity),
                InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(0),
                PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome(), PlacementUtils.filteredByBlockSurvival(sapling));
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> configured(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ThaumicRekindled.id(name));
    }

    private static ResourceKey<PlacedFeature> placed(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, ThaumicRekindled.id(name));
    }

    // original WorldGenFlowers and its kin: tries spread seven across and three up or down
    private static net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration patch(int tries,
            BlockStateProvider block) {
        return new net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration(tries, 7, 3,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(block)));
    }

    // from the ground's height down to the bottom of the old world, or up by the given amount
    private static PlacementModifier anyHeight(int above) {
        return new AroundHeightPlacement(64, above);
    }

    private static ResourceKey<BiomeModifier> biomeModifier(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ThaumicRekindled.id(name));
    }
}
