package me.moonscenty.thaumicrekindled.entity.golem;

import java.util.EnumSet;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Original's AIAvoidCreeperSwell: leaps away from a creeper about to blow. */
public class GolemAvoidCreeperGoal extends Goal {
    private static final double NEAR = 5.0;
    private final Golem golem;
    private float farSpeed;
    private float nearSpeed;
    @Nullable
    private Creeper creeper;
    @Nullable
    private Path path;
    @Nullable
    private Vec3 target;

    public GolemAvoidCreeperGoal(Golem golem) {
        this.golem = golem;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (farSpeed == 0.0F) {
            farSpeed = golem.getSpeed() * 1.125F;
            nearSpeed = golem.getSpeed() * 1.25F;
        }
        List<Creeper> near = golem.level().getEntitiesOfClass(Creeper.class,
                golem.getBoundingBox().inflate(NEAR, 3.0, NEAR));
        if (near.isEmpty() || near.get(0).getSwellDir() != 1) {
            return false;
        }
        creeper = near.get(0);
        if (!golem.getSensing().hasLineOfSight(creeper)) {
            return false;
        }
        Vec3 away = DefaultRandomPos.getPosAway(golem, 16, 7, creeper.position());
        if (away == null || creeper.distanceToSqr(away) < creeper.distanceToSqr(golem)) {
            return false;
        }
        path = golem.getNavigation().createPath(away.x, away.y, away.z, 0);
        target = away;
        return path != null && path.getTarget().equals(BlockPos.containing(away));
    }

    @Override
    public boolean canContinueToUse() {
        return !golem.getNavigation().isDone();
    }

    @Override
    public void start() {
        double dx = target.x + 0.5 - golem.getX();
        double dz = target.z + 0.5 - golem.getZ();
        double length = Mth.sqrt((float) (dx * dx + dz * dz));
        Vec3 motion = golem.getDeltaMovement();
        golem.setDeltaMovement(motion.x + dx / length * 0.8 + motion.x * 0.2, 0.3,
                motion.z + dz / length * 0.8 + motion.z * 0.2);
        golem.getNavigation().moveTo(path, nearSpeed);
    }

    @Override
    public void stop() {
        creeper = null;
    }

    @Override
    public void tick() {
        golem.getNavigation().setSpeedModifier(golem.distanceToSqr(creeper) < 49.0 ? nearSpeed : farSpeed);
    }
}
