package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlock;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

// original TileEldritchNothingRenderer: the tunnel and particle field on every face left open
public class EldritchNothingRenderer implements BlockEntityRenderer<EldritchNothingBlockEntity> {
    public EldritchNothingRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EldritchNothingBlockEntity nothing, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        Level level = nothing.getLevel();
        if (level == null) {
            return;
        }
        BlockPos at = nothing.getBlockPos();
        Matrix4f matrix = pose.last().pose();
        boolean near = near(at);
        VertexConsumer buffer = buffers.getBuffer(near ? LegacyRenderTypes.mirrorPortal() : farType());
        for (Direction side : Direction.values()) {
            if (open(level, at, side)) {
                if (near) {
                    face(buffer, matrix, side);
                } else {
                    farFace(buffer, pose, side);
                }
            }
        }
    }

    // original: within 512 distance squared the layered field, beyond it one flat picture
    static boolean near(BlockPos at) {
        return net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
                .distanceToSqr(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5) < 512.0;
    }

    static net.minecraft.client.renderer.RenderType farType() {
        return net.minecraft.client.renderer.RenderType.entitySolid(FAR);
    }

    private static final net.minecraft.resources.ResourceLocation FAR =
            me.moonscenty.thaumicrekindled.ThaumicRekindled.id("textures/misc/far_field.png");
    // original brightness 180: block light 11, no sky
    private static final int FAR_LIGHT = net.minecraft.client.renderer.LightTexture.pack(11, 0);

    static void farFace(VertexConsumer buffer, PoseStack pose, Direction side) {
        PoseStack.Pose last = pose.last();
        float[][] corners = corners(side);
        float[][] uv = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        for (int i = 0; i < 4; i++) {
            buffer.addVertex(last, corners[i][0], corners[i][1], corners[i][2]).setColor(0xFFFFFFFF)
                    .setUv(uv[i][0], uv[i][1]).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
                    .setLight(FAR_LIGHT).setNormal(last, side.getStepX(), side.getStepY(), side.getStepZ());
        }
    }

    private static float[][] corners(Direction side) {
        return switch (side) {
            case SOUTH -> new float[][] {{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}};
            case NORTH -> new float[][] {{0, 1, 0}, {1, 1, 0}, {1, 0, 0}, {0, 0, 0}};
            case EAST -> new float[][] {{1, 1, 0}, {1, 1, 1}, {1, 0, 1}, {1, 0, 0}};
            case WEST -> new float[][] {{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}};
            case DOWN -> new float[][] {{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}};
            case UP -> new float[][] {{0, 1, 1}, {1, 1, 1}, {1, 1, 0}, {0, 1, 0}};
        };
    }

    // the block's face on that side, seen from outside it
    static void face(VertexConsumer buffer, Matrix4f matrix, Direction side) {
        switch (side) {
            case SOUTH -> face(buffer, matrix, 0, 1, 0, 1, 1, 1, 1, 1);
            case NORTH -> face(buffer, matrix, 0, 1, 1, 0, 0, 0, 0, 0);
            case EAST -> face(buffer, matrix, 1, 1, 1, 0, 0, 1, 1, 0);
            case WEST -> face(buffer, matrix, 0, 0, 0, 1, 0, 1, 1, 0);
            case DOWN -> face(buffer, matrix, 0, 1, 0, 0, 0, 0, 1, 1);
            case UP -> face(buffer, matrix, 0, 1, 1, 1, 1, 1, 0, 0);
        }
    }

    private static boolean open(Level level, BlockPos at, Direction side) {
        return !EldritchNothingBlock.opaque(level, at.relative(side));
    }

    private static void face(VertexConsumer buffer, Matrix4f matrix, float x0, float x1, float y0, float y1, float z0,
            float z1, float z2, float z3) {
        buffer.addVertex(matrix, x0, y0, z0);
        buffer.addVertex(matrix, x1, y0, z1);
        buffer.addVertex(matrix, x1, y1, z2);
        buffer.addVertex(matrix, x0, y1, z3);
    }
}
