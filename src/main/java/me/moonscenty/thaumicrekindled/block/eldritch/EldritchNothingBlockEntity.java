package me.moonscenty.thaumicrekindled.block.eldritch;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// Holds no state; it is only there so the open faces get drawn.
public class EldritchNothingBlockEntity extends BlockEntity {
    public EldritchNothingBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELDRITCH_NOTHING.get(), pos, state);
    }
}
