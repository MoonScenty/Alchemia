package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.JarBlock;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.joml.Matrix4f;

// original TileJarRenderer: liquid rising with the amount, and a label with the aspect drawn on it
public class JarRenderer implements BlockEntityRenderer<JarBlockEntity> {
    // original drawTag(x, y, aspect): a label's aspect in dark ink
    static final int INK = 0xCC1A1A1A;
    private static final ResourceLocation LABEL = ThaumicRekindled.id("textures/entity/label.png");
    private static final ResourceLocation LIQUID = ThaumicRekindled.id("block/legacy/animatedglow");
    private static final float BOTTOM = 0.0625F;
    private static final float DEEPEST = 0.625F;
    private static final int BRIGHTEST_AT_LEAST = 12;

    public JarRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(JarBlockEntity jar, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
            int overlay) {
        if (jar.amount() > 0) {
            liquid(jar, pose, buffers, light, overlay);
        }
        jar.label().ifPresent(aspect -> label(jar, aspect.value(), pose, buffers, light, overlay));
    }

    private static void liquid(JarBlockEntity jar, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(LIQUID);
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));
        int lit = LightTexture.pack(Math.max(BRIGHTEST_AT_LEAST, LightTexture.block(light)), LightTexture.sky(light));
        float top = BOTTOM + (float) jar.amount() / JarBlockEntity.CAPACITY * DEEPEST;
        int tint = jar.colour();
        Matrix4f at = pose.last().pose();
        float lo = 0.25F;
        float hi = 0.75F;
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        float vTop = sprite.getV(1.0F - (top - BOTTOM));
        // up, down, then the four sides
        face(buffer, pose, at, tint, lit, overlay, 0, 1, 0, u0, v0, u1, v1,
                lo, top, hi, hi, top, hi, hi, top, lo, lo, top, lo);
        face(buffer, pose, at, tint, lit, overlay, 0, -1, 0, u0, v0, u1, v1,
                lo, BOTTOM, lo, hi, BOTTOM, lo, hi, BOTTOM, hi, lo, BOTTOM, hi);
        face(buffer, pose, at, tint, lit, overlay, 0, 0, -1, u0, vTop, u1, v1,
                hi, top, lo, hi, BOTTOM, lo, lo, BOTTOM, lo, lo, top, lo);
        face(buffer, pose, at, tint, lit, overlay, 0, 0, 1, u0, vTop, u1, v1,
                lo, top, hi, lo, BOTTOM, hi, hi, BOTTOM, hi, hi, top, hi);
        face(buffer, pose, at, tint, lit, overlay, -1, 0, 0, u0, vTop, u1, v1,
                lo, top, lo, lo, BOTTOM, lo, lo, BOTTOM, hi, lo, top, hi);
        face(buffer, pose, at, tint, lit, overlay, 1, 0, 0, u0, vTop, u1, v1,
                hi, top, hi, hi, BOTTOM, hi, hi, BOTTOM, lo, hi, top, lo);
    }

    private static void face(VertexConsumer buffer, PoseStack pose, Matrix4f at, int tint, int light, int overlay,
            float nx, float ny, float nz, float u0, float v0, float u1, float v1, float... corners) {
        float[][] uv = {{u0, v0}, {u0, v1}, {u1, v1}, {u1, v0}};
        for (int corner = 0; corner < 4; corner++) {
            buffer.addVertex(at, corners[corner * 3], corners[corner * 3 + 1], corners[corner * 3 + 2])
                    .setColor(tint >> 16 & 0xFF, tint >> 8 & 0xFF, tint & 0xFF, 255)
                    .setUv(uv[corner][0], uv[corner][1]).setOverlay(overlay).setLight(light)
                    .setNormal(pose.last(), nx, ny, nz);
        }
    }

    private static void label(JarBlockEntity jar, Aspect aspect, PoseStack pose, MultiBufferSource buffers, int light,
            int overlay) {
        Direction facing = jar.getBlockState().getValue(JarBlock.FACING);
        // original "crooked" labels: a tilt of up to two degrees either way
        float tilt = me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.CROOKED.get()
                ? (aspect.id().getPath().hashCode() + jar.getBlockPos().getX() + facing.get3DDataValue()) % 4 - 2 : 0;
        pose.pushPose();
        pose.translate(0.5F, 0.41F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - facing.toYRot()));
        pose.mulPose(Axis.ZP.rotationDegrees(tilt));
        quad(buffers.getBuffer(RenderType.entityCutoutNoCull(LABEL)), pose, -0.315F, 0.25F, 0xFFFFFFFF, light, overlay);
        quad(buffers.getBuffer(RenderType.entityTranslucent(aspect.icon())), pose, -0.316F, 0.168F, INK, light,
                overlay);
        pose.popPose();
    }

    private static void quad(VertexConsumer buffer, PoseStack pose, float z, float half, int tint, int light,
            int overlay) {
        corner(buffer, pose, -half, -half, z, 1.0F, 1.0F, tint, light, overlay);
        corner(buffer, pose, -half, half, z, 1.0F, 0.0F, tint, light, overlay);
        corner(buffer, pose, half, half, z, 0.0F, 0.0F, tint, light, overlay);
        corner(buffer, pose, half, -half, z, 0.0F, 1.0F, tint, light, overlay);
    }

    private static void corner(VertexConsumer buffer, PoseStack pose, float x, float y, float z, float u, float v,
            int tint, int light, int overlay) {
        buffer.addVertex(pose.last().pose(), x, y, z).setColor(tint)
                .setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose.last(), 0.0F, 0.0F, -1.0F);
    }
}
