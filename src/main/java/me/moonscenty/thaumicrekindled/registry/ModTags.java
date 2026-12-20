package me.moonscenty.thaumicrekindled.registry;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public class ModTags {
    public static class Blocks {
        public static final TagKey<Block> ELDRITCH_STONEWORK = mod("eldritch_stonework");
        // original blockEldritch, every meta
        public static final TagKey<Block> ELDRITCH = mod("eldritch");
        public static final TagKey<Block> PORTABLE_HOLE_BLACKLIST = mod("portable_hole_blacklist");
        public static final TagKey<Block> CRYSTALS = mod("crystals");

        public static final TagKey<Block> CINDERPEARL_PLACEABLE = mod("cinderpearl_placeable");
        public static final TagKey<Block> SHIMMERLEAF_GROUND = mod("shimmerleaf_ground");

        public static final TagKey<Block> TAINT = mod("taint");
        // original blockTaint: crust, soil and flesh
        public static final TagKey<Block> TAINT_GROUND = mod("taint_ground");
        public static final TagKey<Block> TAINT_ROTS_TO_SOIL = mod("taint_rots_to_soil");
        public static final TagKey<Block> TAINT_ROTS_TO_CRUST = mod("taint_rots_to_crust");

        public static final TagKey<Block> HEATS_CRUCIBLE = mod("heats_crucible");

        public static final TagKey<Block> STABILISES_INFUSION = mod("stabilises_infusion");

        public static final TagKey<Block> MINEABLE_PRIMAL_CRUSHER = mod("mineable/primal_crusher");

        public static final TagKey<Block> ORES_AMBER = common("ores/amber");
        public static final TagKey<Block> ORES_CINNABAR = common("ores/cinnabar");

        public static final TagKey<Block> STORAGE_BLOCKS_AMBER = common("storage_blocks/amber");
        public static final TagKey<Block> STORAGE_BLOCKS_THAUMIUM = common("storage_blocks/thaumium");

        private static TagKey<Block> mod(String path) {
            return TagKey.create(Registries.BLOCK, ThaumicRekindled.id(path));
        }

        private static TagKey<Block> common(String path) {
            return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", path));
        }
    }

    public static class Entities {
        public static final TagKey<net.minecraft.world.entity.EntityType<?>> CHAMPION_CANDIDATES =
                TagKey.create(Registries.ENTITY_TYPE, ThaumicRekindled.id("champion_candidates"));
    }

    public static class Biomes {
        public static final TagKey<Biome> HAS_ANGRY_ZOMBIES = TagKey.create(Registries.BIOME, ThaumicRekindled.id("has_angry_zombies"));
        public static final TagKey<Biome> HAS_GREATWOOD = TagKey.create(Registries.BIOME, ThaumicRekindled.id("has_greatwood"));
        public static final TagKey<Biome> HAS_SOME_GREATWOOD = TagKey.create(Registries.BIOME, ThaumicRekindled.id("has_some_greatwood"));
        public static final TagKey<Biome> HAS_LITTLE_GREATWOOD = TagKey.create(Registries.BIOME, ThaumicRekindled.id("has_little_greatwood"));
        public static final TagKey<Biome> HAS_ORES = TagKey.create(Registries.BIOME, ThaumicRekindled.id("has_ores"));
        public static final TagKey<Biome> HAS_NODES = TagKey.create(Registries.BIOME, ThaumicRekindled.id("has_nodes"));
        public static final TagKey<Biome> HAS_PECHS = TagKey.create(Registries.BIOME, ThaumicRekindled.id("has_pechs"));
        public static final TagKey<Biome> HAS_SILVERWOOD = TagKey.create(Registries.BIOME, ThaumicRekindled.id("has_silverwood"));
        public static final TagKey<Biome> HAS_CINDERPEARL = TagKey.create(Registries.BIOME, ThaumicRekindled.id("has_cinderpearl"));

        public static final TagKey<Biome> NODE_DARKENS_INTO = TagKey.create(Registries.BIOME, ThaumicRekindled.id("node_darkens_into"));
    }

    public static class Items {
        public static final TagKey<Item> REVEALS = mod("reveals");
        public static final TagKey<Item> NITOR = mod("nitor");
        public static final TagKey<Item> RUNIC_AUGMENTABLE = mod("runic_augmentable");

        public static final TagKey<Item> FOCI = mod("foci");
        public static final TagKey<Item> HASTE_ENCHANTABLE = mod("enchantable/haste");
        public static final TagKey<Item> REPAIR_ENCHANTABLE = mod("enchantable/repair");
        public static final TagKey<Item> WARPS_WHEN_MADE = mod("warps_when_made");

        public static final TagKey<Item> SHARDS = mod("shards");
        public static final TagKey<Item> CLUSTERS = mod("clusters");

        public static final TagKey<Item> ORES_AMBER = common("ores/amber");
        public static final TagKey<Item> ORES_CINNABAR = common("ores/cinnabar");
        public static final TagKey<Item> GEMS_AMBER = common("gems/amber");
        public static final TagKey<Item> GEMS_QUICKSILVER = common("gems/quicksilver");
        public static final TagKey<Item> RAW_MATERIALS_CINNABAR = common("raw_materials/cinnabar");

        public static final TagKey<Item> STORAGE_BLOCKS_AMBER = common("storage_blocks/amber");
        public static final TagKey<Item> STORAGE_BLOCKS_THAUMIUM = common("storage_blocks/thaumium");
        public static final TagKey<Item> INGOTS_THAUMIUM = common("ingots/thaumium");
        public static final TagKey<Item> NUGGETS_THAUMIUM = common("nuggets/thaumium");
        public static final TagKey<Item> NUGGETS_COPPER = common("nuggets/copper");
        public static final TagKey<Item> NUGGETS_QUICKSILVER = common("nuggets/quicksilver");
        public static final TagKey<Item> INGOTS_VOID = common("ingots/void");
        public static final TagKey<Item> NUGGETS_VOID = common("nuggets/void");

        private static TagKey<Item> mod(String path) {
            return TagKey.create(Registries.ITEM, ThaumicRekindled.id(path));
        }

        private static TagKey<Item> common(String path) {
            return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
        }
    }
}
