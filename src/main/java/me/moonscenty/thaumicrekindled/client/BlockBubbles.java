package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.BubbleParticle;
import me.moonscenty.thaumicrekindled.client.particle.ParticleBudget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

// original's PacketFXBlockBubble: crucible bubbles up the four sides of a block
public final class BlockBubbles {
    private BlockBubbles() {
    }

    public static void around(BlockPos at, int colour) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        var random = level.random;
        for (int i = 0; i < ParticleBudget.scale(1); i++) {
            bubble(level, at.getX(), at.getY() + random.nextFloat(), at.getZ() + random.nextFloat(), colour);
            bubble(level, at.getX() + 1, at.getY() + random.nextFloat(), at.getZ() + random.nextFloat(), colour);
            bubble(level, at.getX() + random.nextFloat(), at.getY() + random.nextFloat(), at.getZ(), colour);
            bubble(level, at.getX() + random.nextFloat(), at.getY() + random.nextFloat(), at.getZ() + 1, colour);
        }
    }

    public static void bubble(net.minecraft.world.level.Level level, double x, double y, double z, int colour) {
        Minecraft.getInstance().particleEngine.add(new BubbleParticle((ClientLevel) level, x, y, z, colour, 1, 0.002,
                BubbleParticle.Kind.BUBBLE));
    }

    // original fluids: a faint FXBubble of age 0
    public static void faint(net.minecraft.world.level.Level level, double x, double y, double z, int colour) {
        Minecraft.getInstance().particleEngine.add(new BubbleParticle((ClientLevel) level, x, y, z, colour, 0, 0.002,
                BubbleParticle.Kind.BUBBLE).faint(0.25F));
    }
}
