package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.block.entity.BufferTubeBlockEntity;
import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;

// original TileTubeBufferRenderer: a band on each choked side, blue when choked, red when shut off
public class BufferMarkRenderer implements BlockEntityRenderer<BufferTubeBlockEntity> {
    private static final int CHOKED = FastColor.ARGB32.colorFromFloat(1.0F, 0.3F, 0.3F, 1.0F);
    private static final int SHUT = FastColor.ARGB32.colorFromFloat(1.0F, 1.0F, 0.3F, 0.3F);

    public BufferMarkRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BufferTubeBlockEntity buffer, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        ModelPart rod = ValveHandleRenderer.rod();
        if (rod == null || buffer.getLevel() == null) {
            return;
        }
        for (Direction side : Direction.values()) {
            int choke = buffer.choked(side);
            if (choke == 0 || buffer.shut(side)
                    || EssentiaTransport.beside(buffer.getLevel(), buffer.getBlockPos(), side) == null) {
                continue;
            }
            pose.pushPose();
            pose.translate(0.5, 0.5, 0.5);
            ValveHandleRenderer.pointAlong(pose, side.getOpposite());
            pose.scale(1.2F, 1.0F, 1.2F);
            pose.translate(0.0F, -0.5F, 0.0F);
            rod.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(ValveHandleRenderer.TEXTURE)), light,
                    OverlayTexture.NO_OVERLAY, choke == 2 ? SHUT : CHOKED);
            pose.popPose();
        }
    }
}
