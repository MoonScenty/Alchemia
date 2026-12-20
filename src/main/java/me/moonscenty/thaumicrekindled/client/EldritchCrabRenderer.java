package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.EldritchCrab;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;

public class EldritchCrabRenderer extends MobRenderer<EldritchCrab, EldritchCrabModel> {
    private static final ResourceLocation SKIN = ThaumicRekindled.id("textures/entity/eldritch_crab.png");
    private static final ResourceLocation OVERLAY = ThaumicRekindled.id("textures/entity/eldritch_crab_overlay.png");
    // original RenderEldritchCrab: the second pass is lit at 200
    private static final int OVERLAY_LIGHT = 200;

    public EldritchCrabRenderer(EntityRendererProvider.Context context) {
        super(context, new EldritchCrabModel(), 1.0F);
        addLayer(new Overlay(this));
    }

    @Override
    public ResourceLocation getTextureLocation(EldritchCrab crab) {
        return SKIN;
    }

    private static final class Overlay extends RenderLayer<EldritchCrab, EldritchCrabModel> {
        Overlay(RenderLayerParent<EldritchCrab, EldritchCrabModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, EldritchCrab crab,
                float limbSwing, float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(OVERLAY)),
                    OVERLAY_LIGHT, LivingEntityRenderer.getOverlayCoords(crab, 0.0F));
        }
    }
}
