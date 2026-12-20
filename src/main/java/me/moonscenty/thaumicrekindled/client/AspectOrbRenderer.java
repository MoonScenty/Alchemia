package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.entity.AspectOrb;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

// TC4 RenderAspectOrb
public class AspectOrbRenderer extends EntityRenderer<AspectOrb> {
    private static final ResourceLocation SHEET = ThaumicRekindled.id("textures/misc/legacy_particles.png");

    public AspectOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.1F;
        shadowStrength = 0.5F;
    }

    @Override
    public void render(AspectOrb orb, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        // original getBrightnessForRender: half of full block light on top of what is there
        light = Math.min(240, (light & 0xFFFF) + 120) | (light & 0xFFFF0000);
        Holder<Aspect> aspect = orb.aspect();
        int frame = (int) (System.nanoTime() / 25000000L % 16L);
        float u0 = frame / 16.0F;
        float u1 = (frame + 1) / 16.0F;
        pose.pushPose();
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        float scale = 0.1F + 0.3F * ((AspectOrb.LASTS - orb.age) / (float) AspectOrb.LASTS);
        pose.scale(scale, scale, scale);
        boolean flat = aspect != null && aspect.value().blending() == Aspect.Blending.FLAT;
        VertexConsumer buffer = buffers.getBuffer(flat ? LegacyRenderTypes.flatBothSides(SHEET)
                : LegacyRenderTypes.glowBothSides(SHEET));
        int colour = aspect == null ? 0xFFFFFF : aspect.value().color();
        Matrix4f matrix = pose.last().pose();
        corner(buffer, matrix, -0.5F, -0.25F, u0, 0.5625F, colour, light);
        corner(buffer, matrix, 0.5F, -0.25F, u1, 0.5625F, colour, light);
        corner(buffer, matrix, 0.5F, 0.75F, u1, 0.5F, colour, light);
        corner(buffer, matrix, -0.5F, 0.75F, u0, 0.5F, colour, light);
        pose.popPose();
        super.render(orb, yaw, partial, pose, buffers, light);
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, float x, float y, float u, float v, int colour,
            int light) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor((colour >> 16) & 0xFF, (colour >> 8) & 0xFF, colour & 0xFF, 128)
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0.0F, 1.0F, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(AspectOrb orb) {
        return SHEET;
    }
}
