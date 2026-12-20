package me.moonscenty.thaumicrekindled.registry;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModFluids {
    public static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, ThaumicRekindled.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, ThaumicRekindled.MODID);

    public static final DeferredHolder<FluidType, FluidType> PURIFYING_TYPE = TYPES.register("purifying_fluid",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("block.thaumicrekindled.purifying_fluid")
                    .lightLevel(5)
                    .rarity(Rarity.RARE)
                    .canExtinguish(true)
                    .supportsBoating(true)
                    .canHydrate(true)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                    .sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH)));

    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> PURIFYING =
            FLUIDS.register("purifying_fluid", () -> new BaseFlowingFluid.Source(purifying()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_PURIFYING =
            FLUIDS.register("flowing_purifying_fluid", () -> new BaseFlowingFluid.Flowing(purifying()));

    public static final DeferredHolder<FluidType, FluidType> DEATH_TYPE = TYPES.register("liquid_death",
            () -> new FluidType(FluidType.Properties.create()
                    // original FLUIDDEATH on Material.water: swum in, drowned in, puts out fire
                    .descriptionId("block.thaumicrekindled.liquid_death")
                    .lightLevel(8)
                    .viscosity(1500)
                    .rarity(Rarity.RARE)
                    .canExtinguish(true)
                    .fallDistanceModifier(0.0F)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> DEATH =
            FLUIDS.register("liquid_death",
                    () -> new me.moonscenty.thaumicrekindled.block.eldritch.LiquidDeathFluid.Source(death()));
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_DEATH =
            FLUIDS.register("flowing_liquid_death",
                    () -> new me.moonscenty.thaumicrekindled.block.eldritch.LiquidDeathFluid.Flowing(death()));

    private static BaseFlowingFluid.Properties death() {
        return new BaseFlowingFluid.Properties(DEATH_TYPE, DEATH, FLOWING_DEATH)
                .block(ModBlocks.LIQUID_DEATH)
                .bucket(ModItems.LIQUID_DEATH_BUCKET)
                .slopeFindDistance(2)
                .levelDecreasePerBlock(2)
                .tickRate(20);
    }

    private static BaseFlowingFluid.Properties purifying() {
        return new BaseFlowingFluid.Properties(PURIFYING_TYPE, PURIFYING, FLOWING_PURIFYING)
                .block(ModBlocks.PURIFYING_FLUID)
                .bucket(ModItems.PURIFYING_FLUID_BUCKET);
    }

    private ModFluids() {
    }
}
