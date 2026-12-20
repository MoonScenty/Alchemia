package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.GlowWispParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public final class AuraEffects {


    private AuraEffects() {
    }

    public static void shimmerleaf(Level level, BlockPos pos, RandomSource random) {
        if (!(level instanceof ClientLevel client) || random.nextInt(3) != 0) {
            return;
        }
        float r = 0.3F + level.random.nextFloat() * 0.3F;
        float g = 0.7F + level.random.nextFloat() * 0.3F;
        float b = 0.7F + level.random.nextFloat() * 0.3F;
        add(new GlowWispParticle(client, pos.getX() + 0.5 + (random.nextFloat() - random.nextFloat()) * 0.1F,
                pos.getY() + 0.5 + (random.nextFloat() - random.nextFloat()) * 0.15F,
                pos.getZ() + 0.5 + (random.nextFloat() - random.nextFloat()) * 0.1F, 0.2F, r, g, b, false, 0.0F));
    }

    public static void vishroom(Level level, BlockPos pos, RandomSource random) {
        if (!(level instanceof ClientLevel client) || random.nextInt(3) != 0) {
            return;
        }
        add(new GlowWispParticle(client, pos.getX() + 0.5 + (random.nextFloat() - random.nextFloat()) * 0.4F,
                pos.getY() + 0.3, pos.getZ() + 0.5 + (random.nextFloat() - random.nextFloat()) * 0.4F,
                0.1F, 0.5F, 0.3F, 0.8F, true, 0.015F));
    }

    private static void add(Particle particle) {
        Minecraft.getInstance().particleEngine.add(particle);
    }
}
