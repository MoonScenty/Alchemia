package me.moonscenty.thaumicrekindled.block.entity;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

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
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class FertilityLampBlockEntity extends BlockEntity implements EssentiaHolder, EssentiaTransport {
    // original's values
    private static final int HOLDS = 4;
    private static final int EVERY = 300;
    private static final int REACHES = 7;
    private static final int CROWD = 7;
    private static final int A_PAIR = 2;

    private int charges;
    private int count;
    private int drawDelay;

    public FertilityLampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERTILITY_LAMP.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FertilityLampBlockEntity lamp) {
        if (lamp.charges < HOLDS && ++lamp.drawDelay % 5 == 0
                && EssentiaTransport.draw(level, pos, lamp, lamp.facing(), ModAspects.LIFE)) {
            lamp.charges++;
            lamp.setChanged();
        }
        boolean lit = lamp.charges > 0;
        if (lit != state.getValue(LampBlock.ENABLED)) {
            level.setBlock(pos, state.setValue(LampBlock.ENABLED, lit), Block.UPDATE_ALL);
        }
        if (lamp.charges > 1 && lamp.count++ % EVERY == 0) {
            lamp.matchmake(level);
        }
    }

    public void matchmake(Level level) {
        List<Animal> near = level.getEntitiesOfClass(Animal.class,
                new AABB(worldPosition).inflate(REACHES));
        for (Animal one : near) {
            if (!free(one)) {
                continue;
            }
            List<Animal> kind = near.stream().filter(other -> other.getType() == one.getType()).toList();
            if (kind.size() > CROWD) {
                continue;
            }
            Animal partner = null;
            for (Animal other : kind) {
                if (!free(other)) {
                    continue;
                }
                if (partner != null) {
                    charges -= A_PAIR;
                    setChanged();
                    other.setInLove(null);
                    partner.setInLove(null);
                    return;
                }
                partner = other;
            }
        }
    }

    private static boolean free(Animal animal) {
        return animal.getAge() == 0 && !animal.isInLove() && animal.canFallInLove();
    }

    @Override
    public AspectList held() {
        return charges > 0 ? AspectList.of(ModAspects.LIFE, charges) : AspectList.EMPTY;
    }

    @Override
    public boolean wants(Holder<Aspect> aspect) {
        return charges < HOLDS && aspect.value() == ModAspects.LIFE.value();
    }

    @Override
    public boolean accept(Holder<Aspect> aspect) {
        if (!wants(aspect)) {
            return false;
        }
        charges++;
        setChanged();
        return true;
    }

    private Direction facing() {
        return getBlockState().getValue(LampBlock.FACING);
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
        return ModAspects.LIFE;
    }

    // original: pulls less the more it holds
    @Override
    public int suctionAmount(@Nullable Direction face) {
        return face == facing() ? 128 - charges * 10 : 0;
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
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("charges", charges);
    }
}
