package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.client.particle.LightningBolt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import me.moonscenty.thaumicrekindled.item.Hover;
import me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class HarnessLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation PACK = ThaumicRekindled.id("textures/entity/hover_harness_pack.png");
    private static final ResourceLocation RING = ThaumicRekindled.id("textures/entity/lightning_ring.png");
    private static final int RING_FRAMES = 16;
    // original's crouch tilt: half a radian, in degrees
    private static final float CROUCH = 28.64789F;

    private static final LegacyCached<LegacyMesh> MESH = LegacyCached.flippedMesh(LegacyAssets.HARNESS_MESH);

    public HarnessLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
            float limbSwing, float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
        ItemStack harness = Hover.worn(player);
        LegacyMesh mesh = harness.isEmpty() ? null : MESH.get();
        if (mesh == null) {
            return;
        }
        boolean crouched = player.isCrouching();
        pose.pushPose();
        pose.scale(0.1F, 0.1F, 0.1F);
        pose.mulPose(Axis.XN.rotationDegrees(90.0F));
        if (crouched) {
            pose.mulPose(Axis.XP.rotationDegrees(CROUCH));
        }
        pose.translate(0.0F, 0.33F, -3.7F);
        mesh.render(pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(PACK)), -1, light,
                OverlayTexture.NO_OVERLAY);
        pose.popPose();

        if (!ThaumostaticHarnessItem.hovering(harness)) {
            return;
        }
        pose.pushPose();
        if (crouched) {
            pose.mulPose(Axis.XP.rotationDegrees(CROUCH));
            pose.translate(0.0F, 0.075F, -0.05F);
        }
        pose.translate(0.0F, 0.2F, 0.55F);
        VertexConsumer glow = buffers.getBuffer(LegacyRenderTypes.glow(RING));
        int frame = player.tickCount % RING_FRAMES;
        ring(pose, glow, frame, 1.25F, 0xFFFFFFFF);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.translate(0.0F, 0.0F, 0.03F);
        ring(pose, glow, frame, 0.75F, 0xFFFF80FF);
        pose.popPose();
        pose.popPose();
        zap(player, crouched ? 0.075F : 0.0F);
    }

    private static final Map<Integer, Long> NEXT_ZAP = new HashMap<>();

    // original ModelHoverHarness: every 50-100 ms a spark from the pack to a block within 6
    private static void zap(AbstractClientPlayer player, float lower) {
        long now = System.currentTimeMillis();
        if (NEXT_ZAP.getOrDefault(player.getId(), 0L) >= now) {
            return;
        }
        var random = player.getRandom();
        NEXT_ZAP.put(player.getId(), now + 50L + random.nextInt(50));
        // original reads posY, which is eye height for the local player
        double y = player.getY() + 1.62 - 0.45 - lower;
        float yaw = (player.yBodyRot - 90.0F - random.nextInt(180)) * Mth.DEG_TO_RAD;
        float pitch = (-80 + random.nextInt(160)) * Mth.DEG_TO_RAD;
        Vec3 from = new Vec3(player.getX(), y, player.getZ());
        float across = -Mth.cos(-pitch);
        Vec3 to = from.add(Mth.sin(-yaw - Mth.PI) * across * 6.0, Mth.sin(-pitch) * 6.0,
                Mth.cos(-yaw - Mth.PI) * across * 6.0);
        BlockHitResult hit = player.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, CollisionContext.empty()));
        if (hit.getType() == HitResult.Type.MISS) {
            return;
        }
        float body = (player.yBodyRot + 90.0F) * Mth.DEG_TO_RAD;
        LightningBolt bolt = new LightningBolt((ClientLevel) player.level(), player.getX() - Mth.cos(body) * 0.5F, y,
                player.getZ() - Mth.sin(body) * 0.5F, hit.getLocation().x, hit.getLocation().y,
                hit.getLocation().z, random.nextLong(), 1, 2.0F, 3);
        bolt.defaultFractal();
        bolt.setType(6);
        bolt.setWidth(0.015F);
        bolt.finalizeBolt();
    }

    // original renderQuadCenteredFromIcon: frames run down the strip, light 230
    private static void ring(PoseStack pose, VertexConsumer buffer, int frame, float half, int colour) {
        float v0 = frame / (float) RING_FRAMES;
        float v1 = (frame + 1) / (float) RING_FRAMES;
        PoseStack.Pose at = pose.last();
        vertex(buffer, at, -half, half, 1.0F, v1, colour);
        vertex(buffer, at, half, half, 0.0F, v1, colour);
        vertex(buffer, at, half, -half, 0.0F, v0, colour);
        vertex(buffer, at, -half, -half, 1.0F, v0, colour);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v,
            int colour) {
        buffer.addVertex(pose, x, y, 0.0F).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(230).setNormal(pose, 0.0F, 0.0F, 1.0F);
    }
}
