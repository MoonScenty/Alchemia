package me.moonscenty.thaumicrekindled.entity.golem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;

/** Original's AIOpenDoor: opens wooden doors and fence gates on the way and shuts them behind. */
public class GolemDoorGoal extends Goal {
    private final Golem golem;
    private BlockPos door = BlockPos.ZERO;
    private boolean passed;
    private float startX;
    private float startZ;
    private int count;
    private int closeDelay;

    public GolemDoorGoal(Golem golem) {
        this.golem = golem;
    }

    @Override
    public boolean canUse() {
        if (!golem.horizontalCollision) {
            return false;
        }
        Path path = golem.getNavigation().getPath();
        if (path == null || path.isDone()) {
            return false;
        }
        for (int index = 0; index < Math.min(path.getNextNodeIndex() + 2, path.getNodeCount()); index++) {
            Node node = path.getNode(index);
            door = node.asBlockPos();
            if (golem.distanceToSqr(door.getX(), golem.getY(), door.getZ()) <= 2.25 && usable(door)) {
                return true;
            }
        }
        door = golem.blockPosition();
        return usable(door);
    }

    private boolean usable(BlockPos pos) {
        BlockState state = golem.level().getBlockState(pos);
        // original: the one wooden door and the one fence gate; here every wooden kind of each
        return state.getBlock() instanceof DoorBlock && state.is(BlockTags.WOODEN_DOORS)
                || state.getBlock() instanceof FenceGateBlock && state.is(BlockTags.FENCE_GATES);
    }

    @Override
    public boolean canContinueToUse() {
        return closeDelay > 0 && count > 0 && !passed;
    }

    // original updateTask ran every tick; its counters are in ticks
    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        count = 100;
        closeDelay = 20;
        passed = false;
        startX = (float) (door.getX() + 0.5 - golem.getX());
        startZ = (float) (door.getZ() + 0.5 - golem.getZ());
        swing(true);
    }

    @Override
    public void tick() {
        closeDelay--;
        count--;
        float dx = (float) (door.getX() + 0.5 - golem.getX());
        float dz = (float) (door.getZ() + 0.5 - golem.getZ());
        if (startX * dx + startZ * dz < 0.0F) {
            passed = true;
        }
    }

    @Override
    public void stop() {
        swing(false);
    }

    private void swing(boolean open) {
        Level level = golem.level();
        BlockState state = level.getBlockState(door);
        if (state.getBlock() instanceof DoorBlock doorBlock) {
            doorBlock.setOpen(golem, level, state, door, open);
        } else if (state.getBlock() instanceof FenceGateBlock && state.getValue(FenceGateBlock.OPEN) != open) {
            if (open) {
                Direction facing = golem.getDirection();
                if (state.getValue(FenceGateBlock.FACING) == facing.getOpposite()) {
                    state = state.setValue(FenceGateBlock.FACING, facing);
                }
            }
            level.setBlock(door, state.setValue(FenceGateBlock.OPEN, open), 3);
            level.playSound(null, door, open ? SoundEvents.FENCE_GATE_OPEN : SoundEvents.FENCE_GATE_CLOSE,
                    SoundSource.BLOCKS, 1.0F, level.random.nextFloat() * 0.1F + 0.9F);
        }
    }
}
