package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.CrystallizerBlock;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.item.CrystallizedEssenceItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class CrystallizerBlockEntity extends SyncedBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects, EssentiaHolder, EssentiaTransport, Spills {
    private static final int WORKS_EVERY = 5;
    private static final int WORK = 200;
    public static final int VENTS = 0;
    private static final int VENTS_FOR = 7;

    @Nullable
    private Holder<Aspect> aspect;
    private int progress;
    private int counter;

    private float spin;
    private float spinning;
    private float red = 1.0F;
    private float green = 1.0F;
    private float blue = 1.0F;
    private int venting;

    public CrystallizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRYSTALLIZER.get(), pos, state);
    }

    private Direction facing() {
        return getBlockState().getValue(CrystallizerBlock.FACING);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CrystallizerBlockEntity crystallizer) {
        if (++crystallizer.counter % WORKS_EVERY == 0 && !level.hasNeighborSignal(pos)) {
            if (crystallizer.aspect == null) {
                crystallizer.drawFromBehind(level, pos);
                crystallizer.progress = 0;
            } else {
                // original: a slow crawl alone, hurried by earth from the vis net
                int wanted = Math.min(20, Math.max(1, (WORK - crystallizer.progress) / 2));
                crystallizer.progress += 1 + me.moonscenty.thaumicrekindled.aura.visnet.VisNet.drainVis(level, pos,
                        ModAspects.EARTH, wanted) * 2;
                crystallizer.setChanged();
            }
        }
        if (crystallizer.aspect != null && crystallizer.progress >= WORK) {
            crystallizer.eject(level, pos);
            crystallizer.aspect = null;
            crystallizer.progress = 0;
            crystallizer.changed();
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, CrystallizerBlockEntity crystallizer) {
        float r = 1.0F;
        float g = 1.0F;
        float b = 1.0F;
        if (crystallizer.aspect != null) {
            int colour = crystallizer.aspect.value().color();
            r = ((colour >> 16) & 0xFF) / 220.0F;
            g = ((colour >> 8) & 0xFF) / 220.0F;
            b = (colour & 0xFF) / 220.0F;
        }
        crystallizer.red = ease(crystallizer.red, r);
        crystallizer.green = ease(crystallizer.green, g);
        crystallizer.blue = ease(crystallizer.blue, b);

        boolean powered = level.hasNeighborSignal(pos);
        crystallizer.spin += crystallizer.spinning;
        if (crystallizer.spin > 360.0F) {
            crystallizer.spin -= 360.0F;
        }
        if (crystallizer.aspect != null && !powered) {
            crystallizer.spinning = Math.min(20.0F, crystallizer.spinning + 0.1F);
        } else {
            crystallizer.spinning = Math.max(0.0F, crystallizer.spinning - 0.2F);
        }

        if (crystallizer.venting > 0) {
            crystallizer.venting--;
            Direction out = crystallizer.facing().getOpposite();
            var random = level.random;
            // original: a white FXVent out of the back
            me.moonscenty.thaumicrekindled.client.TubeVents.puff(level,
                    pos.getX() + 0.5 + jitter(random) + out.getStepX() / 2.1,
                    pos.getY() + 0.5 + jitter(random) + out.getStepY() / 2.1,
                    pos.getZ() + 0.5 + jitter(random) + out.getStepZ() / 2.1,
                    out.getStepX() / 4.0 + jitter(random), out.getStepY() / 4.0 + jitter(random),
                    out.getStepZ() / 4.0 + jitter(random), 0xFFFFFF);
        }
    }

    private static float ease(float now, float toward) {
        return now < toward ? now + 0.05F : now > toward ? now - 0.05F : now;
    }

    private static double jitter(net.minecraft.util.RandomSource random) {
        return 0.1 - random.nextFloat() * 0.2;
    }

    private void drawFromBehind(Level level, BlockPos pos) {
        EssentiaTransport.fill(level, pos, this, facing(), null);
    }

    private void eject(Level level, BlockPos pos) {
        ItemStack crystal = CrystallizedEssenceItem.of(aspect);
        Direction out = facing().getOpposite();
        IItemHandler container = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(out), facing());
        if (container != null) {
            crystal = ItemHandlerHelper.insertItemStacked(container, crystal, false);
        }
        if (!crystal.isEmpty()) {
            ItemEntity dropped = new ItemEntity(level, pos.getX() + 0.5 + out.getStepX() * 0.65,
                    pos.getY() + 0.5 + out.getStepY() * 0.65, pos.getZ() + 0.5 + out.getStepZ() * 0.65, crystal);
            dropped.setDeltaMovement(out.getStepX() * 0.04, out.getStepY() * 0.04, out.getStepZ() * 0.04);
            level.blockEvent(pos, getBlockState().getBlock(), VENTS, 0);
            level.addFreshEntity(dropped);
        }
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25F,
                2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == VENTS) {
            venting = VENTS_FOR;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    public float spin(float partial) {
        return spin + spinning * partial;
    }

    public int tint() {
        return 0xFF000000 | channel(red) << 16 | channel(green) << 8 | channel(blue);
    }

    private static int channel(float value) {
        return (int) (Math.max(0.0F, Math.min(1.0F, value)) * 255.0F);
    }

    @Override
    public AspectList held() {
        return aspect == null ? AspectList.EMPTY : AspectList.of(aspect, 1);
    }

    @Override
    public boolean wants(Holder<Aspect> offered) {
        return aspect == null && level != null && !level.hasNeighborSignal(worldPosition);
    }

    @Override
    public boolean accept(Holder<Aspect> offered) {
        if (!wants(offered)) {
            return false;
        }
        aspect = offered;
        changed();
        return true;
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
        return false;
    }

    @Nullable
    @Override
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        return null;
    }

    // original: 128 at its face while empty, else 64; nothing when powered
    @Override
    public int suctionAmount(@Nullable Direction face) {
        if (level == null || level.hasNeighborSignal(worldPosition)) {
            return 0;
        }
        return face == facing() && aspect == null ? 128 : 64;
    }

    @Nullable
    @Override
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        return aspect;
    }

    @Override
    public int essentiaAmount(@Nullable Direction face) {
        return aspect == null ? 0 : 1;
    }

    @Override
    public int takeEssentia(Holder<Aspect> wanted, int amount, @Nullable Direction face) {
        return 0;
    }

    @Override
    public int addEssentia(Holder<Aspect> offered, int amount, @Nullable Direction face) {
        return face != null && canInputFrom(face) && amount > 0 && accept(offered) ? 1 : 0;
    }

    @Override
    public void spill() {
        aspect = null;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        aspect = tag.contains("Aspect") ? ModAspects.byId(tag.getString("Aspect")) : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (aspect != null) {
            tag.putString("Aspect", aspect.value().id().toString());
        }
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return held().asMap();
    }
}
