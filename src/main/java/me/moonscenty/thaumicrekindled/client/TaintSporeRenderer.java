package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.TaintSpore;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// original RenderTaintSpore: drawn at full light, swelling towards its size
public class TaintSporeRenderer extends MobRenderer<TaintSpore, TaintSporeModel<TaintSpore>> {
    public static final ResourceLocation SKIN = ThaumicRekindled.id("textures/entity/taint_spore.png");

    public TaintSporeRenderer(EntityRendererProvider.Context context) {
        super(context, new TaintSporeModel<>(false), 0.25F);
    }

    @Override
    protected void scale(TaintSpore spore, PoseStack pose, float partial) {
        float size = spore.displaySize;
        if (spore.displaySize < spore.sporeSize()) {
            size += 0.02F * partial;
        }
        float scale = -0.12F * size;
        float pulse = 0.025F * Mth.sin(spore.tickCount * 0.075F);
        pose.scale(scale - pulse, scale + pulse, scale - pulse);
    }

    @Override
    protected float getFlipDegrees(TaintSpore spore) {
        return 0.0F;
    }

    @Override
    protected int getBlockLightLevel(TaintSpore spore, BlockPos pos) {
        return 15;
    }

    @Override
    protected int getSkyLightLevel(TaintSpore spore, BlockPos pos) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(TaintSpore spore) {
        return SKIN;
    }
}
