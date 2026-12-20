package me.moonscenty.thaumicrekindled.menu;

import me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem;
import me.moonscenty.thaumicrekindled.registry.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class HarnessMenu extends ThaumicRekindledMenu {
    private static final int SLOT_X = 80;
    private static final int SLOT_Y = 32;
    private static final int PACK_X = 8;
    private static final int PACK_Y = 84;

    private final Player player;
    private final int heldIn;
    private final SimpleContainer jar = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            store();
        }
    };

    public HarnessMenu(int id, Inventory inventory, RegistryFriendlyByteBuf extra) {
        this(id, inventory, extra.readVarInt());
    }

    public HarnessMenu(int id, Inventory inventory, int heldIn) {
        super(ModMenus.HARNESS.get(), id);
        this.player = inventory.player;
        this.heldIn = heldIn;
        if (!player.level().isClientSide) {
            jar.setItem(0, ThaumostaticHarnessItem.jar(inventory.getItem(heldIn)));
        }
        addSlot(new Slot(jar, 0, SLOT_X, SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return ThaumostaticHarnessItem.fuels(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addPlayerInventory(inventory, PACK_X, PACK_Y, this::pocket);
    }

    private Slot pocket(Inventory inventory, int index, int x, int y) {
        if (index != heldIn) {
            return new Slot(inventory, index, x, y);
        }
        return new Slot(inventory, index, x, y) {
            @Override
            public boolean mayPickup(Player taker) {
                return false;
            }
        };
    }

    public int heldIn() {
        return heldIn;
    }

    // the jar lives on the harness, written back on every change
    private void store() {
        ItemStack harness = player.getInventory().getItem(heldIn);
        if (!player.level().isClientSide && harness.getItem() instanceof ThaumostaticHarnessItem) {
            ThaumostaticHarnessItem.setJar(harness, jar.getItem(0));
        }
    }

    @Override
    public void clicked(int slotId, int button, ClickType type, Player clicker) {
        if (type == ClickType.SWAP && button == heldIn) {
            return;
        }
        super.clicked(slotId, button, type, clicker);
    }

    @Override
    public ItemStack quickMoveStack(Player taker, int index) {
        return quickMoveBetween(index, 1);
    }

    @Override
    public boolean stillValid(Player viewer) {
        return viewer.getInventory().getItem(heldIn).getItem() instanceof ThaumostaticHarnessItem;
    }
}
