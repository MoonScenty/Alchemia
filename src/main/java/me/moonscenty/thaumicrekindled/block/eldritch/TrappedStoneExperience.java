package me.moonscenty.thaumicrekindled.block.eldritch;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

// original Forge BreakEvent: silk touch takes the experience only from blocks it could lift whole,
// and a block with a tile entity cannot be, so the runed stone and the crusted opening still pay out
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class TrappedStoneExperience {
    private TrappedStoneExperience() {
    }

    @SubscribeEvent
    public static void onDrops(BlockDropsEvent event) {
        BlockState state = event.getState();
        if (event.getBreaker() instanceof net.minecraft.world.entity.player.Player && event.getDroppedExperience() == 0
                && (state.getBlock() instanceof RunedStoneBlock || state.getBlock() instanceof CrabSpawnerBlock)) {
            event.setDroppedExperience(state.getExpDrop(event.getLevel(), event.getPos(), event.getBlockEntity(),
                    event.getBreaker(), event.getTool()));
        }
    }
}
