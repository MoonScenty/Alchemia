package me.moonscenty.alchemia.entity;

import javax.annotation.Nullable;

import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.aspect.OwnAspects;
import me.moonscenty.alchemia.item.WispyEssenceItem;
import me.moonscenty.alchemia.registry.ModAspects;
import me.moonscenty.alchemia.registry.ModEntities;
import me.moonscenty.alchemia.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

public class Wisp extends FlyingMob implements Enemy, OwnAspects {
    private static final EntityDataAccessor<String> ASPECT =
            SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.STRING);

    // original's values
    private static final double LIVES = 22.0;
    private static final double ZAPS = 3.0;
    private static final double REACH = 16.0;
    private static final double ROAMS = 16.0;
    private static final double PUSH = 0.1;
    private static final int GRUDGE = 200;
    private static final int ZAP_AT = 20;
    private static final float LANDS_ON_STILL = 0.66F;
    private static final float LANDS_ON_MOVING = 0.4F;
    // no natural spawn with this many wisps within 16 blocks
    private static final int CROWD = 8;

    private Vec3 waypoint = Vec3.ZERO;
    private int courseChangeCooldown;
    private int grudge;
    private int attackCounter;

    public Wisp(EntityType<? extends Wisp> type, Level level) {
        super(type, level);
        xpReward = 5;
    }

    public Wisp(Level level) {
        this(ModEntities.WISP.get(), level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, LIVES)
                .add(Attributes.ATTACK_DAMAGE, ZAPS);
    }

    public static boolean checkSpawnRules(EntityType<Wisp> type, ServerLevelAccessor level, MobSpawnType reason,
            BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && level.getEntitiesOfClass(Wisp.class, new net.minecraft.world.phys.AABB(pos).inflate(REACH)).size()
                        < CROWD
                && Monster.isDarkEnoughToSpawn(level, pos, random)
                && checkMobSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ASPECT, "");
    }

    // null until its first tick
    @Nullable
    public Holder<Aspect> aspect() {
        String id = entityData.get(ASPECT);
        if (id.isEmpty()) {
            return null;
        }
        ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null ? null : ModAspects.REGISTRY.getHolder(key).map(holder -> (Holder<Aspect>) holder)
                .orElse(null);
    }

    public void setAspect(Holder<Aspect> aspect) {
        entityData.set(ASPECT, aspect.unwrapKey().map(key -> key.location().toString()).orElse(""));
    }

    @Override
    public AspectList ownAspects() {
        Holder<Aspect> aspect = aspect();
        return aspect == null ? AspectList.EMPTY : AspectList.of(aspect, 2);
    }

    // it does not breathe
    @Override
    protected int decreaseAirSupply(int air) {
        return air;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getDirectEntity() instanceof LivingEntity direct) {
            setTarget(direct);
            grudge = GRUDGE;
        }
        if (source.getEntity() instanceof LivingEntity owner) {
            setTarget(owner);
            grudge = GRUDGE;
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (tickCount <= 1) {
                me.moonscenty.alchemia.client.WispEffects.burst(this);
            }
            if (aspect() != null && random.nextBoolean()) {
                me.moonscenty.alchemia.client.WispEffects.trail(this);
            }
        }
    }

    // original EntityWisp.updateEntityActionState: a waypoint flight that never chases, zapping what it marks
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (aspect() == null) {
            setAspect(firstAspect());
        }
        if (level().getDifficulty() == Difficulty.PEACEFUL) {
            discard();
            return;
        }
        roam();
        LivingEntity target = getTarget();
        if (target != null && !target.isAlive()) {
            setTarget(null);
        }
        grudge--;
        if (random.nextInt(1000) == 0 && (getTarget() == null || grudge-- <= 0)) {
            Player nearest = level().getNearestPlayer(this, REACH);
            setTarget(nearest != null && nearest.getAbilities().invulnerable ? null : nearest);
            if (getTarget() != null) {
                grudge = 50;
            }
        }
        zap();
    }

    private Holder<Aspect> firstAspect() {
        if (level().getBiome(BlockPos.containing(Math.ceil(getX()), getY(), Math.ceil(getZ())))
                .is(me.moonscenty.alchemia.worldgen.ModBiomes.EERIE)) {
            return java.util.List.<Holder<Aspect>>of(ModAspects.DARKNESS, ModAspects.UNDEAD, ModAspects.ENTROPY, ModAspects.ELDRITCH,
                    ModAspects.POISON, ModAspects.DEATH).get(random.nextInt(6));
        }
        return level().random.nextInt(10) != 0 ? ModAspects.randomPrimal(level().random)
                : ModAspects.compounds().get(level().random.nextInt(ModAspects.compounds().size()));
    }

    private void roam() {
        Vec3 toward = waypoint.subtract(position());
        double away = toward.lengthSqr();
        if (away < 1.0 || away > 3600.0) {
            waypoint = position().add((random.nextFloat() * 2.0F - 1.0F) * ROAMS,
                    (random.nextFloat() * 2.0F - 1.0F) * ROAMS, (random.nextFloat() * 2.0F - 1.0F) * ROAMS);
            toward = waypoint.subtract(position());
            away = toward.lengthSqr();
        }
        if (courseChangeCooldown-- <= 0) {
            courseChangeCooldown += random.nextInt(5) + 2;
            double length = Math.sqrt(away);
            if (traversable(toward, length)) {
                setDeltaMovement(getDeltaMovement().add(toward.scale(PUSH / length)));
            } else {
                waypoint = position();
            }
        }
    }

    private boolean traversable(Vec3 toward, double length) {
        Vec3 step = toward.scale(1.0 / length);
        net.minecraft.world.phys.AABB box = getBoundingBox();
        for (int i = 1; i < length; i++) {
            box = box.move(step);
            if (!level().noCollision(this, box)) {
                return false;
            }
        }
        BlockPos at = BlockPos.containing((int) waypoint.x, (int) waypoint.y, (int) waypoint.z);
        if (!level().getFluidState(at).isEmpty()) {
            return false;
        }
        for (int down = 0; down < 11; down++) {
            if (!level().isEmptyBlock(at.below(down))) {
                return true;
            }
        }
        return false;
    }

    private void zap() {
        LivingEntity target = getTarget();
        if (target == null || target.distanceToSqr(this) >= REACH * REACH) {
            Vec3 moving = getDeltaMovement();
            face(-(float) Mth.atan2(moving.x, moving.z) * Mth.RAD_TO_DEG);
            if (attackCounter > 0) {
                attackCounter--;
            }
            return;
        }
        double dx = target.getX() - getX();
        double dz = target.getZ() - getZ();
        face(-(float) Mth.atan2(dx, dz) * Mth.RAD_TO_DEG);
        if (!hasLineOfSight(target)) {
            if (attackCounter > 0) {
                attackCounter--;
            }
            return;
        }
        if (++attackCounter != ZAP_AT) {
            return;
        }
        playSound(ModSounds.ZAP.get(), 1.0F, 1.1F);
        me.moonscenty.alchemia.network.WispZap.send(this, target);
        float damage = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
        Vec3 moving = target.getDeltaMovement();
        boolean still = Math.abs(moving.x) <= 0.1 && Math.abs(moving.y) <= 0.1 && Math.abs(moving.z) <= 0.1;
        if (still ? random.nextFloat() < LANDS_ON_STILL : random.nextFloat() < LANDS_ON_MOVING) {
            target.hurt(damageSources().mobAttack(this), still ? damage + 1.0F : damage);
        }
        attackCounter = -20 + random.nextInt(20);
    }

    private void face(float yaw) {
        setYRot(yaw);
        yBodyRot = yaw;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level().isClientSide) {
            me.moonscenty.alchemia.client.WispEffects.burst(this);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        Holder<Aspect> aspect = aspect();
        if (aspect != null) {
            spawnAtLocation(WispyEssenceItem.of(aspect));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.WISP_LIVE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.FIRE_EXTINGUISH;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.WISP_DEAD.get();
    }

    @Override
    protected float getSoundVolume() {
        return 0.25F;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 2;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Aspect", entityData.get(ASPECT));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ASPECT, tag.getString("Aspect"));
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    protected void doPush(Entity entity) {
    }
}
