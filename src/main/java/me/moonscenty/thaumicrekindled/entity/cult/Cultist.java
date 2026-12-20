package me.moonscenty.thaumicrekindled.entity.cult;

import me.moonscenty.thaumicrekindled.entity.Home;
import me.moonscenty.thaumicrekindled.entity.Looting;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;

public abstract class Cultist extends Monster {
    // original AICultistHurtByTarget: the follow range across, 10 up
    private static final double CALLS_ACROSS = 32.0;
    private static final double CALLS_UP = 10.0;

    protected Cultist(EntityType<? extends Cultist> type, Level level) {
        super(type, level);
        xpReward = 10;
        if (getNavigation() instanceof GroundPathNavigation ground) {
            ground.setCanOpenDoors(true);
        }
        // original keeps the 1.7.10 default
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            setDropChance(slot, 0.085F);
        }
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 4.0);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other instanceof Cultist || other instanceof me.moonscenty.thaumicrekindled.entity.boss.CultistLeader
                || super.isAlliedTo(other);
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
            SpawnGroupData data) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data);
        dress(level, difficulty);
        return result;
    }

    // vanilla's random armour is never rolled for cultists
    protected abstract void dress(ServerLevelAccessor level, DifficultyInstance difficulty);

    @Override
    protected void populateDefaultEquipmentSlots(net.minecraft.util.RandomSource random,
            DifficultyInstance difficulty) {
    }

    @Override
    protected void populateDefaultEquipmentEnchantments(ServerLevelAccessor level,
            net.minecraft.util.RandomSource random, DifficultyInstance difficulty) {
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        int looting = Looting.of(source);
        int roll = random.nextInt(10);
        if (roll == 0) {
            spawnAtLocation(new ItemStack(ModItems.KNOWLEDGE_FRAGMENT.get()), 1.5F);
        } else if (roll == 1) {
            spawnAtLocation(new ItemStack(ModItems.VOID_SEED.get()), 1.5F);
        } else if (roll <= 3 + looting) {
            spawnAtLocation(new ItemStack(ModItems.COIN.get()), 1.5F);
        }
        if (Looting.rare(this, recentlyHit, looting)) {
            spawnAtLocation(new ItemStack(ModItems.CRIMSON_RITES.get()), 1.0F);
        }
    }


    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        Home.save(this, tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        Home.load(this, tag);
    }

    protected static class CallForHelp extends TargetGoal {
        private int lastHurtAt = Integer.MIN_VALUE;

        public CallForHelp(Cultist cultist) {
            super(cultist, false);
            setFlags(java.util.EnumSet.of(Flag.TARGET));
        }

        @Override
        public boolean canUse() {
            LivingEntity attacker = mob.getLastHurtByMob();
            return mob.getLastHurtByMobTimestamp() != lastHurtAt && attacker != null
                    && canAttack(attacker, TargetingConditions.forCombat().ignoreLineOfSight());
        }

        @Override
        public void start() {
            LivingEntity attacker = mob.getLastHurtByMob();
            mob.setTarget(attacker);
            targetMob = attacker;
            lastHurtAt = mob.getLastHurtByMobTimestamp();
            unseenMemoryTicks = 300;
            callTheCult(mob, attacker, CALLS_ACROSS, CALLS_UP);
            super.start();
        }
    }

    // a cleric at its rite is only called on, and may not come
    public static void callTheCult(Mob caller, LivingEntity attacker, double across, double up) {
        AABB reach = new AABB(caller.blockPosition()).inflate(across, up, across);
        for (Cultist other : caller.level().getEntitiesOfClass(Cultist.class, reach)) {
            if (other != caller && other.getTarget() == null && !other.isAlliedTo(attacker)) {
                if (other instanceof CultistCleric cleric && cleric.isRitualist()) {
                    cleric.calledOn(attacker);
                } else {
                    other.setTarget(attacker);
                }
            }
        }
    }
}
