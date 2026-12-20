package me.moonscenty.thaumicrekindled.item;

import java.util.List;
import java.util.Map;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.LootTableLoadEvent;

// original Config chest loot: the original drew a chest's picks from one list with the game's own items in it;
// here the game's items keep their own pools, so this pool draws as often and stands an empty entry in for them
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class ChestLoot {
    private record Chest(int least, int most, int theirs, int common, int uncommon, boolean extras) {
    }

    // picks as ChestGenHooks counted them, and the 1.7.10 game's weights in that chest, Forge's book included
    private static final Map<String, Chest> CHESTS = Map.of(
            "chests/simple_dungeon", new Chest(8, 8, 108, 5, 4, true),
            "chests/jungle_temple", new Chest(2, 6, 73, 5, 4, true),
            "chests/desert_pyramid", new Chest(2, 6, 87, 5, 4, true),
            "chests/abandoned_mineshaft", new Chest(3, 6, 80, 4, 3, true),
            "chests/stronghold_corridor", new Chest(2, 3, 99, 4, 3, true),
            "chests/stronghold_crossing", new Chest(1, 4, 62, 4, 3, true),
            "chests/stronghold_library", new Chest(1, 4, 44, 4, 3, true),
            // villageBlacksmith, split three ways in this game
            "chests/village/village_weaponsmith", new Chest(3, 8, 94, 0, 0, false),
            "chests/village/village_toolsmith", new Chest(3, 8, 94, 0, 0, false),
            "chests/village/village_armorer", new Chest(3, 8, 94, 0, 0, false));

    // original: one vis stone made at start-up with up to four of each primal, the same in every chest
    private static AspectList visStoneHolds;

    private ChestLoot() {
    }

    private static AspectList visStoneHolds() {
        if (visStoneHolds == null) {
            java.util.Random random = new java.util.Random();
            AspectList holds = AspectList.EMPTY;
            for (var primal : ModAspects.primals()) {
                holds = holds.add(primal, random.nextInt(5) * 100);
            }
            visStoneHolds = holds;
        }
        return visStoneHolds;
    }

    @SubscribeEvent
    public static void loaded(LootTableLoadEvent event) {
        ResourceLocation name = event.getName();
        Chest chest = "minecraft".equals(name.getNamespace()) ? CHESTS.get(name.getPath()) : null;
        if (chest == null) {
            return;
        }
        LootPool.Builder pool = LootPool.lootPool().name(ThaumicRekindled.MODID + ":chest")
                .setRolls(UniformGenerator.between(chest.least(), chest.most()))
                .add(EmptyLootItem.emptyItem().setWeight(chest.theirs()));
        if (chest.extras()) {
            for (ItemLike common : List.<ItemLike>of(ModItems.LOOT_BAG_COMMON, ModItems.THAUMIUM_INGOT, ModItems.AMBER)) {
                pool.add(counted(common, chest.common(), 1, 3));
            }
            for (ItemLike uncommon : List.<ItemLike>of(ModItems.LOOT_BAG_UNCOMMON, ModItems.MUNDANE_AMULET,
                    ModItems.MUNDANE_RING, ModItems.MUNDANE_BELT, ModItems.KNOWLEDGE_FRAGMENT)) {
                pool.add(counted(uncommon, chest.uncommon(), 1, 2));
            }
            if (name.getPath().equals("chests/stronghold_library")) {
                pool.add(counted(ModItems.KNOWLEDGE_FRAGMENT, 20, 3, 6));
            }
            for (ItemLike rare : List.<ItemLike>of(ModItems.LOOT_BAG_RARE, ModItems.THAUMONOMICON,
                    ModItems.METAL_TOOLS.get("thaumium_sword"), ModItems.METAL_TOOLS.get("thaumium_pickaxe"),
                    ModItems.METAL_TOOLS.get("thaumium_axe"), ModItems.METAL_TOOLS.get("thaumium_hoe"),
                    ModItems.PROTECTION_RING, ModItems.APPRENTICE_RINGS.get("air"),
                    ModItems.APPRENTICE_RINGS.get("fire"), ModItems.APPRENTICE_RINGS.get("water"),
                    ModItems.APPRENTICE_RINGS.get("earth"), ModItems.APPRENTICE_RINGS.get("order"),
                    ModItems.APPRENTICE_RINGS.get("entropy"))) {
                pool.add(LootItem.lootTableItem(rare).setWeight(1));
            }
            pool.add(LootItem.lootTableItem(ModItems.VIS_STONE).setWeight(1)
                    .apply(SetComponentsFunction.setComponent(ModDataComponents.VIS.get(), visStoneHolds())));
        } else {
            pool.add(counted(ModItems.THAUMIUM_INGOT, 10, 1, 3));
        }
        event.getTable().addPool(pool.build());
    }

    private static LootItem.Builder<?> counted(ItemLike item, int weight, int least, int most) {
        return LootItem.lootTableItem(item).setWeight(weight)
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(least, most)));
    }
}
