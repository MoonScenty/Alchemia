package me.moonscenty.thaumicrekindled.entity.golem;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Original EntityGolemBobber: the float a fishing golem casts; it only bobs, the golem does the catching. */
public class GolemBobber extends Entity {
    @Nullable
    private Golem fisher;
    private boolean inBlock;

    public GolemBobber(EntityType<? extends GolemBobber> type, Level level) {
        super(type, level);
        noCulling = true;
    }

    public GolemBobber(Level level, Golem fisher, BlockPos water) {
        this(ModEntities.GOLEM_BOBBER.get(), level);
        this.fisher = fisher;
        double dx = water.getX() + 0.5 - fisher.getX();
        double dy = water.getY() + 1 - fisher.getY();
        double dz = water.getZ() + 0.5 - fisher.getZ();
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        setDeltaMovement(dx * 0.1, dy * 0.1 + Math.sqrt(length) * 0.08, dz * 0.1);
        setPos(fisher.getX(), fisher.getY(), fisher.getZ());
    }

    @Nullable
    public Golem fisher() {
        return fisher;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double reach = getBoundingBox().getSize() * 4.0 * 64.0;
        return distance < reach * reach;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            if (fisher == null || !fisher.isAlive()) {
                discard();
                return;
            }
            if (random.nextFloat() < 0.02F) {
                server.sendParticles(ParticleTypes.SPLASH, getX() + random.nextFloat() - random.nextFloat(),
                        getY() + random.nextFloat(), getZ() + random.nextFloat() - random.nextFloat(),
                        2 + random.nextInt(2), 0.1, 0.0, 0.1, 0.0);
            }
        }
        if (tickCount > 4000) {
            discard();
            return;
        }
        Vec3 motion = getDeltaMovement();
        if (inBlock) {
            inBlock = false;
            motion = new Vec3(motion.x * random.nextFloat() * 0.2F, motion.y * random.nextFloat() * 0.2F,
                    motion.z * random.nextFloat() * 0.2F);
            setDeltaMovement(motion);
        }
        BlockHitResult hit = level().clip(new ClipContext(position(), position().add(motion),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.MISS) {
            inBlock = true;
            if (!level().getBlockState(hit.getBlockPos()).is(Blocks.WATER)) {
                discard();
            }
        }
        if (inBlock) {
            return;
        }
        move(MoverType.SELF, motion);
        float friction = onGround() || horizontalCollision ? 0.5F : 0.92F;
        AABB box = getBoundingBox();
        double wet = 0.0;
        for (int slice = 0; slice < 5; slice++) {
            double low = box.minY + (box.maxY - box.minY) * slice / 5.0;
            double high = box.minY + (box.maxY - box.minY) * (slice + 1) / 5.0;
            if (inWater(new AABB(box.minX, low, box.minZ, box.maxX, high, box.maxZ))) {
                wet += 0.2;
            }
        }
        motion = getDeltaMovement();
        double vertical = motion.y + 0.04F * (wet * 2.0 - 1.0);
        if (wet > 0.0) {
            friction *= 0.9F;
            vertical *= 0.8;
        }
        setDeltaMovement(motion.x * friction, vertical * friction, motion.z * friction);
    }

    private boolean inWater(AABB box) {
        int x0 = Mth.floor(box.minX);
        int x1 = Mth.ceil(box.maxX);
        int y0 = Mth.floor(box.minY);
        int y1 = Mth.ceil(box.maxY);
        int z0 = Mth.floor(box.minZ);
        int z1 = Mth.ceil(box.maxZ);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int x = x0; x < x1; x++) {
            for (int y = y0; y < y1; y++) {
                for (int z = z0; z < z1; z++) {
                    at.set(x, y, z);
                    var fluid = level().getFluidState(at);
                    if (fluid.is(FluidTags.WATER) && y + fluid.getHeight(level(), at) >= box.minY) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
        return new ClientboundAddEntityPacket(this, entity, fisher != null ? fisher.getId() : -1);
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setDeltaMovement(packet.getXa(), packet.getYa(), packet.getZa());
        if (level().getEntity(packet.getData()) instanceof Golem golem) {
            fisher = golem;
        }
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
