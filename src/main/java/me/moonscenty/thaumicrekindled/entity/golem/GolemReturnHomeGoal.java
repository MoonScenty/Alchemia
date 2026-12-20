package me.moonscenty.thaumicrekindled.entity.golem;

import java.util.EnumSet;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/** Original's AIReturnHome: walks back to within reach of home, wiggling free when stuck. */
public class GolemReturnHomeGoal extends Goal {
    private final Golem golem;
    private int pathingDelay;
    private int pathingDelayStep = 5;
    private int count;
    private BlockPos last = BlockPos.ZERO;

    public GolemReturnHomeGoal(Golem golem) {
        this.golem = golem;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean atHome() {
        return golem.distanceToSqr(golem.homeCentre()) < 3.0;
    }

    @Override
    public boolean canUse() {
        if (pathingDelay > 0) {
            pathingDelay--;
        }
        return pathingDelay <= 0 && !atHome();
    }

    @Override
    public boolean canContinueToUse() {
        return pathingDelay <= 0 && count > 0 && !golem.getNavigation().isDone() && !atHome();
    }

    // original updateTask ran every tick; its counters are in ticks
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        count = 20;
        last = golem.blockPosition();
        Vec3 home = golem.homeCentre();
        walkTo(home.x, home.y, home.z);
    }

    @Override
    public void tick() {
        count--;
        if (count == 0 && last.equals(golem.blockPosition())) {
            Vec3 nudge = DefaultRandomPos.getPos(golem, 2, 1);
            if (nudge != null) {
                count = 20;
                walkTo(nudge.x + 0.5, nudge.y + 0.5, nudge.z + 0.5);
            }
        }
    }

    private void walkTo(double x, double y, double z) {
        if (golem.getNavigation().moveTo(x, y, z, golem.getSpeed())) {
            pathingDelayStep = 5;
        } else {
            pathingDelay = pathingDelayStep;
            if (pathingDelayStep < 50) {
                pathingDelayStep += 5;
            }
        }
    }
}
