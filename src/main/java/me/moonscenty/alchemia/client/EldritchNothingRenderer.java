package me.moonscenty.alchemia.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.alchemia.block.eldritch.EldritchNothingBlock;
import me.moonscenty.alchemia.block.eldritch.EldritchNothingBlockEntity;
import me.moonscenty.alchemia.client.legacy.LegacyRenderTypes;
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
        VertexConsumer buffer = buffers.getBuffer(LegacyRenderTypes.mirrorPortal());
        if (open(level, at, Direction.SOUTH)) {
            face(buffer, matrix, 0, 1, 0, 1, 1, 1, 1, 1);
        }
        if (open(level, at, Direction.NORTH)) {
            face(buffer, matrix, 0, 1, 1, 0, 0, 0, 0, 0);
        }
        if (open(level, at, Direction.EAST)) {
            face(buffer, matrix, 1, 1, 1, 0, 0, 1, 1, 0);
        }
        if (open(level, at, Direction.WEST)) {
            face(buffer, matrix, 0, 0, 0, 1, 0, 1, 1, 0);
        }
        if (open(level, at, Direction.DOWN)) {
            face(buffer, matrix, 0, 1, 0, 0, 0, 0, 1, 1);
        }
        if (open(level, at, Direction.UP)) {
            face(buffer, matrix, 0, 1, 1, 1, 1, 1, 0, 0);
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
