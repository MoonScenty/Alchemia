package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.FluxScrubberBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyModels;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// original TileFluxScrubberRenderer: the obelisk cap, its tip bobbing in and out
public class FluxScrubberRenderer implements BlockEntityRenderer<FluxScrubberBlockEntity> {
    private static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/flux_scrubber.png");
    private static final LegacyCached<LegacyMesh> MESH = new LegacyCached<>(() -> LegacyModels.mesh(
            LegacyAssets.OBELISK_CAP_MESH).map(LegacyMesh::flippedV).orElse(null));

    public FluxScrubberRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FluxScrubberBlockEntity scrubber, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        LegacyMesh mesh = MESH.get();
        if (mesh == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        switch (scrubber.facing()) {
            case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case UP -> pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            case SOUTH -> pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            case WEST -> pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
            case NORTH -> {
            }
        }
        pose.translate(0.0F, 0.0F, -0.5F);
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        mesh.render("Cap", pose.last(), buffer, -1, light, overlay);
        var viewer = Minecraft.getInstance().getCameraEntity();
        float q = (viewer == null ? 0 : viewer.tickCount) + partial + scrubber.bob;
        pose.translate(0.0F, 0.0F, -(Mth.sin(q / 8.0F) * 0.075F + 0.075F));
        mesh.render("Tip", pose.last(), buffer, -1, light, overlay);
        pose.popPose();
    }
}
