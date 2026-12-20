package me.moonscenty.thaumicrekindled.gametest;

import net.minecraft.world.entity.Entity;

final class GameTestSteps {
    private GameTestSteps() {
    }

    // as if the entity had just walked far enough this tick to take a footstep
    static void stride(Entity entity) {
        entity.xo = entity.getX() - 2.0;
        entity.zo = entity.getZ();
        entity.moveDist = 0.5F;
    }
}
