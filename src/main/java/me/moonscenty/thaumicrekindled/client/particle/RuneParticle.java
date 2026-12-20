package me.moonscenty.thaumicrekindled.client.particle;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// original FXBlockRunes: a rune lying flat on a nearby face, fading in and out
public class RuneParticle extends LegacyParticle {
    private static final int ROW = 6;
    private final float spin;
    private final float shiftX;
    private final float shiftY;
    private final float scale;

    public RuneParticle(ClientLevel level, double x, double y, double z, float r, float g, float b, int ticks) {
        super(level, x, y, z, LegacySheet.GLOW);
        spin = random.nextInt(4) * 90.0F;
        rCol = r == 0.0F ? 1.0F : r;
        gCol = g;
        bCol = b;
        gravity = 0.0F;
        xd = 0.0;
        yd = 0.0;
        zd = 0.0;
        lifetime = 3 * ticks;
        hasPhysics = false;
        cell(random.nextInt(16), ROW);
        shiftX = random.nextFloat() * 0.2F;
        shiftY = -0.3F + random.nextFloat() * 0.6F;
        scale = (float) (1.0 + random.nextGaussian() * 0.1F);
        quadSize = 0.15F * scale;
        alpha = 0.0F;
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        float rise = lifetime / 5.0F;
        float shown = age <= rise ? age / rise : (lifetime - age) / (float) lifetime;
        alpha = shown / 2.0F;
        if (age++ >= lifetime) {
            remove();
        }
        yd -= 0.04 * gravity;
        x += xd;
        y += yd;
        z += zd;
    }

    public RuneParticle falling(float gravity) {
        this.gravity = gravity;
        return this;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Vec3 eye = camera.getPosition();
        Quaternionf turn = new Quaternionf().rotationY(spin * Mth.DEG_TO_RAD).rotateZ(90.0F * Mth.DEG_TO_RAD);
        Vector3f shift = turn.transform(new Vector3f(shiftX, shiftY, -0.51F));
        float px = (float) (Mth.lerp(partialTicks, xo, x) - eye.x()) + shift.x();
        float py = (float) (Mth.lerp(partialTicks, yo, y) - eye.y()) + shift.y();
        float pz = (float) (Mth.lerp(partialTicks, zo, z) - eye.z()) + shift.z();
        renderRotatedQuad(buffer, turn, px, py, pz, partialTicks);
    }

    @Override
    protected int getLightColor(float partialTicks) {
        return FULL_BRIGHT;
    }
}
