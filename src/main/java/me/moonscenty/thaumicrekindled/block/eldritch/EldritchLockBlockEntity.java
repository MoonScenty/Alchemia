package me.moonscenty.thaumicrekindled.block.eldritch;

import me.moonscenty.thaumicrekindled.block.entity.SyncedBlockEntity;
import me.moonscenty.thaumicrekindled.outer.BossRooms;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class EldritchLockBlockEntity extends SyncedBlockEntity {
    public static final int TURNING = 100;

    // -1 until a tablet is inserted, then ticks since
    private int count = -1;
    private Direction facing = Direction.NORTH;

    public EldritchLockBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELDRITCH_LOCK.get(), pos, state);
    }

    public int count() {
        return count;
    }

    public Direction facing() {
        return facing;
    }

    public void setFacing(Direction facing) {
        this.facing = facing;
        changed();
    }

    public boolean waiting() {
        return count < 0;
    }

    public void turn() {
        count = 0;
        changed();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, EldritchLockBlockEntity lock) {
        if (lock.count == -1) {
            return;
        }
        lock.count++;
        if (level.isClientSide) {
            return;
        }
        if (lock.count % 5 == 0) {
            level.playSound(null, pos, ModSounds.PUMP.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        if (lock.count > TURNING && level instanceof ServerLevel served) {
            level.playSound(null, pos, ModSounds.ICE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
            BossRooms.wake(served, pos);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putByte("facing", (byte) facing.get3DDataValue());
        tag.putShort("count", (short) count);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        facing = Direction.from3DDataValue(tag.getByte("facing"));
        count = tag.contains("count") ? tag.getShort("count") : -1;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2.25);
    }
}
