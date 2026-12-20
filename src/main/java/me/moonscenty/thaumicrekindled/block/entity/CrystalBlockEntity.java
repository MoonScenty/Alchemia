package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// original TileCrystal: holds nothing, it is there to be drawn
public class CrystalBlockEntity extends BlockEntity {
    public CrystalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRYSTAL.get(), pos, state);
    }
}
