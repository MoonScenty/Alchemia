package me.moonscenty.thaumicrekindled.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.OnewayTubeBlock;
import me.moonscenty.thaumicrekindled.block.RestrictTubeBlock;
import me.moonscenty.thaumicrekindled.block.TubeBlock;
import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

// original TileTube: holds one point, and takes on the strongest suction beside it less one
public class TubeBlockEntity extends SyncedBlockEntity implements EssentiaTransport {
    public static final int CREAK = 0;
    public static final int VENT = 1;
    private static final int VENT_TICKS = 40;
    private static final int VENT_SHOWN = 50;
    private static final int GREY = 0xAAAAAA;

    // shut sides, one bit per Direction ordinal
    public static final ModelProperty<Integer> SHUT = new ModelProperty<>();

    private int shut;
    @Nullable
    protected Holder<Aspect> essentiaType;
    protected int essentiaAmount;
    @Nullable
    protected Holder<Aspect> suctionType;
    protected int suction;
    protected int venting;
    protected int count;
    private int ventColour = GREY;

    public TubeBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.TUBE.get(), pos, state);
    }

    protected TubeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TubeBlockEntity tube) {
        tube.update(level, pos, state);
    }

    protected void update(Level level, BlockPos pos, BlockState state) {
        if (venting > 0) {
            venting--;
        }
        if (count == 0) {
            count = level.random.nextInt(10);
        }
        if (level.isClientSide) {
            if (venting > 0) {
                puff(level, pos);
            }
            return;
        }
        if (venting > 0) {
            return;
        }
        if (++count % 2 == 0) {
            calculateSuction(level, pos, filter(), restricts(), directional());
            checkVenting(level, pos);
            if (essentiaType != null && essentiaAmount == 0) {
                essentiaType = null;
            }
        }
        if (count % 5 == 0 && suction > 0) {
            equalize(level, pos, directional());
        }
    }

    @Nullable
    protected Holder<Aspect> filter() {
        return null;
    }

    protected boolean restricts() {
        return getBlockState().getBlock() instanceof RestrictTubeBlock;
    }

    protected boolean directional() {
        return getBlockState().getBlock() instanceof OnewayTubeBlock;
    }

    // a directional tube is drawn on only from the side it lets out of
    @Nullable
    private Direction outlet() {
        BlockState state = getBlockState();
        return state.getBlock() instanceof OnewayTubeBlock ? state.getValue(OnewayTubeBlock.FACING) : null;
    }

    private void calculateSuction(Level level, BlockPos pos, @Nullable Holder<Aspect> filter, boolean restrict,
            boolean directional) {
        suction = 0;
        suctionType = null;
        for (Direction loc : Direction.values()) {
            if (directional && loc != outlet() || !connectable(loc)) {
                continue;
            }
            EssentiaTransport other = EssentiaTransport.beside(level, pos, loc);
            if (other == null) {
                continue;
            }
            Holder<Aspect> theirs = other.suctionType(loc.getOpposite());
            Holder<Aspect> mine = essentiaType(loc);
            boolean held = essentiaAmount(loc) > 0;
            if (filter != null && theirs != null && !EssentiaTransport.same(theirs, filter)) {
                continue;
            }
            if (filter == null && held && theirs != null && !EssentiaTransport.same(mine, theirs)) {
                continue;
            }
            if (filter != null && held && mine != null && theirs != null && !EssentiaTransport.same(mine, theirs)) {
                continue;
            }
            int suck = other.suctionAmount(loc.getOpposite());
            if (suck > 0 && suck > suction + 1) {
                setSuction(theirs != null ? theirs : filter, restrict ? suck / 2 : suck - 1);
            }
        }
    }

    // original: two suctions of other aspects meet here, and the tube blows off
    private void checkVenting(Level level, BlockPos pos) {
        for (Direction loc : Direction.values()) {
            if (!connectable(loc)) {
                continue;
            }
            EssentiaTransport other = EssentiaTransport.beside(level, pos, loc);
            if (other == null) {
                continue;
            }
            int suck = other.suctionAmount(loc.getOpposite());
            if (suction > 0 && (suck == suction || suck == suction - 1)
                    && !EssentiaTransport.same(suctionType, other.suctionType(loc.getOpposite()))) {
                int which = suctionType == null ? -1 : ModAspects.REGISTRY.getId(suctionType.value());
                level.blockEvent(pos, getBlockState().getBlock(), VENT, which);
                venting = VENT_TICKS;
            }
        }
    }

    private void equalize(Level level, BlockPos pos, boolean directional) {
        if (essentiaAmount > 0) {
            return;
        }
        for (Direction loc : Direction.values()) {
            if (directional && loc == outlet() || !connectable(loc)) {
                continue;
            }
            EssentiaTransport other = EssentiaTransport.beside(level, pos, loc);
            if (other == null) {
                continue;
            }
            Direction back = loc.getOpposite();
            Holder<Aspect> offered = other.essentiaType(back);
            if (!other.canOutputTo(back)
                    || suctionType != null && offered != null && !EssentiaTransport.same(suctionType, offered)
                    || suction <= other.suctionAmount(back) || suction < other.minimumSuction()) {
                continue;
            }
            Holder<Aspect> taking = suctionType;
            if (taking == null) {
                taking = offered != null ? offered : other.essentiaType(null);
            }
            if (taking == null) {
                continue;
            }
            if (addEssentia(taking, other.takeEssentia(taking, 1, back), loc) > 0) {
                if (level.random.nextInt(100) == 0) {
                    level.blockEvent(pos, getBlockState().getBlock(), CREAK, 0);
                }
                return;
            }
        }
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (id == CREAK) {
            if (level != null && level.isClientSide) {
                level.playLocalSound(worldPosition, ModSounds.CREAK.get(), SoundSource.BLOCKS, 1.0F,
                        1.3F + level.random.nextFloat() * 0.2F, false);
            }
            return true;
        }
        if (id == VENT) {
            if (level != null && level.isClientSide) {
                if (venting <= 0) {
                    level.playLocalSound(worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.1F,
                            1.0F + level.random.nextFloat() * 0.1F, false);
                }
                venting = VENT_SHOWN;
                Aspect aspect = type < 0 ? null : ModAspects.REGISTRY.byId(type);
                ventColour = aspect == null ? GREY : aspect.color();
            }
            return true;
        }
        return super.triggerEvent(id, type);
    }

    // each tube blows the same way every time
    private void puff(Level level, BlockPos pos) {
        RandomSource fixed = RandomSource.create(hashCode() * 4L);
        float pitch = fixed.nextFloat() * 360.0F;
        float yaw = fixed.nextFloat() * 360.0F;
        double x = -Mth.sin(yaw * Mth.DEG_TO_RAD) * Mth.cos(pitch * Mth.DEG_TO_RAD);
        double y = -Mth.sin(pitch * Mth.DEG_TO_RAD);
        me.moonscenty.thaumicrekindled.client.TubeVents.puff(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                x / 5.0, y / 5.0, x / 5.0, ventColour);
    }

    public boolean venting() {
        return venting > 0;
    }

    public boolean shut(Direction side) {
        return (shut & 1 << side.ordinal()) != 0;
    }

    public void shut(Direction side, boolean closed) {
        shut = closed ? shut | 1 << side.ordinal() : shut & ~(1 << side.ordinal());
        changed();
    }

    @Override
    public boolean connectable(Direction face) {
        BlockState state = getBlockState();
        return !shut(face) && (!(state.getBlock() instanceof TubeBlock tube) || tube.spare(state, face));
    }

    @Override
    public boolean canInputFrom(Direction face) {
        return connectable(face);
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return connectable(face);
    }

    @Override
    public void setSuction(@Nullable Holder<Aspect> aspect, int amount) {
        suctionType = aspect;
        suction = amount;
    }

    @Nullable
    @Override
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        return suctionType;
    }

    @Override
    public int suctionAmount(@Nullable Direction face) {
        return suction;
    }

    @Nullable
    @Override
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        return essentiaType;
    }

    @Override
    public int essentiaAmount(@Nullable Direction face) {
        return essentiaAmount;
    }

    @Override
    public int takeEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face) {
        if (face == null || !canOutputTo(face) || !EssentiaTransport.same(essentiaType, aspect)
                || essentiaAmount <= 0 || amount <= 0) {
            return 0;
        }
        essentiaAmount--;
        if (essentiaAmount <= 0) {
            essentiaType = null;
        }
        setChanged();
        return 1;
    }

    @Override
    public int addEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face) {
        if (face == null || !canInputFrom(face) || essentiaAmount != 0 || amount <= 0) {
            return 0;
        }
        essentiaType = aspect;
        essentiaAmount++;
        setChanged();
        return 1;
    }

    @Override
    public ModelData getModelData() {
        return ModelData.builder().with(SHUT, shut).build();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        shut = tag.getInt("shut");
        essentiaType = tag.contains("type") ? ModAspects.byId(tag.getString("type")) : null;
        essentiaAmount = tag.getInt("amount");
        suctionType = tag.contains("stype") ? ModAspects.byId(tag.getString("stype")) : null;
        suction = tag.getInt("samount");
        // shut sides live in model data, which must be requested again before a re-render
        if (level != null && level.isClientSide) {
            requestModelDataUpdate();
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (shut != 0) {
            tag.putInt("shut", shut);
        }
        if (essentiaType != null) {
            tag.putString("type", essentiaType.value().id().toString());
        }
        tag.putInt("amount", essentiaAmount);
        if (suctionType != null) {
            tag.putString("stype", suctionType.value().id().toString());
        }
        tag.putInt("samount", suction);
    }
}
