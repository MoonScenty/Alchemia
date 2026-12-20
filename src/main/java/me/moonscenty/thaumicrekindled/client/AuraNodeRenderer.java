package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.aura.node.NodeModifier;
import me.moonscenty.thaumicrekindled.aura.node.NodeType;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// TC4 TileNodeRenderer
public class AuraNodeRenderer implements BlockEntityRenderer<AuraNodeBlockEntity> {
    public static final ResourceLocation NODES = ThaumicRekindled.id("textures/misc/nodes.png");
    private static final ResourceLocation WISPY = ThaumicRekindled.id("textures/misc/wispy.png");
    private static final int FRAMES = 32;

    public AuraNodeRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AuraNodeBlockEntity node, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        Minecraft client = Minecraft.getInstance();
        Entity viewer = client.getCameraEntity();
        if (viewer == null) {
            return;
        }
        BlockPos pos = node.getBlockPos();
        double viewDistance = 64.0;
        boolean visible = false;
        boolean depthIgnore = false;
        if (viewer instanceof Player player) {
            if (NodeSight.wearsLenses(player)) {
                visible = true;
                depthIgnore = true;
            } else if (player.getMainHandItem().is(me.moonscenty.thaumicrekindled.registry.ModItems.THAUMOMETER.get())
                    && NodeSight.visibleTo(0.44F, viewer, pos)) {
                visible = true;
                depthIgnore = true;
                viewDistance = 48.0;
            }
        }
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        renderNode(pose, buffers, viewer, viewDistance, visible, depthIgnore, 1.0F, pos, node.amounts(),
                node.type(), node.modifier());
        pose.popPose();
        drawDrain(node, partialTick, pose, buffers);
    }

    public static void renderNode(PoseStack pose, MultiBufferSource buffers, Entity viewer, double viewDistance,
            boolean visible, boolean depthIgnore, float size, BlockPos pos, java.util.Map<Holder<Aspect>, Integer> aspects, NodeType type,
            NodeModifier modifier) {
        long now = System.nanoTime();
        int frame = (int) ((now / 40000000L + pos.getX()) % FRAMES);
        pose.pushPose();
        pose.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        if (aspects.size() > 0 && visible) {
            double distance = Math.sqrt(viewer.distanceToSqr(pos.getCenter()));
            if (distance > viewDistance) {
                pose.popPose();
                return;
            }
            float alpha = (float) ((viewDistance - distance) / viewDistance);
            if (modifier != null) {
                alpha *= switch (modifier) {
                    case BRIGHT -> 1.5F;
                    case PALE -> 0.66F;
                    case FADING -> Mth.sin(viewer.tickCount / 3.0F) * 0.25F + 0.33F;
                };
            }
            long time = now / 5000000L;
            int count = 0;
            float angle = 0.0F;
            float average = 0.0F;
            for (Holder<Aspect> aspect : aspects.keySet()) {
                boolean flat = aspect.value().blending() == Aspect.Blending.FLAT;
                float shade = flat ? alpha * 1.5F : alpha;
                average += aspects.get(aspect);
                float scale = Mth.sin(viewer.tickCount / (14.0F - count)) * 0.25F + 0.5F;
                scale = (0.2F + scale * (aspects.get(aspect) / 50.0F)) * size;
                angle = (float) (time % (5000 + 500 * count)) / (5000.0F + 500 * count) * Mth.TWO_PI;
                strip(pose, buffers, kind(flat, depthIgnore), angle, scale,
                        shade / Math.max(1.0F, aspects.size() / 2.0F), 0, frame, aspect.value().color());
                count++;
            }
            average /= aspects.size();
            float scale = (0.1F + average / 150.0F) * size;
            if (type == NodeType.HUNGRY) {
                scale *= 0.75F;
            }
            if (type == NodeType.UNSTABLE) {
                angle = 0.0F;
            }
            boolean flat = type == NodeType.DARK || type == NodeType.TAINTED;
            strip(pose, buffers, kind(flat, depthIgnore), angle, scale, alpha, type.strip(), frame, 0xFFFFFF);
        } else {
            strip(pose, buffers, LegacyRenderTypes.glowBothSides(NODES), 0.0F, 0.5F, 0.1F, 1, frame, 0xFFFFFF);
        }
        pose.popPose();
    }

    private static RenderType kind(boolean flat, boolean depthIgnore) {
        if (flat) {
            return depthIgnore ? LegacyRenderTypes.flatThrough(NODES) : LegacyRenderTypes.flatBothSides(NODES);
        }
        return depthIgnore ? LegacyRenderTypes.glowThrough(NODES) : LegacyRenderTypes.glowBothSides(NODES);
    }

    // original UtilsFX.renderFacingStrip, turned about the line of sight
    private static void strip(PoseStack pose, MultiBufferSource buffers, RenderType kind, float angle, float scale,
            float alpha, int strip, int frame, int colour) {
        pose.pushPose();
        if (angle != 0.0F) {
            pose.mulPose(com.mojang.math.Axis.ZP.rotation(angle));
        }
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
        vertex(buffer, matrix, -scale, -scale, u1, v1, red, green, blue, opacity);
        vertex(buffer, matrix, -scale, scale, u1, v0, red, green, blue, opacity);
        vertex(buffer, matrix, scale, scale, u0, v0, red, green, blue, opacity);
        vertex(buffer, matrix, scale, -scale, u0, v1, red, green, blue, opacity);
        pose.popPose();
    }

    private static void vertex(VertexConsumer buffer, Matrix4f matrix, float x, float y, float u, float v, int red,
            int green, int blue, int alpha) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(red, green, blue, alpha).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 0.0F, -1.0F);
    }

    private static void drawDrain(AuraNodeBlockEntity node, float partialTick, PoseStack pose,
            MultiBufferSource buffers) {
        if (node.drainer() == null || node.getLevel() == null) {
            return;
        }
        Player drainer = node.getLevel().getPlayerByUUID(node.drainer());
        if (drainer == null || !drainer.isUsingItem()) {
            node.stopDraining();
            return;
        }
        int used = drainer.getTicksUsingItem();
        float sway = Mth.sin(used / 10.0F) * 10.0F;
        Vec3 offset = new Vec3(-0.1, -0.1, 0.5)
                .xRot(-Mth.lerp(partialTick, drainer.xRotO, drainer.getXRot()) * Mth.DEG_TO_RAD)
                .yRot(-Mth.lerp(partialTick, drainer.yRotO, drainer.getYRot()) * Mth.DEG_TO_RAD)
                .yRot(-sway * 0.01F)
                .xRot(-sway * 0.015F);
        Vec3 from = drainer.getPosition(partialTick).add(offset).add(0.0, drainer.getEyeHeight(), 0.0);
        Vec3 to = node.getBlockPos().getCenter();
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        FloatyLine.draw(pose, buffers, from, to, node.colour(), WISPY, -0.02F, Math.min(used, 10) / 10.0F, 0.15F);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(AuraNodeBlockEntity node) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(AuraNodeBlockEntity node) {
        return node.drainer() != null ? AABB.INFINITE : new AABB(node.getBlockPos()).inflate(1.0);
    }
}
