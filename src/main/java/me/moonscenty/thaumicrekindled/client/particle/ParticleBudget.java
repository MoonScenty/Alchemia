package me.moonscenty.thaumicrekindled.client.particle;

import net.minecraft.client.Minecraft;

public final class ParticleBudget {
    private ParticleBudget() {
    }

    // original visibleDistance: born beyond this of the viewer, half on fast graphics, they never show
    public static boolean outOfSight(double x, double y, double z, double fancy) {
        Minecraft client = Minecraft.getInstance();
        if (client.getCameraEntity() == null) {
            return false;
        }
        double sight = client.options.graphicsMode().get() == net.minecraft.client.GraphicsStatus.FAST
                ? fancy / 2.0 : fancy;
        return client.getCameraEntity().distanceToSqr(x, y, z) > sight * sight;
    }

    // original particleCount: none on minimal, the base on decreased, twice it on all
    public static int scale(int n) {
        return switch (Minecraft.getInstance().options.particles().get()) {
            case MINIMAL -> 0;
            case DECREASED -> n;
            case ALL -> n * 2;
        };
    }
}
