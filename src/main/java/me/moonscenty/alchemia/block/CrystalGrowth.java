package me.moonscenty.alchemia.block;

import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aura.AuraGeneration;
import me.moonscenty.alchemia.aura.AuraHandler;
import me.moonscenty.alchemia.registry.ModAspects;
import me.moonscenty.alchemia.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class CrystalGrowth {
    // starved below BASE / STARVED_DIVISOR, glutted above BASE + GLUT_OVER
    private static final int STARVED_DIVISOR = 8;
    private static final int GLUT_OVER = AuraGeneration.BASE / 16;

    private static final int GROW_COST = AuraGeneration.BASE / 8;
    private static final int SHRINK_REFUND = AuraGeneration.BASE / 9;

    private static final int SEED_CHANCE = 16;
    // 1 in N seedings keeps the parent's generation
    private static final int SAME_GENERATION_CHANCE = 8;

    private CrystalGrowth() {
    }

    public static void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(state.getBlock() instanceof CrystalBlock crystal)) {
            return;
        }
        int generation = state.getValue(CrystalBlock.GENERATION);
        // later generations act less often
        if (random.nextInt(3 + generation) != 0) {
            return;
        }
        if (!AuraHandler.at(level, pos).exists()) {
            return;
        }

        Holder<Aspect> aspect = crystal.getType().aspect();
        int here = AuraHandler.get(level, pos, aspect);
        int base = AuraHandler.base(level, pos);
        int age = state.getValue(CrystalBlock.AGE);

        if (here < base / STARVED_DIVISOR) {
            starve(state, level, pos, crystal, aspect, age, random);
        } else if (here >= base + GLUT_OVER) {
            feast(state, level, pos, crystal, aspect, age, generation, random);
        }
    }

    private static void starve(BlockState state, ServerLevel level, BlockPos pos, CrystalBlock crystal,
            Holder<Aspect> aspect, int age, RandomSource random) {
        if (age > 0) {
            level.setBlock(pos, state.setValue(CrystalBlock.AGE, age - 1), Block.UPDATE_ALL);
            AuraHandler.recharge(level, pos, aspect, SHRINK_REFUND, random);
        } else if (touching(level, pos, crystal)) {
            level.removeBlock(pos, false);
            AuraHandler.recharge(level, pos, aspect, SHRINK_REFUND, random);
            AuraHandler.recharge(level, pos, ModAspects.TAINT, 1, random);
        }
    }

    private static void feast(BlockState state, ServerLevel level, BlockPos pos, CrystalBlock crystal,
            Holder<Aspect> aspect, int age, int generation, RandomSource random) {
        if (age < CrystalBlock.MAX_AGE && age < fullGrown(pos, generation)) {
            if (AuraHandler.drain(level, pos, aspect, GROW_COST)) {
                level.setBlock(pos, state.setValue(CrystalBlock.AGE, age + 1), Block.UPDATE_ALL);
            }
            return;
        }
        if (generation >= CrystalBlock.LAST_GENERATION) {
            return;
        }

        BlockPos seedAt = pos.offset(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
        if (seedAt.equals(pos) || !roomFor(level, seedAt) || random.nextInt(SEED_CHANCE) != 0) {
            return;
        }
        Direction support = support(level, seedAt, random);
        if (support == null || !AuraHandler.drain(level, pos, aspect, GROW_COST)) {
            return;
        }

        int next = random.nextInt(SAME_GENERATION_CHANCE) == 0 ? generation : generation + 1;
        level.setBlock(seedAt, crystal.defaultBlockState()
                .setValue(CrystalBlock.FACING, support.getOpposite())
                .setValue(CrystalBlock.GENERATION, next), Block.UPDATE_ALL);
    }

    // position-dependent term so a patch does not grow to one uniform size
    public static int fullGrown(BlockPos pos, int generation) {
        return (5 - generation) + (int) Math.floorMod(pos.asLong(), 3L);
    }

    private static boolean touching(LevelReader level, BlockPos pos, Block block) {
        for (Direction side : Direction.values()) {
            if (level.getBlockState(pos.relative(side)).is(block)) {
                return true;
            }
        }
        return false;
    }

    private static boolean roomFor(LevelReader level, BlockPos pos) {
        BlockState there = level.getBlockState(pos);
        return (there.isAir() || there.canBeReplaced()) && there.getFluidState().isEmpty();
    }

    public static Direction support(LevelReader level, BlockPos pos, RandomSource random) {
        for (Direction direction : Direction.allShuffled(random)) {
            BlockPos supportPos = pos.relative(direction);
            BlockState state = level.getBlockState(supportPos);
            if (state.is(ModTags.Blocks.CRYSTAL_GROWABLE) && state.isFaceSturdy(level, supportPos, direction.getOpposite())) {
                return direction;
            }
        }
        return null;
    }
}
