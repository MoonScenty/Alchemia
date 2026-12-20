package me.moonscenty.thaumicrekindled;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.effect.ModEffects;
import me.moonscenty.thaumicrekindled.registry.ModArmorMaterials;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModCreativeTabs;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import me.moonscenty.thaumicrekindled.registry.ModFluids;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.crafting.ModRecipes;
import me.moonscenty.thaumicrekindled.registry.ModMenus;
import me.moonscenty.thaumicrekindled.registry.ModParticles;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import me.moonscenty.thaumicrekindled.registry.WoodSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(ThaumicRekindled.MODID)
public class ThaumicRekindled {
    public static final String MODID = "thaumicrekindled";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ThaumicRekindled(IEventBus modEventBus, ModContainer modContainer) {
        ModFluids.TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModDataComponents.COMPONENTS.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);
        ModRecipes.TYPES.register(modEventBus);
        ModRecipes.SERIALIZERS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);
        ModFeatures.CHUNK_GENERATORS.register(modEventBus);
        ModFeatures.TRUNK_PLACERS.register(modEventBus);
        ModFeatures.FOLIAGE_PLACERS.register(modEventBus);
        ModFeatures.TREE_DECORATORS.register(modEventBus);
        ModFeatures.PLACEMENTS.register(modEventBus);
        ModFeatures.BIOME_MODIFIERS.register(modEventBus);
        ModAspects.ASPECTS.register(modEventBus);
        ModArmorMaterials.MATERIALS.register(modEventBus);
        ModParticles.PARTICLES.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        ModWandParts.ROD_ENTRIES.register(modEventBus);
        ModWandParts.CAP_ENTRIES.register(modEventBus);
        ModAttachments.ATTACHMENTS.register(modEventBus);
        ModEffects.EFFECTS.register(modEventBus);
        ConfigCondition.CODECS.register(modEventBus);
        me.moonscenty.thaumicrekindled.village.ModProfessions.PROFESSIONS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModEntities::attributes);
        modEventBus.addListener(ModEntities::spawnPlacements);

        modContainer.registerConfig(ModConfig.Type.STARTUP, ThaumicRekindledConfig.STARTUP_SPEC);
        modContainer.registerConfig(ModConfig.Type.COMMON, ThaumicRekindledConfig.COMMON_SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, ThaumicRekindledConfig.SERVER_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, ThaumicRekindledConfig.CLIENT_SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            net.minecraft.world.level.block.DispenserBlock.registerProjectileBehavior(
                    me.moonscenty.thaumicrekindled.registry.ModItems.ALUMENTUM.get());
            int forest = ThaumicRekindledConfig.MAGICAL_FOREST_WEIGHT.get();
            if (forest > 0) {
                terrablender.api.Regions.register(new me.moonscenty.thaumicrekindled.worldgen.MagicalForestRegion(forest));
            }
            int taint = ThaumicRekindledConfig.TAINTED_LAND_WEIGHT.get();
            if (taint > 0) {
                terrablender.api.Regions.register(new me.moonscenty.thaumicrekindled.worldgen.TaintedLandRegion(taint));
            }
            FireBlock fire = (FireBlock) Blocks.FIRE;
            // original: stairs and slabs never burn; every BlockCustomPlant spreads 60, burns 100
            for (WoodSet wood : ModBlocks.WOODS) {
                fire.setFlammable(wood.log().get(), 5, 5);
                fire.setFlammable(wood.planks().get(), 5, 20);
                fire.setFlammable(wood.leaves().get(), 30, 60);
                fire.setFlammable(wood.sapling().get(), 60, 100);
            }
            for (var plant : java.util.List.of(ModBlocks.SHIMMERLEAF, ModBlocks.CINDERPEARL, ModBlocks.VISHROOM,
                    ModBlocks.ETHEREAL_BLOOM)) {
                fire.setFlammable(plant.get(), 60, 100);
            }
            // original BlockMagicalLog: every meta burns, the knot and its node with it
            fire.setFlammable(ModBlocks.SILVERWOOD_KNOT.get(), 5, 5);
            // original FLUIDPURE and FLUIDDEATH are water to lava: obsidian from a source, cobblestone otherwise
            for (var type : java.util.List.of(me.moonscenty.thaumicrekindled.registry.ModFluids.PURIFYING_TYPE.get(),
                    me.moonscenty.thaumicrekindled.registry.ModFluids.DEATH_TYPE.get())) {
                net.neoforged.neoforge.fluids.FluidInteractionRegistry.addInteraction(
                        net.neoforged.neoforge.common.NeoForgeMod.LAVA_TYPE.value(),
                        new net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation(type,
                                lava -> lava.isSource() ? Blocks.OBSIDIAN.defaultBlockState()
                                        : Blocks.COBBLESTONE.defaultBlockState()));
            }
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
