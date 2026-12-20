package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.GenericParticle;
import me.moonscenty.thaumicrekindled.client.particle.LegacySheet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

public final class DeviceEffects {
    private DeviceEffects() {
    }

    // original TileFocalManipulator: a pale glint above the bench while it works
    public static void focalWork(Level world, BlockPos pos) {
        if (!(world instanceof ClientLevel level)) {
            return;
        }
        RandomSource random = level.random;
        float scale = 0.7F + random.nextFloat() * 0.4F;
        Minecraft.getInstance().particleEngine.add(new GenericParticle(level,
                pos.getX() + 0.5 + (random.nextFloat() - random.nextFloat()) * 0.3F,
                pos.getY() + 1.25 + (random.nextFloat() - random.nextFloat()) * 0.3F,
                pos.getZ() + 0.5 + (random.nextFloat() - random.nextFloat()) * 0.3F, 0.0, 0.0, 0.0,
                LegacySheet.GLOW, 16)
                .lasts(6 + random.nextInt(5))
                .colour(0.5F + random.nextFloat() * 0.4F, 1.0F - random.nextFloat() * 0.4F,
                        1.0F - random.nextFloat() * 0.4F)
                .opacity(0.8F, 0.8F)
                .cells(112, 9, 1)
                .size(scale, scale));
    }
}
