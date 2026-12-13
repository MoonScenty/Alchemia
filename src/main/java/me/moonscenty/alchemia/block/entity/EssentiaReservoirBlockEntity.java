package me.moonscenty.alchemia.block.entity;

import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.block.EssentiaReservoirBlock;
import me.moonscenty.alchemia.essentia.EssentiaHolder;
import me.moonscenty.alchemia.registry.ModBlockEntities;
import me.moonscenty.alchemia.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// original TileEssentiaReservoir: 256 of anything, reached through one face only
public class EssentiaReservoirBlockEntity extends SyncedBlockEntity implements EssentiaHolder {
    public static final int CAPACITY = 256;
    private static final int COLOUR_EVERY = 20;

    private AspectList essentia = AspectList.EMPTY;

    // client only: the colour eases towards each aspect held in turn
    private int count;
    private float red = 1.0F;
    private float green = 1.0F;
    private float blue = 1.0F;
    private float redStep;
    private float greenStep;
    private float blueStep;
    private boolean showing;

    public EssentiaReservoirBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESSENTIA_RESERVOIR.get(), pos, state);
    }

    public Direction facing() {
        return getBlockState().getValue(EssentiaReservoirBlock.FACING);
    }

    public int total() {
        return essentia.total();
    }

    public float red() {
        return red;
    }

    public float green() {
        return green;
    }

    public float blue() {
        return blue;
    }

    public boolean showing() {
        return showing;
    }

    @Override
    public AspectList held() {
        return essentia;
    }

    @Override
    public boolean wants(Holder<Aspect> aspect) {
        return essentia.total() < CAPACITY;
    }

    @Override
    public boolean accept(Holder<Aspect> aspect) {
        if (!wants(aspect)) {
            return false;
        }
        essentia = essentia.add(aspect, 1);
        changed();
        return true;
    }

    @Override
    public boolean release(Holder<Aspect> aspect) {
        if (essentia.get(aspect) <= 0) {
            return false;
        }
        essentia = essentia.reduce(aspect, 1);
        changed();
        return true;
    }

    @Override
    public boolean reachableFrom(Direction side) {
        return side == facing();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, EssentiaReservoirBlockEntity reservoir) {
        reservoir.count++;
        int held = reservoir.essentia.total();
        if (held <= 0) {
            return;
        }
        // original: the fuller it is, the more it creaks
        if (level.random.nextInt(Math.max(1, 500 - held)) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModSounds.CREAK.get(),
                    SoundSource.BLOCKS, 1.0F, 1.4F + level.random.nextFloat() * 0.2F, false);
        }
        var aspects = reservoir.essentia.sortedByName();
        if (reservoir.count % COLOUR_EVERY == 0 && !aspects.isEmpty()) {
            int colour = aspects.get(reservoir.count / COLOUR_EVERY % aspects.size()).value().color();
            reservoir.redStep = (reservoir.red - (colour >> 16 & 0xFF) / 255.0F) / COLOUR_EVERY;
            reservoir.greenStep = (reservoir.green - (colour >> 8 & 0xFF) / 255.0F) / COLOUR_EVERY;
            reservoir.blueStep = (reservoir.blue - (colour & 0xFF) / 255.0F) / COLOUR_EVERY;
            reservoir.showing = true;
        }
        if (reservoir.showing) {
            reservoir.red -= reservoir.redStep;
            reservoir.green -= reservoir.greenStep;
            reservoir.blue -= reservoir.blueStep;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        AspectList.write(tag, "essentia", essentia, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        essentia = AspectList.read(tag, "essentia", registries);
        if (essentia.total() > CAPACITY) {
            essentia = AspectList.EMPTY;
        }
    }
}
