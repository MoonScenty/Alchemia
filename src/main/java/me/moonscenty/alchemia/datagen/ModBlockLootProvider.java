package me.moonscenty.alchemia.datagen;

import java.util.Set;

import me.moonscenty.alchemia.block.CrystalType;
import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.ModDataComponents;
import me.moonscenty.alchemia.registry.ModItems;
import me.moonscenty.alchemia.registry.StoneSet;
import me.moonscenty.alchemia.registry.WoodSet;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    // original getItemDropped/damageDropped: each part gives back what it was built from
    private void advancedFurnace() {
        var block = ModBlocks.ADVANCED_ALCHEMICAL_FURNACE.get();
        var pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
        for (var part : me.moonscenty.alchemia.block.AdvancedAlchemicalFurnaceBlock.Part.values()) {
            net.minecraft.world.level.ItemLike item = switch (part) {
                case CORE -> ModBlocks.ESSENTIA_SMELTER.get();
                case NOZZLE, BOTTOM_CORNER -> ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get();
                case TOP_EDGE -> ModBlocks.ALCHEMICAL_CONSTRUCT.get();
                case TOP_CORNER -> ModBlocks.ALEMBIC.get();
            };
            pool.add(LootItem.lootTableItem(item).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                    .setProperties(StatePropertiesPredicate.Builder.properties()
                            .hasProperty(me.moonscenty.alchemia.block.AdvancedAlchemicalFurnaceBlock.PART, part))));
        }
        add(block, LootTable.lootTable().withPool(applyExplosionCondition(block, pool)));
    }

    @Override
    protected void generate() {
        add(ModBlocks.AMBER_ORE.get(), this::createAmberOreDrops);
        add(ModBlocks.DEEPSLATE_AMBER_ORE.get(), this::createAmberOreDrops);
        add(ModBlocks.CINNABAR_ORE.get(), block -> createOreDrop(block, ModItems.RAW_CINNABAR.get()));
        add(ModBlocks.DEEPSLATE_CINNABAR_ORE.get(), block -> createOreDrop(block, ModItems.RAW_CINNABAR.get()));

        dropSelf(ModBlocks.THAUMIUM_BLOCK.get());

        for (WoodSet wood : ModBlocks.WOODS) {
            dropSelf(wood.log().get());
            dropSelf(wood.planks().get());
            dropSelf(wood.stairs().get());
            dropSelf(wood.sapling().get());
            add(wood.slab().get(), this::createSlabItemTable);
        }
        add(ModBlocks.GREATWOOD.leaves().get(), block -> leaves(block, ModBlocks.GREATWOOD.sapling().get(),
                1 / 44F, 1 / 40F, 1 / 36F, 1 / 28F));
        add(ModBlocks.SILVERWOOD.leaves().get(), block -> createSilverwoodLeavesDrops(block, ModBlocks.SILVERWOOD.sapling().get()));

        dropSelf(ModBlocks.ARCANE_STONE.get());
        dropSelf(ModBlocks.OBSIDIAN_TILE.get());
        // ManaPodBlock.getDrops gives the beans with the pod's aspect
        add(ModBlocks.MANA_POD.get(), noDrop());
        dropSelf(ModBlocks.OBSIDIAN_TOTEM.get());
        // original damageDropped: the charged totem leaves a tile
        dropOther(ModBlocks.CHARGED_OBSIDIAN_TOTEM.get(), ModBlocks.OBSIDIAN_TILE.get());
        for (StoneSet set : ModBlocks.STONE_SETS) {
            dropSelf(set.block().get());
            dropSelf(set.stairs().get());
            add(set.slab().get(), this::createSlabItemTable);
        }
        // original damageDropped: both halves come back as tables
        dropOther(ModBlocks.RESEARCH_TABLE.get(), ModBlocks.WOODEN_TABLE.get());
        dropSelf(ModBlocks.CRUCIBLE.get());
        dropSelf(ModBlocks.TUBE.get());
        dropSelf(ModBlocks.TUBE_VALVE.get());
        dropSelf(ModBlocks.TUBE_ONEWAY.get());
        dropSelf(ModBlocks.TUBE_RESTRICT.get());
        dropSelf(ModBlocks.TUBE_FILTER.get());
        dropSelf(ModBlocks.TUBE_BUFFER.get());
        for (var jar : java.util.List.of(ModBlocks.JAR, ModBlocks.VOID_JAR)) {
            add(jar.get(), block -> createSingleItemTable(block).apply(
                    CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                            .include(ModDataComponents.CONTENTS.get())
                            .include(ModDataComponents.ESSENTIA.get())));
        }
        add(ModBlocks.NODE_JAR.get(), block -> createSingleItemTable(block).apply(
                CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(ModDataComponents.JARRED_NODE.get())));
        add(ModBlocks.BRAIN_JAR.get(), block -> createSingleItemTable(block).apply(
                CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                        .include(ModDataComponents.STORED_XP.get())));
        dropSelf(ModBlocks.ESSENTIA_SMELTER.get());
        dropSelf(ModBlocks.ALEMBIC.get());
        dropSelf(ModBlocks.ARCANE_WORKBENCH.get());
        dropSelf(ModBlocks.FOCAL_MANIPULATOR.get());
        dropSelf(ModBlocks.BELLOWS.get());
        dropSelf(ModBlocks.CENTRIFUGE.get());
        for (var mirror : java.util.List.of(ModBlocks.MIRROR.get(), ModBlocks.MIRROR_ESSENTIA.get())) {
            add(mirror, block -> createSingleItemTable(block).apply(
                    CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                            .include(ModDataComponents.MIRROR_LINK.get())));
        }
        add(ModBlocks.INFERNAL_FURNACE.get(), noDrop());
        advancedFurnace();
        add(ModBlocks.FURNACE_SHELL.get(), block -> {
            LootPool.Builder pool = LootPool.lootPool().setRolls(ConstantValue.exactly(1));
            for (int cell = 1; cell <= me.moonscenty.alchemia.block.FurnaceShellBlock.BARS; cell++) {
                pool.add(LootItem.lootTableItem(me.moonscenty.alchemia.block.FurnaceShellBlock.original(cell).getBlock())
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(me.moonscenty.alchemia.block.FurnaceShellBlock.CELL, cell))));
            }
            return LootTable.lootTable().withPool(applyExplosionCondition(block, pool));
        });
        dropSelf(ModBlocks.WOODEN_TABLE.get());
        dropSelf(ModBlocks.DECONSTRUCTION_TABLE.get());
        dropSelf(ModBlocks.ETHEREAL_BLOOM.get());
        dropSelf(ModBlocks.ARCANE_BORE.get());
        dropSelf(ModBlocks.ARCANE_BORE_BASE.get());
        dropOther(ModBlocks.THAUMATORIUM.get(), ModBlocks.ALCHEMICAL_CONSTRUCT.get());
        dropSelf(ModBlocks.MNEMONIC_MATRIX.get());
        dropSelf(ModBlocks.ALCHEMICAL_CONSTRUCT.get());
        dropSelf(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get());
        dropSelf(ModBlocks.CRYSTALLIZER.get());
        dropSelf(ModBlocks.ARCANE_LAMP.get());
        dropSelf(ModBlocks.GROWTH_LAMP.get());
        dropSelf(ModBlocks.FERTILITY_LAMP.get());
        dropSelf(ModBlocks.HUNGRY_CHEST.get());
        dropSelf(ModBlocks.LEVITATOR.get());
        dropSelf(ModBlocks.FLUX_SCRUBBER.get());
        dropSelf(ModBlocks.ESSENTIA_RESERVOIR.get());
        dropSelf(ModBlocks.COMPOUND_RECHARGE_FOCUS.get());
        dropSelf(ModBlocks.ITEM_GRATE.get());
        dropSelf(ModBlocks.ARCANE_EAR.get());
        dropSelf(ModBlocks.BARRIER_STONE.get());
        dropSelf(ModBlocks.TRAVEL_STONE.get());
        // original BlockTaint drops, though its material lets no tool harvest it
        add(ModBlocks.FLESH_BLOCK.get(), block -> createSingleItemTableWithSilkTouch(block, Items.ROTTEN_FLESH,
                ConstantValue.exactly(9)));
        ModBlocks.TALLOW_CANDLES.values().forEach(candle -> dropSelf(candle.get()));
        dropSelf(ModBlocks.SPA.get());
        dropSelf(ModBlocks.RECHARGE_PEDESTAL.get());
        dropSelf(ModBlocks.NODE_STABILIZER.get());
        dropSelf(ModBlocks.ADVANCED_NODE_STABILIZER.get());
        dropSelf(ModBlocks.NODE_TRANSDUCER.get());
        dropSelf(ModBlocks.VIS_RELAY.get());
        dropSelf(ModBlocks.WORKBENCH_CHARGER.get());
        dropOther(ModBlocks.SILVERWOOD_KNOT.get(), ModBlocks.SILVERWOOD.log().get());
        dropSelf(ModBlocks.ARCANE_PEDESTAL.get());
        dropSelf(ModBlocks.INFUSION_MATRIX.get());
        // original BlockStoneDevice 3 and 4 gave back bricks and stone
        add(ModBlocks.ARCANE_PILLAR.get(), block -> LootTable.lootTable()
                .withPool(applyExplosionCondition(block, LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ModBlocks.ARCANE_STONE.get())
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(me.moonscenty.alchemia.block.ArcanePillarBlock.TOP, true))))))
                .withPool(applyExplosionCondition(block, LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ModBlocks.ARCANE_STONE_BRICKS.block().get())
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(me.moonscenty.alchemia.block.ArcanePillarBlock.TOP, false)))))));
        for (var stone : java.util.List.of(ModBlocks.ANCIENT_ROCK, ModBlocks.ANCIENT_TILE, ModBlocks.GLYPHED_STONE,
                ModBlocks.ANCIENT_STONE_NO_SPAWN,
                ModBlocks.CRUSTED_STONE, ModBlocks.GLOWING_CRUSTED_STONE)) {
            dropSelf(stone.get());
        }
        add(ModBlocks.LOOT_URN.get(), noDrop());
        add(ModBlocks.LOOT_CRATE.get(), noDrop());
        add(ModBlocks.BANNER.get(), noDrop());

        add(ModBlocks.TAINT_FIBRE.get(), noDrop());
        add(ModBlocks.TAINT_SOIL.get(), block -> createSingleItemTableWithSilkTouch(block, Items.DIRT));
        dropWhenSilkTouch(ModBlocks.TAINT_CRUST.get());
        add(ModBlocks.FLUX_GOO.get(), noDrop());
        add(ModBlocks.FLUX_GAS.get(), noDrop());
        dropSelf(ModBlocks.AMBER_BLOCK.get());
        dropSelf(ModBlocks.TALLOW_BLOCK.get());
        dropSelf(ModBlocks.AMBER_BRICKS.get());

        ModBlocks.PLANTS.forEach(plant -> dropSelf(plant.get()));
        dropSelf(ModBlocks.NITOR.get());

        // original BlockCrystal.getDrops: six of its shard, one of each from the mixed one
        ModBlocks.CRYSTALS.forEach((type, crystal) -> add(crystal.get(), LootTable.lootTable().withPool(
                LootPool.lootPool().add(applyExplosionDecay(crystal.get(), LootItem.lootTableItem(
                        ModItems.SHARDS.get(type).get()).apply(SetItemCountFunction.setCount(
                                ConstantValue.exactly(6))))))));
        LootTable.Builder mixed = LootTable.lootTable();
        for (CrystalType type : CrystalType.values()) {
            mixed.withPool(LootPool.lootPool().add(applyExplosionDecay(ModBlocks.MIXED_CRYSTAL.get(),
                    LootItem.lootTableItem(ModItems.SHARDS.get(type).get()))));
        }
        add(ModBlocks.MIXED_CRYSTAL.get(), mixed);
        dropOther(ModBlocks.STRANGE_CRYSTALS.get(), ModItems.BALANCED_SHARD.get());
        // original BlockCustomOre.getDrops: 1 to 2 + fortune shards
        Holder<Enchantment> fortuneOre = registries.lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FORTUNE);
        ModBlocks.INFUSED_STONES.forEach((type, stone) -> add(stone.get(), createSilkTouchDispatchTable(stone.get(),
                applyExplosionDecay(stone.get(), LootItem.lootTableItem(ModItems.SHARDS.get(type).get())
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                        .apply(ApplyBonusCount.addUniformBonusCount(fortuneOre))))));
    }

    private LootTable.Builder createAmberOreDrops(Block block) {
        Holder<Enchantment> fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        return createSilkTouchDispatchTable(block, applyExplosionDecay(block, LootItem.lootTableItem(ModItems.AMBER.get())
                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1, 2)))
                .apply(ApplyBonusCount.addOreBonusCount(fortune))));
    }

    private LootTable.Builder createSilverwoodLeavesDrops(Block leaves, Block sapling) {
        Holder<Enchantment> fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        return leaves(leaves, sapling, 1 / 200F, 1 / 196F, 1 / 192F, 1 / 184F)
                .withPool(LootPool.lootPool()
                        .when(HAS_SHEARS.or(hasSilkTouch()).invert())
                        .add(applyExplosionCondition(leaves, LootItem.lootTableItem(ModItems.QUICKSILVER_DROP.get()))
                                .when(BonusLevelTableCondition.bonusLevelFlatChance(fortune, 1 / 300F, 1 / 270F, 1 / 240F, 1 / 180F))));
    }

    // original's leaves give no sticks
    private LootTable.Builder leaves(Block leaves, Block sapling, float... chances) {
        Holder<Enchantment> fortune = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        return createSilkTouchOrShearsDispatchTable(leaves, applyExplosionCondition(leaves, LootItem.lootTableItem(sapling))
                .when(BonusLevelTableCondition.bonusLevelFlatChance(fortune, chances)));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModBlocks.BLOCKS.getEntries().stream().<Block>map(Holder::value).toList();
    }
}
