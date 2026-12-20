package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.entity.PrimalArrow;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// original RenderPrimalArrow: an added-light shaft that fades out over 100 ticks in the ground,
// and a wisp of the shard's colour on top
public class PrimalArrowRenderer extends EntityRenderer<PrimalArrow> {
    private static final ResourceLocation ARROW =
            ResourceLocation.withDefaultNamespace("textures/entity/projectiles/arrow.png");
    private static final ResourceLocation WISP = ThaumicRekindled.id("textures/entity/wisp.png");
    // original BlockCustomOreItem.colors, the six primal shards
    private static final int[] PRIMALS = {0xFFFF7E, 0xFF3C01, 0x0090FF, 0x00A000, 0xEECCFF, 0x555577};
    private static final int FULL_BRIGHT = 0xF000F0;

    public PrimalArrowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(PrimalArrow arrow, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
            int light) {
        float alpha = Mth.clamp((100.0F - arrow.groundTime()) / 100.0F, 0.0F, 1.0F);
        int shade = Math.round(alpha * 255.0F) << 24 | 0xFFFFFF;

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partial, arrow.yRotO, arrow.getYRot()) - 90.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partial, arrow.xRotO, arrow.getXRot())));
        float shake = arrow.shakeTime - partial;
        if (shake > 0.0F) {
            pose.mulPose(Axis.ZP.rotationDegrees(-Mth.sin(shake * 3.0F) * shake));
        }
        pose.mulPose(Axis.XP.rotationDegrees(45.0F));
        pose.scale(0.05625F, 0.05625F, 0.05625F);
        pose.translate(-4.0F, 0.0F, 0.0F);
        VertexConsumer shaft = buffers.getBuffer(LegacyRenderTypes.glowBothSides(ARROW));
        vertex(pose, shaft, -7, -2, -2, 0.0F, 0.15625F, -1, 0, shade, light);
        vertex(pose, shaft, -7, -2, 2, 0.15625F, 0.15625F, -1, 0, shade, light);
        vertex(pose, shaft, -7, 2, 2, 0.15625F, 0.3125F, -1, 0, shade, light);
        vertex(pose, shaft, -7, 2, -2, 0.0F, 0.3125F, -1, 0, shade, light);
        vertex(pose, shaft, -7, 2, -2, 0.0F, 0.15625F, 1, 0, shade, light);
        vertex(pose, shaft, -7, 2, 2, 0.15625F, 0.15625F, 1, 0, shade, light);
        vertex(pose, shaft, -7, -2, 2, 0.15625F, 0.3125F, 1, 0, shade, light);
        vertex(pose, shaft, -7, -2, -2, 0.0F, 0.3125F, 1, 0, shade, light);
        for (int i = 0; i < 4; i++) {
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            vertex(pose, shaft, -8, -2, 0, 0.0F, 0.0F, 0, 1, shade, light);
            vertex(pose, shaft, 8, -2, 0, 0.5F, 0.0F, 0, 1, shade, light);
            vertex(pose, shaft, 8, 2, 0, 0.5F, 0.15625F, 0, 1, shade, light);
            vertex(pose, shaft, -8, 2, 0, 0.0F, 0.15625F, 0, 1, shade, light);
        }
        pose.popPose();

        int kind = arrow.kind().ordinal();
        int colour = Math.round(alpha * 255.0F) << 24 | PRIMALS[kind];
        int frame = arrow.tickCount % 16;
        float u0 = (frame % 4) / 4.0F;
        float u1 = u0 + 0.2475F;
        float v0 = (frame / 4) / 4.0F;
        float v1 = v0 + 0.2475F;
        pose.pushPose();
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        // original: entropy's wisp is laid over rather than added
        VertexConsumer wisp = buffers.getBuffer(kind < 5 ? LegacyRenderTypes.glowBothSides(WISP)
                : LegacyRenderTypes.flatBothSides(WISP));
        float half = 0.5F;
        var last = pose.last();
        wisp.addVertex(last, -half, -half, 0.0F).setColor(colour).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT).setNormal(last, 0.0F, 1.0F, 0.0F);
        wisp.addVertex(last, -half, half, 0.0F).setColor(colour).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT).setNormal(last, 0.0F, 1.0F, 0.0F);
        wisp.addVertex(last, half, half, 0.0F).setColor(colour).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT).setNormal(last, 0.0F, 1.0F, 0.0F);
        wisp.addVertex(last, half, -half, 0.0F).setColor(colour).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(FULL_BRIGHT).setNormal(last, 0.0F, 1.0F, 0.0F);
        pose.popPose();
        super.render(arrow, yaw, partial, pose, buffers, light);
    }

    private static void vertex(PoseStack pose, VertexConsumer buffer, int x, int y, int z, float u, float v,
            int normalX, int normalY, int colour, int light) {
        var last = pose.last();
        buffer.addVertex(last, x, y, z).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(last, normalX, normalY, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(PrimalArrow arrow) {
        return ARROW;
    }
}
