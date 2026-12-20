package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.GenericParticle;
import me.moonscenty.thaumicrekindled.client.particle.LegacySheet;
import me.moonscenty.thaumicrekindled.client.particle.ParticleBudget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

// ClientProxy.blockSparkle
public final class BlockSparkles {
    public static final int ANY_COLOUR = -1;

    private BlockSparkles() {
    }

    public static void at(net.minecraft.world.level.Level level, BlockPos pos, int colour, int count) {
        around((ClientLevel) level, pos, colour, count);
    }

    public static void around(ClientLevel level, BlockPos pos, int colour, int count) {
        RandomSource random = level.random;
        float r = (colour >> 16 & 0xFF) / 255.0F;
        float g = (colour >> 8 & 0xFF) / 255.0F;
        float b = (colour & 0xFF) / 255.0F;
        for (int i = 0; i < ParticleBudget.scale(count); i++) {
            if (colour == ANY_COLOUR) {
                r = 0.33F + random.nextFloat() * 0.67F;
                g = 0.33F + random.nextFloat() * 0.67F;
                b = 0.33F + random.nextFloat() * 0.67F;
            }
            float scale = 0.7F + random.nextFloat() * 0.4F;
            Minecraft.getInstance().particleEngine.add(new GenericParticle(level,
                    pos.getX() - 0.1F + random.nextFloat() * 1.2F, pos.getY() - 0.1F + random.nextFloat() * 1.2F,
                    pos.getZ() - 0.1F + random.nextFloat() * 1.2F, 0.0, random.nextFloat() * 0.02, 0.0,
                    LegacySheet.GLOW, 16)
                    .lasts(5 + random.nextInt(8))
                    .colour(jitter(random, r), jitter(random, g), jitter(random, b))
                    .opacity(0.9F, 0.9F)
                    .cells(112, 9, 1)
                    .size(scale, scale)
                    .waits(random.nextInt(10)));
        }
    }

    private static float jitter(RandomSource random, float band) {
        return Mth.clamp(band - 0.2F + random.nextFloat() * 0.4F, 0.0F, 1.0F);
    }
}
