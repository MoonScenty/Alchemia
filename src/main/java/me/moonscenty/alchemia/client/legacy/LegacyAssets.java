package me.moonscenty.alchemia.client.legacy;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.moonscenty.alchemia.golem.GolemParts;
import me.moonscenty.alchemia.golem.GolemType;
import me.moonscenty.alchemia.registry.ModAspects;
import me.moonscenty.alchemia.wand.FocusUpgrade;

public final class LegacyAssets {
    // ColorizerFoliage.getFoliageColorBasic()
    // BlockMagicalLeaves.colorMultiplier
    private static final int SILVERWOOD = 0x8899AA;
    // BlockCustomOreItem.colors
    private static final int AIR_SHARD = 0xFFFF7E;
    private static final int FIRE_SHARD = 0xFF3C01;
    private static final int WATER_SHARD = 0x0090FF;
    private static final int EARTH_SHARD = 0x00A000;
    private static final int ORDER_SHARD = 0xEECCFF;
    private static final int ENTROPY_SHARD = 0x555577;
    private static final int EFFECT_CELL = 18;
    private static final int EFFECT_TOP = 198;
    private static final int NODE_CELL = 64;

    public static final String FORTRESS_ARMOUR = "fortress_armour";
    public static final String FORTRESS_ARMOUR_LOWER = "fortress_armour_lower";

    public static final String ROBE = "robe";
    public static final String ROBE_SKIRT = "robe_skirt";
    public static final String KNIGHT_ARMOUR = "knight_armour";
    public static final String KNIGHT_ARMOUR_LOWER = "knight_armour_lower";
    public static final String ELDRITCH_CRAB = "eldritch_crab";
    public static final String BANNER = "banner";
    public static final String CUBE = "cube";
    public static final String ELDRITCH_GOLEM = "eldritch_golem";
    public static final String LEADER_ARMOUR = "leader_armour";
    public static final String LEADER_ARMOUR_LOWER = "leader_armour_lower";
    public static final String TAINTACLE_GIANT = "taintacle_giant";
    public static final String ADV_FURNACE_MESH = "models/legacy/advanced_alchemical_furnace.obj";
    public static final String RESERVOIR_MESH = "models/legacy/essentia_reservoir.obj";
    public static final String OBELISK_CAP_MESH = "models/legacy/obelisk_cap.obj";
    public static final String CRAB_VENT_MESH = "models/legacy/crabvent.obj";
    public static final String HEMIS_MESH = "models/legacy/hemis.obj";
    public static final String HARNESS_MESH = "models/legacy/hoverharness.obj";
    public static final String GOLEM_BUCKET_MESH = "models/legacy/golem_bucket.obj";
    public static final String ELDRITCH_GUARDIAN = "eldritch_guardian";

    public static final String INFUSER = "infuser";
    public static final String INFUSER_GLOW = "infuser_glow";

    public static final String BELLOWS = "bellows";
    public static final String CRYSTAL = "crystal";

    public static final String RESEARCH_TABLE = "research_table";
    public static final String TABLE = "table";
    public static final String WORKBENCH = "workbench";

    public static final String PILLAR_MESH = "models/legacy/pillar.obj";
    public static final String ORB_MESH = "models/legacy/orb.obj";

    public static final String STRANGE_CRYSTALS_MESH = "models/legacy/strange_crystals.obj";

    public static final String STABILIZER_MESH = "models/legacy/node_stabilizer.obj";

    public static final String RELAY_MESH = "models/legacy/vis_relay.obj";
    public static final String CRYSTALLIZER_MESH = "models/legacy/crystallizer.obj";
    public static final String THAUMATORIUM_MESH = "models/legacy/thaumatorium.obj";
    public static final String CENTRIFUGE = "centrifuge";
    public static final String BRAIN = "brain";
    public static final String BORE = "bore";
    public static final String BORE_EMITTER = "bore_emitter";
    public static final String BORE_BASE = "bore_base";
    public static final String JAR = "jar";

    public static final String WAND = "wand";


    public static final String ALEMBIC_MESH = "models/legacy/alembic.obj";


    public static final String VALVE = "valve";
    public static final String FIREBAT = "firebat";
    public static final String PECH = "pech";
    public static final String TAINTACLE = "taintacle";
    public static final String TAINTACLE_TINY = "taintacle_tiny";
    public static final String TAINT_SPORE = "taint_spore";
    public static final String TAINT_SPORE_SWARMER = "taint_spore_swarmer";
    public static final String MANA_POD = "mana_pod";
    public static final String GOLEM = "golem";
    public static final String GOLEM_ACCESSORIES = "golem_accessories";
    public static final String TRAVELING_TRUNK = "traveling_trunk";

    public static final String SCANNER_MESH = "models/legacy/scanner.obj";

    private static final String MODEL_CLASSES = "thaumcraft/client/renderers/models/";

    private static final Map<FocusUpgrade, String> ORIGINAL_UPGRADE = originalUpgrades();

    public static final List<LegacyAsset> ALL = build();

    public static final Map<String, List<LegacyModelSource>> MODELS = Map.ofEntries(
            model(FORTRESS_ARMOUR, "gear/ModelFortressArmor", "(F)V", 1.0F),
            model(FORTRESS_ARMOUR_LOWER, "gear/ModelFortressArmor", "(F)V", 0.5F),
            model(ROBE, "gear/ModelRobe", "(F)V", 1.0F),
            model(ROBE_SKIRT, "gear/ModelRobe", "(F)V", 0.5F),
            model(VALVE, "ModelTubeValve", "()V"),
            model(WAND, "gear/ModelWand", "()V"),
            model(FIREBAT, "entities/ModelFireBat", "()V"),
            model(PECH, "entities/ModelPech", "()V"),
            model(TAINTACLE, "entities/ModelTaintacle", "(I)V", 10),
            model(ELDRITCH_GUARDIAN, "entities/ModelEldritchGuardian", "()V"),
            model(ELDRITCH_GOLEM, "entities/ModelEldritchGolem", "()V"),
            model(LEADER_ARMOUR, "gear/ModelLeaderArmor", "(F)V", 1.0F),
            model(LEADER_ARMOUR_LOWER, "gear/ModelLeaderArmor", "(F)V", 0.5F),
            model(TAINTACLE_GIANT, "entities/ModelTaintacle", "(I)V", 14),
            model(CUBE, "ModelCube", "(I)V", 0),
            model(BANNER, "ModelBanner", "()V"),
            model(ELDRITCH_CRAB, "entities/ModelEldritchCrab", "()V"),
            model(KNIGHT_ARMOUR, "gear/ModelKnightArmor", "(F)V", 1.0F),
            model(KNIGHT_ARMOUR_LOWER, "gear/ModelKnightArmor", "(F)V", 0.5F),
            model(TAINTACLE_TINY, "entities/ModelTaintacle", "(I)V", 6),
            model(TAINT_SPORE, "entities/ModelTaintSpore", "()V"),
            model(TAINT_SPORE_SWARMER, "entities/ModelTaintSporeSwarmer", "()V"),
            model(MANA_POD, "ModelManaPod", "()V"),
            model(GOLEM, "entities/ModelGolem", "(Z)V", 0),
            model(GOLEM_ACCESSORIES, "entities/ModelGolemAccessories", "(FF)V", 0.0F, 30.0F),
            model(TRAVELING_TRUNK, "entities/ModelTrunk", "()V"),
            model(CENTRIFUGE, "ModelCentrifuge", "()V"),
            model(BORE, "ModelBore", "()V"),
            model(BORE_EMITTER, "ModelBoreEmit", "()V"),
            model(BORE_BASE, "ModelBoreBase", "()V"),
            model(BRAIN, "ModelBrain", "()V"),
            model(JAR, "ModelJar", "()V"),
            model(BELLOWS, "ModelBellows", "()V"),
            model(CRYSTAL, "ModelCrystal", "()V"),
            model(RESEARCH_TABLE, "ModelResearchTable", "()V"),
            model(TABLE, "ModelTable", "()V"),
            model(WORKBENCH, "ModelArcaneWorkbench", "()V"),
            model(INFUSER, "ModelCube", "(I)V", 0),
            model(INFUSER_GLOW, "ModelCube", "(I)V", 32));

    private LegacyAssets() {
    }

    private static Map.Entry<String, List<LegacyModelSource>> model(String key, String className, String descriptor,
            Object... arguments) {
        return Map.entry(key, List.of(new LegacyModelSource(LegacyEdition.FOUR, MODEL_CLASSES + className,
                descriptor, arguments)));
    }

    private static List<LegacyAsset> build() {
        List<LegacyAsset> all = new ArrayList<>();
        baseResources(all);
        aspects(all);
        effects(all);
        research(all);
        aura(all);
        wands(all);
        essentia(all);
        infusion(all);
        gear(all);
        sundries(all);
        cult(all);
        golemancy(all);
        leftovers(all);
        // original ItemThaumometer: a blank icon, the scanner is drawn from its model
        all.add(item("thaumometer", "blank"));
        return List.copyOf(all);
    }

    private static void aspects(List<LegacyAsset> all) {
        ModAspects.ASPECTS.getEntries().forEach(aspect -> {
            String tag = aspect.getId().getPath();
            all.add(LegacyAsset.of("textures/aspect/" + tag + ".png").four("textures/aspects/" + tag + ".png"));
        });
        all.add(LegacyAsset.of("textures/aspect/background.png").four("textures/aspects/_back.png"));
        all.add(LegacyAsset.of("textures/aspect/unknown.png").four("textures/aspects/_unknown.png"));
    }

    private static void effects(List<LegacyAsset> all) {
        effect(all, "taint_poison", 3, 1);
        effect(all, "flux_flu", 5, 1);
        effect(all, "flux_phage", 6, 1);
        effect(all, "unnatural_hunger", 7, 1);
        effect(all, "sun_scorned", 6, 2);
        effect(all, "blurred_vision", 5, 2);
        effect(all, "deadly_gaze", 4, 2);
        effect(all, "thaumarhia", 7, 2);
        effect(all, "warp_ward", 3, 2);
    }

    private static void effect(List<LegacyAsset> all, String name, int column, int row) {
        all.add(LegacyAsset.of("textures/mob_effect/" + name + ".png")
                .four("textures/misc/potions.png")
                .cropped(column * EFFECT_CELL, EFFECT_TOP + row * EFFECT_CELL, EFFECT_CELL, EFFECT_CELL));
    }

    private static void research(List<LegacyAsset> all) {
        all.add(LegacyAsset.of(SCANNER_MESH).four("textures/models/scanner.obj"));
        all.add(LegacyAsset.of("textures/item/legacy/scanner.png").four("textures/models/scanner.png"));
        all.add(LegacyAsset.of("textures/item/legacy/scanscreen.png").four("textures/models/scanscreen.png"));
        all.add(item("thaumonomicon", "thaumonomicon"));
        all.add(item("research_notes", "researchnotes"));
        all.add(item("thaumonomicon_cheat", "thaumonomiconcheat"));
        all.add(item("research_notes_overlay", "researchnotesoverlay"));
        all.add(item("discovery", "discovery"));
        all.add(item("discovery_overlay", "discoveryoverlay"));
        all.add(item("scribing_tools", "inkwell"));
        all.add(LegacyAsset.of("textures/misc/script.png").four("textures/misc/script.png"));
        // original pictures set into research text
        for (String picture : new String[] {"research1", "research2", "research3", "research4", "research5",
                "eldritchajor1", "eldritchajor2"}) {
            all.add(LegacyAsset.of("textures/misc/" + picture + ".png").four("textures/misc/" + picture + ".png"));
        }

        String[] branches = {"basics", "thaumaturgy", "alchemy", "artifice", "golemancy", "eldritch"};
        for (String branch : branches) {
            all.add(LegacyAsset.of("textures/gui/research_background/" + branch + ".png")
                    .four(branch.equals("eldritch") ? "textures/gui/gui_researchbackeldritch.png"
                            : "textures/gui/gui_researchback.png"));
        }

        all.add(LegacyAsset.of("textures/gui/research_table.png").four("textures/gui/guiresearchtable2.png"));
        all.add(LegacyAsset.of("textures/gui/research_parchment.png").four("textures/misc/parchment3.png"));
        all.add(LegacyAsset.of("textures/gui/research_hex.png").four("textures/gui/hex1.png"));
        all.add(LegacyAsset.of("textures/gui/research_hex_lit.png").four("textures/gui/hex2.png"));

        all.add(LegacyAsset.of("textures/entity/research_table.png").four("textures/models/restable.png")
                .forModel(RESEARCH_TABLE));
        all.add(LegacyAsset.of("textures/entity/research_table_scroll.png").four("textures/models/restable2.png")
                .forModel(RESEARCH_TABLE));
        all.add(block("research_table_quill", "tablequill"));
        all.add(LegacyAsset.of("textures/entity/research_table_parchment.png").four("textures/misc/parchment.png"));
        all.add(LegacyAsset.of("textures/entity/table.png").four("textures/models/table.png").forModel(TABLE));
        all.add(LegacyAsset.of("textures/entity/deconstruction_table.png").four("textures/models/decontable.png")
                .forModel(WORKBENCH));
        all.add(LegacyAsset.of("textures/entity/arcane_workbench.png").four("textures/models/worktable.png")
                .forModel(WORKBENCH));
        all.add(LegacyAsset.of("textures/entity/focal_manipulator.png").four("textures/models/wandtable.png")
                .forModel(WORKBENCH));
        all.add(LegacyAsset.of("textures/gui/deconstruction_table.png").four("textures/gui/gui_decontable.png"));
        all.add(block("legacy/woodplain", "woodplain"));

        all.add(LegacyAsset.of("textures/gui/research_browser.png").four("textures/gui/gui_research.png"));
        all.add(LegacyAsset.of("textures/gui/research_book.png").four("textures/gui/gui_researchbook.png"));
        all.add(LegacyAsset.of("textures/gui/research_book_overlay.png")
                .four("textures/gui/gui_researchbook_overlay.png"));
        all.add(LegacyAsset.of("textures/gui/research_category/basics.png")
                .four("textures/items/thaumonomiconcheat.png"));
        String[][] tabs = {{"thaumaturgy", "r_thaumaturgy"}, {"alchemy", "r_crucible"}, {"artifice", "r_artifice"},
                {"golemancy", "r_golemancy"}, {"eldritch", "r_eldritch"}};
        for (String[] tab : tabs) {
            all.add(LegacyAsset.of("textures/gui/research_category/" + tab[0] + ".png")
                    .four("textures/misc/" + tab[1] + ".png"));
        }
        // research drawn with a picture of its own rather than an item
        String[][] icons = {{"aspects", "misc/r_aspects"}, {"pech", "misc/r_pech"}, {"nodes", "misc/r_nodes"},
                {"prim_node", "misc/r_nodes_2"},
                {"warp", "misc/r_warp"}, {"enchant", "misc/r_enchant"}, {"node_tapper1", "misc/r_nodetap1"},
                {"node_preserve", "misc/r_nodepreserve"}, {"node_tapper2", "misc/r_nodetap2"},
                {"researcher1", "misc/r_researcher1"}, {"researcher2", "misc/r_researcher2"}, {"research_dupe", "misc/r_resdupe"},
                {"eldritch_minor", "misc/r_eldritchminor"}, {"eldritch_major", "misc/r_eldritchmajor"},
                {"enter_outer", "misc/r_outer"}, {"outer_rev", "misc/r_outerrev"},
                {"infernal_furnace", "misc/r_infernalfurnace"}, {"runic_augmentation", "misc/r_runicupg"},
                {"infusion_enchantment", "misc/r_enchant"}, {"mask_grinning_devil", "misc/r_mask0"},
                {"mask_angry_ghost", "misc/r_mask1"}, {"mask_sipping_fiend", "misc/r_mask2"},
                {"alchemical_duplication", "misc/r_alchmult"}, {"alchemical_manufacture", "misc/r_alchman"},
                {"entropic_processing", "misc/r_alchent"}, {"thaumatorium", "blocks/alchemyblock"},
                {"vamp_bat", "foci/vampirebats"}};
        for (String[] icon : icons) {
            all.add(LegacyAsset.of("textures/gui/research_icon/" + icon[0] + ".png")
                    .four("textures/" + icon[1] + ".png"));
        }
    }

    private static void aura(List<LegacyAsset> all) {
        all.add(LegacyAsset.of(STABILIZER_MESH).four("textures/models/node_stabilizer.obj"));
        all.add(LegacyAsset.of("textures/entity/node_stabilizer.png").four("textures/models/node_stabilizer.png"));
        all.add(LegacyAsset.of("textures/item/legacy/node_stabilizer.png")
                .four("textures/models/node_stabilizer.png"));
        all.add(LegacyAsset.of("textures/entity/node_stabilizer_over.png")
                .four("textures/models/node_stabilizer_over.png"));
        all.add(LegacyAsset.of("textures/entity/node_converter.png").four("textures/models/node_converter.png"));
        all.add(LegacyAsset.of("textures/item/legacy/node_converter.png").four("textures/models/node_converter.png"));
        all.add(LegacyAsset.of("textures/entity/node_converter_over.png")
                .four("textures/models/node_converter_over.png"));
        all.add(LegacyAsset.of("textures/item/legacy/vis_relay.png").four("textures/models/vis_relay.png"));
        all.add(LegacyAsset.of("textures/misc/energized_ring.png").four("textures/items/lightningringv.png"));
        all.add(block("flux_gas", "fluxgas"));

        all.add(LegacyAsset.of("textures/entity/node_core.png").four("textures/misc/nodes.png")
                .cropped(0, 0, 32 * NODE_CELL, NODE_CELL));
        all.add(LegacyAsset.of("textures/entity/wisp.png").four("textures/misc/wisp.png"));
        all.add(LegacyAsset.of("textures/misc/warded_glass.png").four("textures/blocks/wardedglass.png"));
        all.add(LegacyAsset.of("textures/misc/nodes.png").four("textures/misc/nodes.png"));
        all.add(LegacyAsset.of("textures/entity/node_bubble.png").four("textures/misc/node_bubble.png"));

        all.add(block("obsidian_tile", "obsidiantile"));
        all.add(block("obsidian_totem_base", "obsidiantotembase"));
        all.add(block("obsidian_totem_shaded", "obsidiantotembaseshaded"));
        for (int carved = 1; carved <= 4; carved++) {
            all.add(block("obsidian_totem_" + carved, "obsidiantotem" + carved));
        }
        all.add(block("taint_crust", "taint_crust"));
        all.add(block("taint_soil", "taint_soil"));
        all.add(LegacyAsset.of("textures/block/legacy/taint_fibres.png").four("textures/blocks/taint_fibres.png"));
        for (String grown : List.of("taintgrass1", "taintgrass2", "taint_spore_stalk_1", "taint_spore_stalk_2",
                "taint_over_1", "taint_over_2", "taint_over_3")) {
            all.add(block("legacy/" + grown, grown));
        }
        all.add(block("flux_goo_still", "fluxgoo"));
        all.add(block("flux_goo_flow", "fluxgoo"));
    }

    // ours: plain is the loose part, _mat the picture laid on the wand
    private static void wands(List<LegacyAsset> all) {
        String[][] caps = {{"iron", "iron"}, {"copper", "copper"}, {"gold", "gold"}, {"silver", "silver"}, {"thaumium", "thaumium"},
                {"void", "void"}};
        for (String[] cap : caps) {
            all.add(wandPart("cap_" + cap[0], "items/wand_cap_" + cap[1]));
            all.add(wandPart("cap_" + cap[0] + "_mat", "models/wand_cap_" + cap[1]));
        }
        all.add(wandPart("cap_silver_inert_mat", "items/wand_cap_silver_inert"));
        all.add(wandPart("cap_thaumium_inert_mat", "items/wand_cap_thaumium_inert"));
        all.add(wandPart("cap_void_inert_mat", "items/wand_cap_void_inert"));

        for (String rod : List.of("greatwood", "silverwood", "obsidian", "ice", "quartz", "reed", "blaze", "bone")) {
            all.add(wandPart("rod_" + rod, "items/wand_rod_" + rod));
            all.add(wandPart("rod_" + rod + "_mat", "models/wand_rod_" + rod));
        }
        for (String rod : List.of("greatwood", "silverwood", "obsidian", "ice", "quartz", "reed", "blaze", "bone",
                "primal")) {
            all.add(wandPart("staff_rod_" + rod, "items/staff_rod_" + rod));
        }

        for (String focus : List.of("excavation", "fire", "frost", "hellbat", "pech", "primal", "shock", "trade")) {
            all.add(wandPart("focus_" + focus, "items/focus_" + focus));
        }
        all.add(wandPart("focus_hole", "items/focus_portablehole"));
        all.add(wandPart("focus_warding", "items/focus_warding"));
        all.add(wandPart("focus_warding_ornament", "items/focus_warding_orn"));
        all.add(wandPart("focus_hellbat_ornament", "items/focus_hellbat_orn"));
        all.add(wandPart("focus_trade_ornament", "items/focus_trade_orn"));
        for (String[] deep : new String[][] {{"pech", "pech"}, {"hole", "portablehole"}, {"primal", "primal"},
                {"warding", "warding"}}) {
            all.add(wandPart("focus_" + deep[0] + "_depth", "items/focus_" + deep[1] + "_depth"));
        }
        all.add(wandPart("focus_orb", "models/wand"));
        all.add(wandPart("focus_orb_halloween", "models/spec_h"));
        all.add(wandPart("rod_wood_mat", "models/wand_rod_wood"));
        all.add(wandPart("rod_primal_mat", "models/wand_rod_primal"));

        all.add(LegacyAsset.of("textures/gui/arcane_workbench.png").four("textures/gui/gui_arcaneworkbench.png"));
        all.add(LegacyAsset.of("textures/gui/focal_manipulator.png").four("textures/gui/gui_wandtable.png"));
        all.add(LegacyAsset.of("textures/gui/focus_wheel.png").four("textures/misc/radial.png"));
        all.add(LegacyAsset.of("textures/gui/focus_wheel_back.png").four("textures/misc/radial2.png"));
        for (FocusUpgrade upgrade : ORIGINAL_UPGRADE.keySet()) {
            all.add(LegacyAsset.of("textures/gui/focus_upgrade/" + upgrade.getSerializedName() + ".png")
                    .four("textures/foci/" + ORIGINAL_UPGRADE.get(upgrade) + ".png"));
        }

        all.add(LegacyAsset.of(RELAY_MESH).four("textures/models/vis_relay.obj"));
        all.add(LegacyAsset.of("textures/entity/vis_relay.png").four("textures/models/vis_relay.png"));
        all.add(LegacyAsset.of("textures/entity/centrifuge.png").four("textures/models/centrifuge.png")
                .forModel(CENTRIFUGE));
        all.add(LegacyAsset.of(CRYSTALLIZER_MESH).four("textures/models/crystalizer.obj"));
        all.add(LegacyAsset.of(THAUMATORIUM_MESH).four("textures/models/thaumatorium.obj"));
        for (String picture : List.of("mirrorframe", "mirrorframe2", "mirrorpane", "mirrorpaneopen", "mirrorpanetrans")) {
            all.add(LegacyAsset.of("textures/block/legacy/" + picture + ".png")
                    .four("textures/blocks/" + picture + ".png"));
        }
        all.add(LegacyAsset.of("textures/item/legacy/hand_mirror.png").four("textures/items/mirrorhand.png"));
        all.add(LegacyAsset.of("textures/gui/hand_mirror.png").four("textures/gui/guihandmirror.png"));
        all.add(LegacyAsset.of("textures/gui/hover_harness.png").four("textures/gui/guihoverharness.png"));
        all.add(LegacyAsset.of("textures/misc/mirror_tunnel.png").four("textures/misc/tunnel.png"));
        all.add(LegacyAsset.of("textures/misc/mirror_field.png").four("textures/misc/particlefield.png"));
        all.add(LegacyAsset.of("textures/misc/far_field.png").four("textures/misc/particlefield32.png"));
        all.add(LegacyAsset.of("textures/entity/bore.png").four("textures/models/Bore.png").forModel(BORE));
        all.add(LegacyAsset.of("textures/entity/jar.png").four("textures/models/jar.png").forModel(JAR));
        all.add(LegacyAsset.of("textures/entity/label.png").four("textures/models/label.png"));
        all.add(LegacyAsset.of("textures/misc/vignette.png").four("textures/misc/vignette.png"));
        all.add(LegacyAsset.of("textures/gui/arcane_bore.png").four("textures/gui/gui_arcanebore.png"));
        all.add(LegacyAsset.of("textures/misc/bore_beam_1.png").four("textures/misc/beam1.png"));
        all.add(LegacyAsset.of("textures/misc/bore_beam_2.png").four("textures/misc/beam2.png"));
        all.add(LegacyAsset.of("textures/entity/brain.png").four("textures/models/brain2.png").forModel(BRAIN));
        all.add(LegacyAsset.of("textures/entity/jar_brine.png").four("textures/models/jarbrine.png")
                .forModel(JAR));
        all.add(LegacyAsset.of("textures/block/legacy/flesh.png").four("textures/blocks/fleshblock.png"));
        all.add(LegacyAsset.of("textures/entity/thaumatorium.png").four("textures/models/thaumatorium.png"));
        all.add(LegacyAsset.of("textures/gui/thaumatorium.png").four("textures/gui/gui_thaumatorium.png"));
        all.add(LegacyAsset.of("textures/block/legacy/brain_box.png").four("textures/blocks/brainbox.png"));
        all.add(LegacyAsset.of("textures/entity/crystallizer.png").four("textures/models/crystalizer.png"));

        for (String skin : List.of("firebat", "vampirebat")) {
            all.add(LegacyAsset.of("textures/entity/" + skin + ".png")
                    .four("textures/models/" + skin + ".png").forModel(FIREBAT));
        }

        all.add(LegacyAsset.of("textures/entity/angry_zombie.png").four("textures/models/bzombie.png"));
    }

    private static void essentia(List<LegacyAsset> all) {
        all.add(LegacyAsset.of(ALEMBIC_MESH).four("textures/models/alembic.obj"));
        all.add(LegacyAsset.of(ORB_MESH).four("textures/models/orb.obj"));
        all.add(LegacyAsset.of("textures/entity/frost_shard.png").four("textures/blocks/frostshard.png"));
        all.add(block("frost_shard", "frostshard"));
        all.add(LegacyAsset.of("textures/entity/alembic.png").four("textures/models/alembic.png"));
        all.add(LegacyAsset.of("textures/item/legacy/alembic.png").four("textures/models/alembic.png"));

        all.add(LegacyAsset.of("textures/entity/valve.png").four("textures/models/valve.png").forModel(VALVE));
        for (String face : List.of("jar_side", "jar_top", "jar_bottom", "jar_side_void", "jar_top_void",
                "animatedglow")) {
            all.add(LegacyAsset.of("textures/block/legacy/" + face + ".png").four("textures/blocks/" + face + ".png"));
        }
        for (String pipe : List.of("pipe_1", "pipe_2", "pipe_3", "pipe_filter", "pipe_filter_core", "pipe_buffer",
                "pipe_restrict", "pipe_oneway", "pipe_valve")) {
            all.add(block("legacy/" + pipe, pipe));
        }
        all.add(block("alchemical_furnace_front", "al_furnace_front_off"));
        for (String device : List.of("crucible1", "crucible2", "crucible3", "crucible4", "crucible5", "crucible6",
                "lamp_side", "lamp_top", "lamp_grow_side", "lamp_grow_top", "lamp_grow_side_off",
                "lamp_grow_top_off", "lamp_fert_side", "lamp_fert_top", "lamp_fert_side_off", "lamp_fert_top_off",
                "wandpedestal_side", "wandpedestal_top", "arcaneearsideon", "arcaneeartopon", "arcaneeartopoff",
                "arcaneearbellside", "arcaneearbelltop")) {
            all.add(block("legacy/" + device, device));
        }
        for (int furnace = 0; furnace < 27; furnace++) {
            if (furnace != 8 && furnace != 24) {
                all.add(block("legacy/furnace" + furnace, "furnace" + furnace));
            }
        }
        for (String lifter : List.of("liftertop", "lifterside", "arcaneearbottom")) {
            all.add(block("legacy/" + lifter, lifter));
        }
        all.add(block("alchemical_furnace_front_on", "al_furnace_front_on"));
        all.add(block("alchemical_furnace_side", "al_furnace_side"));
        all.add(block("alchemical_furnace_top", "al_furnace_top"));
        all.add(block("alchemical_furnace_top_filled", "al_furnace_top_filled"));
        all.add(LegacyAsset.of("textures/gui/alchemical_furnace.png").four("textures/gui/gui_alchemyfurnace.png"));
        all.add(LegacyAsset.of("textures/block/nitor.png").four("textures/items/nitor.png"));
        all.add(LegacyAsset.of("textures/particle/mote.png").four("textures/misc/particles.png")
                .cropped(0, 224, 32, 32));
        all.add(LegacyAsset.of("textures/misc/legacy_particles.png").four("textures/misc/particles.png"));
        all.add(LegacyAsset.of("textures/misc/legacy_particles2.png").four("textures/misc/particles2.png"));

        all.add(item("alumentum", "alumentum"));
        all.add(item("crystallized_essence", "crystalessence"));
        all.add(item("filter", "filter"));
        all.add(item("jar_label", "label"));
        all.add(item("jar_label_overlay", "label_over"));
        all.add(item("phial", "phial"));
        all.add(item("phial_contents", "essence"));
        all.add(item("void_seed", "voidseed"));
        all.add(item("void_ingot", "voidingot"));
        all.add(item("void_nugget", "nuggetvoid"));
    }

    private static void infusion(List<LegacyAsset> all) {
        for (String face : List.of("pedestal_side", "pedestal_top")) {
            all.add(LegacyAsset.of("textures/block/legacy/" + face + ".png").four("textures/blocks/" + face + ".png"));
        }

        all.add(LegacyAsset.of("textures/entity/infusion_matrix.png").four("textures/models/infuser.png")
                .forModel(INFUSER));
        all.add(LegacyAsset.of(PILLAR_MESH).four("textures/models/pillar.obj"));
        all.add(LegacyAsset.of("textures/entity/arcane_pillar.png").four("textures/models/pillar.png"));

        all.add(LegacyAsset.of(OBELISK_CAP_MESH).four("textures/models/obelisk_cap.obj"));
        for (String picture : List.of("obelisk_cap", "obelisk_cap_2", "obelisk_cap_altar", "obelisk_side", "obelisk_side_2")) {
            all.add(LegacyAsset.of("textures/entity/" + picture + ".png").four("textures/models/" + picture + ".png"));
        }
        all.add(LegacyAsset.of("textures/entity/eldritch_portal.png").four("textures/misc/eldritch_portal.png"));
        all.add(LegacyAsset.of("textures/misc/wispy.png").four("textures/misc/wispy.png"));
        all.add(LegacyAsset.of("textures/misc/beamh.png").four("textures/misc/beamh.png"));
        all.add(LegacyAsset.of("textures/misc/vortex.png").four("textures/misc/vortex.png"));
        all.add(LegacyAsset.of("textures/misc/architect_arrows.png").four("textures/misc/architect_arrows.png"));
        all.add(LegacyAsset.of("textures/misc/p_large.png").four("textures/misc/p_large.png"));
        all.add(LegacyAsset.of("textures/misc/p_small.png").four("textures/misc/p_small.png"));
        all.add(LegacyAsset.of("textures/entity/banner_cultist.png").four("textures/models/banner_cultist.png")
                .forModel(BANNER));
        all.add(LegacyAsset.of("textures/entity/banner_blank.png").four("textures/models/banner_blank.png")
                .forModel(BANNER));

        all.add(item("primordial_pearl", "eldritch_object_3"));
        all.add(item("loot_bag_common", "lootbag"));
        all.add(item("loot_bag_uncommon", "lootbagunc"));
        all.add(item("loot_bag_rare", "lootbagrare"));

        all.add(block("ancient_stone", "es_1"));
        for (int i = 2; i <= 4; i++) {
            all.add(block("ancient_stone_" + i, "es_" + i));
        }
        all.add(block("ancient_tile", "es_p"));
        all.add(LegacyAsset.of("textures/block/legacy/ancient_tile.png").four("textures/blocks/es_p.png"));
        for (int i = 1; i <= 4; i++) {
            all.add(block("ancient_rock_" + i, "er_" + i));
        }
        all.add(block("runed_stone", "es_5"));
        all.add(block("runed_stone_2", "es_6"));
        all.add(block("runed_stone_3", "es_7"));
        all.add(block("runed_stone_4", "es_8"));
        all.add(block("eldritch_lock", "deco_2"));
        all.add(block("glyphed_stone", "es_i_2"));
        all.add(block("ancient_doorway", "deco_3"));
        all.add(block("crusted_stone", "crust"));
        all.add(block("glowing_crusted_stone", "es_i_1"));
        for (String[] kind : new String[][] {{"loot_urn", "urn"}, {"loot_crate", "crate"}}) {
            all.add(block(kind[0] + "_top", kind[1] + "_top"));
            for (int rarity = 0; rarity <= 2; rarity++) {
                all.add(block(kind[0] + "_side_" + rarity, kind[1] + "_side_" + rarity));
            }
        }
        all.add(LegacyAsset.of("sounds/legacy/urnbreak.ogg").four("sounds/urnbreak.ogg"));
        all.add(LegacyAsset.of("textures/entity/eldritch_cube.png").four("textures/models/eldritch_cube.png"));
        all.add(LegacyAsset.of("textures/entity/crabvent.png").four("textures/models/crabvent.png"));
        all.add(LegacyAsset.of(CRAB_VENT_MESH).four("textures/models/crabvent.obj"));
        all.add(item("runed_tablet", "eldritch_object_2"));
        String[][] baubles = {{"mundane_amulet", "bauble_amulet"}, {"mundane_ring", "bauble_ring"},
                {"mundane_belt", "bauble_belt"}, {"apprentice_ring", "bauble_ring_iron"},
                {"runic_amulet", "runic_amulet"}, {"emergency_runic_amulet", "runic_amulet_emergency"},
                {"protection_ring", "runic_ring_lesser"}, {"runic_ring", "runic_ring"},
                {"charged_runic_ring", "runic_ring_charged"}, {"revitalizing_runic_ring", "runic_ring_regen"},
                {"runic_girdle", "runic_girdle"}, {"kinetic_runic_girdle", "runic_girdle_kinetic"},
                {"vis_stone", "vis_amulet_lesser"}, {"vis_amulet", "vis_amulet"},
                {"thaumostatic_girdle", "hovergirdle"}, {"triple_meat_treat", "tripletreat"}};
        for (String[] bauble : baubles) {
            all.add(item(bauble[0], bauble[1]));
        }
        all.add(LegacyAsset.of(HEMIS_MESH).four("textures/models/hemis.obj"));
        for (int frame = 1; frame <= 15; frame++) {
            all.add(LegacyAsset.of("textures/entity/hemis" + frame + ".png").four("textures/models/hemis" + frame + ".png"));
            all.add(LegacyAsset.of("textures/entity/ripple" + frame + ".png").four("textures/models/ripple" + frame + ".png"));
        }
        all.add(LegacyAsset.of("sounds/legacy/runicshieldeffect.ogg").four("sounds/runicShieldEffect.ogg"));
        all.add(LegacyAsset.of("textures/block/legacy/liquid_death.png").four("textures/blocks/fluiddeath.png"));
        all.add(LegacyAsset.of("textures/block/legacy/purifying_fluid.png").four("textures/blocks/fluidpure.png"));
        all.add(LegacyAsset.of("textures/item/legacy/liquid_death_bucket.png").four("textures/items/bucket_death.png"));
        for (String sound : List.of("wind1", "wind2", "pump1", "pump2", "pump3", "evilportal")) {
            all.add(LegacyAsset.of("sounds/legacy/" + sound + ".ogg").four("sounds/" + sound + ".ogg"));
        }
        all.add(LegacyAsset.of("sounds/legacy/runicshieldcharge.ogg").four("sounds/runicShieldCharge.ogg"));
        all.add(LegacyAsset.of("textures/entity/eldritch_warden.png").four("textures/models/eldritch_warden.png")
                .forModel(ELDRITCH_GUARDIAN));
        all.add(LegacyAsset.of("textures/entity/eldritch_golem.png").four("textures/models/eldritch_golem.png")
                .forModel(ELDRITCH_GOLEM));
        for (int layer = 1; layer <= 2; layer++) {
            all.add(LegacyAsset.of("textures/models/armor/crimson_praetor_layer_" + layer + ".png")
                    .four("textures/models/cultist_leader_armor.png").forModel(LEADER_ARMOUR));
        }
        all.add(item("crimson_praetor_helm", "cultistplateleaderhelm"));
        all.add(item("crimson_praetor_chest", "cultistplateleaderchest"));
        all.add(item("crimson_praetor_legs", "cultistplateleaderlegs"));
        all.add(LegacyAsset.of("sounds/legacy/jacobs.ogg").four("sounds/jacobs.ogg"));
    }

    private static Map<FocusUpgrade, String> originalUpgrades() {
        Map<FocusUpgrade, String> named = new java.util.EnumMap<>(FocusUpgrade.class);
        for (FocusUpgrade upgrade : FocusUpgrade.values()) {
            named.put(upgrade, upgrade.getSerializedName().replace("_", ""));
        }
        return java.util.Collections.unmodifiableMap(named);
    }

    private static LegacyAsset wandPart(String ours, String original) {
        return LegacyAsset.of("textures/item/wand/" + ours + ".png").four("textures/" + original + ".png");
    }

    private static void gear(List<LegacyAsset> all) {
        metalGear(all, "thaumium", "thaumium");
        metalGear(all, "void", "void");
        for (String[] tool : new String[][] {{"elemental_axe", "elementalaxe"},
                {"elemental_pickaxe", "elementalpick"}, {"elemental_sword", "elementalsword"},
                {"elemental_shovel", "elementalshovel"}, {"elemental_hoe", "elementalhoe"},
                {"primal_crusher", "primal_crusher"}}) {
            all.add(LegacyAsset.of("textures/item/legacy/" + tool[0] + ".png")
                    .four("textures/items/" + tool[1] + ".png"));
        }
        all.add(item("enchanted_fabric", "cloth"));
        for (String[] part : new String[][] {{"primal_charm", "charm"}, {"mirrored_glass", "mirrorglass"}}) {
            all.add(LegacyAsset.of("textures/item/legacy/" + part[0] + ".png").four("textures/items/" + part[1] + ".png"));
        }
        all.add(LegacyAsset.of("textures/entity/bellows.png").four("textures/models/bellows.png"));
        all.add(LegacyAsset.of("textures/entity/hungry_chest.png").four("textures/models/chesthungry.png"));
        for (String skin : List.of("pech_forage", "pech_thaum", "pech_stalker")) {
            all.add(LegacyAsset.of("textures/entity/" + skin + ".png")
                    .four("textures/models/" + skin + ".png").forModel(PECH));
        }
        all.add(LegacyAsset.of("textures/gui/pech.png").four("textures/gui/gui_pech.png"));
        all.add(LegacyAsset.of("textures/item/legacy/coin.png").four("textures/items/coin.png"));
        all.add(LegacyAsset.of("textures/item/legacy/knowledge_fragment.png")
                .four("textures/items/knowledgefragment.png"));
        all.add(LegacyAsset.of("textures/entity/taint_crawler.png").four("textures/models/taint_spider.png"));
        all.add(LegacyAsset.of("textures/entity/taint_crawler_eyes.png")
                .four("textures/models/taint_spider_eyes.png"));
        all.add(LegacyAsset.of("textures/entity/taintacle.png").four("textures/models/taintacle.png")
                .forModel(TAINTACLE));
        all.add(LegacyAsset.of("textures/entity/taint_spore.png").four("textures/models/taint_spore.png")
                .forModel(TAINT_SPORE));
        all.add(LegacyAsset.of("textures/entity/mana_pod_glow.png").four("textures/models/manapod_0.png")
                .forModel(MANA_POD));
        all.add(LegacyAsset.of("textures/entity/mana_pod.png").four("textures/models/manapod_2.png")
                .forModel(MANA_POD));
        for (int stem = 0; stem < 3; stem++) {
            all.add(block("mana_pod_stem_" + stem, "manapod_stem_" + stem));
        }
        all.add(item("mana_bean", "mana_bean"));
        // the original's villager skins, laid over the villager as its profession
        for (String[] skin : new String[][] {{"wizard", "wizard"}, {"banker", "moneychanger"}}) {
            for (String villager : new String[] {"villager", "zombie_villager"}) {
                all.add(LegacyAsset.of("textures/entity/" + villager + "/profession/" + skin[0] + ".png")
                        .four("textures/models/" + skin[1] + ".png"));
            }
        }
        all.add(LegacyAsset.of("textures/item/legacy/tainted_goo.png").four("textures/items/taint_slime.png"));
        for (String[] animal : new String[][] {{"tainted_cow", "cow"}, {"tainted_pig", "pig"},
                {"tainted_chicken", "chicken"}, {"tainted_sheep", "sheep"}, {"tainted_sheep_fur", "sheep_fur"},
                {"tainted_creeper", "creeper"}, {"tainted_villager", "villager"}, {"thaumic_slime", "tslime"}}) {
            all.add(LegacyAsset.of("textures/entity/" + animal[0] + ".png")
                    .four("textures/models/" + animal[1] + ".png"));
        }
        all.add(LegacyAsset.of("textures/item/legacy/taint_tendril.png").four("textures/items/taint_tendril.png"));
        for (String sound : List.of("swarm1", "swarm2", "swarm3", "swarmattack", "fly1", "fly2", "roots1", "roots2",
                "roots3", "tentacle1", "tentacle2", "tentacle3", "gore1", "gore2")) {
            all.add(LegacyAsset.of("sounds/legacy/" + sound + ".ogg").four("sounds/" + sound + ".ogg"));
        }
        all.add(LegacyAsset.of("textures/item/legacy/wispy_essence.png").four("textures/items/wispessence.png"));
        for (String sound : List.of("wisplive1", "wisplive2", "wisplive3", "wispdead", "zap1", "zap2", "ice1", "ice2",
                "ice3", "pech_idle1", "pech_idle2", "pech_idle3", "pech_hit1", "pech_hit2", "pech_death",
                "pech_charge1", "pech_charge2", "pech_trade", "pech_dice", "coins")) {
            all.add(LegacyAsset.of("sounds/legacy/" + sound + ".ogg").four("sounds/" + sound + ".ogg"));
        }
        for (String face : List.of("spa_side", "spa_top")) {
            all.add(LegacyAsset.of("textures/block/legacy/" + face + ".png").four("textures/blocks/" + face + ".png"));
        }
        all.add(LegacyAsset.of("textures/gui/spa.png").four("textures/gui/gui_spa.png"));
        all.add(LegacyAsset.of("textures/item/legacy/bath_salts.png").four("textures/items/bath_salts.png"));
        all.add(LegacyAsset.of("textures/item/legacy/purifying_fluid_bucket.png")
                .four("textures/items/bucket_pure.png"));
        all.add(item("focus_pouch", "focuspouch"));
        all.add(LegacyAsset.of("textures/gui/focus_pouch.png").four("textures/gui/gui_focuspouch.png"));

        all.add(item("traveller_boots", "bootstraveler"));
        all.add(item("goggles_of_revealing", "gogglesrevealing"));
        all.add(LegacyAsset.of("textures/models/armor/traveller_boots_layer_1.png")
                .four("textures/models/bootstraveler.png"));
        all.add(LegacyAsset.of("textures/models/armor/goggles_layer_1.png").four("textures/models/goggles.png"));

        for (String layer : List.of("fortress_layer_1", "fortress_layer_2")) {
            all.add(LegacyAsset.of("textures/models/armor/" + layer + ".png")
                    .four("textures/models/fortress_armor.png")
                    .forModel(FORTRESS_ARMOUR));
        }
        all.add(item("fortress_helm", "thaumiumfortresshelm"));
        all.add(item("fortress_chest", "thaumiumfortresschest"));
        all.add(item("fortress_legs", "thaumiumfortresslegs"));

        robeSheets(all, "cloth", 1, "robes_1", "robes_1_overlay", null);
        robeSheets(all, "cloth", 2, "robes_2", "robes_2_overlay", null);
        // the original named these two halves the other way round
        robeSheets(all, "void_robe", 1, "void_robe_armor_overlay", "void_robe_armor", ROBE);
        robeSheets(all, "void_robe", 2, "void_robe_armor_overlay", "void_robe_armor", ROBE);

        all.add(item("cloth_chest", "clothchest"));
        all.add(item("cloth_chest_overlay", "clothchestover"));
        all.add(item("cloth_legs", "clothlegs"));
        all.add(item("cloth_legs_overlay", "clothlegsover"));
        all.add(item("cloth_boots", "clothboots"));
        all.add(item("cloth_boots_overlay", "clothbootsover"));
        all.add(item("void_robe_helm", "voidrobehelm"));
        // the original's dyed pass is the file named "over"
        all.add(item("void_robe_chest", "voidrobechestover"));
        all.add(item("void_robe_chest_overlay", "voidrobechest"));
        all.add(item("void_robe_legs", "voidrobelegsover"));
        all.add(item("void_robe_legs_overlay", "voidrobelegs"));
    }

    private static void metalGear(List<LegacyAsset> all, String ours, String original) {
        String[][] pieces = {{"sword", "sword"}, {"pickaxe", "pick"}, {"axe", "axe"}, {"shovel", "shovel"},
                {"hoe", "hoe"}, {"helmet", "helm"}, {"chestplate", "chest"}, {"leggings", "legs"},
                {"boots", "boots"}};
        for (String[] piece : pieces) {
            all.add(item(ours + "_" + piece[0], original + piece[1]));
        }
        for (int layer = 1; layer <= 2; layer++) {
            all.add(LegacyAsset.of("textures/models/armor/" + ours + "_layer_" + layer + ".png")
                    .four("textures/models/" + original + "_" + layer + ".png"));
        }
    }

    private static void robeSheets(List<LegacyAsset> all, String robe, int layer, String cloth, String trim,
            String model) {
        LegacyAsset dyed = LegacyAsset.of("textures/models/armor/" + robe + "_layer_" + layer + ".png")
                .four("textures/models/" + cloth + ".png");
        LegacyAsset over = LegacyAsset.of("textures/models/armor/" + robe + "_layer_" + layer + "_overlay.png")
                .four("textures/models/" + trim + ".png");
        all.add(model == null ? dyed : dyed.forModel(model));
        all.add(model == null ? over : over.forModel(model));
    }

    private static void leftovers(List<LegacyAsset> all) {
        all.add(item("sanity_soap", "soap"));
        all.add(item("essentia_resonator", "resonator"));
        all.add(LegacyAsset.of("sounds/legacy/alembicknock.ogg").four("sounds/alembicknock.ogg"));
        all.add(item("sanity_checker", "sanitychecker"));
        all.add(LegacyAsset.of("textures/gui/hud.png").four("textures/gui/hud.png"));
        for (String element : List.of("air", "fire", "water", "earth", "order", "entropy")) {
            all.add(item("primal_arrow_" + element, "el_arrow_" + element));
        }
        all.add(item("bottle_taint", "bottle_taint"));
        all.add(item("thaumostatic_harness", "hoverharness"));
        all.add(LegacyAsset.of("textures/models/armor/hover_harness_layer_1.png")
                .four("textures/models/hoverharness.png"));
        all.add(LegacyAsset.of(HARNESS_MESH).four("textures/models/hoverharness.obj"));
        all.add(LegacyAsset.of("textures/entity/hover_harness_pack.png").four("textures/models/hoverharness2.png"));
        all.add(LegacyAsset.of("textures/entity/lightning_ring.png").four("textures/items/lightningring.png"));
        all.add(item("bone_bow", "bonebow"));
        for (int pull = 0; pull <= 2; pull++) {
            all.add(item("bone_bow_" + pull, "bonebow_pulling_" + pull));
        }
        all.add(item("sinister_stone", "sinister_stone"));
        all.add(item("sinister_stone_on", "sinister_stone_active"));
        for (String picture : List.of("candle", "candlestub")) {
            all.add(LegacyAsset.of("textures/block/legacy/" + picture + ".png")
                    .four("textures/blocks/" + picture + ".png"));
        }
        all.add(LegacyAsset.of("sounds/legacy/key.ogg").four("sounds/key.ogg"));
        all.add(LegacyAsset.of("sounds/legacy/doorfail.ogg").four("sounds/doorfail.ogg"));
        all.add(LegacyAsset.of("textures/entity/flux_scrubber.png").four("textures/models/fluxscrubber.png"));
        all.add(LegacyAsset.of("textures/item/legacy/flux_scrubber.png").four("textures/models/fluxscrubber.png"));
        all.add(LegacyAsset.of(RESERVOIR_MESH).four("textures/models/reservoir.obj"));
        all.add(LegacyAsset.of(STRANGE_CRYSTALS_MESH).four("textures/models/vcrystal.obj"));
        all.add(LegacyAsset.of("textures/entity/strange_crystals.png").four("textures/models/vcrystal.png"));
        all.add(LegacyAsset.of("textures/entity/crystal.png").four("textures/models/crystal.png"));
        all.add(block("legacy/crystal", "crystal"));
        all.add(block("legacy/infused_stone", "infusedorestone"));
        all.add(block("legacy/infused_ore", "infusedore"));
        all.add(LegacyAsset.of("textures/entity/essentia_reservoir.png").four("textures/models/reservoir.png"));
        all.add(LegacyAsset.of("textures/item/legacy/essentia_reservoir.png").four("textures/models/reservoir.png"));
        all.add(block("essentia_reservoir", "essentiareservoir"));
        all.add(LegacyAsset.of(ADV_FURNACE_MESH).four("textures/models/adv_alch_furnace.obj"));
        for (String[] skin : new String[][] {{"", "alch_furnace"}, {"_on", "alch_furnace_on"},
            {"_tank", "alch_furnace_tank"}, {"_tank_on", "alch_furnace_tank_on"}}) {
            all.add(LegacyAsset.of("textures/entity/advanced_alchemical_furnace" + skin[0] + ".png")
                    .four("textures/models/" + skin[1] + ".png"));
        }
        all.add(block("advanced_alchemical_furnace", "metalbase"));
        for (String face : List.of("side", "top", "bot")) {
            all.add(block("compound_recharge_focus_" + face, "wandpedestal_focus_" + face));
        }
        all.add(block("item_grate", "grate"));
        all.add(block("item_grate_hatch", "grate_hatch"));
        all.add(block("arcane_door_bottom", "adoorbot"));
        all.add(block("arcane_door_top", "adoortop"));
        all.add(item("arcane_door", "arcanedoor"));
        all.add(item("iron_arcane_key", "keyiron"));
        all.add(item("gold_arcane_key", "keygold"));
        for (int setting = 0; setting < 3; setting++) {
            all.add(block("arcane_pressure_plate_" + setting, "applate" + (setting + 1)));
        }
        for (int piece = 1; piece <= 47; piece++) {
            all.add(block("warded_glass_" + piece, "warded_glass_" + piece));
        }
        all.add(LegacyAsset.of("textures/entity/hemis0.png").four("textures/models/hemis0.png"));
        for (String sound : List.of("spill", "bubble1", "bubble2", "bubble3", "bubble4", "jar1", "jar2", "jar3", "jar4", "page1", "page2", "crystal", "craftfail", "cameraticks", "squeek1", "squeek2", "creak1", "creak2", "rumble", "fireloop", "brain1", "brain2", "brain3", "brain4", "infuserstart", "infuser", "hhon", "hhoff", "write1", "write2", "erase", "swing1", "swing2", "heartbeat", "whispers")) {
            all.add(LegacyAsset.of("sounds/legacy/" + sound + ".ogg").four("sounds/" + sound + ".ogg"));
        }
    }

    private static void golemancy(List<LegacyAsset> all) {
        for (GolemType type : GolemType.values()) {
            all.add(LegacyAsset.of("textures/entity/golem/" + type.id() + ".png")
                    .four("textures/models/golem_" + type.id() + ".png").forModel(GOLEM));
            all.add(item(type.id() + "_golem", "golem_" + type.id()));
        }
        all.add(LegacyAsset.of("textures/entity/golem/damage.png").four("textures/models/golem_damage.png")
                .forModel(GOLEM));
        all.add(LegacyAsset.of("textures/entity/golem/decoration.png").four("textures/models/golem_decoration.png")
                .forModel(GOLEM_ACCESSORIES));
        all.add(item("golem_over_adv", "golem_over_adv"));
        all.add(item("golem_over_core", "golem_over_core"));
        all.add(item("golem_core_blank", "golem_core_blank"));
        for (String core : GolemParts.CORE_NAMES) {
            all.add(item("golem_core_" + core, "golem_core_" + core));
        }
        all.add(item("golem_upgrade_empty", "golem_upgrade_empty"));
        for (String upgrade : GolemParts.UPGRADE_NAMES) {
            all.add(item("golem_upgrade_" + upgrade, "golem_upgrade_" + upgrade));
        }
        String[] accessories = {"golemdecotophat", "golemdecoglasses", "golemdecobowtie", "golemdecofez",
                "golemdecodart", "golemdecovisor", "golemdecoarmor", "golemdecomace"};
        for (int index = 0; index < accessories.length; index++) {
            all.add(item("golem_" + GolemParts.ACCESSORY_NAMES[index], accessories[index]));
        }
        all.add(item("golemancers_bell", "ironbell"));
        all.add(LegacyAsset.of("textures/gui/golem.png").four("textures/gui/guigolem.png"));
        all.add(block("golem_fetter_top", "golem_stone_top"));
        all.add(block("golem_fetter_top_active", "golem_stone_top_active"));
        all.add(block("golem_fetter_side", "golem_stone_side"));
        all.add(LegacyAsset.of("textures/misc/golem_marker.png").four("textures/misc/mark.png"));
        all.add(LegacyAsset.of("textures/misc/golem_home.png").four("textures/misc/home.png"));
        all.add(LegacyAsset.of("textures/misc/golem_marked_air.png").four("textures/blocks/empty.png"));
        all.add(LegacyAsset.of(GOLEM_BUCKET_MESH).four("textures/models/bucket.obj"));
        all.add(LegacyAsset.of("textures/entity/golem/bucket.png").four("textures/models/bucket.png"));
        all.add(LegacyAsset.of("textures/entity/traveling_trunk.png").four("textures/models/trunk.png")
                .forModel(TRAVELING_TRUNK));
        all.add(LegacyAsset.of("textures/entity/traveling_trunk_angry.png").four("textures/models/trunkangry.png")
                .forModel(TRAVELING_TRUNK));
        all.add(LegacyAsset.of("textures/gui/traveling_trunk.png").four("textures/gui/guitrunkbase.png"));
        for (String sound : List.of("upgrade", "golemironshoot")) {
            all.add(LegacyAsset.of("sounds/legacy/" + sound + ".ogg").four("sounds/" + sound + ".ogg"));
        }
    }

    private static void cult(List<LegacyAsset> all) {
        all.add(LegacyAsset.of("textures/entity/cultist.png").four("textures/models/cultist.png"));
        all.add(LegacyAsset.of("textures/entity/cultist_portal.png").four("textures/misc/cultist_portal.png"));
        for (int layer = 1; layer <= 2; layer++) {
            all.add(LegacyAsset.of("textures/models/armor/crimson_robe_layer_" + layer + ".png")
                    .four("textures/models/cultist_robe_armor.png").forModel(ROBE));
            all.add(LegacyAsset.of("textures/models/armor/crimson_plate_layer_" + layer + ".png")
                    .four("textures/models/cultist_plate_armor.png").forModel(KNIGHT_ARMOUR));
        }
        all.add(LegacyAsset.of("textures/models/armor/crimson_boots_layer_1.png")
                .four("textures/models/cultistboots.png"));
        for (String[] name : new String[][] {{"crimson_robe_helm", "cultistrobehelm"},
                {"crimson_robe_chest", "cultistrobechest"}, {"crimson_robe_legs", "cultistrobelegs"},
                {"crimson_plate_helm", "cultistplatehelm"}, {"crimson_plate_chest", "cultistplatechest"},
                {"crimson_plate_legs", "cultistplatelegs"}, {"crimson_boots", "cultistboots"},
                {"crimson_blade", "crimson_blade"}, {"crimson_rites", "crimson_rites"}}) {
            all.add(item(name[0], name[1]));
        }
        all.add(LegacyAsset.of("textures/models/armor/crimson_plate_husk.png")
                .four("textures/models/zombie_plate_armor.png").forModel(KNIGHT_ARMOUR));
        all.add(LegacyAsset.of("textures/entity/inhabited_zombie.png").four("textures/models/czombie.png"));
        all.add(LegacyAsset.of("textures/entity/eldritch_guardian.png")
                .four("textures/models/eldritch_guardian.png").forModel(ELDRITCH_GUARDIAN));
        all.add(item("eldritch_eye", "eldritch_object"));
        all.add(item("obelisk_placer", "ob_placer"));
        all.add(LegacyAsset.of("textures/entity/eldritch_crab.png").four("textures/models/crab.png")
                .forModel(ELDRITCH_CRAB));
        all.add(LegacyAsset.of("textures/entity/eldritch_crab_overlay.png").four("textures/models/craboverlay.png")
                .forModel(ELDRITCH_CRAB));
        for (String sound : List.of("chant1", "chant2", "chant3", "monolith", "wandfail", "egattack", "shock1",
                "shock2", "learn", "crabtalk1", "crabtalk2", "crabtalk3", "crabclaw", "crabdeath", "egidle1", "egidle2",
                "egscreech", "egdeath")) {
            all.add(LegacyAsset.of("sounds/legacy/" + sound + ".ogg").four("sounds/" + sound + ".ogg"));
        }
    }

    private static void sundries(List<LegacyAsset> all) {
        all.add(LegacyAsset.of("textures/item/legacy/tallow.png").four("textures/items/tallow.png"));
        for (String sound : List.of("cameraclack1", "cameraclack2", "cameraclack3", "tool1", "tool2", "wand1",
                "wand2", "wand3", "craftstart")) {
            all.add(LegacyAsset.of("sounds/legacy/" + sound + ".ogg").four("sounds/" + sound + ".ogg"));
        }
    }

    private static void baseResources(List<LegacyAsset> all) {
        all.add(block("amber_ore", "amberore"));
        all.add(block("cinnabar_ore", "cinnibar"));
        all.add(item("amber", "amber"));
        all.add(item("quicksilver", "quicksilver"));
        all.add(item("quicksilver_drop", "nuggetquicksilver"));
        all.add(item("zombie_brain", "brain"));
        for (String meat : new String[] {"beef", "chicken", "pork", "fish"}) {
            all.add(item(meat + "_chunk", "nugget" + meat));
        }
        all.add(item("iron_cluster", "clusteriron"));
        all.add(item("gold_cluster", "clustergold"));
        all.add(item("copper_cluster", "clustercopper"));
        for (String metal : List.of("tin", "silver", "lead")) {
            all.add(item(metal + "_cluster", "cluster" + metal));
            all.add(item(metal + "_nugget", "nugget" + metal));
        }
        all.add(item("cinnabar_cluster", "clustercinnabar"));

        all.add(shard("air", AIR_SHARD));
        all.add(shard("fire", FIRE_SHARD));
        all.add(shard("water", WATER_SHARD));
        all.add(shard("earth", EARTH_SHARD));
        all.add(shard("order", ORDER_SHARD));
        all.add(shard("entropy", ENTROPY_SHARD));
        all.add(item("balanced_shard", "shard_balanced"));

        all.add(block("thaumium_block", "thaumiumblock"));
        all.add(block("alchemical_construct", "alchemyblock"));
        all.add(block("advanced_alchemical_construct", "alchemyblockadv"));
        all.add(item("thaumium_ingot", "thaumiumingot"));
        all.add(item("thaumium_nugget", "nuggetthaumium"));
        all.add(item("copper_nugget", "nuggetcopper"));
        all.add(item("salis_mundus", "dust"));

        all.add(block("greatwood_log", "greatwoodside"));
        all.add(block("greatwood_log_top", "greatwoodtop"));
        all.add(block("greatwood_planks", "planks_greatwood"));
        all.add(block("greatwood_sapling", "greatwoodsapling"));
        all.add(block("greatwood_leaves", "greatwoodleaves"));
        all.add(block("silverwood_log", "silverwoodside"));
        all.add(block("silverwood_log_top", "silverwoodtop"));
        all.add(block("silverwood_knot", "silverwoodknotside"));
        all.add(block("silverwood_knot_top", "silverwoodknottop"));
        all.add(block("silverwood_planks", "planks_silverwood"));
        all.add(block("silverwood_sapling", "silverwoodsapling"));
        all.add(block("silverwood_leaves", "silverwoodleaves").tinted(SILVERWOOD));

        all.add(block("shimmerleaf", "shimmerleaf"));
        all.add(block("ethereal_bloom", "purifier_seed"));
        all.add(LegacyAsset.of("textures/entity/bloom_leaves.png").four("textures/blocks/purifier_leaves.png"));
        all.add(LegacyAsset.of("textures/entity/bloom_stalk.png").four("textures/blocks/purifier_stalk.png"));
        all.add(LegacyAsset.of("textures/entity/crystal_capacitor.png").four("textures/models/crystalcapacitor.png"));
        all.add(LegacyAsset.of("textures/entity/bloom_glow.png").four("textures/misc/nodes.png")
                .cropped(0, 6 * NODE_CELL, 32 * NODE_CELL, NODE_CELL));
        all.add(block("cinderpearl", "cinderpearl"));
        all.add(block("vishroom", "manashroom"));

        all.add(block("tallow_block", "tallowblock"));
        all.add(block("tallow_block_top", "tallowblock_top"));
        all.add(block("amber_block", "amberblock"));
        all.add(block("amber_block_top", "amberblock_top"));
        all.add(block("amber_bricks", "amberbrick"));
        all.add(block("arcane_stone", "pedestal_top"));
        all.add(block("arcane_stone_2", "pedestal_top"));
        all.add(block("arcane_stone_3", "pedestal_top"));
        all.add(block("arcane_stone_bricks", "arcane_stone"));
        all.add(block("barrier_stone", "paving_stone_warding"));
        all.add(block("travel_stone", "paving_stone_travel"));
    }

    private static LegacyAsset shard(String name, int colour) {
        return item(name + "_shard", "shard").tinted(colour);
    }

    private static LegacyAsset item(String target, String original) {
        return LegacyAsset.of("textures/item/" + target + ".png").four("textures/items/" + original + ".png");
    }

    private static LegacyAsset block(String target, String original) {
        return LegacyAsset.of("textures/block/" + target + ".png").four("textures/blocks/" + original + ".png");
    }
}
