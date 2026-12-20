package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aura.visnet.EnergizedNodeBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

// TC4 TileNodeEnergizedRenderer: the node, always shown, inside a crackling ring
public class EnergizedNodeRenderer implements BlockEntityRenderer<EnergizedNodeBlockEntity> {
    private static final ResourceLocation RING = ThaumicRekindled.id("textures/misc/energized_ring.png");
    // the strip is sixteen frames wide
    private static final int FRAMES = 16;

    public EnergizedNodeRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EnergizedNodeBlockEntity node, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        Minecraft client = Minecraft.getInstance();
        Entity viewer = client.getCameraEntity();
        if (viewer == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        AuraNodeRenderer.renderNode(pose, buffers, viewer, 64.0, true, false, 1.0F, node.getBlockPos(),
                node.auraBase().asMap(), node.type(), node.modifier());
        int frame = (int) ((System.nanoTime() / 40000000L + node.getBlockPos().getX()) % FRAMES);
        float u0 = frame / (float) FRAMES;
        float u1 = (frame + 1) / (float) FRAMES;
        float scale = 0.33F;
        int alpha = (int) (0.9F * 255);
        pose.mulPose(client.getEntityRenderDispatcher().cameraOrientation());
        VertexConsumer buffer = buffers.getBuffer(LegacyRenderTypes.glowBothSides(RING));
        Matrix4f matrix = pose.last().pose();
        vertex(buffer, pose, matrix, -scale, -scale, u0, 1.0F, alpha);
        vertex(buffer, pose, matrix, scale, -scale, u1, 1.0F, alpha);
        vertex(buffer, pose, matrix, scale, scale, u1, 0.0F, alpha);
        vertex(buffer, pose, matrix, -scale, scale, u0, 0.0F, alpha);
        pose.popPose();
    }

    private static void vertex(VertexConsumer buffer, PoseStack pose, Matrix4f matrix, float x, float y, float u,
            float v, int alpha) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(255, 255, 255, alpha).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose.last(), 0.0F, 0.0F, 1.0F);
    }

    @Override
    public boolean shouldRenderOffScreen(EnergizedNodeBlockEntity node) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(EnergizedNodeBlockEntity node) {
        return new AABB(node.getBlockPos()).inflate(1.0);
    }
}
