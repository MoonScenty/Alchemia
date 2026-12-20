package me.moonscenty.thaumicrekindled.client;

import java.util.List;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aura.node.NodeModifier;
import me.moonscenty.thaumicrekindled.aura.node.NodeType;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// TC4 ItemNodeRenderer: a normal node of the four elements, 40 each, drawn on three crossed planes
public class AuraNodeItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final AuraNodeItemRenderer INSTANCE = new AuraNodeItemRenderer();
    private static final int FRAMES = 32;
    private static final int EACH = 40;

    private AuraNodeItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        java.util.Map<Holder<Aspect>, Integer> aspects = new java.util.LinkedHashMap<>();
        for (Holder<Aspect> aspect : List.of(ModAspects.AIR, ModAspects.FIRE, ModAspects.EARTH, ModAspects.WATER)) {
            aspects.put(aspect, EACH);
        }
        pose.pushPose();
        if (context == ItemDisplayContext.GROUND) {
            pose.translate(-0.5F, -0.25F, -0.5F);
        } else if (context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
            pose.translate(0.0F, 0.0F, -0.5F);
        }
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.scale(2.0F, 2.0F, 2.0F);
        renderItemNode(pose, buffers, aspects, NodeType.NORMAL, null);
        pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        renderItemNode(pose, buffers, aspects, NodeType.NORMAL, null);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        renderItemNode(pose, buffers, aspects, NodeType.NORMAL, null);
        pose.popPose();
    }

    // original ItemNodeRenderer.renderItemNode
    public static void renderItemNode(PoseStack pose, MultiBufferSource buffers,
            java.util.Map<Holder<Aspect>, Integer> aspects, NodeType type, @javax.annotation.Nullable NodeModifier modifier) {
        if (aspects.isEmpty()) {
            return;
        }
        var viewer = Minecraft.getInstance().getCameraEntity();
        int ticks = viewer == null ? 0 : viewer.tickCount;
        float alpha = 0.5F;
        if (modifier != null) {
            alpha *= switch (modifier) {
                case BRIGHT -> 1.5F;
                case PALE -> 0.66F;
                case FADING -> Mth.sin(ticks / 3.0F) * 0.25F + 0.33F;
            };
        }
        long now = System.nanoTime();
        int frame = (int) ((now / 40000000L + 1L) % FRAMES);
        int count = 0;
        float average = 0.0F;
        for (Holder<Aspect> aspect : aspects.keySet()) {
            boolean flat = aspect.value().blending() == Aspect.Blending.FLAT;
            float shade = flat ? alpha * 1.5F : alpha;
            average += aspects.get(aspect);
            float scale = Mth.sin(ticks / (14.0F - count)) * 0.25F + 0.5F;
            scale = 0.2F + scale * (aspects.get(aspect) / 50.0F);
            strip(pose, buffers, flat ? LegacyRenderTypes.flatBothSides(AuraNodeRenderer.NODES)
                    : LegacyRenderTypes.glowBothSides(AuraNodeRenderer.NODES), scale, shade / aspects.size(), 0,
                    frame, aspect.value().color());
            count++;
        }
        average /= aspects.size();
        float scale = 0.1F + average / 150.0F;
        if (type == NodeType.HUNGRY) {
            scale *= 0.75F;
        }
        boolean flat = type == NodeType.DARK || type == NodeType.TAINTED;
        strip(pose, buffers, flat ? LegacyRenderTypes.flatBothSides(AuraNodeRenderer.NODES)
                : LegacyRenderTypes.glowBothSides(AuraNodeRenderer.NODES), scale, alpha, type.strip(), frame,
                0xFFFFFF);
    }

    // original UtilsFX.renderAnimatedQuadStrip
    private static void strip(PoseStack pose, MultiBufferSource buffers, RenderType kind, float scale, float alpha,
            int strip, int frame, int colour) {
        float u0 = frame / (float) FRAMES;
        float u1 = (frame + 1) / (float) FRAMES;
        float v0 = strip / (float) FRAMES;
        float v1 = (strip + 1) / (float) FRAMES;
        int red = (colour >> 16) & 0xFF;
        int green = (colour >> 8) & 0xFF;
        int blue = colour & 0xFF;
        int opacity = (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 255);
        VertexConsumer buffer = buffers.getBuffer(kind);
        Matrix4f matrix = pose.last().pose();
        float half = 0.5F * scale;
        vertex(buffer, matrix, -half, half, u0, v1, red, green, blue, opacity);
        vertex(buffer, matrix, half, half, u1, v1, red, green, blue, opacity);
        vertex(buffer, matrix, half, -half, u1, v0, red, green, blue, opacity);
        vertex(buffer, matrix, -half, -half, u0, v0, red, green, blue, opacity);
    }

    private static void vertex(VertexConsumer buffer, Matrix4f matrix, float x, float y, float u, float v, int red,
            int green, int blue, int alpha) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(red, green, blue, alpha).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 0.0F, -1.0F);
    }
}
