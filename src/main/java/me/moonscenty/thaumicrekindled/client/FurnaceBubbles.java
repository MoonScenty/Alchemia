package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.SlimyBubbleParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

// original BlockAlchemyFurnace.randomDisplayTick: purple slurry bubbling in the vat and up one tank
public final class FurnaceBubbles {
    private FurnaceBubbles() {
    }

    public static void rise(Level level, BlockPos pos, RandomSource random) {
        ClientLevel client = (ClientLevel) level;
        add(client, pos.getX() + random.nextFloat(), pos.getY() + 1, pos.getZ() + random.nextFloat(), random);
        int q = random.nextInt(2);
        int w = random.nextInt(2);
        add(client, pos.getX() - 0.6 + random.nextFloat() * 0.2 + q * 2, pos.getY() + 2,
                pos.getZ() - 0.6 + random.nextFloat() * 0.2 + w * 2, random);
    }

    private static void add(ClientLevel level, double x, double y, double z, RandomSource random) {
        Minecraft.getInstance().particleEngine.add(new SlimyBubbleParticle(level, x, y, z,
                0.06F + random.nextFloat() * 0.06F, 0.6F - random.nextFloat() * 0.2F, 0.0F,
                0.6F + random.nextFloat() * 0.2F, 0.8F));
    }
}
