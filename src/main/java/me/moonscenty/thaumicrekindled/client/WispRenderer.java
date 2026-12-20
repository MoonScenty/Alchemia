package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.entity.Wisp;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class WispRenderer extends EntityRenderer<Wisp> {
    private static final ResourceLocation WISP = ThaumicRekindled.id("textures/entity/wisp.png");
    private static final ResourceLocation SHEET = ThaumicRekindled.id("textures/misc/legacy_particles.png");
    private static final int FRAMES = 16;
    private static final int WISP_CELLS = 4;
    private static final int SPARKLE_ROW = 5;
    private static final int SHEET_CELLS = 16;
    private static final float MIDDLE = 0.45F;
    private static final float WISP_SIZE = 1.0F;
    private static final float SPARKLE_SIZE = 0.4F;
    private static final float SPARKLE_SWAY = 0.1F;

    public WispRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.0F;
    }

    @Override
    public void render(Wisp wisp, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (wisp.getHealth() <= 0.0F) {
            return;
        }
        int frame = wisp.tickCount % FRAMES;
        int colour = wisp.aspect() == null ? 0 : wisp.aspect().value().color();
        if (wisp.hurtTime > 0) {
            colour = 0xFF0000 | (int) (((colour >> 8) & 0xFF) * 255 / 300.0F) << 8
                    | (int) ((colour & 0xFF) * 255 / 300.0F);
        }
        pose.pushPose();
        pose.translate(0.0F, MIDDLE, 0.0F);
        pose.mulPose(entityRenderDispatcher.cameraOrientation());
        Matrix4f matrix = pose.last().pose();
        float column = (frame % WISP_CELLS) / (float) WISP_CELLS;
        float line = (frame / WISP_CELLS) / (float) WISP_CELLS;
        facing(buffers.getBuffer(LegacyRenderTypes.glow(WISP)), matrix, WISP_SIZE, column,
                column + 1.0F / WISP_CELLS, line, line + 1.0F / WISP_CELLS, colour);
        float row = SPARKLE_ROW / (float) SHEET_CELLS;
        float sparkle = SPARKLE_SIZE + Mth.sin((wisp.tickCount + partial) / 10.0F) * SPARKLE_SWAY;
        facing(buffers.getBuffer(LegacyRenderTypes.glow(SHEET)), matrix, sparkle, frame / (float) SHEET_CELLS,
                (frame + 1) / (float) SHEET_CELLS, row, row + 1.0F / SHEET_CELLS, 0xFFFFFF);
        pose.popPose();
        super.render(wisp, yaw, partial, pose, buffers, light);
    }

    private static void facing(VertexConsumer into, Matrix4f matrix, float size, float u0, float u1, float v0,
            float v1, int colour) {
        corner(into, matrix, -size, -size, u0, v1, colour);
        corner(into, matrix, size, -size, u1, v1, colour);
        corner(into, matrix, size, size, u1, v0, colour);
        corner(into, matrix, -size, size, u0, v0, colour);
    }

    private static void corner(VertexConsumer into, Matrix4f matrix, float x, float y, float u, float v, int colour) {
        into.addVertex(matrix, x, y, 0.0F).setColor(0xFF000000 | colour).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(Wisp wisp) {
        return WISP;
    }
}
