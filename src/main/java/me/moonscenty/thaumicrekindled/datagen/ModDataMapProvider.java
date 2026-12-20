package me.moonscenty.thaumicrekindled.datagen;

import static me.moonscenty.thaumicrekindled.registry.ModAspects.*;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.AspectRule;
import me.moonscenty.thaumicrekindled.aspect.ModDataMaps;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import me.moonscenty.thaumicrekindled.registry.WoodSet;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

public class ModDataMapProvider extends DataMapProvider {
    public ModDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        compostables();
        builder(NeoForgeDataMaps.FURNACE_FUELS)
                .add(ModItems.ALUMENTUM.getId(), new net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel(6400), false);
        vanillaAspects();
        modAspects();
        blockAspects();
        mobAspects();
    }

    private void compostables() {
        var compostables = builder(NeoForgeDataMaps.COMPOSTABLES);
        ModBlocks.PLANTS.forEach(plant -> compostables.add(plant.getId(), new Compostable(0.65F), false));
        for (WoodSet wood : ModBlocks.WOODS) {
            compostables.add(wood.leaves().getId(), new Compostable(0.3F), false);
            compostables.add(wood.sapling().getId(), new Compostable(0.3F), false);
        }
    }

    // ConfigAspects; ore-dictionary names and wood or colour families map to their tags
    private void vanillaAspects() {
        tag(Tags.Items.STONES, a(EARTH, 2));
        tag(Tags.Items.COBBLESTONES, a(EARTH, 1).add(ENTROPY, 1));
        tag(ItemTags.LOGS, a(TREE, 4));
        tag(ItemTags.PLANKS, a(TREE, 1));
        tag(ItemTags.WOODEN_SLABS, a(TREE, 1));
        tag(ItemTags.WOODEN_STAIRS, a(TREE, 1));
        item(Items.STICK, a(TREE, 1));
        tag(ItemTags.SAPLINGS, a(TREE, 1).add(PLANT, 2));
        tag(ItemTags.LEAVES, a(PLANT, 1));
        tag(Tags.Items.DYES, a(SENSES, 1));
        // original dye dictionary: in 1.7.10 these were dyes too
        item(Items.INK_SAC, a(SENSES, 1));
        item(Items.COCOA_BEANS, a(SENSES, 1));
        item(Items.BONE_MEAL, a(SENSES, 1));
        tag(Tags.Items.GEMS_LAPIS, a(SENSES, 1));

        tag(Tags.Items.ORES_LAPIS, a(EARTH, 1).add(SENSES, 3));
        tag(Tags.Items.ORES_DIAMOND, a(EARTH, 1).add(GREED, 3).add(CRYSTAL, 3));
        tag(Tags.Items.GEMS_DIAMOND, a(CRYSTAL, 4).add(GREED, 4));
        tag(Tags.Items.ORES_REDSTONE, a(EARTH, 1).add(ENERGY, 2).add(MECHANISM, 2));
        tag(Tags.Items.ORES_EMERALD, a(EARTH, 1).add(GREED, 4).add(CRYSTAL, 3));
        tag(Tags.Items.GEMS_EMERALD, a(CRYSTAL, 4).add(GREED, 5));
        tag(Tags.Items.ORES_QUARTZ, a(EARTH, 1).add(CRYSTAL, 3));
        item(Items.QUARTZ, a(CRYSTAL, 1).add(ENERGY, 1));
        item(Items.GOLD_NUGGET, a(METAL, 1));
        item(Items.IRON_NUGGET, a(METAL, 1));
        tag(Tags.Items.ORES_IRON, a(EARTH, 1).add(METAL, 3));
        tag(Tags.Items.RAW_MATERIALS_IRON, a(EARTH, 1).add(METAL, 3));
        item(Items.IRON_INGOT, a(METAL, 4));
        tag(Tags.Items.ORES_GOLD, a(EARTH, 1).add(METAL, 2).add(GREED, 1));
        tag(Tags.Items.RAW_MATERIALS_GOLD, a(EARTH, 1).add(METAL, 2).add(GREED, 1));
        item(Items.GOLD_INGOT, a(METAL, 3).add(GREED, 2));
        tag(Tags.Items.ORES_COAL, a(EARTH, 1).add(ENERGY, 2).add(FIRE, 1));
        item(Items.COAL, a(ENERGY, 2).add(FIRE, 2));
        item(Items.CHARCOAL, a(ENERGY, 2).add(FIRE, 2));
        tag(Tags.Items.DUSTS_REDSTONE, a(ENERGY, 2).add(MECHANISM, 1));
        tag(Tags.Items.DUSTS_GLOWSTONE, a(SENSES, 1).add(LIGHT, 2));
        item(Items.GLOWSTONE, a(SENSES, 3).add(LIGHT, 10));
        tag(Tags.Items.INGOTS_COPPER, a(METAL, 3).add(EXCHANGE, 1));
        tag(Tags.Items.ORES_COPPER, a(METAL, 2).add(EARTH, 1).add(EXCHANGE, 1));
        tag(Tags.Items.RAW_MATERIALS_COPPER, a(METAL, 2).add(EARTH, 1).add(EXCHANGE, 1));
        // original ConfigAspects: registered whatever the dictionary holds; an empty tag gives nothing
        foreign(me.moonscenty.thaumicrekindled.item.ForeignMetal.TIN, CRYSTAL);
        foreign(me.moonscenty.thaumicrekindled.item.ForeignMetal.SILVER, GREED);
        foreign(me.moonscenty.thaumicrekindled.item.ForeignMetal.LEAD, ORDER);
        // original Config.initModCompatibility: other mods' stuff, by its dictionary name
        for (String uranium : MOD_URANIUM) {
            tag(commonTag(uranium), a(METAL, 2).add(POISON, 2).add(ENERGY, 2));
        }
        for (String alloy : MOD_ALLOY_INGOTS) {
            tag(commonTag(alloy), a(METAL, 3).add(TOOL, 1));
        }
        for (String alloy : MOD_ALLOY_DUSTS) {
            tag(commonTag(alloy), a(METAL, 2).add(ENTROPY, 1).add(TOOL, 1));
        }
        for (String gem : MOD_GEMS) {
            tag(commonTag(gem), a(CRYSTAL, 2).add(GREED, 2));
        }
        // original dustIron, dustGold, dustCopper from mods that grind ores
        tag(commonTag(MOD_METAL_DUSTS[0]), a(METAL, 3).add(ENTROPY, 1));
        tag(commonTag(MOD_METAL_DUSTS[1]), a(METAL, 2).add(ENTROPY, 1).add(GREED, 1));
        tag(commonTag(MOD_METAL_DUSTS[2]), a(METAL, 2).add(ENTROPY, 1).add(EXCHANGE, 1));
        tag(commonTag(MOD_RUBBER_LOGS), a(TREE, 3).add(TOOL, 1));
        tag(commonTag(MOD_RUBBER), a(MOTION, 2).add(TOOL, 2));
        tag(commonTag(MOD_STEEL), a(METAL, 3).add(ORDER, 1));

        item(Items.BEDROCK, a(VOID, 16).add(ENTROPY, 16).add(EARTH, 16).add(DARKNESS, 16));
        item(Items.DIRT, a(EARTH, 2));
        item(Items.COARSE_DIRT, a(EARTH, 2));
        item(Items.PODZOL, a(EARTH, 1).add(PLANT, 1));
        item(Items.FARMLAND, a(EARTH, 1).add(HARVEST, 2));
        tag(Tags.Items.SANDS, a(EARTH, 1).add(ENTROPY, 1));
        item(Items.GRASS_BLOCK, a(EARTH, 1).add(PLANT, 1));
        item(Items.CLAY_BALL, a(WATER, 1).add(EARTH, 1));
        item(Items.END_STONE, a(EARTH, 1).add(DARKNESS, 1));
        item(Items.GRAVEL, a(EARTH, 2));
        item(Items.MYCELIUM, a(EARTH, 1).add(PLANT, 1));
        item(Items.CLAY, a(EARTH, 3).add(WATER, 3));
        tag(ItemTags.TERRACOTTA, a(EARTH, 3).add(FIRE, 1).add(SENSES, 1));
        item(Items.TERRACOTTA, a(EARTH, 4).add(FIRE, 1));
        item(Items.BRICK, a(EARTH, 1).add(FIRE, 1));
        item(Items.NETHER_BRICK, a(FIRE, 1));
        item(Items.SOUL_SAND, a(EARTH, 1).add(TRAP, 1).add(SOUL, 1));
        item(Items.NETHERRACK, a(EARTH, 2).add(FIRE, 1));
        item(Items.NETHER_BRICKS, a(EARTH, 2).add(FIRE, 1));
        tag(Tags.Items.GLASS_BLOCKS, a(CRYSTAL, 1));
        item(Items.MOSSY_COBBLESTONE, a(EARTH, 1).add(PLANT, 1).add(MAGIC, 1));
        item(Items.OBSIDIAN, a(EARTH, 2).add(FIRE, 2).add(DARKNESS, 1));
        for (ItemLike infested : new ItemLike[] {Items.INFESTED_STONE, Items.INFESTED_COBBLESTONE,
                Items.INFESTED_STONE_BRICKS, Items.INFESTED_MOSSY_STONE_BRICKS, Items.INFESTED_CRACKED_STONE_BRICKS,
                Items.INFESTED_CHISELED_STONE_BRICKS}) {
            item(infested, a(EARTH, 2).add(BEAST, 1).add(TRAP, 1));
        }
        item(Items.STONE_BRICKS, a(EARTH, 2));
        item(Items.MOSSY_STONE_BRICKS, a(EARTH, 1).add(PLANT, 1));
        item(Items.CRACKED_STONE_BRICKS, a(EARTH, 1).add(ENTROPY, 1));
        item(Items.CHISELED_STONE_BRICKS, a(EARTH, 1).add(ORDER, 1));
        complex(Items.SANDSTONE, AspectList.EMPTY);
        like(Items.CHISELED_SANDSTONE, Items.SANDSTONE, a(MAGIC, 1), a(EARTH, 1));
        like(Items.CUT_SANDSTONE, Items.SANDSTONE, a(ORDER, 1), a(EARTH, 1));
        for (ItemLike grass : new ItemLike[] {Items.SHORT_GRASS, Items.FERN, Items.TALL_GRASS, Items.LARGE_FERN,
                Items.SUNFLOWER, Items.LILAC, Items.ROSE_BUSH, Items.PEONY}) {
            item(grass, a(PLANT, 1).add(AIR, 1));
        }
        item(Items.LILY_PAD, a(PLANT, 2).add(WATER, 1));
        item(Items.DEAD_BUSH, a(PLANT, 1).add(ENTROPY, 1));
        item(Items.VINE, a(PLANT, 1));
        item(Items.WHEAT_SEEDS, a(PLANT, 1));
        item(Items.MELON_SEEDS, a(PLANT, 1));
        item(Items.PUMPKIN_SEEDS, a(PLANT, 1));
        item(Items.MELON_SLICE, a(HUNGER, 1));
        item(Items.NETHER_WART, a(PLANT, 1).add(MAGIC, 1));
        tag(ItemTags.SMALL_FLOWERS, a(PLANT, 1).add(LIFE, 1).add(SENSES, 1));
        item(Items.CACTUS, a(PLANT, 3).add(WATER, 1).add(ENTROPY, 1));
        item(Items.BROWN_MUSHROOM, a(PLANT, 1).add(DARKNESS, 1).add(EARTH, 1));
        item(Items.RED_MUSHROOM, a(PLANT, 1).add(DARKNESS, 1).add(FIRE, 1));
        item(Items.BROWN_MUSHROOM_BLOCK, a(PLANT, 2).add(DARKNESS, 1).add(EARTH, 1));
        item(Items.RED_MUSHROOM_BLOCK, a(PLANT, 2).add(DARKNESS, 1).add(FIRE, 1));
        // in 1.7.10 the stem was a state of either huge mushroom; read as the brown one, the first listed
        item(Items.MUSHROOM_STEM, a(PLANT, 2).add(DARKNESS, 1).add(EARTH, 1));
        item(Items.SUGAR_CANE, a(PLANT, 1).add(WATER, 1).add(AIR, 1));
        item(Items.WHEAT, a(CROP, 2).add(HUNGER, 1));
        item(Items.APPLE, a(CROP, 2).add(HUNGER, 1));
        item(Items.CARROT, a(CROP, 1).add(HUNGER, 1).add(SENSES, 1));
        item(Items.POTATO, a(CROP, 1).add(HUNGER, 1).add(EARTH, 1));
        item(Items.BAKED_POTATO, a(CROP, 1).add(HUNGER, 2));
        item(Items.POISONOUS_POTATO, a(CROP, 1).add(POISON, 2));
        item(Items.PUMPKIN, a(CROP, 2));
        complex(Items.MELON, a(CROP, 2));
        item(Items.NAME_TAG, a(MIND, 2).add(BEAST, 2));
        item(Items.IRON_HORSE_ARMOR, a(ARMOR, 2).add(BEAST, 2));
        item(Items.GOLDEN_HORSE_ARMOR, a(ARMOR, 4).add(BEAST, 2));
        item(Items.DIAMOND_HORSE_ARMOR, a(ARMOR, 6).add(BEAST, 2));
        item(Items.ICE, a(COLD, 4));
        item(Items.PACKED_ICE, a(COLD, 3).add(EARTH, 1));
        item(Items.SNOWBALL, a(COLD, 1));
        item(Items.COOKIE, a(HUNGER, 1));
        item(Items.POTION, a(WATER, 1).add(CRYSTAL, 1));
        item(Items.SPLASH_POTION, a(WATER, 1).add(CRYSTAL, 1));
        item(Items.TORCH, a(LIGHT, 1));
        item(Items.COBWEB, a(TRAP, 2).add(CLOTH, 1));
        item(Items.FLINT, a(EARTH, 1).add(TOOL, 1));
        item(Items.STRING, a(BEAST, 1).add(CLOTH, 1));
        item(Items.SLIME_BALL, a(SLIME, 2));
        item(Items.LEATHER, a(CLOTH, 2).add(BEAST, 1).add(ARMOR, 1));
        item(Items.ROTTEN_FLESH, a(MAN, 1).add(FLESH, 2));
        item(Items.FEATHER, a(FLIGHT, 2).add(AIR, 1));
        item(Items.BONE, a(DEATH, 2).add(FLESH, 1));
        item(Items.EGG, a(SLIME, 1).add(LIFE, 1).add(BEAST, 1));
        item(Items.SPIDER_EYE, a(SENSES, 2).add(BEAST, 2).add(POISON, 2));
        item(Items.GUNPOWDER, a(FIRE, 4).add(ENTROPY, 4));
        tag(ItemTags.WOOL, a(CLOTH, 4).add(CRAFT, 1));
        for (ItemLike fish : new ItemLike[] {Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH}) {
            item(fish, a(FLESH, 3).add(LIFE, 1).add(WATER, 1));
        }
        item(Items.COOKED_COD, a(CRAFT, 1).add(FLESH, 4).add(HUNGER, 3));
        item(Items.COOKED_SALMON, a(CRAFT, 1).add(FLESH, 4).add(HUNGER, 3));
        item(Items.CHICKEN, a(FLESH, 3).add(LIFE, 2).add(BEAST, 1));
        item(Items.COOKED_CHICKEN, a(CRAFT, 1).add(FLESH, 4).add(HUNGER, 3));
        item(Items.PORKCHOP, a(FLESH, 3).add(LIFE, 1).add(BEAST, 1));
        item(Items.COOKED_PORKCHOP, a(CRAFT, 1).add(FLESH, 3).add(HUNGER, 3));
        item(Items.BEEF, a(FLESH, 4).add(LIFE, 2).add(BEAST, 1));
        item(Items.COOKED_BEEF, a(CRAFT, 1).add(FLESH, 4).add(HUNGER, 4));
        item(Items.BLAZE_ROD, a(FIRE, 4).add(MAGIC, 2));
        item(Items.SADDLE, a(BEAST, 2).add(CLOTH, 3).add(TRAVEL, 3));
        item(Items.ENDER_PEARL, a(ELDRITCH, 4).add(MAGIC, 2).add(TRAVEL, 4));
        item(Items.GHAST_TEAR, a(WATER, 1).add(UNDEAD, 4).add(SOUL, 4));
        item(Items.SKELETON_SKULL, a(DEATH, 4).add(SOUL, 4).add(UNDEAD, 4));
        item(Items.WITHER_SKELETON_SKULL, a(DEATH, 4).add(SOUL, 4).add(UNDEAD, 4).add(POISON, 4));
        item(Items.ZOMBIE_HEAD, a(DEATH, 4).add(SOUL, 4).add(FLESH, 4));
        item(Items.PLAYER_HEAD, a(DEATH, 4).add(SOUL, 4).add(MAN, 4));
        item(Items.CREEPER_HEAD, a(DEATH, 4).add(SOUL, 4).add(ENTROPY, 2).add(FIRE, 2));
        disc(Items.MUSIC_DISC_11, null);
        disc(Items.MUSIC_DISC_13, WATER);
        disc(Items.MUSIC_DISC_CAT, BEAST);
        disc(Items.MUSIC_DISC_CHIRP, EARTH);
        disc(Items.MUSIC_DISC_FAR, ELDRITCH);
        disc(Items.MUSIC_DISC_MALL, MAN);
        disc(Items.MUSIC_DISC_MELLOHI, CRAFT);
        disc(Items.MUSIC_DISC_STAL, DARKNESS);
        disc(Items.MUSIC_DISC_STRAD, MECHANISM);
        disc(Items.MUSIC_DISC_WARD, MAGIC);
        disc(Items.MUSIC_DISC_BLOCKS, TOOL);
        disc(Items.MUSIC_DISC_WAIT, TRAP);
        item(Items.NETHER_STAR, a(ELDRITCH, 8).add(MAGIC, 8).add(ORDER, 8).add(LIGHT, 8));
        item(Items.CHAINMAIL_HELMET, a(METAL, 8));
        item(Items.CHAINMAIL_CHESTPLATE, a(METAL, 12));
        item(Items.CHAINMAIL_LEGGINGS, a(METAL, 11));
        item(Items.CHAINMAIL_BOOTS, a(METAL, 7));
        complex(Items.PAPER, a(MIND, 1));
        complex(Items.BOOK, a(MIND, 3));
        like(Items.ENCHANTED_BOOK, Items.BOOK, AspectList.EMPTY, AspectList.EMPTY);
        complex(Items.BOOKSHELF, a(MIND, 8));
        item(Items.DRAGON_EGG, a(ELDRITCH, 8).add(BEAST, 8).add(MAGIC, 8));
        item(Items.END_PORTAL_FRAME, a(ELDRITCH, 4).add(MECHANISM, 4).add(TRAVEL, 4));
        item(Items.SPAWNER, a(BEAST, 4).add(TRAVEL, 4).add(UNDEAD, 4).add(MAGIC, 4));
        complex(Items.ENDER_EYE, a(SENSES, 4));
        complex(Items.ARROW, a(WEAPON, 1));
        complex(Items.GLASS_BOTTLE, a(VOID, 1));
        complex(Items.CHEST, a(VOID, 4));
        complex(Items.GOLDEN_APPLE, a(MAGIC, 2).add(HEAL, 4));
        complex(Items.ENCHANTED_GOLDEN_APPLE, a(MAGIC, 4).add(HEAL, 8));
        complex(Items.BOWL, a(VOID, 1));
        complex(Items.MUSHROOM_STEW, a(HUNGER, 4));
        complex(Items.MINECART, a(MECHANISM, 2).add(TRAVEL, 4));
        complex(Items.IRON_DOOR, a(MECHANISM, 2).add(MOTION, 1));
        complexTag(ItemTags.WOODEN_DOORS, a(MECHANISM, 1).add(MOTION, 1));
        complexTag(ItemTags.BOATS, a(WATER, 4).add(TRAVEL, 4));
        complex(Items.FLINT_AND_STEEL, a(FIRE, 4));
        complex(Items.FISHING_ROD, a(WATER, 1).add(TOOL, 1));
        AspectList bucket = a(METAL, 8).add(VOID, 1);
        item(Items.BUCKET, bucket);
        item(Items.WATER_BUCKET, bucket.add(WATER, 4));
        item(Items.LAVA_BUCKET, bucket.add(FIRE, 4).add(EARTH, 1));
        item(Items.MILK_BUCKET, bucket.add(HUNGER, 2).add(HEAL, 2).add(WATER, 2));
        item(Items.CAKE, a(WATER, 4).add(HUNGER, 4).add(LIFE, 4));
        complex(Items.BREWING_STAND, a(CRAFT, 2).add(WATER, 2));
        complex(Items.STONE_BUTTON, a(MECHANISM, 1));
        complex(Items.RAIL, a(METAL, 1).add(TRAVEL, 1));
        complex(Items.DETECTOR_RAIL, a(MECHANISM, 1).add(SENSES, 1));
        complex(Items.POWERED_RAIL, a(MECHANISM, 1).add(ENERGY, 1));
        complex(Items.ACTIVATOR_RAIL, a(MECHANISM, 2));
        complexTag(ItemTags.FENCE_GATES, a(MECHANISM, 1).add(TRAVEL, 1));
        complexTag(ItemTags.WOODEN_PRESSURE_PLATES, a(MECHANISM, 1).add(SENSES, 1));
        // original: already worked out from recipes (detector/activator rail) before their own line, which then did nothing
        complex(Items.LIGHT_WEIGHTED_PRESSURE_PLATE, a(MECHANISM, 1).add(SENSES, 1));
        complex(Items.HEAVY_WEIGHTED_PRESSURE_PLATE, a(MECHANISM, 1).add(SENSES, 1));
        complex(Items.LEVER, a(MECHANISM, 1));
        complex(Items.PISTON, a(MECHANISM, 2).add(MOTION, 4));
        complex(Items.STICKY_PISTON, a(MECHANISM, 2).add(MOTION, 4));
        complex(Items.JUKEBOX, a(SENSES, 4).add(MECHANISM, 2).add(AIR, 4));
        complex(Items.NOTE_BLOCK, a(SENSES, 4).add(MECHANISM, 1).add(AIR, 4));
        complexTag(ItemTags.WOODEN_TRAPDOORS, a(MOTION, 1));
        complex(Items.FURNACE, a(FIRE, 2));
        complex(Items.ENCHANTING_TABLE, a(MAGIC, 8).add(CRAFT, 4));
        item(Items.CRAFTING_TABLE, a(CRAFT, 4));
        complex(Items.CLOCK, a(MECHANISM, 2));
        for (ItemLike anvil : new ItemLike[] {Items.ANVIL, Items.CHIPPED_ANVIL, Items.DAMAGED_ANVIL}) {
            item(anvil, a(METAL, 64).add(CRAFT, 2).add(TOOL, 2));
        }
        complex(Items.BEACON, a(AURA, 2).add(MAGIC, 2).add(EXCHANGE, 2));
        complexTag(ItemTags.WOODEN_BUTTONS, a(MECHANISM, 1));
        complex(Items.CARROT_ON_A_STICK, a(TRAVEL, 4));
        complex(Items.FLOWER_POT, a(VOID, 1).add(PLANT, 1));
        complex(Items.GOLDEN_CARROT, a(SENSES, 2));
        complex(Items.ENDER_CHEST, a(EXCHANGE, 2).add(TRAVEL, 2).add(VOID, 4));
        for (ItemLike mover : new ItemLike[] {Items.HOPPER, Items.DROPPER, Items.DISPENSER}) {
            complex(mover, a(MECHANISM, 1).add(EXCHANGE, 1).add(VOID, 1));
        }
        item(Items.TRIPWIRE_HOOK, a(SENSES, 1).add(MECHANISM, 1).add(TRAP, 1));
        complex(Items.DAYLIGHT_DETECTOR, a(SENSES, 2).add(LIGHT, 3).add(MECHANISM, 3));
    }

    private void disc(ItemLike disc, Holder<Aspect> theme) {
        AspectList base = a(SENSES, 4).add(AIR, 4);
        item(disc, (theme == null ? base : base.add(theme, 4)).add(GREED, 4));
    }

    private void modAspects() {
        item(ModItems.AMBER, a(TRAP, 2).add(CRYSTAL, 2));
        item(ModItems.QUICKSILVER, a(METAL, 3).add(POISON, 1).add(EXCHANGE, 2));
        AspectList cinnabar = a(EARTH, 1).add(METAL, 2).add(EXCHANGE, 2).add(POISON, 1);
        tag(ModTags.Items.ORES_CINNABAR, cinnabar);
        item(ModItems.RAW_CINNABAR, cinnabar);
        tag(ModTags.Items.ORES_AMBER, a(EARTH, 1).add(TRAP, 3).add(CRYSTAL, 2));
        for (CrystalType type : CrystalType.values()) {
            item(ModItems.SHARDS.get(type), a(MAGIC, 1).add(type.aspect(), 2).add(CRYSTAL, 1));
            item(ModBlocks.INFUSED_STONES.get(type), a(EARTH, 1).add(type.aspect(), 3).add(CRYSTAL, 2));
        }
        item(ModItems.IRON_CLUSTER, a(ORDER, 1).add(METAL, 6).add(EARTH, 1));
        item(ModItems.GOLD_CLUSTER, a(ORDER, 1).add(METAL, 4).add(EARTH, 1).add(GREED, 2));
        item(ModItems.COPPER_CLUSTER, a(ORDER, 1).add(METAL, 5).add(EARTH, 1).add(EXCHANGE, 2));
        item(ModItems.CINNABAR_CLUSTER, a(ORDER, 1).add(METAL, 4).add(EARTH, 1).add(EXCHANGE, 4).add(POISON, 2));
        item(ModItems.QUICKSILVER_DROP, a(METAL, 1));
        item(ModItems.THAUMIUM_NUGGET, a(METAL, 1));
        item(ModItems.COPPER_NUGGET, a(METAL, 1));

        complex(ModBlocks.WOODEN_TABLE, a(TOOL, 1));
        like(ModBlocks.ARCANE_WORKBENCH, ModBlocks.WOODEN_TABLE, a(CRAFT, 4), AspectList.EMPTY);
        item(ModBlocks.TAINT_CRUST, a(TREE, 1).add(TAINT, 3));
        item(ModBlocks.TAINT_SOIL, a(EARTH, 1).add(TAINT, 3));
        item(ModBlocks.TAINT_FIBRE, a(LIFE, 1).add(TAINT, 2));
        item(ModBlocks.GREATWOOD.log(), a(TREE, 3).add(MAGIC, 1));
        item(ModBlocks.SILVERWOOD.log(), a(TREE, 3).add(MAGIC, 1).add(ORDER, 1));
        item(ModBlocks.GREATWOOD.sapling(), a(PLANT, 2).add(TREE, 1).add(MAGIC, 1));
        item(ModBlocks.SILVERWOOD.sapling(), a(PLANT, 2).add(TREE, 1).add(MAGIC, 1));
        item(ModBlocks.SHIMMERLEAF, a(PLANT, 2).add(EXCHANGE, 2).add(MAGIC, 2));
        item(ModBlocks.CINDERPEARL, a(PLANT, 2).add(FIRE, 2).add(MAGIC, 2));
        item(ModBlocks.VISHROOM, a(PLANT, 2).add(POISON, 1).add(MAGIC, 2));
        item(ModBlocks.ARCANE_STONE, a(EARTH, 1).add(MAGIC, 1));
        item(ModBlocks.ARCANE_STONE_BRICKS.block(), a(EARTH, 1).add(MAGIC, 1));
        item(ModItems.ZOMBIE_BRAIN, a(FLESH, 2).add(MIND, 4).add(UNDEAD, 2));
        item(ModItems.KNOWLEDGE_FRAGMENT, a(MIND, 8));
        item(ModItems.TAINTED_GOO, a(TAINT, 3).add(SLIME, 1));
        item(ModItems.TAINT_TENDRIL, a(TAINT, 2).add(GREED, 1).add(HUNGER, 1));
        item(ModItems.COIN, a(GREED, 1));
        item(ModItems.LOOT_BAG_COMMON, a(GREED, 8));
        item(ModItems.LOOT_BAG_UNCOMMON, a(GREED, 16));
        item(ModItems.LOOT_BAG_RARE, a(GREED, 32));
        ModItems.MEAT_CHUNKS.values().forEach(chunk -> item(chunk.get(), a(HUNGER, 1)));
        complex(ModItems.TRIPLE_MEAT_TREAT, a(HEAL, 1));
        // the balanced shard is boiled first from an air shard, which salis mundus inherits without the crystal
        item(ModItems.SALIS_MUNDUS, a(MAGIC, 3).add(AIR, 2).add(FIRE, 1).add(WATER, 1).add(EARTH, 1).add(ORDER, 1)
                .add(ENTROPY, 1));
        // the cauldron's worth from its seven iron ingots
        item(ModBlocks.CRUCIBLE, a(METAL, 21).add(CRAFT, 4).add(MAGIC, 4));
        ModBlocks.TALLOW_CANDLES.values().forEach(candle -> item(candle, a(LIGHT, 2).add(FLESH, 1).add(MAGIC, 1)));
        like(ModItems.THAUMONOMICON, Items.BOOKSHELF, a(MAGIC, 2), AspectList.EMPTY);
        // original's fixed value is the advanced furnace's, which has no item; the plain furnace is worked out from its recipe
        item(ModItems.PHIAL, a(VOID, 1));
        item(ModItems.WISPY_ESSENCE, a(AURA, 2));
        complex(ModItems.PRIMAL_ARROWS.get(CrystalType.AIR), a(WEAPON, 1));
        complex(ModItems.GOGGLES, a(SENSES, 4));
        complex(ModBlocks.ARCANE_EAR, a(SENSES, 4));
        ModItems.APPRENTICE_RINGS.values().forEach(ring -> item(ring, a(MAGIC, 5)));
        item(ModItems.FOCI.get("pech"), a(MAGIC, 5).add(POISON, 5).add(ENTROPY, 5).add(ELDRITCH, 5).add(WEAPON, 5));
        for (String piece : new String[] {"crimson_plate_helm", "crimson_plate_chest", "crimson_plate_legs"}) {
            item(ModItems.CRIMSON.get(piece).get(), a(METAL, 5).add(ELDRITCH, 1));
        }
        for (String piece : new String[] {"crimson_robe_helm", "crimson_robe_chest", "crimson_robe_legs"}) {
            item(ModItems.CRIMSON.get(piece).get(), a(METAL, 3).add(CLOTH, 2).add(ELDRITCH, 1));
        }
        for (String piece : new String[] {"crimson_praetor_helm", "crimson_praetor_chest", "crimson_praetor_legs"}) {
            item(ModItems.CRIMSON.get(piece).get(), a(METAL, 5).add(ELDRITCH, 2));
        }
        item(ModItems.CRIMSON.get("crimson_boots").get(), a(METAL, 4).add(ELDRITCH, 1));
        item(ModItems.BANNER, a(ELDRITCH, 1).add(TREE, 2).add(CLOTH, 3));
        item(ModItems.CRIMSON_BANNER, a(ELDRITCH, 1).add(TREE, 2).add(CLOTH, 3));
        item(ModItems.ELDRITCH_EYE, a(ELDRITCH, 5).add(AURA, 3).add(MAGIC, 3).add(SENSES, 3).add(SOUL, 3));
        item(ModItems.CRIMSON_RITES, a(MIND, 5).add(MAGIC, 3).add(ELDRITCH, 3).add(SOUL, 3));
        item(ModItems.RUNED_TABLET, a(TRAP, 4).add(MIND, 4).add(MECHANISM, 4));
        item(ModItems.PRIMORDIAL_PEARL, AspectList.eachPrimal(16));
        AspectList eldritch = a(VOID, 8).add(ELDRITCH, 8).add(SENSES, 4);
        item(ModBlocks.OBSIDIAN_TOTEM, a(EARTH, 4).add(DARKNESS, 2).add(ELDRITCH, 2));
        item(ModBlocks.ANCIENT_DOORWAY, eldritch);
        item(ModBlocks.GLOWING_CRUSTED_STONE, a(LIGHT, 1).add(EARTH, 1).add(ELDRITCH, 1));
        item(ModBlocks.GLYPHED_STONE, a(MIND, 2).add(EARTH, 1).add(ELDRITCH, 1));
        // original: blockEldritch's catch-all, which meta 10 never overrides
        item(ModBlocks.RUNED_STONE, a(VOID, 8).add(ELDRITCH, 8).add(SENSES, 4));
        item(ModBlocks.ANCIENT_STONE.block(), a(EARTH, 1).add(ELDRITCH, 1));
        item(ModBlocks.ANCIENT_ROCK, a(EARTH, 1).add(ELDRITCH, 1));
    }

    // ConfigAspects' entity tags; anything unlisted has none
    private void mobAspects() {
        AspectList zombie = a(UNDEAD, 2).add(MAN, 1).add(EARTH, 1);
        mob(EntityType.ZOMBIE, zombie);
        mob(EntityType.ZOMBIE_VILLAGER, zombie);
        mob(EntityType.GIANT, a(UNDEAD, 4).add(MAN, 3).add(EARTH, 3));
        mob(EntityType.SKELETON, a(UNDEAD, 3).add(MAN, 1).add(EARTH, 1));
        mob(EntityType.WITHER_SKELETON, a(UNDEAD, 4).add(MAN, 1).add(FIRE, 2));
        mob(EntityType.CREEPER, a(PLANT, 2).add(FIRE, 2));
        AspectList horse = a(BEAST, 4).add(EARTH, 1).add(AIR, 1);
        for (EntityType<?> steed : new EntityType<?>[] {EntityType.HORSE, EntityType.DONKEY, EntityType.MULE,
                EntityType.SKELETON_HORSE, EntityType.ZOMBIE_HORSE}) {
            mob(steed, horse);
        }
        mob(EntityType.PIG, a(BEAST, 2).add(EARTH, 2));
        mob(EntityType.EXPERIENCE_ORB, a(MIND, 5));
        mob(EntityType.SHEEP, a(BEAST, 2).add(EARTH, 2));
        mob(EntityType.COW, a(BEAST, 3).add(EARTH, 3));
        mob(EntityType.MOOSHROOM, a(BEAST, 3).add(PLANT, 1).add(EARTH, 2));
        mob(EntityType.SNOW_GOLEM, a(COLD, 3).add(WATER, 1));
        mob(EntityType.OCELOT, a(BEAST, 3).add(ENTROPY, 3));
        mob(EntityType.CAT, a(BEAST, 3).add(ENTROPY, 3));
        mob(EntityType.CHICKEN, a(BEAST, 2).add(FLIGHT, 2).add(AIR, 1));
        mob(EntityType.SQUID, a(BEAST, 2).add(WATER, 2));
        mob(EntityType.WOLF, a(BEAST, 3).add(EARTH, 3));
        mob(EntityType.BAT, a(BEAST, 1).add(FLIGHT, 1).add(AIR, 1));
        mob(EntityType.BOAT, a(MECHANISM, 2).add(WATER, 2));
        mob(EntityType.SPIDER, a(BEAST, 3).add(ENTROPY, 2));
        mob(EntityType.SLIME, a(SLIME, 2).add(WATER, 2));
        mob(EntityType.GHAST, a(UNDEAD, 3).add(FIRE, 2));
        mob(EntityType.ZOMBIFIED_PIGLIN, a(UNDEAD, 4).add(FIRE, 2));
        mob(EntityType.ENDERMAN, a(ELDRITCH, 4).add(TRAVEL, 2).add(AIR, 2));
        mob(EntityType.CAVE_SPIDER, a(BEAST, 2).add(POISON, 2).add(EARTH, 1));
        mob(EntityType.SILVERFISH, a(BEAST, 1).add(EARTH, 1));
        mob(EntityType.BLAZE, a(ELDRITCH, 4).add(FIRE, 1));
        mob(EntityType.MAGMA_CUBE, a(SLIME, 3).add(FIRE, 2));
        mob(EntityType.ENDER_DRAGON, a(ELDRITCH, 20).add(BEAST, 20).add(ENTROPY, 20));
        mob(EntityType.WITHER, a(UNDEAD, 20).add(ENTROPY, 20).add(FIRE, 15));
        mob(EntityType.WITCH, a(MAN, 3).add(MAGIC, 2).add(FIRE, 1));
        mob(EntityType.VILLAGER, a(MAN, 3).add(AIR, 2));
        mob(EntityType.IRON_GOLEM, a(METAL, 4).add(EARTH, 3));
        mob(EntityType.MINECART, a(MECHANISM, 3).add(AIR, 2));
        mob(EntityType.CHEST_MINECART, a(MECHANISM, 3).add(AIR, 1).add(VOID, 1));
        mob(EntityType.FURNACE_MINECART, a(MECHANISM, 3).add(AIR, 1).add(FIRE, 1));
        mob(EntityType.TNT_MINECART, a(MECHANISM, 3).add(AIR, 1).add(FIRE, 1));
        mob(EntityType.HOPPER_MINECART, a(MECHANISM, 3).add(AIR, 1).add(EXCHANGE, 1));
        mob(EntityType.SPAWNER_MINECART, a(MECHANISM, 3).add(AIR, 1).add(MAGIC, 1));
        mob(EntityType.END_CRYSTAL, a(ELDRITCH, 3).add(MAGIC, 3).add(HEAL, 3));
        mob(EntityType.ITEM_FRAME, a(SENSES, 3).add(CLOTH, 1));
        mob(EntityType.PAINTING, a(SENSES, 5).add(CLOTH, 3));

        mob(ModEntities.PRIMAL_ORB.get(), a(AIR, 5).add(ENTROPY, 10).add(MAGIC, 10).add(ENERGY, 10));
        mob(ModEntities.FIRE_BAT.get(), a(BEAST, 2).add(FLIGHT, 1).add(FIRE, 2));
        mob(ModEntities.PECH.get(), a(MAN, 2).add(MAGIC, 2).add(EXCHANGE, 2));
        mob(ModEntities.GOLEM.get(), a(AIR, 2).add(EARTH, 2).add(MAGIC, 2));
        mob(ModEntities.THAUMIC_SLIME.get(), a(SLIME, 2).add(MAGIC, 1).add(WATER, 1));
        mob(ModEntities.ANGRY_ZOMBIE.get(), a(UNDEAD, 3).add(MAN, 1).add(MIND, 1).add(EARTH, 1));
        mob(ModEntities.FURIOUS_ZOMBIE.get(), a(UNDEAD, 4).add(MAN, 2).add(MIND, 1).add(EARTH, 2));
        mob(ModEntities.TAINTACLE.get(), a(TAINT, 3).add(WATER, 2));
        mob(ModEntities.TAINTACLE_TINY.get(), a(TAINT, 1).add(WATER, 1));
        mob(ModEntities.TAINT_CRAWLER.get(), a(TAINT, 1).add(EARTH, 1));
        mob(ModEntities.TAINT_SWARM.get(), a(TAINT, 3).add(AIR, 3));
        mob(ModEntities.TAINT_SPORE.get(), a(TAINT, 2).add(AIR, 2));
        mob(ModEntities.TAINT_SPORE_SWARMER.get(), a(TAINT, 2).add(AIR, 2));
        mob(ModEntities.TAINTED_PIG.get(), a(TAINT, 2).add(EARTH, 2));
        mob(ModEntities.TAINTED_SHEEP.get(), a(TAINT, 2).add(EARTH, 2));
        mob(ModEntities.TAINTED_COW.get(), a(TAINT, 3).add(EARTH, 3));
        mob(ModEntities.TAINTED_CHICKEN.get(), a(TAINT, 2).add(FLIGHT, 2).add(AIR, 1));
        mob(ModEntities.TAINTED_VILLAGER.get(), a(TAINT, 3).add(AIR, 2));
        mob(ModEntities.TAINTED_CREEPER.get(), a(TAINT, 2).add(FIRE, 2));
        mob(ModEntities.MIND_SPIDER.get(), a(TAINT, 2).add(FIRE, 2));
        mob(ModEntities.ELDRITCH_GUARDIAN.get(), a(ELDRITCH, 4).add(DEATH, 2).add(UNDEAD, 4));
        mob(ModEntities.ELDRITCH_ORB.get(), a(ELDRITCH, 2).add(DEATH, 2));
        mob(ModEntities.CULTIST_KNIGHT.get(), a(ELDRITCH, 1).add(MAN, 2).add(ENTROPY, 1));
        mob(ModEntities.CULTIST_CLERIC.get(), a(ELDRITCH, 1).add(MAN, 2).add(ENTROPY, 1));
        mob(ModEntities.WISP.get(), a(MAGIC, 1).add(AIR, 1));
    }

    private static AspectList a(Holder<Aspect> aspect, int amount) {
        return AspectList.of(aspect, amount);
    }

    // oreUranium, itemDropUranium, ingotUranium; ingotBrass, ingotBronze; dustBrass, dustBronze;
    // gemRuby, gemGreenSapphire, gemSapphire; woodRubber, itemRubber; ingotSteel
    public static final String[] MOD_URANIUM = {"ores/uranium", "raw_materials/uranium", "ingots/uranium"};
    public static final String[] MOD_ALLOY_INGOTS = {"ingots/brass", "ingots/bronze"};
    public static final String[] MOD_ALLOY_DUSTS = {"dusts/brass", "dusts/bronze"};
    public static final String[] MOD_METAL_DUSTS = {"dusts/iron", "dusts/gold", "dusts/copper"};
    public static final String[] MOD_GEMS = {"gems/ruby", "gems/green_sapphire", "gems/sapphire"};
    public static final String MOD_RUBBER_LOGS = "logs/rubber";
    public static final String MOD_RUBBER = "rubbers";
    public static final String MOD_STEEL = "ingots/steel";

    public static TagKey<Item> commonTag(String path) {
        return TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", path));
    }

    public static java.util.List<String> modTags() {
        java.util.List<String> all = new java.util.ArrayList<>();
        for (String[] group : new String[][] {MOD_URANIUM, MOD_ALLOY_INGOTS, MOD_ALLOY_DUSTS, MOD_METAL_DUSTS, MOD_GEMS}) {
            all.addAll(java.util.List.of(group));
        }
        all.addAll(java.util.List.of(MOD_RUBBER_LOGS, MOD_RUBBER, MOD_STEEL));
        return all;
    }

    private void foreign(me.moonscenty.thaumicrekindled.item.ForeignMetal metal, net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect> own) {
        tag(metal.nuggets, a(METAL, 1));
        tag(metal.ingots, a(METAL, 3).add(own, 1));
        tag(metal.dusts, a(METAL, 2).add(ENTROPY, 1).add(own, 1));
        tag(metal.ores, a(METAL, 3).add(ENTROPY, 1).add(own, 1));
        tag(metal.raw, a(METAL, 3).add(ENTROPY, 1).add(own, 1));
        item(metal.cluster(), a(ORDER, 1).add(METAL, 5).add(EARTH, 1).add(own, 2));
    }

    private void item(ItemLike item, AspectList aspects) {
        if (item.asItem() == Items.AIR) {
            throw new IllegalArgumentException("no item to give aspects");
        }
        builder(ModDataMaps.ITEM_ASPECTS).add(item.asItem().builtInRegistryHolder(), aspects, false);
    }

    private void tag(TagKey<Item> tag, AspectList aspects) {
        builder(ModDataMaps.ITEM_ASPECTS).add(tag, aspects, false);
    }

    // original registerComplexObjectTag: what the recipes give, plus this
    private void complex(ItemLike item, AspectList aspects) {
        builder(ModDataMaps.ITEM_ASPECT_RULES).add(item.asItem().builtInRegistryHolder(), AspectRule.derived(aspects), false);
    }

    private void complexTag(TagKey<Item> tag, AspectList aspects) {
        builder(ModDataMaps.ITEM_ASPECT_RULES).add(tag, AspectRule.derived(aspects), false);
    }

    // original new AspectList(new ItemStack(base)) with amounts added and taken
    private void like(ItemLike item, ItemLike base, AspectList add, AspectList take) {
        builder(ModDataMaps.ITEM_ASPECT_RULES).add(item.asItem().builtInRegistryHolder(),
                AspectRule.like(base.asItem(), add, take), false);
    }

    // original blockEldritch wildcard and the like, read through the pick block
    private void blockAspects() {
        AspectList eldritch = a(VOID, 8).add(ELDRITCH, 8).add(SENSES, 4);
        block(ModBlocks.ELDRITCH_ALTAR.get(), eldritch);
        block(ModBlocks.ELDRITCH_OBELISK.get(), eldritch);
        block(ModBlocks.ELDRITCH_OBELISK_BODY.get(), eldritch);
        block(ModBlocks.ELDRITCH_LOCK.get(), eldritch);
        block(ModBlocks.CRAB_SPAWNER.get(), eldritch);
        block(ModBlocks.ELDRITCH_CAP.get(), a(VOID, 4).add(ELDRITCH, 4));
        block(ModBlocks.ELDRITCH_PORTAL.get(), a(VOID, 8).add(ELDRITCH, 8).add(TRAVEL, 8));
        block(ModBlocks.ADVANCED_ALCHEMICAL_FURNACE.get(), a(MAGIC, 8).add(WATER, 8).add(CRAFT, 8));
    }

    private void block(net.minecraft.world.level.block.Block block, AspectList aspects) {
        builder(ModDataMaps.BLOCK_ASPECTS).add(block.builtInRegistryHolder(), aspects, false);
    }

    private void mob(EntityType<?> type, AspectList aspects) {
        builder(ModDataMaps.ENTITY_ASPECTS).add(type.builtInRegistryHolder(), aspects, false);
    }
}
