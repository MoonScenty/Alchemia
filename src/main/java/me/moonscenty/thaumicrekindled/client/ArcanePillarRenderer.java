package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.ArcanePillarBlock;
import me.moonscenty.thaumicrekindled.block.entity.ArcanePillarBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

// original TileInfusionPillarRenderer: every pillar draws itself, whatever the matrix is doing
public class ArcanePillarRenderer implements BlockEntityRenderer<ArcanePillarBlockEntity> {
    private static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/arcane_pillar.png");
    private static final LegacyCached<LegacyMesh> MESH = LegacyCached.mesh(LegacyAssets.PILLAR_MESH);

    public ArcanePillarRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ArcanePillarBlockEntity pillar, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        LegacyMesh mesh = MESH.get();
        if (mesh == null || pillar.getBlockState().getValue(ArcanePillarBlock.TOP)) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, 0.0, 0.5);
        // mesh leans to its south-east; turns are counter-clockwise
        pose.mulPose(Axis.YP.rotationDegrees(pillar.getBlockState().getValue(ArcanePillarBlock.TURN) * 90.0F));
        pose.translate(-0.5, 0.0, -0.5);
        mesh.render(pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), 0xFFFFFFFF, light,
                OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(ArcanePillarBlockEntity pillar) {
        return new AABB(pillar.getBlockPos()).expandTowards(0.0, 1.0, 0.0);
    }
}
