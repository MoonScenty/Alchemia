package me.moonscenty.thaumicrekindled.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

// original BlockUtils.breakFurthestBlock: the leaves round a felled log get a look within 150-300 ticks
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class LeafFall {
    private static final int AROUND = 3;
    private static final int SOONEST = 150;
    private static final int SPREAD = 150;

    private record Due(BlockPos at, long when) {
    }

    private static final Map<ServerLevel, List<Due>> DUE = new WeakHashMap<>();

    private LeafFall() {
    }

    public static void after(ServerLevel level, BlockPos felled) {
        List<Due> due = DUE.computeIfAbsent(level, key -> new ArrayList<>());
        long now = level.getGameTime();
        for (BlockPos at : BlockPos.betweenClosed(felled.offset(-AROUND, -AROUND, -AROUND),
                felled.offset(AROUND, AROUND, AROUND))) {
            if (level.getBlockState(at).getBlock() instanceof LeavesBlock) {
                due.add(new Due(at.immutable(), now + SOONEST + level.random.nextInt(SPREAD)));
            }
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        List<Due> due = DUE.get(level);
        if (due == null || due.isEmpty()) {
            return;
        }
        long now = level.getGameTime();
        due.removeIf(entry -> {
            if (entry.when() > now) {
                return false;
            }
            BlockState there = level.getBlockState(entry.at());
            // a leaf too far from any log rots on this look, as it would on a random tick
            if (there.getBlock() instanceof LeavesBlock && there.isRandomlyTicking()) {
                there.randomTick(level, entry.at(), level.random);
            }
            return true;
        });
    }
}
