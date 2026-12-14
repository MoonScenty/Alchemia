package me.moonscenty.alchemia.block.entity;

import javax.annotation.Nullable;

import net.minecraft.world.level.Level;

import me.moonscenty.alchemia.essentia.EssentiaTransport;

import java.util.Optional;

import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.block.JarBlock;
import me.moonscenty.alchemia.essentia.EssentiaHolder;
import me.moonscenty.alchemia.registry.ModAspects;
import me.moonscenty.alchemia.registry.ModBlockEntities;
import me.moonscenty.alchemia.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class JarBlockEntity extends SyncedBlockEntity implements EssentiaHolder, EssentiaTransport {
    private int count;

    // original TileJarFillable: draws from the tube on top every five ticks, a void jar even when full
    public static void tick(Level level, BlockPos pos, BlockState state, JarBlockEntity jar) {
        if (++jar.count % 5 == 0 && (jar.voids() || jar.amount < CAPACITY)) {
            EssentiaTransport.fill(level, pos, jar, Direction.UP,
                    jar.label != null ? jar.label : jar.amount > 0 ? jar.holding : null);
        }
    }

    @Override
    public boolean extendedTube() {
        return true;
    }

    @Override
    public boolean connectable(Direction face) {
        return face == Direction.UP;
    }

    @Override
    public boolean canInputFrom(Direction face) {
        return face == Direction.UP;
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return face == Direction.UP;
    }

    // original: a labelled jar pulls harder, 64 (a void jar 48); a plain one 32
    @Override
    public int minimumSuction() {
        return label != null ? (voids() ? 48 : 64) : 32;
    }

    @Override
    public int suctionAmount(@Nullable Direction face) {
        if (voids()) {
            return label != null && amount < CAPACITY ? 48 : 32;
        }
        return amount < CAPACITY ? (label != null ? 64 : 32) : 0;
    }

    @Nullable
    @Override
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        return label != null ? label : amount > 0 ? holding : null;
    }

    @Nullable
    @Override
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        return amount > 0 ? holding : null;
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
        if (face == null || !canInputFrom(face)) {
            return 0;
        }
        int done = 0;
        while (done < offered && accept(aspect)) {
            done++;
        }
        return done;
    }

    public static final int CAPACITY = 64;
    public static final int STEPS = 4;

    private Holder<Aspect> holding;
    private int amount;
    private Holder<Aspect> label;

    public JarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.JAR.get(), pos, state);
    }

    public Optional<Holder<Aspect>> holding() {
        return Optional.ofNullable(holding);
    }

    public int amount() {
        return amount;
    }

    public Optional<Holder<Aspect>> label() {
        return Optional.ofNullable(label);
    }

    // a labelled jar keeps its aspect even when empty
    public void label(Holder<Aspect> aspect) {
        label = aspect;
        if (aspect != null) {
            holding = aspect;
        } else if (amount == 0) {
            holding = null;
        }
        changed();
    }

    public void pourOut() {
        amount = 0;
        if (label == null) {
            holding = null;
        }
        changed();
    }


    @Override
    public AspectList held() {
        return holding == null ? AspectList.EMPTY : AspectList.of(holding, amount);
    }

    public boolean voids() {
        return getBlockState().getBlock() instanceof me.moonscenty.alchemia.block.VoidJarBlock;
    }

    @Override
    public boolean wants(Holder<Aspect> aspect) {
        if (amount >= CAPACITY && !voids()) {
            return false;
        }
        return label != null ? label.value() == aspect.value() : holding == null || holding.value() == aspect.value();
    }

    @Override
    public boolean accept(Holder<Aspect> aspect) {
        if (!wants(aspect)) {
            return false;
        }
        if (amount >= CAPACITY) {
            return true;
        }
        holding = aspect;
        amount++;
        changed();
        return true;
    }

    @Override
    public boolean release(Holder<Aspect> aspect) {
        if (holding == null || holding.value() != aspect.value() || amount <= 0) {
            return false;
        }
        amount--;
        if (amount == 0 && label == null) {
            holding = null;
        }
        changed();
        return true;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (holding != null && amount > 0) {
            components.set(ModDataComponents.CONTENTS.get(), AspectList.of(holding, amount));
        }
        if (label != null) {
            components.set(ModDataComponents.ESSENTIA.get(), label);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        AspectList inside = components.get(ModDataComponents.CONTENTS.get());
        if (inside != null && !inside.isEmpty()) {
            holding = inside.sortedByAmount().getFirst();
            amount = Math.min(CAPACITY, inside.get(holding));
        }
        label = components.get(ModDataComponents.ESSENTIA.get());
        if (label != null && holding == null) {
            holding = label;
        }
    }

    public int colour() {
        return holding == null ? 0xFFFFFF : holding.value().color();
    }

    @Override
    protected void changed() {
        setChanged();
        if (level == null || level.isClientSide) {
            return;
        }
        int shown = amount <= 0 ? 0 : Math.max(1, amount * STEPS / CAPACITY);
        BlockState updated = getBlockState()
                .setValue(JarBlock.FILL, Math.min(STEPS, shown))
                .setValue(JarBlock.LABELLED, label != null);
        if (updated != getBlockState()) {
            level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
        } else {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        amount = tag.getInt("amount");
        holding = tag.contains("aspect") ? ModAspects.byId(tag.getString("aspect")) : null;
        label = tag.contains("label") ? ModAspects.byId(tag.getString("label")) : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("amount", amount);
        if (holding != null) {
            tag.putString("aspect", holding.value().id().toString());
        }
        if (label != null) {
            tag.putString("label", label.value().id().toString());
        }
    }
}
