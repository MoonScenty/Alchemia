package me.moonscenty.thaumicrekindled.datagen;

import java.util.Arrays;
import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.taint.FluxGooBlock;
import me.moonscenty.thaumicrekindled.block.AlchemicalFurnaceBlock;
import me.moonscenty.thaumicrekindled.block.JarBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.StoneSet;
import me.moonscenty.thaumicrekindled.registry.WoodSet;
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
    private final ExistingFileHelper files;

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ThaumicRekindled.MODID, existingFileHelper);
        files = existingFileHelper;
    }

    @Override
    public java.util.concurrent.CompletableFuture<?> run(net.minecraft.data.CachedOutput cache) {
        return super.run(LegacyUv.wrap(cache, files));
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlockWithItem(ModBlocks.AMBER_ORE);
        simpleBlockWithItem(ModBlocks.DEEPSLATE_AMBER_ORE);
        simpleBlockWithItem(ModBlocks.CINNABAR_ORE);
        simpleBlockWithItem(ModBlocks.DEEPSLATE_CINNABAR_ORE);

        ModBlocks.CRYSTALS.values().forEach(this::crystal);
        crystal(ModBlocks.MIXED_CRYSTAL);
        crystal(ModBlocks.STRANGE_CRYSTALS);
        ModBlocks.INFUSED_STONES.values().forEach(this::infusedStone);

        simpleBlockWithItem(ModBlocks.THAUMIUM_BLOCK);

        ModBlocks.WOODS.forEach(this::wood);

        ModBlocks.PLANTS.forEach(this::plant);

        researchTable();
        crucible();
        tube();
        jar();
        alchemicalFurnace();
        alembic();
        arcaneWorkbench();
        focalManipulator();
        bellows();
        smallDevices();
        signalDevices();
        spa();
        auraDevices();
        nodeStabilizer();
        altar();
        taint();
        nitor();

        ModBlocks.STONE_SETS.forEach(this::stoneSet);
        runedStone(ModBlocks.ARCANE_STONE.get(), "arcane_stone");
        // faces are picked per block in PickedFaceModel
        simpleBlock(ModBlocks.RUNED_STONE.get(), models().cubeAll("runed_stone", modLoc("block/runed_stone")));
        unseenInHand(ModBlocks.RUNED_STONE, "block/runed_stone");
        simpleBlockWithItem(ModBlocks.ANCIENT_STONE_NO_SPAWN.get(), models().cubeAll("ancient_stone_no_spawn",
                modLoc("block/ancient_stone")));
        obsidianTotems();
        manaPod();
        golemFetter();
        simpleBlockWithItem(ModBlocks.TALLOW_BLOCK.get(), models().cubeColumn("tallow_block",
                modLoc("block/tallow_block"), modLoc("block/tallow_block_top")));
        simpleBlock(ModBlocks.AMBER_BLOCK.get(), models().cubeBottomTop("amber_block",
                modLoc("block/amber_block"), modLoc("block/amber_block_top"), modLoc("block/amber_block_top"))
                .renderType("translucent"));
        // original BlockCosmeticOpaque: the item asks for side 1 on every face
        simpleBlockItem(ModBlocks.AMBER_BLOCK.get(), models().cubeAll("amber_block_inventory",
                modLoc("block/amber_block_top")).renderType("translucent"));
        translucentBlock(ModBlocks.AMBER_BRICKS);
    }

    // original BlockCosmeticSolid.getIcon: tile top and bottom, the sides by what stands above and below
    private void obsidianTotems() {
        ModelFile tile = models().cubeAll("obsidian_tile", modLoc("block/obsidian_tile"));
        simpleBlockWithItem(ModBlocks.OBSIDIAN_TILE.get(), tile);
        int forms = me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock.CARVED
                + me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock.CARVINGS;
        ModelFile[] models = new ModelFile[forms];
        models[me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock.BASE] = models().cubeBottomTop(
                "obsidian_totem_base", modLoc("block/obsidian_totem_base"), modLoc("block/obsidian_tile"),
                modLoc("block/obsidian_tile"));
        models[me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock.SHADED] = models().cubeBottomTop(
                "obsidian_totem_shaded", modLoc("block/obsidian_totem_shaded"), modLoc("block/obsidian_tile"),
                modLoc("block/obsidian_tile"));
        for (int form = me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock.CARVED; form < forms; form++) {
            int carving = form - me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock.CARVED - 9;
            models[form] = models().cube("obsidian_totem_carved_" + (form - 2),
                    modLoc("block/obsidian_tile"), modLoc("block/obsidian_tile"), carved(carving, Direction.NORTH),
                    carved(carving, Direction.SOUTH), carved(carving, Direction.EAST), carved(carving, Direction.WEST))
                    .texture("particle", modLoc("block/obsidian_tile"));
        }
        for (Block totem : List.of(ModBlocks.OBSIDIAN_TOTEM.get(), ModBlocks.CHARGED_OBSIDIAN_TOTEM.get())) {
            getVariantBuilder(totem).forAllStates(state -> ConfiguredModel.builder()
                    .modelFile(models[state.getValue(me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock.FORM)])
                    .build());
        }
        simpleBlockItem(ModBlocks.OBSIDIAN_TOTEM.get(), tile);
        simpleBlockItem(ModBlocks.CHARGED_OBSIDIAN_TOTEM.get(), tile);
    }

    // original render type 1: a crossed stem, the pod itself drawn by ManaPodRenderer
    private void manaPod() {
        ModelFile[] stems = new ModelFile[3];
        for (int stem = 0; stem < 3; stem++) {
            stems[stem] = models().cross("mana_pod_stem_" + stem, modLoc("block/mana_pod_stem_" + stem))
                    .renderType("cutout");
        }
        getVariantBuilder(ModBlocks.MANA_POD.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(stems[Math.min(2, state.getValue(me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlock.AGE))])
                .build());
    }

    private ResourceLocation carved(int carving, Direction side) {
        return modLoc("block/obsidian_totem_" + (me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock.face(carving,
                side) + 1));
    }

    private void simpleBlockWithItem(DeferredBlock<?> block) {
        simpleBlockWithItem(block.get(), cubeAll(block.get()));
    }

    private void taint() {
        simpleBlockWithItem(ModBlocks.TAINT_CRUST.get(), models().cubeAll("taint_crust", modLoc("block/taint_crust")));
        // original colours the soil with the biome's grass; the leaves model is a cube with a tint on every face
        simpleBlockWithItem(ModBlocks.TAINT_SOIL.get(), models().withExistingParent("taint_soil", mcLoc("block/leaves"))
                .texture("all", modLoc("block/taint_soil")));
        taintFibre();
        fluxGoo();
    }

    private void nitor() {
        ModelFile flame = models().getExistingFile(modLoc("block/nitor"));
        simpleBlock(ModBlocks.NITOR.get(), flame);
        itemModels().getBuilder(ModBlocks.NITOR.getId().getPath())
                .parent(itemModels().getExistingFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("block/nitor"));
    }

    private static final int[][] TURNS = {{0, 0}, {90, 0}, {0, 90}, {90, 90}};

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

        // gas gathers under a ceiling, so its layer hangs from the top
        ResourceLocation gas = modLoc("block/flux_gas");
        getVariantBuilder(ModBlocks.FLUX_GAS.get()).forAllStates(state -> {
            int depth = state.getValue(me.moonscenty.thaumicrekindled.block.taint.FluxGasBlock.LEVEL);
            int height = 2 + depth * 2;
            ModelFile model = models().getBuilder("flux_gas_" + depth)
                    .parent(models().getExistingFile(mcLoc("block/block")))
                    .texture("particle", gas)
                    .texture("gas", gas)
                    .renderType("translucent")
                    .element().from(0, 16 - height, 0).to(16, 16, 16)
                    .allFaces((side, face) -> face.texture("#gas").cullface(side == Direction.DOWN ? null : side))
                    .end();
            return ConfiguredModel.builder().modelFile(model).build();
        });
        simpleBlockItem(ModBlocks.FLUX_GAS.get(), models().getExistingFile(modLoc("block/flux_gas_7")));
    }

    private void taintFibre() {
        // drawn by TaintFibreModel from the state
        getVariantBuilder(ModBlocks.TAINT_FIBRE.get()).partialState().setModels(new ConfiguredModel(
                models().getBuilder("taint_fibre").texture("particle", modLoc("block/legacy/taint_fibres"))
                        .renderType("cutout")));
    }

    // original BlockRenderer.drawFaces: bottom, top, then the sides; faces on the block's edge cull
    private static void legacyBox(net.neoforged.neoforge.client.model.generators.BlockModelBuilder model, float x1, float y1, float z1, float x2,
            float y2, float z2, String bottom, String top, String side, int tint) {
        model.element().from(x1, y1, z1).to(x2, y2, z2).allFaces((face, built) -> {
            built.texture(face == Direction.DOWN ? bottom : face == Direction.UP ? top : side);
            float edge = switch (face) {
                case DOWN -> y1;
                case UP -> 16 - y2;
                case NORTH -> z1;
                case SOUTH -> 16 - z2;
                case WEST -> x1;
                case EAST -> 16 - x2;
            };
            if (edge == 0) {
                built.cullface(face);
            }
            if (tint >= 0) {
                built.tintindex(tint);
            }
        }).end();
    }

    // original BlockMetalDeviceRenderer: the pot, its four inner walls and the floor at 4/16
    private void crucible() {
        var model = models().getBuilder("crucible").renderType("cutout")
                .texture("particle", modLoc("block/legacy/crucible3"))
                .texture("top", modLoc("block/legacy/crucible1")).texture("bottom", modLoc("block/legacy/crucible2"))
                .texture("side", modLoc("block/legacy/crucible3")).texture("inside", modLoc("block/legacy/crucible5"))
                .texture("floor", modLoc("block/legacy/crucible6"));
        legacyBox(model, 0, 0, 0, 16, 16, 16, "#bottom", "#top", "#side", -1);
        // drawn straight with renderFace*, so no side shading
        float wall = 1.968F;
        model.element().from(wall, 0, 0).to(wall, 16, 16).shade(false).face(Direction.EAST).texture("#inside").uvs(0, 0, 16, 16)
                .end().end();
        model.element().from(16 - wall, 0, 0).to(16 - wall, 16, 16).shade(false).face(Direction.WEST).texture("#inside")
                .uvs(0, 0, 16, 16).end().end();
        model.element().from(0, 0, wall).to(16, 16, wall).shade(false).face(Direction.SOUTH).texture("#inside")
                .uvs(0, 0, 16, 16).end().end();
        model.element().from(0, 0, 16 - wall).to(16, 16, 16 - wall).shade(false).face(Direction.NORTH).texture("#inside")
                .uvs(0, 0, 16, 16).end().end();
        model.element().from(0, 4, 0).to(16, 4, 16).shade(false).face(Direction.UP).texture("#floor").uvs(0, 0, 16, 16).end()
                .face(Direction.DOWN).texture("#floor").uvs(0, 0, 16, 16).end().end();
        simpleBlock(ModBlocks.CRUCIBLE.get(), model);
        // the inventory block has crucible4 on top and no inside
        models().cube("crucible_inventory", modLoc("block/legacy/crucible2"), modLoc("block/legacy/crucible4"),
                modLoc("block/legacy/crucible3"), modLoc("block/legacy/crucible3"), modLoc("block/legacy/crucible3"),
                modLoc("block/legacy/crucible3")).texture("particle", modLoc("block/legacy/crucible3"))
                .renderType("cutout");
    }

    private void jar() {
        models().withExistingParent("block/void_jar/jar", modLoc("block/jar/jar"))
                .texture("particle", modLoc("block/legacy/jar_side_void"))
                .texture("side", modLoc("block/legacy/jar_side_void"))
                .texture("top", modLoc("block/legacy/jar_top_void"));
        jar(ModBlocks.JAR.get(), "jar");
        jar(ModBlocks.VOID_JAR.get(), "void_jar");
    }

    private void jar(JarBlock jar, String folder) {
        // liquid and label are drawn by JarRenderer
        ModelFile body = models().getExistingFile(modLoc("block/" + folder + "/jar"));
        getVariantBuilder(jar).forAllStates(state -> ConfiguredModel.builder().modelFile(body).build());
    }

    private void tube() {
        ModelFile bare = models().getBuilder("tube").texture("particle", modLoc("block/legacy/pipe_1"))
                .renderType("cutout");
        for (var tube : List.of(ModBlocks.TUBE, ModBlocks.TUBE_VALVE, ModBlocks.TUBE_ONEWAY, ModBlocks.TUBE_RESTRICT,
                ModBlocks.TUBE_FILTER, ModBlocks.TUBE_BUFFER)) {
            simpleBlock(tube.get(), bare);
        }
    }

    private void altar() {
        // original BlockStoneDeviceRenderer meta 1
        var pedestal = models().getBuilder("arcane_pedestal").texture("particle", modLoc("block/legacy/pedestal_side"))
                .texture("top", modLoc("block/legacy/pedestal_top")).texture("side", modLoc("block/legacy/pedestal_side"));
        legacyBox(pedestal, 0, 0, 0, 16, 4, 16, "#top", "#top", "#side", -1);
        legacyBox(pedestal, 4, 4, 4, 12, 12, 12, "#top", "#top", "#side", -1);
        legacyBox(pedestal, 2, 12, 2, 14, 16, 14, "#top", "#top", "#side", -1);
        simpleBlock(ModBlocks.ARCANE_PEDESTAL.get(), pedestal);
        simpleBlock(ModBlocks.INFUSION_MATRIX.get(), models().getExistingFile(modLoc("block/infusion_matrix")));
        outerStone();
        simpleBlock(ModBlocks.HOLE.get(), models().getExistingFile(mcLoc("block/air")));
        simpleBlock(ModBlocks.ETHEREAL_BLOOM.get(), models().getBuilder("ethereal_bloom")
                .texture("particle", modLoc("block/ethereal_bloom")));
        simpleBlock(ModBlocks.WARDING_AURA.get(), models().getExistingFile(mcLoc("block/air")));
        simpleBlock(ModBlocks.SHOCK.get(), models().getExistingFile(mcLoc("block/air")));
        simpleBlock(ModBlocks.SAPPING.get(), models().getExistingFile(mcLoc("block/air")));
        // original BlockCosmeticSolid 2 and 3: full blocks with the paving icon on every side
        simpleBlockWithItem(ModBlocks.BARRIER_STONE.get(), models().cubeAll("barrier_stone",
                modLoc("block/barrier_stone")));
        simpleBlockWithItem(ModBlocks.TRAVEL_STONE.get(), models().cubeAll("travel_stone",
                modLoc("block/travel_stone")));
    }

    // original BlockStoneDevice 0: no facing, all four sides light up
    private void alchemicalFurnace() {
        var block = ModBlocks.ALCHEMICAL_FURNACE.get();
        getVariantBuilder(block).forAllStates(state -> {
            boolean lit = state.getValue(AlchemicalFurnaceBlock.LIT);
            boolean filled = state.getValue(AlchemicalFurnaceBlock.FILLED);
            String name = "alchemical_furnace" + (lit ? "_on" : "") + (filled ? "_filled" : "");
            ResourceLocation side = modLoc("block/alchemical_furnace_front" + (lit ? "_on" : ""));
            ModelFile model = models().cube(name, modLoc("block/alchemical_furnace_side"),
                    modLoc("block/alchemical_furnace_top" + (filled ? "_filled" : "")), side, side, side, side)
                    .texture("particle", modLoc("block/alchemical_furnace_side"));
            return ConfiguredModel.builder().modelFile(model).build();
        });
    }

    // original's nine boxes: a cross on the floor and four posts at its ends
    private void compoundRechargeFocus() {
        var model = models().getBuilder("compound_recharge_focus")
                .parent(models().getExistingFile(mcLoc("block/block")))
                .texture("particle", modLoc("block/compound_recharge_focus_side"))
                .texture("side", modLoc("block/compound_recharge_focus_side"))
                .texture("top", modLoc("block/compound_recharge_focus_top"))
                .texture("bottom", modLoc("block/compound_recharge_focus_bot"));
        int[][] boxes = {{5, 0, 5, 11, 1, 11}, {1, 0, 7, 5, 1, 9}, {11, 0, 7, 15, 1, 9}, {7, 0, 1, 9, 1, 5},
            {7, 0, 11, 9, 1, 15}, {1, 1, 7, 3, 7, 9}, {7, 1, 1, 9, 7, 3}, {13, 1, 7, 15, 7, 9}, {7, 1, 13, 9, 7, 15}};
        for (int[] box : boxes) {
            model.element().from(box[0], box[1], box[2]).to(box[3], box[4], box[5])
                    .allFaces((side, face) -> face.texture(side == Direction.UP ? "#top"
                            : side == Direction.DOWN ? "#bottom" : "#side")).end();
        }
        simpleBlockWithItem(ModBlocks.COMPOUND_RECHARGE_FOCUS.get(), model);
    }

    // original: a top slab with the bars drawn again inside, and a hatch plate when shut
    private void itemGrate() {
        ModelFile[] grates = new ModelFile[2];
        for (int shut = 0; shut < 2; shut++) {
            var model = models().getBuilder("item_grate" + (shut == 1 ? "_closed" : ""))
                    .parent(models().getExistingFile(mcLoc("block/block"))).renderType("cutout")
                    .texture("particle", modLoc("block/item_grate")).texture("grate", modLoc("block/item_grate"))
                    .texture("hatch", modLoc("block/item_grate_hatch"))
                    .texture("bars", modLoc("block/advanced_alchemical_furnace"));
            model.element().from(0, 13, 0).to(16, 16, 16).allFaces((side, face) -> {
                face.texture("#grate");
                if (side != Direction.DOWN) {
                    face.cullface(side);
                }
            }).end();
            // original: bars of the block's side-0 icon (metalbase), set 1.002 in from each edge
            for (float at : new float[] {3, 9}) {
                float near = at - 0.032F;
                float far = 16 - at + 0.032F;
                model.element().from(near, 13, 0).to(near, 16, 16).shade(false)
                        .face(Direction.EAST).texture("#bars").end().end();
                model.element().from(far, 13, 0).to(far, 16, 16).shade(false)
                        .face(Direction.WEST).texture("#bars").end().end();
                model.element().from(0, 13, near).to(16, 16, near).shade(false)
                        .face(Direction.SOUTH).texture("#bars").end().end();
                model.element().from(0, 13, far).to(16, 16, far).shade(false)
                        .face(Direction.NORTH).texture("#bars").end().end();
            }
            if (shut == 1) {
                model.element().from(1, 14, 1).to(15, 15, 15).allFaces((side, face) -> face.texture("#hatch")).end();
            }
            grates[shut] = model;
        }
        getVariantBuilder(ModBlocks.ITEM_GRATE.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(grates[state.getValue(me.moonscenty.thaumicrekindled.block.ItemGrateBlock.OPEN) ? 0 : 1]).build());
        // original inventory: the slab dropped 0.3, its hatch drawn over the same faces
        var item = models().getBuilder("item_grate_inventory")
                .parent(models().getExistingFile(mcLoc("block/block"))).renderType("cutout")
                .texture("particle", modLoc("block/item_grate")).texture("grate", modLoc("block/item_grate"))
                .texture("hatch", modLoc("block/item_grate_hatch"));
        for (String picture : new String[] {"#grate", "#hatch"}) {
            item.element().from(0, 8.2F, 0).to(16, 11.2F, 16).allFaces((side, face) -> face.texture(picture)).end();
        }
        simpleBlockItem(ModBlocks.ITEM_GRATE.get(), item);
    }

    private void drawnElsewhere(DeferredBlock<? extends Block> block, String particle) {
        simpleBlock(block.get(), models().getBuilder(block.getId().getPath()).texture("particle", modLoc(particle)));
    }

    private void alembic() {
        drawnElsewhere(ModBlocks.ALEMBIC, "item/legacy/alembic");
    }

    private void arcaneWorkbench() {
        drawnElsewhere(ModBlocks.ARCANE_WORKBENCH, "block/legacy/woodplain");
    }

    // original BlockMetalDeviceRenderer: an upright 4..12 x 2..14 box; the nozzle is drawn by LampRenderer
    private void lamps() {
        // original BlockMetalDevice 7 has no dark picture
        lamp(ModBlocks.ARCANE_LAMP, "lamp", "lamp");
        lamp(ModBlocks.GROWTH_LAMP, "lamp_grow", "lamp_grow_%s_off");
        lamp(ModBlocks.FERTILITY_LAMP, "lamp_fert", "lamp_fert_%s_off");
    }

    private void lamp(DeferredBlock<me.moonscenty.thaumicrekindled.block.LampBlock> block, String lit, String dark) {
        String name = block.getId().getPath();
        var on = lampModel(name + "_on", lit + "_%s");
        var off = dark.contains("%") ? lampModel(name + "_off", dark) : lampModel(name + "_off", dark + "_%s");
        getVariantBuilder(block.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(me.moonscenty.thaumicrekindled.block.LampBlock.ENABLED) ? on : off).build());
    }

    private net.neoforged.neoforge.client.model.generators.BlockModelBuilder lampModel(String name, String pattern) {
        var model = models().getBuilder(name)
                .texture("particle", modLoc("block/legacy/" + pattern.formatted("side")))
                .texture("top", modLoc("block/legacy/" + pattern.formatted("top")))
                .texture("side", modLoc("block/legacy/" + pattern.formatted("side")));
        legacyBox(model, 4, 2, 4, 12, 14, 12, "#top", "#top", "#side", -1);
        return model;
    }

    private void smallDevices() {
        lamps();
        drawnElsewhere(ModBlocks.HUNGRY_CHEST, "block/legacy/woodplain");
        drawnElsewhere(ModBlocks.LAMP_LIGHT, "block/legacy/lamp_top");
    }

    private void signalDevices() {
        levitator();
        var on = arcaneEar("arcane_ear_on", "arcaneeartopon");
        var off = arcaneEar("arcane_ear_off", "arcaneeartopoff");
        getVariantBuilder(ModBlocks.ARCANE_EAR.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(me.moonscenty.thaumicrekindled.block.ArcaneEarBlock.ENABLED) ? on : off).build());
    }

    private void spa() {
        simpleBlock(ModBlocks.SPA.get(), models().cube("spa", modLoc("block/legacy/pedestal_top"),
                modLoc("block/legacy/spa_top"), modLoc("block/legacy/spa_side"), modLoc("block/legacy/spa_side"),
                modLoc("block/legacy/spa_side"), modLoc("block/legacy/spa_side"))
                .texture("particle", modLoc("block/legacy/spa_side")));
        simpleBlock(ModBlocks.PURIFYING_FLUID.get(), models().getBuilder("purifying_fluid")
                .texture("particle", modLoc("block/legacy/purifying_fluid")));
        simpleBlock(ModBlocks.LIQUID_DEATH.get(), models().getBuilder("liquid_death")
                .texture("particle", modLoc("block/legacy/liquid_death")));
    }

    private void auraDevices() {
        // original BlockStoneDeviceRenderer meta 5
        var pedestal = models().withExistingParent("recharge_pedestal", mcLoc("block/block"))
                .texture("particle", modLoc("block/legacy/wandpedestal_side"))
                .texture("bottom", modLoc("block/legacy/pedestal_top"))
                .texture("top", modLoc("block/legacy/wandpedestal_top"))
                .texture("side", modLoc("block/legacy/wandpedestal_side"));
        legacyBox(pedestal, 0, 0, 0, 16, 4, 16, "#bottom", "#top", "#side", -1);
        legacyBox(pedestal, 2, 4, 2, 14, 8, 14, "#bottom", "#top", "#side", -1);
        legacyBox(pedestal, 4, 8, 4, 12, 16, 12, "#bottom", "#top", "#side", -1);
        simpleBlock(ModBlocks.RECHARGE_PEDESTAL.get(), pedestal);
    }

    // original BlockWoodenDeviceRenderer meta 1: base, column, then the eight bell pieces
    private net.neoforged.neoforge.client.model.generators.BlockModelBuilder arcaneEar(String name, String top) {
        var model = models().getBuilder(name).texture("particle", modLoc("block/legacy/arcaneearsideon"))
                .texture("bottom", modLoc("block/legacy/arcaneearbottom")).texture("top", modLoc("block/legacy/" + top))
                .texture("side", modLoc("block/legacy/arcaneearsideon"))
                .texture("bell_top", modLoc("block/legacy/arcaneearbelltop"))
                .texture("bell_side", modLoc("block/legacy/arcaneearbellside"));
        legacyBox(model, 0, 0, 0, 16, 3, 16, "#bottom", "#top", "#side", -1);
        legacyBox(model, 4, 3, 4, 12, 16, 12, "#bottom", "#top", "#side", -1);
        int[][] bells = {{4, 8, 1, 12, 16, 3}, {5, 8, 3, 11, 15, 4}, {1, 8, 4, 3, 16, 12}, {3, 8, 5, 4, 15, 11},
            {4, 8, 13, 12, 16, 15}, {5, 8, 12, 11, 15, 13}, {13, 8, 4, 15, 16, 12}, {12, 8, 5, 13, 15, 11}};
        for (int[] bell : bells) {
            legacyBox(model, bell[0], bell[1], bell[2], bell[3], bell[4], bell[5], "#bell_top", "#bell_top",
                    "#bell_side", -1);
        }
        return model;
    }

    // original BlockLifterRenderer: the box, then the glow just inside it, bright while unpowered
    private void levitator() {
        var on = levitatorModel("levitator_on", true);
        var off = levitatorModel("levitator_off", false);
        // original inventory: the block, then a green band near the top and a pale one below it
        var item = models().withExistingParent("levitator_inventory", mcLoc("block/block"))
                .texture("particle", modLoc("block/legacy/lifterside"))
                .texture("top", modLoc("block/legacy/liftertop"))
                .texture("side", modLoc("block/legacy/lifterside"))
                .texture("bottom", modLoc("block/legacy/arcaneearbottom"))
                .texture("glow", modLoc("block/legacy/animatedglow"))
                .renderType("cutout");
        item.element().from(0, 0, 0).to(16, 16, 16).allFaces((side, face) -> face
                .texture(side == Direction.UP ? "#top" : side == Direction.DOWN ? "#bottom" : "#side")).end();
        item.element().from(0.16F, 14.4F, 0.16F).to(15.84F, 15.84F, 15.84F)
                .allFaces((side, face) -> face.texture("#glow").tintindex(0)).end();
        item.element().from(0.16F, 1.6F, 0.16F).to(15.84F, 14.4F, 15.84F)
                .allFaces((side, face) -> face.texture("#glow").tintindex(1)).end();
        getVariantBuilder(ModBlocks.LEVITATOR.get()).forAllStates(state -> net.neoforged.neoforge.client.model
                .generators.ConfiguredModel.builder()
                .modelFile(state.getValue(me.moonscenty.thaumicrekindled.block.LevitatorBlock.ENABLED) ? on : off).build());
    }

    private net.neoforged.neoforge.client.model.generators.BlockModelBuilder levitatorModel(String name,
            boolean bright) {
        var model = models().withExistingParent(name, mcLoc("block/block"))
                .texture("particle", modLoc("block/legacy/lifterside"))
                .texture("top", modLoc("block/legacy/liftertop"))
                .texture("side", modLoc("block/legacy/lifterside"))
                .texture("bottom", modLoc("block/legacy/arcaneearbottom"))
                .texture("glow", modLoc("block/legacy/animatedglow"))
                .renderType("cutout");
        model.element().from(0, 0, 0).to(16, 16, 16).allFaces((side, face) -> face
                .texture(side == Direction.UP ? "#top" : side == Direction.DOWN ? "#bottom" : "#side")
                .cullface(side)).end();
        float in = 0.16F;
        for (Direction side : Direction.values()) {
            if (side == Direction.DOWN) {
                continue;
            }
            float[] from = {0, 0, 0};
            float[] to = {16, 16, 16};
            int axis = side.getAxis().ordinal();
            float at = side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 16 - in : in;
            from[axis] = at;
            to[axis] = at;
            var face = model.element().from(from[0], from[1], from[2]).to(to[0], to[1], to[2]).shade(false)
                    .face(side).texture("#glow").uvs(0, 0, 16, 16).cullface(side)
                    .tintindex(side == Direction.UP ? 0 : 1);
            if (bright) {
                face.emissivity(11, 0);
            }
            face.end().end();
        }
        return model;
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
        drawnElsewhere(ModBlocks.DECONSTRUCTION_TABLE, "block/legacy/woodplain");
        for (var mirror : java.util.List.of(ModBlocks.MIRROR, ModBlocks.MIRROR_ESSENTIA)) {
            String frame = mirror == ModBlocks.MIRROR ? "block/legacy/mirrorframe" : "block/legacy/mirrorframe2";
            getVariantBuilder(mirror.get()).partialState().setModels(new ConfiguredModel(
                    models().getBuilder(mirror.getId().getPath()).texture("particle", modLoc(frame))));
        }
        drawnElsewhere(ModBlocks.WOODEN_TABLE, "block/legacy/woodplain");
        getVariantBuilder(ModBlocks.FLUX_SCRUBBER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(models().getBuilder("flux_scrubber").texture("particle", modLoc("item/legacy/flux_scrubber")))
                .build());
        // original's inner cube; the cage around it is drawn turned to its open face
        var reservoir = models().withExistingParent("essentia_reservoir", mcLoc("block/block")).renderType("translucent")
                .texture("particle", modLoc("block/essentia_reservoir"))
                .texture("all", modLoc("block/essentia_reservoir"))
                .element().from(2, 2, 2).to(14, 14, 14).allFaces((side, face) -> face.texture("#all")).end();
        getVariantBuilder(ModBlocks.ESSENTIA_RESERVOIR.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(reservoir).build());
        simpleBlock(ModBlocks.ADVANCED_ALCHEMICAL_FURNACE.get(), models().getBuilder("advanced_alchemical_furnace")
                .texture("particle", modLoc("block/advanced_alchemical_furnace")));
        simpleBlock(ModBlocks.WARDED.get(), models().getBuilder("warded").texture("particle", mcLoc("block/stone")));
        compoundRechargeFocus();
        itemGrate();
        doorBlockWithRenderType(ModBlocks.ARCANE_DOOR.get(), modLoc("block/arcane_door_bottom"),
                modLoc("block/arcane_door_top"), "cutout");
        ModelFile[][] plates = new ModelFile[3][2];
        for (int setting = 0; setting < 3; setting++) {
            ResourceLocation face = modLoc("block/arcane_pressure_plate_" + setting);
            plates[setting][0] = models().pressurePlate("arcane_pressure_plate_" + setting, face);
            plates[setting][1] = models().pressurePlateDown("arcane_pressure_plate_" + setting + "_down", face);
        }
        getVariantBuilder(ModBlocks.ARCANE_PRESSURE_PLATE.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(plates[state.getValue(me.moonscenty.thaumicrekindled.block.ArcanePressurePlateBlock.SETTING)]
                        [state.getValue(me.moonscenty.thaumicrekindled.block.ArcanePressurePlateBlock.PRESSED) ? 1 : 0])
                .build());
        // original BlockWoodenDeviceRenderer 2: the plate scaled 1.3 and lifted 0.6 in the hand
        var plateItem = models().withExistingParent("arcane_pressure_plate_inventory", mcLoc("block/block"))
                .texture("particle", modLoc("block/arcane_pressure_plate_0"))
                .texture("plate", modLoc("block/arcane_pressure_plate_0"));
        plateItem.element().from(-1.1F, 7.2F, -1.1F).to(17.1F, 9.8F, 17.1F).allFaces((side, face) -> face
                .texture("#plate").uvs(1, side.getAxis() == Direction.Axis.Y ? side == Direction.DOWN ? 15 : 1 : 14,
                        15, side.getAxis() == Direction.Axis.Y ? side == Direction.DOWN ? 1 : 15 : 16)).end();
        simpleBlockItem(ModBlocks.ARCANE_PRESSURE_PLATE.get(), plateItem);
        simpleBlockWithItem(ModBlocks.WARDED_GLASS.get(), models().cubeAll("warded_glass", modLoc("block/warded_glass_1"))
                .renderType("translucent"));
        // original BlockArcaneFurnaceRenderer: the heart is a lava cube; FurnaceModel draws the shell faces
        var heart = models().getBuilder("infernal_furnace").texture("particle", mcLoc("block/lava_still"))
                .texture("all", mcLoc("block/lava_still"));
        legacyBox(heart, 0, 0, 0, 16, 16, 16, "#all", "#all", "#all", -1);
        getVariantBuilder(ModBlocks.INFERNAL_FURNACE.get()).partialState().setModels(new ConfiguredModel(heart));
        getVariantBuilder(ModBlocks.FURNACE_SHELL.get()).partialState().setModels(new ConfiguredModel(
                models().getBuilder("furnace_shell").renderType("cutout")
                        .texture("particle", modLoc("block/legacy/furnace7"))));
        for (var bore : java.util.List.of(ModBlocks.ARCANE_BORE, ModBlocks.ARCANE_BORE_BASE)) {
            getVariantBuilder(bore.get()).partialState().setModels(new ConfiguredModel(
                    models().getBuilder(bore.getId().getPath()).texture("particle", modLoc("block/greatwood_planks"))));
        }
        simpleBlock(ModBlocks.NODE_JAR.get(), models().getExistingFile(modLoc("block/jar/jar")));
        simpleBlock(ModBlocks.BRAIN_JAR.get(), models().getExistingFile(modLoc("block/jar/jar")));
        getVariantBuilder(ModBlocks.THAUMATORIUM.get()).partialState().setModels(new ConfiguredModel(
                models().getBuilder("thaumatorium").texture("particle", modLoc("block/alchemical_construct"))));
        // original BlockMetalDeviceRenderer meta 12: the 3..13 box and a stalk to what holds it
        var core = models().getBuilder("mnemonic_matrix").texture("particle", modLoc("block/legacy/brain_box"))
                .texture("all", modLoc("block/legacy/brain_box"));
        legacyBox(core, 3, 3, 3, 13, 13, 13, "#all", "#all", "#all", -1);
        var matrix = getMultipartBuilder(ModBlocks.MNEMONIC_MATRIX.get());
        matrix.part().modelFile(core).addModel().end();
        for (Direction toward : Direction.values()) {
            float[] from = {6, 6, 6};
            float[] to = {10, 10, 10};
            int axis = toward.getAxis().ordinal();
            boolean far = toward.getAxisDirection() == Direction.AxisDirection.POSITIVE;
            from[axis] = far ? 13 : 0;
            to[axis] = far ? 16 : 3;
            var stalk = models().getBuilder("mnemonic_matrix_" + toward.getSerializedName())
                    .texture("particle", modLoc("block/legacy/brain_box")).texture("all", modLoc("block/legacy/brain_box"));
            legacyBox(stalk, from[0], from[1], from[2], to[0], to[1], to[2], "#all", "#all", "#all", -1);
            matrix.part().modelFile(stalk).addModel()
                    .condition(me.moonscenty.thaumicrekindled.block.MnemonicMatrixBlock.FACING, toward).end();
        }
        getVariantBuilder(ModBlocks.CRYSTALLIZER.get()).partialState().setModels(new ConfiguredModel(
                models().getBuilder("crystallizer").texture("particle", modLoc("block/greatwood_planks"))));
    }

    private void focalManipulator() {
        // original BlockStoneDevice 13 breaks with al_furnace_side
        drawnElsewhere(ModBlocks.FOCAL_MANIPULATOR, "block/alchemical_furnace_side");
    }

    private void nodeStabilizer() {
        drawnElsewhere(ModBlocks.NODE_STABILIZER, "item/legacy/node_stabilizer");
        drawnElsewhere(ModBlocks.ADVANCED_NODE_STABILIZER, "item/legacy/node_stabilizer");
        drawnElsewhere(ModBlocks.NODE_TRANSDUCER, "item/legacy/node_converter");
        drawnElsewhere(ModBlocks.VIS_RELAY, "item/legacy/vis_relay");
        drawnElsewhere(ModBlocks.WORKBENCH_CHARGER, "item/legacy/vis_relay");
        simpleBlock(ModBlocks.ENERGIZED_NODE.get(),
                models().getBuilder("energized_node").texture("particle", mcLoc("block/glass")));
        simpleBlock(ModBlocks.AURA_NODE.get(), models().getBuilder("aura_node").texture("particle", mcLoc("block/glass")));
        axisBlock(ModBlocks.SILVERWOOD_KNOT.get(), modLoc("block/silverwood_knot"), modLoc("block/silverwood_knot_top"));
    }

    private void researchTable() {
        drawnElsewhere(ModBlocks.RESEARCH_TABLE, "block/legacy/woodplain");
    }

    private void stoneSet(StoneSet set) {
        if (set == ModBlocks.ANCIENT_STONE) {
            ancientStone(set);
            return;
        }
        simpleBlockWithItem(set.block());

        ResourceLocation texture = blockTexture(set.block().get());
        stairsBlock(set.stairs().get(), texture);
        simpleBlockItem(set.stairs().get(), models().getExistingFile(set.stairs().getId().withPrefix("block/")));
        slabBlock(set.slab().get(), texture, texture);
        simpleBlockItem(set.slab().get(), models().getExistingFile(set.slab().getId().withPrefix("block/")));
    }

    // three faces, turned at random
    private void runedStone(Block stone, String name) {
        ResourceLocation one = modLoc("block/" + name);
        ResourceLocation two = modLoc("block/" + name + "_2");
        ResourceLocation three = modLoc("block/" + name + "_3");
        ModelFile block = models().cube(name, one, one, three, three, two, two).texture("particle", one);
        getVariantBuilder(stone).partialState().setModels(Arrays.stream(TURNS)
                .map(turn -> ConfiguredModel.builder().modelFile(block).rotationX(turn[0]).rotationY(turn[1])
                        .buildLast())
                .toArray(ConfiguredModel[]::new));
        simpleBlockItem(stone, block);
    }

    private void lootBlock(net.minecraft.world.level.block.Block block, String name, int[][] boxes) {
        var states = getVariantBuilder(block);
        for (int rarity = 0; rarity <= 2; rarity++) {
            String side = "block/" + name + "_side_" + rarity;
            var model = models().getBuilder(name + "_" + rarity)
                    .texture("side", modLoc(side)).texture("top", modLoc("block/" + name + "_top"))
                    .texture("particle", modLoc(side));
            for (int[] box : boxes) {
                model.element().from(box[0], box[1], box[2]).to(box[3], box[4], box[5])
                        .allFaces((direction, face) -> {
                            face.texture(direction.getAxis() == Direction.Axis.Y ? "#top" : "#side");
                            if (direction == Direction.DOWN && box[1] == 0 || direction == Direction.UP && box[4] == 16) {
                                face.cullface(direction);
                            }
                        }).end();
            }
            states.partialState().with(me.moonscenty.thaumicrekindled.block.LootBlock.RARITY, rarity)
                    .modelForState().modelFile(model).addModel();
        }
    }

    // original: es_1 everywhere; block and stairs faces are picked per block in PickedFaceModel
    private void ancientStone(StoneSet set) {
        ResourceLocation stone = modLoc("block/ancient_stone");
        simpleBlockWithItem(set.block().get(), models().cubeAll("ancient_stone", stone));
        stairsBlock(set.stairs().get(), stone);
        simpleBlockItem(set.stairs().get(), models().getExistingFile(set.stairs().getId().withPrefix("block/")));
        slabBlock(set.slab().get(), stone, stone);
        simpleBlockItem(set.slab().get(), models().getExistingFile(set.slab().getId().withPrefix("block/")));
    }

    private void outerStone() {
        // original BlockEldritch: metas 0 to 3 break with the obsidian tile
        for (var drawn : java.util.List.of(ModBlocks.ELDRITCH_ALTAR, ModBlocks.ELDRITCH_CAP, ModBlocks.ELDRITCH_OBELISK,
                ModBlocks.ELDRITCH_OBELISK_BODY)) {
            simpleBlock(drawn.get(), models().getBuilder(drawn.getId().getPath())
                    .texture("particle", modLoc("block/obsidian_tile")));
        }
        simpleBlock(ModBlocks.ELDRITCH_PORTAL.get(), models().getBuilder("eldritch_portal")
                .texture("particle", modLoc("block/runed_stone")));
        simpleBlock(ModBlocks.BANNER.get(), models().getBuilder("banner")
                .texture("particle", mcLoc("block/oak_planks")));
        for (var unseen : java.util.List.of(ModBlocks.ELDRITCH_NOTHING, ModBlocks.IMPASSABLE)) {
            getVariantBuilder(unseen.get()).partialState().setModels(new ConfiguredModel(models()
                    .getBuilder(unseen.getId().getPath()).texture("particle", modLoc("block/runed_stone"))));
        }
        getVariantBuilder(ModBlocks.ELDRITCH_LOCK.get()).partialState().setModels(new ConfiguredModel(models()
                .getBuilder("eldritch_lock").texture("particle", modLoc("block/eldritch_lock"))));
        simpleBlock(ModBlocks.CRAB_SPAWNER.get(), models().cubeAll("crab_spawner", modLoc("block/crusted_stone")));
        // faces are picked per block in PickedFaceModel
        simpleBlockWithItem(ModBlocks.ANCIENT_ROCK.get(), models().cubeAll("ancient_rock", modLoc("block/ancient_rock_1")));
        // original BlockCosmeticSolid meta 15: es_1 above and below, es_p round the sides
        simpleBlockWithItem(ModBlocks.ANCIENT_TILE.get(), models().cubeColumn("ancient_tile",
                modLoc("block/ancient_tile"), modLoc("block/ancient_stone")));
        insetStone(ModBlocks.GLYPHED_STONE);
        simpleBlock(ModBlocks.ANCIENT_DOORWAY.get());
        unseenInHand(ModBlocks.ANCIENT_DOORWAY, "block/ancient_doorway");
        simpleBlockWithItem(ModBlocks.CRUSTED_STONE);
        simpleBlockWithItem(ModBlocks.ALCHEMICAL_CONSTRUCT);
        simpleBlockWithItem(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT);
        simpleBlockWithItem(ModBlocks.FLESH_BLOCK.get(), models().cubeAll("flesh_block", modLoc("block/legacy/flesh")));
        // original BlockCandleRenderer: a tinted body and a plain wick; CandleModel adds the drips
        var candle = models().withExistingParent("candle", mcLoc("block/block")).renderType("cutout")
                .texture("particle", modLoc("block/legacy/candle")).texture("body", modLoc("block/legacy/candle"))
                .texture("wick", modLoc("block/legacy/candlestub"));
        legacyBox(candle, 6, 0, 6, 10, 8, 10, "#body", "#body", "#body", 0);
        legacyBox(candle, 7.6F, 8, 7.6F, 8.4F, 10, 8.4F, "#wick", "#wick", "#wick", -1);
        ModBlocks.TALLOW_CANDLES.forEach((dye, block) -> simpleBlock(block.get(), candle));
        insetStone(ModBlocks.GLOWING_CRUSTED_STONE);
        lootBlock(ModBlocks.LOOT_URN.get(), "loot_urn",
                new int[][] {{3, 0, 3, 13, 1, 13}, {2, 1, 2, 14, 13, 14}, {4, 13, 4, 12, 16, 12}});
        lootBlock(ModBlocks.LOOT_CRATE.get(), "loot_crate", new int[][] {{1, 0, 1, 15, 14, 15}});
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

    // original BlockEldritchRenderer draws nothing in the hand for metas 7 to 10
    private void unseenInHand(DeferredBlock<? extends Block> block, String particle) {
        simpleBlockItem(block.get(), models().withExistingParent(block.getId().getPath() + "_inventory",
                mcLoc("block/block")).texture("particle", modLoc(particle)));
    }

    // original BlockEldritchRenderer 4 and 5: a 2..14 cube in the hand; EldritchInsetModel draws the world faces
    private void insetStone(DeferredBlock<? extends Block> block) {
        ResourceLocation picture = blockTexture(block.get());
        simpleBlock(block.get(), models().cubeAll(block.getId().getPath(), picture));
        var item = models().withExistingParent(block.getId().getPath() + "_inventory", mcLoc("block/block"))
                .texture("particle", picture).texture("all", picture);
        item.element().from(2, 2, 2).to(14, 14, 14).allFaces((side, face) -> face.texture("#all")).end();
        simpleBlockItem(block.get(), item);
    }

    // original BlockCustomOreRenderer: stone, then the tinted ore over it at no less than light 10
    private void infusedStone(DeferredBlock<? extends Block> block) {
        var model = models().withExistingParent(block.getId().getPath(), mcLoc("block/block"))
                .texture("particle", modLoc("block/legacy/infused_stone"))
                .texture("stone", modLoc("block/legacy/infused_stone"))
                .texture("ore", modLoc("block/legacy/infused_ore"))
                .renderType("cutout");
        model.element().from(0, 0, 0).to(16, 16, 16)
                .allFaces((side, face) -> face.texture("#stone").cullface(side)).end();
        model.element().from(0, 0, 0).to(16, 16, 16).shade(false)
                .allFaces((side, face) -> face.texture("#ore").cullface(side).tintindex(0).emissivity(10, 0)
                        .ao(false)).end();
        simpleBlock(block.get(), model);
        var item = models().withExistingParent(block.getId().getPath() + "_inventory", mcLoc("block/block"))
                .texture("particle", modLoc("block/legacy/infused_stone"))
                .texture("stone", modLoc("block/legacy/infused_stone"))
                .texture("ore", modLoc("block/legacy/infused_ore"))
                .renderType("cutout");
        item.element().from(0, 0, 0).to(16, 16, 16).allFaces((side, face) -> face.texture("#stone")).end();
        item.element().from(0.08F, 0.08F, 0.08F).to(15.92F, 15.92F, 15.92F)
                .allFaces((side, face) -> face.texture("#ore").tintindex(0)).end();
        simpleBlockItem(block.get(), item);
    }

    private void crystal(DeferredBlock<? extends Block> block) {
        simpleBlock(block.get(), models().getBuilder("crystal")
                .texture("particle", modLoc("block/legacy/crystal")).renderType("cutout"));
    }

    private void golemFetter() {
        ResourceLocation side = modLoc("block/golem_fetter_side");
        ResourceLocation bottom = modLoc("block/arcane_stone_bricks");
        ModelFile idle = models().cubeBottomTop("golem_fetter", side, bottom, modLoc("block/golem_fetter_top"));
        ModelFile active = models().cubeBottomTop("golem_fetter_active", side, bottom,
                modLoc("block/golem_fetter_top_active"));
        getVariantBuilder(ModBlocks.GOLEM_FETTER.get()).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(me.moonscenty.thaumicrekindled.block.GolemFetterBlock.POWERED) ? active : idle)
                .build());
        simpleBlockItem(ModBlocks.GOLEM_FETTER.get(), idle);
    }
}
