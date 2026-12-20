package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import me.moonscenty.thaumicrekindled.block.entity.HoleBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

// original TileHoleRenderer: the tunnel and particle field just inside each solid side
public class HoleRenderer implements BlockEntityRenderer<HoleBlockEntity> {
    private static final float INSIDE = 0.999F;

    public HoleRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(HoleBlockEntity hole, float partial, PoseStack pose, MultiBufferSource buffers, int light,
            int overlay) {
        Level level = hole.getLevel();
        if (level == null) {
            return;
        }
        BlockPos at = hole.getBlockPos();
        boolean near = EldritchNothingRenderer.near(at);
        VertexConsumer buffer = buffers.getBuffer(near ? LegacyRenderTypes.mirrorPortal()
                : EldritchNothingRenderer.farType());
        for (Direction side : Direction.values()) {
            BlockPos beside = at.relative(side);
            if (!HoleEffects.solid(level, beside) || level.getBlockState(beside).is(ModBlocks.HOLE.get())) {
                continue;
            }
            pose.pushPose();
            pose.translate(side.getStepX() * INSIDE, side.getStepY() * INSIDE, side.getStepZ() * INSIDE);
            if (near) {
                EldritchNothingRenderer.face(buffer, pose.last().pose(), side.getOpposite());
            } else {
                EldritchNothingRenderer.farFace(buffer, pose, side.getOpposite());
            }
            pose.popPose();
        }
    }
}
