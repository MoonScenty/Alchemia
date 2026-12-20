package me.moonscenty.thaumicrekindled.entity;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.boss.LongRangeAttackGoal;
import me.moonscenty.thaumicrekindled.entity.cult.Cultist;
import me.moonscenty.thaumicrekindled.item.WispyEssenceItem;
import me.moonscenty.thaumicrekindled.network.Mist;
import me.moonscenty.thaumicrekindled.outer.OuterLands;
import me.moonscenty.thaumicrekindled.player.WarpData;
import me.moonscenty.thaumicrekindled.player.WarpHandler;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class EldritchGuardian extends Monster implements RangedAttackMob, EldritchMob, ArmLifting {
    private static final byte SCREECHES = 19;
    public float armLiftL;
    public float armLiftR;

    @Override
    public float leftArmLift() {
        return armLiftL;
    }

    @Override
    public float rightArmLift() {
        return armLiftR;
    }
    private boolean lastBlast;

    public EldritchGuardian(EntityType<? extends EldritchGuardian> type, Level level) {
        super(type, level);
        xpReward = 20;
    }

    public EldritchGuardian(Level level) {
        this(ModEntities.ELDRITCH_GUARDIAN.get(), level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 50.0)
                .add(Attributes.FOLLOW_RANGE, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 7.0)
                .add(Attributes.ARMOR, 4.0);
    }

    public static boolean checkSpawnRules(EntityType<EldritchGuardian> type, ServerLevelAccessor level,
            MobSpawnType reason, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && level.getEntitiesOfClass(EldritchGuardian.class, new AABB(pos).inflate(32.0, 16.0, 32.0)).isEmpty()
                && level.getMaxLocalRawBrightness(pos) <= 11
                && checkMobSpawnRules(type, level, reason, pos, random);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        // casts from further off than eight blocks; nearer, it strikes
        goalSelector.addGoal(2, new LongRangeAttackGoal(this, 8.0, 1.0, 20, 40, 24.0F));
        goalSelector.addGoal(3, new QuickMeleeGoal(this, 1.0, false));
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(7, new RandomStrollGoal(this, 1.0));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Cultist.class, true));
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other instanceof EldritchMob || super.isAlliedTo(other);
    }

    @Override
    public boolean canPickUpLoot() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.WITCH_RESISTANT_TO)) {
            amount /= 2.0F;
        }
        return super.hurt(source, amount);
    }

    public static final int WARD_MENDS_EVERY = 25;
    private static final ResourceLocation WARD = ThaumicRekindled.id("outer_lands_ward");

    // original's: in the Outer Lands it gets half its base health again as absorption
    public boolean warded() {
        return level().dimension() == OuterLands.LEVEL;
    }

    public int ward() {
        return (int) getAttribute(Attributes.MAX_HEALTH).getBaseValue() / 2;
    }

    private void makeRoomForWard() {
        AttributeInstance room = getAttribute(Attributes.MAX_ABSORPTION);
        if (room != null && !room.hasModifier(WARD)) {
            room.addPermanentModifier(new AttributeModifier(WARD, ward(), AttributeModifier.Operation.ADD_VALUE));
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
            @Nullable SpawnGroupData data) {
        SpawnGroupData spawned = super.finalizeSpawn(level, difficulty, reason, data);
        if (warded()) {
            putOnWard();
        }
        return spawned;
    }

    public void putOnWard() {
        makeRoomForWard();
        setAbsorptionAmount(getAbsorptionAmount() + ward());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (warded() && invulnerableTime <= 0 && tickCount % WARD_MENDS_EVERY == 0) {
            makeRoomForWard();
            if (getAbsorptionAmount() < ward()) {
                setAbsorptionAmount(getAbsorptionAmount() + 1.0F);
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !hasRestriction();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            armLiftL = Math.max(0.0F, armLiftL - 0.05F);
            armLiftR = Math.max(0.0F, armLiftR - 0.05F);
            me.moonscenty.thaumicrekindled.client.EldritchEffects.smoke(this);
            return;
        }
        if (!warded() && (tickCount == 1 || tickCount % 100 == 0) && level().getDifficulty() != Difficulty.EASY) {
            double reach = level().getDifficulty() == Difficulty.HARD ? 24.0 : 16.0;
            for (Player player : level().players()) {
                if (player instanceof ServerPlayer served && player.isAlive()
                        && player.distanceToSqr(this) < reach * reach) {
                    PacketDistributor.sendToPlayer(served, Mist.GUARDIAN);
                }
            }
        }
    }

    // original's: empty-handed and burning, its blows set alight
    @Override
    public boolean doHurtTarget(Entity victim) {
        boolean landed = super.doHurtTarget(victim);
        if (landed) {
            int difficulty = level().getDifficulty().getId();
            if (getMainHandItem().isEmpty() && isOnFire() && random.nextFloat() < difficulty * 0.3F) {
                victim.igniteForSeconds(2 * difficulty);
            }
        }
        return landed;
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distance) {
        if (random.nextFloat() > 0.1F) {
            EldritchOrb orb = new EldritchOrb(level(), this);
            lastBlast = !lastBlast;
            level().broadcastEntityEvent(this, (byte) (lastBlast ? 16 : 15));
            float side = (getYRot() + (lastBlast ? 90 : 180)) % 360.0F * net.minecraft.util.Mth.DEG_TO_RAD;
            orb.setPos(orb.getX() - Math.cos(side) * 0.5, orb.getY() - 0.057777777 * getBbHeight(),
                    orb.getZ() - Math.sin(side) * 0.5);
            // original: leads the target by one tick of its motion
            Vec3 moving = target.getDeltaMovement();
            orb.shoot(target.getX() + moving.x - getX(), target.getY() - getY() - target.getBbHeight() / 2.0F,
                    target.getZ() + moving.z - getZ(), 1.0F, 2.0F);
            playSound(ModSounds.EG_ATTACK.get(), 2.0F, 1.0F + random.nextFloat() * 0.1F);
            level().addFreshEntity(orb);
        } else if (hasLineOfSight(target)) {
            level().broadcastEntityEvent(this, SCREECHES);
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 400, 0), this);
            if (target instanceof Player player) {
                WarpHandler.add(player, WarpData.Kind.TEMPORARY, 1 + random.nextInt(3));
            }
            playSound(ModSounds.EG_SCREECH.get(), 3.0F, 1.0F + random.nextFloat() * 0.1F);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        // SCREECHES: original PacketFXSonic
        if (id == 15) {
            armLiftL = 0.5F;
        } else if (id == 16) {
            armLiftR = 0.5F;
        } else if (id == SCREECHES) {
            me.moonscenty.thaumicrekindled.client.SonicEffects.screech(this);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        if (random.nextBoolean()) {
            spawnAtLocation(WispyEssenceItem.of(ModAspects.UNDEAD), 1.0F);
        }
        if (random.nextBoolean()) {
            spawnAtLocation(WispyEssenceItem.of(ModAspects.ELDRITCH), 1.0F);
        }
        if (Looting.rare(this, recentlyHit, Looting.of(source))) {
            spawnAtLocation(new ItemStack(ModItems.ELDRITCH_EYE.get()));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.EG_IDLE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.EG_DEATH.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 500;
    }

    @Override
    protected float getSoundVolume() {
        return 1.5F;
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
}
