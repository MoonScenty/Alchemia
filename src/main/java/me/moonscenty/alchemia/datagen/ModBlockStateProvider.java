package me.moonscenty.alchemia.datagen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.block.CrystalBlock;
import me.moonscenty.alchemia.block.ResearchTableBlock;
import me.moonscenty.alchemia.block.taint.FluxGooBlock;
import me.moonscenty.alchemia.block.taint.TaintFibreBlock;
import me.moonscenty.alchemia.block.taint.TaintLogBlock;
import me.moonscenty.alchemia.block.EssentiaSmelterBlock;
import me.moonscenty.alchemia.block.JarBlock;
import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.StoneSet;
import me.moonscenty.alchemia.registry.WoodSet;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Alchemia.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlockWithItem(ModBlocks.AMBER_ORE);
        simpleBlockWithItem(ModBlocks.DEEPSLATE_AMBER_ORE);
        simpleBlockWithItem(ModBlocks.CINNABAR_ORE);
        simpleBlockWithItem(ModBlocks.DEEPSLATE_CINNABAR_ORE);

        ModBlocks.CRYSTALS.values().forEach(this::crystal);

        simpleBlockWithItem(ModBlocks.THAUMIUM_BLOCK);
        simpleBlockWithItem(ModBlocks.BRASS_BLOCK);
        simpleBlockWithItem(ModBlocks.VOID_METAL_BLOCK);

        ModBlocks.WOODS.forEach(this::wood);

        ModBlocks.PLANTS.forEach(this::plant);

        researchTable();
        crucible();
        tube();
        jar();
        essentiaSmelter();
        alembic();
        arcaneWorkbench();
        focalManipulator();
        bellows();
        smallDevices();
        signalDevices();
        spa();
        auraDevices();
        totems();
        arcaneWorkbenchCharger();
        nodeStabilizer();
        altar();
        taint();
        nitor();

        ModBlocks.STONE_SETS.forEach(this::stoneSet);
        simpleBlockWithItem(ModBlocks.INFUSION_SPEED_STONE);
        simpleBlockWithItem(ModBlocks.INFUSION_COST_STONE);
        simpleBlockWithItem(ModBlocks.AMBER_BLOCK.get(), models().cubeBottomTop("amber_block",
                modLoc("block/amber_block"), modLoc("block/amber_block_top"), modLoc("block/amber_block_top"))
                .renderType("translucent"));
        translucentBlock(ModBlocks.AMBER_BRICKS);
    }

    private void simpleBlockWithItem(DeferredBlock<?> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }

    private void taint() {
        spotted(ModBlocks.TAINT_CRUST, 8);
        spotted(ModBlocks.TAINT_SOIL, 16);
        spotted(ModBlocks.TAINT_ROCK, 0);
        var geyser = models().cubeColumn("taint_geyser", modLoc("block/taint_geyser_side"),
                modLoc("block/taint_geyser_top"));
        simpleBlock(ModBlocks.TAINT_GEYSER.get(), geyser);
        simpleBlockItem(ModBlocks.TAINT_GEYSER.get(), geyser);
        taintLog();
        taintFibre();
        taintFeature();
        fluxGoo();
    }

    private void nitor() {
        ModelFile flame = models().getExistingFile(modLoc("block/nitor"));
        ModBlocks.NITOR.forEach((colour, block) -> {
            simpleBlock(block.get(), flame);
            itemModels().getBuilder(ModBlocks.name(colour))
                    .parent(itemModels().getExistingFile(mcLoc("item/generated")))
                    .texture("layer0", modLoc("block/nitor"))
                    .texture("layer1", modLoc("block/nitor_core"));
        });
    }

    private static final int[][] TURNS = {{0, 0}, {90, 0}, {0, 90}, {90, 90}};

    private void spotted(DeferredBlock<? extends Block> block, int plain) {
        String name = block.getId().getPath();
        List<ConfiguredModel> looks = new ArrayList<>();
        String[] suffixes = plain == 0 ? new String[] {""} : new String[] {"", "_1", "_2"};
        for (String suffix : suffixes) {
            ModelFile model = models().cubeAll(name + suffix, modLoc("block/" + name + suffix));
            for (int[] turn : TURNS) {
                looks.add(ConfiguredModel.builder().modelFile(model).rotationX(turn[0]).rotationY(turn[1])
                        .weight(suffix.isEmpty() && plain != 0 ? plain : 1).buildLast());
            }
        }
        getVariantBuilder(block.get()).partialState().setModels(looks.toArray(ConfiguredModel[]::new));
        simpleBlockItem(block.get(), models().getExistingFile(modLoc("block/" + name)));
    }

    private void taintLog() {
        ResourceLocation top = modLoc("block/taint_log_top");
        ResourceLocation bark = modLoc("block/taint_log");
        models().cube("taint_log", top, top, bark, bark, bark, bark).texture("particle", top);
        List<ModelFile> blistered = new ArrayList<>();
        for (String spot : List.of("_1", "_2")) {
            ResourceLocation sore = modLoc("block/taint_log" + spot);
            for (Direction side : Direction.Plane.HORIZONTAL) {
                blistered.add(models().cube("taint_log" + spot + "_" + side.getName(), top, top,
                        side == Direction.NORTH ? sore : bark, side == Direction.SOUTH ? sore : bark,
                        side == Direction.EAST ? sore : bark, side == Direction.WEST ? sore : bark)
                        .texture("particle", top));
            }
        }
        for (Direction.Axis axis : Direction.Axis.values()) {
            ConfiguredModel[] looks = blistered.stream().map(model -> ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationX(axis == Direction.Axis.Y ? 0 : 90)
                    .rotationY(axis == Direction.Axis.X ? 90 : 0)
                    .buildLast()).toArray(ConfiguredModel[]::new);
            getVariantBuilder(ModBlocks.TAINT_LOG.get()).partialState()
                    .with(TaintLogBlock.AXIS, axis)
                    .setModels(looks);
        }
        simpleBlockItem(ModBlocks.TAINT_LOG.get(), models().getExistingFile(modLoc("block/taint_log")));
    }

    private void fluxGoo() {
        ResourceLocation still = modLoc("block/flux_goo_still");
        getVariantBuilder(ModBlocks.FLUX_GOO.get()).forAllStates(state -> {
            int depth = state.getValue(FluxGooBlock.LEVEL);
            int height = 2 + depth * 2;
            ModelFile model = models().getBuilder("flux_goo_" + depth)
                    .parent(models().getExistingFile(mcLoc("block/block")))
                    .texture("particle", still)
                    .texture("goo", still)
                    .renderType("translucent")
                    .element().from(0, 0, 0).to(16, height, 16)
                    .allFaces((side, face) -> face.texture("#goo").cullface(side == Direction.UP ? null : side))
                    .end();
            return ConfiguredModel.builder().modelFile(model).build();
        });
        simpleBlockItem(ModBlocks.FLUX_GOO.get(), models().getExistingFile(modLoc("block/flux_goo_7")));
    }

    // the original's blockstate: three pods, each turned a few ways
    private void taintFeature() {
        java.util.Map<Direction, int[][]> turns = java.util.Map.of(
                Direction.UP, new int[][] {{0, 0}, {0, 90}, {0, 180}},
                Direction.DOWN, new int[][] {{180, 0}, {180, 90}, {180, 180}},
                Direction.EAST, new int[][] {{90, 90}, {270, 270}},
                Direction.WEST, new int[][] {{90, 270}, {270, 90}},
                Direction.NORTH, new int[][] {{90, 0}, {270, 180}},
                Direction.SOUTH, new int[][] {{90, 180}, {270, 0}});
        getVariantBuilder(ModBlocks.TAINT_FEATURE.get()).forAllStates(state -> {
            java.util.List<ConfiguredModel> models = new java.util.ArrayList<>();
            for (int[] turn : turns.get(state.getValue(me.moonscenty.alchemia.block.taint.TaintFeatureBlock.FACING))) {
                for (int orb = 0; orb < 3; orb++) {
                    models.add(new ConfiguredModel(models().getExistingFile(modLoc("block/taint_orb_" + orb)),
                            turn[0], turn[1], false));
                }
            }
            return models.toArray(ConfiguredModel[]::new);
        });
    }

    private void taintFibre() {
        ModelFile crust = models().getExistingFile(modLoc("block/taint_fibre"));
        var builder = getMultipartBuilder(ModBlocks.TAINT_FIBRE.get());
        builder.part().modelFile(crust).addModel().condition(TaintFibreBlock.DOWN, true).end();
        builder.part().modelFile(crust).rotationX(180).addModel().condition(TaintFibreBlock.UP, true).end();
        builder.part().modelFile(crust).rotationX(90).rotationY(180).addModel().condition(TaintFibreBlock.NORTH, true).end();
        builder.part().modelFile(crust).rotationX(90).addModel().condition(TaintFibreBlock.SOUTH, true).end();
        builder.part().modelFile(crust).rotationX(270).rotationY(90).addModel().condition(TaintFibreBlock.EAST, true).end();
        builder.part().modelFile(crust).rotationX(90).rotationY(90).addModel().condition(TaintFibreBlock.WEST, true).end();
        for (int growth = 1; growth <= TaintFibreBlock.HANGING; growth++) {
            builder.part().modelFile(models().getExistingFile(modLoc("block/taint_growth_" + growth))).addModel()
                    .condition(TaintFibreBlock.GROWTH, growth).end();
        }
    }

    private void crucible() {
        simpleBlock(ModBlocks.CRUCIBLE.get(), models().getExistingFile(modLoc("block/crucible")));
    }

    private void jar() {
        for (String fill : List.of("", "_1", "_2", "_3", "_4")) {
            for (String kind : List.of("jar", "jar_labelled")) {
                models().withExistingParent("block/void_jar/" + kind + fill, modLoc("block/jar/" + kind + fill))
                        .texture("particle", modLoc("block/legacy/jar_side_void"));
            }
        }
        jar(ModBlocks.JAR.get(), "jar");
        jar(ModBlocks.VOID_JAR.get(), "void_jar");
    }

    private void jar(JarBlock jar, String folder) {
        getVariantBuilder(jar).forAllStates(state -> {
            int fill = state.getValue(JarBlock.FILL);
            String label = state.getValue(JarBlock.LABELLED) ? "jar_labelled" : "jar";
            return ConfiguredModel.builder()
                    .modelFile(models().getExistingFile(
                            modLoc("block/" + folder + "/" + label + (fill == 0 ? "" : "_" + fill))))
                    // the label faces north in the model
                    .rotationY(((int) state.getValue(JarBlock.FACING).toYRot() + 180) % 360)
                    .build();
        });
    }

    private void tube() {
        ModelFile bare = models().getBuilder("tube").texture("particle", modLoc("block/legacy/tube"));
        for (var tube : List.of(ModBlocks.TUBE, ModBlocks.TUBE_VALVE, ModBlocks.TUBE_ONEWAY, ModBlocks.TUBE_RESTRICT,
                ModBlocks.TUBE_FILTER, ModBlocks.TUBE_BUFFER)) {
            simpleBlock(tube.get(), bare);
        }
    }

    private void altar() {
        simpleBlock(ModBlocks.ARCANE_PEDESTAL.get(), models().getExistingFile(modLoc("block/pedestal")));
        simpleBlock(ModBlocks.INFUSION_MATRIX.get(), models().getExistingFile(modLoc("block/infusion_matrix")));
        outerStone();
        simpleBlock(ModBlocks.HOLE.get(), models().getExistingFile(mcLoc("block/air")));
        simpleBlock(ModBlocks.ETHEREAL_BLOOM.get(), models().getBuilder("ethereal_bloom")
                .texture("particle", modLoc("block/ethereal_bloom")));
        simpleBlock(ModBlocks.WARDING_AURA.get(), models().getExistingFile(mcLoc("block/air")));
        simpleBlock(ModBlocks.SHOCK.get(), models().getExistingFile(mcLoc("block/air")));
        simpleBlock(ModBlocks.SAPPING.get(), models().getExistingFile(mcLoc("block/air")));
        var barrier = models().withExistingParent("barrier_stone", mcLoc("block/farmland"))
                .texture("dirt", modLoc("block/arcane_stone_bricks"))
                .texture("top", modLoc("block/barrier_stone"))
                .texture("particle", modLoc("block/barrier_stone"));
        simpleBlock(ModBlocks.BARRIER_STONE.get(), barrier);
        simpleBlockItem(ModBlocks.BARRIER_STONE.get(), barrier);
        var travel = models().withExistingParent("travel_stone", mcLoc("block/farmland"))
                .texture("dirt", modLoc("block/arcane_stone_bricks"))
                .texture("top", modLoc("block/travel_stone"))
                .texture("particle", modLoc("block/travel_stone"));
        simpleBlock(ModBlocks.TRAVEL_STONE.get(), travel);
        simpleBlockItem(ModBlocks.TRAVEL_STONE.get(), travel);
    }

    private void essentiaSmelter() {
        smelter(ModBlocks.ESSENTIA_SMELTER.get(), "essentia_smelter", "smelter", mcLoc("block/furnace_top"));
        smelter(ModBlocks.THAUMIUM_SMELTER.get(), "thaumium_smelter", "thaumium_smelter",
                modLoc("block/thaumium_block"));
        smelter(ModBlocks.VOID_SMELTER.get(), "void_smelter", "void_smelter", modLoc("block/legacy/void_metal"));
        horizontalBlock(ModBlocks.SMELTER_AUX.get(), models().getExistingFile(modLoc("block/smelter_aux")));
        horizontalBlock(ModBlocks.SMELTER_VENT.get(), models().getExistingFile(modLoc("block/smelter_vent")));
    }

    private void smelter(EssentiaSmelterBlock block, String name, String faces, ResourceLocation bottom) {
        ModelFile off = models().orientableWithBottom(name, modLoc("block/" + faces + "_side"),
                modLoc("block/" + faces + "_front"), bottom, modLoc("block/smelter_top"));
        ModelFile on = models().orientableWithBottom(name + "_on", modLoc("block/" + faces + "_side"),
                modLoc("block/" + faces + "_front_on"), bottom, modLoc("block/smelter_top"));
        horizontalBlock(block, state -> state.getValue(EssentiaSmelterBlock.LIT) ? on : off);
    }

    private void drawnElsewhere(DeferredBlock<? extends Block> block, String particle) {
        simpleBlock(block.get(), models().getBuilder(block.getId().getPath()).texture("particle", modLoc(particle)));
    }

    private void alembic() {
        drawnElsewhere(ModBlocks.ALEMBIC, "item/legacy/alembic");
    }

    private void arcaneWorkbench() {
        simpleBlock(ModBlocks.ARCANE_WORKBENCH.get(), models().getExistingFile(modLoc("block/arcane_workbench")));
    }

    private void lamps() {
        lamp(ModBlocks.ARCANE_LAMP, "lamp_on", "lamp_off");
        lamp(ModBlocks.GROWTH_LAMP, "lamp_grow_on", "lamp_grow_off");
        lamp(ModBlocks.FERTILITY_LAMP, "lamp_fert_on", "lamp_fert_off");
    }

    private void lamp(DeferredBlock<me.moonscenty.alchemia.block.LampBlock> block, String lit, String dark) {
        String name = block.getId().getPath();
        var body = new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                modLoc("block/legacy/lamp"));
        var stand = new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                modLoc("block/legacy/lamp_stand"));
        var on = models().getBuilder(name + "_on").parent(body)
                .texture("side", modLoc("block/legacy/" + lit)).texture("particle", modLoc("block/legacy/" + lit));
        var off = models().getBuilder(name + "_off").parent(body)
                .texture("side", modLoc("block/legacy/" + dark)).texture("particle", modLoc("block/legacy/" + dark));
        var parts = getMultipartBuilder(block.get());
        parts.part().modelFile(on).addModel().condition(me.moonscenty.alchemia.block.LampBlock.ENABLED, true).end();
        parts.part().modelFile(off).addModel().condition(me.moonscenty.alchemia.block.LampBlock.ENABLED, false).end();
        int[][] turns = {{0, 0}, {180, 0}, {90, 180}, {90, 0}, {90, 90}, {90, 270}};
        net.minecraft.core.Direction[] faces = {net.minecraft.core.Direction.DOWN, net.minecraft.core.Direction.UP,
                net.minecraft.core.Direction.NORTH, net.minecraft.core.Direction.SOUTH,
                net.minecraft.core.Direction.WEST, net.minecraft.core.Direction.EAST};
        for (int i = 0; i < faces.length; i++) {
            parts.part().modelFile(stand).rotationX(turns[i][0]).rotationY(turns[i][1]).addModel()
                    .condition(me.moonscenty.alchemia.block.LampBlock.FACING, faces[i]).end();
        }
    }

    private void smallDevices() {
        lamps();
        simpleBlock(ModBlocks.WATER_JUG.get(), new net.neoforged.neoforge.client.model.generators.ModelFile
                .UncheckedModelFile(modLoc("block/legacy/water_jug")));
        drawnElsewhere(ModBlocks.HUNGRY_CHEST, "block/greatwood_planks");
        drawnElsewhere(ModBlocks.LAMP_LIGHT, "block/legacy/lamp_on");
    }

    private void signalDevices() {
        facingSix(ModBlocks.LEVITATOR.get(), me.moonscenty.alchemia.block.LevitatorBlock.FACING,
                me.moonscenty.alchemia.block.LevitatorBlock.ENABLED, "levitator");
        facingSix(ModBlocks.ARCANE_EAR.get(), me.moonscenty.alchemia.block.ArcaneEarBlock.FACING,
                me.moonscenty.alchemia.block.ArcaneEarBlock.ENABLED, "arcane_ear");
        var on = models().getBuilder("redstone_relay_on")
                .parent(new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                        modLoc("block/legacy/redstone_relay_on")))
                .texture("torch", mcLoc("block/redstone_torch")).texture("slab", mcLoc("block/smooth_stone"))
                .renderType("cutout");
        var off = models().getBuilder("redstone_relay_off")
                .parent(new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                        modLoc("block/legacy/redstone_relay_off")))
                .texture("torch", mcLoc("block/redstone_torch_off")).texture("slab", mcLoc("block/smooth_stone"))
                .renderType("cutout");
        getVariantBuilder(ModBlocks.REDSTONE_RELAY.get()).forAllStatesExcept(state -> {
            net.minecraft.core.Direction facing = state.getValue(me.moonscenty.alchemia.block.RedstoneRelayBlock.FACING);
            int turn = switch (facing) {
                case EAST -> 270;
                case WEST -> 90;
                case NORTH -> 180;
                default -> 0;
            };
            return net.neoforged.neoforge.client.model.generators.ConfiguredModel.builder()
                    .modelFile(state.getValue(me.moonscenty.alchemia.block.RedstoneRelayBlock.POWERED) ? on : off)
                    .rotationY(turn).build();
        }, me.moonscenty.alchemia.block.RedstoneRelayBlock.IN, me.moonscenty.alchemia.block.RedstoneRelayBlock.OUT);
    }

    private void spa() {
        simpleBlock(ModBlocks.SPA.get(), models().cube("spa", mcLoc("block/furnace_top"),
                modLoc("block/legacy/spa_top"), modLoc("block/legacy/spa_side"), modLoc("block/legacy/spa_side"),
                modLoc("block/legacy/spa_side"), modLoc("block/legacy/spa_side"))
                .texture("particle", modLoc("block/legacy/spa_side")));
        simpleBlock(ModBlocks.PURIFYING_FLUID.get(), models().getBuilder("purifying_fluid")
                .texture("particle", mcLoc("block/water_still")));
        simpleBlock(ModBlocks.LIQUID_DEATH.get(), models().getBuilder("liquid_death")
                .texture("particle", modLoc("block/legacy/liquid_death")));
    }

    private void auraDevices() {
        simpleBlock(ModBlocks.RECHARGE_PEDESTAL.get(), new net.neoforged.neoforge.client.model.generators.ModelFile
                .UncheckedModelFile(modLoc("block/legacy/recharge_pedestal")));
        var lit = new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                modLoc("block/dioptra_on"));
        var dark = new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                modLoc("block/dioptra_off"));
        getVariantBuilder(ModBlocks.DIOPTRA.get()).forAllStates(state -> net.neoforged.neoforge.client.model
                .generators.ConfiguredModel.builder()
                .modelFile(state.getValue(me.moonscenty.alchemia.block.DioptraBlock.ENABLED) ? lit : dark).build());
    }

    private void totems() {
        totem(ModBlocks.AURA_TOTEM_PUSH, "aura_totem", null);
        totem(ModBlocks.AURA_TOTEM_PULL, "aura_totem", "aura_totem_pull");
        totem(ModBlocks.AURA_TOTEM_POLE_INNER, "aura_totem_pole", null);
        totem(ModBlocks.AURA_TOTEM_POLE_OUTER, "aura_totem_pole", "aura_totem_pole_outer");
        totem(ModBlocks.AURA_TOTEM_POLE_PURE, "aura_totem_pole", "aura_totem_pole_pure");
    }

    private void totem(DeferredBlock<? extends Block> block, String model, String face) {
        var built = models().getBuilder(block.getId().getPath())
                .parent(new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                        modLoc("block/legacy/" + model)))
                .renderType("cutout_mipped");
        if (face != null) {
            built.texture("side", modLoc("block/legacy/" + face)).texture("particle", modLoc("block/legacy/" + face));
        }
        simpleBlock(block.get(), built);
    }

    private void facingSix(net.minecraft.world.level.block.Block block,
            net.minecraft.world.level.block.state.properties.DirectionProperty facingProperty,
            net.minecraft.world.level.block.state.properties.BooleanProperty enabledProperty, String model) {
        var on = new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                modLoc("block/" + model + "_on"));
        var off = new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                modLoc("block/" + model + "_off"));
        getVariantBuilder(block).forAllStates(state -> {
            int[] turn = switch (state.getValue(facingProperty)) {
                case DOWN -> new int[] {180, 0};
                case UP -> new int[] {0, 0};
                case EAST -> new int[] {90, 90};
                case WEST -> new int[] {90, 270};
                case NORTH -> new int[] {90, 0};
                case SOUTH -> new int[] {90, 180};
            };
            return net.neoforged.neoforge.client.model.generators.ConfiguredModel.builder()
                    .modelFile(state.getValue(enabledProperty) ? on : off)
                    .rotationX(turn[0]).rotationY(turn[1]).build();
        });
    }

    private void bellows() {
        drawnElsewhere(ModBlocks.BELLOWS, "block/greatwood_planks");
        drawnElsewhere(ModBlocks.CENTRIFUGE, "block/greatwood_planks");
        for (var mirror : java.util.List.of(ModBlocks.MIRROR, ModBlocks.MIRROR_ESSENTIA)) {
            String frame = mirror == ModBlocks.MIRROR ? "block/legacy/mirrorframe" : "block/legacy/mirrorframe2";
            getVariantBuilder(mirror.get()).partialState().setModels(new ConfiguredModel(
                    models().getBuilder(mirror.getId().getPath()).texture("particle", modLoc(frame))));
        }
        ModelFile grass = models().getExistingFile(mcLoc("block/grass_block"));
        ModelFile snowy = models().getExistingFile(mcLoc("block/grass_block_snow"));
        getVariantBuilder(ModBlocks.AMBIENT_GRASS.get()).forAllStates(state -> state.getValue(
                net.minecraft.world.level.block.SnowyDirtBlock.SNOWY)
                ? ConfiguredModel.builder().modelFile(snowy).build()
                : ConfiguredModel.allYRotations(grass, 0, false));
        simpleBlockItem(ModBlocks.AMBIENT_GRASS.get(), grass);
        simpleBlock(ModBlocks.STONE_TABLE.get(), models().getExistingFile(modLoc("block/table_stone")));
        simpleBlockWithItem(ModBlocks.WOODEN_TABLE.get(), models().getExistingFile(modLoc("block/table_wood")));
        getVariantBuilder(ModBlocks.GOLEM_PRESS.get()).partialState().setModels(new ConfiguredModel(
                models().getBuilder("golem_press").texture("particle", modLoc("block/legacy/base_stone"))));
        getVariantBuilder(ModBlocks.GOLEM_PRESS_PART.get()).partialState().setModels(new ConfiguredModel(
                models().getBuilder("golem_press_part").texture("particle", modLoc("block/legacy/base_metal"))));
        horizontalBlock(ModBlocks.INFERNAL_FURNACE.get(), models().getExistingFile(modLoc("block/infernal_furnace")));
        ModelFile brick = models().getBuilder("furnace_shell_brick").texture("particle", mcLoc("block/nether_bricks"));
        ModelFile obsidian = models().getBuilder("furnace_shell_obsidian").texture("particle", mcLoc("block/obsidian"));
        getVariantBuilder(ModBlocks.FURNACE_SHELL.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(me.moonscenty.alchemia.block.FurnaceShellBlock.OBSIDIAN) ? obsidian : brick)
                .build());
        for (var bore : java.util.List.of(ModBlocks.ARCANE_BORE, ModBlocks.ARCANE_BORE_BASE)) {
            getVariantBuilder(bore.get()).partialState().setModels(new ConfiguredModel(
                    models().getBuilder(bore.getId().getPath()).texture("particle", modLoc("block/greatwood_planks"))));
        }
        simpleBlock(ModBlocks.BRAIN_JAR.get(), models().getExistingFile(modLoc("block/jar/jar")));
        getVariantBuilder(ModBlocks.THAUMATORIUM.get()).partialState().setModels(new ConfiguredModel(
                models().getBuilder("thaumatorium").texture("particle", modLoc("block/brass_block"))));
        ModelFile matrix = models().getExistingFile(modLoc("block/mnemonic_matrix"));
        getVariantBuilder(ModBlocks.MNEMONIC_MATRIX.get()).forAllStates(state -> {
            Direction facing = state.getValue(me.moonscenty.alchemia.block.MnemonicMatrixBlock.FACING);
            int x = switch (facing) {
                case UP -> 180;
                case DOWN -> 0;
                default -> 90;
            };
            int y = switch (facing) {
                case WEST -> 90;
                case EAST -> 270;
                case NORTH -> 180;
                default -> 0;
            };
            return ConfiguredModel.builder().modelFile(matrix).rotationX(x).rotationY(y).build();
        });
        getVariantBuilder(ModBlocks.CRYSTALLIZER.get()).partialState().setModels(new ConfiguredModel(
                models().getBuilder("crystallizer").texture("particle", modLoc("block/greatwood_planks"))));
    }

    private void focalManipulator() {
        simpleBlock(ModBlocks.FOCAL_MANIPULATOR.get(), models().getExistingFile(modLoc("block/focal_manipulator")));
    }

    private void arcaneWorkbenchCharger() {
        drawnElsewhere(ModBlocks.ARCANE_WORKBENCH_CHARGER, "item/legacy/vis_relay");
    }

    private void nodeStabilizer() {
        drawnElsewhere(ModBlocks.NODE_STABILIZER, "item/legacy/node_stabilizer");
    }

    private void researchTable() {
        ResearchTableBlock block = ModBlocks.RESEARCH_TABLE.get();
        ModelFile desk = models().getExistingFile(modLoc("block/research_table"));

        var builder = getMultipartBuilder(block);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            // the model faces north (yaw 180), so take that back out
            int turn = ((int) facing.toYRot() + 180) % 360;
            builder.part().modelFile(desk).rotationY(turn).addModel()
                    .condition(ResearchTableBlock.FACING, facing).end();
        }
    }

    private void stoneSet(StoneSet set) {
        if (set == ModBlocks.ARCANE_STONE) {
            arcaneStone(set);
            return;
        }
        if (set == ModBlocks.ANCIENT_STONE) {
            ancientStone(set);
            return;
        }
        if (set == ModBlocks.ELDRITCH_STONE) {
            eldritchStone(set);
            return;
        }
        simpleBlockWithItem(set.block());

        ResourceLocation texture = blockTexture(set.block().get());
        stairsBlock(set.stairs().get(), texture);
        simpleBlockItem(set.stairs().get(), models().getExistingFile(set.stairs().getId().withPrefix("block/")));
        slabBlock(set.slab().get(), texture, texture);
        simpleBlockItem(set.slab().get(), models().getExistingFile(set.slab().getId().withPrefix("block/")));
    }

    private void arcaneStone(StoneSet set) {
        ResourceLocation one = modLoc("block/arcane_stone");
        ResourceLocation two = modLoc("block/arcane_stone_2");
        ResourceLocation three = modLoc("block/arcane_stone_3");
        ModelFile block = models().cube("arcane_stone", one, one, three, three, two, two).texture("particle", one);
        getVariantBuilder(set.block().get()).partialState().setModels(Arrays.stream(TURNS)
                .map(turn -> ConfiguredModel.builder().modelFile(block).rotationX(turn[0]).rotationY(turn[1])
                        .buildLast())
                .toArray(ConfiguredModel[]::new));
        simpleBlockItem(set.block().get(), block);
        stairsBlock(set.stairs().get(), three, one, two);
        simpleBlockItem(set.stairs().get(), models().getExistingFile(set.stairs().getId().withPrefix("block/")));
        slabBlock(set.slab().get(), modLoc("block/arcane_stone"), three, one, two);
        simpleBlockItem(set.slab().get(), models().getExistingFile(set.slab().getId().withPrefix("block/")));
    }

    private void lootBlock(net.minecraft.world.level.block.Block block, String name, int[][] boxes) {
        var states = getVariantBuilder(block);
        for (int rarity = 0; rarity <= 2; rarity++) {
            String side = "block/" + name + "_side_" + rarity;
            var model = models().getBuilder(name + "_" + rarity).ao(false)
                    .texture("side", modLoc(side)).texture("top", modLoc("block/" + name + "_top"))
                    .texture("particle", modLoc(side));
            for (int[] box : boxes) {
                model.element().from(box[0], box[1], box[2]).to(box[3], box[4], box[5])
                        .allFaces((direction, face) -> face.texture(
                                direction.getAxis() == net.minecraft.core.Direction.Axis.Y ? "#top" : "#side"))
                        .end();
            }
            states.partialState().with(me.moonscenty.alchemia.block.LootBlock.RARITY, rarity)
                    .modelForState().modelFile(model).addModel();
            if (rarity == 0) {
                simpleBlockItem(block, model);
            }
        }
    }

    private void ancientStone(StoneSet set) {
        ResourceLocation tile = modLoc("block/ancient_tile");
        ModelFile block = models().cube("ancient_stone", modLoc("block/ancient_stone"), tile,
                modLoc("block/ancient_stone_4"), modLoc("block/ancient_stone_5"), modLoc("block/ancient_stone_2"),
                modLoc("block/ancient_stone_3")).texture("particle", tile);
        java.util.List<ConfiguredModel> turns = new java.util.ArrayList<>();
        for (int x : new int[] {0, 90, 180, 270}) {
            for (int y : new int[] {0, 90, 180, 270}) {
                turns.add(ConfiguredModel.builder().modelFile(block).rotationX(x).rotationY(y).buildLast());
            }
        }
        getVariantBuilder(set.block().get()).partialState().setModels(turns.toArray(ConfiguredModel[]::new));
        simpleBlockItem(set.block().get(), block);
        stairsBlock(set.stairs().get(), modLoc("block/ancient_stone_2"), modLoc("block/ancient_stone"), tile);
        simpleBlockItem(set.stairs().get(), models().getExistingFile(set.stairs().getId().withPrefix("block/")));
        slabBlock(set.slab().get(), modLoc("block/ancient_stone"), modLoc("block/ancient_stone_2"),
                modLoc("block/ancient_stone"), tile);
        simpleBlockItem(set.slab().get(), models().getExistingFile(set.slab().getId().withPrefix("block/")));
    }

    private void eldritchStone(StoneSet set) {
        ResourceLocation one = modLoc("block/eldritch_stone");
        ResourceLocation two = modLoc("block/eldritch_stone_2");
        ResourceLocation three = modLoc("block/eldritch_stone_3");
        ModelFile block = models().cube("eldritch_stone", one, one, three, three, two, two).texture("particle", one);
        getVariantBuilder(set.block().get()).partialState().setModels(Arrays.stream(TURNS)
                .map(turn -> ConfiguredModel.builder().modelFile(block).rotationX(turn[0]).rotationY(turn[1])
                        .buildLast())
                .toArray(ConfiguredModel[]::new));
        simpleBlockItem(set.block().get(), block);
        stairsBlock(set.stairs().get(), three, one, one);
        simpleBlockItem(set.stairs().get(), models().getExistingFile(set.stairs().getId().withPrefix("block/")));
        slabBlock(set.slab().get(), one, three, one, one);
        simpleBlockItem(set.slab().get(), models().getExistingFile(set.slab().getId().withPrefix("block/")));
    }

    private void outerStone() {
        for (var drawn : java.util.List.of(ModBlocks.ELDRITCH_ALTAR, ModBlocks.ELDRITCH_CAP, ModBlocks.ELDRITCH_OBELISK,
                ModBlocks.ELDRITCH_OBELISK_BODY, ModBlocks.ELDRITCH_PORTAL)) {
            simpleBlock(drawn.get(), models().getBuilder(drawn.getId().getPath())
                    .texture("particle", modLoc("block/eldritch_stone")));
        }
        simpleBlock(ModBlocks.BANNER.get(), models().getBuilder("banner")
                .texture("particle", mcLoc("block/oak_planks")));
        simpleBlockWithItem(ModBlocks.ANCIENT_BEDROCK.get(), models().cubeAll("ancient_bedrock",
                modLoc("block/legacy/ancient_bedrock")));
        for (var unseen : java.util.List.of(ModBlocks.VACUUM, ModBlocks.ELDRITCH_DOOR, ModBlocks.ELDRITCH_LOCK)) {
            getVariantBuilder(unseen.get()).partialState().setModels(new ConfiguredModel(models()
                    .getBuilder(unseen.getId().getPath()).texture("particle", modLoc("block/eldritch_stone"))));
        }
        simpleBlock(ModBlocks.CRAB_SPAWNER.get(), models().cubeAll("crab_spawner", modLoc("block/crusted_stone")));
        java.util.List<ConfiguredModel> rock = new java.util.ArrayList<>();
        for (int i = 1; i <= 4; i++) {
            rock.add(ConfiguredModel.builder().modelFile(models().cubeAll("ancient_rock_" + i,
                    modLoc("block/ancient_rock_" + i))).buildLast());
        }
        getVariantBuilder(ModBlocks.ANCIENT_ROCK.get()).partialState().setModels(rock.toArray(ConfiguredModel[]::new));
        simpleBlockItem(ModBlocks.ANCIENT_ROCK.get(), models().getExistingFile(modLoc("block/ancient_rock_1")));
        simpleBlockWithItem(ModBlocks.ANCIENT_TILE);
        simpleBlockWithItem(ModBlocks.GLYPHED_STONE);
        simpleBlockWithItem(ModBlocks.ANCIENT_DOORWAY);
        simpleBlockWithItem(ModBlocks.CRUSTED_STONE);
        simpleBlockWithItem(ModBlocks.ALCHEMICAL_CONSTRUCT);
        simpleBlockWithItem(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT);
        simpleBlockWithItem(ModBlocks.FLESH_BLOCK.get(), models().cubeAll("flesh_block", modLoc("block/legacy/flesh")));
        ModelFile candle = models().getExistingFile(modLoc("block/candle"));
        ModBlocks.TALLOW_CANDLES.forEach((dye, block) -> getVariantBuilder(block.get()).partialState()
                .modelForState().modelFile(candle).rotationY(90 * (dye.getId() % 4)).addModel());
        horizontalBlock(ModBlocks.PATTERN_CRAFTER.get(), models().getExistingFile(modLoc("block/pattern_crafter")));
        ModelFile[] heaps = new ModelFile[4];
        for (int depth = 0; depth < 3; depth++) {
            heaps[depth] = models().withExistingParent("taint_dust_" + depth, mcLoc("block/snow_height" + 4 * (depth + 1)))
                    .texture("texture", modLoc("block/legacy/taint_dust"))
                    .texture("particle", modLoc("block/legacy/taint_dust"));
        }
        heaps[3] = models().cubeAll("taint_dust_3", modLoc("block/legacy/taint_dust"));
        getVariantBuilder(ModBlocks.TAINT_DUST.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(heaps[state.getValue(me.moonscenty.alchemia.block.taint.TaintDustBlock.LEVEL)]).build());
        simpleBlockItem(ModBlocks.TAINT_DUST.get(), heaps[3]);
        for (var transfuser : java.util.List.of(ModBlocks.ESSENTIA_INPUT, ModBlocks.ESSENTIA_OUTPUT)) {
            ModelFile fitting = models().getExistingFile(modLoc("block/" + transfuser.getId().getPath()));
            getVariantBuilder(transfuser.get()).forAllStates(state -> {
                Direction facing = state.getValue(me.moonscenty.alchemia.block.TransfuserBlock.FACING);
                int x = facing == Direction.DOWN ? 180 : facing.getAxis().isHorizontal() ? 90 : 0;
                int y = switch (facing) {
                    case EAST -> 90;
                    case WEST -> 270;
                    case SOUTH -> 180;
                    default -> 0;
                };
                return ConfiguredModel.builder().modelFile(fitting).rotationX(x).rotationY(y).build();
            });
            simpleBlockItem(transfuser.get(), fitting);
        }
        simpleBlockWithItem(ModBlocks.GLOWING_CRUSTED_STONE);
        simpleBlockWithItem(ModBlocks.POROUS_STONE);
        lootBlock(ModBlocks.LOOT_URN.get(), "loot_urn",
                new int[][] {{3, 0, 3, 13, 1, 13}, {2, 1, 2, 14, 13, 14}, {4, 13, 4, 12, 16, 12}});
        lootBlock(ModBlocks.LOOT_CRATE.get(), "loot_crate", new int[][] {{1, 0, 1, 15, 14, 15}});
        ModelFile eldritch = models().getExistingFile(modLoc("block/eldritch_pedestal"));
        simpleBlockWithItem(ModBlocks.ELDRITCH_PEDESTAL.get(), eldritch);
        ModelFile ancient = models().withExistingParent("ancient_pedestal", modLoc("block/eldritch_pedestal"))
                .texture("side", modLoc("block/legacy/pedestal_ancient_side"))
                .texture("top", modLoc("block/legacy/ancient_tile"))
                .texture("particle", modLoc("block/legacy/pedestal_ancient_side"));
        simpleBlockWithItem(ModBlocks.ANCIENT_PEDESTAL.get(), ancient);
        getVariantBuilder(ModBlocks.ARCANE_PILLAR.get()).partialState()
                .setModels(new ConfiguredModel(models().getExistingFile(modLoc("block/infusion_matrix"))));
    }

    private void translucentBlock(DeferredBlock<? extends Block> block) {
        String name = block.getId().getPath();
        simpleBlockWithItem(block.get(), models().cubeAll(name, blockTexture(block.get())).renderType("translucent"));
    }

    private void plant(DeferredBlock<? extends Block> block) {
        String name = block.getId().getPath();
        simpleBlock(block.get(), models().cross(name, blockTexture(block.get())).renderType("cutout"));
    }

    private void wood(WoodSet wood) {
        logBlock(wood.log().get());
        simpleBlockItem(wood.log().get(), models().getExistingFile(wood.log().getId().withPrefix("block/")));
        simpleBlockWithItem(wood.planks());

        ResourceLocation planks = blockTexture(wood.planks().get());
        stairsBlock(wood.stairs().get(), planks);
        simpleBlockItem(wood.stairs().get(), models().getExistingFile(wood.stairs().getId().withPrefix("block/")));
        slabBlock(wood.slab().get(), planks, planks);
        simpleBlockItem(wood.slab().get(), models().getExistingFile(wood.slab().getId().withPrefix("block/")));

        simpleBlockWithItem(wood.leaves().get(), models().leaves(wood.leaves().getId().getPath(), blockTexture(wood.leaves().get())).renderType("cutout_mipped"));
        simpleBlock(wood.sapling().get(), models().cross(wood.sapling().getId().getPath(), blockTexture(wood.sapling().get())).renderType("cutout"));
    }

    private void crystal(DeferredBlock<CrystalBlock> block) {
        simpleBlock(block.get(), models().getBuilder("crystal")
                .texture("particle", modLoc("block/legacy/crystal")).renderType("cutout"));
    }
}
