package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class MindSpider extends Spider {
    private static final EntityDataAccessor<Boolean> HARMLESS = SynchedEntityData.defineId(MindSpider.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> VIEWER = SynchedEntityData.defineId(MindSpider.class,
            EntityDataSerializers.STRING);
    // illusions expire on time even across a save; the original's forgot the timer and stayed
    private static final int ILLUSION_LASTS = 1200;

    private int lifeSpan = Integer.MAX_VALUE;

    public MindSpider(EntityType<? extends MindSpider> type, Level level) {
        super(type, level);
        xpReward = 1;
    }

    public MindSpider(Level level) {
        this(ModEntities.MIND_SPIDER.get(), level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Spider.createAttributes()
                .add(Attributes.MAX_HEALTH, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HARMLESS, false);
        builder.define(VIEWER, "");
    }

    public boolean isHarmless() {
        return entityData.get(HARMLESS);
    }

    public void setHarmless(boolean harmless) {
        if (harmless) {
            lifeSpan = ILLUSION_LASTS;
        }
        entityData.set(HARMLESS, harmless);
    }

    public String viewer() {
        return entityData.get(VIEWER);
    }

    public void setViewer(String name) {
        entityData.set(VIEWER, name);
    }

    // original findPlayerToAttack: the nearest player in twelve, in light or dark, seen or not; no golems
    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.removeAllGoals(goal -> goal instanceof net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<?>);
        targetSelector.addGoal(2, new Hunt(this));
    }

    private static final class Hunt extends net.minecraft.world.entity.ai.goal.target.TargetGoal {
        private static final net.minecraft.world.entity.ai.targeting.TargetingConditions NEAR =
                net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat().range(12.0).ignoreLineOfSight();
        private net.minecraft.world.entity.player.Player found;

        Hunt(MindSpider spider) {
            super(spider, false);
        }

        @Override
        public boolean canUse() {
            found = mob.level().getNearestPlayer(NEAR, mob);
            return found != null;
        }

        @Override
        public void start() {
            mob.setTarget(found);
            super.start();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount > lifeSpan) {
            discard();
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        return !isHarmless() && super.doHurtTarget(target);
    }

    @Override
    protected int getBaseExperienceReward() {
        return isHarmless() ? 0 : super.getBaseExperienceReward();
    }

    @Override
    public float getVoicePitch() {
        return 0.7F;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
            SpawnGroupData data) {
        return data;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, net.minecraft.world.damagesource.DamageSource source,
            boolean recentlyHit) {
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("harmless", isHarmless());
        tag.putString("viewer", viewer());
        if (lifeSpan != Integer.MAX_VALUE) {
            tag.putInt("LifeLeft", lifeSpan - tickCount);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(HARMLESS, tag.getBoolean("harmless"));
        setViewer(tag.getString("viewer"));
        if (tag.contains("LifeLeft")) {
            lifeSpan = tickCount + tag.getInt("LifeLeft");
        }
    }
}
