package me.moonscenty.thaumicrekindled.datagen;

import java.util.function.BiConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class ModChestLootProvider implements LootTableSubProvider {
    public static final ResourceKey<LootTable> WIZARD_TOWER = ResourceKey.create(Registries.LOOT_TABLE,
            ThaumicRekindled.id("chests/wizard_tower"));

    public ModChestLootProvider(HolderLookup.Provider registries) {
    }

    // original ComponentWizardTower.towerChestContents, four to nine draws
    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output) {
        output.accept(WIZARD_TOWER, LootTable.lootTable().withPool(LootPool.lootPool()
                .setRolls(UniformGenerator.between(4, 9))
                .add(entry(Items.GLOWSTONE_DUST, 1, 3, 3))
                .add(entry(Items.GLASS_BOTTLE, 1, 5, 10))
                .add(entry(Items.GOLD_NUGGET, 1, 3, 5))
                .add(entry(Items.FIRE_CHARGE, 1, 1, 5))
                .add(entry(Items.SKELETON_SKULL, 1, 1, 3))
                .add(entry(ModItems.KNOWLEDGE_FRAGMENT.get(), 1, 3, 20))
                .add(entry(ModItems.ALUMENTUM.get(), 1, 1, 5))
                .add(entry(ModBlocks.NITOR.get(), 1, 1, 5))
                .add(entry(ModItems.THAUMIUM_INGOT.get(), 1, 2, 5))
                .add(entry(ModItems.THAUMONOMICON.get(), 1, 1, 20))));
    }

    private static LootItem.Builder<?> entry(ItemLike item, int least, int most, int weight) {
        LootItem.Builder<?> entry = LootItem.lootTableItem(item).setWeight(weight);
        if (most > least) {
            entry.apply(SetItemCountFunction.setCount(UniformGenerator.between(least, most)));
        }
        return entry;
    }
}
