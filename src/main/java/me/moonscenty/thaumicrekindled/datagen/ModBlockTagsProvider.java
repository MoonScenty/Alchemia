package me.moonscenty.thaumicrekindled.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import me.moonscenty.thaumicrekindled.registry.StoneSet;
import me.moonscenty.thaumicrekindled.registry.WoodSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, ThaumicRekindled.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.Blocks.ORES_AMBER).add(ModBlocks.AMBER_ORE.get(), ModBlocks.DEEPSLATE_AMBER_ORE.get());
        tag(ModTags.Blocks.ORES_CINNABAR).add(ModBlocks.CINNABAR_ORE.get(), ModBlocks.DEEPSLATE_CINNABAR_ORE.get());
        tag(Tags.Blocks.ORES).addTag(ModTags.Blocks.ORES_AMBER).addTag(ModTags.Blocks.ORES_CINNABAR);
        tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(ModBlocks.AMBER_ORE.get(), ModBlocks.CINNABAR_ORE.get());
        tag(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE).add(ModBlocks.DEEPSLATE_AMBER_ORE.get(), ModBlocks.DEEPSLATE_CINNABAR_ORE.get());
        tag(Tags.Blocks.ORE_RATES_SINGULAR).add(ModBlocks.CINNABAR_ORE.get(), ModBlocks.DEEPSLATE_CINNABAR_ORE.get());
        tag(Tags.Blocks.ORE_RATES_DENSE).add(ModBlocks.AMBER_ORE.get(), ModBlocks.DEEPSLATE_AMBER_ORE.get());

        tag(ModTags.Blocks.STORAGE_BLOCKS_THAUMIUM).add(ModBlocks.THAUMIUM_BLOCK.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).addTag(ModTags.Blocks.STORAGE_BLOCKS_THAUMIUM);
        // original isBeaconBase: every BlockCosmeticSolid and nothing else
        tag(BlockTags.BEACON_BASE_BLOCKS).add(ModBlocks.THAUMIUM_BLOCK.get(), ModBlocks.TRAVEL_STONE.get(),
                ModBlocks.BARRIER_STONE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.VIS_RELAY.get(), ModBlocks.WORKBENCH_CHARGER.get(),
                ModBlocks.NODE_TRANSDUCER.get(), ModBlocks.NODE_STABILIZER.get(),
                ModBlocks.ADVANCED_NODE_STABILIZER.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.ALCHEMICAL_CONSTRUCT.get(),
                ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get());
        tag(BlockTags.NEEDS_STONE_TOOL).add(ModBlocks.ALCHEMICAL_CONSTRUCT.get(),
                ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get());

        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .addTag(ModTags.Blocks.STORAGE_BLOCKS_THAUMIUM)
                .addTag(ModTags.Blocks.ORES_AMBER)
                .addTag(ModTags.Blocks.ORES_CINNABAR)
                .add(ModBlocks.THAUMATORIUM.get(), ModBlocks.MNEMONIC_MATRIX.get(), ModBlocks.BRAIN_JAR.get())
                .add(ModBlocks.INFERNAL_FURNACE.get(), ModBlocks.FURNACE_SHELL.get())
                .add(ModBlocks.CRUCIBLE.get(), ModBlocks.ALCHEMICAL_FURNACE.get(), ModBlocks.ALEMBIC.get(),
                        ModBlocks.TUBE.get(), ModBlocks.JAR.get(), ModBlocks.VOID_JAR.get())
                .add(ModBlocks.TUBE_VALVE.get(), ModBlocks.TUBE_ONEWAY.get(), ModBlocks.TUBE_RESTRICT.get(),
                        ModBlocks.TUBE_FILTER.get(), ModBlocks.TUBE_BUFFER.get())
                .add(ModBlocks.ELDRITCH_ALTAR.get(), ModBlocks.ELDRITCH_CAP.get(), ModBlocks.ELDRITCH_OBELISK.get(),
                        ModBlocks.ELDRITCH_OBELISK_BODY.get())
                .add(ModBlocks.ANCIENT_ROCK.get(),
                        ModBlocks.ANCIENT_TILE.get(), ModBlocks.GLYPHED_STONE.get(), ModBlocks.CRUSTED_STONE.get(),
                        ModBlocks.GLOWING_CRUSTED_STONE.get(), ModBlocks.LOOT_URN.get())
                .add(ModBlocks.ARCANE_PEDESTAL.get(), ModBlocks.INFUSION_MATRIX.get(),
                        ModBlocks.ARCANE_PILLAR.get());

        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.LOOT_CRATE.get());
        // the knot has no item, so it stays out of the copied silverwood tag
        tag(BlockTags.LOGS).add(ModBlocks.SILVERWOOD_KNOT.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.BARRIER_STONE.get(), ModBlocks.TRAVEL_STONE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.ITEM_GRATE.get(), ModBlocks.FLUX_SCRUBBER.get(),
                ModBlocks.COMPOUND_RECHARGE_FOCUS.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.ESSENTIA_RESERVOIR.get(),
                ModBlocks.ADVANCED_ALCHEMICAL_FURNACE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.CRAB_SPAWNER.get());
        // original BlockAiry 3: trees grow through a glimmer as through leaves
        tag(BlockTags.REPLACEABLE_BY_TREES).add(ModBlocks.LAMP_LIGHT.get());

        tag(ModTags.Blocks.MINEABLE_PRIMAL_CRUSHER)
                .addTag(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE)
                .addTag(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL)
                .addTag(ModTags.Blocks.TAINT);
        ModBlocks.TALLOW_CANDLES.values().forEach(candle -> tag(ModTags.Blocks.STABILISES_INFUSION).add(candle.get()));
        // original IInfusionStabiliser: tallow candles, skulls and crystals
        tag(ModTags.Blocks.STABILISES_INFUSION)
                .addTag(ModTags.Blocks.CRYSTALS)
                .add(Blocks.SKELETON_SKULL, Blocks.SKELETON_WALL_SKULL,
                        Blocks.WITHER_SKELETON_SKULL, Blocks.WITHER_SKELETON_WALL_SKULL,
                        Blocks.ZOMBIE_HEAD, Blocks.ZOMBIE_WALL_HEAD,
                        Blocks.CREEPER_HEAD, Blocks.CREEPER_WALL_HEAD,
                        Blocks.PLAYER_HEAD, Blocks.PLAYER_WALL_HEAD,
                        Blocks.PIGLIN_HEAD, Blocks.PIGLIN_WALL_HEAD,
                        Blocks.DRAGON_HEAD, Blocks.DRAGON_WALL_HEAD);

        tag(ModTags.Blocks.HEATS_CRUCIBLE).add(
                Blocks.FIRE, Blocks.SOUL_FIRE, Blocks.LAVA, Blocks.MAGMA_BLOCK,
                Blocks.CAMPFIRE, Blocks.SOUL_CAMPFIRE, ModBlocks.NITOR.get());
        // original ConfigBlocks: only cinnabar ore and amber bearing stone want an iron pick
        tag(BlockTags.NEEDS_IRON_TOOL).addTag(ModTags.Blocks.ORES_CINNABAR).addTag(ModTags.Blocks.ORES_AMBER);

        for (WoodSet wood : ModBlocks.WOODS) {
            tag(wood.logsBlockTag()).add(wood.log().get());
            tag(BlockTags.LOGS_THAT_BURN).addTag(wood.logsBlockTag());
            tag(BlockTags.OVERWORLD_NATURAL_LOGS).add(wood.log().get());
            tag(BlockTags.PLANKS).add(wood.planks().get());
            tag(BlockTags.WOODEN_STAIRS).add(wood.stairs().get());
            tag(BlockTags.WOODEN_SLABS).add(wood.slab().get());
            tag(BlockTags.LEAVES).add(wood.leaves().get());
            tag(BlockTags.SAPLINGS).add(wood.sapling().get());
        }

        tag(ModTags.Blocks.STORAGE_BLOCKS_AMBER).add(ModBlocks.AMBER_BLOCK.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).addTag(ModTags.Blocks.STORAGE_BLOCKS_AMBER);
        tag(BlockTags.BEACON_BASE_BLOCKS).add(ModBlocks.ARCANE_STONE.get(), ModBlocks.ARCANE_STONE_BRICKS.block().get(),
                ModBlocks.ANCIENT_STONE.block().get(), ModBlocks.ANCIENT_STONE_NO_SPAWN.get(), ModBlocks.ANCIENT_ROCK.get(),
                ModBlocks.ANCIENT_TILE.get(), ModBlocks.CRUSTED_STONE.get(), ModBlocks.TALLOW_BLOCK.get(),
                ModBlocks.GOLEM_FETTER.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.AMBER_BLOCK.get(), ModBlocks.AMBER_BRICKS.get(),
                ModBlocks.TALLOW_BLOCK.get(), ModBlocks.GOLEM_FETTER.get());

        tag(ModTags.Blocks.ELDRITCH_STONEWORK).add(ModBlocks.ELDRITCH_ALTAR.get(), ModBlocks.ELDRITCH_CAP.get(),
                ModBlocks.ELDRITCH_OBELISK.get(), ModBlocks.ELDRITCH_OBELISK_BODY.get(), ModBlocks.ELDRITCH_PORTAL.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.BANNER.get());
        tag(ModTags.Blocks.ELDRITCH).add(ModBlocks.ELDRITCH_ALTAR.get(), ModBlocks.ELDRITCH_OBELISK.get(),
                ModBlocks.ELDRITCH_OBELISK_BODY.get(), ModBlocks.ELDRITCH_CAP.get(),
                ModBlocks.GLOWING_CRUSTED_STONE.get(), ModBlocks.GLYPHED_STONE.get(), ModBlocks.ANCIENT_DOORWAY.get(),
                ModBlocks.ELDRITCH_LOCK.get(), ModBlocks.CRAB_SPAWNER.get(), ModBlocks.RUNED_STONE.get());
        tag(ModTags.Blocks.PORTABLE_HOLE_BLACKLIST).addTags(BlockTags.BEDS, BlockTags.DOORS,
                ModTags.Blocks.ELDRITCH_STONEWORK).add(Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.PISTON_HEAD,
                Blocks.MOVING_PISTON, ModBlocks.GLOWING_CRUSTED_STONE.get(), ModBlocks.GLYPHED_STONE.get(),
                ModBlocks.ANCIENT_DOORWAY.get(), ModBlocks.ELDRITCH_LOCK.get(), ModBlocks.RUNED_STONE.get(),
                ModBlocks.CRAB_SPAWNER.get(), ModBlocks.FLUX_GOO.get(), ModBlocks.FLUX_GAS.get(), ModBlocks.INFERNAL_FURNACE.get());

        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.ARCANE_STONE.get(), ModBlocks.RUNED_STONE.get(),
                ModBlocks.ANCIENT_STONE_NO_SPAWN.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.OBSIDIAN_TILE.get(), ModBlocks.OBSIDIAN_TOTEM.get(),
                ModBlocks.CHARGED_OBSIDIAN_TOTEM.get());
        tag(BlockTags.BEACON_BASE_BLOCKS).add(ModBlocks.OBSIDIAN_TILE.get(), ModBlocks.OBSIDIAN_TOTEM.get(),
                ModBlocks.CHARGED_OBSIDIAN_TOTEM.get());
        for (StoneSet set : ModBlocks.STONE_SETS) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(set.block().get(), set.stairs().get(), set.slab().get());
            tag(BlockTags.STAIRS).add(set.stairs().get());
            tag(BlockTags.SLABS).add(set.slab().get());
        }

        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.CENTRIFUGE.get(), ModBlocks.CRYSTALLIZER.get(),
                ModBlocks.ARCANE_BORE.get(), ModBlocks.ARCANE_BORE_BASE.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.BELLOWS.get(), ModBlocks.HUNGRY_CHEST.get(),
                ModBlocks.LEVITATOR.get(), ModBlocks.ARCANE_EAR.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.SPA.get(), ModBlocks.RECHARGE_PEDESTAL.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.ARCANE_LAMP.get(), ModBlocks.GROWTH_LAMP.get(),
                ModBlocks.FERTILITY_LAMP.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.WOODEN_TABLE.get(), ModBlocks.DECONSTRUCTION_TABLE.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.RESEARCH_TABLE.get(), ModBlocks.ARCANE_WORKBENCH.get());

        // original EnumPlantType.Desert: sand, hardened clay and dirt (with coarse dirt and podzol), not grass
        // original WorldGenCustomFlowers: grass or sand
        tag(ModTags.Blocks.SHIMMERLEAF_GROUND).add(Blocks.GRASS_BLOCK).addTag(BlockTags.SAND);
        tag(ModTags.Blocks.CINDERPEARL_PLACEABLE)
                .addTag(BlockTags.SAND)
                .addTag(BlockTags.TERRACOTTA)
                .add(net.minecraft.world.level.block.Blocks.DIRT, net.minecraft.world.level.block.Blocks.COARSE_DIRT,
                        net.minecraft.world.level.block.Blocks.PODZOL);
        ModBlocks.PLANTS.forEach(plant -> tag(BlockTags.SWORD_EFFICIENT).add(plant.get()));

        ModBlocks.CRYSTALS.values().forEach(crystal -> tag(ModTags.Blocks.CRYSTALS).add(crystal.get()));
        tag(ModTags.Blocks.CRYSTALS).add(ModBlocks.MIXED_CRYSTAL.get(), ModBlocks.STRANGE_CRYSTALS.get());
        ModBlocks.INFUSED_STONES.values().forEach(stone -> tag(BlockTags.MINEABLE_WITH_PICKAXE).add(stone.get()));

        tag(ModTags.Blocks.TAINT_GROUND).add(ModBlocks.TAINT_SOIL.get(), ModBlocks.TAINT_CRUST.get(),
                ModBlocks.FLESH_BLOCK.get());
        tag(ModTags.Blocks.TAINT).addTag(ModTags.Blocks.TAINT_GROUND).add(ModBlocks.TAINT_FIBRE.get());
        // original: sand, ground, grass and clay materials
        tag(ModTags.Blocks.TAINT_ROTS_TO_SOIL)
                .addTag(BlockTags.DIRT).addTag(BlockTags.SAND)
                .add(Blocks.CLAY, Blocks.GRAVEL, Blocks.SOUL_SAND, Blocks.SOUL_SOIL, Blocks.FARMLAND, Blocks.DIRT_PATH,
                        Blocks.HAY_BLOCK);
        // original: logs, gourds and cactus
        tag(ModTags.Blocks.TAINT_ROTS_TO_CRUST)
                .addTag(BlockTags.LOGS)
                .add(Blocks.PUMPKIN, Blocks.CARVED_PUMPKIN, Blocks.JACK_O_LANTERN, Blocks.MELON, Blocks.CACTUS);
    }
}
