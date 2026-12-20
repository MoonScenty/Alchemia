package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// original TileInfusionPillar: holds nothing, only gives the pillar its own renderer
public class ArcanePillarBlockEntity extends BlockEntity {
    public ArcanePillarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANE_PILLAR.get(), pos, state);
    }
}
