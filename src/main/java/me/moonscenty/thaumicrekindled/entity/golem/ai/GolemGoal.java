package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.EnumSet;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;

/** A golem task holding move and look, as the original's mutex 3, updated every tick. */
public abstract class GolemGoal extends Goal {
    protected final Golem golem;
    protected int countChest;
    @Nullable
    protected BlockPos opened;

    protected GolemGoal(Golem golem) {
        this.golem = golem;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    protected boolean idle() {
        return golem.getNavigation().isDone();
    }

    // original: no farther than 5 squared from the middle of home
    protected boolean nearHome() {
        BlockPos home = golem.home();
        return golem.distanceToSqr(home.getX() + 0.5, home.getY() + 0.5, home.getZ() + 0.5) <= 5.0;
    }

    protected void openChest(BlockPos pos) {
        GolemStacks.open(golem.level(), pos);
        countChest = 5;
        opened = pos;
    }

    @Override
    public void stop() {
        if (opened != null) {
            GolemStacks.close(golem.level(), opened);
            opened = null;
        }
    }
}
