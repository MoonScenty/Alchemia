package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.CrystallizerBlock;
import me.moonscenty.thaumicrekindled.block.entity.CrystallizerBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class CrystallizerRenderer implements BlockEntityRenderer<CrystallizerBlockEntity> {
    static final ResourceLocation BODY = ThaumicRekindled.id("textures/entity/crystallizer.png");
    private static final ResourceLocation CRYSTAL = ThaumicRekindled.id("textures/entity/vis_relay.png");
    private static final int GLOW_DIM = 50;
    private static final int GLOW_RANGE = 150;

    private static final LegacyCached<LegacyMesh> BODY_MESH = LegacyCached.flippedMesh(LegacyAssets.CRYSTALLIZER_MESH);
    private static final LegacyCached<LegacyMesh> RELAY = LegacyCached.flippedMesh(LegacyAssets.RELAY_MESH);

    public CrystallizerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CrystallizerBlockEntity crystallizer, float partial, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        float age = crystallizer.getLevel() == null ? 0.0F : crystallizer.getLevel().getGameTime() + partial;
        draw(pose, buffers, crystallizer.getBlockState().getValue(CrystallizerBlock.FACING),
                crystallizer.spin(partial), crystallizer.tint(), age, light, overlay);
    }

    static void draw(PoseStack pose, MultiBufferSource buffers, Direction facing, float spin, int tint, float age,
            int light, int overlay) {
        LegacyMesh body = BODY_MESH.get();
        LegacyMesh relay = RELAY.get();
        if (body == null || relay == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        // mesh runs from the inlet at z=0 to the outlet at z=1
        switch (facing) {
            case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case UP -> pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            case SOUTH -> pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            case WEST -> pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
            default -> {
            }
        }
        pose.translate(0.0F, 0.0F, -0.5F);
        var solid = buffers.getBuffer(RenderType.entityCutoutNoCull(BODY));
        for (int group = 0; group < body.groups(); group++) {
            body.render(group, pose.last(), solid, -1, light, overlay);
        }

        int crystal = relay.group("Crystal");
        if (crystal >= 0) {
            var glass = buffers.getBuffer(RenderType.entityTranslucent(CRYSTAL));
            for (int index = 0; index < 4; index++) {
                pose.pushPose();
                pose.scale(0.75F, 0.75F, 0.75F);
                float pulse = Mth.sin((age + index * 10) / 2.0F) * 0.05F + 0.95F;
                int glow = Math.min(LightTexture.FULL_BLOCK, (int) (GLOW_DIM + GLOW_RANGE * pulse));
                pose.mulPose(Axis.ZP.rotationDegrees(90.0F * index));
                pose.translate(0.34F, 0.0F, 1.2125F);
                pose.mulPose(Axis.ZP.rotationDegrees(spin));
                relay.render(crystal, pose.last(), glass, tint, glow, overlay);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    static float clientAge(float partial) {
        var player = Minecraft.getInstance().player;
        return player == null ? 0.0F : player.tickCount + partial;
    }
}
