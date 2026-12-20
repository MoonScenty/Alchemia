package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

// original TileHole.surroundwithsparkles: a sparkle along each edge where an open side meets a solid one
public final class HoleEffects {
    private HoleEffects() {
    }

    public static void edges(Level world, BlockPos pos) {
        if (!(world instanceof ClientLevel level)) {
            return;
        }
        for (Direction open : Direction.values()) {
            BlockPos beside = pos.relative(open);
            if (solid(level, beside) || level.getBlockState(beside).is(ModBlocks.HOLE.get())) {
                continue;
            }
            for (Direction shut : Direction.values()) {
                if (shut.getAxis() == open.getAxis() || !solid(level, pos.relative(shut))) {
                    continue;
                }
                double[] at = {pos.getX(), pos.getY(), pos.getZ()};
                put(at, open);
                put(at, shut);
                for (Direction.Axis along : Direction.Axis.values()) {
                    if (along != open.getAxis() && along != shut.getAxis()) {
                        at[along.ordinal()] += level.random.nextFloat();
                    }
                }
                CrystalSparks.sparkle(level, at[0], at[1], at[2], 1.5F, 2, 0.0F);
            }
        }
    }

    private static void put(double[] at, Direction side) {
        if (side.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            at[side.getAxis().ordinal()] += 1.0;
        }
    }

    static boolean solid(Level level, BlockPos pos) {
        return level.getBlockState(pos).isSolidRender(level, pos);
    }
}
