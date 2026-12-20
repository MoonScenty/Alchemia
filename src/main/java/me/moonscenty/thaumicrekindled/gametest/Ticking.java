package me.moonscenty.thaumicrekindled.gametest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

// ticks every block entity in the test area together, so a whole tube run moves at once
final class Ticking {
    private Ticking() {
    }

    @SuppressWarnings("unchecked")
    static void run(GameTestHelper helper, int ticks) {
        ServerLevel level = helper.getLevel();
        List<BlockPos> found = new ArrayList<>();
        // the bounds start one above relative y 0
        BlockPos.betweenClosedStream(helper.getBounds().inflate(1.0)).forEach(pos -> {
            if (level.getBlockEntity(pos) != null) {
                found.add(pos.immutable());
            }
        });
        for (int tick = 0; tick < ticks; tick++) {
            for (BlockPos pos : found) {
                BlockEntity entity = level.getBlockEntity(pos);
                if (entity == null) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                BlockEntityTicker<BlockEntity> ticker = state.getTicker(level,
                        (BlockEntityType<BlockEntity>) entity.getType());
                if (ticker != null) {
                    ticker.tick(level, pos, state, entity);
                }
            }
        }
    }
}
