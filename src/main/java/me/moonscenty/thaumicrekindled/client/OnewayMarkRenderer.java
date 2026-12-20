package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.block.OnewayTubeBlock;
import me.moonscenty.thaumicrekindled.block.entity.TubeBlockEntity;
import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.block.state.BlockState;

// original TileTubeOnewayRenderer: three blue bands on the arm it lets out of
public class OnewayMarkRenderer implements BlockEntityRenderer<TubeBlockEntity> {
    private static final int TINT = FastColor.ARGB32.colorFromFloat(1.0F, 0.45F, 0.5F, 1.0F);

    public OnewayMarkRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TubeBlockEntity tube, float partial, PoseStack pose, MultiBufferSource buffers, int light,
            int overlay) {
        BlockState state = tube.getBlockState();
        if (!(state.getBlock() instanceof OnewayTubeBlock) || tube.getLevel() == null) {
            return;
        }
        Direction out = state.getValue(OnewayTubeBlock.FACING);
        ModelPart rod = ValveHandleRenderer.rod();
        if (rod == null || EssentiaTransport.beside(tube.getLevel(), tube.getBlockPos(), out) == null) {
            return;
        }
        var buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(ValveHandleRenderer.TEXTURE));
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        ValveHandleRenderer.pointAlong(pose, out.getOpposite());
        pose.scale(1.1F, 0.5F, 1.1F);
        float[] steps = {-0.5F, -0.25F, -0.25F};
        for (float step : steps) {
            pose.translate(0.0F, step, 0.0F);
            rod.render(pose, buffer, light, OverlayTexture.NO_OVERLAY, TINT);
        }
        pose.popPose();
    }
}
