package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock;
import me.moonscenty.thaumicrekindled.block.taint.TaintSpread;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// original EntityTaintSpore: a sac on a spore stalk that grows, and bursts into crawlers when touched
public class TaintSpore extends Monster implements TaintedMob {
    private static final EntityDataAccessor<Integer> SIZE = SynchedEntityData.defineId(TaintSpore.class,
            EntityDataSerializers.INT);

    // original's values
    private static final int GROWS_EVERY = 1200;
    private static final int LARGEST = 10;

    private int growth;
    public float displaySize;

    public TaintSpore(EntityType<? extends TaintSpore> type, Level level) {
        super(type, level);
        setSporeSize(startingSize());
        displaySize = startingSize();
    }

    protected int startingSize() {
        return 2;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1.0)
                .add(Attributes.ATTACK_DAMAGE, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SIZE, 1);
    }

    public int sporeSize() {
        return entityData.get(SIZE);
    }

    public void setSporeSize(int size) {
        entityData.set(SIZE, size);
        refreshDimensions();
        xpReward = size;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key)) {
            refreshDimensions();
            // original readSpawnData: a spore comes in at its full size and swells from there
            if (tickCount == 0) {
                displaySize = sporeSize();
            }
        }
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        float side = Math.max(0.15F * sporeSize(), 0.5F);
        return EntityDimensions.scalable(side, side);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    // it only ever settles, and never while it sits on its stalk
    @Override
    public void move(MoverType type, Vec3 by) {
        if (!onStalk()) {
            super.move(type, new Vec3(0.0, Math.min(by.y, 0.0), 0.0));
        }
    }

    protected BlockPos stalkAt() {
        return BlockPos.containing(getX(), getBoundingBox().minY, getZ()).below();
    }

    protected boolean onStalk() {
        BlockState under = level().getBlockState(stalkAt());
        return under.is(ModBlocks.TAINT_FIBRE.get()) && under.getValue(TaintFibreBlock.GROWTH) == TaintFibreBlock.MATURE;
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount % 20 == 0 && !TaintSpread.inTaintedLand(level(), blockPosition())) {
            hurt(damageSources().starve(), 1.0F);
        }
        sporeTick();
    }

    protected void sporeTick() {
        if (sporeSize() < LARGEST && growth++ == GROWS_EVERY) {
            setSporeSize(sporeSize() + 1);
            growth = 0;
        }
        if (level().isClientSide) {
            if (displaySize < sporeSize()) {
                displaySize += 0.02F;
            }
            me.moonscenty.thaumicrekindled.client.TaintEffects.buzz(this, sporeSize() / 3, 0.1F, 10.0F, 0.0F);
        }
        if (!onStalk() || deathTime > 0) {
            burst();
        }
    }

    @Override
    public void playerTouch(Player player) {
        burst();
    }

    // original spiderBurst: a third of its size in crawlers and a few more
    protected void burst() {
        if (!(level() instanceof ServerLevel level)) {
            me.moonscenty.thaumicrekindled.client.TaintEffects.sploosh(this, 50);
            return;
        }
        if (isRemoved()) {
            return;
        }
        playSound(ModSounds.GORE.get(), 1.0F, 0.9F + random.nextFloat() * 0.1F);
        int crawlers = sporeSize() / 3 + random.nextInt(sporeSize() / 2 + 1);
        for (int i = 0; i < crawlers; i++) {
            TaintCrawler crawler = new TaintCrawler(level);
            crawler.moveTo(getX() + random.nextFloat() - random.nextFloat(), getY() + random.nextFloat(),
                    getZ() + random.nextFloat() - random.nextFloat(), random.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(crawler);
        }
        if (onStalk()) {
            BlockPos stalk = stalkAt();
            level.setBlockAndUpdate(stalk, level.getBlockState(stalk).setValue(TaintFibreBlock.GROWTH,
                    TaintFibreBlock.STALK));
        }
        discard();
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    protected float getSoundVolume() {
        return 0.1F;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SWARM.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GORE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GORE.get();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(TaintedMob.gooOrTendril(random, 0.5F), getBbHeight() / 2.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Size", sporeSize() - 1);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSporeSize(Mth.clamp(tag.getInt("Size") + 1, 1, LARGEST));
    }
}
