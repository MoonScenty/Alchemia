package me.moonscenty.thaumicrekindled.datagen;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ThaumicRekindled.MODID, existingFileHelper);
    }

    @Override
    public java.util.concurrent.CompletableFuture<?> run(net.minecraft.data.CachedOutput cache) {
        return super.run(LegacyUv.wrap(cache, existingFileHelper));
    }

    @Override
    protected void registerModels() {
        wands();
        golemancy();
        held("crucible", modLoc("block/crucible_inventory"));
        ModelFile fullJar = drawn("jar_filled", "jar_side");
        held("jar", modLoc("block/jar/jar"))
                .override().predicate(ThaumicRekindled.id("filled"), 1).model(fullJar).end();
        ModelFile fullVoidJar = drawn("void_jar_filled", "jar_side_void");
        held("void_jar", modLoc("block/void_jar/jar"))
                .override().predicate(ThaumicRekindled.id("filled"), 1).model(fullVoidJar).end();
        held("arcane_pedestal", modLoc("block/arcane_pedestal"));
        withExistingParent("ethereal_bloom", mcLoc("item/generated")).texture("layer0", modLoc("block/ethereal_bloom"));
        for (String[] mirror : new String[][] {{"mirror", "mirrorframe"}, {"mirror_essentia", "mirrorframe2"}}) {
            ModelFile open = withExistingParent(mirror[0] + "_on", mcLoc("item/generated"))
                    .texture("layer0", modLoc("block/legacy/" + mirror[1]))
                    .texture("layer1", modLoc("block/legacy/mirrorpaneopen"));
            withExistingParent(mirror[0], mcLoc("item/generated"))
                    .texture("layer0", modLoc("block/legacy/" + mirror[1]))
                    .texture("layer1", modLoc("block/legacy/mirrorpane"))
                    .override().predicate(ThaumicRekindled.id("linked"), 1).model(open).end();
        }
        withExistingParent("hand_mirror", mcLoc("item/handheld")).texture("layer0", modLoc("item/legacy/hand_mirror"));
        tubes();
        // original BlockStoneDeviceRenderer 0: the top above and below, the unlit front round the sides
        withExistingParent("alchemical_furnace", mcLoc("block/cube"))
                .texture("particle", modLoc("block/alchemical_furnace_side"))
                .texture("down", modLoc("block/alchemical_furnace_top")).texture("up", modLoc("block/alchemical_furnace_top"))
                .texture("north", modLoc("block/alchemical_furnace_front")).texture("south", modLoc("block/alchemical_furnace_front"))
                .texture("west", modLoc("block/alchemical_furnace_front")).texture("east", modLoc("block/alchemical_furnace_front"));
        // original BlockLoot renderers are flat in the hand: the side-1 picture
        withExistingParent("loot_urn", mcLoc("item/generated")).texture("layer0", modLoc("block/loot_urn_top"));
        withExistingParent("loot_crate", mcLoc("item/generated")).texture("layer0", modLoc("block/loot_crate_top"));
        withExistingParent("mnemonic_matrix", modLoc("block/mnemonic_matrix"));
        heldAsBlock("alembic", "item/legacy/alembic");
        heldAsBlock("node_stabilizer", "item/legacy/node_stabilizer");
        heldAsBlock("advanced_node_stabilizer", "item/legacy/node_stabilizer");
        heldAsBlock("flux_scrubber", "item/legacy/flux_scrubber");
        // original BlockEssentiaReservoirRenderer: the inner cube, then the cage drawn over it
        withExistingParent("essentia_reservoir", modLoc("block/essentia_reservoir"));
        // original BlockTaintFibresItem.getIconFromDamage
        var fibre = withExistingParent("taint_fibre", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/legacy/taint_fibres"));
        String[] grown = {"taintgrass1", "taintgrass2", "taint_spore_stalk_1", "taint_spore_stalk_2"};
        for (int growth = 1; growth <= grown.length; growth++) {
            fibre.override().predicate(ThaumicRekindled.id("growth"), growth).model(withExistingParent("taint_fibre_" + growth,
                    mcLoc("item/generated")).texture("layer0", modLoc("block/legacy/" + grown[growth - 1]))).end();
        }
        distillery();
        basicItem(ModItems.AMBER.get());
        basicItem(ModBlocks.ARCANE_DOOR.get().asItem());
        basicItem(ModItems.IRON_ARCANE_KEY.get());
        basicItem(ModItems.GOLD_ARCANE_KEY.get());
        basicItem(ModItems.QUICKSILVER.get());
        basicItem(ModItems.RAW_CINNABAR.get());
        ModItems.SHARDS.values().forEach(shard -> basicItem(shard.get()));
        basicItem(ModItems.BALANCED_SHARD.get());
        basicItem(ModItems.CRYSTALLIZED_ESSENCE.get());
        ModItems.METAL_TOOLS.forEach((name, tool) -> withExistingParent(name, mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/" + name)));
        ModItems.METAL_ARMOUR.forEach((name, piece) -> basicItem(piece.get()));
        ModItems.FORTRESS.values().forEach(piece -> basicItem(piece.get()));
        ModItems.ROBES.forEach((name, robe) -> {
            if (name.equals("void_robe_helm")) {
                basicItem(robe.get());
            } else {
                withExistingParent(name, mcLoc("item/generated"))
                        .texture("layer0", modLoc("item/" + name))
                        .texture("layer1", modLoc("item/" + name + "_overlay"));
            }
        });
        basicItem(ModItems.TRAVELLER_BOOTS.get());
        basicItem(ModItems.GOGGLES.get());
        basicItem(ModItems.IRON_CLUSTER.get());
        basicItem(ModItems.GOLD_CLUSTER.get());
        basicItem(ModItems.COPPER_CLUSTER.get());
        basicItem(ModItems.CINNABAR_CLUSTER.get());
        ModItems.FOREIGN_CLUSTERS.values().forEach(cluster -> basicItem(cluster.get()));
        ModItems.FOREIGN_NUGGETS.values().forEach(nugget -> basicItem(nugget.get()));

        basicItem(ModItems.THAUMIUM_INGOT.get());
        basicItem(ModItems.THAUMIUM_NUGGET.get());
        basicItem(ModItems.COPPER_NUGGET.get());
        basicItem(ModItems.QUICKSILVER_DROP.get());
        basicItem(ModItems.ZOMBIE_BRAIN.get());
        ModItems.CRIMSON.values().forEach(piece -> basicItem(piece.get()));
        handheldItem(ModItems.CRIMSON_BLADE.get());
        basicItem(ModItems.CRIMSON_RITES.get());
        basicItem(ModItems.ELDRITCH_EYE.get());
        basicItem(ModItems.OBELISK_PLACER.get());
        basicItem(ModItems.PRIMORDIAL_PEARL.get());
        basicItem(ModItems.LOOT_BAG_COMMON.get());
        basicItem(ModItems.LOOT_BAG_UNCOMMON.get());
        basicItem(ModItems.LOOT_BAG_RARE.get());
        basicItem(ModItems.RUNED_TABLET.get());
        basicItem(ModItems.SANITY_SOAP.get());
        basicItem(ModItems.ESSENTIA_RESONATOR.get());
        basicItem(ModItems.SANITY_CHECKER.get());
        ModItems.PRIMAL_ARROWS.values().forEach(arrow -> basicItem(arrow.get()));
        basicItem(ModItems.BOTTLE_TAINT.get());
        basicItem(ModItems.THAUMOSTATIC_HARNESS.get());
        for (int stage = 0; stage < 3; stage++) {
            withExistingParent("bone_bow_pulling_" + stage, mcLoc("item/bow"))
                    .texture("layer0", modLoc("item/bone_bow_" + stage));
        }
        var bow = withExistingParent("bone_bow", mcLoc("item/bow")).texture("layer0", modLoc("item/bone_bow"));
        float[] from = {0.0F, 0.8F, 1.3F};
        for (int stage = 0; stage < 3; stage++) {
            bow.override().predicate(modLoc("pulling"), 1.0F).predicate(modLoc("pull"), from[stage])
                    .model(new ModelFile.UncheckedModelFile(modLoc("item/bone_bow_pulling_" + stage))).end();
        }
        getBuilder("sinister_stone_on").parent(new ModelFile.UncheckedModelFile(mcLoc("item/generated")))
                .texture("layer0", modLoc("item/sinister_stone_on"));
        basicItem(ModItems.SINISTER_STONE.get()).override().predicate(modLoc("active"), 1.0F)
                .model(new ModelFile.UncheckedModelFile(modLoc("item/sinister_stone_on"))).end();
        ModBlocks.TALLOW_CANDLES.values().forEach(candle ->
                withExistingParent(candle.getId().getPath(), modLoc("block/candle")));
        for (var bauble : java.util.List.of(ModItems.MUNDANE_AMULET, ModItems.MUNDANE_RING, ModItems.MUNDANE_BELT,
                ModItems.RUNIC_AMULET, ModItems.EMERGENCY_RUNIC_AMULET, ModItems.PROTECTION_RING,
                ModItems.RUNIC_RING, ModItems.CHARGED_RUNIC_RING, ModItems.REVITALIZING_RUNIC_RING,
                ModItems.RUNIC_GIRDLE, ModItems.KINETIC_RUNIC_GIRDLE)) {
            basicItem(bauble.get());
        }
        basicItem(ModItems.VIS_STONE.get());
        basicItem(ModItems.VIS_AMULET.get());
        basicItem(ModItems.THAUMOSTATIC_GIRDLE.get());
        basicItem(ModItems.TRIPLE_MEAT_TREAT.get());
        ModItems.MEAT_CHUNKS.values().forEach(chunk -> basicItem(chunk.get()));
        ModItems.APPRENTICE_RINGS.values().forEach(ring -> withExistingParent(ring.getId().getPath(),
                mcLoc("item/generated")).texture("layer0", modLoc("item/apprentice_ring")));
        withExistingParent("liquid_death_bucket", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/legacy/liquid_death_bucket"));
        for (var egg : java.util.List.of(ModItems.CULTIST_KNIGHT_SPAWN_EGG, ModItems.CULTIST_CLERIC_SPAWN_EGG,
                ModItems.ELDRITCH_CRAB_SPAWN_EGG, ModItems.INHABITED_ZOMBIE_SPAWN_EGG,
                ModItems.ELDRITCH_GUARDIAN_SPAWN_EGG, ModItems.MIND_SPIDER_SPAWN_EGG,
                ModItems.ELDRITCH_WARDEN_SPAWN_EGG, ModItems.ELDRITCH_GOLEM_SPAWN_EGG, ModItems.CULTIST_LEADER_SPAWN_EGG,
                ModItems.CULTIST_PORTAL_SPAWN_EGG, ModItems.TAINTACLE_TINY_SPAWN_EGG,
                ModItems.TAINTACLE_GIANT_SPAWN_EGG)) {
            withExistingParent(egg.getId().getPath(), mcLoc("item/template_spawn_egg"));
        }
        for (String hoard : new String[] {"coin", "knowledge_fragment", "tainted_goo", "taint_tendril"}) {
            withExistingParent(hoard, mcLoc("item/generated")).texture("layer0", modLoc("item/legacy/" + hoard));
        }
        withExistingParent("mana_bean", mcLoc("item/generated")).texture("layer0", modLoc("item/mana_bean"));
        withExistingParent("wispy_essence", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/legacy/wispy_essence"));
        for (var egg : java.util.List.of(ModItems.ANGRY_ZOMBIE_SPAWN_EGG, ModItems.FURIOUS_ZOMBIE_SPAWN_EGG,
                ModItems.FIREBAT_SPAWN_EGG, ModItems.WISP_SPAWN_EGG, ModItems.PECH_SPAWN_EGG,
                ModItems.TAINT_CRAWLER_SPAWN_EGG, ModItems.TAINT_SWARM_SPAWN_EGG, ModItems.TAINTACLE_SPAWN_EGG,
                ModItems.TAINT_SPORE_SPAWN_EGG, ModItems.TAINT_SPORE_SWARMER_SPAWN_EGG,
                ModItems.TAINTED_COW_SPAWN_EGG, ModItems.TAINTED_PIG_SPAWN_EGG, ModItems.TAINTED_CHICKEN_SPAWN_EGG,
                ModItems.TAINTED_SHEEP_SPAWN_EGG, ModItems.TAINTED_CREEPER_SPAWN_EGG,
                ModItems.TAINTED_VILLAGER_SPAWN_EGG, ModItems.THAUMIC_SLIME_SPAWN_EGG)) {
            withExistingParent(egg.getId().getPath(), mcLoc("item/template_spawn_egg"));
        }
        withExistingParent("tallow", mcLoc("item/generated")).texture("layer0", modLoc("item/legacy/tallow"));
        basicItem(ModItems.SALIS_MUNDUS.get());
        basicItem(ModItems.ENCHANTED_FABRIC.get());
        basicItem(ModItems.ALUMENTUM.get());
        basicItem(ModItems.THAUMOMETER.get());
        basicItem(ModItems.SCRIBING_TOOLS.get());
        // original ItemResearchNotes: a tinted overlay; a finished note is a discovery
        ModelFile discovery = withExistingParent("research_notes_complete", "item/generated")
                .texture("layer0", modLoc("item/discovery")).texture("layer1", modLoc("item/discovery_overlay"));
        withExistingParent("research_notes", "item/generated")
                .texture("layer0", modLoc("item/research_notes")).texture("layer1", modLoc("item/research_notes_overlay"))
                .override().predicate(ThaumicRekindled.id("complete"), 1).model(discovery).end();
        basicItem(ModItems.THAUMONOMICON.get());
        basicItem(ModItems.THAUMONOMICON_CHEAT.get());

        ModBlocks.PLANTS.forEach(plant -> {
            String name = plant.getId().getPath();
            withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name));
        });

        ModBlocks.WOODS.forEach(wood -> {
            String name = wood.sapling().getId().getPath();
            withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name));
        });

    }

    private static void held(ItemModelBuilder model, ItemDisplayContext context, float rx, float ry, float rz,
            float tx, float ty, float tz, float scale) {
        model.transforms().transform(context).rotation(rx, ry, rz).translation(tx, ty, tz).scale(scale).end().end();
    }

    private void heldAsBlock(String name, String particle) {
        withExistingParent(name, mcLoc("block/block")).texture("particle", modLoc(particle));
    }

    private void wands() {
        var wand = getBuilder("wand").parent(new net.neoforged.neoforge.client.model.generators.ModelFile
                .UncheckedModelFile("builtin/entity")).texture("particle", modLoc("item/wand/rod_greatwood"));
        held(wand, ItemDisplayContext.GUI, 0, 45, -45, 0, 0, 0, 0.72F);
        held(wand, ItemDisplayContext.GROUND, 0, 0, 0, 0, 2, 0, 0.5F);
        held(wand, ItemDisplayContext.FIXED, 0, 0, -45, 0, 0, 0, 0.8F);
        held(wand, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, 0, -90, 10, 0, 3.5F, 1.5F, 0.85F);
        held(wand, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, 0, 90, -10, 0, 3.5F, 1.5F, 0.85F);
        held(wand, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, 0, -90, -20, 1.13F, 3.2F, 1.13F, 0.68F);
        held(wand, ItemDisplayContext.FIRST_PERSON_LEFT_HAND, 0, 90, 20, 1.13F, 3.2F, 1.13F, 0.68F);
        held(wand, ItemDisplayContext.HEAD, 0, 0, 0, 0, 13, 7, 1.0F);
        var staff = getBuilder("staff").parent(new net.neoforged.neoforge.client.model.generators.ModelFile
                .UncheckedModelFile("builtin/entity")).texture("particle", modLoc("item/wand/rod_greatwood"));
        held(staff, ItemDisplayContext.GUI, 0, 45, -45, 0, 0, 0, 0.63F);
        held(staff, ItemDisplayContext.GROUND, 0, 0, 0, 0, 2, 0, 0.5F);
        held(staff, ItemDisplayContext.FIXED, 0, 0, -45, 0, 0, 0, 0.7F);
        held(staff, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, 0, -90, 10, 0, 3.5F, 1.5F, 0.85F);
        held(staff, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, 0, 90, -10, 0, 3.5F, 1.5F, 0.85F);
        held(staff, ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, 0, -90, -20, 1.13F, 3.2F, 1.13F, 0.68F);
        held(staff, ItemDisplayContext.FIRST_PERSON_LEFT_HAND, 0, 90, 20, 1.13F, 3.2F, 1.13F, 0.68F);
        held(staff, ItemDisplayContext.HEAD, 0, 0, 0, 0, 13, 7, 1.0F);

        for (String cap : ModItems.WAND_CAPS.keySet()) {
            withExistingParent("wand_cap_" + cap, mcLoc("item/generated"))
                    .texture("layer0", modLoc("item/wand/cap_" + cap));
            if (ModItems.INERT_CAPS.containsKey(cap)) {
                withExistingParent("wand_cap_" + cap + "_inert", mcLoc("item/generated"))
                        .texture("layer0", modLoc("item/wand/cap_" + cap + "_inert_mat"));
            }
        }
        java.util.stream.Stream.concat(ModItems.ELEMENTAL_TOOLS.keySet().stream(), java.util.stream.Stream.of(
                "primal_crusher")).forEach(tool -> withExistingParent(tool, mcLoc("item/handheld"))
                .texture("layer0", modLoc("item/legacy/" + tool)));
        basicItem(ModItems.FOCUS_POUCH.get());
        for (String part : new String[] {"primal_charm", "mirrored_glass"}) {
            withExistingParent(part, mcLoc("item/generated")).texture("layer0", modLoc("item/legacy/" + part));
        }
        withExistingParent("arcane_lamp", modLoc("block/arcane_lamp_on"));
        withExistingParent("growth_lamp", modLoc("block/growth_lamp_on"));
        withExistingParent("fertility_lamp", modLoc("block/fertility_lamp_on"));
        withExistingParent("recharge_pedestal", modLoc("block/recharge_pedestal"));
        withExistingParent("bath_salts", mcLoc("item/generated")).texture("layer0", modLoc("item/legacy/bath_salts"));
        withExistingParent("purifying_fluid_bucket", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/legacy/purifying_fluid_bucket"));
        withExistingParent("spa", modLoc("block/spa"));
        getBuilder("levitator").parent(new net.neoforged.neoforge.client.model.generators.ModelFile
                .UncheckedModelFile(modLoc("block/levitator_inventory")));
        getBuilder("arcane_ear").parent(new net.neoforged.neoforge.client.model.generators.ModelFile
                .UncheckedModelFile(modLoc("block/arcane_ear_on")));
        getBuilder("aura_node").parent(new net.neoforged.neoforge.client.model.generators.ModelFile
                .UncheckedModelFile("minecraft:builtin/entity"));
        getBuilder("hungry_chest").parent(new net.neoforged.neoforge.client.model.generators.ModelFile
                .UncheckedModelFile("minecraft:item/chest"));
        getBuilder("traveling_trunk").parent(new net.neoforged.neoforge.client.model.generators.ModelFile
                .UncheckedModelFile("minecraft:item/chest"));
        getBuilder("bellows").parent(new net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile(
                        "minecraft:builtin/entity"))
                .transforms()
                .transform(net.minecraft.world.item.ItemDisplayContext.GUI).rotation(30, 225, 0).scale(0.625F).end()
                .transform(net.minecraft.world.item.ItemDisplayContext.GROUND).translation(0, 3, 0).scale(0.25F).end()
                .transform(net.minecraft.world.item.ItemDisplayContext.FIXED).scale(0.5F).end()
                .transform(net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                .rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.375F).end()
                .transform(net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                .rotation(0, 45, 0).scale(0.4F).end()
                .end();
        java.util.List<String> devices = new java.util.ArrayList<>(java.util.List.of("centrifuge", "crystallizer",
                "arcane_bore", "arcane_bore_base", "vis_relay", "workbench_charger", "node_transducer",
                "deconstruction_table", "node_jar", "mixed_crystal", "wooden_table", "arcane_workbench",
                "focal_manipulator", "banner", "crimson_banner", "infusion_matrix", "brain_jar"));
        ModBlocks.CRYSTALS.values().forEach(crystal -> devices.add(crystal.getId().getPath()));
        for (String device : devices) {
            getBuilder(device).parent(new net.neoforged.neoforge.client.model.generators.ModelFile
                            .UncheckedModelFile("minecraft:builtin/entity"))
                    .transforms()
                    .transform(net.minecraft.world.item.ItemDisplayContext.GUI).rotation(30, 225, 0).scale(0.625F)
                    .end()
                    .transform(net.minecraft.world.item.ItemDisplayContext.GROUND).translation(0, 3, 0).scale(0.25F)
                    .end()
                    .transform(net.minecraft.world.item.ItemDisplayContext.FIXED).scale(0.5F).end()
                    .transform(net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                    .rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.375F).end()
                    .transform(net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                    .rotation(0, 45, 0).scale(0.4F).end()
                    .end();
        }

        // the banner stands two blocks tall
        for (String banner : java.util.List.of("banner", "crimson_banner")) {
            getBuilder(banner).transforms()
                    .transform(net.minecraft.world.item.ItemDisplayContext.GUI).rotation(30, 225, 0).scale(0.3125F)
                    .end()
                    .transform(net.minecraft.world.item.ItemDisplayContext.GROUND).translation(0, 3, 0).scale(0.125F)
                    .end()
                    .transform(net.minecraft.world.item.ItemDisplayContext.FIXED).scale(0.25F).end()
                    .transform(net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                    .rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.1875F).end()
                    .transform(net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                    .rotation(0, 45, 0).scale(0.2F).end()
                    .end();
        }
        java.util.List<String> ornamented = java.util.List.of("hellbat", "trade", "warding");
        ModItems.FOCI.keySet().stream().filter(name -> !ornamented.contains(name)).forEach(name -> withExistingParent(
                "focus_" + name, mcLoc("item/generated")).texture("layer0", modLoc("item/wand/focus_" + name)));
        // original two render passes: the ornament under the focus
        for (String name : ornamented) {
            withExistingParent("focus_" + name, mcLoc("item/generated"))
                    .texture("layer0", modLoc("item/wand/focus_" + name + "_ornament"))
                    .texture("layer1", modLoc("item/wand/focus_" + name));
        }

        // the wooden rod has no item; it is a plain stick
        for (String rod : ModItems.WAND_RODS.keySet()) {
            String picture = rod.endsWith("_staff")
                    ? "item/wand/staff_rod_" + rod.substring(0, rod.length() - "_staff".length())
                    : "item/wand/rod_" + rod;
            withExistingParent("wand_rod_" + rod, mcLoc("item/handheld")).texture("layer0", modLoc(picture));
        }
    }

    private void distillery() {
        basicItem(ModItems.FILTER.get());
        basicItem(ModItems.VOID_SEED.get());
        basicItem(ModItems.VOID_INGOT.get());
        basicItem(ModItems.VOID_NUGGET.get());

        withExistingParent("phial_filled", mcLoc("item/generated"))
                // original ItemEssence: the glass first, the tinted essence over it
                .texture("layer0", modLoc("item/phial"))
                .texture("layer1", modLoc("item/phial_contents"));
        withExistingParent("jar_label_written", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/jar_label"))
                .texture("layer1", modLoc("item/jar_label_overlay"));

        filled("phial", "phial_filled");
        filled("jar_label", "jar_label_written");
    }

    private void filled(String name, String full) {
        withExistingParent(name, mcLoc("item/generated"))
                .texture("layer0", modLoc("item/" + name))
                .override()
                        .predicate(ThaumicRekindled.id("filled"), 1)
                        .model(getExistingFile(modLoc("item/" + full)))
                        .end();
    }

    // display poses written out: a model has one parent, and these need theirs for the shape
    private ItemModelBuilder held(String name, ResourceLocation model) {
        return held(withExistingParent(name, model));
    }

    // drawn by DeviceItemRenderer, held like a block
    private ItemModelBuilder drawn(String name, String particle) {
        return held(getBuilder(name).parent(new ModelFile.UncheckedModelFile("minecraft:builtin/entity"))
                .texture("particle", modLoc("block/legacy/" + particle)));
    }

    private ItemModelBuilder held(ItemModelBuilder model) {
        return model
                .transforms()
                .transform(ItemDisplayContext.GUI)
                        .rotation(30, 225, 0).scale(0.625F).end()
                .transform(ItemDisplayContext.GROUND)
                        .translation(0, 3, 0).scale(0.25F).end()
                .transform(ItemDisplayContext.FIXED)
                        .scale(0.5F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                        .rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.375F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                        .rotation(0, 45, 0).scale(0.4F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                        .rotation(0, 225, 0).scale(0.4F).end()
                .end();
    }

    // original BlockTubeRenderer.renderInventoryBlock
    private void tubes() {
        tube("tube", "pipe_1").box(7, 0, 7, 9, 16, 9, "arm").box(6.5F, 6.5F, 6.5F, 9.5F, 9.5F, 9.5F, "joint");
        tube("tube_valve", "pipe_1").box(7, 0, 7, 9, 16, 9, "arm").box(6, 6, 6, 10, 10, 10, "box");
        tube("tube_oneway", "pipe_1").box(7, 0, 7, 9, 16, 9, "arm")
                .box(6.984F, 1.6F, 6.984F, 9.016F, 14.4F, 9.016F, "arrow")
                .box(6.5F, 6.5F, 6.5F, 9.5F, 9.5F, 9.5F, "joint");
        tube("tube_restrict", "pipe_restrict").box(7, 0, 7, 9, 16, 9, "arm")
                .box(6.5F, 6.5F, 6.5F, 9.5F, 9.5F, 9.5F, "arm");
        tube("tube_filter", "pipe_1").box(7, 0, 7, 9, 16, 9, "arm")
                .box(5.5F, 5.5F, 5.5F, 10.5F, 10.5F, 10.5F, "filter")
                .box(5.49F, 5.49F, 5.49F, 10.51F, 10.51F, 10.51F, "core");
        tube("tube_buffer", "pipe_buffer").box(4, 4, 4, 12, 12, 12, "arm").box(7, 0, 7, 9, 16, 9, "arm");
    }

    private TubeItem tube(String name, String arm) {
        var model = withExistingParent(name, mcLoc("block/block")).renderType("cutout")
                .texture("particle", modLoc("block/legacy/" + arm))
                .texture("arm", modLoc("block/legacy/" + arm))
                .texture("joint", modLoc("block/legacy/pipe_3"))
                .texture("box", modLoc("block/legacy/pipe_2"))
                .texture("arrow", modLoc("block/legacy/pipe_oneway"))
                .texture("filter", modLoc("block/legacy/pipe_filter"))
                .texture("core", modLoc("block/legacy/pipe_filter_core"));
        return new TubeItem(model);
    }

    private record TubeItem(net.neoforged.neoforge.client.model.generators.ItemModelBuilder model) {
        TubeItem box(float x1, float y1, float z1, float x2, float y2, float z2, String texture) {
            model.element().from(x1, y1, z1).to(x2, y2, z2)
                    .allFaces((side, face) -> face.texture("#" + texture)).end();
            return this;
        }
    }

    private void golemancy() {
        for (var placer : ModItems.GOLEM_PLACERS.values()) {
            String name = placer.getId().getPath();
            ResourceLocation body = modLoc("item/" + name);
            ModelFile advanced = withExistingParent(name + "_advanced", mcLoc("item/generated"))
                    .texture("layer0", body).texture("layer1", modLoc("item/golem_over_adv"));
            ModelFile cored = withExistingParent(name + "_cored", mcLoc("item/generated"))
                    .texture("layer0", body).texture("layer1", modLoc("item/golem_over_core"));
            ModelFile both = withExistingParent(name + "_advanced_cored", mcLoc("item/generated"))
                    .texture("layer0", body).texture("layer1", modLoc("item/golem_over_adv"))
                    .texture("layer2", modLoc("item/golem_over_core"));
            basicItem(placer.get())
                    .override().predicate(modLoc("golem_parts"), 0.33F).model(advanced).end()
                    .override().predicate(modLoc("golem_parts"), 0.66F).model(cored).end()
                    .override().predicate(modLoc("golem_parts"), 1.0F).model(both).end();
        }
        basicItem(ModItems.GOLEM_CORE_BLANK.get());
        ModItems.GOLEM_CORES.forEach(core -> basicItem(core.get()));
        ModItems.GOLEM_UPGRADES.forEach(upgrade -> basicItem(upgrade.get()));
        ModItems.GOLEM_ACCESSORIES.forEach(accessory -> basicItem(accessory.get()));
        basicItem(ModItems.GOLEMANCERS_BELL.get());
    }
}
