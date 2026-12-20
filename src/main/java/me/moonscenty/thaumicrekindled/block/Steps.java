package me.moonscenty.thaumicrekindled.block;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class Steps {
    private Steps() {
    }

    // original onEntityWalking: once per footstep, never for sneaking players or riders
    public static boolean takesStep(Entity entity) {
        if (entity.isPassenger() || entity instanceof Player && entity.isShiftKeyDown()) {
            return false;
        }
        float moved = (float) Math.sqrt(Mth.square(entity.getX() - entity.xo) + Mth.square(entity.getZ() - entity.zo)) * 0.6F;
        return moved > 0.0F && Mth.floor(entity.moveDist + moved) > Mth.floor(entity.moveDist);
    }
}
