package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.aura.node.JarredNode;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// original ItemJarNodeRenderer: the jar, with the node drawn on three crossed planes inside
public class NodeJarItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final NodeJarItemRenderer INSTANCE = new NodeJarItemRenderer();

    private NodeJarItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        JarredNode node = stack.get(ModDataComponents.JARRED_NODE.get());
        if (node != null) {
            pose.pushPose();
            pose.translate(0.5F, 0.4F, 0.5F);
            AuraNodeItemRenderer.renderItemNode(pose, buffers, node.aspects().asMap(), node.type(),
                    node.modifier().orElse(null));
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            AuraNodeItemRenderer.renderItemNode(pose, buffers, node.aspects().asMap(), node.type(),
                    node.modifier().orElse(null));
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            AuraNodeItemRenderer.renderItemNode(pose, buffers, node.aspects().asMap(), node.type(),
                    node.modifier().orElse(null));
            pose.popPose();
        }
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(ModBlocks.NODE_JAR.get().defaultBlockState(),
                pose, buffers, light, overlay);
    }
}
