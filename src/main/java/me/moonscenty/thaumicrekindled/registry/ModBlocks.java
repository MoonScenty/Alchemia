package me.moonscenty.thaumicrekindled.registry;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.ArcanePedestalBlock;
import me.moonscenty.thaumicrekindled.block.ArcanePillarBlock;
import me.moonscenty.thaumicrekindled.block.ArcaneWorkbenchBlock;
import me.moonscenty.thaumicrekindled.block.BufferTubeBlock;
import me.moonscenty.thaumicrekindled.block.FilterTubeBlock;
import me.moonscenty.thaumicrekindled.block.OnewayTubeBlock;
import me.moonscenty.thaumicrekindled.block.RestrictTubeBlock;
import me.moonscenty.thaumicrekindled.block.ValveTubeBlock;
import me.moonscenty.thaumicrekindled.block.AlembicBlock;
import me.moonscenty.thaumicrekindled.block.CrucibleBlock;
import me.moonscenty.thaumicrekindled.block.JarBlock;
import me.moonscenty.thaumicrekindled.item.JarBlockItem;
import me.moonscenty.thaumicrekindled.block.TubeBlock;
import me.moonscenty.thaumicrekindled.block.AlchemicalFurnaceBlock;
import me.moonscenty.thaumicrekindled.block.InfusionMatrixBlock;
import me.moonscenty.thaumicrekindled.block.CrystalBlock;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.block.HoleBlock;
import me.moonscenty.thaumicrekindled.block.NodeStabilizerBlock;
import me.moonscenty.thaumicrekindled.block.ResearchTableBlock;
import me.moonscenty.thaumicrekindled.block.ShimmerleafBlock;
import me.moonscenty.thaumicrekindled.block.VishroomBlock;
import me.moonscenty.thaumicrekindled.block.taint.FluxGooBlock;
import me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock;
import me.moonscenty.thaumicrekindled.block.taint.TaintGroundBlock;
import me.moonscenty.thaumicrekindled.block.CinderpearlBlock;
import me.moonscenty.thaumicrekindled.block.NitorBlock;
import me.moonscenty.thaumicrekindled.worldgen.ModWorldgen;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ThaumicRekindled.MODID);

    public static final DeferredBlock<Block> AMBER_ORE = register("amber_ore",
            () -> new DropExperienceBlock(UniformInt.of(1, 4), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE)
                    .strength(1.5F, 3.0F)));
    public static final DeferredBlock<Block> DEEPSLATE_AMBER_ORE = register("deepslate_amber_ore",
            () -> new DropExperienceBlock(UniformInt.of(1, 4), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE)
                    .strength(3.0F, 3.0F)));
    public static final DeferredBlock<Block> CINNABAR_ORE = register("cinnabar_ore",
            () -> new DropExperienceBlock(ConstantInt.of(0), BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE)
                    .strength(1.5F, 3.0F)));
    public static final DeferredBlock<Block> DEEPSLATE_CINNABAR_ORE = register("deepslate_cinnabar_ore",
            () -> new DropExperienceBlock(ConstantInt.of(0), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE)
                    .strength(3.0F, 3.0F)));

    // original BlockTable: hardness 2.5, made only by joining two tables
    public static final DeferredBlock<ResearchTableBlock> RESEARCH_TABLE = registerBlockOnly("research_table",
            () -> new ResearchTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.5F)
                    .noOcclusion()));

    public static final DeferredBlock<ArcaneWorkbenchBlock> ARCANE_WORKBENCH = register("arcane_workbench",
            () -> new ArcaneWorkbenchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)
                    .mapColor(MapColor.COLOR_BROWN)
                    .strength(2.5F)
                    .noOcclusion()));

    public static final DeferredBlock<CrucibleBlock> CRUCIBLE = register("crucible",
            () -> new CrucibleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)
                    .mapColor(MapColor.METAL)
                    .strength(2.0F, 12.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()));

    public static final DeferredBlock<AlchemicalFurnaceBlock> ALCHEMICAL_FURNACE = register("alchemical_furnace",
            () -> new AlchemicalFurnaceBlock(smelter(MapColor.STONE)));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.InfernalFurnaceBlock> INFERNAL_FURNACE =
            registerBlockOnly("infernal_furnace", () -> new me.moonscenty.thaumicrekindled.block.InfernalFurnaceBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).strength(10.0F, 500.0F)
                            .sound(net.minecraft.world.level.block.SoundType.STONE).lightLevel(state -> 13)
                            .noOcclusion().requiresCorrectToolForDrops()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.FurnaceShellBlock> FURNACE_SHELL =
            registerBlockOnly("furnace_shell", () -> new me.moonscenty.thaumicrekindled.block.FurnaceShellBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).strength(10.0F, 500.0F)
                            .lightLevel(state -> state.getValue(me.moonscenty.thaumicrekindled.block.FurnaceShellBlock.CELL)
                                    == me.moonscenty.thaumicrekindled.block.FurnaceShellBlock.BARS ? 13 : 3)
                            .sound(net.minecraft.world.level.block.SoundType.STONE).noOcclusion()
                            .requiresCorrectToolForDrops()));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.MirrorBlock> MIRROR = register("mirror",
            () -> new me.moonscenty.thaumicrekindled.block.MirrorBlock(mirror(), false),
            me.moonscenty.thaumicrekindled.item.MirrorBlockItem::new);
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.MirrorBlock> MIRROR_ESSENTIA =
            register("mirror_essentia", () -> new me.moonscenty.thaumicrekindled.block.MirrorBlock(mirror(), true),
                    me.moonscenty.thaumicrekindled.item.MirrorBlockItem::new);

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.ArcaneBoreBaseBlock> ARCANE_BORE_BASE =
            register("arcane_bore_base", () -> new me.moonscenty.thaumicrekindled.block.ArcaneBoreBaseBlock(device()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.ArcaneBoreBlock> ARCANE_BORE =
            register("arcane_bore", () -> new me.moonscenty.thaumicrekindled.block.ArcaneBoreBlock(device()));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.CentrifugeBlock> CENTRIFUGE =
            register("centrifuge", () -> new me.moonscenty.thaumicrekindled.block.CentrifugeBlock(device()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.CrystallizerBlock> CRYSTALLIZER =
            register("crystallizer", () -> new me.moonscenty.thaumicrekindled.block.CrystallizerBlock(device()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.ThaumatoriumBlock> THAUMATORIUM =
            registerBlockOnly("thaumatorium", () -> new me.moonscenty.thaumicrekindled.block.ThaumatoriumBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2.0F, 12.0F).noOcclusion()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.MnemonicMatrixBlock> MNEMONIC_MATRIX =
            register("mnemonic_matrix", () -> new me.moonscenty.thaumicrekindled.block.MnemonicMatrixBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.0F, 6.0F).noOcclusion()));

    public static final DeferredBlock<AlembicBlock> ALEMBIC = register("alembic",
            () -> new AlembicBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 12.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.NodeJarBlock> NODE_JAR = register("node_jar",
            () -> new me.moonscenty.thaumicrekindled.block.NodeJarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                    .mapColor(MapColor.NONE)
                    .strength(0.3F, 12.0F)
                    .sound(jarSound())
                    .lightLevel(state -> 11)
                    .noOcclusion()),
            (block, properties) -> new BlockItem(block, properties.stacksTo(1)));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.BrainJarBlock> BRAIN_JAR = register("brain_jar",
            () -> new me.moonscenty.thaumicrekindled.block.BrainJarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                    .mapColor(MapColor.NONE)
                    .strength(0.3F, 12.0F)
                    .sound(jarSound())
                    .noOcclusion()));

    public static final DeferredBlock<JarBlock> JAR = register("jar",
            () -> new JarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                    .mapColor(MapColor.NONE)
                    .strength(0.3F, 12.0F)
                    .sound(jarSound())
                    .noOcclusion()),
            JarBlockItem::new);

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.VoidJarBlock> VOID_JAR = register("void_jar",
            () -> new me.moonscenty.thaumicrekindled.block.VoidJarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)
                    .mapColor(MapColor.NONE)
                    .strength(0.3F, 12.0F)
                    .sound(jarSound())
                    .noOcclusion()),
            JarBlockItem::new);

    public static final DeferredBlock<TubeBlock> TUBE = register("tube", () -> new TubeBlock(tubing()));

    public static final DeferredBlock<ValveTubeBlock> TUBE_VALVE =
            register("tube_valve", () -> new ValveTubeBlock(tubing()));

    public static final DeferredBlock<OnewayTubeBlock> TUBE_ONEWAY =
            register("tube_oneway", () -> new OnewayTubeBlock(tubing()));

    public static final DeferredBlock<RestrictTubeBlock> TUBE_RESTRICT =
            register("tube_restrict", () -> new RestrictTubeBlock(tubing()));

    public static final DeferredBlock<FilterTubeBlock> TUBE_FILTER =
            register("tube_filter", () -> new FilterTubeBlock(tubing()));

    public static final DeferredBlock<BufferTubeBlock> TUBE_BUFFER =
            register("tube_buffer", () -> new BufferTubeBlock(tubing()));

    // --- infusion altar ---

    public static final DeferredBlock<ArcanePedestalBlock> ARCANE_PEDESTAL = register("arcane_pedestal",
            () -> new ArcanePedestalBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 12.0F)
                    .noOcclusion()));

    public static final DeferredBlock<InfusionMatrixBlock> INFUSION_MATRIX = register("infusion_matrix",
            () -> new InfusionMatrixBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 12.0F)
                    .lightLevel(state -> 10)
                    .noOcclusion()));

    public static final DeferredBlock<ArcanePillarBlock> ARCANE_PILLAR = registerBlockOnly("arcane_pillar",
            () -> new ArcanePillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)
                    .mapColor(MapColor.STONE)
                    .noOcclusion()));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.FocalManipulatorBlock> FOCAL_MANIPULATOR =
            register("focal_manipulator",
                    () -> new me.moonscenty.thaumicrekindled.block.FocalManipulatorBlock(
                            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)
                                    .mapColor(MapColor.STONE)
                                    .strength(2.0F, 12.0F)
                                    .noOcclusion()));

    // --- small devices ---

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.LampBlock> ARCANE_LAMP = register("arcane_lamp",
            () -> lamp(me.moonscenty.thaumicrekindled.block.LampBlock.Kind.ARCANE));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.LampBlock> GROWTH_LAMP = register("growth_lamp",
            () -> lamp(me.moonscenty.thaumicrekindled.block.LampBlock.Kind.GROWTH));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.LampBlock> FERTILITY_LAMP =
            register("fertility_lamp", () -> lamp(me.moonscenty.thaumicrekindled.block.LampBlock.Kind.FERTILITY));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.LampLightBlock> LAMP_LIGHT =
            registerBlockOnly("lamp_light", () -> new me.moonscenty.thaumicrekindled.block.LampLightBlock(
                    BlockBehaviour.Properties.of()
                            .replaceable()
                            .noCollission()
                            .noLootTable()
                            .lightLevel(state -> 15)
                            .instabreak()
                            .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.HungryChestBlock> HUNGRY_CHEST =
            register("hungry_chest", () -> new me.moonscenty.thaumicrekindled.block.HungryChestBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.CHEST).mapColor(MapColor.WOOD)));


    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.LevitatorBlock> LEVITATOR = register("levitator",
            () -> new me.moonscenty.thaumicrekindled.block.LevitatorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.WOOD)
                    .strength(2.5F, 9.0F)));


    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.BarrierStoneBlock> BARRIER_STONE = register("barrier_stone",
            () -> new me.moonscenty.thaumicrekindled.block.BarrierStoneBlock(stone(MapColor.COLOR_BLACK)
                    .isValidSpawn(ModBlocks::never)));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.TravelStoneBlock> TRAVEL_STONE = register("travel_stone",
            () -> new me.moonscenty.thaumicrekindled.block.TravelStoneBlock(stone(MapColor.COLOR_BLACK)
                    .lightLevel(state -> 9).isValidSpawn(ModBlocks::never)));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.WardingAuraBlock> WARDING_AURA = registerBlockOnly("warding_aura",
            () -> new me.moonscenty.thaumicrekindled.block.WardingAuraBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE)
                    .noOcclusion().dynamicShape().noLootTable().replaceable().strength(0.0F)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                    .isValidSpawn(Blocks::never)));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.ArcaneEarBlock> ARCANE_EAR = register("arcane_ear",
            () -> new me.moonscenty.thaumicrekindled.block.ArcaneEarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .sound(net.minecraft.world.level.block.SoundType.WOOD)
                    .strength(1.0F, 12.0F)
                    .noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.SpaBlock> SPA = register("spa",
            () -> new me.moonscenty.thaumicrekindled.block.SpaBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)
                    .mapColor(MapColor.QUARTZ).strength(2.0F, 12.0F)));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.PurifyingFluidBlock> PURIFYING_FLUID =
            registerBlockOnly("purifying_fluid", () -> new me.moonscenty.thaumicrekindled.block.PurifyingFluidBlock(
                    ModFluids.PURIFYING.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.COLOR_LIGHT_BLUE)
                            .lightLevel(state -> 10)
                            .noLootTable()));

    // --- aura devices ---

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.RechargePedestalBlock> RECHARGE_PEDESTAL =
            register("recharge_pedestal", () -> new me.moonscenty.thaumicrekindled.block.RechargePedestalBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).mapColor(MapColor.STONE)
                            .strength(2.0F, 12.0F).noOcclusion()));



    private static BlockBehaviour.Properties smelter(MapColor colour) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.FURNACE)
                .mapColor(colour)
                .strength(3.0F, 15.0F)
                .sound(SoundType.STONE)
                .lightLevel(state -> state.getValue(AlchemicalFurnaceBlock.LIT) ? 12 : 0);
    }

    private static BlockBehaviour.Properties mirror() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.1F, 12.0F)
                .sound(jarSound()).noOcclusion().noCollission();
    }

    // the original's CustomSoundType: one sound for breaking, stepping and placing alike
    private static SoundType jarSound() {
        return new net.neoforged.neoforge.common.util.DeferredSoundType(1.0F, 1.0F, ModSounds.JAR, ModSounds.JAR,
                ModSounds.JAR, ModSounds.JAR, ModSounds.JAR);
    }

    private static BlockBehaviour.Properties device() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .sound(net.minecraft.world.level.block.SoundType.WOOD)
                .strength(2.0F, 12.0F)
                .noOcclusion();
    }


    private static me.moonscenty.thaumicrekindled.block.LampBlock lamp(me.moonscenty.thaumicrekindled.block.LampBlock.Kind kind) {
        return new me.moonscenty.thaumicrekindled.block.LampBlock(kind, BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .sound(net.minecraft.world.level.block.SoundType.METAL)
                .strength(1.0F, 12.0F)
                .noOcclusion()
                // original: the arcane lamp 15, the others 15 while charged and 8 otherwise
                .lightLevel(state -> kind == me.moonscenty.thaumicrekindled.block.LampBlock.Kind.ARCANE
                        || state.getValue(me.moonscenty.thaumicrekindled.block.LampBlock.ENABLED) ? 15 : 8));
    }

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.BellowsBlock> BELLOWS = register("bellows",
            () -> new me.moonscenty.thaumicrekindled.block.BellowsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                    .mapColor(MapColor.WOOD)
                    .strength(1.0F, 12.0F)
                    .noOcclusion()));


    public static final DeferredBlock<NodeStabilizerBlock> NODE_STABILIZER = register("node_stabilizer",
            () -> new NodeStabilizerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 12.0F)
                    .noOcclusion(), 1));
    public static final DeferredBlock<NodeStabilizerBlock> ADVANCED_NODE_STABILIZER =
            register("advanced_node_stabilizer",
            () -> new NodeStabilizerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS)
                    .mapColor(MapColor.STONE)
                    .strength(2.0F, 12.0F)
                    .noOcclusion(), 2));

    // --- taint ---

    public static final DeferredBlock<TaintFibreBlock> TAINT_FIBRE = register("taint_fibre",
            () -> new TaintFibreBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GRASS)
                    .strength(1.0F, 3.0F)
                    .sound(gore())
                    .lightLevel(TaintFibreBlock::lightOf)
                    .noCollission()
                    .noOcclusion()
                    .randomTicks()
                    .pushReaction(PushReaction.DESTROY)),
            // original BlockTaintFibresItem: each meta named apart
            (block, properties) -> new BlockItem(block, properties) {
                @Override
                public String getDescriptionId(net.minecraft.world.item.ItemStack stack) {
                    int growth = TaintFibreBlock.growthOf(stack);
                    return growth == TaintFibreBlock.FIBRE ? getDescriptionId() : getDescriptionId() + "." + growth;
                }
            });

    public static final DeferredBlock<TaintGroundBlock> TAINT_SOIL = registerTaintGround("taint_soil",
            TaintGroundBlock.Kind.SOIL, 1.5F);
    public static final DeferredBlock<TaintGroundBlock> TAINT_CRUST = registerTaintGround("taint_crust",
            TaintGroundBlock.Kind.CRUST, 1.75F);

    public static final DeferredBlock<FluxGooBlock> FLUX_GOO = register("flux_goo",
            () -> new FluxGooBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(0.5F)
                    .sound(new net.neoforged.neoforge.common.util.DeferredSoundType(1.0F, 1.0F,
                            ModSounds.GORE, ModSounds.GORE, ModSounds.GORE, ModSounds.GORE, ModSounds.GORE))
                    // original fluid luminosity 7, scaled by how full it is
                    .lightLevel(state -> (state.getValue(FluxGooBlock.LEVEL) + 1) * 7 / 8)
                    .noOcclusion()
                    .noCollission()
                    .replaceable()
                    .randomTicks()
                    .pushReaction(PushReaction.DESTROY)));


    public static final Map<CrystalType, DeferredBlock<CrystalBlock>> CRYSTALS = registerCrystals();
    public static final DeferredBlock<CrystalBlock> MIXED_CRYSTAL = register("mixed_crystal",
            () -> new CrystalBlock(null, crystal()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.StrangeCrystalBlock> STRANGE_CRYSTALS =
            registerBlockOnly("strange_crystals", () -> new me.moonscenty.thaumicrekindled.block.StrangeCrystalBlock(crystal()));
    public static final Map<CrystalType, DeferredBlock<me.moonscenty.thaumicrekindled.block.InfusedStoneBlock>> INFUSED_STONES =
            registerInfusedStones();

    public static final DeferredBlock<NitorBlock> NITOR = register("nitor", () -> new NitorBlock(
            BlockBehaviour.Properties.of()
                    .mapColor(DyeColor.YELLOW)
                    .instabreak()
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 15)
                    .noCollission()
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<HoleBlock> HOLE = registerBlockOnly("hole",
            () -> new HoleBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE)
                    .lightLevel(state -> 10)
                    .strength(-1.0F, 3600000.0F)
                    .noCollission()
                    .noOcclusion()
                    .noLootTable()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    // original BlockCosmeticSolid 4, 6 and 7: hardness 4, explosion resistance 20
    public static final DeferredBlock<Block> THAUMIUM_BLOCK = register("thaumium_block",
            () -> new Block(stone(MapColor.COLOR_PURPLE).strength(4.0F, 20.0F)));
    public static final DeferredBlock<Block> ALCHEMICAL_CONSTRUCT = register("alchemical_construct",
            () -> new Block(construct()));
    public static final DeferredBlock<Block> ADVANCED_ALCHEMICAL_CONSTRUCT =
            register("advanced_alchemical_construct", () -> new Block(construct()));

    // original BlockMetalDevice: hardness 3, resistance 17, not an opaque cube so nothing spawns on it
    private static BlockBehaviour.Properties construct() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 10.2F).sound(SoundType.METAL)
                .requiresCorrectToolForDrops().noOcclusion().isValidSpawn(ModBlocks::never);
    }

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.ItemGrateBlock> ITEM_GRATE = register("item_grate",
            () -> new me.moonscenty.thaumicrekindled.block.ItemGrateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).sound(SoundType.METAL).strength(3.0F, 10.2F).noOcclusion()
                    .requiresCorrectToolForDrops()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.FluxScrubberBlock> FLUX_SCRUBBER =
            register("flux_scrubber", () -> new me.moonscenty.thaumicrekindled.block.FluxScrubberBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE)
                            .strength(3.0F, 15.0F).noOcclusion().requiresCorrectToolForDrops()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.CompoundRechargeFocusBlock> COMPOUND_RECHARGE_FOCUS =
            register("compound_recharge_focus", () -> new me.moonscenty.thaumicrekindled.block.CompoundRechargeFocusBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE).sound(SoundType.STONE)
                            .strength(3.0F, 15.0F).noOcclusion().requiresCorrectToolForDrops()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.EssentiaReservoirBlock> ESSENTIA_RESERVOIR =
            register("essentia_reservoir", () -> new me.moonscenty.thaumicrekindled.block.EssentiaReservoirBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL)
                            .strength(2.0F, 10.2F).noOcclusion().requiresCorrectToolForDrops()));
    // original: warded things only their owner's wand lifts out
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.ArcaneDoorBlock> ARCANE_DOOR = register("arcane_door",
            () -> new me.moonscenty.thaumicrekindled.block.ArcaneDoorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).sound(net.minecraft.world.level.block.SoundType.METAL)
                    .strength(me.moonscenty.thaumicrekindled.block.Warding.hardness(
                            me.moonscenty.thaumicrekindled.block.ArcaneDoorBlock.UNWARDED), 999.0F).noOcclusion().noLootTable()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)),
            net.minecraft.world.item.DoubleHighBlockItem::new);
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.ArcanePressurePlateBlock> ARCANE_PRESSURE_PLATE =
            register("arcane_pressure_plate", () -> new me.moonscenty.thaumicrekindled.block.ArcanePressurePlateBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                            .sound(net.minecraft.world.level.block.SoundType.WOOD).strength(
                                    me.moonscenty.thaumicrekindled.block.Warding.hardness(
                                            me.moonscenty.thaumicrekindled.block.ArcanePressurePlateBlock.UNWARDED), 999.0F)
                            .noCollission().noLootTable()
                            .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    // original: hardness 3, resistance 17; built by a wand, never placed
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.AdvancedAlchemicalFurnaceBlock>
            ADVANCED_ALCHEMICAL_FURNACE = registerBlockOnly("advanced_alchemical_furnace",
                    () -> new me.moonscenty.thaumicrekindled.block.AdvancedAlchemicalFurnaceBlock(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.METAL).sound(SoundType.METAL).strength(3.0F, 10.2F).noOcclusion()
                            .requiresCorrectToolForDrops()
                            .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    // original: setResistance(999), and explosions never take it
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.WardedBlock> WARDED = registerBlockOnly("warded",
            () -> new me.moonscenty.thaumicrekindled.block.WardedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                    .strength(-1.0F, 599.4F).dynamicShape().noOcclusion().forceSolidOn().noLootTable()
                    .isValidSpawn(Blocks::never)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.WardedGlassBlock> WARDED_GLASS =
            register("warded_glass", () -> new me.moonscenty.thaumicrekindled.block.WardedGlassBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.NONE)
                            .sound(net.minecraft.world.level.block.SoundType.STONE).strength(
                                    me.moonscenty.thaumicrekindled.block.Warding.hardness(
                                            me.moonscenty.thaumicrekindled.block.WardedGlassBlock.UNWARDED), 999.0F)
                            .noOcclusion().noLootTable().isValidSpawn(Blocks::never)
                            .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.DeconstructionTableBlock> DECONSTRUCTION_TABLE =
            register("deconstruction_table", () -> new me.moonscenty.thaumicrekindled.block.DeconstructionTableBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                            .sound(net.minecraft.world.level.block.SoundType.WOOD).strength(2.5F).noOcclusion()
                            .ignitedByLava()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.WoodenTableBlock> WOODEN_TABLE = register("wooden_table",
            () -> new me.moonscenty.thaumicrekindled.block.WoodenTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD).sound(net.minecraft.world.level.block.SoundType.WOOD)
                    .strength(2.5F).noOcclusion().ignitedByLava()));

    public static final WoodSet GREATWOOD = registerWood("greatwood", Blocks.DARK_OAK_LOG, MapColor.COLOR_BROWN, 0, ModWorldgen.GREATWOOD_TREE);
    public static final WoodSet SILVERWOOD = registerWood("silverwood", Blocks.BIRCH_LOG, MapColor.SAND, 0, ModWorldgen.SAPLING_SILVERWOOD_TREE);
    public static final List<WoodSet> WOODS = List.of(GREATWOOD, SILVERWOOD);
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.aura.node.SilverwoodKnotBlock> SILVERWOOD_KNOT =
            registerBlockOnly("silverwood_knot", () -> new me.moonscenty.thaumicrekindled.aura.node.SilverwoodKnotBlock(
                    BlockBehaviour.Properties.ofFullCopy(SILVERWOOD.log().get()).lightLevel(state -> 7)));
    // original BlockManaPod: plants material, hardness 0.5, light by stage
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlock> MANA_POD =
            registerBlockOnly("mana_pod", () -> new me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.5F).randomTicks()
                            .noOcclusion().pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)
                            .lightLevel(state -> state.getValue(
                                    me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlock.AGE))));
    // --- vis network ---

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.aura.visnet.VisRelayBlock> VIS_RELAY =
            register("vis_relay", () -> new me.moonscenty.thaumicrekindled.aura.visnet.VisRelayBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.METAL)
                            .strength(3.0F, 17.0F).noOcclusion()
                            .lightLevel(state -> state.getValue(
                                    me.moonscenty.thaumicrekindled.aura.visnet.VisRelayBlock.LIT) ? 10 : 2)));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.aura.visnet.WorkbenchChargerBlock> WORKBENCH_CHARGER =
            register("workbench_charger", () -> new me.moonscenty.thaumicrekindled.aura.visnet.WorkbenchChargerBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.METAL)
                            .strength(3.0F, 17.0F).noOcclusion()));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.aura.visnet.NodeTransducerBlock> NODE_TRANSDUCER =
            register("node_transducer", () -> new me.moonscenty.thaumicrekindled.aura.visnet.NodeTransducerBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICKS).mapColor(MapColor.STONE)
                            .strength(2.0F, 12.0F).noOcclusion()));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.aura.visnet.EnergizedNodeBlock> ENERGIZED_NODE =
            registerBlockOnly("energized_node", () -> new me.moonscenty.thaumicrekindled.aura.visnet.EnergizedNodeBlock(
                    BlockBehaviour.Properties.of().noCollission().noOcclusion().strength(2.0F, 200.0F)
                            .lightLevel(state -> 8)
                            .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK).noLootTable()));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.taint.FluxGasBlock> FLUX_GAS = register("flux_gas",
            () -> new me.moonscenty.thaumicrekindled.block.taint.FluxGasBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .noOcclusion()
                    .noCollission()
                    .replaceable()
                    .lightLevel(state -> 7)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY)));

    public static final DeferredBlock<me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlock> AURA_NODE = register("aura_node",
            () -> new me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlock(BlockBehaviour.Properties.of()
                    .noCollission().noOcclusion().strength(2.0F, 200.0F).lightLevel(state -> 8)
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK).noLootTable()));

    public static final DeferredBlock<Block> ARCANE_STONE = register("arcane_stone",
            () -> new Block(stone(MapColor.COLOR_BLACK).strength(4.0F, 20.0F)));
    // original stairs and slabs keep the plain cosmetic values
    public static final StoneSet ARCANE_STONE_BRICKS = registerStoneSet("arcane_stone_bricks",
            () -> stone(MapColor.COLOR_BLACK).strength(4.0F, 20.0F), () -> stone(MapColor.COLOR_BLACK));
    public static final StoneSet ANCIENT_STONE = registerStoneSet("ancient_stone", MapColor.COLOR_GRAY);
    // original BlockCosmeticSolid 13: ancient stone nothing spawns on
    public static final DeferredBlock<Block> ANCIENT_STONE_NO_SPAWN = register("ancient_stone_no_spawn",
            () -> new Block(stone(MapColor.COLOR_GRAY).isValidSpawn(ModBlocks::never)));
    public static final List<StoneSet> STONE_SETS = List.of(ARCANE_STONE_BRICKS, ANCIENT_STONE);
    // original BlockCosmeticSolid 0, 1 and 8: hardness 30, resistance 999
    public static final DeferredBlock<Block> OBSIDIAN_TILE = register("obsidian_tile",
            () -> new Block(obsidianWork()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock> OBSIDIAN_TOTEM =
            register("obsidian_totem", () -> new me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock(
                    obsidianWork()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.totem.ChargedObsidianTotemBlock>
            // original getSubBlocks lists meta 8 too, so it has an item
            CHARGED_OBSIDIAN_TOTEM = register("charged_obsidian_totem",
                    () -> new me.moonscenty.thaumicrekindled.block.totem.ChargedObsidianTotemBlock(obsidianWork()));

    public static final DeferredBlock<Block> ANCIENT_ROCK = register("ancient_rock",
            () -> new Block(stone(MapColor.COLOR_GRAY)));
    public static final DeferredBlock<Block> ANCIENT_TILE = register("ancient_tile",
            () -> new Block(stone(MapColor.COLOR_GRAY)));
    // original BlockEldritch 5: hardness 2, resistance 30, light 12
    public static final DeferredBlock<Block> GLYPHED_STONE = register("glyphed_stone",
            () -> new DropExperienceBlock(UniformInt.of(1, 4), stone(MapColor.COLOR_GRAY).strength(2.0F, 30.0F)
                    .lightLevel(state -> 12).noOcclusion().isValidSpawn(ModBlocks::never)));
    // original BlockEldritch 7: unbreakable, unmoved by any blast, light 12
    public static final DeferredBlock<Block> ANCIENT_DOORWAY = register("ancient_doorway",
            () -> new Block(stone(MapColor.COLOR_GRAY).strength(-1.0F, 3600000.0F).noLootTable()
                    .lightLevel(state -> 12).isValidSpawn(ModBlocks::never)));
    // original BlockCosmeticSolid 14: light 4
    public static final DeferredBlock<Block> CRUSTED_STONE = register("crusted_stone",
            () -> new Block(stone(MapColor.COLOR_PURPLE).lightLevel(state -> 4)));
    // original BlockEldritch: no creature spawns on any of it
    public static final DeferredBlock<Block> GLOWING_CRUSTED_STONE = register("glowing_crusted_stone",
            () -> new Block(stone(MapColor.COLOR_PURPLE).strength(2.0F, 30.0F).lightLevel(state -> 12).noOcclusion()
                    .isValidSpawn(ModBlocks::never)));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.LootBlock> LOOT_URN = register("loot_urn",
            () -> new me.moonscenty.thaumicrekindled.block.LootBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(0.15F, 0.0F).noOcclusion().sound(new net.neoforged.neoforge.common.util.DeferredSoundType(
                            1.0F, 0.7F, me.moonscenty.thaumicrekindled.registry.ModSounds.URN_BREAK,
                            me.moonscenty.thaumicrekindled.registry.ModSounds.URN_BREAK,
                            () -> net.minecraft.sounds.SoundEvents.STONE_PLACE,
                            () -> net.minecraft.sounds.SoundEvents.STONE_HIT,
                            () -> net.minecraft.sounds.SoundEvents.STONE_FALL)), true));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.LootBlock> LOOT_CRATE = register("loot_crate",
            () -> new me.moonscenty.thaumicrekindled.block.LootBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(0.15F, 0.0F).noOcclusion().sound(SoundType.WOOD).ignitedByLava(), false));


    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock> ELDRITCH_ALTAR = registerBlockOnly("eldritch_altar",
            () -> new me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock(eldritch(), me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock.Part.ALTAR));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock> ELDRITCH_CAP = registerBlockOnly("eldritch_cap",
            () -> new me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock(eldritch(), me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock.Part.CAP));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock> ELDRITCH_OBELISK = registerBlockOnly(
            "eldritch_obelisk", () -> new me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock(eldritch(),
                    me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock.Part.OBELISK));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock> ELDRITCH_OBELISK_BODY = registerBlockOnly(
            "eldritch_obelisk_body", () -> new me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock(eldritch(),
                    me.moonscenty.thaumicrekindled.block.eldritch.EldritchStoneworkBlock.Part.OBELISK_BODY));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.EldritchPortalBlock> ELDRITCH_PORTAL = registerBlockOnly("eldritch_portal",
            () -> new me.moonscenty.thaumicrekindled.block.eldritch.EldritchPortalBlock(eldritch().strength(-1.0F, 3600000.0F).noCollission()
                    .lightLevel(state -> 15)));
    // original BlockEldritchNothing: the Outer Lands' walls of nothing
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlock> ELDRITCH_NOTHING =
            registerBlockOnly("eldritch_nothing", () -> new me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(-1.0F, 3600000.0F)
                            .noLootTable().isValidSpawn(ModBlocks::never).lightLevel(state -> 3)
                            .sound(SoundType.WOOL).pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    // original BlockEldritch 10, a trap
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.RunedStoneBlock> RUNED_STONE =
            register("runed_stone", () -> new me.moonscenty.thaumicrekindled.block.eldritch.RunedStoneBlock(
                    stone(MapColor.COLOR_BLACK).strength(15.0F, 30.0F).noLootTable()
                            .isValidSpawn(ModBlocks::never)));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.EldritchLockBlock> ELDRITCH_LOCK = registerBlockOnly("eldritch_lock",
            () -> new me.moonscenty.thaumicrekindled.block.eldritch.EldritchLockBlock(eldritch().strength(-1.0F, 3600000.0F)
                    .lightLevel(state -> 5)));
    // original BlockAiry 12: unseen, unbreakable, solid to walk into
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.ImpassableBlock> IMPASSABLE =
            registerBlockOnly("impassable", () -> new me.moonscenty.thaumicrekindled.block.eldritch.ImpassableBlock(
                    BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(-1.0F, 3600000.0F).noLootTable()
                            .noOcclusion().isValidSpawn(ModBlocks::never)
                            .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK)));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.SappingBlock> SAPPING = registerBlockOnly("sapping",
            () -> new me.moonscenty.thaumicrekindled.block.eldritch.SappingBlock(BlockBehaviour.Properties.of()
                    // original blockAiry 11: hardness 100, explosion resistance 50
                    .mapColor(MapColor.NONE).noCollission().replaceable().strength(100.0F, 50.0F).noLootTable()
                    .lightLevel(state -> 8).randomTicks()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.ShockBlock> SHOCK = registerBlockOnly("shock",
            () -> new me.moonscenty.thaumicrekindled.block.ShockBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE).noCollission().replaceable().strength(100.0F, 50.0F).noLootTable()
                    .lightLevel(state -> 8).randomTicks()));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.CrabSpawnerBlock> CRAB_SPAWNER = registerBlockOnly("crab_spawner",
            () -> new me.moonscenty.thaumicrekindled.block.eldritch.CrabSpawnerBlock(eldritch().strength(15.0F, 30.0F)
                    .lightLevel(state -> 4)));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.eldritch.LiquidDeathBlock> LIQUID_DEATH = registerBlockOnly("liquid_death",
            () -> new me.moonscenty.thaumicrekindled.block.eldritch.LiquidDeathBlock(ModFluids.DEATH.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                    .mapColor(MapColor.COLOR_PURPLE).lightLevel(state -> 2 * me.moonscenty.thaumicrekindled.block.eldritch.LiquidDeathFluid
                            .atLevel(state.getValue(net.minecraft.world.level.block.LiquidBlock.LEVEL)))));
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.BannerBlock> BANNER = registerBlockOnly("banner",
            () -> new me.moonscenty.thaumicrekindled.block.BannerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD).strength(1.0F).sound(SoundType.WOOD).noCollission().noOcclusion()
                    .ignitedByLava()));



    public static final DeferredBlock<Block> FLESH_BLOCK = register("flesh_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).strength(0.2F, 6.0F)
                    .sound(gore()).pushReaction(PushReaction.DESTROY)));

    public static final Map<net.minecraft.world.item.DyeColor, DeferredBlock<me.moonscenty.thaumicrekindled.block.TallowCandleBlock>>
            TALLOW_CANDLES = registerCandles();


    private static Map<net.minecraft.world.item.DyeColor, DeferredBlock<me.moonscenty.thaumicrekindled.block.TallowCandleBlock>> registerCandles() {
        Map<net.minecraft.world.item.DyeColor, DeferredBlock<me.moonscenty.thaumicrekindled.block.TallowCandleBlock>> made =
                new EnumMap<>(net.minecraft.world.item.DyeColor.class);
        for (net.minecraft.world.item.DyeColor colour : net.minecraft.world.item.DyeColor.values()) {
            made.put(colour, register(colour.getSerializedName() + "_tallow_candle",
                    () -> new me.moonscenty.thaumicrekindled.block.TallowCandleBlock(colour, BlockBehaviour.Properties.of()
                            .mapColor(colour.getMapColor()).strength(0.1F).sound(SoundType.WOOL).noCollission()
                            .noOcclusion().lightLevel(state -> 14).pushReaction(
                                    net.minecraft.world.level.material.PushReaction.DESTROY))));
        }
        return Collections.unmodifiableMap(made);
    }

    private static BlockBehaviour.Properties eldritch() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(50.0F, 12000.0F)
                .sound(SoundType.STONE).lightLevel(state -> 8).noOcclusion().noLootTable()
                .isValidSpawn(ModBlocks::never);
    }

    private static boolean nowhere(net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return false;
    }

    private static boolean never(net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.entity.EntityType<?> type) {
        return false;
    }


    // original BlockCosmeticSolid 9 and 10
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.GolemFetterBlock> GOLEM_FETTER = register(
            "golem_fetter", () -> new me.moonscenty.thaumicrekindled.block.GolemFetterBlock(stone(MapColor.STONE)));
    // original BlockCosmeticSolid 5
    public static final DeferredBlock<Block> TALLOW_BLOCK = register("tallow_block",
            () -> new Block(stone(MapColor.TERRACOTTA_WHITE)));
    public static final DeferredBlock<HalfTransparentBlock> AMBER_BLOCK = register("amber_block", () -> new AmberBlock(amber()));
    public static final DeferredBlock<HalfTransparentBlock> AMBER_BRICKS = register("amber_bricks", () -> new AmberBlock(amber()));

    // original BlockCosmeticOpaque: lets light through less three per block; a normal cube, so mobs spawn on it
    // and it carries redstone; nothing drops when it is blown up
    private static final class AmberBlock extends HalfTransparentBlock {
        AmberBlock(BlockBehaviour.Properties properties) {
            super(properties);
        }

        @Override
        public boolean dropFromExplosion(net.minecraft.world.level.Explosion explosion) {
            return false;
        }

        @Override
        protected int getLightBlock(net.minecraft.world.level.block.state.BlockState state,
                net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return 3;
        }

        @Override
        protected boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState state,
                net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
            return false;
        }
    }

    private static StoneSet registerStoneSet(String name, MapColor color) {
        return registerStoneSet(name, () -> stone(color));
    }

    private static StoneSet registerStoneSet(String name,
            java.util.function.Supplier<BlockBehaviour.Properties> properties) {
        return registerStoneSet(name, properties, properties);
    }

    private static StoneSet registerStoneSet(String name, java.util.function.Supplier<BlockBehaviour.Properties> block,
            java.util.function.Supplier<BlockBehaviour.Properties> shapes) {
        DeferredBlock<Block> base = register(name, () -> new Block(block.get()));
        return new StoneSet(base,
                register(name + "_stairs", () -> new StairBlock(base.get().defaultBlockState(), shapes.get())),
                register(name + "_slab", () -> new SlabBlock(shapes.get())));
    }

    private static BlockBehaviour.Properties obsidianWork() {
        return stone(MapColor.COLOR_BLACK).strength(30.0F, 599.4F);
    }

    private static BlockBehaviour.Properties stone(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties amber() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_ORANGE)
                .requiresCorrectToolForDrops()
                // original BlockCosmeticOpaque is a BlockContainer, which pistons leave alone
                .pushReaction(PushReaction.BLOCK)
                .strength(1.5F, 3.0F)
                .sound(SoundType.STONE)
                .noOcclusion()
                .isViewBlocking((state, level, pos) -> false);
    }

    public static final DeferredBlock<ShimmerleafBlock> SHIMMERLEAF = register("shimmerleaf", () -> new ShimmerleafBlock(plant(8)));
    public static final DeferredBlock<CinderpearlBlock> CINDERPEARL = register("cinderpearl", () -> new CinderpearlBlock(plant(8)));
    public static final DeferredBlock<VishroomBlock> VISHROOM = register("vishroom", () -> new VishroomBlock(plant(8)));
    public static final List<DeferredBlock<? extends Block>> PLANTS = List.of(SHIMMERLEAF, CINDERPEARL, VISHROOM);
    public static final DeferredBlock<me.moonscenty.thaumicrekindled.block.EtherealBloomBlock> ETHEREAL_BLOOM = register("ethereal_bloom",
            () -> new me.moonscenty.thaumicrekindled.block.EtherealBloomBlock(plant(15)));

    private static BlockBehaviour.Properties plant(int light) {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.POPPY).lightLevel(state -> light);
    }

    private static WoodSet registerWood(String name, Block logTemplate, MapColor plankColor, int logLight, ResourceKey<ConfiguredFeature<?, ?>> tree) {
        TreeGrower grower = new TreeGrower(ThaumicRekindled.MODID + ":" + name, Optional.empty(), Optional.of(tree), Optional.empty());
        boolean silver = name.equals("silverwood");
        // original BlockWoodenDevice 6 and 7: a power source, so no redstone through it and no suffocating in it;
        // pistons break it
        DeferredBlock<Block> planks = register(name + "_planks",
                () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).mapColor(plankColor)
                        .strength(2.5F, 6.0F).isRedstoneConductor(ModBlocks::nowhere).isSuffocating(ModBlocks::nowhere)
                        .pushReaction(PushReaction.DESTROY)));
        return new WoodSet(name,
                register(name + "_log", () -> new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(logTemplate).strength(2.5F, 2.5F).lightLevel(state -> logLight))),
                planks,
                register(name + "_leaves", () -> new me.moonscenty.thaumicrekindled.block.MagicalLeavesBlock(
                        BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_LEAVES).lightLevel(state -> silver ? 7 : 0),
                        silver)),
                register(name + "_sapling", () -> new me.moonscenty.thaumicrekindled.block.MagicalSaplingBlock(grower,
                        BlockBehaviour.Properties.ofFullCopy(Blocks.DARK_OAK_SAPLING).lightLevel(state -> silver ? 8 : 0),
                        silver ? 50 : 25)),
                register(name + "_stairs", () -> new StairBlock(planks.get().defaultBlockState(),
                        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).mapColor(plankColor)
                                .strength(2.5F, 6.0F))),
                register(name + "_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
                        .mapColor(plankColor).strength(2.0F, 3.0F))));
    }

    private static BlockBehaviour.Properties tubing() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BARS)
                .mapColor(MapColor.GOLD)
                .strength(0.5F, 3.0F)
                .noOcclusion();
    }

    private static Map<CrystalType, DeferredBlock<CrystalBlock>> registerCrystals() {
        Map<CrystalType, DeferredBlock<CrystalBlock>> crystals = new EnumMap<>(CrystalType.class);
        for (CrystalType type : CrystalType.values()) {
            crystals.put(type, register(type.getName() + "_crystal", () -> new CrystalBlock(type, crystal())));
        }
        return Collections.unmodifiableMap(crystals);
    }

    // original BlockCrystal: glass, hardness 0.7, light 0.5
    private static BlockBehaviour.Properties crystal() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.QUARTZ)
                .strength(0.7F, 0.6F)
                .sound(new net.neoforged.neoforge.common.util.DeferredSoundType(1.0F, 1.0F, ModSounds.CRYSTAL,
                        ModSounds.CRYSTAL, ModSounds.CRYSTAL, ModSounds.CRYSTAL, ModSounds.CRYSTAL))
                .lightLevel(state -> 7)
                .noOcclusion()
                // original: a tile entity on glass, so pistons stop at it
                .pushReaction(PushReaction.BLOCK);
    }

    private static Map<CrystalType, DeferredBlock<me.moonscenty.thaumicrekindled.block.InfusedStoneBlock>> registerInfusedStones() {
        Map<CrystalType, DeferredBlock<me.moonscenty.thaumicrekindled.block.InfusedStoneBlock>> stones =
                new EnumMap<>(CrystalType.class);
        for (CrystalType type : CrystalType.values()) {
            // original BlockCustomOre: rock, hardness 1.5, resistance 5
            stones.put(type, register(type.getName() + "_infused_stone",
                    () -> new me.moonscenty.thaumicrekindled.block.InfusedStoneBlock(type, BlockBehaviour.Properties
                            .ofFullCopy(Blocks.STONE).strength(1.5F, 3.0F))));
        }
        return Collections.unmodifiableMap(stones);
    }

    // original MaterialTaint: overrides setRequiresTool to do nothing, so bare hands drop; pushing breaks it
    private static DeferredBlock<TaintGroundBlock> registerTaintGround(String name, TaintGroundBlock.Kind kind,
            float hardness) {
        return register(name, () -> new TaintGroundBlock(kind, BlockBehaviour.Properties.of()
                .mapColor(MapColor.GRASS)
                .strength(hardness, 6.0F)
                .sound(gore())
                .randomTicks()
                .pushReaction(PushReaction.DESTROY)));
    }

    // original CustomSoundType("gore", 0.5, 0.8)
    private static SoundType gore() {
        return new net.neoforged.neoforge.common.util.DeferredSoundType(0.5F, 0.8F, ModSounds.GORE, ModSounds.GORE,
                ModSounds.GORE, ModSounds.GORE, ModSounds.GORE);
    }

    private static <T extends Block> DeferredBlock<T> registerBlockOnly(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    private static <T extends Block> DeferredBlock<T> register(String name, Supplier<T> block) {
        return register(name, block, BlockItem::new);
    }

    private static <T extends Block> DeferredBlock<T> register(String name, Supplier<T> block,
            BiFunction<Block, Item.Properties, BlockItem> asItem) {
        DeferredBlock<T> registered = BLOCKS.register(name, block);
        ModItems.ITEMS.register(name, () -> asItem.apply(registered.get(), new Item.Properties()));
        return registered;
    }
}
