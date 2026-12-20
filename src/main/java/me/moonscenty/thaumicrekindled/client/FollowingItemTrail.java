package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.BubbleParticle;
import me.moonscenty.thaumicrekindled.client.particle.GenericParticle;
import me.moonscenty.thaumicrekindled.client.particle.LegacySheet;
import me.moonscenty.thaumicrekindled.client.particle.ParticleBudget;
import me.moonscenty.thaumicrekindled.entity.FollowingItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;

// the original's trail behind a following item: crucible bubbles, or FXSparkle in one of its colour types
public final class FollowingItemTrail {
    private static final int BUBBLE_COLOUR = 0x5454FF;
    private static final int SPARKLE_FIRST = 64;
    private static final int SPARKLE_EVERY = 6;

    private FollowingItemTrail() {
    }

    public static void leave(FollowingItem item) {
        if (!(item.level() instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        double x = item.xo + (random.nextFloat() - random.nextFloat()) * 0.125F;
        double y = item.yo + item.getBbHeight() / 2.0F + (random.nextFloat() - random.nextFloat()) * 0.125F;
        double z = item.zo + (random.nextFloat() - random.nextFloat()) * 0.125F;
        if (item.trail() == FollowingItem.BUBBLES) {
            Minecraft.getInstance().particleEngine.add(new BubbleParticle(level, x, y, z, BUBBLE_COLOUR, 1, 0.002,
                    BubbleParticle.Kind.BUBBLE));
            return;
        }
        if (random.nextInt(6) >= ParticleBudget.scale(2)) {
            return;
        }
        float[] colour = colour(item.trail(), random);
        float size = (random.nextFloat() * 0.5F + 0.5F) * 2.0F * 1.5F;
        Minecraft.getInstance().particleEngine.add(new GenericParticle(level, x, y, z, 0.0, 0.0, 0.0,
                LegacySheet.GLOW, 16)
                .lasts(3 * SPARKLE_EVERY)
                .colour(colour[0], colour[1], colour[2])
                .cells(SPARKLE_FIRST, 3, SPARKLE_EVERY)
                .bright()
                .size(size, size / (3 * SPARKLE_EVERY)));
    }

    private static float[] colour(int type, RandomSource random) {
        return switch (type) {
            case 0 -> new float[] {0.75F + random.nextFloat() * 0.25F, 0.25F + random.nextFloat() * 0.25F,
                    0.75F + random.nextFloat() * 0.25F};
            case 1 -> new float[] {0.5F + random.nextFloat() * 0.3F, 0.5F + random.nextFloat() * 0.3F, 0.2F};
            case 2 -> new float[] {0.2F, 0.2F, 0.7F + random.nextFloat() * 0.3F};
            case 4 -> new float[] {0.7F + random.nextFloat() * 0.3F, 0.2F, 0.2F};
            default -> new float[] {0.2F, 0.7F + random.nextFloat() * 0.3F, 0.2F};
        };
    }
}
