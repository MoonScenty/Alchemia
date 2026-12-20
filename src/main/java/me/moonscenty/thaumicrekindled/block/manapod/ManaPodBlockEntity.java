package me.moonscenty.thaumicrekindled.block.manapod;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.entity.SyncedBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ManaPodBlockEntity extends SyncedBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects {
    @Nullable
    private Holder<Aspect> aspect;

    public ManaPodBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MANA_POD.get(), pos, state);
    }

    @Nullable
    public Holder<Aspect> aspect() {
        return aspect;
    }

    public void setAspect(@Nullable Holder<Aspect> aspect) {
        this.aspect = aspect;
        changed();
    }

    // original TileManaPod.checkGrowth: at the third stage the pod takes after its neighbours,
    // their aspects and, twice as likely, what any two of them make together
    public void grow(RandomSource random) {
        if (level == null) {
            return;
        }
        BlockState state = getBlockState();
        int age = state.getValue(ManaPodBlock.AGE);
        if (age < ManaPodBlock.RIPE) {
            age++;
            level.setBlock(worldPosition, state.setValue(ManaPodBlock.AGE, age), Block.UPDATE_ALL);
        }
        if (age > 2) {
            aspect = ripened(level, worldPosition, aspect, age, random);
            changed();
        }
    }

    public static Holder<Aspect> ripened(BlockGetter level, BlockPos pos, @Nullable Holder<Aspect> aspect, int age,
            RandomSource random) {
        if (age == 3) {
            List<Holder<Aspect>> near = new ArrayList<>();
            if (aspect != null) {
                near.add(aspect);
            }
            for (Direction side : Direction.Plane.HORIZONTAL) {
                if (level.getBlockEntity(pos.relative(side)) instanceof ManaPodBlockEntity pod
                        && pod.aspect != null && near.stream().noneMatch(seen -> seen.value() == pod.aspect.value())) {
                    near.add(pod.aspect);
                }
            }
            if (near.size() > 1) {
                List<Holder<Aspect>> picks = new ArrayList<>();
                for (Holder<Aspect> first : near) {
                    picks.add(first);
                    for (Holder<Aspect> second : near) {
                        if (first != second) {
                            ModAspects.combine(first, second).ifPresent(made -> {
                                picks.add(made);
                                picks.add(made);
                            });
                        }
                    }
                }
                aspect = picks.get(random.nextInt(picks.size()));
            } else if (near.size() == 1) {
                aspect = near.getFirst();
            }
        }
        if (aspect == null) {
            aspect = random.nextInt(8) == 0 ? ModAspects.PLANT : ModAspects.randomPrimal(random);
        }
        return aspect;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (aspect != null) {
            tag.putString("aspect", aspect.unwrapKey().orElseThrow().location().toString());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        aspect = tag.contains("aspect") ? ModAspects.byId(tag.getString("aspect")) : null;
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return aspect != null && getBlockState().getValue(ManaPodBlock.AGE) == 7
                ? java.util.Map.of(aspect, 1) : java.util.Map.of();
    }
}
