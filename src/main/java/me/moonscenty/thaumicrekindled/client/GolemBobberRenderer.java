package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.entity.golem.GolemBobber;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Original RenderGolemBobber: the vanilla float, with a black line back to the golem's hand. */
public class GolemBobberRenderer extends EntityRenderer<GolemBobber> {
    private static final ResourceLocation HOOK = ResourceLocation.withDefaultNamespace("textures/entity/fishing_hook.png");

    public GolemBobberRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(GolemBobber bobber, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
            int light) {
        pose.pushPose();
        pose.scale(0.5F, 0.5F, 0.5F);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        PoseStack.Pose last = pose.last();
        VertexConsumer quad = buffers.getBuffer(RenderType.entityCutout(HOOK));
        corner(quad, last, light, 0, 0, 0, 1);
        corner(quad, last, light, 1, 0, 1, 1);
        corner(quad, last, light, 1, 1, 1, 0);
        corner(quad, last, light, 0, 1, 0, 0);
        pose.popPose();
        Golem fisher = bobber.fisher();
        if (fisher != null) {
            float body = Mth.lerp(partial, fisher.yBodyRotO, fisher.yBodyRot) * Mth.DEG_TO_RAD;
            double sin = Mth.sin(body);
            double cos = Mth.cos(body);
            double handX = Mth.lerp(partial, fisher.xo, fisher.getX()) - cos * 0.25 - sin * 0.7;
            double handY = Mth.lerp(partial, fisher.yo, fisher.getY()) + fisher.getEyeHeight() - 0.4;
            double handZ = Mth.lerp(partial, fisher.zo, fisher.getZ()) - sin * 0.25 + cos * 0.7;
            float dx = (float) (handX - Mth.lerp(partial, bobber.xo, bobber.getX()));
            float dy = (float) (handY - (Mth.lerp(partial, bobber.yo, bobber.getY()) + 0.25));
            float dz = (float) (handZ - Mth.lerp(partial, bobber.zo, bobber.getZ()));
            VertexConsumer line = buffers.getBuffer(RenderType.lineStrip());
            PoseStack.Pose at = pose.last();
            for (int step = 0; step <= 16; step++) {
                float here = step / 16.0F;
                float there = (step + 1) / 16.0F;
                float x = dx * here;
                float y = dy * (here * here + here) * 0.5F + 0.25F;
                float z = dz * here;
                float nx = dx * there - x;
                float ny = dy * (there * there + there) * 0.5F + 0.25F - y;
                float nz = dz * there - z;
                float length = Mth.sqrt(nx * nx + ny * ny + nz * nz);
                line.addVertex(at, x, y, z).setColor(0xFF000000).setNormal(at, nx / length, ny / length, nz / length);
            }
        }
        super.render(bobber, yaw, partial, pose, buffers, light);
    }

    private static void corner(VertexConsumer buffer, PoseStack.Pose pose, int light, float x, int y, int u, int v) {
        buffer.addVertex(pose, x - 0.5F, y - 0.5F, 0.0F).setColor(-1).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(GolemBobber bobber) {
        return HOOK;
    }
}
