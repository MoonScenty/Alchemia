package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// original TileTable: holds nothing, only drawn
public class TableBlockEntity extends BlockEntity {
    public TableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TABLE.get(), pos, state);
    }
}
