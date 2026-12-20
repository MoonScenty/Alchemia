package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.ArcaneBoreBaseBlock;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ArcaneBoreBaseBlockEntity extends BlockEntity implements EssentiaHolder, EssentiaTransport {
    @Override
    public boolean extendedTube() {
        return true;
    }

    public ArcaneBoreBaseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANE_BORE_BASE.get(), pos, state);
    }

    @Nullable
    private ArcaneBoreBlockEntity bore() {
        if (level == null) {
            return null;
        }
        if (level.getBlockEntity(worldPosition.above()) instanceof ArcaneBoreBlockEntity above) {
            return above;
        }
        return level.getBlockEntity(worldPosition.below()) instanceof ArcaneBoreBlockEntity below ? below : null;
    }

    private Direction nozzle() {
        return getBlockState().getValue(ArcaneBoreBaseBlock.FACING);
    }

    @Override
    public AspectList held() {
        return AspectList.EMPTY;
    }

    @Override
    public boolean wants(Holder<Aspect> aspect) {
        ArcaneBoreBlockEntity bore = bore();
        return aspect.value() == ModAspects.ENTROPY.value() && bore != null && bore.wantsEssentia();
    }

    @Override
    public boolean accept(Holder<Aspect> aspect) {
        ArcaneBoreBlockEntity bore = bore();
        if (!wants(aspect) || bore == null) {
            return false;
        }
        bore.fuel();
        return true;
    }

    @Override
    public boolean connectable(Direction face) {
        return true;
    }

    @Override
    public boolean canInputFrom(Direction face) {
        return true;
    }

    @Override
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        return ModAspects.ENTROPY;
    }

    @Override
    public int suctionAmount(@Nullable Direction face) {
        return face != nozzle() ? 128 : 0;
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return false;
    }

    @Override
    public int takeEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face) {
        return 0;
    }

    @Override
    public int addEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face) {
        return 0;
    }

    @Nullable
    @Override
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        return null;
    }

    @Override
    public int essentiaAmount(@Nullable Direction face) {
        return 0;
    }

    // original TileArcaneBoreBase.drawEssentia
    void drawFromBeside(ArcaneBoreBlockEntity bore) {
        if (level == null) {
            return;
        }
        for (Direction side : Direction.values()) {
            if (EssentiaTransport.draw(level, worldPosition, this, side, ModAspects.ENTROPY)) {
                bore.fuel();
                return;
            }
        }
    }
}
