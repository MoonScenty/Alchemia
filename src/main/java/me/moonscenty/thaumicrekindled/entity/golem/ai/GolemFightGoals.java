package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;

/** Original AIGolemAttackOnCollide, AIDartAttack, AIHurtByTarget, AINearestAttackableTarget and AINearestButcherTarget. */
public final class GolemFightGoals {
    private GolemFightGoals() {
    }

    @Nullable
    private static LivingEntity validTarget(Golem golem) {
        LivingEntity target = golem.getTarget();
        if (target == null) {
            return null;
        }
        if (!golem.isValidTarget(target)) {
            golem.setTarget(null);
            return null;
        }
        return target;
    }

    private static double distanceToFeet(Golem golem, LivingEntity target) {
        return golem.distanceToSqr(target.getX(), target.getBoundingBox().minY, target.getZ());
    }

    /** Walks into its target and strikes every attack-speed ticks. */
    public static class Strike extends GolemGoal {
        @Nullable
        private LivingEntity target;
        @Nullable
        private Path path;
        private int attackTick;
        private int counter;

        public Strike(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            target = validTarget(golem);
            if (target == null) {
                return false;
            }
            path = golem.getNavigation().createPath(target, 0);
            return path != null;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse() && !idle();
        }

        @Override
        public void start() {
            golem.getNavigation().moveTo(path, 1.0);
            counter = 0;
        }

        @Override
        public void stop() {
            target = null;
            golem.getNavigation().stop();
            super.stop();
        }

        @Override
        public void tick() {
            if (target == null) {
                return;
            }
            golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (golem.getSensing().hasLineOfSight(target) && --counter <= 0) {
                counter = 4 + golem.getRandom().nextInt(7);
                golem.getNavigation().moveTo(target, 1.0);
            }
            attackTick = Math.max(attackTick - 1, 0);
            double reach = target.getBbWidth() * 2.0F * target.getBbWidth() * 2.0F + 1.0;
            if (distanceToFeet(golem, target) <= reach && attackTick <= 0) {
                attackTick = golem.attackSpeed();
                golem.startAction();
                golem.doHurtTarget(target);
            }
        }
    }

    /** With the dart launcher, keeps shooting a target farther than three blocks. */
    public static class Shoot extends GolemGoal {
        private final int maxReload;
        private int reload;
        @Nullable
        private LivingEntity target;

        public Shoot(Golem golem) {
            super(golem);
            maxReload = 30 - golem.upgradeAmount(me.moonscenty.thaumicrekindled.golem.GolemParts.AIR) * 8;
            reload = maxReload / 2;
        }

        @Override
        public boolean canUse() {
            LivingEntity found = validTarget(golem);
            if (found == null || distanceToFeet(golem, found) < 9.0) {
                return false;
            }
            target = found;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse() && !idle();
        }

        @Override
        public void stop() {
            target = null;
            reload = maxReload / 2;
            super.stop();
        }

        @Override
        public void tick() {
            if (target == null) {
                return;
            }
            double distance = distanceToFeet(golem, target);
            boolean sees = golem.getSensing().hasLineOfSight(target);
            golem.getNavigation().moveTo(target, 1.0);
            if (sees) {
                golem.getLookControl().setLookAt(target, 30.0F, 30.0F);
                reload = Math.max(reload - 1, 0);
                float reach = golem.range() * 0.8F;
                if (reload <= 0 && distance <= reach * reach) {
                    golem.shootDart(target);
                    reload = maxReload;
                }
            }
        }
    }

    /** Turns on whatever last hurt it, without calling others for help. */
    public static class Revenge extends Goal {
        private final Golem golem;

        public Revenge(Golem golem) {
            this.golem = golem;
            setFlags(EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            LivingEntity attacker = golem.getLastHurtByMob();
            if (attacker == null || attacker == golem || !attacker.isAlive()
                    || !golem.canAttackType(attacker.getType())) {
                return false;
            }
            if (attacker instanceof Player player
                    && (player.getAbilities().invulnerable || player.getUUID().equals(golem.owner()))) {
                return false;
            }
            return golem.isWithinRestriction(attacker.blockPosition());
        }

        @Override
        public boolean canContinueToUse() {
            return golem.getLastHurtByMob() != null;
        }

        @Override
        public void start() {
            golem.setTarget(golem.getLastHurtByMob());
        }

        @Override
        public void stop() {
            if (golem.getTarget() instanceof Player player && player.getAbilities().invulnerable) {
                golem.setTarget(null);
            }
        }
    }

    /** Picks a target in range: the nearest for a guard, the oldest of a herd of three or more for a butcher. */
    public static class Pick extends TargetGoal {
        private final Golem golem;
        private final boolean butcher;
        @Nullable
        private LivingEntity picked;

        public Pick(Golem golem, boolean butcher) {
            super(golem, true);
            this.golem = golem;
            this.butcher = butcher;
            setFlags(EnumSet.of(Flag.TARGET));
        }

        private List<LivingEntity> around(Class<? extends LivingEntity> kind) {
            float range = golem.range();
            return golem.level().getEntitiesOfClass(kind, golem.getBoundingBox().inflate(range, 4.0, range))
                    .stream().map(LivingEntity.class::cast).toList();
        }

        @Override
        public boolean canUse() {
            List<LivingEntity> near = around(LivingEntity.class).stream()
                    .filter(entity -> entity != golem)
                    .sorted(butcher ? Comparator.comparingInt((LivingEntity entity) -> -entity.tickCount)
                            : Comparator.comparingDouble(golem::distanceToSqr))
                    .toList();
            for (LivingEntity entity : near) {
                if (!golem.isValidTarget(entity)) {
                    continue;
                }
                if (!butcher) {
                    picked = entity;
                    return true;
                }
                long herd = around(entity.getClass()).stream().filter(golem::isValidTarget).count();
                if (herd > 2) {
                    picked = entity;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void start() {
            golem.setTarget(picked);
            super.start();
        }
    }
}
