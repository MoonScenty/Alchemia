package me.moonscenty.thaumicrekindled.wand.spell;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class Ember extends Bolt {
    // damage, and seconds of burning
    private static final float HURTS = 2.0F;
    private static final int BURNS_FOR = 3;
    private static final int GOES_OUT = 20;
    // chance per rank of alchemist's fire to set the ground alight
    private static final float CATCHES = 0.025F;
    // original: share of speed kept each tick, a beam's, and off the ground
    private static final double SLOWS = 0.95;
    private static final double SLOWS_BEAM = 0.975;
    private static final double SCRAPES = 0.66;
    // the renderer grows and reddens the flame over its life
    private static final EntityDataAccessor<Integer> LIFE =
            SynchedEntityData.defineId(Ember.class, EntityDataSerializers.INT);

    private float hurts = HURTS;
    private int burns = BURNS_FOR;
    private int alchemists;

    public Ember(EntityType<? extends Ember> type, Level level) {
        super(type, level);
    }

    public Ember(Level level, LivingEntity thrower) {
        super(ModEntities.EMBER.get(), level, thrower);
    }

    // original writeEntityToNBT: damage, fire and how long it lasts
    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("damage", hurts);
        tag.putInt("firey", burns);
        tag.putInt("duration", entityData.get(LIFE));
        tag.putInt("alchemists", alchemists);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        hurts = tag.getFloat("damage");
        burns = tag.getInt("firey");
        entityData.set(LIFE, tag.getInt("duration"));
        alchemists = tag.getInt("alchemists");
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    // original: the ember is its own picture and leaves nothing behind
    @Override
    protected ParticleOptions trail() {
        return null;
    }

    @Override
    public int lives() {
        return entityData.get(LIFE);
    }

    public Ember burning(float hurts, int alchemists) {
        this.hurts = hurts;
        this.burns = BURNS_FOR + alchemists;
        this.alchemists = alchemists;
        return this;
    }

    public Ember lasting(int ticks) {
        entityData.set(LIFE, ticks);
        return this;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(LIFE, GOES_OUT);
    }

    @Override
    public void tick() {
        Vec3 going = getDeltaMovement().scale(lives() > GOES_OUT ? SLOWS_BEAM : SLOWS);
        setDeltaMovement(onGround() ? going.scale(SCRAPES) : going);
        super.tick();
    }

    @Override
    protected void land(ServerLevel level, HitResult where) {
        if (where instanceof EntityHitResult struck) {
            Entity hit = struck.getEntity();
            if (!hit.fireImmune() && hit.hurt(fireball(), hurts)) {
                hit.igniteForSeconds(burns);
            }
        } else if (where instanceof BlockHitResult wall && random.nextFloat() < CATCHES * alchemists
                && (!(getOwner() instanceof Mob) || level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) {
            BlockPos at = wall.getBlockPos().relative(wall.getDirection());
            if (level.isEmptyBlock(at)) {
                level.setBlockAndUpdate(at, BaseFireBlock.getState(level, at));
            }
        }
    }
}
