package me.moonscenty.thaumicrekindled.registry;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import java.util.function.Supplier;

import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.item.AlumentumItem;
import me.moonscenty.thaumicrekindled.item.FocusItem;
import me.moonscenty.thaumicrekindled.item.FocusPouchItem;
import me.moonscenty.thaumicrekindled.item.FortressArmorItem;
import me.moonscenty.thaumicrekindled.item.RobeItem;
import me.moonscenty.thaumicrekindled.wand.Casting;
import me.moonscenty.thaumicrekindled.wand.Focus;
import me.moonscenty.thaumicrekindled.wand.spell.Excavation;
import me.moonscenty.thaumicrekindled.wand.spell.Shock;
import me.moonscenty.thaumicrekindled.wand.spell.Hellbat;
import me.moonscenty.thaumicrekindled.wand.spell.Hole;
import me.moonscenty.thaumicrekindled.wand.spell.Swapping;
import me.moonscenty.thaumicrekindled.wand.spell.Thrown;
import me.moonscenty.thaumicrekindled.item.GogglesItem;
import me.moonscenty.thaumicrekindled.item.TravellerBootsItem;
import me.moonscenty.thaumicrekindled.item.CrystallizedEssenceItem;
import me.moonscenty.thaumicrekindled.item.JarLabelItem;
import me.moonscenty.thaumicrekindled.item.PhialItem;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.item.ThaumonomiconItem;
import me.moonscenty.thaumicrekindled.item.ResearchNoteItem;
import me.moonscenty.thaumicrekindled.item.ThaumometerItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorItem;
import me.moonscenty.thaumicrekindled.item.ModTiers;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ThaumicRekindled.MODID);

    public static final DeferredItem<Item> AMBER = ITEMS.registerSimpleItem("amber");
    public static final DeferredItem<Item> QUICKSILVER = ITEMS.registerSimpleItem("quicksilver");
    public static final DeferredItem<Item> RAW_CINNABAR = ITEMS.registerSimpleItem("raw_cinnabar");

    public static final DeferredItem<Item> THAUMOMETER = ITEMS.register("thaumometer",
            () -> new ThaumometerItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> SCRIBING_TOOLS = ITEMS.register("scribing_tools",
            () -> new Item(new Item.Properties().stacksTo(1).durability(100)));
    public static final DeferredItem<Item> RESEARCH_NOTES = ITEMS.register("research_notes",
            () -> new ResearchNoteItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final DeferredItem<Item> THAUMONOMICON = ITEMS.register("thaumonomicon",
            () -> new ThaumonomiconItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), false));
    // original ItemThaumonomicon 42
    public static final DeferredItem<Item> THAUMONOMICON_CHEAT = ITEMS.register("thaumonomicon_cheat",
            () -> new ThaumonomiconItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), true));

    public static final DeferredItem<Item> WAND = ITEMS.register("wand",
            () -> new WandItem(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final Map<String, DeferredItem<Item>> WAND_CAPS = registerWandCaps();

    public static final Map<String, DeferredItem<Item>> INERT_CAPS = registerInertCaps();

    public static final Map<String, DeferredItem<Item>> WAND_RODS = registerWandRods();

    public static final Map<String, DeferredItem<FocusItem>> FOCI = registerFoci();

    public static final DeferredItem<FocusPouchItem> FOCUS_POUCH = ITEMS.register("focus_pouch",
            () -> new FocusPouchItem(new Item.Properties()));

    public static final Map<CrystalType, DeferredItem<Item>> SHARDS = registerShards();
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem> THAUMOSTATIC_HARNESS =
            ITEMS.register("thaumostatic_harness",
                    () -> new me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem(new Item.Properties()));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.TaintBottleItem> BOTTLE_TAINT = ITEMS.register(
            "bottle_taint", () -> new me.moonscenty.thaumicrekindled.item.TaintBottleItem(new Item.Properties().stacksTo(8)));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.BoneBowItem> BONE_BOW = ITEMS.register("bone_bow",
            () -> new me.moonscenty.thaumicrekindled.item.BoneBowItem(new Item.Properties().durability(512)));
    public static final Map<CrystalType, DeferredItem<me.moonscenty.thaumicrekindled.item.PrimalArrowItem>> PRIMAL_ARROWS =
            registerPrimalArrows();
    public static final DeferredItem<Item> BALANCED_SHARD = ITEMS.registerSimpleItem("balanced_shard");

    public static final Map<String, DeferredItem<Item>> METAL_TOOLS = registerMetalTools();

    public static final Map<String, DeferredItem<Item>> ELEMENTAL_TOOLS = registerElementalTools();

    public static final DeferredItem<Item> PRIMAL_CRUSHER = ITEMS.register("primal_crusher",
            () -> new me.moonscenty.thaumicrekindled.item.tool.PrimalCrusherItem(ModTiers.PRIMAL,
                    new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).attributes(
                                    net.minecraft.world.item.DiggerItem.createAttributes(ModTiers.PRIMAL, 3.5F, -2.8F))));
    public static final Map<String, DeferredItem<Item>> METAL_ARMOUR = registerMetalArmour();

    public static final Map<String, DeferredItem<RobeItem>> ROBES = registerRobes();

    public static final Map<String, DeferredItem<FortressArmorItem>> FORTRESS = registerFortress();

    public static final DeferredItem<GogglesItem> GOGGLES = ITEMS.register("goggles_of_revealing",
            () -> new GogglesItem(ModArmorMaterials.GOGGLES, new Item.Properties()));

    public static final DeferredItem<TravellerBootsItem> TRAVELLER_BOOTS = ITEMS.register("traveller_boots",
            () -> new TravellerBootsItem(ModArmorMaterials.TRAVELLER, new Item.Properties()));

    public static final DeferredItem<CrystallizedEssenceItem> CRYSTALLIZED_ESSENCE =
            ITEMS.register("crystallized_essence", () -> new CrystallizedEssenceItem(new Item.Properties()));

    public static final DeferredItem<Item> IRON_CLUSTER = ITEMS.registerSimpleItem("iron_cluster");
    // original itemNugget 2-4 and 18-20
    public static final Map<me.moonscenty.thaumicrekindled.item.ForeignMetal, DeferredItem<Item>> FOREIGN_NUGGETS =
            registerForeign("_nugget");
    public static final Map<me.moonscenty.thaumicrekindled.item.ForeignMetal, DeferredItem<Item>> FOREIGN_CLUSTERS =
            registerForeign("_cluster");
    public static final DeferredItem<Item> GOLD_CLUSTER = ITEMS.registerSimpleItem("gold_cluster");
    public static final DeferredItem<Item> COPPER_CLUSTER = ITEMS.registerSimpleItem("copper_cluster");
    public static final DeferredItem<Item> CINNABAR_CLUSTER = ITEMS.registerSimpleItem("cinnabar_cluster");

    public static final DeferredItem<Item> PRIMAL_CHARM = ITEMS.register("primal_charm",
            () -> new me.moonscenty.thaumicrekindled.item.PrimalCharmItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.ArcaneKeyItem> IRON_ARCANE_KEY = ITEMS.register(
            "iron_arcane_key", () -> new me.moonscenty.thaumicrekindled.item.ArcaneKeyItem(false,
                    new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.ArcaneKeyItem> GOLD_ARCANE_KEY = ITEMS.register(
            "gold_arcane_key", () -> new me.moonscenty.thaumicrekindled.item.ArcaneKeyItem(true,
                    new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.ZombieBrainItem> ZOMBIE_BRAIN =
            ITEMS.register("zombie_brain", () -> new me.moonscenty.thaumicrekindled.item.ZombieBrainItem(new Item.Properties()));
    public static final Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.MeatChunkItem>> MEAT_CHUNKS =
            registerMeatChunks();
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> ANGRY_ZOMBIE_SPAWN_EGG =
            ITEMS.register("angry_zombie_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.ANGRY_ZOMBIE, 0xFFC0FF, 0x008000, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> FURIOUS_ZOMBIE_SPAWN_EGG =
            ITEMS.register("furious_zombie_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.FURIOUS_ZOMBIE, 0xFFC0FF, 0x004000, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> FIREBAT_SPAWN_EGG =
            ITEMS.register("firebat_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.FIRE_BAT, 0xFFC0FF, 0xC00000, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> WISP_SPAWN_EGG =
            ITEMS.register("wisp_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.WISP, 0xFFC0FF, 0xFFFFFF, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> PECH_SPAWN_EGG =
            ITEMS.register("pech_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.PECH, 0xFFC0FF, 0x400040, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINT_CRAWLER_SPAWN_EGG =
            ITEMS.register("taint_crawler_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINT_CRAWLER, 0xFFC0FF, 0x404040, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINT_SWARM_SPAWN_EGG =
            ITEMS.register("taint_swarm_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINT_SWARM, 0xFFC0FF, 0x800050, new Item.Properties()));
    // original ItemSpawnerEgg.addMapping colours
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINT_SPORE_SPAWN_EGG =
            ITEMS.register("taint_spore_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINT_SPORE, 0xFFC0FF, 0x800070, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINT_SPORE_SWARMER_SPAWN_EGG =
            ITEMS.register("taint_spore_swarmer_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINT_SPORE_SWARMER, 0xFFC0FF, 0x800060, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINTACLE_SPAWN_EGG =
            ITEMS.register("taintacle_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINTACLE, 0xFFC0FF, 0x800080, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINTED_COW_SPAWN_EGG =
            ITEMS.register("tainted_cow_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINTED_COW, 0xFFC0FF, 0x7E3A3B, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINTED_PIG_SPAWN_EGG =
            ITEMS.register("tainted_pig_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINTED_PIG, 0xFFC0FF, 0xEF99EF, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINTED_CHICKEN_SPAWN_EGG =
            ITEMS.register("tainted_chicken_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINTED_CHICKEN, 0xFFC0FF, 0xC0C0C0, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINTED_SHEEP_SPAWN_EGG =
            ITEMS.register("tainted_sheep_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINTED_SHEEP, 0xFFC0FF, 0x808080, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINTED_CREEPER_SPAWN_EGG =
            ITEMS.register("tainted_creeper_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINTED_CREEPER, 0xFFC0FF, 0x00FF00, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINTED_VILLAGER_SPAWN_EGG =
            ITEMS.register("tainted_villager_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINTED_VILLAGER, 0xFFC0FF, 0x00FFFF, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> THAUMIC_SLIME_SPAWN_EGG =
            ITEMS.register("thaumic_slime_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.THAUMIC_SLIME, 0xFFC0FF, 0xFF80FF, new Item.Properties()));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.TaintedItem> TAINTED_GOO =
            ITEMS.registerItem("tainted_goo", me.moonscenty.thaumicrekindled.item.TaintedItem::new);
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.TaintedItem> TAINT_TENDRIL =
            ITEMS.registerItem("taint_tendril", me.moonscenty.thaumicrekindled.item.TaintedItem::new);
    public static final DeferredItem<Item> COIN = ITEMS.registerSimpleItem("coin");
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.KnowledgeFragmentItem> KNOWLEDGE_FRAGMENT =
            ITEMS.register("knowledge_fragment",
                    () -> new me.moonscenty.thaumicrekindled.item.KnowledgeFragmentItem(new Item.Properties()));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.WispyEssenceItem> WISPY_ESSENCE = ITEMS.register(
            "wispy_essence", () -> new me.moonscenty.thaumicrekindled.item.WispyEssenceItem(new Item.Properties()));
    // original ItemManaBean: food 1, saturation 0.5, always edible
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.ManaBeanItem> MANA_BEAN = ITEMS.register(
            "mana_bean", () -> new me.moonscenty.thaumicrekindled.item.ManaBeanItem(new Item.Properties()
                    .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(1).saturationModifier(0.5F)
                            .alwaysEdible().build())));
    public static final Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.CultistArmorItem>> CRIMSON =
            registerCrimson();
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.CrimsonBladeItem> CRIMSON_BLADE =
            ITEMS.register("crimson_blade", () -> new me.moonscenty.thaumicrekindled.item.CrimsonBladeItem(ModTiers.CRIMSON,
                    new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE).attributes(
                            SwordItem.createAttributes(ModTiers.CRIMSON, 4, -2.4F))));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.CrimsonRitesItem> CRIMSON_RITES =
            ITEMS.register("crimson_rites", () -> new me.moonscenty.thaumicrekindled.item.CrimsonRitesItem(
                    new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CULTIST_KNIGHT_SPAWN_EGG =
            ITEMS.register("cultist_knight_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.CULTIST_KNIGHT, 0xFF5055, 0x000080, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CULTIST_CLERIC_SPAWN_EGG =
            ITEMS.register("cultist_cleric_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.CULTIST_CLERIC, 0xFF5055, 0x800000, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> ELDRITCH_CRAB_SPAWN_EGG =
            ITEMS.register("eldritch_crab_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.ELDRITCH_CRAB, 0x555555, 0x550000, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> INHABITED_ZOMBIE_SPAWN_EGG =
            ITEMS.register("inhabited_zombie_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.INHABITED_ZOMBIE, 0x557755, 0x550000, new Item.Properties()));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.block.BannerItem> BANNER = ITEMS.register("banner",
            () -> new me.moonscenty.thaumicrekindled.block.BannerItem(new Item.Properties().stacksTo(16), false));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.block.BannerItem> CRIMSON_BANNER = ITEMS.register(
            "crimson_banner", () -> new me.moonscenty.thaumicrekindled.block.BannerItem(new Item.Properties().stacksTo(16),
                    true));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.PrimordialPearlItem> PRIMORDIAL_PEARL =
            ITEMS.register("primordial_pearl", () -> new me.moonscenty.thaumicrekindled.item.PrimordialPearlItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.LootBagItem> LOOT_BAG_COMMON = ITEMS.register(
            "loot_bag_common", () -> new me.moonscenty.thaumicrekindled.item.LootBagItem(new Item.Properties().stacksTo(16), 0));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.LootBagItem> LOOT_BAG_UNCOMMON = ITEMS.register(
            "loot_bag_uncommon", () -> new me.moonscenty.thaumicrekindled.item.LootBagItem(
                    new Item.Properties().stacksTo(16).rarity(net.minecraft.world.item.Rarity.UNCOMMON), 1));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.LootBagItem> LOOT_BAG_RARE = ITEMS.register(
            "loot_bag_rare", () -> new me.moonscenty.thaumicrekindled.item.LootBagItem(
                    new Item.Properties().stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE), 2));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.RunedTabletItem> RUNED_TABLET = ITEMS.register(
            "runed_tablet", () -> new me.moonscenty.thaumicrekindled.item.RunedTabletItem(new Item.Properties().stacksTo(1)
                    .rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final DeferredItem<net.minecraft.world.item.BucketItem> LIQUID_DEATH_BUCKET = ITEMS.register(
            "liquid_death_bucket", () -> new net.minecraft.world.item.BucketItem(ModFluids.DEATH.get(),
                    new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));

    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> MUNDANE_AMULET = bauble("mundane_amulet");
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> MUNDANE_RING = bauble("mundane_ring");
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> MUNDANE_BELT = bauble("mundane_belt");
    public static final Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.ApprenticeRingItem>> APPRENTICE_RINGS = registerApprenticeRings();
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> RUNIC_AMULET = runic("runic_amulet", 8,
            me.moonscenty.thaumicrekindled.item.bauble.RunicShield.Upgrade.NONE, Rarity.RARE);
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> EMERGENCY_RUNIC_AMULET = runic("emergency_runic_amulet", 7,
            me.moonscenty.thaumicrekindled.item.bauble.RunicShield.Upgrade.EMERGENCY, Rarity.RARE);
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> PROTECTION_RING = runic("protection_ring", 1,
            me.moonscenty.thaumicrekindled.item.bauble.RunicShield.Upgrade.NONE, Rarity.UNCOMMON);
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> RUNIC_RING = runic("runic_ring", 5,
            me.moonscenty.thaumicrekindled.item.bauble.RunicShield.Upgrade.NONE, Rarity.RARE);
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> CHARGED_RUNIC_RING = runic("charged_runic_ring", 4,
            me.moonscenty.thaumicrekindled.item.bauble.RunicShield.Upgrade.CHARGED, Rarity.RARE);
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> REVITALIZING_RUNIC_RING = runic("revitalizing_runic_ring", 4,
            me.moonscenty.thaumicrekindled.item.bauble.RunicShield.Upgrade.HEALING, Rarity.RARE);
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> RUNIC_GIRDLE = runic("runic_girdle", 10,
            me.moonscenty.thaumicrekindled.item.bauble.RunicShield.Upgrade.NONE, Rarity.RARE);
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> KINETIC_RUNIC_GIRDLE = runic("kinetic_runic_girdle", 9,
            me.moonscenty.thaumicrekindled.item.bauble.RunicShield.Upgrade.KINETIC, Rarity.RARE);
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.VisAmuletItem> VIS_STONE = ITEMS.register("vis_stone",
            () -> new me.moonscenty.thaumicrekindled.item.bauble.VisAmuletItem(new Item.Properties().rarity(Rarity.UNCOMMON), 2500, true));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.VisAmuletItem> VIS_AMULET = ITEMS.register("vis_amulet",
            () -> new me.moonscenty.thaumicrekindled.item.bauble.VisAmuletItem(new Item.Properties().rarity(Rarity.RARE), 25000, false));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.HoverGirdleItem> THAUMOSTATIC_GIRDLE = ITEMS.register("thaumostatic_girdle",
            () -> new me.moonscenty.thaumicrekindled.item.bauble.HoverGirdleItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final DeferredItem<Item> TRIPLE_MEAT_TREAT = ITEMS.register("triple_meat_treat",
            () -> new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder()
                    .nutrition(6).saturationModifier(0.8F).alwaysEdible()
                    .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.REGENERATION, 100, 0), 0.66F)
                    .build())));

    private static DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> bauble(String name) {
        return ITEMS.register(name, () -> new me.moonscenty.thaumicrekindled.item.bauble.BaubleItem(new Item.Properties()));
    }

    private static DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.BaubleItem> runic(String name, int charge, me.moonscenty.thaumicrekindled.item.bauble.RunicShield.Upgrade upgrade,
            Rarity rarity) {
        return ITEMS.register(name, () -> new me.moonscenty.thaumicrekindled.item.bauble.BaubleItem(new Item.Properties().rarity(rarity), charge, upgrade));
    }

    private static Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.ApprenticeRingItem>> registerApprenticeRings() {
        Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.bauble.ApprenticeRingItem>> made = new java.util.LinkedHashMap<>();
        Map<String, java.util.function.Supplier<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>>> primals =
                new java.util.LinkedHashMap<>();
        primals.put("air", () -> ModAspects.AIR);
        primals.put("earth", () -> ModAspects.EARTH);
        primals.put("fire", () -> ModAspects.FIRE);
        primals.put("water", () -> ModAspects.WATER);
        primals.put("order", () -> ModAspects.ORDER);
        primals.put("entropy", () -> ModAspects.ENTROPY);
        primals.forEach((name, primal) -> made.put(name, ITEMS.register("apprentice_ring_" + name,
                () -> new me.moonscenty.thaumicrekindled.item.bauble.ApprenticeRingItem(new Item.Properties(), primal))));
        // unmodifiableMap, not Map.copyOf: copyOf's iteration order varies per run and shuffles datagen output
        return Collections.unmodifiableMap(made);
    }

    public static final DeferredItem<Item> ELDRITCH_EYE = ITEMS.register("eldritch_eye",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.ObeliskPlacerItem> OBELISK_PLACER = ITEMS.register(
            "obelisk_placer", () -> new me.moonscenty.thaumicrekindled.item.ObeliskPlacerItem(new Item.Properties().stacksTo(1)
                    .rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> ELDRITCH_GUARDIAN_SPAWN_EGG =
            ITEMS.register("eldritch_guardian_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.ELDRITCH_GUARDIAN, 0x222222, 0x404040, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> MIND_SPIDER_SPAWN_EGG =
            ITEMS.register("mind_spider_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.MIND_SPIDER, 0xAAAAAA, 0x404040, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> ELDRITCH_WARDEN_SPAWN_EGG =
            ITEMS.register("eldritch_warden_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.ELDRITCH_WARDEN, 0x552222, 0x404040, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> ELDRITCH_GOLEM_SPAWN_EGG =
            ITEMS.register("eldritch_golem_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.ELDRITCH_GOLEM, 0x555555, 0x404040, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CULTIST_LEADER_SPAWN_EGG =
            ITEMS.register("cultist_leader_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.CULTIST_LEADER, 0xFF5055, 0x505050, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> CULTIST_PORTAL_SPAWN_EGG =
            ITEMS.register("cultist_portal_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.CULTIST_PORTAL, 0xFF5055, 0xFF50FF, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINTACLE_TINY_SPAWN_EGG =
            ITEMS.register("taintacle_tiny_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINTACLE_TINY, 0xFFC0FF, 0x800090, new Item.Properties()));
    public static final DeferredItem<net.neoforged.neoforge.common.DeferredSpawnEggItem> TAINTACLE_GIANT_SPAWN_EGG =
            ITEMS.register("taintacle_giant_spawn_egg", () -> new net.neoforged.neoforge.common.DeferredSpawnEggItem(
                    ModEntities.TAINTACLE_GIANT, 0xFFC0FF, 0x808080, new Item.Properties()));
    public static final DeferredItem<Item> MIRRORED_GLASS = ITEMS.registerSimpleItem("mirrored_glass");
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.HandMirrorItem> HAND_MIRROR =
            ITEMS.register("hand_mirror", () -> new me.moonscenty.thaumicrekindled.item.HandMirrorItem(
                    new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON)));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.EssentiaResonatorItem> ESSENTIA_RESONATOR =
            ITEMS.register("essentia_resonator", () -> new me.moonscenty.thaumicrekindled.item.EssentiaResonatorItem(
                    new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final DeferredItem<Item> SANITY_CHECKER = ITEMS.register("sanity_checker",
            () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));

    public static final DeferredItem<Item> THAUMIUM_INGOT = ITEMS.registerSimpleItem("thaumium_ingot");
    public static final DeferredItem<Item> THAUMIUM_NUGGET = ITEMS.registerSimpleItem("thaumium_nugget");
    public static final DeferredItem<Item> COPPER_NUGGET = ITEMS.registerSimpleItem("copper_nugget");
    public static final DeferredItem<Item> QUICKSILVER_DROP = ITEMS.registerSimpleItem("quicksilver_drop");
    public static final DeferredItem<Item> SALIS_MUNDUS = ITEMS.registerSimpleItem("salis_mundus");
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.SanitySoapItem> SANITY_SOAP = ITEMS.register(
            "sanity_soap", () -> new me.moonscenty.thaumicrekindled.item.SanitySoapItem(new Item.Properties()));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.SinisterStoneItem> SINISTER_STONE = ITEMS.register(
            "sinister_stone", () -> new me.moonscenty.thaumicrekindled.item.SinisterStoneItem(new Item.Properties()
                    .stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final Map<me.moonscenty.thaumicrekindled.golem.GolemType,
            DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemPlacerItem>> GOLEM_PLACERS = registerGolemPlacers();
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemCoreItem> GOLEM_CORE_BLANK =
            ITEMS.register("golem_core_blank", () -> new me.moonscenty.thaumicrekindled.item.golem.GolemCoreItem(
                    me.moonscenty.thaumicrekindled.golem.GolemParts.NO_CORE, new Item.Properties()));
    public static final java.util.List<DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemCoreItem>> GOLEM_CORES =
            registerGolemCores();
    public static final java.util.List<DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemUpgradeItem>>
            GOLEM_UPGRADES = registerGolemUpgrades();
    public static final java.util.List<DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemDecorationItem>>
            GOLEM_ACCESSORIES = registerGolemAccessories();
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.golem.TravelingTrunkItem> TRAVELING_TRUNK =
            ITEMS.register("traveling_trunk",
                    () -> new me.moonscenty.thaumicrekindled.item.golem.TravelingTrunkItem(new Item.Properties()));
    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemBellItem> GOLEMANCERS_BELL =
            ITEMS.register("golemancers_bell",
                    () -> new me.moonscenty.thaumicrekindled.item.golem.GolemBellItem(new Item.Properties()));

    public static final DeferredItem<me.moonscenty.thaumicrekindled.item.BathSaltsItem> BATH_SALTS = ITEMS.register(
            "bath_salts", () -> new me.moonscenty.thaumicrekindled.item.BathSaltsItem(new Item.Properties()));
    public static final DeferredItem<net.minecraft.world.item.BucketItem> PURIFYING_FLUID_BUCKET = ITEMS.register(
            "purifying_fluid_bucket", () -> new net.minecraft.world.item.BucketItem(ModFluids.PURIFYING.get(),
                    new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));

    public static final DeferredItem<Item> ENCHANTED_FABRIC = ITEMS.registerSimpleItem("enchanted_fabric");
    public static final DeferredItem<AlumentumItem> ALUMENTUM =
            ITEMS.register("alumentum", () -> new AlumentumItem(new Item.Properties()));

    public static final DeferredItem<Item> FILTER = ITEMS.registerSimpleItem("filter");

    public static final DeferredItem<Item> PHIAL = ITEMS.register("phial",
            () -> new PhialItem(new Item.Properties()));

    public static final DeferredItem<Item> JAR_LABEL = ITEMS.register("jar_label",
            () -> new JarLabelItem(new Item.Properties()));


    public static final DeferredItem<Item> VOID_SEED = ITEMS.registerSimpleItem("void_seed");

    public static final DeferredItem<Item> VOID_INGOT = ITEMS.registerSimpleItem("void_ingot");

    public static final DeferredItem<Item> VOID_NUGGET = ITEMS.registerSimpleItem("void_nugget");



    public static final DeferredItem<Item> TALLOW = ITEMS.registerSimpleItem("tallow");

    private static Map<String, DeferredItem<Item>> registerWandRods() {
        Map<String, DeferredItem<Item>> rods = new java.util.LinkedHashMap<>();
        String[] stuffs = {"greatwood", "silverwood", "reed", "obsidian", "blaze", "ice", "quartz", "bone"};
        for (String stuff : stuffs) {
            rods.put(stuff, ITEMS.registerSimpleItem("wand_rod_" + stuff));
        }
        for (String stuff : stuffs) {
            rods.put(stuff + "_staff", ITEMS.registerSimpleItem("wand_rod_" + stuff + "_staff"));
        }
        rods.put("primal_staff", ITEMS.registerSimpleItem("wand_rod_primal_staff"));
        return rods;
    }

    // suppliers: aspect holders are not registered yet when this class loads
    // costs are the original's, in hundredths of vis
    private static Map<String, DeferredItem<FocusItem>> registerFoci() {
        Map<String, Supplier<Focus>> kinds = new java.util.LinkedHashMap<>();
        kinds.put("fire", () -> Focus.of(0xE55104, AspectList.of(ModAspects.FIRE, 10))
                .heldDown().casts(Thrown::fire));
        kinds.put("frost", () -> Focus.of(0x4F69CC, AspectList.of(ModAspects.WATER, 5)
                .add(ModAspects.FIRE, 2).add(ModAspects.ENTROPY, 2))
                .cooldown(200).casts(Thrown::frost));
        kinds.put("shock", () -> Focus.of(0x9FB3BF, AspectList.of(ModAspects.AIR, 25))
                .heldDown().cooldown(250).casts(Shock::cast));
        kinds.put("excavation", () -> Focus.of(0x064006, AspectList.of(ModAspects.EARTH, 15))
                .heldDown().reaching(10.0, true).paidBySpell().casts(Excavation::cast));
        kinds.put("hellbat", () -> Focus.of(0xDC3602, AspectList.of(ModAspects.FIRE, 200)
                .add(ModAspects.ENTROPY, 100).add(ModAspects.AIR, 100)).cooldown(1000).casts(Hellbat::cast));
        kinds.put("pech", () -> Focus.of(0x229944, AspectList.of(ModAspects.EARTH, 10)
                .add(ModAspects.ENTROPY, 10).add(ModAspects.WATER, 10))
                .cooldown(250).casts(Thrown::pech));
        kinds.put("hole", () -> Focus.of(0x091429, AspectList.of(ModAspects.ENTROPY, 10)
                .add(ModAspects.AIR, 10)).reaching(Casting.HAND, true).wet().paidBySpell().casts(Hole::cast));
        kinds.put("primal", () -> Focus.of(0xA5A1C1, primalCost())
                .cooldown(500).casts(Thrown::primal));
        kinds.put("trade", () -> Focus.of(0x857B93, AspectList.of(ModAspects.ENTROPY, 5)
                .add(ModAspects.EARTH, 5).add(ModAspects.ORDER, 5)).reaching(Casting.HAND, true).paidBySpell()
                .casts(Swapping::trade));
        kinds.put("warding", () -> Focus.of(0xFFE7CF, AspectList.of(ModAspects.EARTH, 25)
                .add(ModAspects.ORDER, 25).add(ModAspects.WATER, 10)).reaching(Casting.HAND, true).wet()
                .casts(me.moonscenty.thaumicrekindled.wand.spell.Wards::cast));

        Map<String, DeferredItem<FocusItem>> made = new java.util.LinkedHashMap<>();
        kinds.forEach((name, kind) -> made.put(name, ITEMS.register("focus_" + name,
                () -> new FocusItem(kind.get(), new Item.Properties()))));
        return Collections.unmodifiableMap(made);
    }

    // the original's random surcharge is added in FocusItem.primalCost
    private static AspectList primalCost() {
        return AspectList.eachPrimal(50);
    }

    private static Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.MeatChunkItem>> registerMeatChunks() {
        Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.MeatChunkItem>> made = new java.util.LinkedHashMap<>();
        for (String meat : new String[] {"beef", "chicken", "pork", "fish"}) {
            made.put(meat, ITEMS.register(meat + "_chunk", me.moonscenty.thaumicrekindled.item.MeatChunkItem::new));
        }
        return made;
    }

    private static Map<String, DeferredItem<RobeItem>> registerRobes() {
        Map<String, DeferredItem<RobeItem>> made = new java.util.LinkedHashMap<>();
        robe(made, "cloth_chest", ArmorItem.Type.CHESTPLATE, ModArmorMaterials.CLOTH,
                ModArmorMaterials.CLOTH_LASTS, 2, false);
        robe(made, "cloth_legs", ArmorItem.Type.LEGGINGS, ModArmorMaterials.CLOTH,
                ModArmorMaterials.CLOTH_LASTS, 2, false);
        robe(made, "cloth_boots", ArmorItem.Type.BOOTS, ModArmorMaterials.CLOTH,
                ModArmorMaterials.CLOTH_LASTS, 1, false);
        robe(made, "void_robe_helm", ArmorItem.Type.HELMET, ModArmorMaterials.VOID_ROBE,
                ModArmorMaterials.VOID_ROBE_LASTS, 5, true);
        robe(made, "void_robe_chest", ArmorItem.Type.CHESTPLATE, ModArmorMaterials.VOID_ROBE,
                ModArmorMaterials.VOID_ROBE_LASTS, 5, true);
        robe(made, "void_robe_legs", ArmorItem.Type.LEGGINGS, ModArmorMaterials.VOID_ROBE,
                ModArmorMaterials.VOID_ROBE_LASTS, 5, true);
        return Collections.unmodifiableMap(made);
    }

    private static void robe(Map<String, DeferredItem<RobeItem>> into, String name, ArmorItem.Type type,
            DeferredHolder<ArmorMaterial, ArmorMaterial> material, int lasts, int discount, boolean drab) {
        into.put(name, ITEMS.register(name, () -> new RobeItem(material, type, discount, drab,
                new Item.Properties().durability(type.getDurability(lasts)))));
    }

    private static Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.CultistArmorItem>> registerCrimson() {
        Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.CultistArmorItem>> made = new java.util.LinkedHashMap<>();
        var robe = me.moonscenty.thaumicrekindled.item.CultistArmorItem.Kind.ROBE;
        var plate = me.moonscenty.thaumicrekindled.item.CultistArmorItem.Kind.PLATE;
        crimson(made, "crimson_robe_helm", ArmorItem.Type.HELMET, robe, ModArmorMaterials.CRIMSON_ROBE);
        crimson(made, "crimson_robe_chest", ArmorItem.Type.CHESTPLATE, robe, ModArmorMaterials.CRIMSON_ROBE);
        crimson(made, "crimson_robe_legs", ArmorItem.Type.LEGGINGS, robe, ModArmorMaterials.CRIMSON_ROBE);
        crimson(made, "crimson_plate_helm", ArmorItem.Type.HELMET, plate, ModArmorMaterials.CRIMSON_PLATE);
        crimson(made, "crimson_plate_chest", ArmorItem.Type.CHESTPLATE, plate, ModArmorMaterials.CRIMSON_PLATE);
        crimson(made, "crimson_plate_legs", ArmorItem.Type.LEGGINGS, plate, ModArmorMaterials.CRIMSON_PLATE);
        var praetor = me.moonscenty.thaumicrekindled.item.CultistArmorItem.Kind.PRAETOR;
        crimson(made, "crimson_praetor_helm", ArmorItem.Type.HELMET, praetor, ModArmorMaterials.CRIMSON_PRAETOR);
        crimson(made, "crimson_praetor_chest", ArmorItem.Type.CHESTPLATE, praetor, ModArmorMaterials.CRIMSON_PRAETOR);
        crimson(made, "crimson_praetor_legs", ArmorItem.Type.LEGGINGS, praetor, ModArmorMaterials.CRIMSON_PRAETOR);
        crimson(made, "crimson_boots", ArmorItem.Type.BOOTS, me.moonscenty.thaumicrekindled.item.CultistArmorItem.Kind.BOOTS,
                ModArmorMaterials.CRIMSON_BOOTS);
        return Collections.unmodifiableMap(made);
    }

    private static void crimson(Map<String, DeferredItem<me.moonscenty.thaumicrekindled.item.CultistArmorItem>> into,
            String name, ArmorItem.Type type, me.moonscenty.thaumicrekindled.item.CultistArmorItem.Kind kind,
            DeferredHolder<ArmorMaterial, ArmorMaterial> material) {
        int lasts = kind == me.moonscenty.thaumicrekindled.item.CultistArmorItem.Kind.PRAETOR
                ? ModArmorMaterials.PRAETOR_LASTS : ModArmorMaterials.CRIMSON_LASTS;
        into.put(name, ITEMS.register(name, () -> new me.moonscenty.thaumicrekindled.item.CultistArmorItem(material, type,
                kind, new Item.Properties().durability(type.getDurability(lasts)))));
    }

    private static Map<String, DeferredItem<FortressArmorItem>> registerFortress() {
        Map<String, DeferredItem<FortressArmorItem>> made = new java.util.LinkedHashMap<>();
        Map<String, ArmorItem.Type> pieces = new java.util.LinkedHashMap<>();
        pieces.put("fortress_helm", ArmorItem.Type.HELMET);
        pieces.put("fortress_chest", ArmorItem.Type.CHESTPLATE);
        pieces.put("fortress_legs", ArmorItem.Type.LEGGINGS);
        pieces.forEach((name, type) -> made.put(name, ITEMS.register(name,
                () -> new FortressArmorItem(ModArmorMaterials.FORTRESS, type,
                        ModArmorMaterials.FORTRESS_LASTS, new Item.Properties()))));
        return Collections.unmodifiableMap(made);
    }

    private static Map<me.moonscenty.thaumicrekindled.item.ForeignMetal, DeferredItem<Item>> registerForeign(String kind) {
        Map<me.moonscenty.thaumicrekindled.item.ForeignMetal, DeferredItem<Item>> made =
                new java.util.EnumMap<>(me.moonscenty.thaumicrekindled.item.ForeignMetal.class);
        for (me.moonscenty.thaumicrekindled.item.ForeignMetal metal : me.moonscenty.thaumicrekindled.item.ForeignMetal.values()) {
            made.put(metal, ITEMS.registerSimpleItem(metal.getSerializedName() + kind));
        }
        return made;
    }

    private static Map<String, DeferredItem<Item>> registerWandCaps() {
        Map<String, DeferredItem<Item>> caps = new java.util.LinkedHashMap<>();
        for (String metal : new String[] {"iron", "copper", "gold", "silver", "thaumium", "void"}) {
            caps.put(metal, ITEMS.registerSimpleItem("wand_cap_" + metal));
        }
        return caps;
    }

    // metals named inline rather than in static fields, so this does not depend on field init order
    private static Map<String, DeferredItem<Item>> registerMetalTools() {
        Map<String, DeferredItem<Item>> made = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, Tier> forging
                : List.of(Map.entry("thaumium", ModTiers.THAUMIUM), Map.entry("void", ModTiers.VOID))) {
            String metal = forging.getKey();
            Tier tier = forging.getValue();
            made.put(metal + "_pickaxe", ITEMS.register(metal + "_pickaxe",
                    () -> new PickaxeItem(tier, new Item.Properties().rarity(Rarity.UNCOMMON).attributes(
                            PickaxeItem.createAttributes(tier, 1.0F, -2.8F)))));
            made.put(metal + "_axe", ITEMS.register(metal + "_axe",
                    () -> new AxeItem(tier, new Item.Properties().rarity(Rarity.UNCOMMON).attributes(
                            AxeItem.createAttributes(tier, 6.0F, -3.1F)))));
            made.put(metal + "_shovel", ITEMS.register(metal + "_shovel",
                    () -> new ShovelItem(tier, new Item.Properties().rarity(Rarity.UNCOMMON).attributes(
                            ShovelItem.createAttributes(tier, 1.5F, -3.0F)))));
            made.put(metal + "_sword", ITEMS.register(metal + "_sword",
                    () -> new SwordItem(tier, new Item.Properties().rarity(Rarity.UNCOMMON).attributes(
                            SwordItem.createAttributes(tier, 4, -2.4F)))));
            made.put(metal + "_hoe", ITEMS.register(metal + "_hoe",
                    () -> new HoeItem(tier, new Item.Properties().rarity(Rarity.UNCOMMON).attributes(
                            HoeItem.createAttributes(tier, -tier.getAttackDamageBonus(), -1.0F))) {
                        // original hoes take enchantments poorly
                        @Override
                        public int getEnchantmentValue() {
                            return 5;
                        }
                    }));
        }
        return Collections.unmodifiableMap(made);
    }

    private static Map<String, DeferredItem<Item>> registerElementalTools() {
        Tier tier = ModTiers.ELEMENTAL;
        Map<String, DeferredItem<Item>> made = new java.util.LinkedHashMap<>();
        made.put("elemental_axe", ITEMS.register("elemental_axe",
                () -> new me.moonscenty.thaumicrekindled.item.tool.ElementalAxeItem(tier,
                        new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)
                                        .attributes(AxeItem.createAttributes(tier, 6.0F, -3.1F)))));
        made.put("elemental_pickaxe", ITEMS.register("elemental_pickaxe",
                () -> new me.moonscenty.thaumicrekindled.item.tool.ElementalPickaxeItem(tier,
                        new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)
                                        .attributes(PickaxeItem.createAttributes(tier, 1.0F, -2.8F)))));
        made.put("elemental_sword", ITEMS.register("elemental_sword",
                () -> new me.moonscenty.thaumicrekindled.item.tool.ElementalSwordItem(tier,
                        new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)
                                        .attributes(SwordItem.createAttributes(tier, 4, -2.4F)))));
        made.put("elemental_shovel", ITEMS.register("elemental_shovel",
                () -> new me.moonscenty.thaumicrekindled.item.tool.ElementalShovelItem(tier,
                        new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)
                                        .attributes(ShovelItem.createAttributes(tier, 1.5F, -3.0F)))));
        made.put("elemental_hoe", ITEMS.register("elemental_hoe",
                () -> new me.moonscenty.thaumicrekindled.item.tool.ElementalHoeItem(tier,
                        new Item.Properties().rarity(net.minecraft.world.item.Rarity.RARE)
                                .attributes(HoeItem.createAttributes(tier, -tier.getAttackDamageBonus(), -1.0F)))));
        return Collections.unmodifiableMap(made);
    }

    private static Map<String, DeferredItem<Item>> registerMetalArmour() {
        Map<String, DeferredItem<Item>> made = new java.util.LinkedHashMap<>();
        Map<String, DeferredHolder<ArmorMaterial, ArmorMaterial>> metals =
                Map.of("thaumium", ModArmorMaterials.THAUMIUM, "void", ModArmorMaterials.VOID);
        Map<String, Integer> lasts =
                Map.of("thaumium", ModArmorMaterials.THAUMIUM_LASTS, "void", ModArmorMaterials.VOID_LASTS);
        for (String metal : new String[] {"thaumium", "void"}) {
            for (ArmorItem.Type type : new ArmorItem.Type[] {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE,
                    ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS}) {
                made.put(metal + "_" + type.getName(), ITEMS.register(metal + "_" + type.getName(),
                        () -> new ArmorItem(metals.get(metal), type,
                                new Item.Properties().durability(type.getDurability(lasts.get(metal)))
                                        .rarity(Rarity.UNCOMMON))));
            }
        }
        return Collections.unmodifiableMap(made);
    }

    private static Map<String, DeferredItem<Item>> registerInertCaps() {
        Map<String, DeferredItem<Item>> caps = new java.util.LinkedHashMap<>();
        for (String metal : new String[] {"silver", "thaumium", "void"}) {
            caps.put(metal, ITEMS.registerSimpleItem("wand_cap_" + metal + "_inert"));
        }
        return caps;
    }

    private static Map<CrystalType, DeferredItem<me.moonscenty.thaumicrekindled.item.PrimalArrowItem>> registerPrimalArrows() {
        Map<CrystalType, DeferredItem<me.moonscenty.thaumicrekindled.item.PrimalArrowItem>> arrows =
                new EnumMap<>(CrystalType.class);
        for (CrystalType type : CrystalType.values()) {
            arrows.put(type, ITEMS.register("primal_arrow_" + type.getName(),
                    () -> new me.moonscenty.thaumicrekindled.item.PrimalArrowItem(type, new Item.Properties())));
        }
        return Collections.unmodifiableMap(arrows);
    }

    private static Map<me.moonscenty.thaumicrekindled.golem.GolemType,
            DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemPlacerItem>> registerGolemPlacers() {
        Map<me.moonscenty.thaumicrekindled.golem.GolemType, DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemPlacerItem>>
                placers = new EnumMap<>(me.moonscenty.thaumicrekindled.golem.GolemType.class);
        for (me.moonscenty.thaumicrekindled.golem.GolemType type : me.moonscenty.thaumicrekindled.golem.GolemType.values()) {
            placers.put(type, ITEMS.register(type.id() + "_golem",
                    () -> new me.moonscenty.thaumicrekindled.item.golem.GolemPlacerItem(type, new Item.Properties())));
        }
        return Collections.unmodifiableMap(placers);
    }

    private static java.util.List<DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemCoreItem>> registerGolemCores() {
        java.util.List<DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemCoreItem>> cores = new java.util.ArrayList<>();
        for (int core = 0; core < me.moonscenty.thaumicrekindled.golem.GolemParts.CORES; core++) {
            int which = core;
            cores.add(ITEMS.register("golem_core_" + me.moonscenty.thaumicrekindled.golem.GolemParts.CORE_NAMES[core],
                    () -> new me.moonscenty.thaumicrekindled.item.golem.GolemCoreItem(which, new Item.Properties())));
        }
        return java.util.List.copyOf(cores);
    }

    private static java.util.List<DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemUpgradeItem>>
            registerGolemUpgrades() {
        java.util.List<DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemUpgradeItem>> upgrades =
                new java.util.ArrayList<>();
        for (int upgrade = 0; upgrade < me.moonscenty.thaumicrekindled.golem.GolemParts.UPGRADE_NAMES.length; upgrade++) {
            int which = upgrade;
            upgrades.add(ITEMS.register("golem_upgrade_" + me.moonscenty.thaumicrekindled.golem.GolemParts.UPGRADE_NAMES[upgrade],
                    () -> new me.moonscenty.thaumicrekindled.item.golem.GolemUpgradeItem(which, new Item.Properties())));
        }
        return java.util.List.copyOf(upgrades);
    }

    private static java.util.List<DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemDecorationItem>>
            registerGolemAccessories() {
        java.util.List<DeferredItem<me.moonscenty.thaumicrekindled.item.golem.GolemDecorationItem>> accessories =
                new java.util.ArrayList<>();
        for (int index = 0; index < me.moonscenty.thaumicrekindled.golem.GolemParts.ACCESSORIES.length; index++) {
            char accessory = me.moonscenty.thaumicrekindled.golem.GolemParts.ACCESSORIES[index];
            accessories.add(ITEMS.register("golem_" + me.moonscenty.thaumicrekindled.golem.GolemParts.ACCESSORY_NAMES[index],
                    () -> new me.moonscenty.thaumicrekindled.item.golem.GolemDecorationItem(accessory, new Item.Properties())));
        }
        return java.util.List.copyOf(accessories);
    }

    private static Map<CrystalType, DeferredItem<Item>> registerShards() {
        Map<CrystalType, DeferredItem<Item>> shards = new EnumMap<>(CrystalType.class);
        for (CrystalType type : CrystalType.values()) {
            shards.put(type, ITEMS.registerSimpleItem(type.getName() + "_shard"));
        }
        return Collections.unmodifiableMap(shards);
    }
}
