package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.List;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Original AIHomePlace, AIHomeReplace, AIHomeDrop, AIHomeTake and AIHomeTakeSorting. */
public final class GolemHomeGoals {
    private GolemHomeGoals() {
    }

    /** Puts what it carries into the container behind home. */
    public static class Place extends GolemGoal {
        public Place(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            return !golem.carried().isEmpty() && golem.due() && idle() && nearHome()
                    && GolemStacks.fits(GolemWork.homeHandler(golem), golem.carried());
        }

        @Override
        public boolean canContinueToUse() {
            return canUse() || countChest > 0;
        }

        @Override
        public void start() {
            putHome(this);
        }

        @Override
        public void tick() {
            countChest--;
        }
    }

    static void putHome(GolemGoal goal) {
        Golem golem = goal.golem;
        IItemHandler home = GolemWork.homeHandler(golem);
        if (GolemStacks.fits(home, golem.carried())) {
            golem.setCarried(GolemStacks.insert(home, golem.carried(), false));
            goal.openChest(golem.homeContainer());
        }
    }

    /** Brings home what it can find no place or use for. */
    public static class Replace extends GolemGoal {
        public Replace(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            ItemStack carried = golem.carried();
            if (carried.isEmpty() || !golem.due() || !idle() || !nearHome()) {
                return false;
            }
            if (GolemWork.onTimeout(golem, carried)) {
                return true;
            }
            switch (golem.core()) {
                case GolemParts.EMPTY -> {
                    return !GolemWork.emptyTarget(golem, carried);
                }
                case GolemParts.USE -> {
                    return !GolemWork.useTarget(golem, carried);
                }
                case GolemParts.SORTING -> {
                    return !GolemWork.sortTarget(golem, carried);
                }
                default -> {
                    List<ItemStack> needed = GolemWork.itemsNeeded(golem);
                    if (needed == null || needed.isEmpty()) {
                        return false;
                    }
                    return needed.stream().noneMatch(stack -> golem.same(stack, carried));
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            return canUse() || countChest > 0;
        }

        @Override
        public void start() {
            putHome(this);
        }

        @Override
        public void tick() {
            countChest--;
        }
    }

    /** With no container at home, throws what it carries at the home block. */
    public static class Drop extends GolemGoal {
        private int count;

        public Drop(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            return !golem.carried().isEmpty() && idle() && nearHome()
                    && !GolemStacks.isContainer(golem.level(), golem.homeContainer());
        }

        @Override
        public boolean canContinueToUse() {
            return count > 0 && canUse();
        }

        @Override
        public void start() {
            count = 200;
            GolemWork.throwCarried(golem, golem.homeContainer());
        }

        @Override
        public void tick() {
            count--;
        }
    }

    /** Takes from home what it has a use or a place for. */
    public static class Take extends GolemGoal {
        public Take(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            if (!golem.carried().isEmpty() || !golem.due() || !idle() || !nearHome()) {
                return false;
            }
            IItemHandler home = GolemWork.homeHandler(golem);
            if (home == null) {
                return false;
            }
            List<ItemStack> needed = GolemWork.itemsNeeded(golem);
            if (needed == null) {
                ItemStack first;
                do {
                    first = GolemWork.firstItem(golem, home, true);
                    if (!first.isEmpty() && GolemWork.validTarget(golem, first)) {
                        golem.setCarried(GolemWork.firstItem(golem, home, false));
                        openChest(golem.homeContainer());
                        return true;
                    }
                } while (!first.isEmpty());
                return false;
            }
            for (ItemStack stack : needed) {
                if (GolemWork.validTarget(golem, stack)) {
                    ItemStack got = GolemWork.take(golem, golem.homeContainer(), golem.homeFacing(),
                            stack.copyWithCount(golem.carrySpace()), false);
                    if (!got.isEmpty()) {
                        golem.setCarried(got);
                        openChest(golem.homeContainer());
                        return true;
                    }
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return countChest > 0;
        }

        @Override
        public void tick() {
            countChest--;
        }
    }

    /** A sorting golem takes from home whatever has a matching container to go to. */
    public static class TakeSorting extends GolemGoal {
        private int count;

        public TakeSorting(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            if (!golem.carried().isEmpty() || !golem.due() || !idle() || !nearHome()
                    || GolemWork.homeHandler(golem) == null) {
                return false;
            }
            List<ItemStack> needed = GolemWork.itemsNeeded(golem);
            if (needed == null) {
                return false;
            }
            for (ItemStack stack : needed) {
                if (!GolemWork.take(golem, golem.homeContainer(), golem.homeFacing(),
                        stack.copyWithCount(golem.carrySpace()), true).isEmpty()) {
                    return true;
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
            List<ItemStack> needed = GolemWork.itemsNeeded(golem);
            if (needed == null) {
                return;
            }
            for (ItemStack stack : needed) {
                ItemStack got = GolemWork.take(golem, golem.homeContainer(), golem.homeFacing(),
                        stack.copyWithCount(golem.carrySpace()), false);
                if (!got.isEmpty()) {
                    golem.setCarried(got);
                    openChest(golem.homeContainer());
                    break;
                }
            }
        }

        @Override
        public void tick() {
            countChest--;
            count--;
        }
    }

    static BlockPos nearest(Golem golem, List<BlockPos> containers) {
        BlockPos home = golem.homeContainer();
        BlockPos best = null;
        double closest = Double.MAX_VALUE;
        for (BlockPos pos : containers) {
            double distance = GolemWork.distanceToCentre(golem, pos);
            if (distance < closest && GolemWork.inRange(golem, distance) && !pos.equals(home)) {
                closest = distance;
                best = pos;
            }
        }
        return best;
    }
}
