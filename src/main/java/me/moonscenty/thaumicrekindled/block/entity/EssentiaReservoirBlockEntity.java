package me.moonscenty.thaumicrekindled.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.EssentiaReservoirBlock;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

// original TileEssentiaReservoir: 256 of anything, reached through one face only
public class EssentiaReservoirBlockEntity extends SyncedBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects, EssentiaHolder, EssentiaTransport {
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

    private int fills;

    // original TileEssentiaReservoir: draws from its face every five ticks, with suction 24
    public static void serverTick(Level level, BlockPos pos, BlockState state, EssentiaReservoirBlockEntity reservoir) {
        if (++reservoir.fills % 5 == 0 && reservoir.essentia.total() < CAPACITY) {
            EssentiaTransport.fill(level, pos, reservoir, reservoir.facing(), null);
        }
    }

    @Override
    public boolean connectable(Direction face) {
        return face == facing();
    }

    @Override
    public boolean canInputFrom(Direction face) {
        return face == facing();
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return face == facing();
    }

    @Override
    public int minimumSuction() {
        return 24;
    }

    @Nullable
    @Override
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        return null;
    }

    @Override
    public int suctionAmount(@Nullable Direction face) {
        return essentia.total() < CAPACITY ? 24 : 0;
    }

    // original: only an unsided ask learns what is inside
    @Nullable
    @Override
    // original getAspects()[0]: whatever went in first
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        var aspects = essentia.asMap().keySet().stream().toList();
        return face == null && !aspects.isEmpty() ? aspects.get(0) : null;
    }

    @Override
    public int essentiaAmount(@Nullable Direction face) {
        return essentia.total();
    }

    @Override
    public int takeEssentia(Holder<Aspect> aspect, int wanted, @Nullable Direction face) {
        if (face == null || !canOutputTo(face) || essentia.get(aspect) < wanted) {
            return 0;
        }
        essentia = essentia.reduce(aspect, wanted);
        changed();
        return wanted;
    }

    @Override
    public int addEssentia(Holder<Aspect> aspect, int offered, @Nullable Direction face) {
        if (face == null || !canInputFrom(face)) {
            return 0;
        }
        int done = 0;
        while (done < offered && accept(aspect)) {
            done++;
        }
        return done;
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

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return held().asMap();
    }
}
