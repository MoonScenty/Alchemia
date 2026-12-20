package me.moonscenty.thaumicrekindled.block.eldritch;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

// original BlockFluidDeath is a BlockFluidFinite of four quanta: it spreads by thinning out, never by copying itself
public final class LiquidDeathFluid {
    public static final int QUANTA = 4;

    private LiquidDeathFluid() {
    }

    public static int quanta(BlockState state) {
        if (!state.is(ModBlocks.LIQUID_DEATH.get())) {
            return 0;
        }
        return atLevel(state.getValue(LiquidBlock.LEVEL));
    }

    public static int atLevel(int level) {
        return level == 0 || level >= 8 ? QUANTA : Math.max(1, QUANTA - (level + 1) / 2);
    }

    private static BlockState of(int quanta) {
        return ModBlocks.LIQUID_DEATH.get().defaultBlockState()
                .setValue(LiquidBlock.LEVEL, quanta >= QUANTA ? 0 : 2 * (QUANTA - quanta));
    }

    private static boolean room(BlockState state) {
        return state.getFluidState().isEmpty() && (state.isAir() || state.canBeReplaced());
    }

    private static void set(Level level, BlockPos at, int quanta) {
        BlockState there = level.getBlockState(at);
        if (quanta(there) == quanta && (quanta > 0 || !there.is(ModBlocks.LIQUID_DEATH.get()))) {
            return;
        }
        level.setBlock(at, quanta <= 0 ? Blocks.AIR.defaultBlockState() : of(quanta), Block.UPDATE_ALL);
    }

    static void flow(Level level, BlockPos pos) {
        int quanta = quanta(level.getBlockState(pos));
        if (quanta <= 0) {
            return;
        }
        BlockPos below = pos.below();
        BlockState under = level.getBlockState(below);
        int beneath = under.is(ModBlocks.LIQUID_DEATH.get()) ? quanta(under) : room(under) ? 0 : -1;
        if (beneath >= 0 && beneath < QUANTA) {
            int moved = Math.min(quanta, QUANTA - beneath);
            set(level, below, beneath + moved);
            quanta -= moved;
            set(level, pos, quanta);
            if (quanta == 0) {
                return;
            }
        }
        // what is already liquid comes first, so a settled pool does not wander
        List<BlockPos> wet = new ArrayList<>();
        List<BlockPos> dry = new ArrayList<>();
        int total = quanta;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos at = pos.relative(side);
            BlockState there = level.getBlockState(at);
            if (there.is(ModBlocks.LIQUID_DEATH.get())) {
                total += quanta(there);
                wet.add(at);
            } else if (room(there)) {
                dry.add(at);
            }
        }
        if (wet.isEmpty() && dry.isEmpty()) {
            return;
        }
        int count = 1 + wet.size() + dry.size();
        int each = total / count;
        int spare = total % count;
        set(level, pos, each + (spare-- > 0 ? 1 : 0));
        for (BlockPos at : wet) {
            set(level, at, each + (spare-- > 0 ? 1 : 0));
        }
        for (BlockPos at : dry) {
            set(level, at, each + (spare-- > 0 ? 1 : 0));
        }
    }

    public static class Source extends BaseFlowingFluid.Source {
        public Source(Properties properties) {
            super(properties);
        }

        @Override
        public void tick(Level level, BlockPos pos, FluidState state) {
            flow(level, pos);
        }
    }

    public static class Flowing extends BaseFlowingFluid.Flowing {
        public Flowing(Properties properties) {
            super(properties);
        }

        @Override
        public void tick(Level level, BlockPos pos, FluidState state) {
            flow(level, pos);
        }
    }
}
