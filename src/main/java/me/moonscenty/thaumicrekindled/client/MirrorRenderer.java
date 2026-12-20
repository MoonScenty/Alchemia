package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.MirrorBlock;
import me.moonscenty.thaumicrekindled.block.entity.MirrorBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

public class MirrorRenderer implements BlockEntityRenderer<MirrorBlockEntity> {
    private static final ResourceLocation FRAME = ThaumicRekindled.id("textures/block/legacy/mirrorframe.png");
    private static final ResourceLocation FRAME_ESSENTIA = ThaumicRekindled.id("textures/block/legacy/mirrorframe2.png");
    private static final ResourceLocation PANE = ThaumicRekindled.id("textures/block/legacy/mirrorpane.png");
    private static final ResourceLocation PANE_CLEAR = ThaumicRekindled.id("textures/block/legacy/mirrorpanetrans.png");
    private static final float INSET = 0.1875F;
    private static final int PIXELS = 16;

    public MirrorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(MirrorBlockEntity mirror, float partial, PoseStack pose, MultiBufferSource buffers, int light,
            int overlay) {
        Direction facing = mirror.getBlockState().getValue(MirrorBlock.FACING);
        var player = Minecraft.getInstance().player;
        // original isVisibleTo: in practice always, out to 400 blocks
        boolean open = mirror.linked() && player != null;
        // original: an unsettled pane shakes forward and back
        float shake = mirror.instability() > 0 && mirror.getLevel() != null
                ? mirror.getLevel().random.nextFloat() * (mirror.instability() / 10000.0F) : 0.0F;

        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(new org.joml.Quaternionf().rotationTo(0.0F, 1.0F, 0.0F, facing.getStepX(), facing.getStepY(),
                facing.getStepZ()));
        if (open) {
            quad(pose, buffers.getBuffer(LegacyRenderTypes.mirrorPortal()), -0.5F + 0.01F, INSET, false, light);
            quad(pose, buffers.getBuffer(RenderType.entityTranslucent(PANE_CLEAR)), -0.5F + 0.02F + shake, 0.0F, true,
                    light);
        } else {
            quad(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(PANE)), -0.5F + 0.02F + shake, 0.0F, true,
                    light);
        }
        VertexConsumer frame = buffers.getBuffer(RenderType.entityCutoutNoCull(mirror.essentia() ? FRAME_ESSENTIA
                : FRAME));
        quad(pose, frame, -0.5F + 0.01F, 0.0F, true, light);
        quad(pose, frame, -0.5F + 0.01F + 0.0625F, 0.0F, true, light);
        edges(pose, frame, -0.5F + 0.01F, -0.5F + 0.01F + 0.0625F, light);
        pose.popPose();
    }

    // original renderItemIn2D: a strip for every row and column of pixels gives the frame its sides
    private static void edges(PoseStack pose, VertexConsumer buffer, float y0, float y1, int light) {
        Matrix4f matrix = pose.last().pose();
        for (int i = 0; i < PIXELS; i++) {
            float u = (i + 0.5F) / PIXELS;
            for (float at : new float[] {-0.5F + i / (float) PIXELS, -0.5F + (i + 1) / (float) PIXELS}) {
                corner(buffer, pose, matrix, at, y0, -0.5F, u, 0.0F, true, light);
                corner(buffer, pose, matrix, at, y1, -0.5F, u, 0.0F, true, light);
                corner(buffer, pose, matrix, at, y1, 0.5F, u, 1.0F, true, light);
                corner(buffer, pose, matrix, at, y0, 0.5F, u, 1.0F, true, light);
                corner(buffer, pose, matrix, -0.5F, y0, at, 0.0F, u, true, light);
                corner(buffer, pose, matrix, 0.5F, y0, at, 1.0F, u, true, light);
                corner(buffer, pose, matrix, 0.5F, y1, at, 1.0F, u, true, light);
                corner(buffer, pose, matrix, -0.5F, y1, at, 0.0F, u, true, light);
            }
        }
    }

    private static void quad(PoseStack pose, VertexConsumer buffer, float y, float inset, boolean textured,
            int light) {
        Matrix4f matrix = pose.last().pose();
        float lo = -0.5F + inset;
        float hi = 0.5F - inset;
        corner(buffer, pose, matrix, lo, y, lo, 0.0F, 0.0F, textured, light);
        corner(buffer, pose, matrix, lo, y, hi, 0.0F, 1.0F, textured, light);
        corner(buffer, pose, matrix, hi, y, hi, 1.0F, 1.0F, textured, light);
        corner(buffer, pose, matrix, hi, y, lo, 1.0F, 0.0F, textured, light);
    }

    private static void corner(VertexConsumer buffer, PoseStack pose, Matrix4f matrix, float x, float y, float z,
            float u, float v, boolean textured, int light) {
        VertexConsumer vertex = buffer.addVertex(matrix, x, y, z);
        if (textured) {
            vertex.setColor(0xFFFFFFFF).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(pose.last(), 0.0F, 1.0F, 0.0F);
        }
    }
}
