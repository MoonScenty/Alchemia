package me.moonscenty.thaumicrekindled.aura.visnet;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.entity.ArcaneWorkbenchBlockEntity;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// TC4 TileMagicWorkbenchCharger: a relay that fills the wand in the workbench below
public class WorkbenchChargerBlockEntity extends VisRelayBlockEntity {
    private static final int DRAW = 5;

    public WorkbenchChargerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WORKBENCH_CHARGER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, WorkbenchChargerBlockEntity charger) {
        charger.tickRelay(level);
        if (level.isClientSide || !(level.getBlockEntity(pos.below()) instanceof ArcaneWorkbenchBlockEntity bench)) {
            return;
        }
        ItemStack wand = bench.wand();
        if (!(wand.getItem() instanceof WandItem)) {
            return;
        }
        boolean filled = false;
        for (Holder<Aspect> aspect : WandItem.withRoom(wand)) {
            int drain = Math.min(DRAW, WandItem.room(wand, aspect));
            int got = drain > 0 ? charger.consumeVis(aspect, drain) : 0;
            if (got > 0) {
                WandItem.addFine(wand, aspect, got);
                filled = true;
            }
        }
        if (filled) {
            bench.setChanged();
        }
    }
}
