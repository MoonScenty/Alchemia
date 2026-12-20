package me.moonscenty.thaumicrekindled.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import java.util.Optional;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AlembicBlockEntity extends SyncedBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects, EssentiaHolder, EssentiaTransport, Spills {
    @Override
    public boolean extendedTube() {
        return true;
    }

    public static final int CAPACITY = 32;

    private Holder<Aspect> holding;
    private int amount;
    private Holder<Aspect> filter;

    public AlembicBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALEMBIC.get(), pos, state);
    }

    public Optional<Holder<Aspect>> holding() {
        return Optional.ofNullable(holding);
    }

    public int amount() {
        return amount;
    }

    public boolean isEmpty() {
        return amount <= 0;
    }

    public Optional<Holder<Aspect>> filter() {
        return Optional.ofNullable(filter);
    }

    // original TileAlembic.facing: the label sits there and tubes never join there
    public Direction labelFace() {
        return getBlockState().hasProperty(me.moonscenty.thaumicrekindled.block.AlembicBlock.FACING)
                ? getBlockState().getValue(me.moonscenty.thaumicrekindled.block.AlembicBlock.FACING) : Direction.NORTH;
    }

    public void label(Holder<Aspect> aspect) {
        filter = aspect;
        changed();
    }

    public void unlabel() {
        filter = null;
        changed();
    }

    public void draw(int points) {
        amount = Math.max(0, amount - points);
        if (amount == 0) {
            holding = null;
        }
        changed();
    }

    // original TileAlembic: tubes may only draw from it, never through the label or the bottom
    @Override
    public boolean connectable(Direction face) {
        return face != labelFace() && face != Direction.DOWN;
    }

    @Override
    public boolean canInputFrom(Direction face) {
        return false;
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return connectable(face);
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

    @Nullable
    @Override
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        return holding;
    }

    @Override
    public int essentiaAmount(@Nullable Direction face) {
        return amount;
    }

    @Override
    public int takeEssentia(Holder<Aspect> aspect, int wanted, @Nullable Direction face) {
        if (face == null || !canOutputTo(face) || holding == null || holding.value() != aspect.value()
                || amount < wanted) {
            return 0;
        }
        for (int done = 0; done < wanted; done++) {
            release(aspect);
        }
        return wanted;
    }

    @Override
    public int addEssentia(Holder<Aspect> aspect, int offered, @Nullable Direction face) {
        return 0;
    }

    // original TileAlembicRenderer: a nozzle toward anything joined there but a plain tube
    public boolean feeds(Direction side) {
        // original: a nozzle on any side it gives to, the top included
        if (level == null || side == Direction.DOWN || !canOutputTo(side)) {
            return false;
        }
        EssentiaTransport there = EssentiaTransport.beside(level, worldPosition, side);
        return there != null && (!(there instanceof TubeBlockEntity) || there instanceof BufferTubeBlockEntity);
    }

    @Override
    public AspectList held() {
        return holding == null ? AspectList.EMPTY : AspectList.of(holding, amount);
    }

    @Override
    public boolean release(Holder<Aspect> aspect) {
        if (holding == null || holding.value() != aspect.value() || amount <= 0) {
            return false;
        }
        amount--;
        if (amount == 0) {
            holding = null;
        }
        changed();
        return true;
    }

    @Override
    public boolean wants(Holder<Aspect> aspect) {
        return amount < CAPACITY && (filter == null || filter.value() == aspect.value())
                && (holding == null || holding.value() == aspect.value());
    }

    @Override
    public boolean accept(Holder<Aspect> aspect) {
        if (!wants(aspect)) {
            return false;
        }
        holding = aspect;
        amount++;
        changed();
        return true;
    }

    public void pourOut() {
        spill();
        changed();
    }

    @Override
    public void spill() {
        holding = null;
        amount = 0;
    }

    public int colour() {
        return holding == null ? 0xFFFFFF : holding.value().color();
    }

    @Override
    protected void changed() {
        changed(Block.UPDATE_ALL);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        amount = tag.getInt("amount");
        holding = tag.contains("aspect") ? ModAspects.byId(tag.getString("aspect")) : null;
        filter = tag.contains("filter") ? ModAspects.byId(tag.getString("filter")) : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("amount", amount);
        if (holding != null) {
            tag.putString("aspect", holding.value().id().toString());
        }
        if (filter != null) {
            tag.putString("filter", filter.value().id().toString());
        }
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return held().asMap();
    }
}
