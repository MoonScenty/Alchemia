package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/** Original AILiquidGather, AILiquidEmpty, AILiquidGoto and their GolemHelper parts. */
public final class GolemLiquidGoals {
    private static final int BUCKET = 1000;

    private GolemLiquidGoals() {
    }

    @Nullable
    private static IFluidHandler homeTank(Golem golem) {
        return golem.level().getCapability(Capabilities.FluidHandler.BLOCK, golem.homeContainer(), golem.homeFacing());
    }

    // original getMissingLiquids: what the home tank would take, narrowed to the fluids of held containers
    public static List<Fluid> missing(Golem golem) {
        List<Fluid> out = new ArrayList<>();
        IFluidHandler tank = homeTank(golem);
        if (tank == null) {
            return out;
        }
        boolean holding = false;
        for (int slot = 0; slot < golem.inventory.getContainerSize(); slot++) {
            holding |= !golem.inventory.getItem(slot).isEmpty();
        }
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (fluid == Fluids.EMPTY || !fluid.isSource(fluid.defaultFluidState())) {
                continue;
            }
            if (!golem.fluidCarried.isEmpty() && !golem.fluidCarried.getFluid().isSame(fluid)) {
                continue;
            }
            // the original asked canFill; a cauldron here only answers to a whole bucket
            if (tank.fill(new FluidStack(fluid, BUCKET), FluidAction.SIMULATE) <= 0) {
                continue;
            }
            if (holding && !held(golem, fluid)) {
                continue;
            }
            out.add(fluid);
        }
        return out;
    }

    private static boolean held(Golem golem, Fluid fluid) {
        for (int slot = 0; slot < golem.inventory.getContainerSize(); slot++) {
            ItemStack stack = golem.inventory.getItem(slot);
            if (FluidUtil.getFluidContained(stack).map(inside -> inside.getFluid().isSame(fluid)).orElse(false)) {
                return true;
            }
        }
        return false;
    }

    private record Marked(GolemMarker marker, IFluidHandler handler) {
    }

    // original getMarkedFluidHandlers: marked tanks that can give at least a drop of the fluid
    private static List<Marked> tanks(Golem golem, Fluid fluid) {
        List<Marked> out = new ArrayList<>();
        Level level = golem.level();
        for (GolemMarker marker : golem.markers()) {
            if (!marker.dimension().equals(level.dimension())) {
                continue;
            }
            IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, marker.pos(), marker.side());
            if (handler != null && !handler.drain(new FluidStack(fluid, BUCKET), FluidAction.SIMULATE).isEmpty()) {
                out.add(new Marked(marker, handler));
            }
        }
        return out;
    }

    private static boolean ofFluid(Level level, BlockPos pos, Fluid fluid) {
        return level.getBlockState(pos).getBlock() instanceof LiquidBlock
                && level.getFluidState(pos).getType().isSame(fluid);
    }

    private static boolean source(Level level, BlockPos pos, Fluid fluid) {
        FluidState state = level.getFluidState(pos);
        return ofFluid(level, pos, fluid) && state.isSource();
    }

    // original findPossibleLiquid: the nearest marked tank in range, else the nearest marked source
    @Nullable
    private static BlockPos possible(Golem golem, Fluid fluid) {
        float range = golem.range();
        double reach = range * range;
        BlockPos best = null;
        double closest = Double.MAX_VALUE;
        for (Marked tank : tanks(golem, fluid)) {
            double distance = GolemWork.distanceToCentre(golem, tank.marker().pos());
            if (distance <= reach && distance < closest) {
                closest = distance;
                best = tank.marker().pos();
            }
        }
        if (best != null) {
            return best;
        }
        for (GolemMarker marker : golem.markers()) {
            if (marker.dimension().equals(golem.level().dimension()) && source(golem.level(), marker.pos(), fluid)) {
                double distance = GolemWork.distanceToCentre(golem, marker.pos());
                if (distance <= reach && distance < closest) {
                    closest = distance;
                    best = marker.pos();
                }
            }
        }
        return best;
    }

    private static void slosh(Golem golem, float volume) {
        golem.playSound(SoundEvents.GENERIC_SWIM, volume,
                1.0F + (golem.getRandom().nextFloat() - golem.getRandom().nextFloat()) * 0.3F);
    }

    private static void add(Golem golem, FluidStack taken) {
        if (golem.fluidCarried.isEmpty()) {
            golem.fluidCarried = taken.copy();
        } else {
            golem.fluidCarried.grow(taken.getAmount());
        }
        golem.updateCarried();
    }

    /** Draws from marked tanks and pools beside it, or, with entropy, from the far end of a marked pool. */
    public static class Gather extends GolemGoal {
        private final Map<BlockPos, List<BlockPos>> queue = new HashMap<>();
        private int count;

        public Gather(Golem golem) {
            super(golem);
        }

        @Override
        public boolean isInterruptable() {
            return false;
        }

        @Override
        public boolean canUse() {
            List<Fluid> fluids = missing(golem);
            if (golem.fluidWatched.isEmpty() || fluids.isEmpty() || !idle()) {
                return false;
            }
            int room = golem.fluidCarryLimit() - golem.fluidCarried.getAmount();
            Level level = golem.level();
            for (Fluid fluid : fluids) {
                for (Marked tank : tanks(golem, fluid)) {
                    if (GolemWork.distanceToCentre(golem, tank.marker().pos()) < 4.0
                            && !tank.handler().drain(new FluidStack(fluid, room), FluidAction.SIMULATE).isEmpty()) {
                        return true;
                    }
                }
                for (BlockPos at : GolemWork.adjacentBlocks(golem, GolemMarker.ANY)) {
                    if (ofFluid(level, at, fluid)) {
                        return level.getFluidState(at).isSource();
                    }
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return count < 20 && !golem.fluidWatched.isEmpty();
        }

        @Override
        public void start() {
            count = 0;
        }

        @Override
        public void stop() {
            count = 0;
            golem.fluidWatched = FluidStack.EMPTY;
            super.stop();
        }

        @Override
        public void tick() {
            if (++count < 10) {
                return;
            }
            Level level = golem.level();
            int carried = golem.fluidCarried.getAmount();
            int max = golem.fluidCarryLimit();
            for (Fluid fluid : missing(golem)) {
                for (Marked tank : tanks(golem, fluid)) {
                    if (GolemWork.distanceToCentre(golem, tank.marker().pos()) >= 4.0) {
                        continue;
                    }
                    FluidStack taken = tank.handler().drain(new FluidStack(fluid, max - carried), FluidAction.EXECUTE);
                    if (!taken.isEmpty()) {
                        add(golem, taken);
                        if (taken.getAmount() > 200) {
                            slosh(golem, 0.2F * taken.getAmount() / max);
                        }
                        if (golem.fluidCarried.getAmount() >= max) {
                            golem.fluidWatched = FluidStack.EMPTY;
                        }
                        count = 0;
                    }
                }
                for (BlockPos marked : GolemWork.adjacentBlocks(golem, GolemMarker.ANY)) {
                    BlockPos at = marked;
                    if (golem.upgradeAmount(GolemParts.ENTROPY) > 0) {
                        List<BlockPos> sources = queue.get(marked);
                        if (sources == null || sources.isEmpty()) {
                            sources = connected(level, marked, fluid);
                            queue.put(marked, sources);
                        }
                        while (!sources.isEmpty()) {
                            at = sources.remove(0);
                            if (source(level, at, fluid)) {
                                break;
                            }
                        }
                    }
                    // the original took a bucket from any block left at the far end; it must be a source here
                    if (ofFluid(level, marked, fluid) && source(level, at, fluid)) {
                        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
                        add(golem, new FluidStack(fluid, BUCKET));
                        slosh(golem, 0.2F);
                        if (golem.fluidCarried.getAmount() > max - BUCKET) {
                            golem.fluidWatched = FluidStack.EMPTY;
                        }
                        count = 0;
                    }
                }
            }
        }

        // original rebuildQueue: every source joined to the mark within range, the farthest first
        private List<BlockPos> connected(Level level, BlockPos origin, Fluid fluid) {
            double reach = golem.range() * golem.range();
            List<BlockPos> sources = new ArrayList<>();
            Set<BlockPos> seen = new HashSet<>();
            ArrayDeque<BlockPos> open = new ArrayDeque<>();
            seen.add(origin);
            open.add(origin);
            while (!open.isEmpty()) {
                BlockPos from = open.poll();
                for (BlockPos next : BlockPos.betweenClosed(from.offset(-1, -1, -1), from.offset(1, 1, 1))) {
                    if (next.distSqr(origin) > reach || !seen.add(next.immutable())) {
                        continue;
                    }
                    BlockPos fixed = next.immutable();
                    if (ofFluid(level, fixed, fluid)) {
                        if (source(level, fixed, fluid)) {
                            sources.add(fixed);
                        }
                        open.add(fixed);
                    }
                }
            }
            sources.sort(Comparator.comparingDouble((BlockPos pos) -> pos.distSqr(origin)).reversed());
            return sources;
        }
    }

    /** Pours what it carries into the home tank when that tank still wants it. */
    public static class Empty extends GolemGoal {
        public Empty(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            if (!idle() || golem.fluidCarried.isEmpty() || !nearHome()) {
                return false;
            }
            for (Fluid fluid : missing(golem)) {
                if (golem.fluidCarried.getFluid().isSame(fluid)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            IFluidHandler tank = homeTank(golem);
            if (tank == null) {
                return;
            }
            int poured = tank.fill(golem.fluidCarried.copy(), FluidAction.EXECUTE);
            golem.fluidCarried.shrink(poured);
            if (golem.fluidCarried.isEmpty()) {
                golem.fluidCarried = FluidStack.EMPTY;
            }
            if (poured > 200) {
                slosh(golem, Math.min(0.2F, 0.2F * poured / golem.fluidCarryLimit()));
            }
            golem.updateCarried();
            golem.fluidWatched = FluidStack.EMPTY;
        }
    }

    /** Walks to the nearest marked tank or pool of a fluid the home tank wants. */
    public static class Goto extends GolemGotoGoal {
        public Goto(Golem golem) {
            super(golem);
            // the original's path ended on top of the block beside the liquid, not a block short
            accuracy = 0;
        }

        @Override
        public boolean canUse() {
            if (!golem.due() || golem.fluidCarried.getAmount() > golem.fluidCarryLimit() - BUCKET) {
                return false;
            }
            for (Fluid fluid : missing(golem)) {
                BlockPos found = possible(golem, fluid);
                if (found == null) {
                    continue;
                }
                golem.fluidWatched = new FluidStack(fluid, 1);
                target = found;
                double closest = Math.sqrt(golem.distanceToSqr(found.getX(), found.getY(), found.getZ()));
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        BlockPos beside = found.offset(x, 0, z);
                        double distance = Math.sqrt(golem.distanceToSqr(beside.getX(), beside.getY(), beside.getZ()));
                        if (distance < closest && golem.level().getBlockState(beside)
                                .isRedstoneConductor(golem.level(), beside)) {
                            target = beside;
                            closest = distance;
                        }
                    }
                }
                return true;
            }
            return false;
        }
    }
}
