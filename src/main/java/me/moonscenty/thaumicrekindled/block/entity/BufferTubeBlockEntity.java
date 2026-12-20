package me.moonscenty.thaumicrekindled.block.entity;

import net.minecraft.world.level.Level;

import me.moonscenty.thaumicrekindled.block.BellowsBlock;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

// original TileTubeBuffer: holds eight, draws with suction 1, or 32 for each bellows on it
public class BufferTubeBlockEntity extends TubeBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects, EssentiaHolder, Spills {
    public static final int CAPACITY = 8;

    private AspectList held = AspectList.EMPTY;
    // per side: 0 open, 1 choked, 2 shut
    private final byte[] choked = new byte[6];
    private int bellows = -1;

    public BufferTubeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TUBE_BUFFER.get(), pos, state);
    }

    @Override
    protected void update(Level level, BlockPos pos, BlockState state) {
        count++;
        if (bellows < 0 || count % 20 == 0) {
            bellows = BellowsBlock.blowingOn(level, pos, Direction.values());
        }
        if (!level.isClientSide && count % 5 == 0 && held.total() < CAPACITY) {
            for (Direction side : Direction.values()) {
                EssentiaTransport other = EssentiaTransport.beside(level, pos, side);
                if (other == null) {
                    continue;
                }
                Direction back = side.getOpposite();
                if (other.essentiaAmount(back) > 0 && other.suctionAmount(back) < suctionAmount(side)
                        && suctionAmount(side) >= other.minimumSuction()) {
                    Holder<Aspect> offered = other.essentiaType(back);
                    if (offered == null) {
                        offered = other.essentiaType(null);
                    }
                    if (offered != null) {
                        addEssentia(offered, other.takeEssentia(offered, 1, back), side);
                    }
                    return;
                }
            }
        }
    }

    @Override
    public void setSuction(@javax.annotation.Nullable Holder<Aspect> aspect, int amount) {
    }

    @Override
    public Holder<Aspect> suctionType(@javax.annotation.Nullable Direction face) {
        return null;
    }

    @Override
    public int suctionAmount(@javax.annotation.Nullable Direction face) {
        int choke = face == null ? 0 : choked[face.ordinal()];
        return choke == 2 ? 0 : bellows > 0 && choke != 1 ? bellows * 32 : 1;
    }

    @Override
    public Holder<Aspect> essentiaType(@javax.annotation.Nullable Direction face) {
        java.util.List<Holder<Aspect>> kinds = held.sortedByAmount();
        return kinds.isEmpty() || level == null ? null : kinds.get(level.random.nextInt(kinds.size()));
    }

    @Override
    public int essentiaAmount(@javax.annotation.Nullable Direction face) {
        return held.total();
    }

    // original: it holds back while some other side pulls harder for that aspect
    @Override
    public int takeEssentia(Holder<Aspect> aspect, int amount, @javax.annotation.Nullable Direction face) {
        if (face == null || !canOutputTo(face) || level == null) {
            return 0;
        }
        EssentiaTransport asking = EssentiaTransport.beside(level, worldPosition, face);
        int suction = asking == null ? 0 : asking.suctionAmount(face.getOpposite());
        for (Direction side : Direction.values()) {
            if (side == face || !canOutputTo(side)) {
                continue;
            }
            EssentiaTransport other = EssentiaTransport.beside(level, worldPosition, side);
            if (other == null) {
                continue;
            }
            int theirs = other.suctionAmount(side.getOpposite());
            Holder<Aspect> wanting = other.suctionType(side.getOpposite());
            if ((wanting == null || EssentiaTransport.same(wanting, aspect)) && suction < theirs
                    && suctionAmount(side) < theirs) {
                return 0;
            }
        }
        int giving = Math.min(amount, held.get(aspect));
        if (giving <= 0) {
            return 0;
        }
        held = held.reduce(aspect, giving);
        changed();
        return giving;
    }

    @Override
    public int addEssentia(Holder<Aspect> aspect, int amount, @javax.annotation.Nullable Direction face) {
        if (face == null || !canInputFrom(face) || amount != 1 || held.total() >= CAPACITY) {
            return 0;
        }
        held = held.add(aspect, 1);
        changed();
        return 1;
    }

    @Override
    public AspectList held() {
        return held;
    }

    @Override
    public boolean wants(Holder<Aspect> aspect) {
        return held.total() < CAPACITY;
    }

    @Override
    public boolean accept(Holder<Aspect> aspect) {
        if (!wants(aspect)) {
            return false;
        }
        held = held.add(aspect, 1);
        changed();
        return true;
    }

    @Override
    public boolean release(Holder<Aspect> aspect) {
        if (held.get(aspect) <= 0) {
            return false;
        }
        held = held.reduce(aspect, 1);
        changed();
        return true;
    }

    public int choked(Direction side) {
        return choked[side.ordinal()];
    }

    public void choke(Direction side) {
        choked[side.ordinal()] = (byte) ((choked[side.ordinal()] + 1) % 3);
        changed();
    }

    @Override
    public void spill() {
        held = AspectList.EMPTY;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        held = AspectList.read(tag, "held", registries);
        byte[] read = tag.getByteArray("choke");
        for (int side = 0; side < choked.length; side++) {
            choked[side] = side < read.length ? read[side] : 0;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        AspectList.write(tag, "held", held, registries);
        tag.putByteArray("choke", choked.clone());
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return held().asMap();
    }
}
