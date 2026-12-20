package me.moonscenty.thaumicrekindled.registry;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.ArcanePedestalBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.ArcaneWorkbenchBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.AlembicBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.BufferTubeBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.FilterTubeBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.CrucibleBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.TubeBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.ValveTubeBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.AlchemicalFurnaceBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.InfusionMatrixBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.HoleBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.NitorBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.NodeStabilizerBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.ResearchTableBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ThaumicRekindled.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ResearchTableBlockEntity>> RESEARCH_TABLE =
            BLOCK_ENTITIES.register("research_table", () -> BlockEntityType.Builder
                    .of(ResearchTableBlockEntity::new, ModBlocks.RESEARCH_TABLE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.TableBlockEntity>> TABLE =
            BLOCK_ENTITIES.register("table", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.TableBlockEntity::new, ModBlocks.WOODEN_TABLE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.FocalManipulatorBlockEntity>> FOCAL_MANIPULATOR =
            BLOCK_ENTITIES.register("focal_manipulator", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.FocalManipulatorBlockEntity::new,
                            ModBlocks.FOCAL_MANIPULATOR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.CentrifugeBlockEntity>> CENTRIFUGE =
            BLOCK_ENTITIES.register("centrifuge", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.CentrifugeBlockEntity::new, ModBlocks.CENTRIFUGE.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.CrystallizerBlockEntity>> CRYSTALLIZER =
            BLOCK_ENTITIES.register("crystallizer", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.CrystallizerBlockEntity::new,
                            ModBlocks.CRYSTALLIZER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.ThaumatoriumBlockEntity>> THAUMATORIUM =
            BLOCK_ENTITIES.register("thaumatorium", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.ThaumatoriumBlockEntity::new,
                            ModBlocks.THAUMATORIUM.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.BrainJarBlockEntity>> BRAIN_JAR =
            BLOCK_ENTITIES.register("brain_jar", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.BrainJarBlockEntity::new, ModBlocks.BRAIN_JAR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.MirrorBlockEntity>> MIRROR =
            BLOCK_ENTITIES.register("mirror", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.MirrorBlockEntity::new, ModBlocks.MIRROR.get(),
                            ModBlocks.MIRROR_ESSENTIA.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.FurnaceNozzleBlockEntity>> FURNACE_NOZZLE =
            BLOCK_ENTITIES.register("furnace_nozzle", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.FurnaceNozzleBlockEntity::new,
                            ModBlocks.FURNACE_SHELL.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.InfernalFurnaceBlockEntity>> INFERNAL_FURNACE =
            BLOCK_ENTITIES.register("infernal_furnace", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.InfernalFurnaceBlockEntity::new,
                            ModBlocks.INFERNAL_FURNACE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.ArcaneBoreBlockEntity>> ARCANE_BORE =
            BLOCK_ENTITIES.register("arcane_bore", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.ArcaneBoreBlockEntity::new, ModBlocks.ARCANE_BORE.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.ArcaneBoreBaseBlockEntity>> ARCANE_BORE_BASE =
            BLOCK_ENTITIES.register("arcane_bore_base", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.ArcaneBoreBaseBlockEntity::new,
                            ModBlocks.ARCANE_BORE_BASE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.BellowsBlockEntity>> BELLOWS =
            BLOCK_ENTITIES.register("bellows", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.BellowsBlockEntity::new, ModBlocks.BELLOWS.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.ArcaneLampBlockEntity>> ARCANE_LAMP =
            BLOCK_ENTITIES.register("arcane_lamp", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.ArcaneLampBlockEntity::new, ModBlocks.ARCANE_LAMP.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.GrowthLampBlockEntity>> GROWTH_LAMP =
            BLOCK_ENTITIES.register("growth_lamp", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.GrowthLampBlockEntity::new, ModBlocks.GROWTH_LAMP.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.FertilityLampBlockEntity>> FERTILITY_LAMP =
            BLOCK_ENTITIES.register("fertility_lamp", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.FertilityLampBlockEntity::new,
                            ModBlocks.FERTILITY_LAMP.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.HungryChestBlockEntity>> HUNGRY_CHEST =
            BLOCK_ENTITIES.register("hungry_chest", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.HungryChestBlockEntity::new, ModBlocks.HUNGRY_CHEST.get())
                    .build(null));


    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.LevitatorBlockEntity>> LEVITATOR =
            BLOCK_ENTITIES.register("levitator", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.LevitatorBlockEntity::new, ModBlocks.LEVITATOR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.BarrierStoneBlockEntity>> BARRIER_STONE =
            BLOCK_ENTITIES.register("barrier_stone", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.BarrierStoneBlockEntity::new, ModBlocks.BARRIER_STONE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.ArcaneEarBlockEntity>> ARCANE_EAR =
            BLOCK_ENTITIES.register("arcane_ear", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.ArcaneEarBlockEntity::new, ModBlocks.ARCANE_EAR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.SpaBlockEntity>> SPA =
            BLOCK_ENTITIES.register("spa", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.SpaBlockEntity::new, ModBlocks.SPA.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.RechargePedestalBlockEntity>> RECHARGE_PEDESTAL =
            BLOCK_ENTITIES.register("recharge_pedestal", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.RechargePedestalBlockEntity::new,
                            ModBlocks.RECHARGE_PEDESTAL.get())
                    .build(null));



    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HoleBlockEntity>> HOLE =
            BLOCK_ENTITIES.register("hole", () -> BlockEntityType.Builder
                    .of(HoleBlockEntity::new, ModBlocks.HOLE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NitorBlockEntity>> NITOR =
            BLOCK_ENTITIES.register("nitor", () -> BlockEntityType.Builder
                    .of(NitorBlockEntity::new, ModBlocks.NITOR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity>> AURA_NODE =
            BLOCK_ENTITIES.register("aura_node", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity::new, ModBlocks.AURA_NODE.get(),
                            ModBlocks.SILVERWOOD_KNOT.get(), ModBlocks.CHARGED_OBSIDIAN_TOTEM.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.aura.visnet.VisRelayBlockEntity>> VIS_RELAY =
            BLOCK_ENTITIES.register("vis_relay", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.aura.visnet.VisRelayBlockEntity::new, ModBlocks.VIS_RELAY.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.aura.visnet.WorkbenchChargerBlockEntity>> WORKBENCH_CHARGER =
            BLOCK_ENTITIES.register("workbench_charger", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.aura.visnet.WorkbenchChargerBlockEntity::new,
                            ModBlocks.WORKBENCH_CHARGER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.aura.visnet.NodeTransducerBlockEntity>> NODE_TRANSDUCER =
            BLOCK_ENTITIES.register("node_transducer", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.aura.visnet.NodeTransducerBlockEntity::new,
                            ModBlocks.NODE_TRANSDUCER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.aura.visnet.EnergizedNodeBlockEntity>> ENERGIZED_NODE =
            BLOCK_ENTITIES.register("energized_node", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.aura.visnet.EnergizedNodeBlockEntity::new,
                            ModBlocks.ENERGIZED_NODE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.NodeJarBlockEntity>> NODE_JAR =
            BLOCK_ENTITIES.register("node_jar", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.NodeJarBlockEntity::new, ModBlocks.NODE_JAR.get())
                    .build(null));
    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.WardedBlockEntity>> WARDED =
            BLOCK_ENTITIES.register("warded", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.WardedBlockEntity::new, ModBlocks.WARDED.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NodeStabilizerBlockEntity>> NODE_STABILIZER =
            BLOCK_ENTITIES.register("node_stabilizer", () -> BlockEntityType.Builder
                    .of(NodeStabilizerBlockEntity::new, ModBlocks.NODE_STABILIZER.get(),
                            ModBlocks.ADVANCED_NODE_STABILIZER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.AdvancedAlchemicalFurnaceBlockEntity>>
            ADVANCED_ALCHEMICAL_FURNACE = BLOCK_ENTITIES.register("advanced_alchemical_furnace",
                    () -> BlockEntityType.Builder
                            .of(me.moonscenty.thaumicrekindled.block.entity.AdvancedAlchemicalFurnaceBlockEntity::new,
                                    ModBlocks.ADVANCED_ALCHEMICAL_FURNACE.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.AdvancedAlchemicalFurnaceNozzleBlockEntity>>
            ADVANCED_ALCHEMICAL_FURNACE_NOZZLE = BLOCK_ENTITIES.register("advanced_alchemical_furnace_nozzle",
                    () -> BlockEntityType.Builder
                            .of(me.moonscenty.thaumicrekindled.block.entity.AdvancedAlchemicalFurnaceNozzleBlockEntity::new,
                                    ModBlocks.ADVANCED_ALCHEMICAL_FURNACE.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.EssentiaReservoirBlockEntity>> ESSENTIA_RESERVOIR =
            BLOCK_ENTITIES.register("essentia_reservoir", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.EssentiaReservoirBlockEntity::new,
                            ModBlocks.ESSENTIA_RESERVOIR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.CrystalBlockEntity>> CRYSTAL =
            BLOCK_ENTITIES.register("crystal", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.CrystalBlockEntity::new, java.util.stream.Stream.concat(
                            java.util.stream.Stream.concat(ModBlocks.CRYSTALS.values().stream(),
                                    java.util.stream.Stream.of(ModBlocks.MIXED_CRYSTAL)),
                            java.util.stream.Stream.of(ModBlocks.STRANGE_CRYSTALS))
                            .map(block -> (net.minecraft.world.level.block.Block) block.get())
                            .toArray(net.minecraft.world.level.block.Block[]::new))
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.FluxScrubberBlockEntity>> FLUX_SCRUBBER =
            BLOCK_ENTITIES.register("flux_scrubber", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.FluxScrubberBlockEntity::new,
                            ModBlocks.FLUX_SCRUBBER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.OwnedBlockEntity>> OWNED =
            BLOCK_ENTITIES.register("owned", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.OwnedBlockEntity::new, ModBlocks.ARCANE_DOOR.get(),
                            ModBlocks.ARCANE_PRESSURE_PLATE.get(), ModBlocks.WARDED_GLASS.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.DeconstructionTableBlockEntity>> DECONSTRUCTION_TABLE =
            BLOCK_ENTITIES.register("deconstruction_table", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.DeconstructionTableBlockEntity::new,
                            ModBlocks.DECONSTRUCTION_TABLE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArcaneWorkbenchBlockEntity>> ARCANE_WORKBENCH =
            BLOCK_ENTITIES.register("arcane_workbench", () -> BlockEntityType.Builder
                    .of(ArcaneWorkbenchBlockEntity::new, ModBlocks.ARCANE_WORKBENCH.get())
                    .build(null));


    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBlockEntity>> CRUCIBLE =
            BLOCK_ENTITIES.register("crucible", () -> BlockEntityType.Builder
                    .of(CrucibleBlockEntity::new, ModBlocks.CRUCIBLE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlchemicalFurnaceBlockEntity>>
            ALCHEMICAL_FURNACE = BLOCK_ENTITIES.register("alchemical_furnace", () -> BlockEntityType.Builder
                    .of(AlchemicalFurnaceBlockEntity::new, ModBlocks.ALCHEMICAL_FURNACE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlembicBlockEntity>> ALEMBIC =
            BLOCK_ENTITIES.register("alembic", () -> BlockEntityType.Builder
                    .of(AlembicBlockEntity::new, ModBlocks.ALEMBIC.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TubeBlockEntity>> TUBE =
            BLOCK_ENTITIES.register("tube", () -> BlockEntityType.Builder
                    .of(TubeBlockEntity::new, ModBlocks.TUBE.get(),
                            ModBlocks.TUBE_ONEWAY.get(), ModBlocks.TUBE_RESTRICT.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ValveTubeBlockEntity>> TUBE_VALVE =
            BLOCK_ENTITIES.register("tube_valve", () -> BlockEntityType.Builder
                    .of(ValveTubeBlockEntity::new, ModBlocks.TUBE_VALVE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FilterTubeBlockEntity>> TUBE_FILTER =
            BLOCK_ENTITIES.register("tube_filter", () -> BlockEntityType.Builder
                    .of(FilterTubeBlockEntity::new, ModBlocks.TUBE_FILTER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BufferTubeBlockEntity>> TUBE_BUFFER =
            BLOCK_ENTITIES.register("tube_buffer", () -> BlockEntityType.Builder
                    .of(BufferTubeBlockEntity::new, ModBlocks.TUBE_BUFFER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.EtherealBloomBlockEntity>> ETHEREAL_BLOOM =
            BLOCK_ENTITIES.register("ethereal_bloom", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.EtherealBloomBlockEntity::new, ModBlocks.ETHEREAL_BLOOM.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<JarBlockEntity>> JAR =
            BLOCK_ENTITIES.register("jar", () -> BlockEntityType.Builder
                    .of(JarBlockEntity::new, ModBlocks.JAR.get(), ModBlocks.VOID_JAR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.thaumicrekindled.block.eldritch.EldritchAltarBlockEntity>>
            ELDRITCH_ALTAR = BLOCK_ENTITIES.register("eldritch_altar", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.eldritch.EldritchAltarBlockEntity::new, ModBlocks.ELDRITCH_ALTAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.thaumicrekindled.block.eldritch.EldritchCapBlockEntity>>
            ELDRITCH_CAP = BLOCK_ENTITIES.register("eldritch_cap", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.eldritch.EldritchCapBlockEntity::new, ModBlocks.ELDRITCH_CAP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.thaumicrekindled.block.eldritch.EldritchObeliskBlockEntity>>
            ELDRITCH_OBELISK = BLOCK_ENTITIES.register("eldritch_obelisk", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.eldritch.EldritchObeliskBlockEntity::new, ModBlocks.ELDRITCH_OBELISK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.thaumicrekindled.block.eldritch.EldritchPortalBlockEntity>>
            ELDRITCH_PORTAL = BLOCK_ENTITIES.register("eldritch_portal", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.eldritch.EldritchPortalBlockEntity::new, ModBlocks.ELDRITCH_PORTAL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.thaumicrekindled.block.eldritch.EldritchLockBlockEntity>>
            ELDRITCH_LOCK = BLOCK_ENTITIES.register("eldritch_lock", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.eldritch.EldritchLockBlockEntity::new, ModBlocks.ELDRITCH_LOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.thaumicrekindled.block.eldritch.CrabSpawnerBlockEntity>>
            CRAB_SPAWNER = BLOCK_ENTITIES.register("crab_spawner", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.eldritch.CrabSpawnerBlockEntity::new, ModBlocks.CRAB_SPAWNER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlockEntity>>
            ELDRITCH_NOTHING = BLOCK_ENTITIES.register("eldritch_nothing", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlockEntity::new, ModBlocks.ELDRITCH_NOTHING.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.thaumicrekindled.block.eldritch.RunedStoneBlockEntity>>
            RUNED_STONE = BLOCK_ENTITIES.register("runed_stone", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.eldritch.RunedStoneBlockEntity::new, ModBlocks.RUNED_STONE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<me.moonscenty.thaumicrekindled.block.BannerBlockEntity>>
            BANNER = BLOCK_ENTITIES.register("banner", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.BannerBlockEntity::new, ModBlocks.BANNER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlockEntity>> MANA_POD = BLOCK_ENTITIES
                    .register("mana_pod", () -> BlockEntityType.Builder.of(
                            me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlockEntity::new, ModBlocks.MANA_POD.get())
                            .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArcanePedestalBlockEntity>>
            ARCANE_PEDESTAL = BLOCK_ENTITIES.register("arcane_pedestal", () -> BlockEntityType.Builder
                    .of(ArcanePedestalBlockEntity::new, ModBlocks.ARCANE_PEDESTAL.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>,
            BlockEntityType<me.moonscenty.thaumicrekindled.block.entity.ArcanePillarBlockEntity>>
            ARCANE_PILLAR = BLOCK_ENTITIES.register("arcane_pillar", () -> BlockEntityType.Builder
                    .of(me.moonscenty.thaumicrekindled.block.entity.ArcanePillarBlockEntity::new, ModBlocks.ARCANE_PILLAR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InfusionMatrixBlockEntity>>
            INFUSION_MATRIX = BLOCK_ENTITIES.register("infusion_matrix", () -> BlockEntityType.Builder
                    .of(InfusionMatrixBlockEntity::new, ModBlocks.INFUSION_MATRIX.get())
                    .build(null));




    private ModBlockEntities() {
    }
}
