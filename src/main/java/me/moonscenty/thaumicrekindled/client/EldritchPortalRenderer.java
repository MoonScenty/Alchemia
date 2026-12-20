package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchPortalBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class EldritchPortalRenderer implements BlockEntityRenderer<EldritchPortalBlockEntity> {
    private static final ResourceLocation SHEET = ThaumicRekindled.id("textures/entity/eldritch_portal.png");
    private static final int FRAMES = 16;

    public EldritchPortalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EldritchPortalBlockEntity portal, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        if (!portal.isOpen()) {
            return;
        }
        int frame = (int) (System.nanoTime() / 50_000_000L % FRAMES);
        float u0 = frame / (float) FRAMES;
        float u1 = u0 + 1.0F / FRAMES;
        // original renderPortal: whole steps, opening to two by two
        int open5 = (int) Math.min(5.0F, portal.opened + partial);
        int open30 = (int) Math.min(30.0F, portal.opened + partial);
        float across = open5 / 5.0F;
        float up = open30 / 30.0F;
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(SHEET));
        Matrix4f matrix = pose.last().pose();
        corner(buffer, matrix, -across, -up, u1, 1.0F);
        corner(buffer, matrix, across, -up, u0, 1.0F);
        corner(buffer, matrix, across, up, u0, 0.0F);
        corner(buffer, matrix, -across, up, u1, 0.0F);
        pose.popPose();
    }

    // original setBrightness(220)
    private static final int LIT = 220;

    private static void corner(VertexConsumer buffer, Matrix4f matrix, float x, float y, float u, float v) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LIT).setNormal(0.0F, 0.0F, 1.0F);
    }
}
