package me.moonscenty.thaumicrekindled.block.taint;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public abstract class SettlingLayerBlock extends Block {
    private static final int STEP = 2;

    private final int settlesEvery;

    protected SettlingLayerBlock(Properties properties, int settlesEvery) {
        super(properties);
        this.settlesEvery = settlesEvery;
        registerDefaultState(stateDefinition.any().setValue(depthProperty(), full()));
    }

    protected abstract IntegerProperty depthProperty();

    protected abstract int full();

    // gas settles upwards
    protected Direction settlesTowards() {
        return Direction.DOWN;
    }

    protected BlockState withDepth(int depth) {
        return defaultBlockState().setValue(depthProperty(), Math.clamp(depth, 0, full()));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(depthProperty());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, settlesEvery);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        level.scheduleTick(pos, this, settlesEvery);
        return state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        settle(state, level, pos, random);
    }

    protected void settle(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int depth = state.getValue(depthProperty());

        // a layer over nothing falls as one
        BlockPos below = pos.relative(settlesTowards());
        if (roomAt(level, below)) {
            level.removeBlock(pos, false);
            level.setBlock(below, state, Block.UPDATE_ALL);
            return;
        }
        if (level.getBlockState(below).is(this)) {
            int theirs = level.getBlockState(below).getValue(depthProperty());
            int give = Math.min(depth + 1, full() - theirs);
            if (give > 0) {
                level.setBlock(below, withDepth(theirs + give), Block.UPDATE_ALL);
                shrink(level, pos, state, give);
                return;
            }
        }

        if (depth == 0) {
            return;
        }
        List<BlockPos> lower = new ArrayList<>();
        int lowest = depth - STEP;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos next = pos.relative(side);
            int theirs = depthAt(level, next);
            if (theirs != Integer.MAX_VALUE && theirs <= lowest) {
                if (theirs < lowest) {
                    lower.clear();
                    lowest = theirs;
                }
                lower.add(next);
            }
        }
        if (lower.isEmpty()) {
            return;
        }
        BlockPos into = lower.get(random.nextInt(lower.size()));
        level.setBlock(into, withDepth(lowest + 1), Block.UPDATE_ALL);
        shrink(level, pos, state, 1);
    }

    private int depthAt(LevelReader level, BlockPos pos) {
        BlockState there = level.getBlockState(pos);
        if (there.is(this)) {
            return there.getValue(depthProperty());
        }
        return roomAt(level, pos) ? -1 : Integer.MAX_VALUE;
    }

    private static boolean roomAt(LevelReader level, BlockPos pos) {
        BlockState there = level.getBlockState(pos);
        return (there.isAir() || there.canBeReplaced()) && there.getFluidState().isEmpty();
    }

    private void shrink(ServerLevel level, BlockPos pos, BlockState state, int by) {
        int left = state.getValue(depthProperty()) - by;
        if (left < 0) {
            level.removeBlock(pos, false);
        } else {
            level.setBlock(pos, withDepth(left), Block.UPDATE_ALL);
        }
    }
}
