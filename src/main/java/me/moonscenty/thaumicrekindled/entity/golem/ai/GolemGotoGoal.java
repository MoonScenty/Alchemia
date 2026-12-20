package me.moonscenty.thaumicrekindled.entity.golem.ai;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/** Original AI*Goto: walk to a block, and shuffle aside when stuck there after 200 ticks. */
public abstract class GolemGotoGoal extends GolemGoal {
    protected BlockPos target = BlockPos.ZERO;
    protected int accuracy = 1;
    private int count;
    private BlockPos started = BlockPos.ZERO;

    protected GolemGotoGoal(Golem golem) {
        super(golem);
    }

    @Override
    public boolean canContinueToUse() {
        return count > 0 && !idle();
    }

    @Override
    public void start() {
        count = 200;
        started = golem.blockPosition();
        golem.getNavigation().moveTo(golem.getNavigation().createPath(target, accuracy), 1.0);
    }

    @Override
    public void tick() {
        count--;
        if (count == 0 && started.equals(golem.blockPosition())) {
            Vec3 aside = DefaultRandomPos.getPos(golem, 2, 1);
            if (aside != null) {
                count = 20;
                golem.getNavigation().moveTo(aside.x, aside.y, aside.z, 1.0);
            }
        }
    }

    @Override
    public void stop() {
        count = 0;
        super.stop();
    }
}
