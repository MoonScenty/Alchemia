package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.aura.node.JarredNode;
import me.moonscenty.thaumicrekindled.block.entity.NodeJarBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.entity.Entity;

// original TileJarRenderer: the caught node, always seen, a little smaller and a little lower
public class NodeJarRenderer implements BlockEntityRenderer<NodeJarBlockEntity> {
    private static final float SIZE = 0.7F;
    private static final double VIEW_DISTANCE = 64.0;

    public NodeJarRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(NodeJarBlockEntity jar, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        Entity viewer = Minecraft.getInstance().getCameraEntity();
        if (viewer == null || jar.node().isEmpty()) {
            return;
        }
        JarredNode node = jar.node().get();
        pose.pushPose();
        pose.translate(0.5F, 0.4F, 0.5F);
        AuraNodeRenderer.renderNode(pose, buffers, viewer, VIEW_DISTANCE, true, false, SIZE, jar.getBlockPos(),
                node.aspects().asMap(), node.type(), node.modifier().orElse(null));
        pose.popPose();
    }
}
