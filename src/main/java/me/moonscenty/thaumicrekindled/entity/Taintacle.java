package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.block.taint.Tainted;
import me.moonscenty.thaumicrekindled.aura.BiomePaint;
import me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.worldgen.ModBiomes;
import net.minecraft.util.Mth;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Taintacle extends Monster implements TaintedMob {
    // entity event id
    public static final byte FLAILS = 16;

    // original's values
    private static final double LIVES = 50.0;
    private static final double LASHES = 7.0;

    private int lashIn;
    // client-side
    public float flail = 1.0F;

    public Taintacle(EntityType<? extends Taintacle> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public Taintacle(Level level) {
        this(ModEntities.TAINTACLE.get(), level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, LIVES)
                .add(Attributes.ATTACK_DAMAGE, LASHES)
                .add(Attributes.MOVEMENT_SPEED, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    // original EntityTaintacle runs no goals: it picks prey, faces it, and lashes or sends tendrils
    @Override
    protected void registerGoals() {
    }

    // original: dark, on bare fibres or tainted soil in the Tainted Land, with no other taintacle near
    public static boolean checkSpawnRules(EntityType<? extends Taintacle> type, ServerLevelAccessor level,
            MobSpawnType reason, BlockPos pos, RandomSource random) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || !isDarkEnoughToSpawn(level, pos, random)
                || !inTaint(level, pos)) {
            return false;
        }
        var here = level.getBlockState(pos);
        boolean rooted = here.is(ModBlocks.TAINT_FIBRE.get()) && here.getValue(TaintFibreBlock.GROWTH) == 0
                || here.is(ModBlocks.TAINT_SOIL.get());
        return rooted && level.getEntitiesOfClass(Taintacle.class, new AABB(pos).inflate(24.0, 8.0, 24.0)).isEmpty();
    }

    // the exact cell, as the painter writes it; getBiome() fuzzes towards neighbours
    public static boolean inTaint(LevelAccessor level, BlockPos pos) {
        return level.getNoiseBiome(net.minecraft.core.QuartPos.fromBlock(pos.getX()),
                net.minecraft.core.QuartPos.fromBlock(pos.getY()), net.minecraft.core.QuartPos.fromBlock(pos.getZ()))
                .is(ModBiomes.TAINTED_LAND);
    }

    private static boolean onTaint(LevelAccessor level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof Tainted
                || level.getBlockState(pos.below()).getBlock() instanceof Tainted;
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
    public void move(MoverType type, Vec3 movement) {
        super.move(type, new Vec3(0.0, Math.min(0.0, movement.y), 0.0));
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel served && tickCount % 20 == 0 && !inTaint(served, blockPosition())) {
            hurt(damageSources().starve(), 1.0F);
        }
        if (level().isClientSide) {
            if (flail > 1.0F) {
                flail -= 0.01F;
            }
            if (tickCount < getBbHeight() * 10.0F && onGround()) {
                me.moonscenty.thaumicrekindled.client.TaintEffects.arise(this);
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (lashIn > 0) {
            lashIn--;
        }
        LivingEntity target = getTarget();
        if (target == null) {
            setTarget(prey());
        } else if (target.isAlive() && agitated(target)) {
            if (hasLineOfSight(target)) {
                strike(target, distanceTo(target));
            }
        } else {
            setTarget(null);
        }
        if (getTarget() != null) {
            face(getTarget());
        }
    }

    // the nearest untainted living thing within six heights across and three up
    private LivingEntity prey() {
        double across = getBbHeight() * 6.0;
        double up = getBbHeight() * 3.0;
        LivingEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity near : level().getEntitiesOfClass(LivingEntity.class,
                new AABB(position(), position()).inflate(across, up, across),
                near -> near != this && !(near instanceof TaintedMob) && canAttack(near))) {
            double away = near.distanceToSqr(this);
            if (away < best) {
                best = away;
                nearest = near;
            }
        }
        return nearest;
    }

    private boolean agitated(LivingEntity target) {
        double reach = getBbHeight() * 7.0;
        return target.distanceToSqr(this) < reach * reach;
    }

    private void face(LivingEntity target) {
        float toward = (float) (Mth.atan2(target.getZ() - getZ(), target.getX() - getX()) * Mth.RAD_TO_DEG) - 90.0F;
        float turned = getYRot() + Mth.clamp(Mth.wrapDegrees(toward - getYRot()), -5.0F, 5.0F);
        setYRot(turned);
        setYBodyRot(turned);
        setYHeadRot(turned);
    }

    private void strike(LivingEntity target, float distance) {
        if (lashIn > 0) {
            return;
        }
        if (distance <= getBbHeight() && target.getBoundingBox().maxY > getBoundingBox().minY
                && target.getBoundingBox().minY < getBoundingBox().maxY) {
            lashIn = 20;
            doHurtTarget(target);
        } else if (distance > getBbHeight() && target.onGround() && sendsTendrils()) {
            tendrilUnder((ServerLevel) level(), target);
        }
    }

    protected boolean sendsTendrils() {
        return true;
    }

    // original: in the Outer Lands anywhere, in the Tainted Land only over taint; Outer Lands ground is tainted
    private void tendrilUnder(ServerLevel level, Entity target) {
        BlockPos at = BlockPos.containing(target.getX(), target.getBoundingBox().minY, target.getZ());
        boolean outer = level.getBiome(at).is(ModBiomes.ELDRITCH);
        if (!outer && !(inTaint(level, at) && onTaint(level, at))) {
            return;
        }
        lashIn = 40 + random.nextInt(20);
        TaintacleTiny tendril = new TaintacleTiny(level);
        tendril.moveTo(target.getX() + random.nextFloat() - random.nextFloat(), target.getY(),
                target.getZ() + random.nextFloat() - random.nextFloat(), 0.0F, 0.0F);
        level.addFreshEntity(tendril);
        playSound(ModSounds.TENTACLE.get(), getSoundVolume(), getVoicePitch());
        if (outer && level.isEmptyBlock(at) && besideSolid(level, at)) {
            BiomePaint.named(level, ModBiomes.TAINTED_LAND).ifPresent(tainted -> BiomePaint.paint(level, at, tainted));
            level.setBlock(at, TaintFibreBlock.fitted(level, at, ModBlocks.TAINT_FIBRE.get().defaultBlockState()), 3);
        }
    }

    private static boolean besideSolid(ServerLevel level, BlockPos at) {
        for (net.minecraft.core.Direction side : net.minecraft.core.Direction.values()) {
            if (level.getBlockState(at.relative(side)).isSolid()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && sendsTendrils() && source.getEntity() != null
                && distanceTo(source.getEntity()) > 16.0F) {
            tendrilUnder((ServerLevel) level(), source.getEntity());
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && source.getEntity() instanceof LivingEntity attacker && attacker != this) {
            setTarget(attacker);
        }
        return hurt;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        level().broadcastEntityEvent(this, FLAILS);
        playSound(ModSounds.TENTACLE.get(), getSoundVolume(), getVoicePitch());
        return target.hurt(me.moonscenty.thaumicrekindled.registry.ModDamageTypes.tentacle(this),
                (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == FLAILS) {
            flail = 3.0F;
        } else {
            super.handleEntityEvent(event);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(new ItemStack(random.nextBoolean() ? ModItems.TAINTED_GOO.get()
                : ModItems.TAINT_TENDRIL.get()), getBbHeight() / 2.0F);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    protected float getSoundVolume() {
        return getBbHeight() / 8.0F;
    }

    @Override
    public float getVoicePitch() {
        return 1.3F - getBbHeight() / 10.0F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ROOTS.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.TENTACLE.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.TENTACLE.get();
    }

    @Override
    public boolean isPushable() {
        return true;
    }
}
