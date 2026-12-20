package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;

// original's ward flash, where warded glass is struck
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class WardRipples {
    public static final IClientBlockExtensions GLASS = new IClientBlockExtensions() {
        @Override
        public boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine engine) {
            if (target instanceof BlockHitResult hit) {
                add(level, hit);
            }
            return true;
        }
    };

    private static final List<Ripple> RIPPLES = new ArrayList<>();

    private record Ripple(Vec3 at, Direction side, float turn, float scale, long born, int lasts) {
    }

    private WardRipples() {
    }

    private static void add(Level level, BlockHitResult hit) {
        RandomSource random = level.random;
        BlockPos pos = hit.getBlockPos();
        Direction side = hit.getDirection();
        Vec3 in = hit.getLocation().subtract(Vec3.atLowerCornerOf(pos));
        double sx = side.getStepX() != 0 ? 0.0 : shift(in.x, random);
        double sy = side.getStepY() != 0 ? 0.0 : shift(in.y, random);
        double sz = side.getStepZ() != 0 ? 0.0 : shift(in.z, random);
        Vec3 at = Vec3.atCenterOf(pos).add(sx, sy, sz).add(Vec3.atLowerCornerOf(side.getNormal()).scale(0.505));
        RIPPLES.add(new Ripple(at, side, random.nextInt(360) * Mth.DEG_TO_RAD,
                (float) (1.4 + random.nextGaussian() * 0.3), level.getGameTime(), 12 + random.nextInt(5)));
    }

    private static double shift(double along, RandomSource random) {
        return Mth.clamp(along - 0.6 + random.nextFloat() * 0.2, -0.4, 0.4);
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RIPPLES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) {
            RIPPLES.clear();
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        for (Iterator<Ripple> it = RIPPLES.iterator(); it.hasNext();) {
            Ripple ripple = it.next();
            int age = (int) (level.getGameTime() - ripple.born());
            if (age > ripple.lasts()) {
                it.remove();
                continue;
            }
            float threshold = ripple.lasts() / 5.0F;
            float alpha = age <= threshold ? age / threshold : (float) (ripple.lasts() - age) / ripple.lasts();
            int frame = Math.min(15, (int) (15.0F * (age + partial) / ripple.lasts()));
            VertexConsumer buffer = buffers.getBuffer(LegacyRenderTypes.glowBothSides(
                    ThaumicRekindled.id("textures/entity/hemis" + frame + ".png")));
            pose.pushPose();
            pose.translate(ripple.at().x - camera.x, ripple.at().y - camera.y, ripple.at().z - camera.z);
            Matrix4f matrix = pose.last().pose();
            Vector3f normal = side(ripple.side());
            Vector3f u = new Vector3f(Math.abs(normal.y) > 0.5F ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0))
                    .cross(normal).normalize();
            Vector3f v = new Vector3f(normal).cross(u);
            Vector3f across = new Vector3f(u).mul(Mth.cos(ripple.turn())).add(new Vector3f(v).mul(Mth.sin(ripple.turn())));
            Vector3f up = new Vector3f(normal).cross(across);
            float half = 0.5F * ripple.scale();
            int a = (int) (Mth.clamp(alpha / 2.0F, 0.0F, 1.0F) * 255);
            corner(buffer, matrix, across, up, -half, half, 0.0F, 1.0F, a, normal);
            corner(buffer, matrix, across, up, half, half, 1.0F, 1.0F, a, normal);
            corner(buffer, matrix, across, up, half, -half, 1.0F, 0.0F, a, normal);
            corner(buffer, matrix, across, up, -half, -half, 0.0F, 0.0F, a, normal);
            pose.popPose();
        }
        buffers.endBatch();
    }

    private static Vector3f side(Direction side) {
        return new Vector3f(side.getStepX(), side.getStepY(), side.getStepZ());
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, Vector3f across, Vector3f up, float x,
            float y, float u, float v, int alpha, Vector3f normal) {
        buffer.addVertex(matrix, across.x * x + up.x * y, across.y * x + up.y * y, across.z * x + up.z * y)
                .setColor(255, 255, 255, alpha).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(normal.x, normal.y, normal.z);
    }
}
