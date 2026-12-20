package me.moonscenty.thaumicrekindled.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;

// original BlockCustomPlant 0 and 1: grows straight into a tree, one random tick in 25 or 50, in light 9
public class MagicalSaplingBlock extends SaplingBlock {
    private final int chance;

    public MagicalSaplingBlock(TreeGrower grower, Properties properties, int chance) {
        super(grower, properties);
        this.chance = chance;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextInt(chance) == 0) {
            advanceTree(level, pos, state.setValue(STAGE, 1), random);
        }
    }

    // original takes no bone meal
    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return false;
    }
}
