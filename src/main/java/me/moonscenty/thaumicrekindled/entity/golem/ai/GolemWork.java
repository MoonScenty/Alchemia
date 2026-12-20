package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;

/** Original GolemHelper: where a golem's marks are, what it still needs and what it should leave alone. */
public final class GolemWork {
    private static final double ADJACENT_SQ = 4.0;

    /** An item a golem gave up on, and until when. */
    public record Timeout(ItemStack stack, long until) {
    }

    private GolemWork() {
    }

    public static double distanceToCentre(Golem golem, BlockPos pos) {
        return golem.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }

    public static boolean inRange(Golem golem, double distanceSq) {
        float range = golem.range();
        return distanceSq <= range * range;
    }

    public static List<BlockPos> markedContainers(Golem golem) {
        List<BlockPos> out = new ArrayList<>();
        for (GolemMarker marker : golem.markers()) {
            if (!out.contains(marker.pos()) && GolemStacks.isContainer(golem.level(), marker.pos())) {
                out.add(marker.pos());
            }
        }
        return out;
    }

    public static List<BlockPos> adjacentContainers(Golem golem) {
        return markedContainers(golem).stream().filter(pos -> distanceToCentre(golem, pos) < ADJACENT_SQ).toList();
    }

    public static List<BlockPos> adjacentBlocks(Golem golem, int colour) {
        List<BlockPos> out = new ArrayList<>();
        for (GolemMarker marker : golem.markers()) {
            if ((marker.colour() == colour || colour == GolemMarker.ANY)
                    && !GolemStacks.isContainer(golem.level(), marker.pos())
                    && distanceToCentre(golem, marker.pos()) < ADJACENT_SQ) {
                out.add(marker.pos());
            }
        }
        return out;
    }

    // original equalsFuzzy: a colour of -1 takes a mark of any colour
    public static List<Direction> markedSides(Golem golem, BlockPos pos, int colour) {
        List<Direction> out = new ArrayList<>();
        for (Direction side : Direction.values()) {
            for (GolemMarker marker : golem.markers()) {
                if (marker.pos().equals(pos) && marker.side() == side
                        && (colour == GolemMarker.ANY || marker.colour() == colour)) {
                    out.add(side);
                    break;
                }
            }
        }
        return out;
    }

    @Nullable
    public static IItemHandler handler(Golem golem, BlockPos pos, @Nullable Direction side) {
        return GolemStacks.handler(golem.level(), pos, side);
    }

    @Nullable
    public static IItemHandler homeHandler(Golem golem) {
        return handler(golem, golem.homeContainer(), golem.homeFacing());
    }

    public static List<BlockPos> containersWithRoom(Golem golem, int colour, ItemStack stack) {
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos pos : markedContainers(golem)) {
            for (Direction side : markedSides(golem, pos, colour)) {
                if (GolemStacks.fits(handler(golem, pos, side), stack)) {
                    out.add(pos);
                    break;
                }
            }
        }
        return out;
    }

    public static List<BlockPos> containersWithGoods(Golem golem, ItemStack goods, int colour) {
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos pos : markedContainers(golem)) {
            for (Direction side : markedSides(golem, pos, colour)) {
                if (!take(golem, pos, side, goods, true).isEmpty()) {
                    out.add(pos);
                    break;
                }
            }
        }
        return out;
    }

    public static ItemStack take(Golem golem, BlockPos pos, @Nullable Direction side, ItemStack wanted,
            boolean simulate) {
        return GolemStacks.extract(handler(golem, pos, side), wanted, golem.matchesTags(), golem.ignoresDamage(),
                golem.ignoresComponents(), simulate);
    }

    public static boolean contains(Golem golem, BlockPos pos, Direction side, ItemStack stack) {
        return !take(golem, pos, side, stack.copyWithCount(Math.max(1, stack.getCount())), true).isEmpty();
    }

    // original getAmountNeededSmart
    public static int amountNeeded(Golem golem, ItemStack stack, boolean fuzzy) {
        int amount = 0;
        for (int slot = 0; slot < golem.inventory.getContainerSize(); slot++) {
            ItemStack filter = golem.inventory.getItem(slot);
            if (filter.isEmpty()) {
                continue;
            }
            if (fuzzy) {
                if (ItemStack.isSameItem(filter, stack) && filter.getDamageValue() == stack.getDamageValue()) {
                    amount += filter.getCount();
                } else if (GolemStacks.ore(filter).map(stack::is).orElse(false)) {
                    amount += filter.getCount();
                }
            } else if (GolemStacks.alike(filter, stack)) {
                amount += filter.getCount();
            }
        }
        return amount;
    }

    public static List<ItemStack> filters(Golem golem, boolean fuzzy) {
        List<ItemStack> out = new ArrayList<>();
        for (int slot = 0; slot < golem.inventory.getContainerSize(); slot++) {
            ItemStack filter = golem.inventory.getItem(slot);
            if (!filter.isEmpty()) {
                out.addAll(fuzzy ? GolemStacks.oreMates(filter) : List.of(filter.copy()));
            }
        }
        return out;
    }

    // original getMissingItems; null when there is no container to fill
    @Nullable
    public static List<ItemStack> missingItems(Golem golem) {
        List<ItemStack> out = new ArrayList<>();
        int slots = golem.inventory.getContainerSize();
        if (golem.toggle(Golem.TOGGLE_FIRST)) {
            for (int slot = 0; slot < slots; slot++) {
                if (!golem.inventory.getItem(slot).isEmpty()) {
                    out.add(golem.inventory.getItem(slot).copy());
                }
            }
            return out;
        }
        IItemHandler home = homeHandler(golem);
        if (home == null) {
            return null;
        }
        boolean fuzzy = golem.fuzzy();
        filters:
        for (int slot = 0; slot < slots; slot++) {
            ItemStack filter = golem.inventory.getItem(slot);
            if (filter.isEmpty()) {
                continue;
            }
            int found = 0;
            for (int at = 0; at < home.getSlots(); at++) {
                ItemStack stored = home.getStackInSlot(at);
                if (GolemStacks.same(stored, filter, golem.matchesTags(), golem.ignoresDamage(),
                        golem.ignoresComponents())) {
                    found += stored.getCount();
                    if (found >= amountNeeded(golem, stored, fuzzy)) {
                        continue filters;
                    }
                }
            }
            out.add(filter.copyWithCount(filter.getCount() - found));
        }
        return out;
    }

    // original getItemsNeeded; null means the core has no list and takes anything
    @Nullable
    public static List<ItemStack> itemsNeeded(Golem golem) {
        switch (golem.core()) {
            case GolemParts.EMPTY, GolemParts.USE -> {
                List<ItemStack> needed = filters(golem, golem.fuzzy());
                if (needed.isEmpty()) {
                    return null;
                }
                List<ItemStack> out = new ArrayList<>();
                for (ItemStack stack : needed) {
                    if (!onTimeout(golem, stack) && (golem.core() == GolemParts.EMPTY ? emptyTarget(golem, stack)
                            : useTarget(golem, stack))) {
                        out.add(stack);
                    }
                }
                return out;
            }
            case GolemParts.SORTING -> {
                IItemHandler home = homeHandler(golem);
                if (home == null) {
                    return null;
                }
                List<ItemStack> out = new ArrayList<>();
                for (ItemStack stack : GolemStacks.contents(home)) {
                    if (!onTimeout(golem, stack) && sortTarget(golem, stack)) {
                        out.add(stack);
                    }
                }
                return out;
            }
            default -> {
                return null;
            }
        }
    }

    private static void giveUp(Golem golem, ItemStack stack) {
        golem.timeouts.add(new Timeout(stack.copy(),
                System.currentTimeMillis() + ThaumicRekindledConfig.server(ThaumicRekindledConfig.GOLEM_IGNORE_DELAY)));
    }

    public static boolean onTimeout(Golem golem, ItemStack stack) {
        for (Iterator<Timeout> it = golem.timeouts.iterator(); it.hasNext();) {
            Timeout timeout = it.next();
            if (GolemStacks.alike(timeout.stack(), stack)) {
                if (System.currentTimeMillis() < timeout.until()) {
                    return true;
                }
                it.remove();
                return false;
            }
        }
        return false;
    }

    public static boolean useTarget(Golem golem, ItemStack stack) {
        Level level = golem.level();
        for (int colour : golem.coloursMatching(stack)) {
            for (GolemMarker marker : golem.markers()) {
                if ((marker.colour() == colour || colour == GolemMarker.ANY)
                        && golem.toggle(Golem.TOGGLE_FIRST) == level.isEmptyBlock(marker.pos())
                        && level.isEmptyBlock(marker.pos().relative(marker.side()))) {
                    return true;
                }
            }
        }
        giveUp(golem, stack);
        return false;
    }

    public static boolean emptyTarget(Golem golem, ItemStack stack) {
        List<Integer> colours = golem.coloursMatching(stack);
        BlockPos home = golem.homeContainer();
        for (int colour : colours) {
            for (BlockPos pos : containersWithRoom(golem, colour, stack)) {
                if (inRange(golem, distanceToCentre(golem, pos)) && !pos.equals(home)) {
                    return true;
                }
            }
        }
        for (int colour : colours) {
            for (GolemMarker marker : golem.markers()) {
                if ((marker.colour() == colour || colour == GolemMarker.ANY)
                        && !GolemStacks.isContainer(golem.level(), marker.pos())) {
                    return true;
                }
            }
        }
        giveUp(golem, stack);
        return false;
    }

    public static boolean sortTarget(Golem golem, ItemStack stack) {
        BlockPos home = golem.homeContainer();
        for (BlockPos pos : containersWithRoom(golem, GolemMarker.ANY, stack)) {
            if (inRange(golem, distanceToCentre(golem, pos)) && !pos.equals(home)) {
                for (Direction side : markedSides(golem, pos, GolemMarker.ANY)) {
                    if (contains(golem, pos, side, stack)) {
                        return true;
                    }
                }
            }
        }
        giveUp(golem, stack);
        return false;
    }

    // original validTargetForItem
    public static boolean validTarget(Golem golem, ItemStack stack) {
        if (onTimeout(golem, stack)) {
            return false;
        }
        switch (golem.core()) {
            case GolemParts.EMPTY -> {
                return emptyTarget(golem, stack);
            }
            case GolemParts.USE -> {
                return useTarget(golem, stack);
            }
            case GolemParts.SORTING -> {
                return sortTarget(golem, stack);
            }
            default -> {
                List<ItemStack> needed = itemsNeeded(golem);
                if (needed != null) {
                    for (ItemStack wanted : needed) {
                        if (golem.same(wanted, golem.carried())) {
                            return true;
                        }
                    }
                }
                giveUp(golem, stack);
                return false;
            }
        }
    }

    // original getFirstItemUsingTimeout: the first stack not given up on, as much as the golem can carry
    public static ItemStack firstItem(Golem golem, @Nullable IItemHandler handler, boolean simulate) {
        if (handler == null) {
            return ItemStack.EMPTY;
        }
        ItemStack wanted = ItemStack.EMPTY;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack inSlot = handler.getStackInSlot(slot);
            if (wanted.isEmpty() && !inSlot.isEmpty()) {
                if (onTimeout(golem, inSlot)) {
                    continue;
                }
                wanted = inSlot.copyWithCount(golem.carrySpace());
            }
            if (!wanted.isEmpty() && GolemStacks.strict(inSlot, wanted)) {
                ItemStack out = handler.extractItem(slot, wanted.getCount(), simulate);
                if (!out.isEmpty()) {
                    return out;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    // original AIHomeDrop and AIEmptyDrop: thrown towards a block at a third of the distance per tick
    public static void throwCarried(Golem golem, BlockPos at) {
        double fromY = golem.getY() + golem.getBbHeight() / 2.0F;
        ItemEntity item = new ItemEntity(golem.level(), golem.getX(), fromY, golem.getZ(), golem.carried().copy());
        double distance = Math.sqrt(distanceToCentre(golem, at));
        item.setDeltaMovement((at.getX() + 0.5 - golem.getX()) * (distance / 3.0),
                0.1 + (at.getY() + 0.5 - fromY) * (distance / 3.0), (at.getZ() + 0.5 - golem.getZ()) * (distance / 3.0));
        item.setPickUpDelay(10);
        golem.level().addFreshEntity(item);
        golem.setCarried(ItemStack.EMPTY);
        golem.startAction();
    }
}
