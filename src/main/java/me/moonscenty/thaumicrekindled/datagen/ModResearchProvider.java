package me.moonscenty.thaumicrekindled.datagen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.golem.GolemType;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.ResearchCategory;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import me.moonscenty.thaumicrekindled.research.ResearchPage;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

// original's ConfigResearch, leaving out what is not built yet
public class ModResearchProvider {
    // original: entries registered only while their config allows them
    private static final java.util.Map<String, String> GATED = java.util.Map.of(
            "mirror", me.moonscenty.thaumicrekindled.ConfigCondition.MIRRORS,
            "mirror_hand", me.moonscenty.thaumicrekindled.ConfigCondition.MIRRORS,
            "mirror_essentia", me.moonscenty.thaumicrekindled.ConfigCondition.MIRRORS,
            "focus_warding", me.moonscenty.thaumicrekindled.ConfigCondition.WARDED_STONE,
            "warded_arcana", me.moonscenty.thaumicrekindled.ConfigCondition.WARDED_STONE);

    // original Config.found*: purifying needs the ore and the ingot, the rest only the ingot
    private static java.util.Map<String, List<net.minecraft.tags.TagKey<net.minecraft.world.item.Item>>> metalNeeds() {
        java.util.Map<String, List<net.minecraft.tags.TagKey<net.minecraft.world.item.Item>>> needs =
                new java.util.LinkedHashMap<>();
        needs.put("cap_silver", List.of(me.moonscenty.thaumicrekindled.item.ForeignMetal.SILVER.ingots));
        for (me.moonscenty.thaumicrekindled.item.ForeignMetal metal : me.moonscenty.thaumicrekindled.item.ForeignMetal.values()) {
            needs.put("pure_" + metal.getSerializedName(), List.of(metal.ores, metal.ingots));
            needs.put("trans_" + metal.getSerializedName(), List.of(metal.ingots));
        }
        return needs;
    }

    // recipes can wait on tags; research loads before them, so it carries its needs instead
    private static java.util.Map<String, net.neoforged.neoforge.common.conditions.ICondition> metalGates() {
        java.util.Map<String, net.neoforged.neoforge.common.conditions.ICondition> gates = new java.util.LinkedHashMap<>();
        gates.put("cap_silver", me.moonscenty.thaumicrekindled.item.ForeignMetal.SILVER.ingotsFound());
        for (me.moonscenty.thaumicrekindled.item.ForeignMetal metal : me.moonscenty.thaumicrekindled.item.ForeignMetal.values()) {
            gates.put("pure_" + metal.getSerializedName(), metal.oresFound());
            gates.put("trans_" + metal.getSerializedName(), metal.ingotsFound());
        }
        return gates;
    }

    public static java.util.Optional<net.neoforged.neoforge.common.conditions.ICondition> gate(@javax.annotation.Nullable String research) {
        if (research == null) {
            return java.util.Optional.empty();
        }
        if (GATED.containsKey(research)) {
            return java.util.Optional.of(new me.moonscenty.thaumicrekindled.ConfigCondition(GATED.get(research)));
        }
        return java.util.Optional.ofNullable(metalGates().get(research));
    }

    public static void gates(java.util.function.BiConsumer<net.minecraft.resources.ResourceKey<?>,
            net.neoforged.neoforge.common.conditions.ICondition> conditions) {
        GATED.forEach((research, option) -> conditions.accept(net.minecraft.resources.ResourceKey.create(
                me.moonscenty.thaumicrekindled.research.ModResearch.ENTRY_KEY, ThaumicRekindled.id(research)),
                new me.moonscenty.thaumicrekindled.ConfigCondition(option)));
    }

    public static void categories(BootstrapContext<ResearchCategory> context) {
        category(context, ModResearch.BASICS, "basics", 0, null);
        category(context, ModResearch.THAUMATURGY, "thaumaturgy", 1, null);
        category(context, ModResearch.ALCHEMY, "alchemy", 2, null);
        category(context, ModResearch.ARTIFICE, "artifice", 3, null);
        category(context, ModResearch.GOLEMANCY, "golemancy", 4, null);
        category(context, ModResearch.ELDRITCH, "eldritch", 5, "eldritch_minor");
    }

    public static void entries(BootstrapContext<ResearchEntry> context) {
        basics(context);
        thaumaturgy(context);
        artifice(context);
        alchemy(context);
        golemancy(context);
        eldritch(context);
    }

    private static void basics(BootstrapContext<ResearchEntry> c) {
        var at = ModResearch.BASICS;
        r("aspects", at, null, 0, 0, 0).auto().round().picture().in(c);
        r("pech", at, null, -4, -4, 0).auto().round().picture().in(c);
        r("nodes", at, null, -2, 0, 0).auto().round().picture().in(c);
        r("warp", at, null, 0, 2, 0).auto().round().picture().in(c);
        r("research", at, ModItems.SCRIBING_TOOLS.get(), 2, 0, 0).auto().round()
                .recipes("thaumometer", "scribing_tools", "scribing_tools_from_bottle", "scribing_tools_refill").in(c);
        r("know_frag", at, ModItems.KNOWLEDGE_FRAGMENT.get(), 3, -2, 0).auto().round().parents("research")
                .recipes("unknown_research_notes").in(c);
        r("thaumonomicon", at, ModItems.THAUMONOMICON.get(), 1, -2, 0).auto().round().parents("research").in(c);
        R ore = r("ore", at, ModBlocks.CINNABAR_ORE.get(), -2, -2, 0).auto().round();
        // original blockCustomOre wildcard: cinnabar, the six infused stones, amber
        ore.cycle(new net.minecraft.world.item.ItemStack(ModBlocks.CINNABAR_ORE.get()));
        for (CrystalType type : CrystalType.values()) {
            ore.cycle(new net.minecraft.world.item.ItemStack(ModBlocks.INFUSED_STONES.get(type).get()));
        }
        ore.cycle(new net.minecraft.world.item.ItemStack(ModBlocks.AMBER_ORE.get()));
        for (CrystalType type : CrystalType.values()) {
            ore.recipes(type.getName() + "_crystal");
        }
        ore.recipes("mixed_crystal").in(c);
        r("plants", at, ModBlocks.GREATWOOD.sapling().get(), -2, -4, 0).auto().round()
                .recipes("greatwood_planks", "silverwood_planks").in(c);
        r("enchant", at, null, -4, -2, 0).auto().round().picture().in(c);
        r("node_tapper1", at, null, -4, 1, 2, ModAspects.AURA, 3, ModAspects.MAGIC, 3, ModAspects.MOTION, 3,
                ModAspects.EXCHANGE, 3).picture().round().parents("nodes").in(c);
        r("node_preserve", at, null, -6, 2, 2, ModAspects.AURA, 3, ModAspects.GREED, 3, ModAspects.SENSES, 3)
                .picture().round().parents("node_tapper1").in(c);
        r("node_jar", at, ModBlocks.NODE_JAR.get(), -7, 4, 3, ModAspects.AURA, 6, ModAspects.GREED, 3,
                ModAspects.EXCHANGE, 3, ModAspects.MOTION, 3).concealed().parents("node_preserve").in(c);
        r("node_tapper2", at, null, -3, 3, 2, ModAspects.AURA, 6, ModAspects.MAGIC, 3, ModAspects.MOTION, 3,
                ModAspects.EXCHANGE, 3).picture().special().round().parents("node_tapper1").in(c);
        r("researcher1", at, null, 4, 1, 1, ModAspects.MIND, 3, ModAspects.SENSES, 3, ModAspects.ORDER, 3)
                .picture().round().parents("research").in(c);
        r("deconstructor", at, ModBlocks.DECONSTRUCTION_TABLE.get(), 6, 2, 1, ModAspects.MIND, 3, ModAspects.CRAFT, 3,
                ModAspects.ENTROPY, 3).round().parents("researcher1").recipes("deconstruction_table").in(c);
        r("researcher2", at, null, 3, 3, 2, ModAspects.MIND, 6, ModAspects.ORDER, 3, ModAspects.SENSES, 3,
                ModAspects.MAGIC, 3).picture().round().special().parents("researcher1").warp(1).in(c);
        r("research_dupe", at, null, 4, 5, 3, ModAspects.MIND, 6, ModAspects.EXCHANGE, 3, ModAspects.SENSES, 3,
                ModAspects.GREED, 3, ModAspects.CRAFT, 3).picture().round().parents("researcher2").in(c);
        r("crimson", at, ModItems.CRIMSON_RITES.get(), 0, 4, 0).hidden().round().special().warp(3).in(c);
    }

    private static void thaumaturgy(BootstrapContext<ResearchEntry> c) {
        var at = ModResearch.THAUMATURGY;
        r("basic_thaumaturgy", at, ModItems.WAND.get(), 0, 0, 0).auto().round()
                .recipes("wand_cap_iron", "wand").in(c);
        focus(c, "fire", "focus_fire", 2, -2, 1, ModAspects.FIRE, 3, ModAspects.MAGIC, 3)
                .parents("basic_thaumaturgy").in(c);
        focus(c, "frost", "focus_frost", 1, -5, 1, ModAspects.WATER, 3, ModAspects.MAGIC, 3, ModAspects.COLD, 6)
                .concealed().secondary().parents("focus_fire").in(c);
        focus(c, "hellbat", "focus_hellbat", 3, -7, 2, ModAspects.TRAVEL, 3, ModAspects.BEAST, 6, ModAspects.FIRE, 3,
                ModAspects.MAGIC, 3).hidden().entities(ModEntities.FIRE_BAT.get()).aspects(ModAspects.FIRE)
                .hiddenParents("focus_fire", "infusion").warp(2).in(c);
        focus(c, "excavation", "focus_excavation", 0, -3, 2, ModAspects.EARTH, 3, ModAspects.ENTROPY, 3,
                ModAspects.MAGIC, 3).concealed().parents("focus_fire").in(c);
        focus(c, "warding", "focus_warding", -2, -4, 3, ModAspects.EARTH, 6, ModAspects.ARMOR, 3, ModAspects.ORDER, 3,
                ModAspects.MIND, 3).concealed().parents("focus_excavation", "infusion").in(c);
        focus(c, "shock", "focus_shock", 3, -5, 1, ModAspects.AIR, 3, ModAspects.ENERGY, 6, ModAspects.MAGIC, 3)
                .concealed().secondary().parents("focus_fire").in(c);
        focus(c, "trade", "focus_trade", 4, -3, 2, ModAspects.EARTH, 3, ModAspects.EXCHANGE, 6, ModAspects.MAGIC, 3)
                .concealed().parents("focus_fire").in(c);
        focus(c, "hole", "focus_portable_hole", 7, -2, 2, ModAspects.TRAVEL, 3, ModAspects.ENTROPY, 3,
                ModAspects.ELDRITCH, 6, ModAspects.AIR, 3).concealed().parents("focus_trade", "infusion").in(c);
        r("focus_pouch", at, ModItems.FOCUS_POUCH.get(), 4, -1, 1, ModAspects.VOID, 6, ModAspects.MAGIC, 3,
                ModAspects.TOOL, 3).secondary().parents("focus_fire").recipes("focus_pouch").in(c);
        r("cap_copper", at, ModItems.WAND_CAPS.get("copper").get(), 2, 0, 1, ModAspects.METAL, 3,
                ModAspects.EXCHANGE, 3, ModAspects.TOOL, 3).parents("basic_thaumaturgy").recipes("wand_cap_copper").in(c);
        r("cap_gold", at, ModItems.WAND_CAPS.get("gold").get(), 3, 2, 1, ModAspects.METAL, 3, ModAspects.GREED, 3,
                ModAspects.TOOL, 3).parents("basic_thaumaturgy").recipes("wand_cap_gold").in(c);
        r("cap_silver", at, ModItems.WAND_CAPS.get("silver").get(), 5, 1, 1, ModAspects.METAL, 3,
                ModAspects.GREED, 3, ModAspects.TOOL, 3, ModAspects.AURA, 3).concealed()
                .parents("cap_gold", "infusion").recipes("wand_cap_silver_inert", "wand_cap_silver").in(c);
        r("cap_thaumium", at, ModItems.WAND_CAPS.get("thaumium").get(), 5, 4, 2, ModAspects.METAL, 6,
                ModAspects.MAGIC, 6, ModAspects.TOOL, 3, ModAspects.AURA, 3)
                .parents("cap_gold", "thaumium", "infusion")
                .recipes("wand_cap_thaumium_inert", "wand_cap_thaumium").in(c);
        r("rod_greatwood", at, ModItems.WAND_RODS.get("greatwood").get(), -5, 2, 1, ModAspects.TOOL, 3,
                ModAspects.TREE, 6, ModAspects.MAGIC, 3).parents("basic_thaumaturgy").recipes("wand_rod_greatwood")
                .in(c);
        rod(c, "reed", -5, -1, ModAspects.AIR, 6, ModAspects.PLANT, 3).in(c);
        rod(c, "blaze", -7, 0, ModAspects.FIRE, 6, ModAspects.ENERGY, 3).in(c);
        rod(c, "obsidian", -8, 2, ModAspects.EARTH, 6, ModAspects.FIRE, 3).in(c);
        rod(c, "ice", -7, 4, ModAspects.COLD, 6, ModAspects.WATER, 3).in(c);
        rod(c, "quartz", -5, 5, ModAspects.ORDER, 6, ModAspects.CRYSTAL, 3).in(c);
        rod(c, "bone", -3, 0, ModAspects.ENTROPY, 6, ModAspects.UNDEAD, 3).warp(1).in(c);
        r("rod_silverwood", at, ModItems.WAND_RODS.get("silverwood").get(), -2, 5, 3, ModAspects.TOOL, 6,
                ModAspects.TREE, 6, ModAspects.MAGIC, 9).parents("rod_greatwood", "infusion")
                .recipes("wand_rod_silverwood").in(c);
        r("sceptre", at, ModItems.WAND.get(), 0, 4, 3, ModAspects.TOOL, 6, ModAspects.CRAFT, 6,
                ModAspects.TREE, 6, ModAspects.MAGIC, 9).concealed().parents("rod_silverwood")
                .recipes("arcane_sceptre")
                .icon(me.moonscenty.thaumicrekindled.item.WandItem.sceptre(me.moonscenty.thaumicrekindled.registry.ModWandParts.SILVERWOOD,
                        me.moonscenty.thaumicrekindled.registry.ModWandParts.THAUMIUM)).in(c);
        r("rod_greatwood_staff", at, ModItems.WAND_RODS.get("greatwood_staff").get(), -1, 7, 1, ModAspects.TOOL, 3,
                ModAspects.TREE, 6, ModAspects.MAGIC, 3).parents("rod_silverwood")
                .recipes("wand_rod_greatwood_staff").in(c);
        staff(c, "reed", -5, -2, ModAspects.AIR, 6, ModAspects.PLANT, 3).in(c);
        staff(c, "blaze", -8, -1, ModAspects.FIRE, 6, ModAspects.ENERGY, 3).in(c);
        staff(c, "obsidian", -9, 2, ModAspects.EARTH, 6, ModAspects.FIRE, 3).in(c);
        staff(c, "ice", -8, 5, ModAspects.COLD, 6, ModAspects.WATER, 3).in(c);
        staff(c, "quartz", -4, 6, ModAspects.ORDER, 6, ModAspects.CRYSTAL, 3).in(c);
        staff(c, "bone", -2, -1, ModAspects.ENTROPY, 6, ModAspects.UNDEAD, 3).warp(1).in(c);
        r("rod_silverwood_staff", at, ModItems.WAND_RODS.get("silverwood_staff").get(), -1, 5, 3, ModAspects.TOOL, 6,
                ModAspects.TREE, 6, ModAspects.MAGIC, 9).secondary().concealed().parents("rod_silverwood")
                .hiddenParents("rod_greatwood_staff").recipes("wand_rod_silverwood_staff").in(c);
        r("wand_ped_foc", at, ModBlocks.COMPOUND_RECHARGE_FOCUS.get(), -10, -7, 3, ModAspects.AURA, 6, ModAspects.MAGIC, 6,
                ModAspects.EXCHANGE, 6, ModAspects.ENERGY, 3, ModAspects.TOOL, 3).secondary().concealed()
                .parents("wand_ped").recipes("compound_recharge_focus").in(c);
        r("wand_ped", at, ModBlocks.RECHARGE_PEDESTAL.get(), -9, -6, 2, ModAspects.AURA, 6, ModAspects.MAGIC, 3,
                ModAspects.EXCHANGE, 3, ModAspects.ENERGY, 3).concealed()
                .parents("infusion", "node_preserve", "node_stabilizer").recipes("recharge_pedestal").in(c);
        r("vis_amulet", at, ModItems.VIS_AMULET.get(), -9, -8, 2, ModAspects.AURA, 3, ModAspects.MAGIC, 6,
                ModAspects.ENERGY, 3, ModAspects.VOID, 3).concealed().parents("wand_ped").recipes("vis_amulet").in(c);
        r("node_stabilizer", at, ModBlocks.NODE_STABILIZER.get(), -7, -4, 1, ModAspects.AURA, 4, ModAspects.ORDER, 4,
                ModAspects.ENERGY, 4).parents("node_preserve").recipes("node_stabilizer").in(c);
        r("node_stabilizer_adv", at, ModBlocks.NODE_STABILIZER.get(), -8, -3, 2, ModAspects.AURA, 9,
                ModAspects.MAGIC, 6, ModAspects.ORDER, 6, ModAspects.ENERGY, 6).secondary().concealed()
                .parents("node_stabilizer").recipes("advanced_node_stabilizer").in(c);
        r("vis_power", at, ModBlocks.NODE_TRANSDUCER.get(), -5, -6, 2, ModAspects.AURA, 3, ModAspects.MECHANISM, 3,
                ModAspects.ENERGY, 6).special().parents("node_stabilizer").recipes("node_transducer", "vis_relay")
                .in(c);
        r("vis_charge_relay", at, ModBlocks.WORKBENCH_CHARGER.get(), -7, -6, 2, ModAspects.MAGIC, 3,
                ModAspects.AURA, 3, ModAspects.MECHANISM, 3, ModAspects.ENERGY, 6).secondary().concealed()
                .parents("vis_power", "wand_ped").hiddenParents("rod_greatwood").recipes("workbench_charger").in(c);
        r("focal_manipulation", at, ModBlocks.FOCAL_MANIPULATOR.get(), -3, -8, 2, ModAspects.MAGIC, 8,
                ModAspects.TOOL, 8, ModAspects.CRAFT, 5, ModAspects.CRYSTAL, 5, ModAspects.ENERGY, 5)
                .parents("vis_power").hiddenParents("infusion", "focus_fire").recipes("focal_manipulator").in(c);
        r("vamp_bat", at, null, 4, -8, 1, ModAspects.HUNGER, 5, ModAspects.LIFE, 5, ModAspects.MAGIC, 5).picture()
                .secondary().parents("focus_hellbat").hiddenParents("focal_manipulation").in(c);
    }

    private static void artifice(BootstrapContext<ResearchEntry> c) {
        var at = ModResearch.ARTIFICE;
        r("basic_artiface", at, ModItems.PRIMAL_CHARM.get(), 0, 1, 0).auto().round()
                .recipes("primal_charm", "mundane_amulet", "mundane_ring", "mundane_belt", "mirrored_glass").in(c);
        r("arcane_stone", at, ModBlocks.ARCANE_STONE.get(), 5, -2, 0).auto().round()
                .recipes("arcane_stone", "arcane_stone_bricks_from_arcane_stone").in(c);
        r("grate", at, ModBlocks.ITEM_GRATE.get(), 2, -1, 0).auto().round().recipes("item_grate").in(c);
        r("table", at, ModBlocks.WOODEN_TABLE.get(), 0, -1, 0).auto().round().recipes("wooden_table").in(c);
        r("arc_table", at, ModBlocks.ARCANE_WORKBENCH.get(), -1, -3, 0).auto().round().parents("table").in(c);
        r("res_table", at, ModBlocks.WOODEN_TABLE.get(), 1, -3, 0).auto().round().parents("table").in(c);
        r("thaumometer", at, ModItems.THAUMOMETER.get(), 2, 1, 0).auto().round().recipes("thaumometer").in(c);
        r("pave_travel", at, ModBlocks.TRAVEL_STONE.get(), 4, -4, 1, ModAspects.TRAVEL, 3, ModAspects.EARTH, 3,
                ModAspects.FLIGHT, 3).secondary().parents("arcane_stone").recipes("travel_stone").in(c);
        r("pave_ward", at, ModBlocks.BARRIER_STONE.get(), 6, -4, 1, ModAspects.MOTION, 3, ModAspects.TRAP, 3,
                ModAspects.BEAST, 3).secondary().parents("arcane_stone").recipes("barrier_stone").in(c);
        r("goggles", at, ModItems.GOGGLES.get(), 4, 1, 1, ModAspects.SENSES, 3, ModAspects.AURA, 3, ModAspects.MAGIC, 3)
                .concealed().parents("thaumometer").recipes("goggles_of_revealing").in(c);
        r("arcane_ear", at, ModBlocks.ARCANE_EAR.get(), 6, 0, 1, ModAspects.SENSES, 3, ModAspects.ENERGY, 3,
                ModAspects.AIR, 3).concealed().parents("goggles").recipes("arcane_ear").in(c);
        r("sin_stone", at, ModItems.SINISTER_STONE.get(), 6, 2, 1, ModAspects.SENSES, 3, ModAspects.DARKNESS, 3,
                ModAspects.ELDRITCH, 3, ModAspects.AURA, 3).concealed().parents("goggles").warp(2)
                .recipes("sinister_stone").in(c);
        r("flux_scrub", at, ModBlocks.FLUX_SCRUBBER.get(), -8, -3, 1, ModAspects.MAGIC, 3, ModAspects.TRAP, 3,
                ModAspects.AIR, 3, ModAspects.WATER, 3).secondary().parents("vis_power", "bellows", "tubes")
                .hiddenParents("infusion").recipes("flux_scrubber").in(c);
        r("warded_arcana", at, ModBlocks.ARCANE_DOOR.get(), -5, -4, 2, ModAspects.TOOL, 6, ModAspects.MIND, 3,
                ModAspects.MECHANISM, 3, ModAspects.ARMOR, 3).parents("thaumium").recipes("arcane_door",
                "iron_arcane_key", "gold_arcane_key", "arcane_pressure_plate", "warded_glass").in(c);
        r("levitator", at, ModBlocks.LEVITATOR.get(), -3, -3, 1, ModAspects.MOTION, 3, ModAspects.FLIGHT, 3,
                ModAspects.AIR, 3).concealed().parents("nitor").recipes("levitator").in(c);
        r("infernal_furnace", at, null, -4, -1, 2, ModAspects.FIRE, 6, ModAspects.METAL, 3, ModAspects.CRAFT, 3,
                ModAspects.AURA, 3).picture().concealed().parents("nitor", "alumentum").warp(2).in(c);
        r("bellows", at, ModBlocks.BELLOWS.get(), -6, -2, 1, ModAspects.AIR, 6, ModAspects.MECHANISM, 3,
                ModAspects.MOTION, 3).secondary().concealed().parents("infernal_furnace").recipes("bellows").in(c);
        r("ench_fabric", at, ModItems.ENCHANTED_FABRIC.get(), 0, 3, 1, ModAspects.CLOTH, 3, ModAspects.MAGIC, 3)
                .secondary().recipes("enchanted_fabric", "cloth_chest", "cloth_legs", "cloth_boots").in(c);
        r("infusion", at, ModBlocks.INFUSION_MATRIX.get(), -4, 5, 2, ModAspects.MAGIC, 6, ModAspects.MECHANISM, 3,
                ModAspects.CRAFT, 6).concealed().parents("distil_essentia")
                .recipes("infusion_matrix", "arcane_pedestal").in(c);
        r("runic_armor", at, ModItems.RUNIC_RING.get(), 3, 4, 3, ModAspects.ARMOR, 6, ModAspects.AIR, 3,
                ModAspects.MAGIC, 3, ModAspects.ENERGY, 3, ModAspects.MIND, 3).concealed().parents("ench_fabric")
                .hiddenParents("infusion").recipes("runic_ring", "runic_amulet", "runic_girdle").in(c);
        rune(c, "runic_charged", ModItems.CHARGED_RUNIC_RING.get(), 2, 3, "charged_runic_ring", ModAspects.MAGIC, 3,
                ModAspects.ARMOR, 3, ModAspects.ENERGY, 6);
        rune(c, "runic_healing", ModItems.REVITALIZING_RUNIC_RING.get(), 4, 3, "revitalizing_runic_ring",
                ModAspects.MAGIC, 3, ModAspects.ARMOR, 3, ModAspects.HEAL, 4, ModAspects.WATER, 4);
        rune(c, "runic_kinetic", ModItems.KINETIC_RUNIC_GIRDLE.get(), 2, 5, "kinetic_runic_girdle", ModAspects.MAGIC,
                3, ModAspects.ARMOR, 3, ModAspects.AIR, 6);
        rune(c, "runic_emergency", ModItems.EMERGENCY_RUNIC_AMULET.get(), 4, 5, "emergency_runic_amulet",
                ModAspects.MAGIC, 3, ModAspects.ARMOR, 3, ModAspects.EARTH, 4, ModAspects.VOID, 4);
        R banners = r("banners", at, ModItems.BANNER.get(), 4, 8, 1, ModAspects.SENSES, 3, ModAspects.CLOTH, 3,
                ModAspects.MAGIC, 1).hidden().secondary().items(ModItems.BANNER.get())
                .icon(me.moonscenty.thaumicrekindled.block.BannerItem.of(net.minecraft.world.item.DyeColor.PURPLE, null));
        for (String colour : new String[] {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink",
                "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"}) {
            banners.recipes("banner_" + colour);
        }
        banners.in(c);
        r("runic_augmentation", at, null, 6, 4, 1, ModAspects.MAGIC, 3, ModAspects.ARMOR, 3, ModAspects.EXCHANGE, 4,
                ModAspects.GREED, 4).picture().concealed().parents("runic_armor").recipes("runic_augmentation").in(c);
        r("boots_traveller", at, ModItems.TRAVELLER_BOOTS.get(), -1, 5, 2, ModAspects.TRAVEL, 3, ModAspects.EARTH, 3,
                ModAspects.FLIGHT, 3, ModAspects.WATER, 3).concealed().parents("ench_fabric", "infusion")
                .recipes("traveller_boots").in(c);
        r("hover_harness", at, ModItems.THAUMOSTATIC_HARNESS.get(), 1, 7, 3, ModAspects.FLIGHT, 6, ModAspects.TRAVEL,
                6, ModAspects.AIR, 6, ModAspects.MECHANISM, 3).concealed().parents("boots_traveller")
                .recipes("thaumostatic_harness").in(c);
        r("hover_girdle", at, ModItems.THAUMOSTATIC_GIRDLE.get(), 2, 7, 3, ModAspects.FLIGHT, 6, ModAspects.TRAVEL, 3,
                ModAspects.AIR, 3, ModAspects.MOTION, 6).hidden().secondary().aspects(ModAspects.FLIGHT)
                .parents("hover_harness").recipes("thaumostatic_girdle").in(c);
        r("mirror", at, ModBlocks.MIRROR.get(), -1, 8, 2, ModAspects.TRAVEL, 6, ModAspects.ELDRITCH, 3,
                ModAspects.DARKNESS, 3, ModAspects.CRYSTAL, 3).hidden().entities(EntityType.ENDERMAN)
                .items(Items.ENDER_PEARL, Items.END_PORTAL_FRAME)
                .blocks(Blocks.NETHER_PORTAL, Blocks.END_PORTAL, Blocks.END_PORTAL_FRAME).parents("infusion")
                .recipes("mirror").in(c);
        r("mirror_hand", at, ModItems.HAND_MIRROR.get(), 1, 9, 2, ModAspects.TOOL, 6, ModAspects.ELDRITCH, 3,
                ModAspects.CRYSTAL, 3, ModAspects.TRAVEL, 3).concealed().secondary().parents("mirror")
                .recipes("hand_mirror").in(c);
        r("mirror_essentia", at, ModBlocks.MIRROR_ESSENTIA.get(), -1, 10, 2, ModAspects.TRAVEL, 6,
                ModAspects.ELDRITCH, 3, ModAspects.WATER, 3, ModAspects.MAGIC, 3).secondary().concealed()
                .parents("mirror").recipes("mirror_essentia").in(c);
        r("arcane_bore", at, ModBlocks.ARCANE_BORE.get(), -3, 8, 2, ModAspects.MINE, 6, ModAspects.MOTION, 3,
                ModAspects.MECHANISM, 3, ModAspects.TOOL, 3).concealed().parents("focus_excavation", "infusion")
                .recipes("arcane_bore", "arcane_bore_base").in(c);
        r("arcane_lamp", at, ModBlocks.ARCANE_LAMP.get(), -3, 1, 1, ModAspects.LIGHT, 3, ModAspects.SENSES, 3,
                ModAspects.DARKNESS, 3).secondary().parents("nitor").recipes("arcane_lamp").in(c);
        r("lamp_growth", at, ModBlocks.GROWTH_LAMP.get(), -4, 3, 2, ModAspects.LIGHT, 3, ModAspects.PLANT, 6,
                ModAspects.LIFE, 3, ModAspects.CROP, 3).hidden().aspects(ModAspects.LIGHT, ModAspects.CROP)
                .parents("arcane_lamp", "infusion").recipes("growth_lamp").in(c);
        r("lamp_fertility", at, ModBlocks.FERTILITY_LAMP.get(), -2, 3, 2, ModAspects.BEAST, 6, ModAspects.LIFE, 6,
                ModAspects.LIGHT, 3).hidden().aspects(ModAspects.LIGHT, ModAspects.LIFE)
                .parents("arcane_lamp", "infusion").recipes("fertility_lamp").in(c);
        r("bone_bow", at, ModItems.BONE_BOW.get(), -7, 1, 1, ModAspects.WEAPON, 3, ModAspects.AIR, 3,
                ModAspects.MOTION, 3).hidden().items(Items.BOW, Items.BONE).recipes("bone_bow").in(c);
        r("primal_arrow", at, ModItems.PRIMAL_ARROWS.get(CrystalType.FIRE).get(), -9, 0, 2, ModAspects.WEAPON, 3,
                ModAspects.AIR, 3, ModAspects.FIRE, 3, ModAspects.WATER, 3, ModAspects.EARTH, 3, ModAspects.ORDER, 3,
                ModAspects.ENTROPY, 3).concealed().parents("bone_bow")
                .cycle(java.util.Arrays.stream(CrystalType.values())
                        .map(type -> new net.minecraft.world.item.ItemStack(ModItems.PRIMAL_ARROWS.get(type).get()))
                        .toArray(net.minecraft.world.item.ItemStack[]::new))
                .recipes("primal_arrow_air", "primal_arrow_fire", "primal_arrow_water", "primal_arrow_earth",
                        "primal_arrow_order", "primal_arrow_entropy").in(c);
        elemental(c, "axe", "elemental_axe", -7, 4, ModAspects.TOOL, 3, ModAspects.WATER, 3, ModAspects.MOTION, 3);
        elemental(c, "pick", "elemental_pickaxe", -7, 3, ModAspects.TOOL, 3, ModAspects.FIRE, 3, ModAspects.SENSES, 3);
        elemental(c, "sword", "elemental_sword", -7, 5, ModAspects.WEAPON, 3, ModAspects.AIR, 3, ModAspects.ENERGY, 3);
        elemental(c, "shovel", "elemental_shovel", -7, 6, ModAspects.TOOL, 3, ModAspects.EARTH, 3, ModAspects.CRAFT, 3);
        elemental(c, "hoe", "elemental_hoe", -7, 7, ModAspects.TOOL, 3, ModAspects.LIFE, 3, ModAspects.CROP, 3);
        r("jar_brain", at, ModBlocks.BRAIN_JAR.get(), -5, 9, 2, ModAspects.HUNGER, 3, ModAspects.MIND, 3,
                ModAspects.UNDEAD, 3, ModAspects.GREED, 3).hidden().items(ModItems.QUICKSILVER.get())
                .entities(ModEntities.ANGRY_ZOMBIE.get(), ModEntities.FURIOUS_ZOMBIE.get()).parents("infusion")
                .warp(3).recipes("brain_jar").in(c);
        R enchanting = r("infusion_enchantment", at, null, -6, 11, 3, ModAspects.MAGIC, 6, ModAspects.MIND, 3,
                ModAspects.WEAPON, 3, ModAspects.ARMOR, 3, ModAspects.TOOL, 3).picture().concealed()
                .parents("jar_brain");
        for (String which : new String[] {"repair", "haste", "protection", "fire_protection", "blast_protection",
                "projectile_protection", "feather_falling", "respiration", "aqua_affinity", "thorns", "sharpness",
                "smite", "bane_of_arthropods", "knockback", "fire_aspect", "looting", "efficiency", "silk_touch",
                "unbreaking", "fortune", "power", "punch", "flame", "infinity"}) {
            enchanting.recipes("infusion_enchantment_" + which);
        }
        enchanting.in(c);
        r("armor_fortress", at, ModItems.FORTRESS.get("fortress_helm").get(), -8, 9, 2, ModAspects.METAL, 3,
                ModAspects.ARMOR, 5, ModAspects.CRAFT, 5).hidden().aspects(ModAspects.ARMOR)
                .parents("thaumium", "infusion_enchantment")
                .recipes("fortress_helm", "fortress_chest", "fortress_legs").in(c);
        r("helm_goggles", at, ModItems.GOGGLES.get(), -9, 7, 2, ModAspects.SENSES, 5, ModAspects.AURA, 3,
                ModAspects.ARMOR, 3).concealed().secondary().parents("armor_fortress").hiddenParents("goggles")
                .recipes("helm_goggles").in(c);
        r("mask_grinning_devil", at, null, -10, 8, 2, ModAspects.HEAL, 5, ModAspects.MIND, 5, ModAspects.ARMOR, 3)
                .picture().concealed().secondary().parents("armor_fortress").recipes("mask_grinning_devil").in(c);
        r("mask_angry_ghost", at, null, -10, 9, 2, ModAspects.ENTROPY, 5, ModAspects.DEATH, 5, ModAspects.ARMOR, 3)
                .picture().concealed().secondary().parents("armor_fortress").warp(1).recipes("mask_angry_ghost").in(c);
        r("mask_sipping_fiend", at, null, -10, 10, 2, ModAspects.UNDEAD, 5, ModAspects.LIFE, 5, ModAspects.ARMOR, 3)
                .picture().concealed().secondary().parents("armor_fortress").warp(1).recipes("mask_sipping_fiend")
                .in(c);
    }

    private static void alchemy(BootstrapContext<ResearchEntry> c) {
        var at = ModResearch.ALCHEMY;
        r("phial", at, ModItems.PHIAL.get(), 0, -2, 0).auto().round().recipes("phial").in(c);
        R crucible = r("crucible", at, ModBlocks.CRUCIBLE.get(), 0, 0, 0).auto();
        for (CrystalType shard : CrystalType.values()) {
            crucible.recipes("balanced_shard_from_" + shard.getName());
        }
        crucible.in(c);
        r("nitor", at, ModBlocks.NITOR.get(), 2, -1, 1, ModAspects.LIGHT, 3, ModAspects.FIRE, 1).parents("crucible")
                .recipes("nitor").in(c);
        r("alumentum", at, ModItems.ALUMENTUM.get(), 2, 1, 1, ModAspects.ENERGY, 3, ModAspects.FIRE, 1)
                .parents("crucible").recipes("alumentum").in(c);
        r("alchemical_duplication", at, null, -4, 0, 1, ModAspects.MAGIC, 3, ModAspects.GREED, 3, ModAspects.CRAFT, 3)
                .picture().concealed().secondary().parents("tallow")
                .recipes("gunpowder_duplication", "slime_ball_duplication", "clay_ball_duplication",
                        "glowstone_dust_duplication", "ink_sac_duplication").in(c);
        r("alchemical_manufacture", at, null, -5, -2, 1, ModAspects.MAGIC, 3, ModAspects.EXCHANGE, 3,
                ModAspects.CRAFT, 3).picture().concealed().secondary().parents("alchemical_duplication")
                .recipes("cobweb_from_string", "mossy_cobblestone_from_cobblestone", "ice_from_snow").in(c);
        r("entropic_processing", at, null, -6, 1, 1, ModAspects.MAGIC, 1, ModAspects.ENTROPY, 3, ModAspects.CRAFT, 1)
                .picture().concealed().secondary().parents("alchemical_duplication")
                .recipes("cracked_stone_bricks_from_stone_bricks", "bone_meal_from_bone").in(c);
        r("liquid_death", at, ModItems.LIQUID_DEATH_BUCKET.get(), -7, 3, 2, ModAspects.DEATH, 3, ModAspects.POISON, 3,
                ModAspects.ENTROPY, 1, ModAspects.WATER, 1).hidden().aspects(ModAspects.DEATH, ModAspects.POISON)
                .parents("entropic_processing").warp(3).recipes("liquid_death").in(c);
        r("bottle_taint", at, ModItems.BOTTLE_TAINT.get(), -8, 1, 2, ModAspects.TAINT, 5, ModAspects.MAGIC, 3,
                ModAspects.ENTROPY, 1, ModAspects.WATER, 1).hidden().aspects(ModAspects.TAINT)
                .parents("entropic_processing").warp(2).recipes("bottle_taint").in(c);
        r("thaumium", at, ModItems.THAUMIUM_INGOT.get(), -1, 3, 1, ModAspects.METAL, 3, ModAspects.MAGIC, 3).hidden()
                .aspects(ModAspects.METAL).parents("crucible")
                .recipes("thaumium_ingot_from_iron", "thaumium_axe", "thaumium_sword", "thaumium_pickaxe",
                        "thaumium_shovel", "thaumium_hoe", "thaumium_helmet", "thaumium_chestplate",
                        "thaumium_leggings", "thaumium_boots").in(c);
        r("pure_iron", at, ModItems.IRON_CLUSTER.get(), -2, 5, 1, ModAspects.METAL, 3, ModAspects.ORDER, 3)
                .concealed().parents("thaumium").recipes("iron_cluster_from_ore").in(c);
        r("pure_gold", at, ModItems.GOLD_CLUSTER.get(), -4, 3, 1, ModAspects.METAL, 3, ModAspects.ORDER, 2,
                ModAspects.GREED, 1).concealed().secondary().parents("pure_iron").recipes("gold_cluster_from_ore")
                .in(c);
        r("pure_copper", at, ModItems.COPPER_CLUSTER.get(), -4, 5, 1, ModAspects.METAL, 3, ModAspects.ORDER, 2,
                ModAspects.EXCHANGE, 1).concealed().secondary().parents("pure_iron")
                .recipes("copper_cluster_from_ore").in(c);
        r("pure_tin", at, me.moonscenty.thaumicrekindled.item.ForeignMetal.TIN.cluster(), -4, 7, 1, ModAspects.METAL, 3, ModAspects.ORDER, 2,
                ModAspects.CRYSTAL, 1).concealed().secondary().parents("pure_iron").recipes("tin_cluster_from_ore")
                .in(c);
        r("pure_silver", at, me.moonscenty.thaumicrekindled.item.ForeignMetal.SILVER.cluster(), -3, 8, 1, ModAspects.METAL, 3, ModAspects.ORDER, 2,
                ModAspects.GREED, 1).concealed().secondary().parents("pure_iron")
                .recipes("silver_cluster_from_ore").in(c);
        r("pure_lead", at, me.moonscenty.thaumicrekindled.item.ForeignMetal.LEAD.cluster(), -2, 9, 1, ModAspects.METAL, 3, ModAspects.ORDER, 3).concealed()
                .secondary().parents("pure_iron").recipes("lead_cluster_from_ore").in(c);
        r("trans_iron", at, Items.IRON_NUGGET, 0, 5, 1, ModAspects.METAL, 3, ModAspects.EXCHANGE, 3).concealed()
                .parents("thaumium").recipes("iron_nugget_transmutation").in(c);
        r("trans_gold", at, Items.GOLD_NUGGET, 2, 3, 1, ModAspects.METAL, 3, ModAspects.EXCHANGE, 3).concealed()
                .secondary().parents("trans_iron").recipes("gold_nugget_transmutation").in(c);
        r("trans_copper", at, ModItems.COPPER_NUGGET.get(), 2, 5, 1, ModAspects.METAL, 3, ModAspects.EXCHANGE, 3)
                .concealed().secondary().parents("trans_iron").recipes("copper_nugget_transmutation").in(c);
        r("trans_tin", at, me.moonscenty.thaumicrekindled.item.ForeignMetal.TIN.nugget(), 2, 7, 1, ModAspects.METAL, 3, ModAspects.EXCHANGE, 2,
                ModAspects.CRYSTAL, 1).concealed().secondary().parents("trans_iron")
                .recipes("tin_nugget_transmutation").in(c);
        r("trans_silver", at, me.moonscenty.thaumicrekindled.item.ForeignMetal.SILVER.nugget(), 1, 8, 1, ModAspects.METAL, 3, ModAspects.EXCHANGE, 2,
                ModAspects.GREED, 1).concealed().secondary().parents("trans_iron")
                .recipes("silver_nugget_transmutation").in(c);
        r("trans_lead", at, me.moonscenty.thaumicrekindled.item.ForeignMetal.LEAD.nugget(), 0, 9, 1, ModAspects.METAL, 3, ModAspects.EXCHANGE, 2,
                ModAspects.ORDER, 1).concealed().secondary().parents("trans_iron")
                .recipes("lead_nugget_transmutation").in(c);
        r("tallow", at, ModItems.TALLOW.get(), -2, 0, 1, ModAspects.FLESH, 3, ModAspects.MAGIC, 1).parents("crucible")
                .recipes("tallow", "tallow_candle").in(c);
        r("ethereal_bloom", at, ModBlocks.ETHEREAL_BLOOM.get(), -2, -3, 2, ModAspects.MAGIC, 1, ModAspects.PLANT, 6,
                ModAspects.HEAL, 3, ModAspects.TAINT, 6).hidden().concealed().aspects(ModAspects.TAINT)
                .parents("crucible").recipes("ethereal_bloom").in(c);
        // original: warp past ten turns this up
        r("bath_salts", at, ModItems.BATH_SALTS.get(), -4, -4, 2, ModAspects.MIND, 3, ModAspects.AURA, 3,
                ModAspects.ORDER, 3, ModAspects.HEAL, 3).hidden().recipes("bath_salts").in(c);
        r("sane_soap", at, ModItems.SANITY_SOAP.get(), -3, -6, 1, ModAspects.MIND, 5, ModAspects.ORDER, 5,
                ModAspects.HEAL, 5, ModAspects.ELDRITCH, 5).parents("bath_salts").recipes("sanity_soap").in(c);
        r("arcane_spa", at, ModBlocks.SPA.get(), -6, -5, 1, ModAspects.WATER, 3, ModAspects.MECHANISM, 3,
                ModAspects.ORDER, 3).secondary().parents("bath_salts").recipes("spa").in(c);
        r("distil_essentia", at, ModBlocks.ALEMBIC.get(), 5, -1, 1, ModAspects.MAGIC, 3, ModAspects.WATER, 3,
                ModAspects.SLIME, 3).parents("nitor", "alumentum").siblings("jar_label")
                .recipes("alchemical_furnace", "filter", "alembic", "alchemical_construct").in(c);
        r("jar_label", at, ModBlocks.JAR.get(), 4, -3, 0).round().parents("distil_essentia").recipes("jar")
                .in(c);
        r("jar_void", at, ModBlocks.VOID_JAR.get(), 5, -5, 1, ModAspects.WATER, 3, ModAspects.ENTROPY, 3,
                ModAspects.VOID, 6).secondary().concealed().parents("jar_label").recipes("void_jar").in(c);
        r("tubes", at, ModBlocks.TUBE.get(), 7, 0, 1, ModAspects.WATER, 3, ModAspects.MAGIC, 3, ModAspects.EXCHANGE, 3)
                .secondary().concealed().parents("distil_essentia")
                .recipes("tube", "tube_valve", "essentia_resonator").in(c);
        r("tube_filter", at, ModBlocks.TUBE_FILTER.get(), 9, 1, 2, ModAspects.WATER, 3, ModAspects.MAGIC, 3,
                ModAspects.EXCHANGE, 3, ModAspects.ORDER, 3).secondary().concealed().parents("tubes")
                .recipes("tube_filter", "tube_restrict", "tube_oneway").in(c);
        r("essentia_crystal", at, ModBlocks.CRYSTALLIZER.get(), 8, -2, 1, ModAspects.WATER, 5, ModAspects.CRYSTAL, 5,
                ModAspects.EXCHANGE, 3, ModAspects.MAGIC, 5).concealed().parents("tubes").recipes("crystallizer")
                .in(c);
        r("centrifuge", at, ModBlocks.CENTRIFUGE.get(), 10, 0, 2, ModAspects.ENTROPY, 3, ModAspects.MAGIC, 3,
                ModAspects.EXCHANGE, 3, ModAspects.CRAFT, 3).concealed().parents("tube_filter")
                .recipes("centrifuge", "tube_buffer").in(c);
        r("thaumatorium", at, null, 10, -2, 3, ModAspects.WATER, 3, ModAspects.MAGIC, 6, ModAspects.EXCHANGE, 3,
                ModAspects.CRAFT, 3).picture().concealed().parents("centrifuge").recipes("mnemonic_matrix").in(c);
    }

    private static void golemancy(BootstrapContext<ResearchEntry> c) {
        var at = ModResearch.GOLEMANCY;
        r("hungry_chest", at, ModBlocks.HUNGRY_CHEST.get(), -1, 0, 1, ModAspects.HUNGER, 3,
                ModAspects.VOID, 3).secondary().recipes("hungry_chest").in(c);
        r("golem_fetter", at, ModBlocks.GOLEM_FETTER.get(), 4, 8, 1, ModAspects.TRAP, 3, ModAspects.MECHANISM, 3)
                .parents("golem_stone").secondary().recipes("golem_fetter").in(c);
        r("travel_trunk", at, ModItems.TRAVELING_TRUNK.get(), 0, 4, 2, ModAspects.SOUL, 3, ModAspects.TRAVEL, 3,
                ModAspects.TREE, 3, ModAspects.VOID, 3).concealed().parents("infusion", "golem_wood").in(c);
        r("golem_straw", at, placer(GolemType.STRAW), 0, 2, 2, ModAspects.SOUL, 3, ModAspects.MOTION, 3,
                ModAspects.CROP, 3, ModAspects.EXCHANGE, 3).siblings("core_gather", "golem_bell")
                .parents("hungry_chest").in(c);
        r("golem_wood", at, placer(GolemType.WOOD), 2, 4, 2, ModAspects.SOUL, 4, ModAspects.MOTION, 4,
                ModAspects.TREE, 3, ModAspects.EXCHANGE, 3).secondary().parents("golem_straw").recipes("wood_golem")
                .in(c);
        r("golem_tallow", at, placer(GolemType.TALLOW), 4, 6, 2, ModAspects.SOUL, 3, ModAspects.MOTION, 3,
                ModAspects.FLESH, 3, ModAspects.MAGIC, 3, ModAspects.EXCHANGE, 3).concealed()
                .parents("golem_clay", "tallow").recipes("tallow_block", "tallow_golem").in(c);
        r("golem_clay", at, placer(GolemType.CLAY), 2, 6, 2, ModAspects.SOUL, 6, ModAspects.MOTION, 6,
                ModAspects.EARTH, 3, ModAspects.EXCHANGE, 3).secondary().concealed().parents("golem_wood")
                .recipes("clay_golem").in(c);
        r("golem_flesh", at, placer(GolemType.FLESH), 4, 4, 2, ModAspects.SOUL, 7, ModAspects.MOTION, 7,
                ModAspects.FLESH, 6, ModAspects.EXCHANGE, 3).concealed().parents("golem_wood").warp(3)
                .recipes("flesh_block", "flesh_golem").in(c);
        r("golem_stone", at, placer(GolemType.STONE), 2, 8, 2, ModAspects.SOUL, 6, ModAspects.MOTION, 6,
                ModAspects.EARTH, 3, ModAspects.EXCHANGE, 3).secondary().concealed().parents("golem_clay")
                .recipes("stone_golem").in(c);
        r("golem_iron", at, placer(GolemType.IRON), 0, 10, 2, ModAspects.SOUL, 9, ModAspects.MOTION, 9,
                ModAspects.METAL, 3, ModAspects.EXCHANGE, 3).secondary().concealed().parents("golem_stone")
                .recipes("iron_golem").in(c);
        r("golem_thaumium", at, placer(GolemType.THAUMIUM), 2, 10, 2, ModAspects.SOUL, 10, ModAspects.MOTION, 10,
                ModAspects.METAL, 3, ModAspects.MAGIC, 3, ModAspects.EXCHANGE, 3).concealed()
                .parents("golem_iron", "thaumium").recipes("thaumium_block_from_thaumium_ingot", "thaumium_golem")
                .in(c);
        r("golem_bell", at, ModItems.GOLEMANCERS_BELL.get(), 3, 0, 0).parents("golem_straw").in(c);
        r("core_gather", at, core(GolemParts.GATHER), -3, 3, 1).concealed().parents("golem_straw").in(c);
        r("core_fill", at, core(GolemParts.FILL), -5, 3, 2, ModAspects.HUNGER, 3, ModAspects.EXCHANGE, 3,
                ModAspects.VOID, 3).concealed().secondary().parents("core_gather").recipes("golem_core_fill").in(c);
        r("core_empty", at, core(GolemParts.EMPTY), -5, 1, 2, ModAspects.VOID, 3, ModAspects.EXCHANGE, 3,
                ModAspects.GREED, 3).concealed().secondary().parents("core_gather").recipes("golem_core_empty").in(c);
        r("core_sorting", at, core(GolemParts.SORTING), -7, 2, 2, ModAspects.VOID, 3, ModAspects.EXCHANGE, 3,
                ModAspects.GREED, 3, ModAspects.HUNGER, 3).concealed().secondary()
                .parents("core_empty", "core_fill", "infusion").recipes("golem_core_sorting").in(c);
        r("core_use", at, core(GolemParts.USE), -7, 0, 3, ModAspects.TOOL, 3, ModAspects.EXCHANGE, 3,
                ModAspects.MECHANISM, 3, ModAspects.MAN, 3).concealed().parents("core_empty", "infusion").in(c);
        r("core_harvest", at, core(GolemParts.HARVEST), -2, 5, 2, ModAspects.HARVEST, 6, ModAspects.CROP, 3,
                ModAspects.TRAVEL, 3).concealed().parents("core_gather").in(c);
        r("core_fishing", at, core(GolemParts.FISH), -2, 7, 2, ModAspects.WATER, 3, ModAspects.HARVEST, 3,
                ModAspects.BEAST, 3, ModAspects.HUNGER, 3).concealed().secondary()
                .parents("core_harvest", "infusion").in(c);
        r("core_lumber", at, core(GolemParts.LUMBER), -1, 7, 2, ModAspects.TREE, 6, ModAspects.HARVEST, 3,
                ModAspects.TOOL, 3, ModAspects.ENERGY, 3).concealed().secondary()
                .parents("core_harvest", "elemental_axe").recipes("golem_core_lumber").in(c);
        r("core_guard", at, core(GolemParts.GUARD), -4, 5, 2, ModAspects.WEAPON, 3, ModAspects.TRAP, 3,
                ModAspects.SENSES, 3).concealed().parents("core_gather").in(c);
        r("core_butcher", at, core(GolemParts.BUTCHER), -3, 7, 2, ModAspects.WEAPON, 3, ModAspects.BEAST, 3,
                ModAspects.SENSES, 3, ModAspects.HARVEST, 3).concealed().secondary()
                .parents("core_guard", "core_harvest").warp(1).recipes("golem_core_butcher").in(c);
        r("core_liquid", at, core(GolemParts.LIQUID), -7, 4, 2, ModAspects.WATER, 3, ModAspects.EXCHANGE, 3,
                ModAspects.TRAVEL, 3).concealed().parents("core_fill").in(c);
        r("core_alchemy", at, core(GolemParts.ESSENTIA), -9, 3, 2, ModAspects.WATER, 3, ModAspects.TRAVEL, 3,
                ModAspects.MAGIC, 3, ModAspects.ENERGY, 3).concealed().secondary()
                .parents("core_liquid", "infusion").in(c);
        Object[][] upgrades = {{7, -3, ModAspects.AIR, ModAspects.MOTION}, {6, -2, ModAspects.EARTH, ModAspects.LIFE},
                {5, -1, ModAspects.FIRE, ModAspects.ENERGY}, {5, 1, ModAspects.WATER, ModAspects.SENSES},
                {6, 2, ModAspects.ORDER, ModAspects.MIND}, {7, 3, ModAspects.ENTROPY, ModAspects.MIND}};
        for (int upgrade = 0; upgrade < upgrades.length; upgrade++) {
            String name = GolemParts.UPGRADE_NAMES[upgrade];
            r("upgrade_" + name, at, ModItems.GOLEM_UPGRADES.get(upgrade).get(), (Integer) upgrades[upgrade][0],
                    (Integer) upgrades[upgrade][1], 1, upgrades[upgrade][2], 6, upgrades[upgrade][3], 3).concealed()
                    .secondary().parents("golem_bell").recipes("golem_upgrade_" + name).in(c);
        }
        net.minecraft.world.item.ItemStack advanced = new net.minecraft.world.item.ItemStack(placer(GolemType.STRAW));
        advanced.set(me.moonscenty.thaumicrekindled.registry.ModDataComponents.GOLEM_BUILD.get(),
                me.moonscenty.thaumicrekindled.golem.GolemBuild.PLAIN.asAdvanced());
        r("advanced_golem", at, placer(GolemType.STRAW), 8, 0, 2, ModAspects.LIFE, 3, ModAspects.ENERGY, 3,
                ModAspects.MIND, 6, ModAspects.SENSES, 3).icon(advanced).cycle(advancedGolems()).concealed()
                .parents("infusion", "upgrade_air", "upgrade_earth", "upgrade_fire", "upgrade_water", "upgrade_order",
                        "upgrade_entropy").warp(5).recipes("advanced_golem").in(c);
        ItemLike[] wool = {Items.WHITE_WOOL, Items.ORANGE_WOOL, Items.MAGENTA_WOOL, Items.LIGHT_BLUE_WOOL,
                Items.YELLOW_WOOL, Items.LIME_WOOL, Items.PINK_WOOL, Items.GRAY_WOOL, Items.LIGHT_GRAY_WOOL,
                Items.CYAN_WOOL, Items.PURPLE_WOOL, Items.BLUE_WOOL, Items.BROWN_WOOL, Items.GREEN_WOOL,
                Items.RED_WOOL, Items.BLACK_WOOL};
        Object[][] accessories = {{"tiny_hat", 5, 10, ModAspects.CLOTH, 2, ModAspects.LIFE, 1},
                {"tiny_glasses", 6, 10, ModAspects.CLOTH, 2, ModAspects.SENSES, 1},
                {"tiny_bowtie", 7, 10, ModAspects.CLOTH, 2, ModAspects.TRAVEL, 1},
                {"tiny_fez", 8, 10, ModAspects.CLOTH, 2, ModAspects.ENERGY, 1},
                {"tiny_dart", 5, 11, ModAspects.FLIGHT, 1, ModAspects.WEAPON, 2},
                {"tiny_visor", 6, 11, ModAspects.SENSES, 1, ModAspects.ARMOR, 2},
                {"tiny_armor", 7, 11, ModAspects.METAL, 1, ModAspects.ARMOR, 2},
                {"tiny_hammer", 8, 11, ModAspects.METAL, 1, ModAspects.WEAPON, 2}};
        @SuppressWarnings("unchecked")
        Holder<Aspect>[] triggers = new Holder[] {ModAspects.CLOTH, ModAspects.CLOTH, ModAspects.CLOTH,
                ModAspects.CLOTH, ModAspects.WEAPON, ModAspects.ARMOR, ModAspects.ARMOR, ModAspects.WEAPON};
        for (int index = 0; index < accessories.length; index++) {
            Object[] accessory = accessories[index];
            R entry = r((String) accessory[0], at, ModItems.GOLEM_ACCESSORIES.get(index).get(), (Integer) accessory[1],
                    (Integer) accessory[2], 1, accessory[3], accessory[4], accessory[5], accessory[6],
                    ModAspects.GREED, 1).hidden().secondary().aspects(triggers[index])
                    .recipes("golem_" + GolemParts.ACCESSORY_NAMES[index]);
            if (index < 4) {
                entry.items(wool);
            }
            entry.in(c);
        }
    }

    // original itemGolemPlacer wildcard with the advanced tag: every material in turn
    private static net.minecraft.world.item.ItemStack[] advancedGolems() {
        return java.util.Arrays.stream(GolemType.values()).map(type -> {
            net.minecraft.world.item.ItemStack golem = new net.minecraft.world.item.ItemStack(placer(type));
            golem.set(me.moonscenty.thaumicrekindled.registry.ModDataComponents.GOLEM_BUILD.get(),
                    me.moonscenty.thaumicrekindled.golem.GolemBuild.PLAIN.asAdvanced());
            return golem;
        }).toArray(net.minecraft.world.item.ItemStack[]::new);
    }

    private static ItemLike placer(GolemType type) {
        return ModItems.GOLEM_PLACERS.get(type).get();
    }

    private static ItemLike core(int core) {
        return ModItems.GOLEM_CORES.get(core).get();
    }

    private static void eldritch(BootstrapContext<ResearchEntry> c) {
        var at = ModResearch.ELDRITCH;
        r("eldritch_minor", at, null, 1, 0, 0).picture().hidden().round().special().recipes("void_seed").in(c);
        r("eldritch_major", at, null, -1, 0, 0).picture().hidden().round().special().in(c);
        r("oculus", at, ModItems.ELDRITCH_EYE.get(), -2, 2, 1, ModAspects.MIND, 3, ModAspects.DARKNESS, 3,
                ModAspects.EXCHANGE, 3, ModAspects.TRAVEL, 6, ModAspects.ELDRITCH, 6).round().concealed().special()
                .parents("crimson", "eldritch_major").warp(6).recipes("eldritch_eye").in(c);
        r("enter_outer", at, null, -3, 4, 1).picture().hidden().round().parents("oculus").in(c);
        r("outer_rev", at, null, -5, 3, 1, ModAspects.ELDRITCH, 4, ModAspects.MIND, 4).picture().lost().secondary()
                .special().blocks(ModBlocks.GLYPHED_STONE.get(), ModBlocks.RUNED_STONE.get())
                .parents("enter_outer").in(c);
        r("prim_pearl", at, ModItems.PRIMORDIAL_PEARL.get(), 0, 4, 1, ModAspects.AIR, 8, ModAspects.EARTH, 8,
                ModAspects.FIRE, 8, ModAspects.WATER, 8, ModAspects.ORDER, 8, ModAspects.ENTROPY, 8).lost()
                .secondary().special().items(ModItems.PRIMORDIAL_PEARL.get()).parents("eldritch_minor").in(c);
        r("prim_node", at, null, 0, 6, 1, ModAspects.AURA, 1, ModAspects.MAGIC, 1, ModAspects.ORDER, 1,
                ModAspects.ENTROPY, 1).picture().secondary().warp(1).parents("prim_pearl").in(c);
        r("adv_alchemy_furnace", at, ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(), -2, 6, 1, ModAspects.AURA, 1,
                ModAspects.MAGIC, 1, ModAspects.ORDER, 1, ModAspects.ENTROPY, 1).secondary()
                .parents("prim_pearl", "distil_essentia", "vis_power").recipes("advanced_alchemical_construct").in(c);
        r("primal_crusher", at, ModItems.PRIMAL_CRUSHER.get(), 2, 5, 2, ModAspects.MINE, 6, ModAspects.TOOL, 6,
                ModAspects.ENTROPY, 6, ModAspects.VOID, 6, ModAspects.WEAPON, 6, ModAspects.ELDRITCH, 6,
                ModAspects.GREED, 6).concealed().parents("prim_pearl")
                .hiddenParents("void_metal", "elemental_pick", "elemental_shovel").recipes("primal_crusher").in(c);
        r("sanity_check", at, ModItems.SANITY_CHECKER.get(), 2, 2, 1, ModAspects.MIND, 5, ModAspects.ELDRITCH, 3,
                ModAspects.SENSES, 5).parents("eldritch_minor").recipes("sanity_checker").in(c);
        r("void_metal", at, ModItems.VOID_INGOT.get(), 2, -2, 2, ModAspects.METAL, 3, ModAspects.ELDRITCH, 3,
                ModAspects.DARKNESS, 3, ModAspects.VOID, 5).parents("thaumium", "eldritch_minor")
                .recipes("void_ingot", "void_axe", "void_sword", "void_pickaxe", "void_shovel", "void_hoe",
                        "void_helmet", "void_chestplate", "void_leggings", "void_boots").in(c);
        // original lists VOID twice (3 and 5); its AspectList adds them up
        r("essentia_reservoir", at, ModBlocks.ESSENTIA_RESERVOIR.get(), 4, -3, 2, ModAspects.WATER, 5,
                ModAspects.VOID, 8, ModAspects.EXCHANGE, 3, ModAspects.MAGIC, 5)
                .parents("void_metal", "centrifuge", "infusion").recipes("essentia_reservoir").in(c);
        r("cap_void", at, ModItems.WAND_CAPS.get("void").get(), 5, -1, 3, ModAspects.VOID, 5, ModAspects.ELDRITCH, 5,
                ModAspects.TOOL, 3, ModAspects.MAGIC, 3, ModAspects.AURA, 3).concealed()
                .parents("cap_thaumium", "void_metal").warp(1).recipes("wand_cap_void_inert", "wand_cap_void").in(c);
        r("armor_void_fortress", at, ModItems.ROBES.get("void_robe_helm").get(), 0, -3, 3, ModAspects.ARMOR, 5,
                ModAspects.ELDRITCH, 3, ModAspects.CLOTH, 3, ModAspects.DARKNESS, 3, ModAspects.VOID, 5).concealed()
                .secondary().parents("void_metal", "ench_fabric", "eldritch_major")
                .recipes("void_robe_helm", "void_robe_chest", "void_robe_legs").in(c);
        focus(c, "primal", "focus_primal", 4, 1, 2, ModAspects.AIR, 6, ModAspects.WATER, 6, ModAspects.FIRE, 6,
                ModAspects.EARTH, 6, ModAspects.ORDER, 6, ModAspects.ENTROPY, 6, ModAspects.MAGIC, 6)
                .category(at).concealed().parents("eldritch_minor").warp(2).in(c);
        r("rod_primal_staff", at, ModItems.WAND_RODS.get("primal_staff").get(), 6, 2, 3, ModAspects.AIR, 9,
                ModAspects.EARTH, 9, ModAspects.FIRE, 9, ModAspects.WATER, 9, ModAspects.ORDER, 9, ModAspects.ENTROPY,
                9, ModAspects.TOOL, 9, ModAspects.MAGIC, 12).hidden().entities(ModEntities.PRIMAL_ORB.get())
                .items(ModItems.FOCI.get("primal").get()).parents("focus_primal")
                .hiddenParents("rod_silverwood_staff", "rod_bone_staff", "rod_greatwood_staff", "rod_blaze_staff",
                        "rod_reed_staff", "rod_obsidian_staff", "rod_quartz_staff", "rod_ice_staff")
                .warp(3).recipes("wand_rod_primal_staff").in(c);
    }

    private static R focus(BootstrapContext<ResearchEntry> c, String focus, String name, int column, int row,
            int complexity, Object... cost) {
        return r(name, ModResearch.THAUMATURGY, ModItems.FOCI.get(focus).get(), column, row, complexity, cost)
                .recipes("focus_" + focus);
    }

    private static R rod(BootstrapContext<ResearchEntry> c, String rod, int column, int row, Object... cost) {
        return r("rod_" + rod, ModResearch.THAUMATURGY, ModItems.WAND_RODS.get(rod).get(), column, row, 2,
                rodCost(cost)).secondary().concealed()
                .parents("rod_greatwood", "infusion").recipes("wand_rod_" + rod);
    }

    private static R staff(BootstrapContext<ResearchEntry> c, String rod, int column, int row, Object... cost) {
        return r("rod_" + rod + "_staff", ModResearch.THAUMATURGY, ModItems.WAND_RODS.get(rod + "_staff").get(),
                column, row, 2, rodCost(cost)).secondary().concealed()
                .parents("rod_" + rod).hiddenParents("rod_greatwood_staff").recipes("wand_rod_" + rod + "_staff");
    }

    private static void rune(BootstrapContext<ResearchEntry> c, String name, ItemLike icon, int column, int row,
            String recipe, Object... cost) {
        r(name, ModResearch.ARTIFICE, icon, column, row, 2, cost).secondary().concealed().parents("runic_armor")
                .recipes(recipe).in(c);
    }

    private static void elemental(BootstrapContext<ResearchEntry> c, String tool, String item, int column, int row,
            Object... cost) {
        r("elemental_" + tool, ModResearch.ARTIFICE, ModItems.ELEMENTAL_TOOLS.get(item).get(), column, row, 2, cost)
                .concealed().parents("thaumium", "infusion").recipes(item).in(c);
    }

    // original rod cost order: Instrumentum, the rod's own two, Praecantatio last
    private static Object[] rodCost(Object[] cost) {
        Object[] all = new Object[cost.length + 4];
        all[0] = ModAspects.TOOL;
        all[1] = 3;
        System.arraycopy(cost, 0, all, 2, cost.length);
        all[all.length - 2] = ModAspects.MAGIC;
        all[all.length - 1] = 3;
        return all;
    }

    @SuppressWarnings("unchecked")
    private static R r(String name, ResourceKey<ResearchCategory> category, ItemLike icon, int column, int row,
            int complexity, Object... cost) {
        AspectList requirements = AspectList.EMPTY;
        for (int i = 0; i < cost.length; i += 2) {
            requirements = requirements.add((Holder<Aspect>) cost[i], (Integer) cost[i + 1]);
        }
        return new R(name, category, icon, column, row, complexity, requirements);
    }

    private static final class R {
        private final String name;
        private ResourceKey<ResearchCategory> category;
        private final ItemLike icon;
        private net.minecraft.world.item.ItemStack iconStack;
        private final List<net.minecraft.world.item.ItemStack> cycle = new java.util.ArrayList<>();
        private final int column;
        private final int row;
        private final int complexity;
        private final AspectList requirements;
        private boolean picture;
        private boolean autoUnlock;
        private boolean round;
        private boolean special;
        private boolean secondary;
        private boolean concealed;
        private boolean hidden;
        private boolean lost;
        private int warp;
        private List<String> parents = List.of();
        private List<String> hiddenParents = List.of();
        private List<String> siblings = List.of();
        private final List<String> recipes = new ArrayList<>();
        private final List<Holder<Item>> items = new ArrayList<>();
        private final List<Holder<Block>> blocks = new ArrayList<>();
        private final List<Holder<EntityType<?>>> entities = new ArrayList<>();
        private final List<Holder<Aspect>> aspects = new ArrayList<>();

        private R(String name, ResourceKey<ResearchCategory> category, ItemLike icon, int column, int row,
                int complexity, AspectList requirements) {
            this.name = name;
            this.category = category;
            this.icon = icon;
            this.column = column;
            this.row = row;
            this.complexity = complexity;
            this.requirements = requirements;
        }

        R category(ResourceKey<ResearchCategory> category) {
            this.category = category;
            return this;
        }

        R picture() {
            picture = true;
            return this;
        }

        R icon(net.minecraft.world.item.ItemStack stack) {
            iconStack = stack;
            return this;
        }

        R cycle(net.minecraft.world.item.ItemStack... stacks) {
            cycle.addAll(List.of(stacks));
            return this;
        }

        R auto() {
            autoUnlock = true;
            return this;
        }

        R round() {
            round = true;
            return this;
        }

        R special() {
            special = true;
            return this;
        }

        R secondary() {
            secondary = true;
            return this;
        }

        R concealed() {
            concealed = true;
            return this;
        }

        R hidden() {
            hidden = true;
            return this;
        }

        R lost() {
            lost = true;
            return this;
        }

        R warp(int warp) {
            this.warp = warp;
            return this;
        }

        R parents(String... parents) {
            this.parents = List.of(parents);
            return this;
        }

        R hiddenParents(String... parents) {
            this.hiddenParents = List.of(parents);
            return this;
        }

        R siblings(String... siblings) {
            this.siblings = List.of(siblings);
            return this;
        }

        R recipes(String... recipes) {
            this.recipes.addAll(List.of(recipes));
            return this;
        }

        R items(ItemLike... items) {
            for (ItemLike item : items) {
                this.items.add(item.asItem().builtInRegistryHolder());
            }
            return this;
        }

        R blocks(Block... blocks) {
            for (Block block : blocks) {
                this.blocks.add(block.builtInRegistryHolder());
            }
            return this;
        }

        R entities(EntityType<?>... entities) {
            for (EntityType<?> entity : entities) {
                this.entities.add(entity.builtInRegistryHolder());
            }
            return this;
        }

        @SafeVarargs
        final R aspects(Holder<Aspect>... aspects) {
            this.aspects.addAll(List.of(aspects));
            return this;
        }

        void in(BootstrapContext<ResearchEntry> context) {
            context.register(ResourceKey.create(ModResearch.ENTRY_KEY, ThaumicRekindled.id(name)), new ResearchEntry(
                    category, requirements, column, row,
                    new ResearchEntry.Icon(iconStack != null ? iconStack.getItemHolder()
                            : BuiltInRegistries.ITEM.wrapAsHolder(icon == null ? Items.AIR : icon.asItem()),
                            iconStack != null ? iconStack.getComponentsPatch()
                                    : net.minecraft.core.component.DataComponentPatch.EMPTY,
                            List.copyOf(cycle)),
                    picture ? Optional.of(ThaumicRekindled.id("textures/gui/research_icon/" + name + ".png"))
                            : Optional.empty(),
                    ids(parents), ids(hiddenParents), ids(siblings), pages(name, recipes), complexity, warp,
                    new ResearchEntry.Flags(autoUnlock, round, special, secondary, concealed, hidden, lost),
                    new ResearchEntry.Triggers(HolderSet.direct(items), HolderSet.direct(blocks),
                            HolderSet.direct(entities), List.copyOf(aspects)),
                    metalNeeds().getOrDefault(name, List.of())));
        }
    }

    private static List<net.minecraft.resources.ResourceLocation> ids(List<String> names) {
        return names.stream().map(ThaumicRekindled::id).toList();
    }

    private static void category(BootstrapContext<ResearchCategory> context, ResourceKey<ResearchCategory> key,
            String name, int order, String unlockedBy) {
        context.register(key, new ResearchCategory(ThaumicRekindled.id("textures/gui/research_category/" + name + ".png"),
                ThaumicRekindled.id("textures/gui/research_background/" + name + ".png"), order,
                Optional.ofNullable(unlockedBy).map(ThaumicRekindled::id)));
    }

    private static ResearchPage construct(AspectList cost, int wide, int tall, int deep, ItemLike... blocks) {
        return new ResearchPage.Construct(cost, wide, tall, deep,
                Arrays.stream(blocks).map(block -> BuiltInRegistries.ITEM.getKey(block.asItem())).toList(),
                Optional.empty());
    }

    // original's compound recipes, with the vis a wand spends to finish them
    private static Map<String, List<ResearchPage>> constructs() {
        ItemLike air = Items.AIR;
        ItemLike brick = Blocks.NETHER_BRICKS;
        ItemLike rock = Blocks.OBSIDIAN;
        ItemLike stone = ModBlocks.ARCANE_STONE.get();
        ItemLike bricks = ModBlocks.ARCANE_STONE_BRICKS.block().get();
        ItemLike slab = Blocks.OAK_SLAB;
        ItemLike glass = Blocks.GLASS;
        return Map.of(
                "node_jar", List.of(construct(me.moonscenty.thaumicrekindled.block.NodeJarBlock.COSTS.get(), 3, 4, 3,
                        slab, slab, slab, slab, slab, slab, slab, slab, slab,
                        glass, glass, glass, glass, glass, glass, glass, glass, glass,
                        glass, glass, glass, glass, ModBlocks.AURA_NODE.get(), glass, glass, glass, glass,
                        glass, glass, glass, glass, glass, glass, glass, glass, glass)),
                "thaumonomicon", List.of(construct(AspectList.EMPTY, 1, 2, 1, ModItems.WAND.get(), Blocks.BOOKSHELF)),
                // original RESTABLE: two tables, the inkwell set on one
                "res_table", List.of(construct(AspectList.EMPTY, 1, 2, 2, air, ModItems.SCRIBING_TOOLS.get(),
                        ModBlocks.WOODEN_TABLE.get(), ModBlocks.WOODEN_TABLE.get())),
                "arc_table", List.of(construct(AspectList.EMPTY, 1, 2, 1, ModItems.WAND.get(),
                        ModBlocks.WOODEN_TABLE.get())),
                "crucible", List.of(construct(AspectList.EMPTY, 1, 2, 1, ModItems.WAND.get(), Blocks.CAULDRON)),
                "infernal_furnace", List.of(construct(AspectList.of(ModAspects.FIRE, 50).add(ModAspects.EARTH, 50),
                        3, 3, 3,
                        brick, rock, brick, rock, air, rock, brick, rock, brick,
                        brick, rock, brick, rock, Items.LAVA_BUCKET, Blocks.IRON_BARS, brick, rock, brick,
                        brick, rock, brick, rock, rock, rock, brick, rock, brick)),
                "infusion", List.of(construct(me.moonscenty.thaumicrekindled.block.entity.InfusionMatrixBlockEntity.formingCost(), 3, 3, 3,
                        air, air, air, air, ModBlocks.INFUSION_MATRIX.get(), air, air, air, air,
                        stone, air, stone, air, air, air, stone, air, stone,
                        bricks, air, bricks, air, ModBlocks.ARCANE_PEDESTAL.get(), air, bricks, air, bricks)),
                "adv_alchemy_furnace", List.of(construct(
                        me.moonscenty.thaumicrekindled.block.AdvancedAlchemicalFurnaceBlock.COSTS.get(), 3, 2, 3,
                        ModBlocks.ALEMBIC.get(), ModBlocks.ALCHEMICAL_CONSTRUCT.get(), ModBlocks.ALEMBIC.get(),
                        ModBlocks.ALCHEMICAL_CONSTRUCT.get(), air, ModBlocks.ALCHEMICAL_CONSTRUCT.get(),
                        ModBlocks.ALEMBIC.get(), ModBlocks.ALCHEMICAL_CONSTRUCT.get(), ModBlocks.ALEMBIC.get(),
                        ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(), ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(),
                        ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(), ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(),
                        ModBlocks.ALCHEMICAL_FURNACE.get(), ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(),
                        ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(), ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(),
                        ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get())),
                "thaumatorium", List.of(construct(AspectList.of(ModAspects.FIRE, 15).add(ModAspects.ORDER, 30)
                        .add(ModAspects.WATER, 30), 1, 3, 1, ModBlocks.ALCHEMICAL_CONSTRUCT.get(),
                        ModBlocks.ALCHEMICAL_CONSTRUCT.get(), ModBlocks.CRUCIBLE.get())));
    }

    // original page order where it is more than one text and the recipes after it;
    // T is the next text page, T@x shows only once x is known, R:a|b shows recipes in turn, C is the construct
    private static final Map<String, String> LAYOUTS = Map.ofEntries(
            Map.entry("basic_thaumaturgy", "T T R:wand_cap_iron R:wand"),
            Map.entry("focus_fire", "T T R:focus_fire"),
            Map.entry("rod_greatwood_staff", "T T R:wand_rod_greatwood_staff"),
            Map.entry("vis_amulet", "T R:vis_amulet T"),
            Map.entry("node_stabilizer", "T R:node_stabilizer T"),
            Map.entry("vis_power", "T R:node_transducer T T R:vis_relay T T"),
            Map.entry("focal_manipulation", "T R:focal_manipulator T"),
            Map.entry("arcane_stone", "T R:arcane_stone R:arcane_stone_bricks_from_arcane_stone R:arcane_stone_bricks_stairs R:arcane_stone_bricks_slab"),
            Map.entry("pave_ward", "T R:barrier_stone T"),
            Map.entry("infernal_furnace", "T C T"),
            Map.entry("bellows", "T R:bellows T"),
            Map.entry("ench_fabric", "T R:enchanted_fabric T R:cloth_chest R:cloth_legs R:cloth_boots"),
            Map.entry("infusion", "T R:infusion_matrix R:arcane_pedestal T C T T T"),
            Map.entry("runic_armor", "T T R:runic_ring R:runic_amulet R:runic_girdle"),
            Map.entry("banners", "T R:banner_white|banner_orange|banner_magenta|banner_light_blue|banner_yellow|banner_lime|banner_pink|banner_gray|banner_light_gray|banner_cyan|banner_purple|banner_blue|banner_brown|banner_green|banner_red|banner_black"),
            Map.entry("runic_augmentation", "T R:runic_augmentation T"),
            Map.entry("hover_harness", "T R:thaumostatic_harness T"),
            Map.entry("mirror", "T T R:mirror T"),
            Map.entry("mirror_essentia", "T R:mirror_essentia T"),
            Map.entry("arcane_bore", "T R:arcane_bore T R:arcane_bore_base T"),
            Map.entry("arcane_lamp", "T R:arcane_lamp T@arcane_bore"),
            Map.entry("primal_arrow", "T R:primal_arrow_air|primal_arrow_fire|primal_arrow_water|primal_arrow_earth|primal_arrow_order|primal_arrow_entropy T T"),
            Map.entry("elemental_axe", "T R:elemental_axe T"),
            Map.entry("elemental_pick", "T R:elemental_pickaxe T"),
            Map.entry("elemental_shovel", "T R:elemental_shovel T"),
            Map.entry("warded_arcana", "T R:arcane_door T R:iron_arcane_key R:gold_arcane_key T R:arcane_pressure_plate T R:warded_glass"),
            Map.entry("armor_fortress", "T T R:fortress_helm R:fortress_chest R:fortress_legs"),
            Map.entry("crucible", "T T T C T R:balanced_shard_from_air|balanced_shard_from_fire|balanced_shard_from_water|balanced_shard_from_earth|balanced_shard_from_order|balanced_shard_from_entropy T R:salis_mundus_smelting"),
            Map.entry("ethereal_bloom", "T R:ethereal_bloom T"),
            Map.entry("distil_essentia", "T R:alchemical_furnace T R:filter R:alembic R:alchemical_construct"),
            Map.entry("jar_label", "T R:jar T R:jar_label T R:jar_label_writing R:jar_label_wiping"),
            Map.entry("tubes", "T R:tube T R:tube_valve T R:essentia_resonator T"),
            Map.entry("tube_filter", "T R:tube_filter T R:tube_restrict R:tube_oneway"),
            Map.entry("centrifuge", "T R:centrifuge T T R:tube_buffer"),
            Map.entry("thaumatorium", "T C T T R:mnemonic_matrix"),
            Map.entry("aspects", "T T T"),
            Map.entry("pech", "T T"),
            Map.entry("nodes", "T T T"),
            Map.entry("warp", "T T T"),
            Map.entry("research", "T T R:thaumometer T T R:scribing_tools R:scribing_tools_from_bottle R:scribing_tools_refill T T T T T T T T"),
            Map.entry("ore", "T T R:air_crystal|fire_crystal|water_crystal|earth_crystal|order_crystal|entropy_crystal|mixed_crystal T T"),
            Map.entry("plants", "T R:greatwood_planks T R:silverwood_planks T T T T"),
            Map.entry("enchant", "T T"),
            Map.entry("node_jar", "T C T"),
            Map.entry("deconstructor", "T R:deconstruction_table T"),
            Map.entry("eldritch_major", "T T"),
            Map.entry("oculus", "T R:eldritch_eye T"),
            Map.entry("prim_pearl", "T T"),
            Map.entry("adv_alchemy_furnace", "T R:advanced_alchemical_construct T C"),
            Map.entry("primal_crusher", "T R:primal_crusher T"),
            Map.entry("void_metal", "T R:void_ingot T R:void_axe R:void_sword R:void_pickaxe R:void_shovel R:void_hoe R:void_helmet R:void_chestplate R:void_leggings R:void_boots"),
            Map.entry("essentia_reservoir", "T R:essentia_reservoir T"),
            Map.entry("travel_trunk", "T R:traveling_trunk T T@upgrade_air T@upgrade_earth T@upgrade_fire T@upgrade_water T@upgrade_order T@upgrade_entropy"),
            Map.entry("golem_straw", "T T R:straw_golem T"),
            Map.entry("golem_bell", "T T R:golemancers_bell"),
            Map.entry("core_gather", "T R:golem_core_blank T R:golem_core_gather"),
            Map.entry("core_use", "T T R:golem_core_use T@upgrade_air"),
            Map.entry("core_harvest", "T R:golem_core_harvest T@upgrade_order"),
            Map.entry("core_fishing", "T R:golem_core_fish T@upgrade_air T@upgrade_fire T@upgrade_order T@upgrade_entropy"),
            Map.entry("core_guard", "T R:golem_core_guard T@upgrade_order"),
            Map.entry("core_liquid", "T R:golem_core_liquid T@upgrade_entropy"),
            Map.entry("core_alchemy", "T R:golem_core_essentia T"),
            Map.entry("infusion_enchantment", "T T T R:infusion_enchantment_repair R:infusion_enchantment_haste R:infusion_enchantment_protection R:infusion_enchantment_fire_protection R:infusion_enchantment_blast_protection R:infusion_enchantment_projectile_protection R:infusion_enchantment_feather_falling R:infusion_enchantment_respiration R:infusion_enchantment_aqua_affinity R:infusion_enchantment_thorns R:infusion_enchantment_sharpness R:infusion_enchantment_smite R:infusion_enchantment_bane_of_arthropods R:infusion_enchantment_knockback R:infusion_enchantment_fire_aspect R:infusion_enchantment_looting R:infusion_enchantment_efficiency R:infusion_enchantment_silk_touch R:infusion_enchantment_unbreaking R:infusion_enchantment_fortune R:infusion_enchantment_power R:infusion_enchantment_punch R:infusion_enchantment_flame R:infusion_enchantment_infinity"));

    private static List<ResearchPage> pages(String name, List<String> recipes) {
        String layout = LAYOUTS.get(name);
        if (layout == null) {
            List<ResearchPage> pages = new ArrayList<>();
            pages.add(new ResearchPage.Text(textKey(name, 1)));
            pages.addAll(constructs().getOrDefault(name, List.of()));
            for (String recipe : recipes) {
                pages.add(new ResearchPage.Recipe(ThaumicRekindled.id(recipe)));
            }
            return List.copyOf(pages);
        }
        List<ResearchPage> pages = new ArrayList<>();
        int text = 0;
        for (String token : layout.split(" ")) {
            if (token.startsWith("T")) {
                Optional<net.minecraft.resources.ResourceLocation> gate = token.startsWith("T@")
                        ? Optional.of(ThaumicRekindled.id(token.substring(2))) : Optional.empty();
                pages.add(new ResearchPage.Text(textKey(name, ++text), gate));
            } else if (token.equals("C")) {
                pages.addAll(constructs().get(name));
            } else {
                pages.add(new ResearchPage.Recipe(Arrays.stream(token.substring(2).split("\\|")).map(ThaumicRekindled::id)
                        .toList(), Optional.empty()));
            }
        }
        return List.copyOf(pages);
    }

    public static String textKey(String name, int page) {
        return "research." + ThaumicRekindled.MODID + "." + name + ".page" + (page == 1 ? "" : "." + page);
    }

    // how many text pages each research has
    public static int textPages(String name) {
        String layout = LAYOUTS.get(name);
        return layout == null ? 1 : (int) Arrays.stream(layout.split(" ")).filter(token -> token.startsWith("T")).count();
    }
}
