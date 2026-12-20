package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.entity.TaintSporeSwarmer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

// original RenderTaintSporeSwarmer
public class TaintSporeSwarmerRenderer extends MobRenderer<TaintSporeSwarmer, TaintSporeModel<TaintSporeSwarmer>> {
    public TaintSporeSwarmerRenderer(EntityRendererProvider.Context context) {
        super(context, new TaintSporeModel<>(true), 0.25F);
    }

    @Override
    protected float getFlipDegrees(TaintSporeSwarmer swarmer) {
        return 0.0F;
    }

    @Override
    public ResourceLocation getTextureLocation(TaintSporeSwarmer swarmer) {
        return TaintSporeRenderer.SKIN;
    }
}
