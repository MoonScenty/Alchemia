package me.moonscenty.thaumicrekindled.block.entity;

import java.util.List;

import me.moonscenty.thaumicrekindled.block.LevitatorBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// original TileLifter
public class LevitatorBlockEntity extends BlockEntity {
    private static final int EACH = 10;
    private static final int RECOUNT = 100;
    private static final double PUSH = 0.1;
    private static final double MOST = 0.35;
    private static final double SLOWED = 0.9;

    private int counter;
    private int reach;
    private boolean recount = true;

    public LevitatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LEVITATOR.get(), pos, state);
    }

    // ticks on both sides: each client moves its own player
    public static void tick(Level level, BlockPos pos, BlockState state, LevitatorBlockEntity levitator) {
        boolean powered = powered(level, pos);
        if (!level.isClientSide && powered == state.getValue(LevitatorBlock.ENABLED)) {
            level.setBlock(pos, state.setValue(LevitatorBlock.ENABLED, !powered), Block.UPDATE_CLIENTS);
        }
        if (levitator.recount || ++levitator.counter % RECOUNT == 0) {
            levitator.recount = false;
            levitator.reach = reach(level, pos);
        }
        if (levitator.reach > 0 && !powered) {
            levitator.lift(level);
        }
    }

    // original: 10, and 10 more for each unpowered lifter stacked under it; up to the first opaque block
    private static int reach(Level level, BlockPos pos) {
        int most = EACH;
        for (BlockPos below = pos.below(); level.getBlockState(below).is(ModBlocks.LEVITATOR.get())
                && !level.hasNeighborSignal(below); below = below.below()) {
            most += EACH;
        }
        int reach = 0;
        while (reach < most) {
            BlockPos at = pos.above(1 + reach);
            if (level.getBlockState(at).isSolidRender(level, at)) {
                break;
            }
            reach++;
        }
        return reach;
    }

    public static boolean powered(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
    }

    private void lift(Level level) {
        AABB within = new AABB(worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(),
                worldPosition.getX() + 1, worldPosition.getY() + 1 + reach, worldPosition.getZ() + 1);
        List<Entity> found = level.getEntitiesOfClass(Entity.class, within,
                entity -> entity instanceof ItemEntity || entity.isPushable() || entity instanceof AbstractHorse);
        for (Entity entity : found) {
            if (level.isClientSide) {
                if (entity.isControlledByLocalInstance()) {
                    push(entity);
                }
                continue;
            }
            if (!(entity instanceof Player) && !(entity.getControllingPassenger() instanceof Player)) {
                push(entity);
                entity.hasImpulse = true;
            }
            entity.resetFallDistance();
        }
    }

    // original: crouching only slows a fall
    private static void push(Entity entity) {
        Vec3 moving = entity.getDeltaMovement();
        if (entity.isShiftKeyDown()) {
            if (moving.y < 0) {
                entity.setDeltaMovement(moving.x, moving.y * SLOWED, moving.z);
            }
        } else if (moving.y < MOST) {
            entity.setDeltaMovement(moving.x, moving.y + PUSH, moving.z);
        }
        entity.resetFallDistance();
    }

    // original updateLifterStack marks the lifters under a changed one
    public static void recountBelow(Level level, BlockPos pos) {
        for (BlockPos below = pos.below(); level.getBlockState(below).is(ModBlocks.LEVITATOR.get());
                below = below.below()) {
            if (level.getBlockEntity(below) instanceof LevitatorBlockEntity levitator) {
                levitator.recount = true;
            }
        }
    }

    public int reach() {
        return reach;
    }
}
