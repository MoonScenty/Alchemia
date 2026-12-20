package me.moonscenty.thaumicrekindled.entity.golem;

import me.moonscenty.thaumicrekindled.block.GolemFetterBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

public final class GolemFetters {
    private GolemFetters() {
    }

    public static boolean holds(Golem golem) {
        BlockPos below = BlockPos.containing(golem.getX(), Mth.floor(golem.getY()) - 1, golem.getZ());
        if (below.getY() < golem.level().getMinBuildHeight()) {
            return false;
        }
        BlockState state = golem.level().getBlockState(below);
        return state.is(ModBlocks.GOLEM_FETTER.get()) && state.getValue(GolemFetterBlock.POWERED);
    }
}
