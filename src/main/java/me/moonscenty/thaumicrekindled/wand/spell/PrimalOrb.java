package me.moonscenty.thaumicrekindled.wand.spell;

import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class PrimalOrb extends Bolt {
    private static final float BLAST = 2.0F;
    private static final float PORTAL_BLAST = 4.0F;
    // a plain orb goes wrong when a roll of 0-99 comes up at most this
    private static final int GOES_WRONG = 1;
    private static final int GOES_WRONG_IN_PORTAL = 10;
    // original EntityPrimalOrb: slow, barely falling, wandering or steering after a second
    public static final float FLIES = 0.5F;
    private static final double FALLS = 0.001;
    private static final int SETTLES = 20;
    private static final float WANDERS = 0.01F;
    private static final int SPLOTCHES = 10;
    private static final float SPLOTCH_REACH = 6.0F;
    private static final int BURNS_OUT = 5000;
    private static final double LOOKS = 16.0;
    private static final double STEERS = 0.2;
    private static final float FASTEST = 0.2F;

    private boolean seeker;

    public PrimalOrb(EntityType<? extends PrimalOrb> type, Level level) {
        super(type, level);
    }

    public PrimalOrb(Level level, LivingEntity thrower) {
        super(ModEntities.PRIMAL_ORB.get(), level, thrower);
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("seeker", seeker);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        seeker = tag.getBoolean("seeker");
    }

    public PrimalOrb seeking() {
        this.seeker = true;
        return this;
    }

    @Override
    protected double getDefaultGravity() {
        return FALLS;
    }

    @Override
    public void tick() {
        if (!level().isClientSide && inPortal()) {
            lands(new EntityHitResult(this));
            return;
        }
        if (tickCount > SETTLES && !level().isClientSide) {
            if (seeker) {
                steer();
            } else {
                java.util.Random wander = new java.util.Random(getId() + tickCount);
                setDeltaMovement(getDeltaMovement().add((wander.nextFloat() - wander.nextFloat()) * WANDERS,
                        (wander.nextFloat() - wander.nextFloat()) * WANDERS,
                        (wander.nextFloat() - wander.nextFloat()) * WANDERS));
            }
        }
        super.tick();
    }

    // original: the pull is divided by the squared distance, then each axis is held to 0.2
    private void steer() {
        LivingEntity mark = null;
        double nearest = Double.MAX_VALUE;
        for (LivingEntity near : level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(position(), position()).inflate(LOOKS))) {
            double away = distanceToSqr(near);
            // original getEntitiesInRange: the whole box, corners and all
            if (near != getOwner() && near.isAlive() && away < nearest) {
                nearest = away;
                mark = near;
            }
        }
        if (mark == null) {
            return;
        }
        Vec3 pull = new Vec3(mark.getX() - getX(), mark.getY() + mark.getBbHeight() * 0.9 - getY(),
                mark.getZ() - getZ()).scale(STEERS / nearest);
        Vec3 moving = getDeltaMovement().add(pull);
        setDeltaMovement(Mth.clamp(moving.x, -FASTEST, FASTEST), Mth.clamp(moving.y, -FASTEST, FASTEST),
                Mth.clamp(moving.z, -FASTEST, FASTEST));
    }

    @Override
    protected ParticleOptions trail() {
        return null;
    }

    private static final byte BURSTS = 17;

    @Override
    protected void clientTrail() {
        me.moonscenty.thaumicrekindled.client.ProjectileEffects.primalTrail(this);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == BURSTS) {
            me.moonscenty.thaumicrekindled.client.ProjectileEffects.primalBurst(this);
        } else {
            super.handleEntityEvent(id);
        }
    }

    @Override
    protected int lives() {
        return BURNS_OUT;
    }

    @Override
    protected void land(ServerLevel level, HitResult where) {
        level.broadcastEntityEvent(this, BURSTS);
        boolean portal = where.getType() == HitResult.Type.BLOCK && inPortal();
        // original: a blast with no source, so the caster is caught too
        level.explode(null, getX(), getY(), getZ(), portal ? PORTAL_BLAST : BLAST,
                Level.ExplosionInteraction.TNT);
        if (!seeker && random.nextInt(100) <= (portal ? GOES_WRONG_IN_PORTAL : GOES_WRONG)) {
            if (random.nextBoolean()) {
                taintSplosion(level);
            } else {
                BlockPos at = where instanceof BlockHitResult block ? block.getBlockPos() : blockPosition();
                me.moonscenty.thaumicrekindled.aura.node.NodeGeneration.createRandomNodeAt(level, at, random, false, false, true);
            }
        }
    }

    private boolean inPortal() {
        BlockState at = level().getBlockState(BlockPos.containing(getEyePosition()));
        return at.is(Blocks.NETHER_PORTAL) || at.is(Blocks.END_PORTAL) || at.is(Blocks.END_GATEWAY);
    }

    // original taintSplosion: up to ten columns turn to tainted land, fibres on their tops
    private void taintSplosion(ServerLevel level) {
        for (int a = 0; a < SPLOTCHES; a++) {
            int x = getBlockX() + (int) (random.nextFloat() - random.nextFloat() * SPLOTCH_REACH);
            int z = getBlockZ() + (int) (random.nextFloat() - random.nextFloat() * SPLOTCH_REACH);
            BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, new BlockPos(x, 0, z));
            if (random.nextBoolean() && !me.moonscenty.thaumicrekindled.block.taint.TaintSpread.inTaintedLand(level, top)) {
                me.moonscenty.thaumicrekindled.block.taint.TaintSpread.spoil(level, top, true);
                me.moonscenty.thaumicrekindled.block.taint.TaintSpread.spoil(level, top.below(), true);
                if (!level.isEmptyBlock(top.below())) {
                    level.setBlock(top, ModBlocks.TAINT_FIBRE.get().defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
    }
}
