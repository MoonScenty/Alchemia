package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// original TileAlchemyFurnaceAdvancedNozzle: lets tubes draw from the furnace, on the side facing away from it
public class AdvancedAlchemicalFurnaceNozzleBlockEntity extends BlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects, EssentiaHolder, EssentiaTransport {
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
    public boolean connectable(Direction face) {
        Direction towards = towardsFurnace();
        return towards != null && face == towards.getOpposite();
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return connectable(face);
    }

    @Override
    public boolean canInputFrom(Direction face) {
        return false;
    }

    @Nullable
    @Override
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        return null;
    }

    @Override
    public int suctionAmount(@Nullable Direction face) {
        return 0;
    }

    @Override
    public int addEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face) {
        return 0;
    }

    @Nullable
    @Override
    // original getAspects()[0]: whatever went in first
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        var aspects = held().asMap().keySet().stream().toList();
        return aspects.isEmpty() ? null : aspects.get(0);
    }

    @Override
    public int essentiaAmount(@Nullable Direction face) {
        Holder<Aspect> first = essentiaType(face);
        return first == null ? 0 : held().get(first);
    }

    @Override
    public int takeEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face) {
        if (face == null || !canOutputTo(face) || held().get(aspect) < amount) {
            return 0;
        }
        for (int done = 0; done < amount; done++) {
            release(aspect);
        }
        return amount;
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return held().asMap();
    }
}
