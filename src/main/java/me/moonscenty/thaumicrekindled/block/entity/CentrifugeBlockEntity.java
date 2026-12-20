package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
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

// never pushes its output; something above has to draw it off
public class CentrifugeBlockEntity extends SyncedBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects, EssentiaHolder, EssentiaTransport, Spills {
    private static final int SPINS_FOR = 39;
    private static final int LOOKS_EVERY = 5;
    private static final float SPINS_UP = 2.0F;
    private static final float RUNS_DOWN = 0.5F;
    private static final float TOP_SPEED = 20.0F;
    private static final float HALF_TURN = 180.0F;

    @Nullable
    private Holder<Aspect> in;
    @Nullable
    private Holder<Aspect> out;
    private int spinning;
    private int counter;

    private float rotation;
    private float speed;

    public CentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CENTRIFUGE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CentrifugeBlockEntity centrifuge) {
        if (level.hasNeighborSignal(pos)) {
            return;
        }
        if (centrifuge.out == null && centrifuge.in == null && ++centrifuge.counter % LOOKS_EVERY == 0) {
            centrifuge.drawFromBelow(level, pos);
        }
        if (centrifuge.spinning > 0) {
            centrifuge.spinning--;
        }
        if (centrifuge.out == null && centrifuge.in != null && centrifuge.spinning == 0) {
            List<Holder<Aspect>> parts = centrifuge.in.value().components().orElse(List.of());
            // only one component comes out; the other is lost (original)
            centrifuge.out = parts.isEmpty() ? null : parts.get(level.random.nextInt(parts.size()));
            centrifuge.in = null;
            centrifuge.changed();
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, CentrifugeBlockEntity centrifuge) {
        boolean powered = level.hasNeighborSignal(pos);
        if (centrifuge.in != null && !powered && centrifuge.speed < TOP_SPEED) {
            centrifuge.speed += SPINS_UP;
        }
        if ((centrifuge.in == null || powered) && centrifuge.speed > 0.0F) {
            centrifuge.speed = Math.max(0.0F, centrifuge.speed - RUNS_DOWN);
        }
        float before = centrifuge.rotation;
        centrifuge.rotation += centrifuge.speed;
        if (centrifuge.speed > 0.0F && (int) (before / HALF_TURN) != (int) (centrifuge.rotation / HALF_TURN)) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModSounds.PUMP.get(),
                    SoundSource.BLOCKS, 1.0F, 1.0F, false);
        }
    }

    // original drawEssentia: a compound from the tube below, when this pulls harder
    private void drawFromBelow(Level level, BlockPos pos) {
        EssentiaTransport below = EssentiaTransport.beside(level, pos, Direction.DOWN);
        if (below == null || !below.canOutputTo(Direction.UP)) {
            return;
        }
        int mine = suctionAmount(Direction.DOWN);
        if (below.essentiaAmount(Direction.UP) <= 0 || below.suctionAmount(Direction.UP) >= mine
                || mine < below.minimumSuction()) {
            return;
        }
        Holder<Aspect> offered = below.essentiaType(Direction.UP);
        if (offered != null && !offered.value().isPrimal() && below.takeEssentia(offered, 1, Direction.UP) == 1) {
            in = offered;
            spinning = SPINS_FOR;
            changed();
        }
    }

    public float rotation(float partial) {
        return rotation + speed * partial;
    }

    @Override
    public AspectList held() {
        return out == null ? AspectList.EMPTY : AspectList.of(out, 1);
    }

    @Override
    public boolean wants(Holder<Aspect> aspect) {
        return in == null && !aspect.value().isPrimal() && level != null
                && !level.hasNeighborSignal(worldPosition);
    }

    @Override
    public boolean accept(Holder<Aspect> aspect) {
        if (!wants(aspect)) {
            return false;
        }
        in = aspect;
        spinning = SPINS_FOR;
        changed();
        return true;
    }

    @Override
    public boolean release(Holder<Aspect> aspect) {
        if (out == null || out.value() != aspect.value()) {
            return false;
        }
        out = null;
        changed();
        return true;
    }

    @Override
    public boolean connectable(Direction face) {
        return face.getAxis() == Direction.Axis.Y;
    }

    @Override
    public boolean canInputFrom(Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return face == Direction.UP;
    }

    @Nullable
    @Override
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        return null;
    }

    // original: 128 while empty, 64 while spinning, nothing when powered
    @Override
    public int suctionAmount(@Nullable Direction face) {
        if (face != Direction.DOWN || level == null || level.hasNeighborSignal(worldPosition)) {
            return 0;
        }
        return in == null ? 128 : 64;
    }

    @Nullable
    @Override
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        return out;
    }

    @Override
    public int essentiaAmount(@Nullable Direction face) {
        return out != null ? 1 : 0;
    }

    @Override
    public int takeEssentia(Holder<Aspect> aspect, int wanted, @Nullable Direction face) {
        return face != null && canOutputTo(face) && wanted == 1 && release(aspect) ? 1 : 0;
    }

    @Override
    public int addEssentia(Holder<Aspect> aspect, int offered, @Nullable Direction face) {
        if (in != null || aspect.value().isPrimal()) {
            return 0;
        }
        in = aspect;
        spinning = SPINS_FOR;
        changed();
        return 1;
    }

    // the point still spinning is lost, not spilled
    @Override
    public void spill() {
        out = null;
        in = null;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        in = tag.contains("aspectIn") ? ModAspects.byId(tag.getString("aspectIn")) : null;
        out = tag.contains("aspectOut") ? ModAspects.byId(tag.getString("aspectOut")) : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (in != null) {
            tag.putString("aspectIn", in.value().id().toString());
        }
        if (out != null) {
            tag.putString("aspectOut", out.value().id().toString());
        }
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return held().asMap();
    }
}
