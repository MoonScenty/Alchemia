package me.moonscenty.alchemia.block.taint;

import me.moonscenty.alchemia.AlchemiaConfig;
import me.moonscenty.alchemia.aura.BiomePaint;
import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.ModSounds;
import me.moonscenty.alchemia.registry.ModTags;
import me.moonscenty.alchemia.worldgen.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class TaintSpread {
    private static final float TOO_HARD = 10.0F;
    // TC4's biome_taint_spread 200, times five
    public static final int LAND_SPREADS_ONE_IN = 1000;

    private TaintSpread() {
    }

    // the exact cell, not getBiome's blend of its neighbours
    public static boolean inTaintedLand(LevelReader level, BlockPos pos) {
        return level.getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()),
                QuartPos.fromBlock(pos.getZ())).is(ModBiomes.TAINTED_LAND);
    }

    // taint lives only in tainted land
    public static boolean starved(ServerLevel level, BlockPos pos) {
        return !inTaintedLand(level, pos);
    }

    public static void spread(ServerLevel level, BlockPos from, RandomSource random) {
        if (!AlchemiaConfig.TAINT_SPREADS.get()) {
            return;
        }
        spreadLand(level, from, random);
        // TC4: a block from a little below to just above
        BlockPos at = from.offset(random.nextInt(3) - 1, random.nextInt(5) - 3, random.nextInt(3) - 1);
        if (at.equals(from) || !inTaintedLand(level, at)) {
            return;
        }
        BlockState state = level.getBlockState(at);
        float hardness = state.getDestroySpeed(level, at);
        if (hardness < 0.0F || hardness > TOO_HARD) {
            return;
        }

        boolean leaves = state.is(BlockTags.LEAVES);
        boolean soft = state.isAir() || state.canBeReplaced() || state.getBlock() instanceof BushBlock
                || state.getBlock() instanceof CactusBlock || state.getBlock() instanceof SugarCaneBlock;
        if (!leaves && soft && state.getFluidState().isEmpty() && besideSolid(level, at) && !onlyBesideTaint(level, at)) {
            settle(level, at, fibres(level, at), random);
            return;
        }
        if (leaves) {
            settle(level, at, fibres(level, at), random);
            return;
        }

        if (!hemmedByTaint(level, at)) {
            return;
        }
        if (state.is(ModTags.Blocks.TAINT_ROTS_TO_CRUST)) {
            settle(level, at, ModBlocks.TAINT_CRUST.get().defaultBlockState(), random);
        } else if (state.is(ModTags.Blocks.TAINT_ROTS_TO_SOIL)) {
            settle(level, at, ModBlocks.TAINT_SOIL.get().defaultBlockState(), random);
        }
    }

    // TC4 BlockTaintFibres.spreadFibres
    public static boolean spreadFibres(ServerLevel level, BlockPos at) {
        BlockState state = level.getBlockState(at);
        boolean soft = state.isAir() || state.canBeReplaced() || state.getBlock() instanceof FlowerBlock
                || state.is(BlockTags.LEAVES);
        if (!besideSolid(level, at) || onlyBesideTaint(level, at) || !state.getFluidState().isEmpty() || !soft) {
            return false;
        }
        level.setBlock(at, fibres(level, at), Block.UPDATE_ALL);
        return true;
    }

    public static BlockState fibres(LevelReader level, BlockPos at) {
        return TaintFibreBlock.fitted(level, at, ModBlocks.TAINT_FIBRE.get().defaultBlockState());
    }

    private static void settle(ServerLevel level, BlockPos at, BlockState taint, RandomSource random) {
        level.setBlock(at, taint, Block.UPDATE_ALL);
        level.playSound(null, at, ModSounds.ROOTS.get(), SoundSource.BLOCKS, 0.1F,
                0.9F + random.nextFloat() * 0.2F);
    }

    // TC4 taintBiomeSpread: now and then the land beside a well-rooted patch turns;
    // land here comes in cells four blocks wide, so beside is a cell over
    public static void spreadLand(ServerLevel level, BlockPos from, RandomSource random) {
        BlockPos beside = from.offset((random.nextInt(3) - 1) * 4, 0, (random.nextInt(3) - 1) * 4);
        if (!inTaintedLand(level, beside) && random.nextInt(LAND_SPREADS_ONE_IN) == 0
                && adjacentTaint(level, from) >= 2) {
            spoil(level, beside, true);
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

    // fibres need something untainted to cling to, which keeps them at the edge of a patch
    public static boolean onlyBesideTaint(LevelReader level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            BlockState there = level.getBlockState(next);
            if (!there.isAir() && !there.is(ModTags.Blocks.TAINT) && TaintFibreBlock.clingsTo(level, pos, side)) {
                return false;
            }
        }
        return true;
    }

    public static boolean hemmedByTaint(LevelReader level, BlockPos pos) {
        int score = 0;
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            BlockState there = level.getBlockState(next);
            if (there.is(ModTags.Blocks.TAINT)) {
                score++;
            } else if (there.isAir()) {
                score--;
            } else if (there.getFluidState().isEmpty() && !there.isFaceSturdy(level, next, side.getOpposite())) {
                score--;
            }
        }
        return score > 0;
    }
}
