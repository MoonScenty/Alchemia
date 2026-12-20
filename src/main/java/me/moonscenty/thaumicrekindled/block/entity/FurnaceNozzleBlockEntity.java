package me.moonscenty.thaumicrekindled.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

// original TileArcaneFurnaceNozzle: a shell cell against the heart that drinks ignis off a tube
public class FurnaceNozzleBlockEntity extends BlockEntity implements EssentiaTransport {
    private static final int DRAWS_EVERY = 5;
    private static final int HURRIES_FOR = 600;
    private static final int DRINKS_BELOW = 60;
    private static final int PULLS_BELOW = 40;
    private static final int PULL = 128;

    private int drawDelay;

    public FurnaceNozzleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FURNACE_NOZZLE.get(), pos, state);
    }

    @Nullable
    private Direction outward() {
        if (level == null) {
            return null;
        }
        for (Direction side : Direction.values()) {
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof InfernalFurnaceBlockEntity) {
                return side.getOpposite();
            }
        }
        return null;
    }

    @Nullable
    private InfernalFurnaceBlockEntity furnace() {
        Direction out = outward();
        return out == null || level == null ? null
                : (InfernalFurnaceBlockEntity) level.getBlockEntity(worldPosition.relative(out.getOpposite()));
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FurnaceNozzleBlockEntity nozzle) {
        Direction out = nozzle.outward();
        InfernalFurnaceBlockEntity furnace = nozzle.furnace();
        if (out == null || furnace == null || furnace.speedy() >= DRINKS_BELOW) {
            return;
        }
        if (++nozzle.drawDelay % DRAWS_EVERY == 0 && EssentiaTransport.draw(level, pos, nozzle, out, ModAspects.FIRE)) {
            furnace.hurry(HURRIES_FOR);
        }
    }

    @Override
    public boolean connectable(Direction face) {
        return outward() != null;
    }

    @Override
    public boolean canInputFrom(Direction face) {
        return outward() != null;
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return false;
    }

    @Override
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        return ModAspects.FIRE;
    }

    @Override
    public int suctionAmount(@Nullable Direction face) {
        InfernalFurnaceBlockEntity furnace = furnace();
        return furnace != null && furnace.speedy() < PULLS_BELOW ? PULL : 0;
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
}
