package me.moonscenty.thaumicrekindled.client.particle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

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
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// TC4 FXLightningBolt and FXLightningBoltCommon: a forking bolt drawn in two passes, wide then thin
public class LightningBolt extends Particle {
    private static final float[][] WIDE_COLOURS = {
            {0.6F, 0.3F, 0.6F}, {0.6F, 0.6F, 0.1F}, {0.1F, 0.1F, 0.6F}, {0.1F, 1.0F, 0.1F},
            {0.6F, 0.1F, 0.1F}, {0.6F, 0.2F, 0.6F}, {0.75F, 1.0F, 1.0F}};
    private static final float[][] THIN_COLOURS = {
            {1.0F, 0.6F, 1.0F}, {1.0F, 1.0F, 0.1F}, {0.1F, 0.1F, 1.0F}, {0.1F, 0.6F, 0.1F},
            {1.0F, 0.1F, 0.1F}, {0.0F, 0.0F, 0.0F}, {0.75F, 1.0F, 1.0F}};

    private final Random random;
    private final Vector3f start;
    private final float length;
    private List<Segment> segments = new ArrayList<>();
    private final Map<Integer, Integer> splitParents = new HashMap<>();
    private float multiplier = 1.0F;
    private int segmentCount = 1;
    private int increment = 1;
    private int splits;
    private boolean finalized;
    private int boltAge;
    private int boltLasts;
    private int type;
    private float width = 0.03F;
    private Thin thin;

    public LightningBolt(ClientLevel level, double x1, double y1, double z1, double x2, double y2, double z2,
            long seed, int duration, float multiplier, int speed) {
        super(level, x1, y1, z1);
        if (ParticleBudget.outOfSight(x1, y1, z1, 100)) {
            remove();
        }
        random = new Random(seed);
        start = new Vector3f((float) x1, (float) y1, (float) z1);
        Vector3f end = new Vector3f((float) x2, (float) y2, (float) z2);
        length = new Vector3f(end).sub(start).length();
        boltLasts = 3 + random.nextInt(3) - 1;
        boltAge = -((int) (length * 3.0F));
        segments.add(new Segment(new BoltPoint(start, new Vector3f()), new BoltPoint(end, new Vector3f()), 1.0F, 0,
                0));
        boltLasts = duration + random.nextInt(duration) - duration / 2;
        this.multiplier = multiplier;
        increment = speed;
        xd = yd = zd = 0.0;
        hasPhysics = false;
    }

    // original ClientProxy.nodeBolt
    public static void nodeBolt(ClientLevel level, double x, double y, double z, double x2, double y2, double z2) {
        LightningBolt bolt = new LightningBolt(level, x, y, z, x2, y2, z2, level.random.nextLong(), 10, 4.0F, 5);
        bolt.defaultFractal();
        bolt.setType(0);
        bolt.finalizeBolt();
    }

    // original ClientProxy.bolt: from an entity to another's eyes, less 0.7
    public static void entityBolt(ClientLevel level, net.minecraft.world.entity.Entity from,
            net.minecraft.world.entity.Entity to) {
        LightningBolt bolt = new LightningBolt(level, from.getX(), from.getY(), from.getZ(), to.getX(),
                to.getEyeY() - 0.7, to.getZ(), level.random.nextLong(), 3, 0.4F, 4);
        bolt.defaultFractal();
        bolt.setType(0);
        bolt.finalizeBolt();
    }

    public void setType(int type) {
        this.type = type;
    }

    public void setMultiplier(float multiplier) {
        this.multiplier = multiplier;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public void defaultFractal() {
        fractal(2, length * multiplier / 8.0F, 0.7F, 0.1F, 45.0F);
        fractal(2, length * multiplier / 12.0F, 0.5F, 0.1F, 50.0F);
        fractal(2, length * multiplier / 17.0F, 0.5F, 0.1F, 55.0F);
        fractal(2, length * multiplier / 23.0F, 0.5F, 0.1F, 60.0F);
        fractal(2, length * multiplier / 30.0F, 0.0F, 0.0F, 0.0F);
        fractal(2, length * multiplier / 34.0F, 0.0F, 0.0F, 0.0F);
        fractal(2, length * multiplier / 40.0F, 0.0F, 0.0F, 0.0F);
    }

    public void fractal(int parts, float amount, float splitChance, float splitLength, float splitAngle) {
        if (finalized) {
            return;
        }
        List<Segment> old = segments;
        segments = new ArrayList<>();
        for (Segment segment : old) {
            Segment prev = segment.prev;
            Vector3f step = new Vector3f(segment.diff).mul(1.0F / parts);
            BoltPoint[] points = new BoltPoint[parts + 1];
            Vector3f from = segment.start.point;
            points[0] = segment.start;
            points[parts] = segment.end;
            for (int i = 1; i < parts; i++) {
                Vector3f offset = rotate(perpendicular(segment.diff), random.nextFloat() * 360.0F, segment.diff);
                offset.mul((random.nextFloat() - 0.5F) * amount);
                Vector3f base = new Vector3f(from).add(new Vector3f(step).mul(i));
                points[i] = new BoltPoint(base, offset);
            }
            for (int i = 0; i < parts; i++) {
                Segment next = new Segment(points[i], points[i + 1], segment.light, segment.number * parts + i,
                        segment.split);
                next.prev = prev;
                if (prev != null) {
                    prev.next = next;
                }
                if (i != 0 && random.nextFloat() < splitChance) {
                    Vector3f axis = rotate(xCross(next.diff), random.nextFloat() * 360.0F, next.diff);
                    Vector3f diff = rotate(new Vector3f(next.diff),
                            (random.nextFloat() * 0.66F + 0.33F) * splitAngle, axis).mul(splitLength);
                    splits++;
                    splitParents.put(splits, next.split);
                    Segment split = new Segment(points[i],
                            new BoltPoint(points[i + 1].base, new Vector3f(points[i + 1].offset).add(diff)),
                            segment.light / 2.0F, next.number, splits);
                    split.prev = prev;
                    segments.add(split);
                }
                prev = next;
                segments.add(next);
            }
            if (segment.next != null) {
                segment.next.prev = prev;
            }
        }
        segmentCount *= parts;
    }

    public void finalizeBolt() {
        if (finalized) {
            return;
        }
        finalized = true;
        trimAndJoin();
        segments.sort((a, b) -> Float.compare(b.light, a.light));
        thin = new Thin(level, this);
        Minecraft.getInstance().particleEngine.add(this);
        Minecraft.getInstance().particleEngine.add(thin);
    }

    // original calculateCollisionAndDiffs
    private void trimAndJoin() {
        Map<Integer, Integer> lastActive = new HashMap<>();
        segments.sort(Comparator.<Segment>comparingInt(s -> s.split).thenComparingInt(s -> s.number));
        int split = 0;
        int last = 0;
        for (Segment segment : segments) {
            if (segment.split > split) {
                lastActive.put(split, last);
                split = segment.split;
                last = lastActive.get(splitParents.get(segment.split));
            }
            last = segment.number;
        }
        lastActive.put(split, last);
        split = 0;
        last = lastActive.get(0);
        Iterator<Segment> it = segments.iterator();
        while (it.hasNext()) {
            Segment segment = it.next();
            if (split != segment.split) {
                split = segment.split;
                last = lastActive.get(segment.split);
            }
            if (segment.number > last) {
                it.remove();
            }
            segment.joinEnds();
        }
    }

    @Override
    public void tick() {
        boltAge += increment;
        if (boltAge > boltLasts) {
            boltAge = boltLasts;
        }
        if (boltAge >= boltLasts) {
            remove();
        }
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        draw(buffer, camera, partialTick, 0);
    }

    private void draw(VertexConsumer buffer, Camera camera, float partialTick, int pass) {
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        int seen = client.options.graphicsMode().get() == GraphicsStatus.FAST ? 50 : 100;
        if (player == null || player.distanceToSqr(x, y, z) > seen * seen) {
            return;
        }
        float[] colour = (pass == 0 ? WIDE_COLOURS : THIN_COLOURS)[type];
        Vector3f look = new Vector3f(camera.getLookVector());
        Vec3 eye = camera.getPosition();
        float aged = boltAge >= 0 ? boltAge / (float) boltLasts : 0.0F;
        float alpha = pass == 0 ? (1.0F - aged) * 0.4F : 1.0F - aged * 0.5F;
        int lead = (int) (length * 3.0F);
        int shown = (int) ((boltAge + partialTick + lead) / (float) lead * segmentCount);
        for (Segment segment : segments) {
            if (segment.number > shown) {
                continue;
            }
            Vector3f from = segment.start.point;
            Vector3f to = segment.end.point;
            float away = new Vector3f((float) player.getX() - from.x, (float) player.getY() - from.y,
                    (float) player.getZ() - from.z).length();
            float wide = width * (away / 5.0F + 1.0F) * (1.0F + segment.light) * 0.5F;
            Vector3f side1 = new Vector3f(look).cross(segment.prevDiff).mul(wide / segment.sinPrev);
            Vector3f side2 = new Vector3f(look).cross(segment.nextDiff).mul(wide / segment.sinNext);
            Vector3f a = relative(from, eye);
            Vector3f b = relative(to, eye);
            float shade = alpha * segment.light;
            quad(buffer, colour, shade,
                    new Vector3f(b).sub(side2), 0.5F, 0.0F, new Vector3f(a).sub(side1), 0.5F, 0.0F,
                    new Vector3f(a).add(side1), 0.5F, 1.0F, new Vector3f(b).add(side2), 0.5F, 1.0F);
            if (segment.next == null) {
                Vector3f cap = relative(new Vector3f(to).add(new Vector3f(segment.diff).normalize().mul(wide)), eye);
                quad(buffer, colour, shade,
                        new Vector3f(cap).sub(side2), 0.0F, 0.0F, new Vector3f(b).sub(side2), 0.5F, 0.0F,
                        new Vector3f(b).add(side2), 0.5F, 1.0F, new Vector3f(cap).add(side2), 0.0F, 1.0F);
            }
            if (segment.prev == null) {
                Vector3f cap = relative(new Vector3f(from).sub(new Vector3f(segment.diff).normalize().mul(wide)), eye);
                quad(buffer, colour, shade,
                        new Vector3f(a).sub(side1), 0.5F, 0.0F, new Vector3f(cap).sub(side1), 0.0F, 0.0F,
                        new Vector3f(cap).add(side1), 0.0F, 1.0F, new Vector3f(a).add(side1), 0.5F, 1.0F);
            }
        }
    }

    private static Vector3f relative(Vector3f point, Vec3 eye) {
        return new Vector3f((float) (point.x - eye.x), (float) (point.y - eye.y), (float) (point.z - eye.z));
    }

    // the original drew with culling off; wind each quad towards the eye instead
    private static void quad(VertexConsumer buffer, float[] colour, float alpha, Vector3f p0, float u0, float v0,
            Vector3f p1, float u1, float v1, Vector3f p2, float u2, float v2, Vector3f p3, float u3, float v3) {
        Vector3f normal = new Vector3f(p1).sub(p0).cross(new Vector3f(p2).sub(p0));
        if (normal.dot(p0) <= 0.0F) {
            vertex(buffer, p0, u0, v0, colour, alpha);
            vertex(buffer, p1, u1, v1, colour, alpha);
            vertex(buffer, p2, u2, v2, colour, alpha);
            vertex(buffer, p3, u3, v3, colour, alpha);
        } else {
            vertex(buffer, p3, u3, v3, colour, alpha);
            vertex(buffer, p2, u2, v2, colour, alpha);
            vertex(buffer, p1, u1, v1, colour, alpha);
            vertex(buffer, p0, u0, v0, colour, alpha);
        }
    }

    private static void vertex(VertexConsumer buffer, Vector3f at, float u, float v, float[] colour, float alpha) {
        buffer.addVertex(at.x, at.y, at.z).setUv(u, v).setColor(colour[0], colour[1], colour[2], alpha)
                .setLight(LightTexture.FULL_BRIGHT);
    }

    @Override
    public AABB getRenderBoundingBox(float partialTick) {
        return AABB.INFINITE;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return type >= 5 ? Sheet.WIDE_MIXED : Sheet.WIDE_ADDED;
    }

    // original WRMat4.rotationMat turns the other way from JOML
    private static Vector3f rotate(Vector3f vector, float degrees, Vector3f axis) {
        Vector3f unit = new Vector3f(axis).normalize();
        return vector.rotateAxis(-degrees * (float) (Math.PI / 180.0), unit.x, unit.y, unit.z);
    }

    private static Vector3f xCross(Vector3f vector) {
        return new Vector3f(0.0F, vector.z, -vector.y);
    }

    private static Vector3f perpendicular(Vector3f vector) {
        return vector.z == 0.0F ? new Vector3f(-vector.y, vector.x, 0.0F) : xCross(vector);
    }

    private static float angle(Vector3f a, Vector3f b) {
        return (float) Math.acos(a.dot(b));
    }

    private static final class BoltPoint {
        final Vector3f point;
        final Vector3f base;
        final Vector3f offset;

        BoltPoint(Vector3f base, Vector3f offset) {
            this.point = new Vector3f(base).add(offset);
            this.base = base;
            this.offset = offset;
        }
    }

    private static final class Segment {
        final BoltPoint start;
        final BoltPoint end;
        final Vector3f diff;
        final float light;
        final int number;
        final int split;
        Segment prev;
        Segment next;
        Vector3f prevDiff;
        Vector3f nextDiff;
        float sinPrev;
        float sinNext;

        Segment(BoltPoint start, BoltPoint end, float light, int number, int split) {
            this.start = start;
            this.end = end;
            this.light = light;
            this.number = number;
            this.split = split;
            this.diff = new Vector3f(end.point).sub(start.point);
        }

        // original calcEndDiffs, including its reuse of the summed vector in the angle
        void joinEnds() {
            if (prev != null) {
                Vector3f prevUnit = new Vector3f(prev.diff).normalize();
                Vector3f unit = new Vector3f(diff).normalize();
                prevDiff = unit.add(prevUnit).normalize();
                sinPrev = (float) Math.sin(angle(unit, prevUnit.mul(-1.0F)) / 2.0F);
            } else {
                prevDiff = new Vector3f(diff).normalize();
                sinPrev = 1.0F;
            }
            if (next != null) {
                Vector3f nextUnit = new Vector3f(next.diff).normalize();
                Vector3f unit = new Vector3f(diff).normalize();
                nextDiff = unit.add(nextUnit).normalize();
                sinNext = (float) Math.sin(angle(unit, nextUnit.mul(-1.0F)) / 2.0F);
            } else {
                nextDiff = new Vector3f(diff).normalize();
                sinNext = 1.0F;
            }
        }
    }

    // the second, thin pass: a sheet binds one texture, so it rides along as its own particle
    private static final class Thin extends Particle {
        private final LightningBolt bolt;

        Thin(ClientLevel level, LightningBolt bolt) {
            super(level, bolt.x, bolt.y, bolt.z);
            this.bolt = bolt;
            hasPhysics = false;
        }

        @Override
        public void tick() {
            if (!bolt.isAlive()) {
                remove();
            }
        }

        @Override
        public void render(VertexConsumer buffer, Camera camera, float partialTick) {
            if (bolt.isAlive()) {
                bolt.draw(buffer, camera, partialTick, 1);
            }
        }

        @Override
        public AABB getRenderBoundingBox(float partialTick) {
            return AABB.INFINITE;
        }

        @Override
        public ParticleRenderType getRenderType() {
            return bolt.type >= 5 ? Sheet.THIN_MIXED : Sheet.THIN_ADDED;
        }
    }

    public enum Sheet implements ParticleRenderType {
        WIDE_ADDED("p_large", true),
        THIN_ADDED("p_small", true),
        WIDE_MIXED("p_large", false),
        THIN_MIXED("p_small", false);

        private final ResourceLocation texture;
        private final boolean adds;

        Sheet(String name, boolean adds) {
            this.texture = ThaumicRekindled.id("textures/misc/" + name + ".png");
            this.adds = adds;
        }

        @Override
        public BufferBuilder begin(Tesselator tesselator, TextureManager textures) {
            RenderSystem.depthMask(false);
            RenderSystem.setShaderTexture(0, texture);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA,
                    adds ? GlStateManager.DestFactor.ONE : GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public String toString() {
            return "thaumicrekindled:lightning_" + name().toLowerCase(java.util.Locale.ROOT);
        }
    }
}
