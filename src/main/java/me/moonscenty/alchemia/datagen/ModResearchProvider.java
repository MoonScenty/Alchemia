package me.moonscenty.alchemia.datagen;

import net.minecraft.world.level.block.Blocks;
import java.util.List;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.block.CrystalType;
import me.moonscenty.alchemia.registry.ModAspects;
import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.ModItems;
import me.moonscenty.alchemia.research.Clues;
import me.moonscenty.alchemia.research.ModResearch;
import me.moonscenty.alchemia.research.NodeShape;
import me.moonscenty.alchemia.research.ResearchPage;
import me.moonscenty.alchemia.research.ResearchCategory;
import me.moonscenty.alchemia.research.ResearchEntry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

public class ModResearchProvider {
    public static void categories(BootstrapContext<ResearchCategory> context) {
        category(context, ModResearch.BASICS, "basics", 0);
        category(context, ModResearch.THAUMATURGY, "thaumaturgy", 1);
        category(context, ModResearch.ALCHEMY, "alchemy", 2);
        category(context, ModResearch.ARTIFICE, "artifice", 3);
        category(context, ModResearch.ELDRITCH, "eldritch", 5, "eldritch_minor");
    }

    public static void entries(BootstrapContext<ResearchEntry> context) {
        entry(context, "aspects", ModResearch.BASICS, ModItems.THAUMOMETER, 0, 0,
                AspectList.EMPTY, List.of(), true, NodeShape.MAJOR, 1, "thaumometer", "wooden_table",
                "scribing_tools", "scribing_tools_from_bottle", "scribing_tools_refill");

        entry(context, "researcher1", ModResearch.BASICS, ModItems.SCRIBING_TOOLS, 4, 1,
                AspectList.of(ModAspects.MIND, 3).add(ModAspects.SENSES, 3).add(ModAspects.ORDER, 3),
                List.of("aspects"), false, NodeShape.PLAIN, 1);
        entry(context, "researcher2", ModResearch.BASICS, ModItems.KNOWLEDGE_FRAGMENT, 3, 3,
                AspectList.of(ModAspects.MIND, 6).add(ModAspects.ORDER, 3).add(ModAspects.SENSES, 3)
                        .add(ModAspects.ENERGY, 3),
                List.of("researcher1"), false, NodeShape.SPECIAL, 2);
        entry(context, "enchantments", ModResearch.BASICS, net.minecraft.world.item.Items.ENCHANTED_BOOK, -2, -1,
                AspectList.EMPTY, List.of(), true, NodeShape.PLAIN, 1);
        entry(context, "amber", ModResearch.BASICS, ModItems.AMBER, -2, 1,
                AspectList.of(ModAspects.CRYSTAL, 2).add(ModAspects.TRAP, 2), List.of("aspects"), false, NodeShape.PLAIN, 1, "amber_from_ore_smelting", "amber_block_from_amber");
        entry(context, "quicksilver", ModResearch.ALCHEMY, ModItems.QUICKSILVER, 0, 1,
                AspectList.of(ModAspects.METAL, 3).add(ModAspects.EXCHANGE, 2), List.of("aspects"), false, NodeShape.PLAIN, 2, "quicksilver_from_raw_cinnabar_smelting", "quicksilver_from_shimmerleaf");
        entry(context, "vis_crystals", ModResearch.THAUMATURGY, ModItems.BALANCED_SHARD, 2, 1,
                AspectList.of(ModAspects.CRYSTAL, 4).add(ModAspects.AURA, 2), List.of("aspects"), false, NodeShape.SPECIAL, 2);
        entry(context, "greatwood", ModResearch.BASICS, ModBlocks.GREATWOOD.sapling(), -1, 2,
                AspectList.of(ModAspects.PLANT, 4).add(ModAspects.LIFE, 2), List.of("aspects"), false, NodeShape.PLAIN, 1, "greatwood_planks");
        entry(context, "silverwood", ModResearch.THAUMATURGY, ModBlocks.SILVERWOOD.sapling(), 1, 2,
                AspectList.of(ModAspects.PLANT, 4).add(ModAspects.AURA, 4), List.of("greatwood"), false, NodeShape.SPECIAL, 2, "silverwood_planks");
        entry(context, "warp", ModResearch.BASICS, Items.ENDER_PEARL, 0, 2, AspectList.EMPTY, List.of(), true,
                NodeShape.MAJOR, 1);

        entry(context, "wand", ModResearch.THAUMATURGY, ModItems.WAND, 3, 0,
                AspectList.EMPTY, List.of(), true, NodeShape.MAJOR, 1, "wand_cap_iron", "wand");
        entry(context, "arcane_workbench", ModResearch.THAUMATURGY, ModBlocks.ARCANE_WORKBENCH, 4, 1,
                AspectList.of(ModAspects.CRAFT, 4).add(ModAspects.AURA, 2), List.of("wand"), false, NodeShape.MAJOR, 2);

        entry(context, "wand_cap_gold", ModResearch.THAUMATURGY, ModItems.WAND_CAPS.get("gold"), 4, 3,
                AspectList.of(ModAspects.METAL, 3).add(ModAspects.GREED, 3).add(ModAspects.TOOL, 3),
                List.of("arcane_workbench"), false, NodeShape.PLAIN, 1, "wand_cap_gold");
        entry(context, "wand_cap_thaumium", ModResearch.THAUMATURGY, ModItems.WAND_CAPS.get("thaumium"), 6, 5,
                AspectList.of(ModAspects.METAL, 6).add(ModAspects.ENERGY, 6).add(ModAspects.TOOL, 3)
                        .add(ModAspects.AURA, 3),
                List.of("wand_cap_gold", "metallurgy", "infusion"), false, NodeShape.SPECIAL, 2,
                "wand_cap_thaumium_inert", "wand_cap_thaumium");

        entry(context, "wand_rod_greatwood", ModResearch.THAUMATURGY, ModItems.WAND_RODS.get("greatwood"), 2, 3,
                AspectList.of(ModAspects.TOOL, 3).add(ModAspects.PLANT, 6).add(ModAspects.ENERGY, 3),
                List.of("arcane_workbench", "greatwood"), false, NodeShape.PLAIN, 1, "wand_rod_greatwood");

        entry(context, "crucible", ModResearch.ALCHEMY, ModBlocks.CRUCIBLE, 0, 2,
                AspectList.EMPTY, List.of(), true, NodeShape.MAJOR, 1, "balanced_shard_from_air",
                "balanced_shard_from_fire", "balanced_shard_from_water", "balanced_shard_from_earth",
                "balanced_shard_from_order", "balanced_shard_from_entropy");
        entry(context, "metallurgy", ModResearch.ALCHEMY, ModItems.THAUMIUM_INGOT, -1, 3,
                AspectList.of(ModAspects.METAL, 3).add(ModAspects.MECHANISM, 3),
                List.of("crucible"), false, NodeShape.PLAIN, 1,
                "thaumium_ingot_from_iron");

        entry(context, "alumentum", ModResearch.ALCHEMY, ModItems.ALUMENTUM, -3, 2,
                AspectList.of(ModAspects.ENERGY, 3).add(ModAspects.FIRE, 1),
                List.of("crucible"), false, NodeShape.PLAIN, 1, "alumentum");
        entry(context, "nitor", ModResearch.ALCHEMY, ModBlocks.NITOR, -3, 4,
                AspectList.of(ModAspects.LIGHT, 3).add(ModAspects.FIRE, 1),
                List.of("crucible"), false, NodeShape.PLAIN, 1, "nitor");

        entry(context, "distillation", ModResearch.ALCHEMY, ModBlocks.ESSENTIA_SMELTER, 1, 4,
                AspectList.of(ModAspects.FIRE, 3).add(ModAspects.WATER, 3).add(ModAspects.CRAFT, 3),
                List.of("nitor", "alumentum"), false, NodeShape.MAJOR, 1, "filter", "essentia_smelter", "alembic");
        entry(context, "alchemical_duplication", ModResearch.ALCHEMY, net.minecraft.world.item.Items.GUNPOWDER, -3, 1,
                AspectList.of(ModAspects.MAGIC, 3).add(ModAspects.GREED, 3).add(ModAspects.CRAFT, 3),
                List.of("tallow"), false, NodeShape.PLAIN, 1, "gunpowder_duplication", "slime_ball_duplication", "glowstone_dust_duplication", "ink_sac_duplication", "prismarine_crystals_duplication", "prismarine_shard_duplication");
        entry(context, "alchemical_manufacture", ModResearch.ALCHEMY, net.minecraft.world.item.Items.CLAY_BALL, -3, 3,
                AspectList.of(ModAspects.WATER, 3).add(ModAspects.CRAFT, 6).add(ModAspects.ENERGY, 3),
                List.of("tallow"), false, NodeShape.PLAIN, 1, "clay_ball_from_dirt", "cobweb_from_string", "mossy_cobblestone_from_cobblestone", "ice_from_snow", "lava_bucket_from_bucket", "grass_block_from_dirt");
        entry(context, "entropic_processing", ModResearch.ALCHEMY, net.minecraft.world.item.Items.BONE_MEAL, -3, 0,
                AspectList.of(ModAspects.WATER, 3).add(ModAspects.ENTROPY, 6).add(ModAspects.ENERGY, 3),
                List.of("tallow"), false, NodeShape.PLAIN, 1, "bone_meal_from_bone", "blaze_powder_from_blaze_rod", "leather_from_rotten_flesh", "string_from_wool", "mycelium_from_dirt");
        entry(context, "pure_metal", ModResearch.ALCHEMY, ModItems.IRON_CLUSTER, -2, 3,
                AspectList.of(ModAspects.METAL, 3).add(ModAspects.ORDER, 3),
                List.of("metallurgy"), false, NodeShape.PLAIN, 1, "iron_cluster_from_ore", "gold_cluster_from_ore", "copper_cluster_from_ore", "cinnabar_cluster_from_ore");
        entry(context, "trans_metal", ModResearch.ALCHEMY, net.minecraft.world.item.Items.GOLD_NUGGET, -1, 4,
                AspectList.of(ModAspects.METAL, 3).add(ModAspects.EXCHANGE, 3).add(ModAspects.TAINT, 3),
                List.of("metallurgy"), false, NodeShape.PLAIN, 1, "iron_nugget_transmutation", "gold_nugget_transmutation");
        entry(context, "ethereal_bloom", ModResearch.ALCHEMY, ModBlocks.ETHEREAL_BLOOM, -4, 2,
                AspectList.of(ModAspects.LIGHT, 1).add(ModAspects.PLANT, 6).add(ModAspects.LIFE, 3)
                        .add(ModAspects.TAINT, 6), List.of("alchemical_manufacture"), false, NodeShape.PLAIN, 2,
                "ethereal_bloom");
        entry(context, "jar_void", ModResearch.ALCHEMY, ModBlocks.VOID_JAR, 0, 6,
                AspectList.of(ModAspects.WATER, 3).add(ModAspects.VOID, 6), List.of("jar_label"), false,
                NodeShape.PLAIN, 1, "void_jar");
        entry(context, "jar_label", ModResearch.ALCHEMY, ModBlocks.JAR, 0, 5,
                AspectList.EMPTY, List.of("distillation"), false, NodeShape.PLAIN, 1,
                "jar", "phial", "jar_label");
        entry(context, "tubes", ModResearch.ALCHEMY, ModBlocks.TUBE, 2, 5,
                AspectList.of(ModAspects.WATER, 3).add(ModAspects.EXCHANGE, 6),
                List.of("distillation"), false, NodeShape.PLAIN, 1, "tube", "tube_valve", "essentia_resonator");
        entry(context, "tube_filter", ModResearch.ALCHEMY, ModBlocks.TUBE_FILTER, 3, 6,
                AspectList.of(ModAspects.WATER, 3).add(ModAspects.EXCHANGE, 6).add(ModAspects.ORDER, 3),
                List.of("tubes"), false, NodeShape.PLAIN, 1,
                "tube_filter", "tube_restrict", "tube_oneway", "tube_buffer", "alchemical_construct");

        entry(context, "mirror", ModResearch.ARTIFICE, ModBlocks.MIRROR, -1, 9,
                AspectList.of(ModAspects.MOTION, 6).add(ModAspects.ELDRITCH, 3).add(ModAspects.DARKNESS, 3)
                        .add(ModAspects.CRYSTAL, 3),
                List.of("infusion"), false, NodeShape.PLAIN, 2, "mirror");
        entry(context, "mirror_hand", ModResearch.ARTIFICE, ModItems.HAND_MIRROR, -2, 10,
                AspectList.of(ModAspects.TOOL, 6).add(ModAspects.ELDRITCH, 3).add(ModAspects.CRYSTAL, 3)
                        .add(ModAspects.MOTION, 3),
                List.of("mirror"), false, NodeShape.PLAIN, 2, "hand_mirror");
        entry(context, "mirror_essentia", ModResearch.ARTIFICE, ModBlocks.MIRROR_ESSENTIA, 0, 10,
                AspectList.of(ModAspects.MOTION, 6).add(ModAspects.ELDRITCH, 3).add(ModAspects.WATER, 3)
                        .add(ModAspects.ENERGY, 3),
                List.of("mirror"), false, NodeShape.PLAIN, 2, "mirror_essentia");

        entry(context, "infernal_furnace", ModResearch.ARTIFICE, Blocks.NETHER_BRICKS, 4, -1,
                AspectList.of(ModAspects.FIRE, 6).add(ModAspects.METAL, 3).add(ModAspects.CRAFT, 3)
                        .add(ModAspects.AURA, 3),
                List.of("primal_charm", "nitor", "alumentum"), false, NodeShape.PLAIN, 2);

        entry(context, "arcane_bore", ModResearch.ARTIFICE, ModBlocks.ARCANE_BORE, -3, 8,
                AspectList.of(ModAspects.EARTH, 6).add(ModAspects.MOTION, 3).add(ModAspects.MECHANISM, 3)
                        .add(ModAspects.TOOL, 3),
                List.of("focus_excavation", "infusion"), false, NodeShape.PLAIN, 2, "arcane_bore",
                "arcane_bore_base");

        entry(context, "brain_jar", ModResearch.ARTIFICE, ModBlocks.BRAIN_JAR, -2, 2,
                AspectList.of(ModAspects.HUNGER, 3).add(ModAspects.MIND, 3).add(ModAspects.UNDEAD, 3).add(ModAspects.GREED, 3),
                List.of("infusion"), false, NodeShape.PLAIN, 2, "brain_jar");

        entry(context, "thaumatorium", ModResearch.ALCHEMY, ModBlocks.ALCHEMICAL_CONSTRUCT, 6, 8,
                AspectList.of(ModAspects.WATER, 3).add(ModAspects.ENERGY, 6).add(ModAspects.EXCHANGE, 3)
                        .add(ModAspects.CRAFT, 3),
                List.of("centrifuge"), false, NodeShape.PLAIN, 3, "mnemonic_matrix");

        entry(context, "centrifuge", ModResearch.ALCHEMY, ModBlocks.CENTRIFUGE, 5, 5,
                AspectList.of(ModAspects.TAINT, 3).add(ModAspects.ENERGY, 3).add(ModAspects.EXCHANGE, 3)
                        .add(ModAspects.CRAFT, 3),
                List.of("tube_filter"), false, NodeShape.PLAIN, 2, "centrifuge");
        entry(context, "crystallizer", ModResearch.ALCHEMY, ModBlocks.CRYSTALLIZER, 5, 6,
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.CRYSTAL, 5).add(ModAspects.EXCHANGE, 3)
                        .add(ModAspects.ENERGY, 5),
                List.of("tube_filter"), false, NodeShape.PLAIN, 1, "crystallizer");

        entry(context, "void_metal", ModResearch.ALCHEMY, ModItems.VOID_INGOT, -2, 4,
                AspectList.of(ModAspects.METAL, 3).add(ModAspects.ELDRITCH, 3).add(ModAspects.VOID, 5)
                        .add(ModAspects.TAINT, 3),
                List.of("metallurgy", "eldritch_minor"), false, NodeShape.SPECIAL, 2,
                "void_seed", "void_ingot", "wand_cap_void_inert", "wand_cap_void");

        entry(context, "thaumium_gear", ModResearch.ARTIFICE, ModItems.METAL_TOOLS.get("thaumium_pickaxe"),
                -1, 5, AspectList.of(ModAspects.METAL, 6).add(ModAspects.TOOL, 6).add(ModAspects.ARMOR, 4),
                List.of("metallurgy"), false, NodeShape.PLAIN, 2,
                "thaumium_pickaxe", "thaumium_axe", "thaumium_shovel", "thaumium_sword", "thaumium_hoe",
                "thaumium_helmet", "thaumium_chestplate", "thaumium_leggings", "thaumium_boots");
        entry(context, "void_gear", ModResearch.ARTIFICE, ModItems.METAL_TOOLS.get("void_pickaxe"),
                -3, 5, AspectList.of(ModAspects.VOID, 6).add(ModAspects.TOOL, 6).add(ModAspects.ARMOR, 4)
                        .add(ModAspects.ELDRITCH, 2),
                List.of("void_metal", "thaumium_gear"), false, NodeShape.PLAIN, 3,
                "void_pickaxe", "void_axe", "void_shovel", "void_sword", "void_hoe",
                "void_helmet", "void_chestplate", "void_leggings", "void_boots");

        entry(context, "infusion", ModResearch.THAUMATURGY, ModBlocks.INFUSION_MATRIX, 7, 2,
                AspectList.of(ModAspects.ENERGY, 6).add(ModAspects.MECHANISM, 3).add(ModAspects.CRAFT, 6),
                List.of("primal_charm", "distillation"), false, NodeShape.MAJOR, 2,
                "infusion_matrix", "arcane_pedestal");

        entry(context, "goggles", ModResearch.ARTIFICE, ModItems.GOGGLES, 5, 2,
                AspectList.of(ModAspects.SENSES, 3).add(ModAspects.AURA, 3).add(ModAspects.ENERGY, 3),
                List.of("arcane_workbench"), false, NodeShape.PLAIN, 1, "goggles_of_revealing");

        entry(context, "enchanted_fabric", ModResearch.ARTIFICE, ModItems.ENCHANTED_FABRIC, 6, 3,
                AspectList.EMPTY, List.of(), true, NodeShape.PLAIN, 1, "enchanted_fabric");
        entry(context, "robes", ModResearch.ARTIFICE, ModItems.ROBES.get("cloth_chest"), 7, 2,
                AspectList.of(ModAspects.CLOTH, 3).add(ModAspects.MAGIC, 3),
                List.of("enchanted_fabric"), false, NodeShape.PLAIN, 2,
                "cloth_chest", "cloth_legs", "cloth_boots");
        entry(context, "void_robes", ModResearch.ARTIFICE, ModItems.ROBES.get("void_robe_chest"), 8, 3,
                AspectList.of(ModAspects.ARMOR, 5).add(ModAspects.ELDRITCH, 3).add(ModAspects.CLOTH, 3).add(ModAspects.DARKNESS, 3).add(ModAspects.VOID, 5),
                List.of("void_metal", "enchanted_fabric", "eldritch_major"), false, NodeShape.SPECIAL, 2,
                "void_robe_helm", "void_robe_chest", "void_robe_legs");

        entry(context, "fortress_armour", ModResearch.ARTIFICE, ModItems.FORTRESS.get("fortress_chest"), 6, 5,
                AspectList.of(ModAspects.METAL, 3).add(ModAspects.ARMOR, 5).add(ModAspects.CRAFT, 5),
                List.of("metallurgy", "traveller_boots"), false, NodeShape.SPECIAL, 2,
                "fortress_helm", "fortress_chest", "fortress_legs", "helm_goggles",
                "mask_grinning_devil", "mask_angry_ghost", "mask_sipping_fiend");

        entry(context, "traveller_boots", ModResearch.ARTIFICE, ModItems.TRAVELLER_BOOTS, 7, 4,
                AspectList.of(ModAspects.MOTION, 3).add(ModAspects.EARTH, 3).add(ModAspects.FLIGHT, 3)
                        .add(ModAspects.WATER, 3),
                List.of("infusion"), false, NodeShape.PLAIN, 2, "traveller_boots");

        entry(context, "infusion_enchantment", ModResearch.THAUMATURGY, Items.ENCHANTED_BOOK, 9, 2,
                AspectList.of(ModAspects.MAGIC, 6).add(ModAspects.MIND, 3).add(ModAspects.WEAPON, 3).add(ModAspects.ARMOR, 3).add(ModAspects.TOOL, 3),
                List.of("brain_jar"), false, NodeShape.PLAIN, 3,
                "infusion_enchantment_repair", "infusion_enchantment_haste", "infusion_enchantment_protection",
                "infusion_enchantment_fire_protection", "infusion_enchantment_blast_protection",
                "infusion_enchantment_projectile_protection", "infusion_enchantment_feather_falling",
                "infusion_enchantment_respiration", "infusion_enchantment_aqua_affinity",
                "infusion_enchantment_thorns", "infusion_enchantment_sharpness", "infusion_enchantment_smite",
                "infusion_enchantment_bane_of_arthropods", "infusion_enchantment_knockback",
                "infusion_enchantment_fire_aspect", "infusion_enchantment_looting",
                "infusion_enchantment_efficiency", "infusion_enchantment_silk_touch",
                "infusion_enchantment_unbreaking", "infusion_enchantment_fortune", "infusion_enchantment_power",
                "infusion_enchantment_punch", "infusion_enchantment_flame", "infusion_enchantment_infinity");

        entry(context, "sceptre", ModResearch.THAUMATURGY, ModItems.PRIMAL_CHARM, 7, 5,
                AspectList.of(ModAspects.TOOL, 6).add(ModAspects.CRAFT, 6).add(ModAspects.PLANT, 6)
                        .add(ModAspects.ENERGY, 9),
                List.of("wand_rods"), false, NodeShape.PLAIN, 3, "arcane_sceptre");

        entry(context, "staff_greatwood", ModResearch.THAUMATURGY, ModItems.WAND_RODS.get("greatwood_staff"), 9, 5,
                AspectList.of(ModAspects.TOOL, 3).add(ModAspects.PLANT, 6).add(ModAspects.ENERGY, 3),
                List.of("wand_rods"), false, NodeShape.PLAIN, 1, "wand_rod_greatwood_staff");
        entry(context, "staves_primal", ModResearch.THAUMATURGY, ModItems.WAND_RODS.get("blaze_staff"), 10, 4,
                AspectList.of(ModAspects.TOOL, 3).add(ModAspects.AIR, 6).add(ModAspects.FIRE, 6)
                        .add(ModAspects.EARTH, 6).add(ModAspects.WATER, 6).add(ModAspects.ORDER, 6)
                        .add(ModAspects.ENTROPY, 6).add(ModAspects.ENERGY, 3),
                List.of("wand_rods", "staff_greatwood", "infusion"), false, NodeShape.PLAIN, 3,
                "wand_rod_reed_staff", "wand_rod_blaze_staff", "wand_rod_obsidian_staff", "wand_rod_ice_staff",
                "wand_rod_quartz_staff", "wand_rod_bone_staff");
        entry(context, "staff_silverwood", ModResearch.THAUMATURGY, ModItems.WAND_RODS.get("silverwood_staff"), 9, 6,
                AspectList.of(ModAspects.TOOL, 6).add(ModAspects.PLANT, 6).add(ModAspects.ENERGY, 9),
                List.of("wand_rods", "staff_greatwood"), false, NodeShape.PLAIN, 3, "wand_rod_silverwood_staff");

        entry(context, "wand_rods", ModResearch.THAUMATURGY, ModItems.WAND_RODS.get("silverwood"), 8, 4,
                AspectList.eachPrimal(6).add(ModAspects.TOOL, 3).add(ModAspects.ENERGY, 3),
                List.of("wand_rod_greatwood", "infusion", "silverwood"), false, NodeShape.PLAIN, 3,
                "wand_rod_obsidian", "wand_rod_ice", "wand_rod_quartz", "wand_rod_reed",
                "wand_rod_blaze", "wand_rod_bone", "wand_rod_silverwood");

        entry(context, "focal_manipulator", ModResearch.THAUMATURGY, ModBlocks.FOCAL_MANIPULATOR, 2, 5,
                AspectList.of(ModAspects.ENERGY, 5).add(ModAspects.TOOL, 8).add(ModAspects.CRAFT, 5)
                        .add(ModAspects.CRYSTAL, 5),
                List.of("focus_fire"), false, NodeShape.MAJOR, 2, "focal_manipulator");

        entry(context, "elemental_tools", ModResearch.ARTIFICE, ModItems.ELEMENTAL_TOOLS.get("elemental_axe"), 4, 6,
                AspectList.of(ModAspects.TOOL, 6).add(ModAspects.WEAPON, 6).add(ModAspects.AIR, 3)
                        .add(ModAspects.FIRE, 3).add(ModAspects.WATER, 3).add(ModAspects.EARTH, 3)
                        .add(ModAspects.ORDER, 3).add(ModAspects.ENTROPY, 3),
                List.of("thaumium_gear", "infusion", "vis_crystals"), false, NodeShape.PLAIN, 2,
                "elemental_axe", "elemental_pickaxe", "elemental_sword", "elemental_shovel", "elemental_hoe");
        hidden(context, "eldritch_minor", ModResearch.ELDRITCH, ModItems.VOID_SEED, 1, 0, NodeShape.SPECIAL);
        hidden(context, "eldritch_major", ModResearch.ELDRITCH, net.minecraft.world.item.Items.ENDER_EYE, -1, 0,
                NodeShape.SPECIAL);
        entry(context, "oculus", ModResearch.ELDRITCH, ModItems.ELDRITCH_EYE, -2, 3,
                AspectList.of(ModAspects.MIND, 3).add(ModAspects.DARKNESS, 3).add(ModAspects.EXCHANGE, 3)
                        .add(ModAspects.MOTION, 6).add(ModAspects.ELDRITCH, 6),
                List.of("crimson", "eldritch_major"), false, NodeShape.SPECIAL, 1, "eldritch_eye");
        entry(context, "banners", ModResearch.ARTIFICE, ModItems.BANNER, 0, -5, AspectList.EMPTY, List.of(), true,
                NodeShape.PLAIN, 1);

        hidden(context, "crimson", ModResearch.ELDRITCH, ModItems.CRIMSON_RITES, 0, 2, NodeShape.SPECIAL);
        hidden(context, "enter_outer", ModResearch.ELDRITCH, ModItems.RUNED_TABLET, -3, 5, NodeShape.SPECIAL);
        entry(context, "outer_revelations", ModResearch.ELDRITCH, ModItems.RUNED_TABLET, -4, 5, AspectList.EMPTY,
                List.of("enter_outer"), false, NodeShape.SPECIAL, 1);
        entry(context, "primordial_pearl", ModResearch.ELDRITCH, ModItems.PRIMORDIAL_PEARL, 2, 3,
                AspectList.of(ModAspects.ENERGY, 9).add(ModAspects.ELDRITCH, 9).add(ModAspects.ORDER, 9),
                List.of("eldritch_minor"), false, NodeShape.PLAIN, 2);

        entry(context, "primal_crusher", ModResearch.ELDRITCH, ModItems.PRIMAL_CRUSHER, 1, 5,
                AspectList.of(ModAspects.MINE, 6).add(ModAspects.TOOL, 6).add(ModAspects.ENTROPY, 6).add(ModAspects.VOID, 6).add(ModAspects.WEAPON, 6).add(ModAspects.ELDRITCH, 6).add(ModAspects.GREED, 6),
                List.of("primordial_pearl"), false, NodeShape.SPECIAL, 2, "primal_crusher");

        entry(context, "primal_charm", ModResearch.ARTIFICE, ModItems.PRIMAL_CHARM, 0, 1,
                AspectList.EMPTY, List.of(), true, NodeShape.MAJOR, 1,
                "primal_charm", "mundane_amulet", "mundane_ring", "mundane_belt", "mirrored_glass");
        entry(context, "runic_shielding", ModResearch.ARTIFICE, ModItems.RUNIC_AMULET, -3, 6,
                AspectList.of(ModAspects.ARMOR, 6).add(ModAspects.AIR, 3).add(ModAspects.MAGIC, 3).add(ModAspects.ENERGY, 3).add(ModAspects.MIND, 3),
                List.of("infusion"), false, NodeShape.PLAIN, 3, "runic_ring", "runic_amulet", "runic_girdle");
        entry(context, "runic_special", ModResearch.ARTIFICE, ModItems.CHARGED_RUNIC_RING, -2, 7,
                AspectList.of(ModAspects.ORDER, 3).add(ModAspects.ARMOR, 3).add(ModAspects.ENERGY, 6),
                List.of("runic_shielding"), false, NodeShape.PLAIN, 2, "charged_runic_ring", "revitalizing_runic_ring",
                "kinetic_runic_girdle", "emergency_runic_amulet");
        entry(context, "runic_augmentation", ModResearch.ARTIFICE, ModItems.SALIS_MUNDUS, -4, 7,
                AspectList.of(ModAspects.MAGIC, 3).add(ModAspects.ARMOR, 3).add(ModAspects.EXCHANGE, 4).add(ModAspects.GREED, 4),
                List.of("runic_shielding"), false, NodeShape.PLAIN, 1, "runic_augmentation");
        entry(context, "thaumostatic_girdle", ModResearch.ARTIFICE, ModItems.THAUMOSTATIC_GIRDLE, -2, 0,
                AspectList.of(ModAspects.FLIGHT, 6).add(ModAspects.AIR, 3).add(ModAspects.MOTION, 6),
                List.of("thaumostatic_harness"), false, NodeShape.PLAIN, 3, "thaumostatic_girdle");
        entry(context, "vis_amulet", ModResearch.THAUMATURGY, ModItems.VIS_AMULET, 7, 0,
                AspectList.of(ModAspects.AURA, 3).add(ModAspects.ENERGY, 9).add(ModAspects.VOID, 3),
                List.of("recharge_pedestal", "infusion"), false, NodeShape.PLAIN, 2, "vis_amulet");
        entry(context, "arcane_lamp", ModResearch.ARTIFICE, ModBlocks.ARCANE_LAMP, 0, -1,
                AspectList.of(ModAspects.LIGHT, 3).add(ModAspects.SENSES, 3).add(ModAspects.DARKNESS, 3),
                List.of("primal_charm", "nitor"), false, NodeShape.PLAIN, 1, "arcane_lamp");
        entry(context, "growth_lamp", ModResearch.ARTIFICE, ModBlocks.GROWTH_LAMP, -1, -2,
                AspectList.of(ModAspects.LIGHT, 3).add(ModAspects.PLANT, 6).add(ModAspects.LIFE, 3)
                        .add(ModAspects.TOOL, 3),
                List.of("arcane_lamp"), false, NodeShape.PLAIN, 2, "growth_lamp");
        entry(context, "fertility_lamp", ModResearch.ARTIFICE, ModBlocks.FERTILITY_LAMP, 1, -2,
                AspectList.of(ModAspects.BEAST, 6).add(ModAspects.LIFE, 6).add(ModAspects.LIGHT, 3),
                List.of("arcane_lamp"), false, NodeShape.PLAIN, 2, "fertility_lamp");
        entry(context, "hungry_chest", ModResearch.ARTIFICE, ModBlocks.HUNGRY_CHEST, 3, -1,
                AspectList.of(ModAspects.HUNGER, 3).add(ModAspects.VOID, 3),
                List.of(), false, NodeShape.PLAIN, 1, "hungry_chest");

        entry(context, "node_stabilizer", ModResearch.THAUMATURGY, ModBlocks.NODE_STABILIZER, 9, 0,
                AspectList.of(ModAspects.AURA, 6).add(ModAspects.MOTION, 6).add(ModAspects.MECHANISM, 3)
                        .add(ModAspects.TRAP, 8),
                List.of(), false, NodeShape.PLAIN, 3, "node_stabilizer");
        entry(context, "focus_pouch", ModResearch.THAUMATURGY, ModItems.FOCUS_POUCH, 2, 0,
                AspectList.of(ModAspects.VOID, 6).add(ModAspects.TOOL, 3),
                List.of("wand"), false, NodeShape.PLAIN, 1, "focus_pouch");
        entry(context, "node_tapper1", ModResearch.THAUMATURGY, ModItems.WAND, 4, 0,
                AspectList.of(ModAspects.AURA, 6).add(ModAspects.ENERGY, 3).add(ModAspects.MOTION, 3)
                        .add(ModAspects.EXCHANGE, 3), List.of("wand"), false, NodeShape.MAJOR, 2);
        entry(context, "node_tapper2", ModResearch.THAUMATURGY, ModItems.WAND_RODS.get("greatwood"), 6, -1,
                AspectList.of(ModAspects.AURA, 6).add(ModAspects.ENERGY, 3).add(ModAspects.MOTION, 3)
                        .add(ModAspects.EXCHANGE, 3), List.of("node_tapper1"), false, NodeShape.MAJOR, 2);
        entry(context, "aura_preserve", ModResearch.THAUMATURGY, ModItems.BALANCED_SHARD, 4, -2,
                AspectList.of(ModAspects.AURA, 6).add(ModAspects.ENERGY, 3).add(ModAspects.ARMOR, 3)
                        .add(ModAspects.EXCHANGE, 3), List.of("node_tapper1"), false, NodeShape.MAJOR, 2);

        entry(context, "recharge_pedestal", ModResearch.THAUMATURGY, ModBlocks.RECHARGE_PEDESTAL, 6, 1,
                AspectList.of(ModAspects.AURA, 6).add(ModAspects.ENERGY, 3).add(ModAspects.EXCHANGE, 3),
                List.of("infusion"), false, NodeShape.PLAIN, 2, "recharge_pedestal");

        entry(context, "bath_salts", ModResearch.ALCHEMY, ModItems.BATH_SALTS, -1, 1,
                AspectList.of(ModAspects.MIND, 3).add(ModAspects.AURA, 3).add(ModAspects.ORDER, 3)
                        .add(ModAspects.LIFE, 3),
                List.of("alchemical_manufacture"), false, NodeShape.PLAIN, 2, "bath_salts");
        entry(context, "tallow", ModResearch.ALCHEMY, ModItems.TALLOW, -2, 2,
                AspectList.of(ModAspects.BEAST, 3).add(ModAspects.FIRE, 1), List.of("crucible"), false,
                NodeShape.PLAIN, 1, "tallow", "tallow_candle");
        entry(context, "thaumostatic_harness", ModResearch.ARTIFICE, ModItems.THAUMOSTATIC_HARNESS, -3, -1,
                AspectList.of(ModAspects.FLIGHT, 6).add(ModAspects.AIR, 6).add(ModAspects.MECHANISM, 3),
                List.of("levitator", "recharge_pedestal", "infusion"), false, NodeShape.SPECIAL, 3,
                "thaumostatic_harness");
        entry(context, "bone_bow", ModResearch.ARTIFICE, ModItems.BONE_BOW, -4, -1,
                AspectList.of(ModAspects.WEAPON, 3).add(ModAspects.AIR, 3).add(ModAspects.MOTION, 3),
                List.of("arcane_workbench"), false, NodeShape.PLAIN, 1, "bone_bow");
        entry(context, "primal_arrows", ModResearch.ARTIFICE,
                ModItems.PRIMAL_ARROWS.get(CrystalType.FIRE), -4, 0,
                AspectList.of(ModAspects.WEAPON, 3).add(ModAspects.AIR, 3).add(ModAspects.FIRE, 3).add(ModAspects.WATER, 3).add(ModAspects.EARTH, 3).add(ModAspects.ORDER, 3).add(ModAspects.ENTROPY, 3),
                List.of("arcane_workbench"), false, NodeShape.PLAIN, 2, "primal_arrow_air", "primal_arrow_fire",
                "primal_arrow_water", "primal_arrow_earth", "primal_arrow_order", "primal_arrow_entropy");
        entry(context, "bottle_taint", ModResearch.ALCHEMY, ModItems.BOTTLE_TAINT, -4, 1,
                AspectList.of(ModAspects.TAINT, 5).add(ModAspects.ENERGY, 3).add(ModAspects.ENTROPY, 3)
                        .add(ModAspects.WATER, 1),
                List.of("entropic_processing"), false, NodeShape.PLAIN, 2, "bottle_taint");
        entry(context, "liquid_death", ModResearch.ALCHEMY, ModItems.LIQUID_DEATH_BUCKET, -4, 3,
                AspectList.of(ModAspects.DEATH, 5).add(ModAspects.ENTROPY, 5).add(ModAspects.WATER, 1),
                List.of("entropic_processing"), false, NodeShape.PLAIN, 2, "liquid_death");
        entry(context, "sanity_soap", ModResearch.ALCHEMY, ModItems.SANITY_SOAP, -1, -1,
                AspectList.of(ModAspects.MIND, 5).add(ModAspects.ORDER, 5).add(ModAspects.LIFE, 5)
                        .add(ModAspects.ELDRITCH, 5),
                List.of("bath_salts"), false, NodeShape.PLAIN, 1, "sanity_soap");
        entry(context, "sanity_check", ModResearch.ELDRITCH, ModItems.SANITY_CHECKER, 3, -1,
                AspectList.of(ModAspects.MIND, 5).add(ModAspects.ELDRITCH, 3).add(ModAspects.SENSES, 5),
                List.of("eldritch_minor", "infusion"), false, NodeShape.PLAIN, 1, "sanity_checker");
        entry(context, "sinister_stone", ModResearch.ELDRITCH, ModItems.SINISTER_STONE, -1, 4,
                AspectList.of(ModAspects.SENSES, 3).add(ModAspects.DARKNESS, 3).add(ModAspects.ELDRITCH, 3)
                        .add(ModAspects.AURA, 3),
                List.of("goggles", "infusion", "oculus"), false, NodeShape.PLAIN, 1, "sinister_stone");
        foci(context);
        entry(context, "spa", ModResearch.ALCHEMY, ModBlocks.SPA, -2, 0,
                AspectList.of(ModAspects.WATER, 3).add(ModAspects.MECHANISM, 3).add(ModAspects.ORDER, 3),
                List.of("bath_salts"), false, NodeShape.PLAIN, 1, "spa");

        entry(context, "levitator", ModResearch.ARTIFICE, ModBlocks.LEVITATOR, -1, 0,
                AspectList.of(ModAspects.MOTION, 3).add(ModAspects.FLIGHT, 3).add(ModAspects.AIR, 3),
                List.of("primal_charm", "nitor"), false, NodeShape.PLAIN, 1, "levitator");
        entry(context, "arcane_ear", ModResearch.ARTIFICE, ModBlocks.ARCANE_EAR, 6, 0,
                AspectList.of(ModAspects.SENSES, 3).add(ModAspects.MECHANISM, 3).add(ModAspects.AIR, 3),
                List.of("goggles"), false, NodeShape.PLAIN, 1, "arcane_ear");

        entry(context, "bellows", ModResearch.ARTIFICE, ModBlocks.BELLOWS, 2, 0,
                AspectList.of(ModAspects.AIR, 6).add(ModAspects.MECHANISM, 3).add(ModAspects.MOTION, 3),
                List.of("primal_charm"), false, NodeShape.PLAIN, 1, "bellows");

        entry(context, "barrier_stone", ModResearch.ARTIFICE, ModBlocks.BARRIER_STONE, 3, 3,
                AspectList.of(ModAspects.EARTH, 3).add(ModAspects.ENTROPY, 3).add(ModAspects.MOTION, 3),
                List.of("arcane_stone"), false, NodeShape.PLAIN, 1, "barrier_stone");
        entry(context, "travel_stone", ModResearch.ARTIFICE, ModBlocks.TRAVEL_STONE, 4, 3,
                AspectList.of(ModAspects.EARTH, 3).add(ModAspects.AIR, 3).add(ModAspects.MOTION, 3),
                List.of("arcane_stone"), false, NodeShape.PLAIN, 1, "travel_stone");
        entry(context, "arcane_stone", ModResearch.ARTIFICE, ModBlocks.ARCANE_STONE, 3, 2,
                AspectList.EMPTY, List.of(), true, NodeShape.PLAIN, 1, "arcane_stone",
                "arcane_stone_bricks_from_arcane_stone");
    }

    private static void category(BootstrapContext<ResearchCategory> context, ResourceKey<ResearchCategory> key,
            String name, int order) {
        category(context, key, name, order, null);
    }

    private static void category(BootstrapContext<ResearchCategory> context, ResourceKey<ResearchCategory> key,
            String name, int order, String unlockedBy) {
        context.register(key, new ResearchCategory(Alchemia.id("textures/gui/research_category/" + name + ".png"),
                Alchemia.id("textures/gui/research_background/" + name + ".png"), order,
                java.util.Optional.ofNullable(unlockedBy).map(Alchemia::id)));
    }

    private static void foci(BootstrapContext<ResearchEntry> context) {
        focus(context, "fire", 3, 7, AspectList.of(ModAspects.FIRE, 6).add(ModAspects.AIR, 3)
                .add(ModAspects.ENERGY, 3), List.of("wand"), 1);
        focus(context, "shock", 4, 6, AspectList.of(ModAspects.AIR, 6).add(ModAspects.FIRE, 3)
                .add(ModAspects.ENERGY, 3), List.of("focus_fire"), 1);
        focus(context, "frost", 5, 7, AspectList.of(ModAspects.WATER, 6).add(ModAspects.COLD, 3)
                .add(ModAspects.ENERGY, 3), List.of("focus_fire"), 1);
        focus(context, "excavation", 5, 8, AspectList.of(ModAspects.EARTH, 6).add(ModAspects.ENTROPY, 3)
                .add(ModAspects.ENERGY, 3), List.of("focus_fire"), 2);
        focus(context, "trade", 4, 9, AspectList.of(ModAspects.EXCHANGE, 6).add(ModAspects.EARTH, 3)
                .add(ModAspects.ENERGY, 3), List.of("focus_fire"), 2);
        focus(context, "hole", 5, 10, AspectList.of(ModAspects.MOTION, 3).add(ModAspects.ENTROPY, 3)
                .add(ModAspects.ELDRITCH, 6).add(ModAspects.AIR, 3),
                List.of("focus_trade", "focus_excavation", "infusion"), 2);
        focus(context, "hellbat", 1, 7, AspectList.of(ModAspects.MOTION, 3).add(ModAspects.BEAST, 6)
                .add(ModAspects.FIRE, 3).add(ModAspects.ENERGY, 3), List.of("focus_fire", "infusion"), 2);
        entry(context, "vampire_bats", ModResearch.THAUMATURGY, ModItems.FOCI.get("hellbat"), 0, 8,
                AspectList.of(ModAspects.HUNGER, 5).add(ModAspects.LIFE, 5).add(ModAspects.MAGIC, 5),
                List.of("focus_hellbat", "focal_manipulator"), false, NodeShape.PLAIN, 1);
        entry(context, "staff_primal", ModResearch.ELDRITCH, ModItems.WAND_RODS.get("primal_staff"), 6, 2,
                AspectList.of(ModAspects.AIR, 9).add(ModAspects.EARTH, 9).add(ModAspects.FIRE, 9)
                        .add(ModAspects.WATER, 9).add(ModAspects.ORDER, 9).add(ModAspects.ENTROPY, 9)
                        .add(ModAspects.TOOL, 9).add(ModAspects.ENERGY, 12),
                List.of("focus_primal"), false, NodeShape.PLAIN, 3, "wand_rod_primal_staff");
        entry(context, "focus_primal", ModResearch.ELDRITCH, ModItems.FOCI.get("primal"), 3, 1,
                AspectList.of(ModAspects.AIR, 6).add(ModAspects.WATER, 6).add(ModAspects.FIRE, 6)
                        .add(ModAspects.EARTH, 6).add(ModAspects.ORDER, 6).add(ModAspects.ENTROPY, 6)
                        .add(ModAspects.ENERGY, 6),
                List.of("eldritch_minor"), false, NodeShape.PLAIN, 2, "focus_primal");
    }

    private static void focus(BootstrapContext<ResearchEntry> context, String name, int column, int row,
            AspectList requirements, List<String> parents, int complexity) {
        entry(context, "focus_" + name, ModResearch.THAUMATURGY, ModItems.FOCI.get(name), column, row, requirements,
                parents, false, name.equals("fire") ? NodeShape.MAJOR : NodeShape.PLAIN, complexity, "focus_" + name);
    }

    private static ResearchPage construct(AspectList cost, int wide, int tall, int deep, String gate,
            ItemLike... blocks) {
        return new ResearchPage.Construct(cost, wide, tall, deep,
                java.util.Arrays.stream(blocks).map(block -> BuiltInRegistries.ITEM.getKey(block.asItem())).toList(),
                java.util.Optional.ofNullable(gate).map(Alchemia::id));
    }

    private static List<ResearchPage> altar(ItemLike stone, ItemLike pedestal, AspectList cost, String gate) {
        ItemLike air = Items.AIR;
        return List.of(construct(cost, 3, 3, 3, gate,
                air, air, air, air, ModBlocks.INFUSION_MATRIX.get(), air, air, air, air,
                stone, air, stone, air, air, air, stone, air, stone,
                stone, air, stone, air, pedestal, air, stone, air, stone));
    }

    // original's compound recipes, with the vis a wand spends to finish them
    private static java.util.Map<String, List<ResearchPage>> constructs() {
        ItemLike air = Items.AIR;
        ItemLike brick = Blocks.NETHER_BRICKS;
        ItemLike rock = Blocks.OBSIDIAN;
        AspectList altarCost = AspectList.eachPrimal(75);
        List<ResearchPage> altars = new java.util.ArrayList<>();
        altars.addAll(altar(ModBlocks.ARCANE_STONE.get(), ModBlocks.ARCANE_PEDESTAL.get(), altarCost, null));
        return java.util.Map.of(
                "aspects", List.of(
                        construct(AspectList.EMPTY, 1, 2, 1, null, ModItems.WAND.get(), Blocks.BOOKSHELF),
                        construct(AspectList.EMPTY, 1, 2, 1, null, ModItems.SCRIBING_TOOLS.get(),
                                ModBlocks.WOODEN_TABLE.get())),
                "arcane_workbench", List.of(construct(AspectList.EMPTY, 1, 2, 1, null, ModItems.WAND.get(),
                        ModBlocks.WOODEN_TABLE.get())),
                "crucible", List.of(construct(AspectList.EMPTY, 1, 2, 1, null, ModItems.WAND.get(), Blocks.CAULDRON)),
                "infernal_furnace", List.of(construct(AspectList.of(ModAspects.FIRE, 50).add(ModAspects.EARTH, 50),
                        3, 3, 3, null,
                        brick, rock, brick, rock, air, rock, brick, rock, brick,
                        brick, rock, brick, rock, Items.LAVA_BUCKET, Blocks.IRON_BARS, brick, rock, brick,
                        brick, rock, brick, rock, rock, rock, brick, rock, brick)),
                "infusion", altars,
                "thaumatorium", List.of(construct(AspectList.of(ModAspects.FIRE, 50).add(ModAspects.ORDER, 100)
                        .add(ModAspects.WATER, 100), 1, 3, 1, null, ModBlocks.ALCHEMICAL_CONSTRUCT.get(),
                        ModBlocks.ALCHEMICAL_CONSTRUCT.get(), ModBlocks.CRUCIBLE.get())));
    }

    private static List<ResearchPage> pages(String name, String... recipes) {
        List<ResearchPage> pages = new java.util.ArrayList<>();
        pages.add(new ResearchPage.Text("research." + Alchemia.MODID + "." + name + ".page"));
        pages.addAll(constructs().getOrDefault(name, List.of()));
        for (String recipe : recipes) {
            pages.add(new ResearchPage.Recipe(Alchemia.id(recipe)));
        }
        return List.copyOf(pages);
    }

    private static void entry(BootstrapContext<ResearchEntry> context, String name, ResourceKey<ResearchCategory> category,
            ItemLike icon, int column, int row, AspectList requirements, List<String> parents, boolean autoUnlock,
            NodeShape shape, int complexity, String... recipes) {
        register(context, name, category, icon, column, row, requirements, parents, autoUnlock, shape, complexity,
                false, recipes);
    }

    private static void hidden(BootstrapContext<ResearchEntry> context, String name,
            ResourceKey<ResearchCategory> category, ItemLike icon, int column, int row, NodeShape shape,
            String... recipes) {
        register(context, name, category, icon, column, row, AspectList.EMPTY, List.of(), false, shape, 1, true,
                recipes);
    }

    private static final java.util.Map<String, Integer> WARP = java.util.Map.ofEntries(
            java.util.Map.entry("focus_hellbat", 2), java.util.Map.entry("vampire_bats", 2),
            java.util.Map.entry("infernal_furnace", 2), java.util.Map.entry("brain_jar", 3),
            java.util.Map.entry("crimson", 3),
            java.util.Map.entry("oculus", 6), java.util.Map.entry("sinister_stone", 2),
            java.util.Map.entry("focus_primal", 2), java.util.Map.entry("liquid_death", 3),
            // original's value
            java.util.Map.entry("bottle_taint", 1), java.util.Map.entry("researcher2", 1),
            java.util.Map.entry("staff_primal", 3));
    private static final java.util.Set<String> CONCEALED = java.util.Set.of("focus_hole", "focus_hellbat",
            "thaumostatic_harness", "mirror", "growth_lamp", "fertility_lamp", "bone_bow",
            "primal_arrows", "brain_jar", "liquid_death", "bottle_taint", "ethereal_bloom",
            "bath_salts", "jar_label", "oculus", "sinister_stone", "primal_crusher", "void_robes",
            "focus_primal", "staff_primal", "primordial_pearl", "outer_revelations");

    // original's secondary research, bought with levels
    private static final java.util.Set<String> SECONDARY = java.util.Set.of("vampire_bats", "focus_pouch",
            "staves_primal", "staff_silverwood", "thaumostatic_girdle", "bellows", "runic_special", "mirror_hand", "mirror_essentia",
            "arcane_lamp", "alchemical_duplication", "alchemical_manufacture",
            "entropic_processing", "spa", "jar_void", "tubes", "tube_filter", "hungry_chest",
            "outer_revelations");

    private static final java.util.Map<String, List<String>> CLUES = java.util.Map.ofEntries(
            java.util.Map.entry("focus_hellbat", List.of(Clues.BAT.getPath())),
            java.util.Map.entry("thaumostatic_harness", List.of("volatus")),
            java.util.Map.entry("mirror", List.of(Clues.TELEPORT.getPath())),
            java.util.Map.entry("growth_lamp", List.of("lux", "messis")),
            java.util.Map.entry("fertility_lamp", List.of("lux", "victus")),
            java.util.Map.entry("bone_bow", List.of(Clues.BONE.getPath(), Clues.BOW.getPath())),
            java.util.Map.entry("primal_arrows", List.of(Clues.ARROW.getPath())),
            java.util.Map.entry("brain_jar", List.of(Clues.BRAIN.getPath())),
            java.util.Map.entry("liquid_death", List.of("mortuus", "venenum")),
            java.util.Map.entry("bottle_taint", List.of("vitium")),
            java.util.Map.entry("ethereal_bloom", List.of("vitium")),
            java.util.Map.entry("bath_salts", List.of(Clues.BATH_SALTS.getPath())),
            java.util.Map.entry("staff_primal", List.of("staff_silverwood", "staves_primal")),
            java.util.Map.entry("levitator", List.of("volatus")),
            java.util.Map.entry("arcane_lamp", List.of("lux")),
            java.util.Map.entry("fortress_armour", List.of("tutamen")),
            java.util.Map.entry("primordial_pearl", List.of(Clues.PRIMORDIAL_PEARL.getPath())),
            java.util.Map.entry("outer_revelations", List.of(Clues.OUTER_BOSS.getPath(), Clues.OUTER_MOB.getPath(),
                    Clues.ANCIENT_STONE.getPath(), Clues.ELDRITCH_STONE.getPath(), Clues.GLYPHED_STONE.getPath())));

    private static final java.util.Map<String, List<String>> HIDDEN_PARENTS = java.util.Map.of(
            "focal_manipulator", List.of("focus_frost", "focus_shock", "focus_trade", "focus_excavation"),
            "growth_lamp", List.of("infusion"),
            "fertility_lamp", List.of("infusion"),
            "primal_crusher", List.of("void_metal", "elemental_tools"));

    private static final java.util.Map<String, List<String>> SIBLINGS = java.util.Map.of(
            "crimson", List.of("eldritch_minor"),
            "distillation", List.of("jar_label"));

    private static void register(BootstrapContext<ResearchEntry> context, String name,
            ResourceKey<ResearchCategory> category, ItemLike icon, int column, int row, AspectList requirements,
            List<String> parents, boolean autoUnlock, NodeShape shape, int complexity, boolean hidden,
            String... recipes) {
        context.register(ResourceKey.create(ModResearch.ENTRY_KEY, Alchemia.id(name)),
                new ResearchEntry(category, requirements, column, row,
                        BuiltInRegistries.ITEM.wrapAsHolder(icon.asItem()),
                        parents.stream().map(Alchemia::id).toList(),
                        pages(name, recipes),
                        autoUnlock, shape, complexity, hidden || CONCEALED.contains(name), WARP.getOrDefault(name, 0),
                        SIBLINGS.getOrDefault(name, List.of()).stream().map(Alchemia::id).toList(),
                        CLUES.getOrDefault(name, List.of()).stream().map(Alchemia::id).toList(),
                        HIDDEN_PARENTS.getOrDefault(name, List.of()).stream().map(Alchemia::id).toList(),
                        SECONDARY.contains(name)));
    }
}
