package me.moonscenty.thaumicrekindled.wand.spell;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FrostShard extends Bolt {
    private static final float HURTS = 3.0F;
    // gravity for spikes, then for splinters
    private static final double FALLS = 0.05;
    private static final double DRIFTS = 0.015;
    private static final int CHILLS_FOR = 200;
    // original: share of speed kept off anything, off a body, and how many bounces
    private static final double KEEPS = 0.5;
    private static final double KEEPS_BOULDER = 0.8;
    private static final double KEEPS_OFF_FLESH = 0.66;
    // original setDamage: the shard grows with its bite
    private static final float SIZE = 0.15F;
    private static final int BOUNCES = 3;
    private static final int BOUNCES_BOULDER = 6;
    private static final double LIFTS = -0.9;

    // the renderer sizes the shard by it
    private static final EntityDataAccessor<Float> HURT =
            SynchedEntityData.defineId(FrostShard.class, EntityDataSerializers.FLOAT);
    // the trail sparkles by it
    private static final EntityDataAccessor<Integer> FROST =
            SynchedEntityData.defineId(FrostShard.class, EntityDataSerializers.INT);
    private static final byte SHATTERS = 17;

    private int chills;
    private boolean splinter;
    private int bounces = BOUNCES;
    private double keeps = KEEPS;

    public FrostShard(EntityType<? extends FrostShard> type, Level level) {
        super(type, level);
    }

    public FrostShard(Level level, LivingEntity thrower) {
        super(ModEntities.FROST_SHARD.get(), level, thrower);
    }

    // original writeEntityToNBT: damage, fragility and frost
    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("damage", entityData.get(HURT));
        tag.putBoolean("fragile", splinter);
        tag.putInt("frost", entityData.get(FROST));
        tag.putInt("chills", chills);
        tag.putInt("bounces", bounces);
        tag.putDouble("keeps", keeps);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(HURT, tag.getFloat("damage"));
        splinter = tag.getBoolean("fragile");
        entityData.set(FROST, tag.getInt("frost"));
        chills = tag.getInt("chills");
        bounces = tag.getInt("bounces");
        keeps = tag.getDouble("keeps");
    }

    @Override
    protected double getDefaultGravity() {
        return splinter ? DRIFTS : FALLS;
    }

    public float hurts() {
        return entityData.get(HURT);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(HURT, HURTS);
        builder.define(FROST, 0);
    }

    @Override
    public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
        float side = SIZE + hurts() * SIZE;
        return net.minecraft.world.entity.EntityDimensions.scalable(side, side);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (HURT.equals(key)) {
            refreshDimensions();
        }
    }

    public FrostShard biting(float hurts, int chills) {
        entityData.set(HURT, hurts);
        entityData.set(FROST, chills);
        this.chills = chills;
        return this;
    }

    public FrostShard asSplinter() {
        this.splinter = true;
        return this;
    }

    public FrostShard asBoulder() {
        this.bounces = BOUNCES_BOULDER;
        this.keeps = KEEPS_BOULDER;
        return this;
    }

    @Override
    protected ParticleOptions trail() {
        return null;
    }

    @Override
    protected void clientTrail() {
        me.moonscenty.thaumicrekindled.client.ProjectileEffects.frostTrail(this, hurts(), entityData.get(FROST));
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == SHATTERS) {
            me.moonscenty.thaumicrekindled.client.ProjectileEffects.cracks(this, null, (int) Math.ceil(8.0F * hurts()));
        } else {
            super.handleEntityEvent(event);
        }
    }

    // original: only the bounces wear it out
    @Override
    protected int lives() {
        return Integer.MAX_VALUE;
    }

    @Override
    public void lands(HitResult where) {
        Vec3 going = getDeltaMovement();
        int crumbs = (int) Math.ceil(hurts());
        if (where instanceof EntityHitResult struck) {
            going = offBody(struck.getEntity(), going);
            if (level().isClientSide) {
                me.moonscenty.thaumicrekindled.client.ProjectileEffects.cracks(this, null, crumbs);
            }
        } else if (where instanceof BlockHitResult wall) {
            going = offWall(wall, going);
            if (level().isClientSide) {
                me.moonscenty.thaumicrekindled.client.ProjectileEffects.cracks(this,
                        level().getBlockState(wall.getBlockPos()), crumbs);
            }
        }
        going = going.scale(keeps);
        setDeltaMovement(going);
        setPos(position().subtract(going.normalize().scale(0.05)));
        hasImpulse = true;
        if (!(level() instanceof ServerLevel served)) {
            return;
        }

        if (where instanceof EntityHitResult struck) {
            strike(served, struck.getEntity(), where);
        }
        if (!isRemoved() && bounces-- <= 0) {
            land(served, where);
            discard();
        }
    }

    private Vec3 offBody(Entity body, Vec3 going) {
        return new Vec3(
                Mth.floor(getX()) != Mth.floor(body.getX()) ? -going.x : going.x,
                Mth.floor(getY()) != Mth.floor(body.getY()) ? going.y * LIFTS : going.y,
                Mth.floor(getZ()) != Mth.floor(body.getZ()) ? -going.z : going.z).scale(KEEPS_OFF_FLESH);
    }

    private Vec3 offWall(BlockHitResult wall, Vec3 going) {
        Direction face = wall.getDirection();
        playSound(level().getBlockState(wall.getBlockPos()).getSoundType().getBreakSound(), 0.3F,
                1.2F / (random.nextFloat() * 0.2F + 0.9F));
        return new Vec3(
                face.getStepX() != 0 ? -going.x : going.x,
                face.getStepY() != 0 ? going.y * LIFTS : going.y,
                face.getStepZ() != 0 ? -going.z : going.z);
    }

    private void strike(ServerLevel level, Entity body, HitResult where) {
        Vec3 before = body.getDeltaMovement();
        body.hurt(damageSources().thrown(this, getOwner()), hurts());
        if (chills > 0 && body instanceof LivingEntity chilled) {
            chilled.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, CHILLS_FOR, chills - 1));
        }
        // original: a splinter leaves no moment of grace behind it
        if (splinter) {
            body.invulnerableTime = 0;
            body.setDeltaMovement(before.add(body.getDeltaMovement().subtract(before).scale(0.1)));
            land(level, where);
            discard();
        }
    }

    @Override
    protected void land(ServerLevel level, HitResult where) {
        level.broadcastEntityEvent(this, SHATTERS);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.3F,
                1.2F / (random.nextFloat() * 0.2F + 0.9F));
    }
}
