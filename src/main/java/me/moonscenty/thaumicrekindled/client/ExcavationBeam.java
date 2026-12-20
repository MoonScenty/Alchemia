package me.moonscenty.thaumicrekindled.client;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.wand.Casting;
import me.moonscenty.thaumicrekindled.wand.Focus;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// original FXBeamWand as the excavation focus draws it: three turning ribbons, a spark where it bites
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class ExcavationBeam {
    private static final ResourceLocation BEAM = ThaumicRekindled.id("textures/misc/bore_beam_2.png");
    private static final ResourceLocation SHEET = ThaumicRekindled.id("textures/misc/legacy_particles.png");
    private static final int COLOUR = 0x00FF66;
    private static final int LIGHT = 200;
    private static final Map<Player, Beam> BEAMS = new HashMap<>();

    private static final class Beam {
        Vec3 target;
        Vec3 lastTarget;
        int age;
        int lasts = 8;
        int impact;
        float endMod;
        float size;
        float lastSize;
    }

    private ExcavationBeam() {
    }

    private static boolean digging(Player player) {
        ItemStack using = player.getUseItem();
        if (!player.isUsingItem() || !(using.getItem() instanceof WandItem)
                || me.moonscenty.thaumicrekindled.aura.node.NodeTapping.tapping(player)) {
            return false;
        }
        ItemStack focus = WandItem.focus(using);
        return !focus.isEmpty() && BuiltInRegistries.ITEM.getKey(focus.getItem()).getPath().equals("focus_excavation");
    }

    @SubscribeEvent
    public static void ticked(ClientTickEvent.Post event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            BEAMS.clear();
            return;
        }
        for (Player player : level.players()) {
            if (!digging(player)) {
                continue;
            }
            Focus focus = Casting.fitted(player.getUseItem());
            HitResult aim = focus == null ? Casting.aim(player) : Casting.aim(player, focus);
            boolean bites = aim.getType() == HitResult.Type.BLOCK;
            Vec3 target = bites ? aim.getLocation() : player.position().add(player.getLookAngle().scale(10.0));
            Beam beam = BEAMS.get(player);
            if (beam == null) {
                beam = new Beam();
                beam.target = target;
                beam.lastTarget = target;
                BEAMS.put(player, beam);
            } else {
                while (beam.lasts - beam.age < 4) {
                    beam.lasts++;
                }
            }
            beam.target = target;
            beam.endMod = bites ? 2.0F : 0.0F;
            beam.impact = bites ? 5 : 0;
        }
        for (Iterator<Map.Entry<Player, Beam>> it = BEAMS.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Player, Beam> entry = it.next();
            Beam beam = entry.getValue();
            beam.lastTarget = beam.target;
            if (beam.impact > 0) {
                beam.impact--;
            }
            if (beam.age++ >= beam.lasts || entry.getKey().isRemoved() || entry.getKey().level() != level) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BEAMS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Camera camera = event.getCamera();
        Vec3 eye = camera.getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        for (Map.Entry<Player, Beam> entry : BEAMS.entrySet()) {
            draw(pose, buffers, camera, eye, entry.getKey(), entry.getValue(), partial, minecraft);
        }
        buffers.endBatch();
    }

    private static void draw(PoseStack pose, MultiBufferSource buffers, Camera camera, Vec3 eye, Player player,
            Beam beam, float partial, Minecraft minecraft) {
        // original: another player's beam starts at their middle
        double offset = player == minecraft.getCameraEntity() ? player.getEyeHeight() : player.getBbHeight() / 2.0F + 0.25;
        Vec3 from = player.getPosition(partial).add(0.0, offset, 0.0);
        float yaw = player.getViewYRot(partial) * Mth.DEG_TO_RAD;
        Vec3 look = player.getViewVector(partial);
        Vec3 start = from.add(-Mth.cos(yaw) * 0.066F + look.x * 0.3, -0.06 + look.y * 0.3,
                -Mth.sin(yaw) * 0.04F + look.z * 0.3);
        Vec3 target = beam.lastTarget.lerp(beam.target, partial);
        double xd = from.x - target.x;
        double yd = from.y - target.y;
        double zd = from.z - target.z;
        float length = (float) Math.sqrt(xd * xd + yd * yd + zd * zd);
        float rotYaw = (float) Math.toDegrees(Math.atan2(xd, zd));
        float rotPitch = (float) Math.toDegrees(Math.atan2(yd, Math.sqrt(xd * xd + zd * zd)));

        beam.size = Math.min(beam.age / 4.0F, 1.0F);
        float size = beam.lastSize + (beam.size - beam.lastSize) * partial;
        beam.lastSize = beam.size;
        float alpha = 0.4F;
        if (beam.lasts - beam.age <= 4) {
            alpha = 0.4F - (4 - (beam.lasts - beam.age)) * 0.1F;
        }
        float slide = minecraft.player.tickCount + partial;
        float scroll = -slide * 0.2F - Mth.floor(-slide * 0.1F);
        float spin = minecraft.level.getDayTime() % 72L * 5L + 5.0F * partial;

        pose.pushPose();
        pose.translate(start.x - eye.x, start.y - eye.y, start.z - eye.z);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.mulPose(Axis.ZN.rotationDegrees(180.0F + rotYaw));
        pose.mulPose(Axis.XP.rotationDegrees(rotPitch));
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        VertexConsumer ribbons = buffers.getBuffer(LegacyRenderTypes.glowBothSides(BEAM));
        float near = 0.15F * size;
        float far = 0.15F * size * beam.endMod;
        float along = length * size;
        int colour = ((int) (Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24) | COLOUR;
        for (int t = 0; t < 3; t++) {
            float v0 = -1.0F + scroll + t / 3.0F;
            float v1 = along + v0;
            pose.mulPose(Axis.YP.rotationDegrees(60.0F));
            Matrix4f matrix = pose.last().pose();
            corner(ribbons, matrix, pose, -far, along, 1.0F, v1, colour);
            corner(ribbons, matrix, pose, -near, 0.0F, 1.0F, v0, colour);
            corner(ribbons, matrix, pose, near, 0.0F, 0.0F, v0, colour);
            corner(ribbons, matrix, pose, far, along, 0.0F, v1, colour);
        }
        pose.popPose();

        if (beam.impact > 0) {
            float u0 = (beam.age % 16) / 16.0F;
            float u1 = u0 + 0.0624375F;
            float v0 = 0.3125F;
            float v1 = v0 + 0.0624375F;
            float half = beam.endMod / 2.0F / (6 - beam.impact);
            pose.pushPose();
            pose.translate(target.x - eye.x, target.y - eye.y, target.z - eye.z);
            pose.mulPose(camera.rotation());
            Matrix4f matrix = pose.last().pose();
            VertexConsumer spark = buffers.getBuffer(LegacyRenderTypes.glowBothSides(SHEET));
            int tint = (168 << 24) | COLOUR;
            corner(spark, matrix, pose, -half, -half, u1, v1, tint);
            corner(spark, matrix, pose, -half, half, u1, v0, tint);
            corner(spark, matrix, pose, half, half, u0, v0, tint);
            corner(spark, matrix, pose, half, -half, u0, v1, tint);
            pose.popPose();
        }
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, PoseStack pose, float x, float y, float u,
            float v, int colour) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LIGHT).setNormal(pose.last(), 0.0F, 0.0F, 1.0F);
    }
}
