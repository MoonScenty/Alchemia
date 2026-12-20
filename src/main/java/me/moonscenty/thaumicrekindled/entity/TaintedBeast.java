package me.moonscenty.thaumicrekindled.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;

public abstract class TaintedBeast extends Monster implements TaintedMob {
    protected TaintedBeast(EntityType<? extends TaintedBeast> type, Level level) {
        super(type, level);
        setPathfindingMalus(PathType.WATER, -1.0F);
    }

    @Override
    protected void registerGoals() {
        int after = goalsAfter();
        goalSelector.addGoal(0, new FloatGoal(this));
        // original AIAttackOnCollide: players are lost from sight, villagers and animals are not
        goalSelector.addGoal(2 + after, new QuickMeleeGoal(this, 1.0, true) {
            @Override
            public boolean canContinueToUse() {
                return !(mob.getTarget() instanceof Player && mob.getNavigation().isDone()) && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(5 + after, new RandomStrollGoal(this, 1.0));
        goalSelector.addGoal(6 + after, new LookAtPlayerGoal(this, Player.class, 6.0F));
        goalSelector.addGoal(7 + after, new RandomLookAroundGoal(this));
        targetSelector.addGoal(0, new HurtByTargetGoal(this));
        targetSelector.addGoal(2 + after, new NearestAttackableTargetGoal<>(this, Player.class, true));
        if (huntsVillagers()) {
            targetSelector.addGoal(2 + after, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));
        }
        if (huntsAnimals()) {
            targetSelector.addGoal(8, new NearestAttackableTargetGoal<>(this, Animal.class, false));
        }
    }

    // how far behind its own goals the common ones come
    protected int goalsAfter() {
        return 0;
    }

    protected boolean huntsVillagers() {
        return true;
    }

    protected boolean huntsAnimals() {
        return true;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !TaintedMob.allied(target) && super.canAttack(target);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return TaintedMob.allied(other) || super.isAlliedTo(other);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && tickCount < 5) {
            me.moonscenty.thaumicrekindled.client.TaintEffects.sploosh(this,
                    me.moonscenty.thaumicrekindled.client.particle.ParticleBudget.scale(10));
        }
    }

    // original: tainted beasts stay put when the player leaves, all but the cow
    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public float getVoicePitch() {
        return 0.7F;
    }
}
