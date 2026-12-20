package me.moonscenty.thaumicrekindled.block.eldritch;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class EldritchCapBlockEntity extends BlockEntity {
    public EldritchCapBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELDRITCH_CAP.get(), pos, state);
    }
}
