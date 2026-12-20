package me.moonscenty.thaumicrekindled.client;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.ValveTubeBlock;
import me.moonscenty.thaumicrekindled.block.entity.ValveTubeBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public class ValveHandleRenderer implements BlockEntityRenderer<ValveTubeBlockEntity> {
    static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/valve.png");
    private static final ResourceLocation RING = ThaumicRekindled.id("block/legacy/pipe_valve");
    private static final float SHUT = 360.0F;
    private static final float PER_TICK = 20.0F;

    private static final LegacyCached<ModelPart> ROD = LegacyCached.field(LegacyAssets.VALVE, "ValveRod");

    public ValveHandleRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ValveTubeBlockEntity valve, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        BlockState state = valve.getBlockState();
        if (!(state.getBlock() instanceof ValveTubeBlock)) {
            return;
        }
        ModelPart rod = ROD.get();
        if (rod == null) {
            return;
        }
        boolean open = state.getValue(ValveTubeBlock.OPEN);
        float ticks = valve.getLevel() == null ? 0.0F : valve.getLevel().getGameTime() + partial;
        float moved = Math.max(0.0F, (ticks - valve.worked()) * PER_TICK);
        float turned = open ? Math.max(0.0F, SHUT - moved) : Math.min(SHUT, moved);

        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pointAlong(pose, state.getValue(ValveTubeBlock.FACING));
        pose.mulPose(Axis.YP.rotationDegrees(-turned * 1.5F));
        pose.translate(0.0, -(turned / SHUT) * 0.12, 0.0);
        rod.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light,
                OverlayTexture.NO_OVERLAY);
        // original renderValve: the pipe_valve icon drawn thick, laid across the stem
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.translate(-0.25F, -0.25F, -0.25F);
        pose.scale(0.5F, 0.5F, 0.5F);
        WandRenderer.flatIcon(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(
                net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS)), net.minecraft.client.Minecraft.getInstance()
                .getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(RING), 0.1F, light);
        pose.popPose();
    }

    static void pointAlong(PoseStack pose, Direction side) {
        if (side.getStepY() == 0) {
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        } else {
            pose.mulPose(Axis.XN.rotationDegrees(90.0F));
            pose.mulPose(Axis.XP.rotationDegrees(90.0F * side.getStepY()));
        }
        pose.mulPose(new Quaternionf().rotationAxis((float) Math.toRadians(90.0),
                side.getStepX(), side.getStepY(), side.getStepZ()));
    }

    static ModelPart rod() {
        return ROD.get();
    }
}
