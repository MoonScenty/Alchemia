package me.moonscenty.alchemia.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.essentia.EssentiaHolder;
import me.moonscenty.alchemia.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// original TileAlchemyFurnaceAdvancedNozzle: lets tubes draw from the furnace, on the side facing away from it
public class AdvancedAlchemicalFurnaceNozzleBlockEntity extends BlockEntity implements EssentiaHolder {
    public AdvancedAlchemicalFurnaceNozzleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ADVANCED_ALCHEMICAL_FURNACE_NOZZLE.get(), pos, state);
    }

    @Nullable
    public Direction towardsFurnace() {
        if (level == null) {
            return null;
        }
        for (Direction side : Direction.values()) {
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof AdvancedAlchemicalFurnaceBlockEntity) {
                return side;
            }
        }
        return null;
    }

    @Nullable
    public AdvancedAlchemicalFurnaceBlockEntity furnace() {
        Direction towards = towardsFurnace();
        return towards == null ? null
                : (AdvancedAlchemicalFurnaceBlockEntity) level.getBlockEntity(worldPosition.relative(towards));
    }

    @Override
    public AspectList held() {
        AdvancedAlchemicalFurnaceBlockEntity furnace = furnace();
        return furnace == null ? AspectList.EMPTY : furnace.aspects();
    }

    @Override
    public boolean release(Holder<Aspect> aspect) {
        AdvancedAlchemicalFurnaceBlockEntity furnace = furnace();
        return furnace != null && furnace.take(aspect);
    }

    @Override
    public boolean reachableFrom(Direction side) {
        Direction towards = towardsFurnace();
        return towards != null && side == towards.getOpposite();
    }

    @Override
    public boolean takesFrom(Direction side) {
        return false;
    }
}
