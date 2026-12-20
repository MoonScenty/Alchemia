package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.GenericParticle;
import me.moonscenty.thaumicrekindled.client.particle.LegacySheet;
import me.moonscenty.thaumicrekindled.client.particle.ParticleBudget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public final class CrystalSparks {
    private CrystalSparks() {
    }

    // original BlockCrystal.randomDisplayTick: one FXSpark
    public static void spark(Level level, BlockPos pos, int colour) {
        if (!(level instanceof ClientLevel client)) {
            return;
        }
        RandomSource random = level.random;
        float scale = (0.2F + random.nextFloat() * 0.1F) * 10.0F;
        Minecraft.getInstance().particleEngine.add(new GenericParticle(client,
                pos.getX() + 0.3 + random.nextFloat() * 0.4F, pos.getY() + 0.3 + random.nextFloat() * 0.4F,
                pos.getZ() + 0.3 + random.nextFloat() * 0.4F, 0.0, 0.0, 0.0, LegacySheet.SPARKS, 8)
                .lasts(5 + random.nextInt(5))
                .colour((colour >> 16 & 0xFF) / 255.0F, (colour >> 8 & 0xFF) / 255.0F, (colour & 0xFF) / 255.0F)
                .opacity(0.8F, 0.8F)
                .cells(random.nextInt(3) * 8, 8, 1)
                .size(scale, scale));
    }

    // original FXSpark at a point, of a given size and colour
    public static void spark(Level level, double x, double y, double z, float size, float r, float g, float b,
            float alpha) {
        if (!(level instanceof ClientLevel client)) {
            return;
        }
        RandomSource random = level.random;
        float scale = size * 10.0F;
        Minecraft.getInstance().particleEngine.add(new GenericParticle(client, x, y, z, 0.0, 0.0, 0.0,
                LegacySheet.SPARKS, 8)
                .lasts(5 + random.nextInt(5))
                .colour(r, g, b)
                .opacity(alpha, alpha)
                .cells(random.nextInt(3) * 8, 8, 1)
                .size(scale, scale));
    }

    // original UtilsFX.infusedStoneSparkle: FXSparkle in one of its colour types
    public static void sparkle(ClientLevel level, BlockPos pos, int type) {
        RandomSource random = level.random;
        for (int i = 0; i < ParticleBudget.scale(3); i++) {
            int every = 3 + random.nextInt(3);
            float scale = (random.nextFloat() * 0.5F + 0.5F) * 2.0F * 1.75F;
            float[] rgb = colour(random, type);
            Minecraft.getInstance().particleEngine.add(new GenericParticle(level, pos.getX() + random.nextFloat(),
                    pos.getY() + random.nextFloat(), pos.getZ() + random.nextFloat(), 0.0, 0.0, 0.0,
                    type == 5 ? LegacySheet.COVER : LegacySheet.GLOW, 16)
                    .lasts(3 * every)
                    .colour(rgb[0], rgb[1], rgb[2])
                    .cells(64, 4, every)
                    .loops()
                    .slows(0.908)
                    .falls(0.1F)
                    .bright()
                    .size(scale, scale / (3 * every)));
        }
    }

    // original ClientProxy.sparkle(x, y, z, size, type, gravity): one FXSparkle that passes through blocks
    public static void sparkle(ClientLevel level, double x, double y, double z, float size, int type, float gravity) {
        RandomSource random = level.random;
        if (random.nextInt(6) >= ParticleBudget.scale(2)) {
            return;
        }
        int every = 6;
        float scale = (random.nextFloat() * 0.5F + 0.5F) * 2.0F * size;
        float[] rgb = colour(random, type);
        Minecraft.getInstance().particleEngine.add(new GenericParticle(level, x, y, z, 0.0, 0.0, 0.0,
                LegacySheet.GLOW, 16)
                .lasts(3 * every)
                .colour(rgb[0], rgb[1], rgb[2])
                .cells(64, 4, every)
                .loops()
                .slows(0.908)
                .falls(gravity)
                .bright()
                .size(scale, scale / (3 * every)));
    }

    // original FXSparkle with somewhere to go: the way spread over its life, slowing as it goes
    public static void drift(ClientLevel level, double x, double y, double z, double toX, double toY, double toZ,
            float size, int type, int every, float gravity) {
        drift(level, x, y, z, toX, toY, toZ, size, colour(level.random, type), every, gravity);
    }

    public static void drift(ClientLevel level, double x, double y, double z, double toX, double toY, double toZ,
            float size, float[] rgb, int every, float gravity) {
        RandomSource random = level.random;
        int life = 3 * every;
        float scale = (random.nextFloat() * 0.5F + 0.5F) * 2.0F * size;
        Minecraft.getInstance().particleEngine.add(new GenericParticle(level, x, y, z, (toX - x) / life,
                (toY - y) / life, (toZ - z) / life, LegacySheet.GLOW, 16)
                .lasts(life)
                .colour(rgb[0], rgb[1], rgb[2])
                .cells(64, 4, every)
                .loops()
                .slows(0.908)
                .falls(gravity)
                .bright()
                .size(scale, scale / life));
    }

    // original FXSparkle colour types
    private static float[] colour(RandomSource random, int type) {
        return switch (type) {
            case 1 -> new float[] {0.5F + random.nextFloat() * 0.3F, 0.5F + random.nextFloat() * 0.3F, 0.2F};
            case 2 -> new float[] {0.2F, 0.2F, 0.7F + random.nextFloat() * 0.3F};
            case 3 -> new float[] {0.2F, 0.7F + random.nextFloat() * 0.3F, 0.2F};
            case 4 -> new float[] {0.7F + random.nextFloat() * 0.3F, 0.2F, 0.2F};
            case 5 -> new float[] {random.nextFloat() * 0.1F, random.nextFloat() * 0.1F, random.nextFloat() * 0.1F};
            case 6 -> new float[] {0.8F + random.nextFloat() * 0.2F, 0.8F + random.nextFloat() * 0.2F,
                0.8F + random.nextFloat() * 0.2F};
            default -> new float[] {0.75F + random.nextFloat() * 0.25F, 0.25F + random.nextFloat() * 0.25F,
                0.75F + random.nextFloat() * 0.25F};
        };
    }
}
