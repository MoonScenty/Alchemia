package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// TC4 UtilsFX.drawFloatyLine; the pose stands at `to`
public final class FloatyLine {
    // original Config.golemLinkQuality
    private static final int QUALITY = 16;

    private FloatyLine() {
    }

    public static void draw(PoseStack pose, MultiBufferSource buffers, Vec3 from, Vec3 to, int colour,
            ResourceLocation texture, float speed, float distance, float width) {
        draw(pose, buffers, from, to, colour, texture, speed, distance, width, -1.0F);
    }

    // opacity below zero fades the line out towards its ends
    public static void draw(PoseStack pose, MultiBufferSource buffers, Vec3 from, Vec3 to, int colour,
            ResourceLocation texture, float speed, float distance, float width, float opacity) {
        float time = System.nanoTime() / 30000000L;
        int red = (colour >> 16) & 0xFF;
        int green = (colour >> 8) & 0xFF;
        int blue = colour & 0xFF;
        double cx = from.x - to.x;
        double cy = from.y - to.y;
        double cz = from.z - to.z;
        float dist = (float) Math.sqrt(cx * cx + cy * cy + cz * cz);
        float length = Math.round(dist) * (QUALITY / 2.0F);
        if (length <= 0.0F) {
            return;
        }
        VertexConsumer buffer = buffers.getBuffer(LegacyRenderTypes.glowBothSides(texture));
        Matrix4f matrix = pose.last().pose();
        for (int pass = 0; pass < 2; pass++) {
            float[] last = null;
            for (int i = 0; i <= length * distance; i++) {
                float share = i / length;
                float fade = 1.0F - Math.abs(i - length / 2.0F) / (length / 2.0F);
                double along = dist * (1.0F - share) * QUALITY / 2.0F - time % 32767.0F / 5.0F;
                double dx = cx + Mth.sin((float) ((from.z % 16.0 + along) / 4.0)) * 0.5F * fade;
                double dy = cy + Mth.sin((float) ((from.x % 16.0 + along) / 3.0)) * 0.5F * fade;
                double dz = cz + Mth.sin((float) ((from.y % 16.0 + along) / 2.0)) * 0.5F * fade;
                float u = (1.0F - share) * dist - time * speed;
                float[] here = {(float) (dx * share), (float) (dy * share), (float) (dz * share), u,
                    opacity < 0.0F ? fade : opacity};
                if (last != null) {
                    side(buffer, matrix, last, here, pass == 0, width, red, green, blue);
                }
                last = here;
            }
        }
    }

    private static void side(VertexConsumer buffer, Matrix4f matrix, float[] a, float[] b, boolean upright,
            float width, int red, int green, int blue) {
        float wx = upright ? 0.0F : width;
        float wy = upright ? width : 0.0F;
        corner(buffer, matrix, a[0] - wx, a[1] - wy, a[2], a[3], 1.0F, a[4], red, green, blue);
        corner(buffer, matrix, a[0] + wx, a[1] + wy, a[2], a[3], 0.0F, a[4], red, green, blue);
        corner(buffer, matrix, b[0] + wx, b[1] + wy, b[2], b[3], 0.0F, b[4], red, green, blue);
        corner(buffer, matrix, b[0] - wx, b[1] - wy, b[2], b[3], 1.0F, b[4], red, green, blue);
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, float x, float y, float z, float u, float v,
            float alpha, int red, int green, int blue) {
        buffer.addVertex(matrix, x, y, z).setColor(red, green, blue, (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 255))
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 1.0F, 0.0F);
    }
}
