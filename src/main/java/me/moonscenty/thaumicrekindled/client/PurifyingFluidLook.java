package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

// original BlockFluidPure: fluidpure for still and flowing, untinted
public final class PurifyingFluidLook implements IClientFluidTypeExtensions {
    public static final PurifyingFluidLook INSTANCE = new PurifyingFluidLook();

    private static final ResourceLocation FLUID = ThaumicRekindled.id("block/legacy/purifying_fluid");

    private PurifyingFluidLook() {
    }

    @Override
    public ResourceLocation getStillTexture() {
        return FLUID;
    }

    @Override
    public ResourceLocation getFlowingTexture() {
        return FLUID;
    }
}
