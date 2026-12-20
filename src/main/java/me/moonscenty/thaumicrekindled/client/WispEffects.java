package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.GlowWispParticle;
import me.moonscenty.thaumicrekindled.entity.Wisp;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.RandomSource;

public final class WispEffects {
    private WispEffects() {
    }

    public static void trail(Wisp wisp) {
        if (!(wisp.level() instanceof ClientLevel level)) {
            return;
        }
        int colour = wisp.aspect() == null ? 0xFFFFFF : wisp.aspect().value().color();
        RandomSource random = wisp.getRandom();
        Minecraft.getInstance().particleEngine.add(new GlowWispParticle(level,
                wisp.getX() + (random.nextFloat() - random.nextFloat()) * 0.7F,
                wisp.getY() + 0.45F + (random.nextFloat() - random.nextFloat()) * 0.7F,
                wisp.getZ() + (random.nextFloat() - random.nextFloat()) * 0.7F, 0.1F,
                (colour >> 16 & 0xFF) / 255.0F, (colour >> 8 & 0xFF) / 255.0F, (colour & 0xFF) / 255.0F, false,
                0.0F));
    }

    // original: FXBurst at the wisp's middle
    public static void burst(Wisp wisp) {
        if (wisp.level() instanceof ClientLevel level) {
            NodeEffects.burst(level, wisp.getX(), wisp.getY() + 0.45, wisp.getZ(), 1.0F);
        }
    }

    public static void zap(me.moonscenty.thaumicrekindled.network.WispZap zap) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        var wisp = level.getEntity(zap.wisp());
        var target = level.getEntity(zap.target());
        if (wisp != null && target != null) {
            me.moonscenty.thaumicrekindled.client.particle.LightningBolt.entityBolt(level, wisp, target);
        }
    }
}
