package me.moonscenty.thaumicrekindled.client.particle;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// TC4 FXArc: a beamh ribbon thrown along a noisy ballistic curve
public class ArcParticle extends Particle {
    private static final double GRAVITY = 0.115;
    private static final double NOISE = 0.25;
    private static final float HALF = 0.25F;

    private final List<Vec3> points = new ArrayList<>();
    private final float length;

    public ArcParticle(ClientLevel level, double x, double y, double z, double tx, double ty, double tz, float r,
            float g, float b, double height) {
        super(level, x, y, z);
        rCol = r;
        gCol = g;
        bCol = b;
        hasPhysics = false;
        lifetime = 1;
        Vec3 end = new Vec3(tx - x, ty - y, tz - z);
        length = (float) end.length();
        Vec3 step = throwing(end, height);
        double reach = step.lengthSqr();
        Vec3 at = Vec3.ZERO;
        points.add(at);
        for (int c = 0; end.distanceToSqr(at) > reach && c < 50; c++) {
            at = at.add(step);
            points.add(at.add((random.nextDouble() - random.nextDouble()) * NOISE,
                    (random.nextDouble() - random.nextDouble()) * NOISE,
                    (random.nextDouble() - random.nextDouble()) * NOISE));
            step = step.subtract(0.0, GRAVITY / 1.9, 0.0);
        }
        points.add(end);
    }

    // original Utils.calculateVelocity; a straight drop has no sideways way, so it stays put sideways
    private static Vec3 throwing(Vec3 to, double heightGain) {
        double endGain = to.y;
        double across = Math.sqrt(to.x * to.x + to.z * to.z);
        double maxGain = Math.max(heightGain, endGain + heightGain);
        double vy = Math.sqrt(maxGain * GRAVITY);
        if (across < 1.0E-6) {
            return new Vec3(0.0, vy, 0.0);
        }
        double a = -across * across / (4.0 * maxGain);
        double slope = -across / (2.0 * a) - Math.sqrt(across * across + 4.0 * a * endGain) / (2.0 * a);
        double vh = vy / slope;
        return new Vec3(vh * to.x / across, vy, vh * to.z / across);
    }

    @Override
    public void tick() {
        if (age++ >= lifetime) {
            remove();
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Vec3 eye = camera.getPosition();
        float ox = (float) (x - eye.x);
        float oy = (float) (y - eye.y);
        float oz = (float) (z - eye.z);
        for (int c = 0; c + 1 < points.size(); c++) {
            Vec3 p = points.get(c);
            Vec3 q = points.get(c + 1);
            float u0 = c / length;
            float u1 = (c + 1) / length;
            Vector3f a = new Vector3f(ox + (float) p.x, oy + (float) p.y, oz + (float) p.z);
            Vector3f b = new Vector3f(ox + (float) q.x, oy + (float) q.y, oz + (float) q.z);
            quad(buffer, new Vector3f(a).add(0, -HALF, 0), u0, 1.0F, new Vector3f(a).add(0, HALF, 0), u0, 0.0F,
                    new Vector3f(b).add(0, HALF, 0), u1, 0.0F, new Vector3f(b).add(0, -HALF, 0), u1, 1.0F);
            quad(buffer, new Vector3f(a).add(-HALF, 0, -HALF), u0, 1.0F, new Vector3f(a).add(HALF, 0, HALF), u0, 0.0F,
                    new Vector3f(b).add(HALF, 0, HALF), u1, 0.0F, new Vector3f(b).add(-HALF, 0, -HALF), u1, 1.0F);
        }
    }

    // the original drew with culling off; wind each quad towards the eye instead
    private void quad(VertexConsumer buffer, Vector3f p0, float u0, float v0, Vector3f p1, float u1, float v1,
            Vector3f p2, float u2, float v2, Vector3f p3, float u3, float v3) {
        Vector3f normal = new Vector3f(p1).sub(p0).cross(new Vector3f(p2).sub(p0));
        if (normal.dot(p0) <= 0.0F) {
            vertex(buffer, p0, u0, v0);
            vertex(buffer, p1, u1, v1);
            vertex(buffer, p2, u2, v2);
            vertex(buffer, p3, u3, v3);
        } else {
            vertex(buffer, p3, u3, v3);
            vertex(buffer, p2, u2, v2);
            vertex(buffer, p1, u1, v1);
            vertex(buffer, p0, u0, v0);
        }
    }

    private void vertex(VertexConsumer buffer, Vector3f at, float u, float v) {
        buffer.addVertex(at.x, at.y, at.z).setUv(u, v).setColor(rCol, gCol, bCol, 0.8F).setLight(200);
    }

    @Override
    public AABB getRenderBoundingBox(float partialTick) {
        return AABB.INFINITE;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return Sheet.BEAM;
    }

    public enum Sheet implements ParticleRenderType {
        BEAM;

        private static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/misc/beamh.png");

        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            RenderSystem.depthMask(false);
            RenderSystem.setShaderTexture(0, TEXTURE);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public String toString() {
            return "thaumicrekindled:arc";
        }
    }
}
