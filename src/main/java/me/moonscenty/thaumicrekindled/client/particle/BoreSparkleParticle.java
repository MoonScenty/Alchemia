package me.moonscenty.thaumicrekindled.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;

// original FXBoreSparkle: a spark drawn towards a point, quickening and shrinking near it
public class BoreSparkleParticle extends LegacyParticle {
    private static final int ROW = 4;
    private final double targetX;
    private final double targetY;
    private final double targetZ;
    private float scale;

    public BoreSparkleParticle(ClientLevel level, double x, double y, double z, double tx, double ty, double tz,
            float r, float g, float b) {
        super(level, x, y, z, LegacySheet.GLOW);
        if (ParticleBudget.outOfSight(x, y, z, 64)) {
            remove();
        }
        targetX = tx;
        targetY = ty;
        targetZ = tz;
        rCol = r;
        gCol = g;
        bCol = b;
        scale = random.nextFloat() * 0.5F + 0.5F;
        double dx = tx - x;
        double dy = ty - y;
        double dz = tz - z;
        int base = Math.max(1, (int) (Math.sqrt(dx * dx + dy * dy + dz * dz) * 3.0));
        lifetime = base / 2 + random.nextInt(base);
        xd = random.nextGaussian() * 0.01F;
        yd = random.nextGaussian() * 0.01F;
        zd = random.nextGaussian() * 0.01F;
        gravity = 0.0F;
        hasPhysics = true;
        var viewer = Minecraft.getInstance().getCameraEntity();
        int seen = Minecraft.getInstance().options.graphicsMode().get().getId() > 0 ? 64 : 32;
        if (viewer != null && viewer.distanceToSqr(x, y, z) > seen * seen) {
            lifetime = 0;
        }
        frame();
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime || Mth.floor(x) == Mth.floor(targetX) && Mth.floor(y) == Mth.floor(targetY)
                && Mth.floor(z) == Mth.floor(targetZ)) {
            remove();
            return;
        }
        move(xd, yd, zd);
        xd *= 0.985;
        yd *= 0.985;
        zd *= 0.985;
        double dx = targetX - x;
        double dy = targetY - y;
        double dz = targetZ - z;
        double pull = 0.3;
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (far < 4.0) {
            scale *= 0.9F;
            pull = 0.6;
        }
        xd = Mth.clamp(xd + dx / far * pull, -0.35, 0.35);
        yd = Mth.clamp(yd + dy / far * pull, -0.35, 0.35);
        zd = Mth.clamp(zd + dz / far * pull, -0.35, 0.35);
        frame();
    }

    private void frame() {
        cell(age % 4, ROW);
        quadSize = 0.1F * scale * (Mth.sin(age / 3.0F) * 0.5F + 1.0F);
    }

    @Override
    protected int getLightColor(float partial) {
        return FULL_BRIGHT;
    }
}
