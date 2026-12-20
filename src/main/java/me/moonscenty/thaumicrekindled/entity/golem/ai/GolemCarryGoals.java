package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/** Original AIFillGoto, AIFillTake, AIEmptyGoto, AIEmptyPlace, AIEmptyDrop, AISortingGoto and AISortingPlace. */
public final class GolemCarryGoals {
    private GolemCarryGoals() {
    }

    /** Goes to a marked container holding something home is short of. */
    public static class FillGoto extends GolemGotoGoal {
        public FillGoto(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            if (!golem.carried().isEmpty() || !golem.due() || !golem.inventory.anything()) {
                return false;
            }
            List<ItemStack> missing = GolemWork.missingItems(golem);
            if (missing == null || missing.isEmpty()) {
                return false;
            }
            List<ItemStack> wanted = new ArrayList<>();
            for (ItemStack stack : missing) {
                wanted.addAll(golem.fuzzy() ? GolemStacks.oreMates(stack) : List.of(stack.copy()));
            }
            List<BlockPos> found = List.of();
            for (ItemStack stack : wanted) {
                golem.watched = stack.copy();
                // original keeps only the last colour's containers
                for (int colour : golem.coloursMatching(golem.watched)) {
                    found = GolemWork.containersWithGoods(golem, golem.watched, colour);
                }
                if (!found.isEmpty()) {
                    break;
                }
            }
            BlockPos best = GolemHomeGoals.nearest(golem, found);
            if (best == null) {
                return false;
            }
            target = best;
            return true;
        }
    }

    /** Takes the watched item from a marked container beside it. */
    public static class FillTake extends GolemGoal {
        private int count;

        public FillTake(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            if (!golem.carried().isEmpty() || golem.watched.isEmpty() || !idle() || !golem.inventory.anything()) {
                return false;
            }
            BlockPos home = golem.homeContainer();
            for (BlockPos pos : GolemWork.adjacentContainers(golem)) {
                if (pos.equals(home)) {
                    continue;
                }
                for (int colour : golem.coloursMatching(golem.watched)) {
                    for (Direction side : GolemWork.markedSides(golem, pos, colour)) {
                        int amount = golem.toggle(Golem.TOGGLE_FIRST) ? golem.carrySpace()
                                : Math.min(golem.watched.getCount(), golem.carrySpace());
                        ItemStack got = GolemWork.take(golem, pos, side, golem.watched.copyWithCount(amount), false);
                        if (!got.isEmpty()) {
                            golem.setCarried(got);
                            // original never shows the chest opening here
                            countChest = 5;
                            count = 200;
                            golem.watched = ItemStack.EMPTY;
                            return true;
                        }
                    }
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return count > 0 && (!idle() || countChest > 0);
        }

        @Override
        public void tick() {
            count--;
            countChest--;
        }
    }

    /** Goes to a marked container with room for what it carries, or else to a marked block. */
    public static class EmptyGoto extends GolemGotoGoal {
        public EmptyGoto(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            ItemStack carried = golem.carried();
            if (carried.isEmpty() || !golem.due()) {
                return false;
            }
            List<Integer> colours = golem.coloursMatching(carried);
            for (int colour : colours) {
                BlockPos best = GolemHomeGoals.nearest(golem, GolemWork.containersWithRoom(golem, colour, carried));
                if (best != null) {
                    target = best;
                    return true;
                }
            }
            for (int colour : colours) {
                for (GolemMarker marker : golem.markers()) {
                    if ((marker.colour() == colour || colour == GolemMarker.ANY)
                            && !GolemStacks.isContainer(golem.level(), marker.pos())) {
                        target = marker.pos();
                        return true;
                    }
                }
            }
            return false;
        }
    }

    /** Puts what it carries into a marked container beside it. */
    public static class EmptyPlace extends GolemGoal {
        private final boolean sorting;
        private BlockPos into = BlockPos.ZERO;
        private int count;

        public EmptyPlace(Golem golem, boolean sorting) {
            super(golem);
            this.sorting = sorting;
        }

        @Override
        public boolean canUse() {
            ItemStack carried = golem.carried();
            if (carried.isEmpty() || !idle()) {
                return false;
            }
            BlockPos home = golem.homeContainer();
            for (BlockPos pos : GolemWork.adjacentContainers(golem)) {
                if (pos.equals(home)) {
                    continue;
                }
                List<Integer> colours = sorting ? List.of(GolemMarker.ANY) : golem.coloursMatching(carried);
                for (int colour : colours) {
                    for (Direction side : GolemWork.markedSides(golem, pos, colour)) {
                        if (GolemStacks.fits(GolemWork.handler(golem, pos, side), carried)
                                && (!sorting || GolemWork.contains(golem, pos, side, carried))) {
                            into = pos;
                            return true;
                        }
                    }
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return count > 0 && (canUse() || countChest > 0);
        }

        @Override
        public void start() {
            count = 200;
            if (into.equals(golem.homeContainer())) {
                return;
            }
            for (int colour : golem.coloursMatching(golem.carried())) {
                boolean tried = false;
                for (Direction side : GolemWork.markedSides(golem, into, colour)) {
                    golem.setCarried(GolemStacks.insert(GolemWork.handler(golem, into, side), golem.carried(), false));
                    tried = true;
                    if (golem.carried().isEmpty()) {
                        break;
                    }
                }
                if (tried) {
                    openChest(into);
                    break;
                }
            }
            golem.updateCarried();
        }

        @Override
        public void tick() {
            countChest--;
            count--;
        }
    }

    /** Throws what it carries at a marked block beside it. */
    public static class EmptyDrop extends GolemGoal {
        private int count;

        public EmptyDrop(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            if (golem.carried().isEmpty() || !idle()) {
                return false;
            }
            for (int colour : golem.coloursMatching(golem.carried())) {
                if (!GolemWork.adjacentBlocks(golem, colour).isEmpty()) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return count > 0 && canUse();
        }

        @Override
        public void start() {
            count = 200;
            for (int colour : golem.coloursMatching(golem.carried())) {
                List<BlockPos> blocks = GolemWork.adjacentBlocks(golem, colour);
                if (!blocks.isEmpty()) {
                    GolemWork.throwCarried(golem, blocks.get(0));
                    break;
                }
            }
        }

        @Override
        public void tick() {
            count--;
        }
    }

    /** Goes to the nearest marked container that already holds what it carries. */
    public static class SortingGoto extends GolemGotoGoal {
        public SortingGoto(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            ItemStack carried = golem.carried();
            if (carried.isEmpty() || !golem.due()) {
                return false;
            }
            BlockPos home = golem.homeContainer();
            BlockPos best = null;
            double closest = Double.MAX_VALUE;
            for (BlockPos pos : GolemWork.containersWithRoom(golem, GolemMarker.ANY, carried)) {
                double distance = GolemWork.distanceToCentre(golem, pos);
                if (distance < closest && GolemWork.inRange(golem, distance) && !pos.equals(home)) {
                    for (Direction side : GolemWork.markedSides(golem, pos, GolemMarker.ANY)) {
                        if (GolemWork.contains(golem, pos, side, carried)) {
                            best = pos;
                            closest = distance;
                            break;
                        }
                    }
                }
            }
            if (best == null) {
                return false;
            }
            target = best;
            return true;
        }
    }
}
