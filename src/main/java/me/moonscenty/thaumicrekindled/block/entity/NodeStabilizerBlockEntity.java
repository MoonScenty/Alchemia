package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

// TC4 TileNodeStabilizer: the grip is drawn on the client; the lock itself is the node's own check
public class NodeStabilizerBlockEntity extends BlockEntity {
    public static final int STROKE = 37;

    private int count;

    public NodeStabilizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NODE_STABILIZER.get(), pos, state);
    }

    public int count() {
        return count;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, NodeStabilizerBlockEntity stabilizer) {
        if (!level.isClientSide || pos.getY() >= level.getMaxBuildHeight() - 1) {
            return;
        }
        BlockState above = level.getBlockState(pos.above());
        if ((above.is(ModBlocks.AURA_NODE.get()) || above.is(ModBlocks.ENERGIZED_NODE.get()))
                && !level.hasNeighborSignal(pos)) {
            if (stabilizer.count < STROKE) {
                stabilizer.count++;
            }
        } else if (stabilizer.count > 0) {
            stabilizer.count--;
        }
    }

    public AABB renderBox() {
        return new AABB(worldPosition).expandTowards(0.0, 1.0, 0.0);
    }
}
