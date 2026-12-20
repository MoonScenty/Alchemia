package me.moonscenty.thaumicrekindled.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

// TC4 FXSmokeSpiral: a puff wound twice round a sphere from its foot to its crown
public class SmokeSpiralParticle extends LegacyParticle {
    private final double cx;
    private final double cy;
    private final double cz;
    private final float radius;
    private final int start;
    private final int floor;

    public SmokeSpiralParticle(ClientLevel level, double x, double y, double z, float radius, int start, int floor,
            int colour) {
        super(level, x, y, z, LegacySheet.COVER);
        cx = x;
        cy = y;
        cz = z;
        this.radius = radius;
        this.start = start;
        this.floor = floor;
        xd = yd = zd = 0.0;
        gravity = 0.0F;
        hasPhysics = false;
        lifetime = 20 + random.nextInt(10);
        quadSize = 0.15F * (random.nextFloat() * 0.5F + 0.5F) * 2.0F;
        rCol = (colour >> 16 & 255) / 255.0F;
        gCol = (colour >> 8 & 255) / 255.0F;
        bCol = (colour & 255) / 255.0F;
        alpha = 0.66F;
        numbered(1, CELLS);
    }

    @Override
    public void tick() {
        alpha = 0.66F * (lifetime - age) / lifetime;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        numbered((int) (1.0F + age / (float) lifetime * 4.0F), CELLS);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        float through = (age + partialTick) / lifetime;
        float around = (start + 720.0F * through) * Mth.DEG_TO_RAD;
        float up = (90.0F - 180.0F * through) * Mth.DEG_TO_RAD;
        x = xo = cx - Mth.sin(around) * Mth.cos(up) * radius;
        y = yo = Math.max(cy - Mth.sin(up) * radius, floor + 0.1F);
        z = zo = cz + Mth.cos(around) * Mth.cos(up) * radius;
        super.render(buffer, camera, partialTick);
    }

    @Override
    public AABB getRenderBoundingBox(float partialTick) {
        return new AABB(cx, cy, cz, cx, cy, cz).inflate(radius + 0.5);
    }
}
