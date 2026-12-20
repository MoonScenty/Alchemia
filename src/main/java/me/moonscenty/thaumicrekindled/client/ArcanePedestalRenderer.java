package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.block.entity.ArcanePedestalBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// original TilePedestalRenderer: a degree a tick, a slow bob, blocks shown twice as big
public class ArcanePedestalRenderer implements BlockEntityRenderer<ArcanePedestalBlockEntity> {
    private static final float STANDS = 1.15F;
    private static final float BOBS = 0.05F;
    private static final float BOBS_SLOWLY = 16.0F;

    public ArcanePedestalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ArcanePedestalBlockEntity stand, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        ItemStack held = stand.held();
        Minecraft client = Minecraft.getInstance();
        if (held.isEmpty() || client.player == null) {
            return;
        }
        float ticks = client.player.tickCount + partial;
        pose.pushPose();
        pose.translate(0.5, STANDS + Math.sin(ticks % 32767.0F / BOBS_SLOWLY) * BOBS, 0.5);
        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(ticks % 360.0F));
        if (held.getItem() instanceof net.minecraft.world.item.BlockItem) {
            pose.scale(2.0F, 2.0F, 2.0F);
        }
        client.getItemRenderer().renderStatic(held.copyWithCount(1), ItemDisplayContext.GROUND, light,
                OverlayTexture.NO_OVERLAY, pose, buffers, stand.getLevel(), 0);
        pose.popPose();
    }
}
