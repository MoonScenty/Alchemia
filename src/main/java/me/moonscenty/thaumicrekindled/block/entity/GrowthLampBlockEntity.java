package me.moonscenty.thaumicrekindled.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.LampBlock;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GrowthLampBlockEntity extends BlockEntity implements EssentiaHolder, EssentiaTransport {
    // original's values
    private static final int NUDGES = 100;
    private static final int REACHES = 6;
    private static final int SPARKLE = 0x40FF40;

    private int charges;
    private boolean reserve;
    private int drawDelay;
    private final List<BlockPos> columns = new ArrayList<>();
    private BlockPos last;
    private BlockState lastState;

    public GrowthLampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GROWTH_LAMP.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GrowthLampBlockEntity lamp) {
        if (lamp.charges <= 0) {
            if (lamp.reserve) {
                lamp.charges = NUDGES;
                lamp.reserve = false;
                lamp.setChanged();
            } else if (lamp.draw(level, pos)) {
                lamp.charges = NUDGES;
                lamp.setChanged();
            }
        }
        if (!lamp.reserve && lamp.draw(level, pos)) {
            lamp.reserve = true;
            lamp.setChanged();
        }
        boolean lit = lamp.charges > 0;
        if (lit != state.getValue(LampBlock.ENABLED)) {
            level.setBlock(pos, state.setValue(LampBlock.ENABLED, lit), Block.UPDATE_ALL);
        }
        if (lit && level instanceof ServerLevel served) {
            lamp.nudge(served);
        }
    }

    private void nudge(ServerLevel level) {
        // original: a green sparkle once the last plant tended has changed
        if (last != null && level.getBlockState(last) != lastState) {
            me.moonscenty.thaumicrekindled.network.BlockSparkle.send(level, last, SPARKLE);
            lastState = level.getBlockState(last);
        }
        if (columns.isEmpty()) {
            for (int x = -REACHES; x <= REACHES; x++) {
                for (int z = -REACHES; z <= REACHES; z++) {
                    columns.add(worldPosition.offset(x, REACHES, z));
                }
            }
            Collections.shuffle(columns, new java.util.Random(level.random.nextLong()));
        }
        BlockPos top = columns.remove(0);
        for (int y = top.getY(); y >= worldPosition.getY() - REACHES; y--) {
            BlockPos at = new BlockPos(top.getX(), y, top.getZ());
            BlockState there = level.getBlockState(at);
            if (at.distSqr(worldPosition) < REACHES * REACHES && growing(level, at, there)) {
                charges--;
                setChanged();
                last = at.immutable();
                lastState = there;
                // original scheduleBlockUpdate ran the 1.7 growth tick, which is randomTick now
                there.randomTick(level, at, level.random);
                return;
            }
        }
    }

    // grass is skipped: always bonemealable, never finished
    private static boolean growing(ServerLevel level, BlockPos at, BlockState there) {
        if (there.is(Blocks.GRASS_BLOCK)) {
            return false;
        }
        // original: a grown stem still has fruit to set; canes and cacti are tended at the root
        if (there.getBlock() instanceof net.minecraft.world.level.block.StemBlock) {
            return true;
        }
        if (there.is(Blocks.NETHER_WART)) {
            return there.getValue(net.minecraft.world.level.block.NetherWartBlock.AGE)
                    < net.minecraft.world.level.block.NetherWartBlock.MAX_AGE;
        }
        if (there.getBlock() instanceof BonemealableBlock plant) {
            return plant.isValidBonemealTarget(level, at, there);
        }
        return (there.is(Blocks.SUGAR_CANE) || there.is(Blocks.CACTUS)) && !level.getBlockState(at.below()).is(there.getBlock());
    }

    @Override
    public AspectList held() {
        return reserve ? AspectList.of(ModAspects.PLANT, 1) : AspectList.EMPTY;
    }

    @Override
    public boolean wants(Holder<Aspect> aspect) {
        return !reserve && aspect.value() == ModAspects.PLANT.value();
    }

    @Override
    public boolean accept(Holder<Aspect> aspect) {
        if (!wants(aspect)) {
            return false;
        }
        reserve = true;
        setChanged();
        return true;
    }

    private Direction facing() {
        return getBlockState().getValue(LampBlock.FACING);
    }

    // original: every fifth try
    private boolean draw(Level level, BlockPos pos) {
        return ++drawDelay % 5 == 0 && EssentiaTransport.draw(level, pos, this, facing(), ModAspects.PLANT);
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
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        return ModAspects.PLANT;
    }

    // original: no pull while a full reserve waits behind live charges
    @Override
    public int suctionAmount(@Nullable Direction face) {
        return face == facing() && !(reserve && charges > 0) ? 128 : 0;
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

    public int charges() {
        return charges;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        charges = tag.getInt("charges");
        reserve = tag.getBoolean("reserve");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("charges", charges);
        tag.putBoolean("reserve", reserve);
    }
}
