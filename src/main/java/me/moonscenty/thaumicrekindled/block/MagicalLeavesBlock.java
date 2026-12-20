package me.moonscenty.thaumicrekindled.block;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

// original BlockMagicalLeaves: silverwood leaves glint now and then
public class MagicalLeavesBlock extends LeavesBlock {
    private final boolean silver;

    public MagicalLeavesBlock(Properties properties, boolean silver) {
        super(properties);
        this.silver = silver;
    }

    // original updateTick: a leaf more than four steps of leaves from a log rots, not seven
    private static final int REACH = 4;

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(PERSISTENT) && state.getValue(DISTANCE) > REACH;
    }

    @Override
    protected boolean decaying(BlockState state) {
        return !state.getValue(PERSISTENT) && state.getValue(DISTANCE) > REACH;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (silver && random.nextInt(500) == 0 && level instanceof ClientLevel client) {
            me.moonscenty.thaumicrekindled.client.CrystalSparks.sparkle(client,
                    pos.getX() + 0.5 + random.nextFloat() - random.nextFloat(),
                    pos.getY() + 0.5 + random.nextFloat() - random.nextFloat(),
                    pos.getZ() + 0.5 + random.nextFloat() - random.nextFloat(), 2.0F, 7, 0.0F);
        }
    }
}
