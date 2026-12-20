package me.moonscenty.thaumicrekindled.menu;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemInventory;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.registry.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidUtil;

public class GolemMenu extends ThaumicRekindledMenu {
    public static final int SHOWN = 6;
    public static final int FIRST_TOGGLE = 50;
    public static final int SCROLL_BACK = 66;
    public static final int SCROLL_ON = 67;
    private static final double REACH_SQ = 64.0;

    @Nullable
    private final Golem golem;
    private final Container filters;
    private final int core;
    private final int filterSlots;
    private final int shownSlots;
    public int scroll;
    public final int maxScroll;

    public GolemMenu(int id, Inventory inventory, RegistryFriendlyByteBuf extra) {
        this(id, inventory, inventory.player.level().getEntity(extra.readVarInt()) instanceof Golem found ? found
                : null, extra.readVarInt());
    }

    public GolemMenu(int id, Inventory inventory, Golem golem) {
        this(id, inventory, golem, golem.inventory.getContainerSize());
    }

    private GolemMenu(int id, Inventory inventory, @Nullable Golem golem, int slots) {
        super(ModMenus.GOLEM.get(), id);
        this.golem = golem;
        this.core = golem == null ? GolemParts.NO_CORE : golem.core();
        this.filters = golem != null && golem.inventory.getContainerSize() == slots ? golem.inventory
                : new GolemInventory(slots);
        this.filterSlots = slots;
        this.maxScroll = slots / SHOWN - 1;
        if (golem != null) {
            golem.paused = true;
        }
        int shown = 0;
        if (GolemParts.hasInventory(core)) {
            for (int index = 0; index < Math.min(SHOWN, slots); index++) {
                addSlot(new FilterSlot(index, 100 + index / 2 * 28, 16 + index % 2 * 31));
                shown++;
            }
        }
        this.shownSlots = shown;
        addPlayerInventory(inventory, 8, 84);
    }

    @Nullable
    public Golem golem() {
        return golem;
    }

    public int filterSlots() {
        return filterSlots;
    }

    public int core() {
        return core;
    }

    /** A filter slot that follows the scroll: holds a copy, never the player's own items. */
    public final class FilterSlot extends Slot {
        private final int shownIndex;

        FilterSlot(int shownIndex, int x, int y) {
            super(filters, shownIndex, x, y);
            this.shownIndex = shownIndex;
        }

        public int filterIndex() {
            return shownIndex + scroll * SHOWN;
        }

        public boolean accepts(ItemStack stack) {
            return core != GolemParts.LIQUID || FluidUtil.getFluidHandler(stack).isPresent();
        }

        public int limit() {
            return core == GolemParts.FILL ? GolemInventory.GHOST_LIMIT : 1;
        }

        @Override
        public ItemStack getItem() {
            return filters.getItem(filterIndex());
        }

        @Override
        public void set(ItemStack stack) {
            filters.setItem(filterIndex(), stack);
            setChanged();
        }

        @Override
        public void setByPlayer(ItemStack stack, ItemStack previous) {
            set(stack);
        }

        @Override
        public ItemStack remove(int amount) {
            return filters.removeItem(filterIndex(), amount);
        }

        @Override
        public int getContainerSlot() {
            return filterIndex();
        }

        @Override
        public int getMaxStackSize() {
            return limit();
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return limit();
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }

    @Override
    public void clicked(int index, int button, ClickType type, Player player) {
        if (index >= 0 && index < shownSlots && slots.get(index) instanceof FilterSlot filter) {
            clickFilter(filter, button, type);
            return;
        }
        if (type == ClickType.QUICK_MOVE) {
            return;
        }
        super.clicked(index, button, type, player);
    }

    // original's ContainerGhostSlots: a filter takes the look of what is held and counts by clicks
    private void clickFilter(FilterSlot filter, int button, ClickType type) {
        ItemStack held = getCarried();
        ItemStack inSlot = filter.getItem();
        int limit = filter.limit();
        switch (type) {
            case PICKUP -> {
                if (inSlot.isEmpty()) {
                    if (!held.isEmpty() && filter.accepts(held)) {
                        filter.set(held.copyWithCount(Math.min(button == 0 ? held.getCount() : 1, limit)));
                    }
                } else if (held.isEmpty()) {
                    int count = inSlot.getCount() - (button == 0 ? 1 : -1);
                    if (count <= limit) {
                        filter.set(count <= 0 ? ItemStack.EMPTY : inSlot.copyWithCount(count));
                    }
                } else if (filter.accepts(held)) {
                    if (ItemStack.isSameItemSameComponents(inSlot, held)) {
                        int more = Math.min(button == 0 ? held.getCount() : 1, limit - inSlot.getCount());
                        more = Math.min(more, held.getMaxStackSize() - inSlot.getCount());
                        filter.set(inSlot.copyWithCount(inSlot.getCount() + more));
                    } else if (held.getCount() <= limit) {
                        filter.set(held.copy());
                    }
                }
            }
            case QUICK_MOVE -> {
                if (!inSlot.isEmpty()) {
                    filter.set(button == 0 ? ItemStack.EMPTY
                            : inSlot.copyWithCount(Math.min(inSlot.getCount() + 16, limit)));
                }
            }
            case CLONE -> filter.set(ItemStack.EMPTY);
            case THROW -> {
                if (held.isEmpty() && !inSlot.isEmpty()) {
                    int count = button == 0 ? inSlot.getCount() - 1 : 0;
                    filter.set(count <= 0 ? ItemStack.EMPTY : inSlot.copyWithCount(count));
                }
            }
            default -> {
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (golem == null) {
            return false;
        }
        if (button == SCROLL_BACK && scroll > 0) {
            scroll--;
        }
        if (button == SCROLL_ON && scroll < maxScroll) {
            scroll++;
        }
        if (button >= FIRST_TOGGLE && button < FIRST_TOGGLE + 8) {
            golem.flipToggle(button - FIRST_TOGGLE);
        }
        if (button >= 0 && button < filterSlots) {
            int colour = golem.colour(button) - 1;
            golem.setColour(button, colour < GolemMarker.ANY ? 15 : colour);
        }
        if (button >= filterSlots && button < filterSlots * 2) {
            int colour = golem.colour(button - filterSlots) + 1;
            golem.setColour(button - filterSlots, colour > 15 ? GolemMarker.ANY : colour);
        }
        golem.level().playSound(null, golem.getX(), golem.getY(), golem.getZ(), SoundEvents.UI_BUTTON_CLICK.value(),
                SoundSource.NEUTRAL, 0.2F, 0.8F);
        return true;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (golem != null) {
            golem.paused = false;
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return golem != null && golem.isAlive() && player.distanceToSqr(golem) <= REACH_SQ;
    }
}
