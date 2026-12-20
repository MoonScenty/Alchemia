package me.moonscenty.thaumicrekindled.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.visnet.VisNet;
import me.moonscenty.thaumicrekindled.block.FluxScrubberBlock;
import me.moonscenty.thaumicrekindled.block.taint.FluxGasBlock;
import me.moonscenty.thaumicrekindled.block.taint.FluxGooBlock;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.network.BlockSparkle;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

// original TileFluxScrubber
public class FluxScrubberBlockEntity extends SyncedBlockEntity implements EssentiaHolder, EssentiaTransport {
    private static final int REACH = 16;
    private static final int LOOKS_PER_TICK = 16;
    private static final int POWER_PER_CLEAN = 5;
    private static final int MAX_ESSENTIA = 4;
    private static final int SPARKLE = 0xDD00FF;

    private int essentia;
    private int charges;
    private int power;
    private long[] checklist = new long[0];
    private int next;
    public final int bob = RandomSource.create().nextInt(1000);

    public FluxScrubberBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUX_SCRUBBER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FluxScrubberBlockEntity scrubber) {
        if (scrubber.charges >= 4) {
            scrubber.charges -= 4;
            if (level.random.nextInt(4) == 0) {
                scrubber.essentia = Math.min(MAX_ESSENTIA, scrubber.essentia + 1);
                scrubber.setChanged();
            }
        }
        if (scrubber.power < POWER_PER_CLEAN) {
            scrubber.power += VisNet.drainVis(level, pos, ModAspects.AIR, 10);
        }
        if (scrubber.power >= POWER_PER_CLEAN) {
            scrubber.checkFlux(level, pos);
        }
    }

    private void checkFlux(Level level, BlockPos pos) {
        if (next >= checklist.length) {
            refill(level.random, pos);
        }
        for (int looked = 0; looked < LOOKS_PER_TICK && next < checklist.length; looked++) {
            BlockPos at = BlockPos.of(checklist[next++]);
            BlockState there = level.getBlockState(at);
            if (!(there.getBlock() instanceof FluxGooBlock || there.getBlock() instanceof FluxGasBlock)
                    || at.getCenter().distanceToSqr(pos.getCenter()) >= REACH * REACH) {
                continue;
            }
            power -= POWER_PER_CLEAN;
            int depth = there.getValue(FluxGooBlock.LEVEL);
            level.setBlock(at, depth > 0 ? there.setValue(FluxGooBlock.LEVEL, depth - 1) : Blocks.AIR.defaultBlockState(),
                    Block.UPDATE_ALL);
            if (level instanceof ServerLevel server) {
                BlockSparkle.send(server, at, SPARKLE);
            }
            charges++;
            setChanged();
            return;
        }
    }

    private void refill(RandomSource random, BlockPos pos) {
        int side = REACH * 2 + 1;
        checklist = new long[side * side * side];
        int i = 0;
        for (int a = -REACH; a <= REACH; a++) {
            for (int c = -REACH; c <= REACH; c++) {
                for (int b = -REACH; b <= REACH; b++) {
                    checklist[i++] = pos.offset(a, c, b).asLong();
                }
            }
        }
        for (int at = checklist.length - 1; at > 0; at--) {
            int swap = random.nextInt(at + 1);
            long held = checklist[at];
            checklist[at] = checklist[swap];
            checklist[swap] = held;
        }
        next = 0;
    }

    public Direction facing() {
        return getBlockState().getValue(FluxScrubberBlock.FACING);
    }

    @Override
    public AspectList held() {
        return essentia > 0 ? AspectList.of(ModAspects.MAGIC, essentia) : AspectList.EMPTY;
    }

    @Override
    public boolean release(Holder<Aspect> aspect) {
        if (essentia <= 0 || !aspect.is(ModAspects.MAGIC.getKey())) {
            return false;
        }
        essentia--;
        setChanged();
        return true;
    }

    @Override
    public boolean connectable(Direction face) {
        return face == facing();
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return face == facing();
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

    @Override
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        return ModAspects.MAGIC;
    }

    @Override
    public int essentiaAmount(@Nullable Direction face) {
        return essentia;
    }

    @Override
    public int takeEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face) {
        if (face == null || !canOutputTo(face) || !aspect.is(ModAspects.MAGIC.getKey())) {
            return 0;
        }
        int giving = Math.min(amount, essentia);
        essentia -= giving;
        setChanged();
        return giving;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("charges", charges);
        tag.putInt("power", power);
        tag.putInt("essentia", essentia);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        charges = tag.getInt("charges");
        power = tag.getInt("power");
        essentia = tag.getInt("essentia");
    }
}
