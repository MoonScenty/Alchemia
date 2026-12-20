package me.moonscenty.thaumicrekindled.entity;

import java.util.List;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;

// original EntityThaumicSlime: its size is its mass, up to a hundred; it spits pieces of itself at players
// and, with none about, creeps to the nearest of its kind to merge
public class ThaumicSlime extends Monster implements TaintedMob {
    private static final EntityDataAccessor<Integer> SIZE = SynchedEntityData.defineId(ThaumicSlime.class,
            EntityDataSerializers.INT);

    // original's values
    private static final int LARGEST = 100;
    private static final int SPITS_EVERY = 100;
    private static final int LAUNCHED_FOR = 10;
    private static final double LOOKS = 16.0;

    public float squish;
    public float oSquish;
    private float targetSquish;
    private int jumpDelay;
    private int launched = LAUNCHED_FOR;
    private int spitIn = SPITS_EVERY;

    public ThaumicSlime(EntityType<? extends ThaumicSlime> type, Level level) {
        super(type, level);
        moveControl = new MoveControl(this) {
            @Override
            public void tick() {
            }
        };
        jumpDelay = random.nextInt(20) + 10;
        setSlimeSize(1 << random.nextInt(3));
    }

    public ThaumicSlime(Level level) {
        this(ModEntities.THAUMIC_SLIME.get(), level);
    }

    // a size-one piece flung from one slime at a target
    public ThaumicSlime(Level level, LivingEntity from, LivingEntity at) {
        this(level);
        setSlimeSize(1);
        double y = (from.getBoundingBox().minY + from.getBoundingBox().maxY) / 2.0;
        double dx = at.getX() - from.getX();
        double dy = at.getBoundingBox().minY + at.getBbHeight() / 3.0F - y;
        double dz = at.getZ() - from.getZ();
        double across = Math.sqrt(dx * dx + dz * dz);
        if (across < 1.0E-7) {
            moveTo(from.getX(), y, from.getZ(), 0.0F, 0.0F);
            return;
        }
        moveTo(from.getX() + dx / across, y, from.getZ() + dz / across,
                (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F,
                (float) -(Mth.atan2(dy, across) * Mth.RAD_TO_DEG));
        double up = across * 0.2;
        double length = Math.sqrt(dx * dx + (dy + up) * (dy + up) + dz * dz);
        setDeltaMovement((dx / length + random.nextGaussian() * 0.0075) * 1.5,
                ((dy + up) / length + random.nextGaussian() * 0.0075) * 1.5,
                (dz / length + random.nextGaussian() * 0.0075) * 1.5);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SIZE, 1);
    }

    public int slimeSize() {
        return entityData.get(SIZE);
    }

    public void setSlimeSize(int size) {
        entityData.set(SIZE, size);
        refreshDimensions();
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(size);
        setHealth(getMaxHealth());
        xpReward = (int) Math.sqrt(size);
    }

    private float root() {
        return (float) Math.sqrt(slimeSize());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key)) {
            refreshDimensions();
        }
    }

    // the original sizes the box one way on the server and another, larger, on the client
    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        float side = level().isClientSide ? 0.6F * root() : 0.25F * root() + 0.25F;
        return EntityDimensions.scalable(side, side);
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
    public void tick() {
        if (!level().isClientSide && level().getDifficulty() == Difficulty.PEACEFUL) {
            discard();
            return;
        }
        squish += (targetSquish - squish) * 0.5F;
        oSquish = squish;
        boolean wasOnGround = onGround();
        super.tick();
        int splash = (int) root();
        if (launched > 0) {
            launched--;
            if (level().isClientSide) {
                me.moonscenty.thaumicrekindled.client.TaintEffects.slimeSplash(this, splash, splash * (launched + 1));
            }
        }
        if (onGround() && !wasOnGround) {
            if (level().isClientSide) {
                me.moonscenty.thaumicrekindled.client.TaintEffects.slimeSplash(this, splash, splash * 8);
            }
            if (slimeSize() > 5) {
                playSound(squishSound(), getSoundVolume(),
                        ((random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F) / 0.8F);
            }
            targetSquish = -0.5F;
        } else if (!onGround() && wasOnGround) {
            targetSquish = 1.0F;
        }
        targetSquish *= 0.6F;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        Player player = level().getNearestPlayer(this, LOOKS);
        if (player != null && !player.getAbilities().invulnerable) {
            if (spitIn > 0) {
                spitIn--;
            }
            face(player);
            if (distanceTo(player) > 4.0F && spitIn <= 0 && slimeSize() > 3) {
                spitIn = SPITS_EVERY + 1;
                level().addFreshEntity(new ThaumicSlime(level(), this, player));
                playSound(ModSounds.GORE.get(), 1.0F, ((random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
                setSlimeSize(slimeSize() - 1);
            }
        } else {
            player = null;
            ThaumicSlime other = nearestToMerge();
            if (other != null) {
                face(other);
                if (distanceTo(other) < getBbWidth() + other.getBbWidth()) {
                    other.setSlimeSize(Math.min(LARGEST, other.slimeSize() + slimeSize()));
                    discard();
                    return;
                }
            }
        }
        if (onGround() && jumpDelay-- <= 0) {
            jumpDelay = random.nextInt(16) + 8;
            if (player != null) {
                jumpDelay /= 3;
            }
            getJumpControl().jump();
            if (slimeSize() > 3) {
                playSound(squishSound(), getSoundVolume(),
                        ((random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
            }
            // the original's old AI walks at a tenth
            setSpeed(0.1F);
            xxa = 1.0F - random.nextFloat() * 2.0F;
            zza = root();
        } else if (onGround()) {
            xxa = 0.0F;
            zza = 0.0F;
        }
    }

    private ThaumicSlime nearestToMerge() {
        List<ThaumicSlime> near = level().getEntitiesOfClass(ThaumicSlime.class,
                new AABB(position(), position()).inflate(16.0, 8.0, 16.0),
                slime -> slime != this && slime.tickCount > 100 && slime.slimeSize() < LARGEST);
        ThaumicSlime nearest = null;
        double best = Double.MAX_VALUE;
        for (ThaumicSlime slime : near) {
            double away = distanceToSqr(slime);
            if (away < best) {
                best = away;
                nearest = slime;
            }
        }
        return nearest;
    }

    private void face(Entity target) {
        float toward = (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90.0F;
        float turned = getYRot() + Mth.clamp(Mth.wrapDegrees(toward - getYRot()), -10.0F, 10.0F);
        setYRot(turned);
        setYHeadRot(turned);
        yBodyRot = turned;
    }

    @Override
    public int getMaxHeadXRot() {
        return 0;
    }

    @Override
    public void playerTouch(Player player) {
        if (level().isClientSide || slimeSize() <= 0) {
            return;
        }
        int reach = (int) Math.max(1.0, root());
        if (launched > 0 && reach == 2) {
            reach = 3;
        }
        if (hasLineOfSight(player) && distanceToSqr(player) < 0.8 * reach * 0.8 * reach
                && player.hurt(damageSources().mobAttack(this), slimeSize())) {
            playSound(SoundEvents.SLIME_ATTACK, 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        }
    }

    // bursts into a slime of size one for each whole root of its size
    @Override
    public void remove(RemovalReason reason) {
        int pieces = (int) root();
        if (!level().isClientSide && pieces > 1 && isDeadOrDying()) {
            for (int piece = 0; piece < pieces; piece++) {
                float across = (piece % 2 - 0.5F) * pieces / 4.0F;
                float along = (piece / 2 - 0.5F) * pieces / 4.0F;
                ThaumicSlime little = new ThaumicSlime(level());
                little.setSlimeSize(1);
                little.moveTo(getX() + across, getY() + 0.5, getZ() + along, random.nextFloat() * 360.0F, 0.0F);
                level().addFreshEntity(little);
            }
        }
        super.remove(reason);
    }

    private SoundEvent squishSound() {
        return slimeSize() > 3 ? SoundEvents.SLIME_SQUISH : SoundEvents.SLIME_SQUISH_SMALL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return slimeSize() > 3 ? SoundEvents.SLIME_HURT : SoundEvents.SLIME_HURT_SMALL;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return slimeSize() > 3 ? SoundEvents.SLIME_DEATH : SoundEvents.SLIME_DEATH_SMALL;
    }

    @Override
    protected float getSoundVolume() {
        return 0.1F * root();
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (slimeSize() < 3 && random.nextInt(3) == 0) {
            spawnAtLocation(new ItemStack(ModItems.TAINTED_GOO.get()), getBbHeight() / 2.0F);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Size", slimeSize() - 1);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSlimeSize(Mth.clamp(tag.getInt("Size") + 1, 1, LARGEST));
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType reason) {
        return reason != MobSpawnType.NATURAL && super.checkSpawnRules(level, reason);
    }
}
