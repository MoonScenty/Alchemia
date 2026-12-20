package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.entity.golem.GolemDart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Original RenderDart: the vanilla arrow, smaller, thinner and tinted grey-blue. */
public class GolemDartRenderer extends EntityRenderer<GolemDart> {
    private static final ResourceLocation ARROW = ResourceLocation.withDefaultNamespace("textures/entity/projectiles/arrow.png");
    private static final float SIZE = 0.025625F;
    private static final int TINT = 0xFF7F7F99;

    public GolemDartRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(GolemDart dart, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
            int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partial, dart.yRotO, dart.getYRot()) - 90.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partial, dart.xRotO, dart.getXRot())));
        float shake = dart.shakeTime - partial;
        if (shake > 0.0F) {
            pose.mulPose(Axis.ZP.rotationDegrees(-Mth.sin(shake * 3.0F) * shake));
        }
        pose.mulPose(Axis.XP.rotationDegrees(45.0F));
        pose.scale(SIZE * 0.75F, SIZE, SIZE);
        pose.translate(-4.0F, 0.0F, 0.0F);
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutout(ARROW));
        PoseStack.Pose last = pose.last();
        vertex(last, buffer, -7, -2, -2, 0.0F, 0.15625F, -1, 0, 0, light);
        vertex(last, buffer, -7, -2, 2, 0.15625F, 0.15625F, -1, 0, 0, light);
        vertex(last, buffer, -7, 2, 2, 0.15625F, 0.3125F, -1, 0, 0, light);
        vertex(last, buffer, -7, 2, -2, 0.0F, 0.3125F, -1, 0, 0, light);
        vertex(last, buffer, -7, 2, -2, 0.0F, 0.15625F, 1, 0, 0, light);
        vertex(last, buffer, -7, 2, 2, 0.15625F, 0.15625F, 1, 0, 0, light);
        vertex(last, buffer, -7, -2, 2, 0.15625F, 0.3125F, 1, 0, 0, light);
        vertex(last, buffer, -7, -2, -2, 0.0F, 0.3125F, 1, 0, 0, light);
        for (int side = 0; side < 4; side++) {
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            vertex(last, buffer, -8, -2, 0, 0.0F, 0.0F, 0, 1, 0, light);
            vertex(last, buffer, 8, -2, 0, 0.5F, 0.0F, 0, 1, 0, light);
            vertex(last, buffer, 8, 2, 0, 0.5F, 0.15625F, 0, 1, 0, light);
            vertex(last, buffer, -8, 2, 0, 0.0F, 0.15625F, 0, 1, 0, light);
        }
        pose.popPose();
        super.render(dart, yaw, partial, pose, buffers, light);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, int x, int y, int z, float u, float v,
            int nx, int ny, int nz, int light) {
        buffer.addVertex(pose, x, y, z).setColor(TINT).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, nx, nz, ny);
    }

    @Override
    public ResourceLocation getTextureLocation(GolemDart dart) {
        return ARROW;
    }
}
