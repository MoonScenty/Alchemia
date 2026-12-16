package me.moonscenty.alchemia.client;

import me.moonscenty.alchemia.client.particle.GenericParticle;
import me.moonscenty.alchemia.client.particle.LegacySheet;
import me.moonscenty.alchemia.client.particle.ParticleBudget;
import me.moonscenty.alchemia.entity.EldritchGuardian;
import me.moonscenty.alchemia.entity.EldritchOrb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class EldritchEffects {
    private static final int WISP_CELLS = 48;
    private static final int WISP_FRAMES = 13;

    private EldritchEffects() {
    }

    public static void smoke(EldritchGuardian guardian) {
        shed(guardian, 0.22);
    }

    // original ClientProxy.wispFXEG
    private static void shed(net.minecraft.world.entity.Entity from, double height) {
        if (!(from.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        double x = from.getX() + (random.nextFloat() - random.nextFloat()) * 0.2F;
        double z = from.getZ() + (random.nextFloat() - random.nextFloat()) * 0.2F;
        for (int i = 0; i < ParticleBudget.scale(1); i++) {
            Minecraft.getInstance().particleEngine.add(new me.moonscenty.alchemia.client.particle.WispEGParticle(level,
                    x, from.getY() + height * from.getBbHeight(), z, from));
        }
    }

    // original blockRunes
    public static void rune(net.minecraft.world.level.Level world, double x, double y, double z, float r, float g,
            float b, int ticks) {
        rune(world, x, y, z, r, g, b, ticks, 0.0F);
    }

    public static void rune(net.minecraft.world.level.Level world, double x, double y, double z, float r, float g,
            float b, int ticks, float gravity) {
        if (world instanceof ClientLevel level) {
            Minecraft.getInstance().particleEngine.add(
                    new me.moonscenty.alchemia.client.particle.RuneParticle(level, x, y, z, r, g, b, ticks)
                            .falling(gravity));
        }
    }

    public static void obeliskWisp(net.minecraft.world.level.Level world, net.minecraft.core.BlockPos pos,
            net.minecraft.world.entity.LivingEntity kept) {
        if (!(world instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 1.0 + random.nextFloat() * 3.0;
        double z = pos.getZ() + 0.5;
        int lasts = 20 + random.nextInt(10);
        double tx = kept.getX();
        double ty = kept.getY() + kept.getBbHeight() / 2.0;
        double tz = kept.getZ();
        float shade = random.nextFloat() * 0.1F;
        Minecraft.getInstance().particleEngine.add(new GenericParticle(level, x, y, z, (tx - x) / lasts,
                (ty - y) / lasts, (tz - z) / lasts, LegacySheet.COVER, 16)
                .lasts(lasts)
                .colour(shade, shade, shade)
                .opacity(0.5F, 0.0F)
                .cells(WISP_CELLS, WISP_FRAMES, 1)
                .loops()
                .size(1.0F, 0.2F));
    }

    public static void wardenWisp(me.moonscenty.alchemia.entity.boss.EldritchWarden warden) {
        shed(warden, 0.25);
    }

    public static void wardenRise(me.moonscenty.alchemia.entity.boss.EldritchWarden warden) {
        if (!(warden.level() instanceof ClientLevel level)) {
            return;
        }
        float risen = Math.max(1.0F, warden.getBbHeight()
                * ((me.moonscenty.alchemia.entity.boss.EldritchWarden.RISING - warden.spawnTimer())
                        / (float) me.moonscenty.alchemia.entity.boss.EldritchWarden.RISING));
        double foot = warden.getBoundingBox().minY;
        for (int i = 0; i < 33; i++) {
            smokeSpiral(level, warden.getX(), foot + risen / 2.0F, warden.getZ(), risen, level.random.nextInt(360),
                    Mth.floor(foot) - 1, 0x22112F);
        }
    }

    // original ItemElementalSword.onUsingTick: pale smoke wound round the holder, puffs along the ground
    public static void zephyr(net.minecraft.world.entity.LivingEntity holder) {
        if (!(holder.level() instanceof ClientLevel level)) {
            return;
        }
        double foot = holder.getBoundingBox().minY;
        int floor = holder.onGround() ? Mth.floor(foot) : (int) (foot - 2.0);
        for (int i = 0; i < 5; i++) {
            smokeSpiral(level, holder.getX(), foot + holder.getBbHeight() / 2.0F, holder.getZ(), 1.5F,
                    level.random.nextInt(360), floor, 0xDDDDDD);
        }
        if (holder.onGround()) {
            float turn = level.random.nextFloat() * 360.0F * Mth.DEG_TO_RAD;
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, holder.getX(), foot + 0.1F,
                    holder.getZ(), -Mth.sin(turn) / 5.0F, 0.0, Mth.cos(turn) / 5.0F);
        }
    }

    // original ClientProxy.smokeSpiral
    public static void smokeSpiral(ClientLevel level, double x, double y, double z, float radius, int start, int floor,
            int colour) {
        Minecraft.getInstance().particleEngine.add(new me.moonscenty.alchemia.client.particle.SmokeSpiralParticle(level,
                x, y, z, radius, start, floor, colour));
    }

    public static void golemNeck(me.moonscenty.alchemia.entity.boss.EldritchGolem golem) {
        if (!(golem.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        float body = -golem.yBodyRot * Mth.DEG_TO_RAD - Mth.PI;
        double nx = Mth.sin(body) * -1.0;
        double nz = Mth.cos(body) * -1.0;
        double neckY = golem.getY() + 3.33 - 0.75;
        Minecraft.getInstance().particleEngine.add(new me.moonscenty.alchemia.client.particle.VentParticle(level,
                golem.getX() + nx * 0.66, neckY, golem.getZ() + nz * 0.66, 0.0, 0.001, 0.0, 0x555555).scaled(4.0F));
        if (random.nextInt(20) == 0) {
            float a = (random.nextFloat() - random.nextFloat()) / 2.0F;
            float b = (random.nextFloat() - random.nextFloat()) / 2.0F;
            // original proxy.spark: an FXSpark of size 0.3
            CrystalSparks.spark(level, golem.getX() + nx + a, neckY + 0.5, golem.getZ() + nz + b, 0.3F,
                    0.65F + random.nextFloat() * 0.1F, 1.0F, 1.0F, 0.8F);
        }
        if (golem.arcing > 0) {
            arc(level, golem.getX(), golem.getY() + golem.getBbHeight() / 2.0, golem.getZ(),
                    golem.arcTo.getX() + 0.5, golem.arcTo.getY() + 1.0, golem.arcTo.getZ() + 0.5,
                    0.65F + random.nextFloat() * 0.1F, 1.0F, 1.0F, 1.0F - golem.arcing / 10.0F);
            golem.arcing--;
        }
    }

    public static void blockArc(me.moonscenty.alchemia.network.BlockArc arc) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        net.minecraft.world.entity.Entity to = level.getEntity(arc.to());
        if (to == null) {
            return;
        }
        arc(level, to.getX(), to.getY() + to.getBbHeight() / 2.0, to.getZ(), arc.from().getX() + 0.5,
                arc.from().getY() + 1.0, arc.from().getZ() + 0.5, arc.r(), arc.g(), arc.b(), 0.5F);
    }

    public static void arc(ClientLevel level, double x, double y, double z, double tx, double ty, double tz,
            float r, float g, float b, float height) {
        // original ClientProxy.arcLightning
        CrystalSparks.drift(level, tx, ty, tz, tx, ty, tz, 3.0F, new float[] {r, g, b}, 2, 0.0F);
        Minecraft.getInstance().particleEngine.add(new me.moonscenty.alchemia.client.particle.ArcParticle(level, x, y,
                z, tx, ty, tz, r, g, b, height));
    }

    public static void deathBubble(net.minecraft.world.level.Level world, net.minecraft.core.BlockPos pos, int meta,
            RandomSource random) {
        if (!(world instanceof ClientLevel level)) {
            return;
        }
        // original BlockFluidDeath: a slimy bubble each display tick
        float size = 0.075F + random.nextFloat() * 0.075F;
        Minecraft.getInstance().particleEngine.add(new me.moonscenty.alchemia.client.particle.SlimyBubbleParticle(level,
                pos.getX() + random.nextFloat(), pos.getY() + 0.1F + 0.225F * meta,
                pos.getZ() + random.nextFloat(), size, 0.3F - random.nextFloat() * 0.1F, 0.0F,
                0.4F + random.nextFloat() * 0.1F, 0.8F));
    }

    public static void vent(net.minecraft.world.level.Level world, net.minecraft.core.BlockPos pos,
            net.minecraft.core.Direction facing) {
        if (!(world instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        float jx = 0.15F - random.nextFloat() * 0.3F;
        float jy = 0.15F - random.nextFloat() * 0.3F;
        float jz = 0.15F - random.nextFloat() * 0.3F;
        float vx = 0.1F - random.nextFloat() * 0.2F;
        float vy = 0.1F - random.nextFloat() * 0.2F;
        float vz = 0.1F - random.nextFloat() * 0.2F;
        Minecraft.getInstance().particleEngine.add(new me.moonscenty.alchemia.client.particle.VentParticle(level,
                pos.getX() + 0.5 + jx + facing.getStepX() / 2.1F, pos.getY() + 0.5 + jy + facing.getStepY() / 2.1F,
                pos.getZ() + 0.5 + jz + facing.getStepZ() / 2.1F, facing.getStepX() / 3.0F + vx,
                facing.getStepY() / 3.0F + vy, facing.getStepZ() / 3.0F + vz, 0x9988AA).scaled(2.0F));
    }

    public static void voidDraw(net.minecraft.world.level.Level world, net.minecraft.core.BlockPos from,
            net.minecraft.core.BlockPos to) {
        if (!(world instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        double x = from.getX() + random.nextFloat();
        double y = from.getY() + random.nextFloat();
        double z = from.getZ() + random.nextFloat();
        double tx = to.getX() + 0.5;
        double ty = to.getY() + 0.5;
        double tz = to.getZ() + 0.5;
        int lasts = 20 + (int) Math.sqrt(from.distSqr(to)) * 4;
        Minecraft.getInstance().particleEngine.add(new GenericParticle(level, x, y, z, (tx - x) / lasts,
                (ty - y) / lasts, (tz - z) / lasts, LegacySheet.COVER, 16)
                .lasts(lasts)
                .colour(0.0F, 0.0F, 0.0F)
                .opacity(0.4F, 0.4F)
                .cells(48, 14, 1)
                .loops()
                .size(3.0F, 3.0F));
        if (random.nextInt(33) == 0) {
            level.playLocalSound(from, me.moonscenty.alchemia.registry.ModSounds.WIND.get(),
                    net.minecraft.sounds.SoundSource.AMBIENT, 0.33F, 1.0F, false);
        }
    }

    public static void burst(EldritchOrb orb) {
        if (!(orb.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = orb.getRandom();
        for (int i = 0; i < 30; i++) {
            float fx = (random.nextFloat() - random.nextFloat()) * 0.3F;
            float fy = (random.nextFloat() - random.nextFloat()) * 0.3F;
            float fz = (random.nextFloat() - random.nextFloat()) * 0.3F;
            int lasts = (int) (36 / (random.nextFloat() * 0.3F + 0.7F));
            float shade = random.nextFloat() * 0.1F;
            Minecraft.getInstance().particleEngine.add(new GenericParticle(level, orb.getX() + fx,
                    orb.getY() + fy, orb.getZ() + fz, fx * 7.0 / lasts, fy * 7.0 / lasts, fz * 7.0 / lasts,
                    LegacySheet.COVER, 16)
                    .lasts(lasts)
                    .colour(shade, shade, shade)
                    .opacity(0.75F, 0.75F)
                    .cells(WISP_CELLS, WISP_FRAMES, 1)
                    .loops()
                    .size(3.0F, 0.0F));
        }
    }
}
