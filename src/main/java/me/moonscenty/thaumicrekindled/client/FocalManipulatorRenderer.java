package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.FocalManipulatorBlockEntity;
import me.moonscenty.thaumicrekindled.item.FocusItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// original TileFocalManipulatorRenderer: the workbench model in wandtable.png, the focus turning above it
public class FocalManipulatorRenderer implements BlockEntityRenderer<FocalManipulatorBlockEntity> {
    public static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/focal_manipulator.png");

    public FocalManipulatorRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(FocalManipulatorBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        DeconstructionTableRenderer.drawTable(pose, buffers, TEXTURE, light, overlay);
        ItemStack focus = table.getItem(0);
        Minecraft client = Minecraft.getInstance();
        if (!(focus.getItem() instanceof FocusItem) || client.player == null) {
            return;
        }
        float ticks = client.player.tickCount + partialTick;
        // the dropped-item bob from a hover start that itself drifts
        float start = Mth.sin(ticks / 14.0F) * 0.2F + 0.2F;
        pose.pushPose();
        pose.translate(0.5F, 1.0F + Mth.sin(start) * 0.1F + 0.1F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(ticks % 360.0F));
        client.getItemRenderer().renderStatic(focus.copyWithCount(1), ItemDisplayContext.GROUND, light, overlay, pose,
                buffers, table.getLevel(), 0);
        pose.popPose();
    }
}
