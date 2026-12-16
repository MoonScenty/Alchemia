package me.moonscenty.alchemia;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import me.moonscenty.alchemia.player.ModAttachments;
import me.moonscenty.alchemia.player.effect.ModEffects;
import me.moonscenty.alchemia.registry.ModArmorMaterials;
import me.moonscenty.alchemia.registry.ModAspects;
import me.moonscenty.alchemia.registry.ModBlockEntities;
import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.ModCreativeTabs;
import me.moonscenty.alchemia.registry.ModDataComponents;
import me.moonscenty.alchemia.registry.ModEntities;
import me.moonscenty.alchemia.registry.ModFeatures;
import me.moonscenty.alchemia.registry.ModFluids;
import me.moonscenty.alchemia.registry.ModItems;
import me.moonscenty.alchemia.crafting.ModRecipes;
import me.moonscenty.alchemia.registry.ModMenus;
import me.moonscenty.alchemia.registry.ModParticles;
import me.moonscenty.alchemia.registry.ModSounds;
import me.moonscenty.alchemia.registry.ModWandParts;
import me.moonscenty.alchemia.registry.WoodSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(Alchemia.MODID)
public class Alchemia {
    public static final String MODID = "alchemia";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Alchemia(IEventBus modEventBus, ModContainer modContainer) {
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
        me.moonscenty.alchemia.village.ModProfessions.PROFESSIONS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModEntities::attributes);
        modEventBus.addListener(ModEntities::spawnPlacements);

        modContainer.registerConfig(ModConfig.Type.STARTUP, AlchemiaConfig.STARTUP_SPEC);
        modContainer.registerConfig(ModConfig.Type.COMMON, AlchemiaConfig.COMMON_SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, AlchemiaConfig.SERVER_SPEC);
        modContainer.registerConfig(ModConfig.Type.CLIENT, AlchemiaConfig.CLIENT_SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            net.minecraft.world.level.block.DispenserBlock.registerProjectileBehavior(
                    me.moonscenty.alchemia.registry.ModItems.ALUMENTUM.get());
            int forest = AlchemiaConfig.MAGICAL_FOREST_WEIGHT.get();
            if (forest > 0) {
                terrablender.api.Regions.register(new me.moonscenty.alchemia.worldgen.MagicalForestRegion(forest));
            }
            int taint = AlchemiaConfig.TAINTED_LAND_WEIGHT.get();
            if (taint > 0) {
                terrablender.api.Regions.register(new me.moonscenty.alchemia.worldgen.TaintedLandRegion(taint));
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
            for (var type : java.util.List.of(me.moonscenty.alchemia.registry.ModFluids.PURIFYING_TYPE.get(),
                    me.moonscenty.alchemia.registry.ModFluids.DEATH_TYPE.get())) {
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
