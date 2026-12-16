package me.moonscenty.alchemia.block.taint;

import me.moonscenty.alchemia.AlchemiaConfig;
import me.moonscenty.alchemia.entity.TaintSporeSwarmer;
import me.moonscenty.alchemia.registry.ModEntities;
import me.moonscenty.alchemia.registry.ModTags;
import net.minecraft.world.phys.AABB;
import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;

public class TaintGroundBlock extends Block implements Tainted, Fallable {
    public enum Kind implements StringRepresentable {
        SOIL("soil"), CRUST("crust");

        private final String name;

        Kind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private static final int SLUMP_FROM = 3;

    private final Kind kind;

    public TaintGroundBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    // original BlockTaint.onEntityWalking: players one in a hundred for 80 ticks, the rest one in twenty for 160
    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.Entity entity) {
        if (!level.isClientSide && entity instanceof net.minecraft.world.entity.LivingEntity living
                && !living.isInvertedHealAndHarm() && me.moonscenty.alchemia.block.Steps.takesStep(entity)) {
            poisonSometimes(living, 100, 20);
        }
        super.stepOn(level, pos, state, entity);
    }

    public static void poisonSometimes(net.minecraft.world.entity.LivingEntity living, int players, int others) {
        boolean player = living instanceof net.minecraft.world.entity.player.Player;
        if (living.getRandom().nextInt(player ? players : others) == 0) {
            living.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    me.moonscenty.alchemia.player.effect.ModEffects.TAINT_POISON, player ? 80 : 160, 0, false, true));
        }
    }

    @Override
    public void die(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, kind == Kind.CRUST ? goo()
                : net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState(), Block.UPDATE_ALL);
    }

    private static BlockState goo() {
        return FluxGooBlock.of(ModBlocks.FLUX_GOO.get(), FluxGooBlock.FULL);
    }

    // original BlockTaint.updateTick
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        TaintSpread.spreadLand(level, pos, random);
        if (kind == Kind.CRUST && (fall(level, pos, pos, state) || slump(level, pos, state, random))) {
            return;
        }
        BlockPos at = TaintSpread.target(pos, random);
        if (!TaintSpread.inTaintedLand(level, at)) {
            // crust turns to goo one time in twenty, soil to dirt one in ten
            if (random.nextInt(kind == Kind.CRUST ? 20 : 10) == 0) {
                die(level, pos, state);
            }
            return;
        }
        TaintSpread.spreadFibres(level, at);
        if (kind != Kind.CRUST) {
            return;
        }
        if (AlchemiaConfig.SPAWN_TAINT_SPORES.get() && level.isEmptyBlock(pos.above()) && random.nextInt(200) == 0) {
            if (level.getEntitiesOfClass(TaintSporeSwarmer.class, new AABB(pos).inflate(16.0)).isEmpty()) {
                level.removeBlock(pos, false);
                TaintSporeSwarmer swarmer = new TaintSporeSwarmer(ModEntities.TAINT_SPORE_SWARMER.get(), level);
                swarmer.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
                level.addFreshEntity(swarmer);
                swarmer.playSound(ModSounds.ROOTS.get(), 0.1F, 0.9F + random.nextFloat() * 0.2F);
            }
        } else if (buried(level, pos)) {
            level.setBlock(pos, goo(), Block.UPDATE_ALL);
        }
    }

    // taint above and on all four sides
    private boolean buried(ServerLevel level, BlockPos pos) {
        if (!level.getBlockState(pos.above()).is(ModTags.Blocks.TAINT_GROUND)) {
            return false;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(pos.relative(side)).is(ModTags.Blocks.TAINT_GROUND)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // original FXDrop in purple from the crust's underside; the obsidian tear is the game's own purple drip
        if (kind == Kind.CRUST && level.isEmptyBlock(pos.below()) && random.nextInt(10) == 0) {
            level.addParticle(net.minecraft.core.particles.ParticleTypes.DRIPPING_OBSIDIAN_TEAR,
                    pos.getX() + 0.1 + random.nextFloat() * 0.8, pos.getY(), pos.getZ() + 0.1 + random.nextFloat() * 0.8,
                    0.0, 0.0, 0.0);
        }
    }

    @Override
    public void onLand(Level level, BlockPos pos, BlockState state, BlockState replaced, FallingBlockEntity falling) {
        level.playSound(null, pos, ModSounds.GORE.get(), SoundSource.BLOCKS, 0.5F,
                ((level.random.nextFloat() - level.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
        if (level instanceof ServerLevel served) {
            me.moonscenty.alchemia.network.TaintLanding.send(served, falling);
        }
    }

    // anything but taint holding it up keeps it in place
    private boolean fall(ServerLevel level, BlockPos pos, BlockPos over, BlockState state) {
        if (!canFallInto(level, over.below())
                || over.getY() < level.getMinBuildHeight() || !over.equals(pos) && !level.isEmptyBlock(over)) {
            return false;
        }
        if (!over.equals(pos)) {
            level.removeBlock(pos, false);
        }
        FallingBlockEntity falling = FallingBlockEntity.fall(level, over, state);
        falling.dropItem = false;
        me.moonscenty.alchemia.network.TaintLanding.send(level, falling);
        return true;
    }

    public static boolean canFallInto(LevelReader level, BlockPos pos) {
        if (besideWood(level, pos)) {
            return false;
        }
        BlockState there = level.getBlockState(pos);
        // original: deep goo holds it up
        if (there.is(ModBlocks.FLUX_GOO.get()) && there.getValue(FluxGooBlock.LEVEL) >= 4) {
            return false;
        }
        return there.isAir() || there.is(Blocks.FIRE) || there.is(ModBlocks.TAINT_FIBRE.get()) || there.canBeReplaced()
                || !there.getFluidState().isEmpty();
    }

    // the original's crust hangs on anywhere within a block of a log
    private static boolean besideWood(LevelReader level, BlockPos pos) {
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (level.getBlockState(near).is(net.minecraft.tags.BlockTags.LOGS)) {
                return true;
            }
        }
        return false;
    }

    // a column of taint three deep with a drop beside it topples over
    private boolean slump(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (!level.isEmptyBlock(pos.above())) {
            return false;
        }
        Direction way = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        for (int down = 0; down < SLUMP_FROM + 1; down++) {
            if (!level.isEmptyBlock(pos.relative(way).below(down))
                    || !level.getBlockState(pos.below(down)).is(ModTags.Blocks.TAINT_GROUND)) {
                return false;
            }
        }
        return fall(level, pos, pos.relative(way), state);
    }
}
