package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.block.LampBlock;
import me.moonscenty.thaumicrekindled.block.entity.ArcaneBoreBaseBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

// original TileArcaneLampRenderer: a bore nozzle into what holds it, and one back out of a bore base there
public class LampRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    public LampRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(T lamp, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (lamp.getLevel() == null || !(lamp.getBlockState().getBlock() instanceof LampBlock)) {
            return;
        }
        Direction facing = lamp.getBlockState().getValue(LampBlock.FACING);
        var buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(ArcaneBoreRenderer.TEXTURE));
        ArcaneBoreBaseRenderer.drawNozzle(pose, buffer, facing, light, overlay);
        if (lamp.getLevel().getBlockEntity(lamp.getBlockPos().relative(facing)) instanceof ArcaneBoreBaseBlockEntity) {
            pose.pushPose();
            pose.translate(facing.getStepX(), facing.getStepY(), facing.getStepZ());
            ArcaneBoreBaseRenderer.drawNozzle(pose, buffer, facing.getOpposite(), light, overlay);
            pose.popPose();
        }
    }
}
