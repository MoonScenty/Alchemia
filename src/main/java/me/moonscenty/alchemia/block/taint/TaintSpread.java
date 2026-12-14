package me.moonscenty.alchemia.block.taint;

import me.moonscenty.alchemia.AlchemiaConfig;
import me.moonscenty.alchemia.aura.BiomePaint;
import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.ModSounds;
import me.moonscenty.alchemia.registry.ModTags;
import me.moonscenty.alchemia.worldgen.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;

// original BlockTaintFibres' spreading, shared with BlockTaint
public final class TaintSpread {
    // TC4's biome_taint_spread 200, times five
    public static final int LAND_SPREADS_ONE_IN = 1000;

    private TaintSpread() {
    }

    // the exact cell, not getBiome's blend of its neighbours
    public static boolean inTaintedLand(LevelReader level, BlockPos pos) {
        return level.getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()),
                QuartPos.fromBlock(pos.getZ())).is(ModBiomes.TAINTED_LAND);
    }

    // TC4: a block from a little below to just above
    public static BlockPos target(BlockPos from, RandomSource random) {
        return from.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
    }

    // original BlockTaintFibres.updateTick past its own checks: fibres first, else rot what taint hems in
    public static void spread(ServerLevel level, BlockPos at, RandomSource random) {
        if (!spreadFibres(level, at)) {
            rot(level, at, random);
        }
    }

    public static void rot(ServerLevel level, BlockPos at, RandomSource random) {
        BlockState state = level.getBlockState(at);
        int hemmed = adjacentTaint(level, at);
        if (hemmed >= 2 && state.is(ModTags.Blocks.TAINT_ROTS_TO_CRUST)) {
            settle(level, at, ModBlocks.TAINT_CRUST.get().defaultBlockState(), random);
        }
        if (hemmed >= 3 && !state.isAir() && state.is(ModTags.Blocks.TAINT_ROTS_TO_SOIL)) {
            settle(level, at, ModBlocks.TAINT_SOIL.get().defaultBlockState(), random);
        }
    }

    // TC4 BlockTaintFibres.spreadFibres: on open ground one in ten becomes a growth
    public static boolean spreadFibres(ServerLevel level, BlockPos at) {
        if (!AlchemiaConfig.TAINT_SPREADS.get()) {
            return false;
        }
        BlockState state = level.getBlockState(at);
        boolean soft = state.isAir() || state.canBeReplaced() || state.getBlock() instanceof FlowerBlock
                || state.is(BlockTags.LEAVES);
        if (!besideSolid(level, at) || onlyBesideTaint(level, at) || !state.getFluidState().isEmpty() || !soft) {
            return false;
        }
        RandomSource random = level.random;
        int growth = TaintFibreBlock.FIBRE;
        BlockPos under = at.below();
        if (random.nextInt(10) == 0 && level.isEmptyBlock(at.above())
                && level.getBlockState(under).isFaceSturdy(level, under, Direction.UP)) {
            if (random.nextInt(10) < 9) {
                growth = TaintFibreBlock.GRASS;
            } else if (random.nextInt(12) < 10) {
                growth = TaintFibreBlock.PLANT;
            } else {
                growth = TaintFibreBlock.STALK;
            }
        }
        settle(level, at, fibres(level, at).setValue(TaintFibreBlock.GROWTH, growth), random);
        return true;
    }

    public static BlockState fibres(LevelReader level, BlockPos at) {
        return TaintFibreBlock.fitted(level, at, ModBlocks.TAINT_FIBRE.get().defaultBlockState());
    }

    private static void settle(ServerLevel level, BlockPos at, BlockState taint, RandomSource random) {
        level.setBlock(at, taint, Block.UPDATE_ALL);
        roots(level, at, random);
    }

    public static void roots(ServerLevel level, BlockPos at, RandomSource random) {
        level.playSound(null, at, ModSounds.ROOTS.get(), SoundSource.BLOCKS, 0.1F, 0.9F + random.nextFloat() * 0.2F);
    }

    // TC4 taintBiomeSpread: now and then the land beside a well-rooted patch turns;
    // land here comes in cells four blocks wide, so beside is a cell over
    public static void spreadLand(ServerLevel level, BlockPos from, RandomSource random) {
        if (!AlchemiaConfig.TAINT_SPREADS.get()) {
            return;
        }
        BlockPos beside = from.offset((random.nextInt(3) - 1) * 4, 0, (random.nextInt(3) - 1) * 4);
        if (!inTaintedLand(level, beside) && random.nextInt(LAND_SPREADS_ONE_IN) == 0
                && adjacentTaint(level, from) >= 2) {
            spoil(level, beside, true);
            roots(level, from, random);
        }
    }

    public static int adjacentTaint(LevelReader level, BlockPos pos) {
        int count = 0;
        for (Direction side : Direction.values()) {
            if (level.getBlockState(pos.relative(side)).is(ModTags.Blocks.TAINT)) {
                count++;
            }
        }
        return count;
    }

    public static void spoil(ServerLevel level, BlockPos at, boolean tell) {
        BiomePaint.named(level, ModBiomes.TAINTED_LAND).ifPresent(land -> BiomePaint.paint(level, at, land, tell));
    }

    public static boolean besideSolid(LevelReader level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (TaintFibreBlock.clingsTo(level, pos, side)) {
                return true;
            }
        }
        return false;
    }

    // TC4 isOnlyAdjacentToTaint: nothing around but air and taint
    public static boolean onlyBesideTaint(LevelReader level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            BlockState there = level.getBlockState(pos.relative(side));
            if (!there.isAir() && !there.is(ModTags.Blocks.TAINT)) {
                return false;
            }
        }
        return true;
    }
}
