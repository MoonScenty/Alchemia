package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.GlowWispParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

// original EntityAlumentum and EntityPechBlast: wispFX2 and sparkle trails, the blast's wispFX3 burst
public final class ProjectileEffects {
    // original EntityPrimalOrb: a small wisp of a random primal colour each tick
    public static void primalTrail(Entity orb) {
        if (!(orb.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        add(GlowWispParticle.ofType(level, orb.getX() + off(random, 0.2F), orb.getY() + off(random, 0.2F),
                orb.getZ() + off(random, 0.2F), 0.1F, random.nextInt(6), true, 0.0F).passes());
    }

    // original: six wisps of each primal colour flung outward on impact
    public static void primalBurst(Entity orb) {
        if (!(orb.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        for (int a = 0; a < 6; a++) {
            for (int type = 0; type < 6; type++) {
                float fx = off(random, 0.5F);
                float fy = off(random, 0.5F);
                float fz = off(random, 0.5F);
                add(GlowWispParticle.ofType(level, orb.getX() + fx, orb.getY() + fy, orb.getZ() + fz, 0.4F, type,
                        true, 0.05F).towards(orb.getX() + fx * 10.0F, orb.getY() + fy * 10.0F,
                                orb.getZ() + fz * 10.0F));
            }
        }
    }

    // original EntityFrostShard: sparkles about a frosty shard, one for each step of frost
    public static void frostTrail(Entity shard, float hurts, int frosty) {
        if (!(shard.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        float s = hurts / 10.0F;
        for (int i = 0; i < frosty; i++) {
            CrystalSparks.sparkle(level, shard.getX() - s + random.nextFloat() * s * 2.0F,
                    shard.getY() - s + random.nextFloat() * s * 2.0F,
                    shard.getZ() - s + random.nextFloat() * s * 2.0F, 0.4F, 6, 0.005F);
        }
    }

    // original: crumbs of the block struck, or of the shard itself when state is null
    public static void cracks(Entity shard, @javax.annotation.Nullable net.minecraft.world.level.block.state.BlockState state,
            int count) {
        if (!(shard.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        for (int i = 0; i < count; i++) {
            double xd = 4.0 * (random.nextFloat() - 0.5);
            double zd = (random.nextFloat() - 0.5) * 4.0;
            if (state == null) {
                add(new me.moonscenty.thaumicrekindled.client.particle.ShardCrackParticle(level, shard.getX(), shard.getY(),
                        shard.getZ(), xd, 0.5, zd));
            } else {
                level.addParticle(new net.minecraft.core.particles.BlockParticleOption(
                        net.minecraft.core.particles.ParticleTypes.BLOCK, state), shard.getX(), shard.getY(),
                        shard.getZ(), xd, 0.5, zd);
            }
        }
    }

    private ProjectileEffects() {
    }

    public static void alumentum(Entity thrown) {
        trail(thrown, 0.3F, 5, 5, 6);
    }

    public static void pechBlast(Entity blast) {
        trail(blast, 0.2F, 3, 2, 5);
    }

    private static void trail(Entity thrown, float spread, int near, int between, int sparkle) {
        if (!(thrown.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        for (int a = 0; a < 3; a++) {
            add(GlowWispParticle.ofType(level, thrown.getX() + off(random, spread), thrown.getY() + off(random, spread),
                    thrown.getZ() + off(random, spread), 0.3F, near, true, 0.02F).passes());
            add(GlowWispParticle.ofType(level, (thrown.getX() + thrown.xo) / 2.0 + off(random, spread),
                    (thrown.getY() + thrown.yo) / 2.0 + off(random, spread),
                    (thrown.getZ() + thrown.zo) / 2.0 + off(random, spread), 0.3F, between, true, 0.02F).passes());
            CrystalSparks.sparkle(level, thrown.getX() + off(random, 0.1F), thrown.getY() + off(random, 0.1F),
                    thrown.getZ() + off(random, 0.1F), 1.5F, sparkle, 0.0F);
        }
    }

    public static void pechBurst(Entity blast) {
        if (!(blast.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        for (int a = 0; a < 9; a++) {
            for (int type : new int[] {3, 2, 0}) {
                float fx = off(random, 0.3F);
                float fy = off(random, 0.3F);
                float fz = off(random, 0.3F);
                add(GlowWispParticle.ofType(level, blast.getX() + fx, blast.getY() + fy, blast.getZ() + fz, 0.3F,
                        type, true, 0.02F).towards(blast.getX() + fx * 8.0F, blast.getY() + fy * 8.0F,
                        blast.getZ() + fz * 8.0F));
            }
        }
    }

    // original EntityExplosiveOrb: a puff of smoke, frames 151 on, where it just was
    public static void fireballSmoke(Entity orb) {
        if (!(orb.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        float scale = 2.0F + random.nextFloat();
        add(new me.moonscenty.thaumicrekindled.client.particle.GenericParticle(level, orb.xo + off(random, 0.3F),
                orb.yo + off(random, 0.3F), orb.zo + off(random, 0.3F), 0.0, 0.0, 0.0,
                me.moonscenty.thaumicrekindled.client.particle.LegacySheet.GLOW, 16)
                .lasts(7 + random.nextInt(5))
                .colour(1.0F, 1.0F, 1.0F)
                .opacity(0.8F, 0.8F)
                .cells(151, 9, 1)
                .size(scale, scale));
    }

    private static float off(RandomSource random, float by) {
        return (random.nextFloat() - random.nextFloat()) * by;
    }

    private static void add(net.minecraft.client.particle.Particle particle) {
        Minecraft.getInstance().particleEngine.add(particle);
    }
}
