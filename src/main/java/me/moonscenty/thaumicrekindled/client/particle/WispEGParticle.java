package me.moonscenty.thaumicrekindled.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

// TC4 FXWispEG: dark smoke shed by eldritch guardians, carried along while airborne
public class WispEGParticle extends LegacyParticle {
    private final Entity target;

    public WispEGParticle(ClientLevel level, double x, double y, double z, Entity target) {
        super(level, x, y, z, LegacySheet.COVER);
        this.target = target;
        xd = random.nextGaussian() * 0.03;
        yd = -0.05;
        zd = random.nextGaussian() * 0.03;
        gravity = 0.0F;
        hasPhysics = true;
        quadSize = 0.5F * (random.nextFloat() * 0.5F + 0.5F) * 2.0F * 0.4F;
        lifetime = (int) (40.0 / (Math.random() * 0.3 + 0.7));
        setSize(0.01F, 0.01F);
        rCol = random.nextFloat() * 0.05F;
        gCol = random.nextFloat() * 0.05F;
        bCol = random.nextFloat() * 0.05F;
        numbered(48, CELLS);
        if (ParticleBudget.outOfSight(x, y, z, 50)) {
            remove();
        }
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (target != null && !onGround) {
            setPos(x + target.getX() - target.xo, y, z + target.getZ() - target.zo);
        }
        move(xd, yd, zd);
        xd *= 0.98F;
        yd *= 0.98F;
        zd *= 0.98F;
        if (onGround) {
            xd *= 0.85F;
            zd *= 0.85F;
        }
        if (age++ >= lifetime) {
            remove();
            return;
        }
        numbered(48 + age % 13, CELLS);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        float near = (float) (1.0 - Math.min(1024.0, camera.getPosition().distanceToSqr(x, y, z)) / 1024.0);
        alpha = 0.2F * (1.0F - age / (float) lifetime) * near;
        super.render(buffer, camera, partialTick);
    }

    @Override
    protected int getLightColor(float partialTick) {
        return FULL_BRIGHT;
    }
}
