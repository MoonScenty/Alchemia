package me.moonscenty.alchemia.menu;

import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.block.entity.AlchemicalFurnaceBlockEntity;
import me.moonscenty.alchemia.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import me.moonscenty.alchemia.aspect.Aspects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

public class AlchemicalFurnaceMenu extends AlchemiaMenu {
    private static final int SMELTER_SLOTS = 2;

    private static final int INPUT_X = 80;
    private static final int INPUT_Y = 8;
    private static final int FUEL_X = 80;
    private static final int FUEL_Y = 48;
    private static final int PACK_X = 8;
    private static final int PACK_Y = 84;

    private static final int PACK_ROWS = 27;

    private final Container smelter;
    private final ContainerData readings;
    private final ContainerLevelAccess access;
    private final BlockPos at;

    public AlchemicalFurnaceMenu(int id, Inventory inventory, RegistryFriendlyByteBuf extra) {
        this(id, inventory, new SimpleContainer(SMELTER_SLOTS),
                new SimpleContainerData(AlchemicalFurnaceBlockEntity.READINGS),
                ContainerLevelAccess.NULL, extra.readBlockPos());
    }

    public AlchemicalFurnaceMenu(int id, Inventory inventory, Container smelter, ContainerData readings,
            ContainerLevelAccess access, BlockPos at) {
        super(ModMenus.ALCHEMICAL_FURNACE.get(), id);
        this.smelter = smelter;
        this.readings = readings;
        this.access = access;
        this.at = at;
        checkContainerSize(smelter, SMELTER_SLOTS);
        addDataSlots(readings);

        addSlot(new Slot(smelter, AlchemicalFurnaceBlockEntity.SLOT_INPUT, INPUT_X, INPUT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return smelter.canPlaceItem(AlchemicalFurnaceBlockEntity.SLOT_INPUT, stack);
            }
        });
        addSlot(new Slot(smelter, AlchemicalFurnaceBlockEntity.SLOT_FUEL, FUEL_X, FUEL_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return smelter.canPlaceItem(AlchemicalFurnaceBlockEntity.SLOT_FUEL, stack);
            }
        });

        addPlayerInventory(inventory, PACK_X, PACK_Y);
    }

    public BlockPos at() {
        return at;
    }

    public float burning() {
        int lasts = readings.get(AlchemicalFurnaceBlockEntity.READING_BURNS_FOR);
        return lasts <= 0 ? 0.0F : readings.get(AlchemicalFurnaceBlockEntity.READING_BURNING) / (float) lasts;
    }

    public float cooked() {
        int takes = readings.get(AlchemicalFurnaceBlockEntity.READING_COOKS_FOR);
        return takes <= 0 ? 0.0F : readings.get(AlchemicalFurnaceBlockEntity.READING_COOKED) / (float) takes;
    }

    public float filled() {
        return Math.min(1.0F, readings.get(AlchemicalFurnaceBlockEntity.READING_HELD)
                / (float) AlchemicalFurnaceBlockEntity.CAPACITY);
    }

    public int held() {
        return readings.get(AlchemicalFurnaceBlockEntity.READING_HELD);
    }

    public AspectList dissolved(net.minecraft.world.level.Level level) {
        return level != null && level.getBlockEntity(at) instanceof AlchemicalFurnaceBlockEntity found
                ? found.held()
                : AspectList.EMPTY;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack held = slot.getItem();
        ItemStack copy = held.copy();
        boolean moved;
        if (index < SMELTER_SLOTS) {
            moved = moveItemStackTo(held, SMELTER_SLOTS, slots.size(), false);
        } else if (held.getBurnTime(RecipeType.SMELTING) > 0) {
            moved = moveItemStackTo(held, AlchemicalFurnaceBlockEntity.SLOT_FUEL, AlchemicalFurnaceBlockEntity.SLOT_FUEL + 1, false)
                    || moveItemStackTo(held, AlchemicalFurnaceBlockEntity.SLOT_INPUT, AlchemicalFurnaceBlockEntity.SLOT_INPUT + 1, false);
        } else if (!Aspects.of(held).isEmpty()) {
            moved = moveItemStackTo(held, AlchemicalFurnaceBlockEntity.SLOT_INPUT, AlchemicalFurnaceBlockEntity.SLOT_INPUT + 1, false);
        } else if (index < SMELTER_SLOTS + PACK_ROWS) {
            moved = moveItemStackTo(held, SMELTER_SLOTS + PACK_ROWS, slots.size(), false);
        } else {
            moved = moveItemStackTo(held, SMELTER_SLOTS, SMELTER_SLOTS + PACK_ROWS, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (held.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> level.getBlockState(pos).getBlock()
                instanceof me.moonscenty.alchemia.block.AlchemicalFurnaceBlock
                && player.distanceToSqr(pos.getCenter()) <= 64.0, true);
    }
}
