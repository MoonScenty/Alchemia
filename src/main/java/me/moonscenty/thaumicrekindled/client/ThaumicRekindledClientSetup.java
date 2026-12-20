package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.joml.Matrix4f;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.entity.FilterTubeBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import me.moonscenty.thaumicrekindled.client.particle.EssenceParticle;
import me.moonscenty.thaumicrekindled.client.particle.SparkleParticle;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.item.ThaumonomiconItem;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModMenus;
import me.moonscenty.thaumicrekindled.registry.ModParticles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import me.moonscenty.thaumicrekindled.client.armour.FortressExtensions;
import me.moonscenty.thaumicrekindled.client.armour.RobeExtensions;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.item.RobeItem;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public class ThaumicRekindledClientSetup {
    @SubscribeEvent
    public static void wrapModels(ModelEvent.ModifyBakingResult event) {
        event.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(ModBlocks.WARDED.get().defaultBlockState()),
                (location, ours) -> new WardedBlockModel(ours));
        for (var inset : List.of(ModBlocks.GLYPHED_STONE, ModBlocks.GLOWING_CRUSTED_STONE)) {
            event.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(inset.get().defaultBlockState()),
                    (location, ours) -> new EldritchInsetModel(ours));
        }
        ModBlocks.WARDED_GLASS.get().getStateDefinition().getPossibleStates().forEach(state -> event.getModels()
                .computeIfPresent(BlockModelShaper.stateToModelLocation(state),
                        (location, ours) -> new WardedGlassModel(ours)));
        String[] ancient = {"block/ancient_stone", "block/ancient_stone_2", "block/ancient_stone_3",
            "block/ancient_stone_4"};
        picked(event, ModBlocks.ANCIENT_STONE.block().get(), PickedFaceModel.scattered(0), ancient);
        // original BlockCosmeticStairs asks with side + 100
        picked(event, ModBlocks.ANCIENT_STONE.stairs().get(), PickedFaceModel.scattered(100), ancient);
        picked(event, ModBlocks.ANCIENT_ROCK.get(), PickedFaceModel.tiled(), "block/ancient_rock_1",
                "block/ancient_rock_2", "block/ancient_rock_3", "block/ancient_rock_4");
        picked(event, ModBlocks.ANCIENT_STONE_NO_SPAWN.get(), PickedFaceModel.scattered(0), ancient);
        picked(event, ModBlocks.RUNED_STONE.get(), PickedFaceModel.scattered(0), "block/runed_stone",
                "block/runed_stone_2", "block/runed_stone_3", "block/runed_stone_4");
        Stream.of(ModBlocks.TUBE, ModBlocks.TUBE_VALVE, ModBlocks.TUBE_ONEWAY, ModBlocks.TUBE_RESTRICT,
                ModBlocks.TUBE_FILTER, ModBlocks.TUBE_BUFFER).forEach(tube -> tube.get().getStateDefinition()
                .getPossibleStates().forEach(state -> event.getModels().computeIfPresent(
                        BlockModelShaper.stateToModelLocation(state),
                        (location, ours) -> new LegacyTubeModel(ours, state))));
        ModBlocks.FURNACE_SHELL.get().getStateDefinition().getPossibleStates().forEach(state -> event.getModels()
                .computeIfPresent(BlockModelShaper.stateToModelLocation(state),
                        (location, ours) -> new FurnaceModel(ours)));
        ModBlocks.TALLOW_CANDLES.values().forEach(candle -> candle.get().getStateDefinition().getPossibleStates()
                .forEach(state -> event.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(state),
                        (location, ours) -> new CandleModel(ours))));
        ModBlocks.TAINT_FIBRE.get().getStateDefinition().getPossibleStates().forEach(state -> event.getModels()
                .computeIfPresent(BlockModelShaper.stateToModelLocation(state),
                        (location, ours) -> new TaintFibreModel(ours, state)));
        event.getModels().computeIfPresent(ModelResourceLocation.inventory(ModItems.WAND.getId()),
                (location, ours) -> new WandRenderer.Switch(ours));
        // all three meshes are modelled lying down and stood up from the block's middle
        Matrix4f standing = new Matrix4f().translate(0.5F, 0.0F, 0.5F).rotateX((float) Math.toRadians(-90.0));
        List<LegacyMeshItemModel.Placed> stabilizer = new ArrayList<>();
        stabilizer.add(new LegacyMeshItemModel.Placed("lock", standing));
        for (int arm = 0; arm < 4; arm++) {
            stabilizer.add(new LegacyMeshItemModel.Placed("piston", new Matrix4f(standing)
                    .rotateZ((float) Math.toRadians(90.0 * arm)).rotateY((float) Math.toRadians(45.0))));
        }
        event.getModels().computeIfPresent(ModelResourceLocation.inventory(ModBlocks.NODE_STABILIZER.getId()),
                (location, ours) -> new LegacyMeshItemModel(ours, LegacyAssets.STABILIZER_MESH, true,
                        ThaumicRekindled.id("item/legacy/node_stabilizer"), stabilizer));
        event.getModels().computeIfPresent(ModelResourceLocation.inventory(ModBlocks.ADVANCED_NODE_STABILIZER.getId()),
                (location, ours) -> new LegacyMeshItemModel(ours, LegacyAssets.STABILIZER_MESH, true,
                        ThaumicRekindled.id("item/legacy/node_stabilizer"), stabilizer));
        List<LegacyMeshItemModel.Placed> alembic = List.of(
                new LegacyMeshItemModel.Placed("Legs", standing),
                new LegacyMeshItemModel.Placed("Pot", standing),
                new LegacyMeshItemModel.Placed("Panel", standing));
        event.getModels().computeIfPresent(ModelResourceLocation.inventory(ModBlocks.ALEMBIC.getId()),
                (location, ours) -> new LegacyMeshItemModel(ours, LegacyAssets.ALEMBIC_MESH, true,
                        ThaumicRekindled.id("item/legacy/alembic"), alembic));
        // original draws the scrubber in the hand as it sits on a floor
        Matrix4f fixedDown = new Matrix4f().translate(0.5F, 0.5F, 0.5F).rotateX((float) Math.toRadians(-90.0))
                .translate(0.0F, 0.0F, -0.5F);
        event.getModels().computeIfPresent(ModelResourceLocation.inventory(ModBlocks.FLUX_SCRUBBER.getId()),
                (location, ours) -> new LegacyMeshItemModel(ours, LegacyAssets.OBELISK_CAP_MESH, true,
                        ThaumicRekindled.id("item/legacy/flux_scrubber"), List.of(
                                new LegacyMeshItemModel.Placed("Cap", fixedDown),
                                new LegacyMeshItemModel.Placed("Tip", fixedDown))));
        event.getModels().computeIfPresent(ModelResourceLocation.inventory(ModBlocks.ESSENTIA_RESERVOIR.getId()),
                (location, ours) -> new LegacyMeshItemModel(ours, LegacyAssets.RESERVOIR_MESH, true,
                        ThaumicRekindled.id("item/legacy/essentia_reservoir"), List.of(
                                new LegacyMeshItemModel.Placed("Cylinder001", fixedDown))));
        event.getModels().computeIfPresent(ModelResourceLocation.inventory(ModItems.THAUMOMETER.getId()),
                (location, ours) -> new LegacyScannerModel(ours));
    }

    @SubscribeEvent
    public static void registerExtraModels(ModelEvent.RegisterAdditional event) {
        event.register(ResearchTableRenderer.QUILL);
        event.register(WandRenderer.STAFF);
        event.register(GolemRenderer.CAST_ROD);
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ThaumonomiconItem.opener = () -> Minecraft.getInstance().setScreen(new ThaumonomiconScreen());

        for (Item item : List.of(ModItems.PHIAL.get(), ModItems.JAR_LABEL.get())) {
            ItemProperties.register(item, ThaumicRekindled.id("filled"), (stack, level, holder, seed) ->
                    stack.has(ModDataComponents.ESSENTIA.get()) ? 1 : 0);
        }
        for (Item item : List.of(ModBlocks.MIRROR.get().asItem(), ModBlocks.MIRROR_ESSENTIA.get().asItem())) {
            ItemProperties.register(item, ThaumicRekindled.id("linked"), (stack, level, holder, seed) ->
                    stack.has(ModDataComponents.MIRROR_LINK.get()) ? 1 : 0);
        }
        for (var placer : ModItems.GOLEM_PLACERS.values()) {
            ItemProperties.register(placer.get(), ThaumicRekindled.id("golem_parts"), (stack, level, holder, seed) -> {
                var build = me.moonscenty.thaumicrekindled.item.golem.GolemPlacerItem.build(stack);
                return ((build.advanced() ? 1 : 0)
                        + (build.core() != me.moonscenty.thaumicrekindled.golem.GolemParts.NO_CORE ? 2 : 0)) / 3.0F;
            });
        }
        ItemProperties.register(ModItems.RESEARCH_NOTES.get(), ThaumicRekindled.id("complete"), (stack, level, holder, seed) -> {
            var note = me.moonscenty.thaumicrekindled.item.ResearchNoteItem.noteOn(stack);
            return note != null && note.complete() ? 1 : 0;
        });
        ItemProperties.register(ModItems.BONE_BOW.get(), ThaumicRekindled.id("pulling"), (stack, level, holder, seed) ->
                holder != null && holder.isUsingItem() && holder.getUseItem() == stack ? 1 : 0);
        ItemProperties.register(ModItems.BONE_BOW.get(), ThaumicRekindled.id("pull"), (stack, level, holder, seed) ->
                holder == null || holder.getUseItem() != stack ? 0
                        : (stack.getUseDuration(holder) - holder.getUseItemRemainingTicks())
                                / (float) me.moonscenty.thaumicrekindled.item.BoneBowItem.FULL_DRAW);
        ItemProperties.register(ModItems.SINISTER_STONE.get(), ThaumicRekindled.id("active"), (stack, level, holder, seed) ->
                me.moonscenty.thaumicrekindled.item.SinisterStoneItem.feels(
                        holder != null ? holder : Minecraft.getInstance().player) ? 1 : 0);
        ItemProperties.register(ModBlocks.TAINT_FIBRE.get().asItem(), ThaumicRekindled.id("growth"),
                (stack, level, holder, seed) -> me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.growthOf(stack));
        for (var jar : List.of(ModBlocks.JAR, ModBlocks.VOID_JAR)) {
            ItemProperties.register(jar.get().asItem(), ThaumicRekindled.id("filled"),
                    (stack, level, holder, seed) -> stack.has(ModDataComponents.CONTENTS.get())
                            || stack.has(ModDataComponents.ESSENTIA.get()) ? 1 : 0);
        }
        for (var death : List.of(me.moonscenty.thaumicrekindled.registry.ModFluids.DEATH.get(),
                me.moonscenty.thaumicrekindled.registry.ModFluids.FLOWING_DEATH.get())) {
            net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(death,
                    net.minecraft.client.renderer.RenderType.translucent());
        }
        net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                me.moonscenty.thaumicrekindled.registry.ModFluids.PURIFYING.get(),
                net.minecraft.client.renderer.RenderType.translucent());
        net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(
                me.moonscenty.thaumicrekindled.registry.ModFluids.FLOWING_PURIFYING.get(),
                net.minecraft.client.renderer.RenderType.translucent());
    }

    private static void picked(ModelEvent.ModifyBakingResult event, net.minecraft.world.level.block.Block block,
            PickedFaceModel.Picker picker, String... pictures) {
        block.getStateDefinition().getPossibleStates().forEach(state -> event.getModels().computeIfPresent(
                BlockModelShaper.stateToModelLocation(state),
                (location, ours) -> new PickedFaceModel(ours, picker, pictures)));
    }

    // original Utils.colors, by dye number
    private static final int[] CANDLE = {0xF0F0F0, 0xEB8844, 0xC354CD, 0x6689D3, 0xDECF2A, 0x41CD34, 0xD88198,
            0x434343, 0xA0A0A0, 0x287697, 0x7B2FBE, 0x253192, 0x51301A, 0x3B511A, 0xB3312C, 0x1E1B1B};

    @SubscribeEvent
    public static void registerItemColours(RegisterColorHandlersEvent.Item event) {
        ModBlocks.TALLOW_CANDLES.forEach((dye, candle) -> event.register((stack, tint) ->
                tint == 0 ? FastColor.ARGB32.opaque(CANDLE[dye.getId()]) : -1, candle.get()));
        event.register((stack, tint) -> tint == 1 ? named(stack) : PLAIN, ModItems.PHIAL.get());
        event.register((stack, tint) -> tint != 1 || Minecraft.getInstance().level == null ? -1
                : FastColor.ARGB32.opaque(me.moonscenty.thaumicrekindled.item.ResearchNoteItem.colour(
                        me.moonscenty.thaumicrekindled.item.ResearchNoteItem.noteOn(stack),
                        Minecraft.getInstance().level.registryAccess())), ModItems.RESEARCH_NOTES.get());
        // original BlockLifterRenderer inventory: ore colours 4 and 5
        event.register((stack, tint) -> tint == 0 ? FastColor.ARGB32.opaque(0x00A000)
                : tint == 1 ? FastColor.ARGB32.opaque(0xEECCFF) : -1, ModBlocks.LEVITATOR.get());
        ModItems.APPRENTICE_RINGS.values().forEach(ring -> event.register((stack, tint) ->
                FastColor.ARGB32.opaque(ring.get().primal().value().color()), ring.get()));
        event.register((stack, tint) -> tint == 0 ? cycling(stack) : PLAIN, ModItems.CRYSTALLIZED_ESSENCE.get());
        event.register((stack, tint) -> tint == 0 ? cycling(stack) : PLAIN, ModItems.WISPY_ESSENCE.get());
        // original ItemManaBean.getColorFromItemStack: a bean with no aspect cycles through them all
        event.register((stack, tint) -> {
            Holder<me.moonscenty.thaumicrekindled.aspect.Aspect> aspect = stack.get(ModDataComponents.ESSENTIA.get());
            if (aspect != null) {
                return FastColor.ARGB32.opaque(aspect.value().color());
            }
            var all = me.moonscenty.thaumicrekindled.registry.ModAspects.REGISTRY.stream().toList();
            return all.isEmpty() ? PLAIN
                    : FastColor.ARGB32.opaque(all.get((int) (System.currentTimeMillis() / 500L % all.size())).color());
        }, ModItems.MANA_BEAN.get());
        event.register((stack, tint) -> tint == 1 ? named(stack) : PLAIN, ModItems.JAR_LABEL.get());
        ModBlocks.INFUSED_STONES.forEach((type, stone) -> event.register(
                (stack, tint) -> tint == 0 ? FastColor.ARGB32.opaque(type.colour()) : PLAIN, stone.get().asItem()));
        // original BlockMagicalLeaves.getRenderColor
        event.register((stack, tint) -> FastColor.ARGB32.opaque(net.minecraft.world.level.FoliageColor.getDefaultColor()),
                ModBlocks.GREATWOOD.leaves().get());
        // original BlockTaintFibresItem.getColorFromItemStack: the taint biome's colour
        event.register((stack, tint) -> FastColor.ARGB32.opaque(0x6D4189), ModBlocks.TAINT_FIBRE.get());
        // original BlockTaint.getRenderColor: the tainted land's own colour
        event.register((stack, tint) -> FastColor.ARGB32.opaque(0x6D4189), ModBlocks.TAINT_SOIL.get());
        ModItems.ROBES.values().forEach(robe -> event.register(
                (stack, tint) -> tint == 0 ? FastColor.ARGB32.opaque(RobeItem.dyed(stack)) : PLAIN, robe.get()));
    }

    // item tints read the top byte as alpha, so a bare 0xFFFFFF would be invisible
    private static final int PLAIN = FastColor.ARGB32.opaque(0xFFFFFF);

    // original ItemWispEssence/ItemCrystalEssence: with no aspect the colour turns every half second
    private static int cycling(ItemStack stack) {
        if (stack.has(ModDataComponents.ESSENTIA.get())) {
            return named(stack);
        }
        var all = me.moonscenty.thaumicrekindled.registry.ModAspects.REGISTRY.stream().toList();
        return all.isEmpty() ? PLAIN
                : FastColor.ARGB32.opaque(all.get((int) (System.currentTimeMillis() / 500L % all.size())).color());
    }

    private static int named(ItemStack stack) {
        Holder<Aspect> aspect = stack.get(ModDataComponents.ESSENTIA.get());
        return aspect == null ? PLAIN : FastColor.ARGB32.opaque(aspect.value().color());
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.RESEARCH_TABLE.get(), ResearchTableScreen::new);
        event.register(ModMenus.ARCANE_WORKBENCH.get(), ArcaneWorkbenchScreen::new);
        event.register(ModMenus.DECONSTRUCTION_TABLE.get(), DeconstructionTableScreen::new);
        event.register(ModMenus.ALCHEMICAL_FURNACE.get(), AlchemicalFurnaceScreen::new);
        event.register(ModMenus.HAND_MIRROR.get(), HandMirrorScreen::new);
        event.register(ModMenus.HARNESS.get(), HarnessScreen::new);
        event.register(ModMenus.ARCANE_BORE.get(), ArcaneBoreScreen::new);
        event.register(ModMenus.THAUMATORIUM.get(), ThaumatoriumScreen::new);
        event.register(ModMenus.FOCUS_POUCH.get(), FocusPouchScreen::new);
        event.register(ModMenus.FOCAL_MANIPULATOR.get(), FocalManipulatorScreen::new);
        event.register(ModMenus.SPA.get(), SpaScreen::new);
        event.register(ModMenus.PECH.get(), PechScreen::new);
        event.register(ModMenus.GOLEM.get(), GolemScreen::new);
        event.register(ModMenus.TRAVELING_TRUNK.get(), TravelingTrunkScreen::new);
    }

    @SubscribeEvent
    public static void registerBlockColours(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tint) -> level == null || pos == null ? -1
                : Minecraft.getInstance().getBlockColors().getColor(
                        me.moonscenty.thaumicrekindled.block.WardedBlock.held(level, pos), level, pos, tint),
                ModBlocks.WARDED.get());
        ModBlocks.TALLOW_CANDLES.forEach((dye, candle) -> event.register((state, level, pos, tint) ->
                tint == 0 ? CANDLE[dye.getId()] : 0xFFFFFF, candle.get()));
        event.register((state, level, pos, tint) ->
                level != null && pos != null && level.getBlockEntity(pos) instanceof FilterTubeBlockEntity filter
                        ? filter.only().map(aspect -> aspect.value().color()).orElse(0xFFFFFF)
                        : 0xFFFFFF, ModBlocks.TUBE_FILTER.get());

        // original BlockLifterRenderer: a green glow on top, violet at the sides
        event.register((state, level, pos, tint) -> tint == 0 ? 0x00A000 : tint == 1 ? 0xDD11FF : -1,
                ModBlocks.LEVITATOR.get());
        ModBlocks.INFUSED_STONES.forEach((type, stone) -> event.register(
                (state, level, pos, tint) -> tint == 0 ? type.colour() : -1, stone.get()));
        // original BlockMagicalLeaves.colorMultiplier: the biome's foliage
        event.register((state, level, pos, tint) -> level == null || pos == null
                ? net.minecraft.world.level.FoliageColor.getDefaultColor()
                : nineBiomes(pos, net.minecraft.client.renderer.BiomeColors.FOLIAGE_COLOR_RESOLVER),
                ModBlocks.GREATWOOD.leaves().get());
        // original BlockTaintFibres.colorMultiplier: the biome's grass
        event.register((state, level, pos, tint) -> level == null || pos == null
                ? net.minecraft.world.level.GrassColor.get(0.5, 1.0)
                : nineBiomes(pos, net.minecraft.client.renderer.BiomeColors.GRASS_COLOR_RESOLVER),
                ModBlocks.TAINT_FIBRE.get(), ModBlocks.TAINT_SOIL.get());
    }

    // original: the 3x3 biomes round the block, each asked for its colour at the block itself
    private static int nineBiomes(net.minecraft.core.BlockPos pos, net.minecraft.world.level.ColorResolver colour) {
        net.minecraft.client.multiplayer.ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return 0xFFFFFF;
        }
        int red = 0;
        int green = 0;
        int blue = 0;
        net.minecraft.core.BlockPos.MutableBlockPos at = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                int rgb = colour.getColor(level.getBiome(at.set(pos.getX() + dx, pos.getY(), pos.getZ() + dz)).value(),
                        pos.getX(), pos.getZ());
                red += rgb >> 16 & 0xFF;
                green += rgb >> 8 & 0xFF;
                blue += rgb & 0xFF;
            }
        }
        return (red / 9 & 0xFF) << 16 | (green / 9 & 0xFF) << 8 | blue / 9 & 0xFF;
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return WandRenderer.get();
            }
        }, ModItems.WAND.get());
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return ThaumometerItemRenderer.INSTANCE;
            }
        }, ModItems.THAUMOMETER.get());
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return DeviceItemRenderer.INSTANCE;
            }
        }, ModBlocks.CENTRIFUGE.get().asItem(), ModBlocks.CRYSTALLIZER.get().asItem(),
                ModBlocks.ARCANE_BORE.get().asItem(), ModBlocks.ARCANE_BORE_BASE.get().asItem(),
                ModBlocks.VIS_RELAY.get().asItem(), ModBlocks.WORKBENCH_CHARGER.get().asItem(),
                ModBlocks.INFUSION_MATRIX.get().asItem(), ModBlocks.BRAIN_JAR.get().asItem(),
                ModBlocks.NODE_TRANSDUCER.get().asItem(), ModBlocks.DECONSTRUCTION_TABLE.get().asItem(),
                ModBlocks.WOODEN_TABLE.get().asItem(), ModBlocks.ARCANE_WORKBENCH.get().asItem(),
                ModBlocks.FOCAL_MANIPULATOR.get().asItem(), ModItems.BANNER.get(), ModItems.CRIMSON_BANNER.get(),
                ModBlocks.JAR.get().asItem(), ModBlocks.VOID_JAR.get().asItem());
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return DeviceItemRenderer.INSTANCE;
            }
        }, java.util.stream.Stream.concat(ModBlocks.CRYSTALS.values().stream(), java.util.stream.Stream.of(
                ModBlocks.MIXED_CRYSTAL)).map(block -> block.get().asItem())
                .toArray(net.minecraft.world.item.Item[]::new));
        // original BlockCustomOre.addHitEffects
        ModBlocks.INFUSED_STONES.forEach((type, stone) -> event.registerBlock(
                new net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions() {
                    @Override
                    public boolean addHitEffects(net.minecraft.world.level.block.state.BlockState state,
                            net.minecraft.world.level.Level level, net.minecraft.world.phys.HitResult target,
                            net.minecraft.client.particle.ParticleEngine manager) {
                        if (level instanceof net.minecraft.client.multiplayer.ClientLevel client
                                && target instanceof net.minecraft.world.phys.BlockHitResult block) {
                            CrystalSparks.sparkle(client, block.getBlockPos(), type.sparkle());
                        }
                        return false;
                    }
                }, stone.get()));
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return BellowsItemRenderer.INSTANCE;
            }
        }, ModBlocks.BELLOWS.get().asItem());
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return AuraNodeItemRenderer.INSTANCE;
            }
        }, ModBlocks.AURA_NODE.get().asItem());        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return NodeJarItemRenderer.INSTANCE;
            }
        }, ModBlocks.NODE_JAR.get().asItem());

        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return HungryChestItemRenderer.get();
            }
        }, ModBlocks.HUNGRY_CHEST.get().asItem());
        event.registerItem(new net.neoforged.neoforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return TravelingTrunkItemRenderer.get();
            }
        }, ModItems.TRAVELING_TRUNK.get());
        event.registerFluidType(PurifyingFluidLook.INSTANCE,
                me.moonscenty.thaumicrekindled.registry.ModFluids.PURIFYING_TYPE.get());
        event.registerFluidType(LiquidDeathLook.INSTANCE, me.moonscenty.thaumicrekindled.registry.ModFluids.DEATH_TYPE.get());
        event.registerBlock(WardRipples.GLASS, ModBlocks.WARDED.get());
        event.registerBlock(WardRipples.GLASS, ModBlocks.WARDED_GLASS.get());
        event.registerBlock(PlainBreakParticles.INSTANCE,
                ModBlocks.CRUCIBLE.get(), ModBlocks.JAR.get(), ModBlocks.VOID_JAR.get(), ModBlocks.TUBE_FILTER.get());
        ModItems.CRIMSON.values().forEach(piece -> {
            switch (piece.get().kind()) {
                case ROBE -> event.registerItem(me.moonscenty.thaumicrekindled.client.armour.CultistArmourExtensions.ROBE,
                        piece.get());
                case PLATE -> event.registerItem(me.moonscenty.thaumicrekindled.client.armour.CultistArmourExtensions.PLATE,
                        piece.get());
                case PRAETOR -> event.registerItem(
                        me.moonscenty.thaumicrekindled.client.armour.CultistArmourExtensions.PRAETOR, piece.get());
                default -> {
                }
            }
        });
        ModItems.ROBES.values().forEach(robe -> event.registerItem(
                robe.get().drab() ? RobeExtensions.VOID : RobeExtensions.CLOTH, robe.get()));
        ModItems.FORTRESS.values().forEach(piece -> event.registerItem(FortressExtensions.INSTANCE, piece.get()));
    }

    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        // legacy particles draw straight off their sheets, so there are no sprites to register
        event.registerSpecial(ModParticles.SPARKLE.get(), new SparkleParticle.Maker());
        event.registerSpecial(ModParticles.ESSENCE.get(), new EssenceParticle.Maker());
    }

    @SubscribeEvent
    public static void registerDimensionEffects(net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent event) {
        event.register(me.moonscenty.thaumicrekindled.ThaumicRekindled.id("outer_lands"), new OuterLandsEffects());
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer player) {
                player.addLayer(new HarnessLayer(player));
                RobedCapeLayer.fit(player);
            }
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.RESEARCH_TABLE.get(), ResearchTableRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TABLE.get(), TableRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ELDRITCH_ALTAR.get(), EldritchCapRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MANA_POD.get(), ManaPodRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ELDRITCH_CAP.get(), EldritchCapRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ELDRITCH_OBELISK.get(), EldritchObeliskRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ELDRITCH_PORTAL.get(), EldritchPortalRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BANNER.get(), BannerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FLUX_SCRUBBER.get(), FluxScrubberRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ESSENTIA_RESERVOIR.get(), EssentiaReservoirRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CRYSTAL.get(), CrystalRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ADVANCED_ALCHEMICAL_FURNACE.get(),
                AdvancedAlchemicalFurnaceRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ELDRITCH_LOCK.get(), EldritchLockRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CRAB_SPAWNER.get(), CrabSpawnerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ELDRITCH_NOTHING.get(), EldritchNothingRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.HOLE.get(), HoleRenderer::new);
        event.registerEntityRenderer(ModEntities.ASPECT_ORB.get(), AspectOrbRenderer::new);
        // original RenderFollowingItem: a plain item, no rays
        event.registerEntityRenderer(ModEntities.FOLLOWING_ITEM.get(), SpecialItemRenderer.Plain::new);
        event.registerEntityRenderer(ModEntities.SPECIAL_ITEM.get(), SpecialItemRenderer::new);
        event.registerEntityRenderer(ModEntities.PERMANENT_ITEM.get(), SpecialItemRenderer::new);
        event.registerEntityRenderer(ModEntities.PRIMAL_ARROW.get(), PrimalArrowRenderer::new);
        event.registerEntityRenderer(ModEntities.ALUMENTUM.get(),
                net.minecraft.client.renderer.entity.NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.TAINT_BOTTLE.get(),
                net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.ELDRITCH_WARDEN.get(), EldritchWardenRenderer::new);
        event.registerEntityRenderer(ModEntities.ELDRITCH_GOLEM.get(), EldritchGolemRenderer::new);
        event.registerEntityRenderer(ModEntities.GOLEM.get(), GolemRenderer::new);
        event.registerEntityRenderer(ModEntities.GOLEM_DART.get(), GolemDartRenderer::new);
        event.registerEntityRenderer(ModEntities.TRAVELING_TRUNK.get(), TravelingTrunkRenderer::new);
        event.registerEntityRenderer(ModEntities.GOLEM_BOBBER.get(), GolemBobberRenderer::new);
        event.registerEntityRenderer(ModEntities.CULTIST_LEADER.get(), CultistLeaderRenderer::new);
        event.registerEntityRenderer(ModEntities.CULTIST_PORTAL.get(), CultistPortalRenderer::new);
        event.registerEntityRenderer(ModEntities.TAINTACLE_GIANT.get(), context -> new TaintacleRenderer<>(context,
                me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets.TAINTACLE_GIANT, 14, 1.0F, 1.33F));
        event.registerEntityRenderer(ModEntities.FIRE_BAT.get(), FireBatRenderer::new);
        event.registerEntityRenderer(ModEntities.CULTIST_KNIGHT.get(), CultistRenderer::new);
        event.registerEntityRenderer(ModEntities.CULTIST_CLERIC.get(), CultistRenderer::new);
        event.registerEntityRenderer(ModEntities.GOLEM_ORB.get(), GolemOrbRenderer::new);
        event.registerEntityRenderer(ModEntities.ELDRITCH_CRAB.get(), EldritchCrabRenderer::new);
        event.registerEntityRenderer(ModEntities.ELDRITCH_GUARDIAN.get(), EldritchGuardianRenderer::new);
        event.registerEntityRenderer(ModEntities.MIND_SPIDER.get(), MindSpiderRenderer::new);
        event.registerEntityRenderer(ModEntities.ELDRITCH_ORB.get(), EldritchOrbRenderer::new);
        event.registerEntityRenderer(ModEntities.INHABITED_ZOMBIE.get(), InhabitedZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.WISP.get(), WispRenderer::new);
        event.registerEntityRenderer(ModEntities.PECH.get(), PechRenderer::new);
        event.registerEntityRenderer(ModEntities.TAINT_CRAWLER.get(), TaintCrawlerRenderer::new);
        event.registerEntityRenderer(ModEntities.TAINTED_COW.get(), TaintedAnimalRenderers.Cow::new);
        event.registerEntityRenderer(ModEntities.TAINTED_PIG.get(), TaintedAnimalRenderers.Pig::new);
        event.registerEntityRenderer(ModEntities.TAINTED_CHICKEN.get(), TaintedAnimalRenderers.Chicken::new);
        event.registerEntityRenderer(ModEntities.TAINTED_SHEEP.get(), TaintedAnimalRenderers.Sheep::new);
        event.registerEntityRenderer(ModEntities.TAINTED_CREEPER.get(), TaintedAnimalRenderers.Creeper::new);
        event.registerEntityRenderer(ModEntities.TAINTED_VILLAGER.get(), TaintedAnimalRenderers.Villager::new);
        event.registerEntityRenderer(ModEntities.THAUMIC_SLIME.get(), TaintedAnimalRenderers.ThaumicSlime::new);
        event.registerEntityRenderer(ModEntities.TAINT_SWARM.get(), TaintSwarmRenderer::new);
        event.registerEntityRenderer(ModEntities.TAINT_SPORE.get(), TaintSporeRenderer::new);
        event.registerEntityRenderer(ModEntities.TAINT_SPORE_SWARMER.get(), TaintSporeSwarmerRenderer::new);
        event.registerEntityRenderer(ModEntities.TAINTACLE.get(), context -> new TaintacleRenderer<>(context,
                me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets.TAINTACLE, 10, 0.6F));
        event.registerEntityRenderer(ModEntities.TAINTACLE_TINY.get(), context -> new TaintacleRenderer<>(context,
                me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets.TAINTACLE_TINY, 6, 0.2F));
        event.registerEntityRenderer(ModEntities.ANGRY_ZOMBIE.get(), AngryZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.FURIOUS_ZOMBIE.get(), AngryZombieRenderer::new);
        event.registerEntityRenderer(ModEntities.PECH_BLAST.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.EMBER.get(), FocusBoltRenderers.EmberRenderer::new);
        event.registerEntityRenderer(ModEntities.FROST_SHARD.get(), FocusBoltRenderers.ShardRenderer::new);
        event.registerEntityRenderer(ModEntities.PRIMAL_ORB.get(), FocusBoltRenderers.PrimalRenderer::new);
        event.registerEntityRenderer(ModEntities.FIRE_ORB.get(), FocusBoltRenderers.FireballRenderer::new);
        event.registerEntityRenderer(ModEntities.SHOCK_ORB.get(), FocusBoltRenderers.ShockRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.NODE_STABILIZER.get(), NodeStabilizerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.NODE_TRANSDUCER.get(), NodeTransducerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.VIS_RELAY.get(), VisRelayRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WORKBENCH_CHARGER.get(), VisRelayRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ENERGIZED_NODE.get(), EnergizedNodeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.AURA_NODE.get(), AuraNodeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ARCANE_WORKBENCH.get(), ArcaneWorkbenchRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FOCAL_MANIPULATOR.get(), FocalManipulatorRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DECONSTRUCTION_TABLE.get(), DeconstructionTableRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CRUCIBLE.get(), CrucibleRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ALEMBIC.get(), AlembicRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ARCANE_PEDESTAL.get(), ArcanePedestalRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.RECHARGE_PEDESTAL.get(), RechargePedestalRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.INFUSION_MATRIX.get(), InfusionMatrixRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ARCANE_PILLAR.get(), ArcanePillarRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TUBE_VALVE.get(), ValveHandleRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TUBE.get(), OnewayMarkRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TUBE_BUFFER.get(), BufferMarkRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ARCANE_LAMP.get(), LampRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.GROWTH_LAMP.get(), LampRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.FERTILITY_LAMP.get(), LampRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BELLOWS.get(), BellowsRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CENTRIFUGE.get(), CentrifugeRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.MIRROR.get(), MirrorRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ARCANE_BORE.get(), ArcaneBoreRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ARCANE_BORE_BASE.get(), ArcaneBoreBaseRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.JAR.get(), JarRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.NODE_JAR.get(), NodeJarRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.BRAIN_JAR.get(), BrainJarRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ETHEREAL_BLOOM.get(), EtherealBloomRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.THAUMATORIUM.get(), ThaumatoriumRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CRYSTALLIZER.get(), CrystallizerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.HUNGRY_CHEST.get(), HungryChestRenderer::new);
    }
}
