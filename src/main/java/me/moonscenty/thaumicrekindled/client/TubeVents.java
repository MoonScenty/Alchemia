package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.client.particle.VentParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;

// original ClientProxy.drawVentParticles
public final class TubeVents {
    private TubeVents() {
    }

    public static void puff(Level level, double x, double y, double z, double xd, double yd, double zd, int colour) {
        if (level instanceof ClientLevel client) {
            Minecraft.getInstance().particleEngine.add(new VentParticle(client, x, y, z, xd, yd, zd, colour));
        }
    }
}
