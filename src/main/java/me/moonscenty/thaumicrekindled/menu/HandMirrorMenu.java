package me.moonscenty.thaumicrekindled.menu;

import me.moonscenty.thaumicrekindled.block.entity.MirrorBlockEntity;
import me.moonscenty.thaumicrekindled.item.HandMirrorItem;
import me.moonscenty.thaumicrekindled.registry.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class HandMirrorMenu extends ThaumicRekindledMenu {
    private static final int SLOT_X = 80;
    private static final int SLOT_Y = 24;
    private static final int PACK_X = 8;
    private static final int PACK_Y = 84;

    private final Player player;
    private final int heldIn;
    private final Container through = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            sendThrough();
        }
    };

    public HandMirrorMenu(int id, Inventory inventory, RegistryFriendlyByteBuf extra) {
        this(id, inventory, extra.readVarInt());
    }

    public HandMirrorMenu(int id, Inventory inventory, int heldIn) {
        super(ModMenus.HAND_MIRROR.get(), id);
        this.player = inventory.player;
        this.heldIn = heldIn;
        addSlot(new Slot(through, 0, SLOT_X, SLOT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return !(stack.getItem() instanceof HandMirrorItem);
            }
        });
        addPlayerInventory(inventory, PACK_X, PACK_Y, this::pocket);
    }

    private Slot pocket(Inventory inventory, int index, int x, int y) {
        if (index >= Inventory.getSelectionSize()) {
            return new Slot(inventory, index, x, y);
        }
        return new Slot(inventory, index, x, y) {
            @Override
            public boolean mayPickup(Player taker) {
                return getContainerSlot() != heldIn;
            }
        };
    }

    public int heldIn() {
        return heldIn;
    }

    private void sendThrough() {
        ItemStack sending = through.getItem(0);
        if (sending.isEmpty() || player.level().isClientSide) {
            return;
        }
        ItemStack mirror = player.getInventory().getItem(heldIn);
        MirrorBlockEntity target = HandMirrorItem.target(player.level(), mirror);
        if (target == null) {
            HandMirrorItem.broken(player.level(), player, mirror);
            return;
        }
        target.receive(sending.copy());
        through.setItem(0, ItemStack.EMPTY);
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS,
                0.1F, 1.0F);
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
        if (slots.get(index).getItem().getItem() instanceof HandMirrorItem) {
            return ItemStack.EMPTY;
        }
        return quickMoveBetween(index, 1);
    }

    @Override
    public boolean stillValid(Player viewer) {
        return viewer.getInventory().getItem(heldIn).getItem() instanceof HandMirrorItem;
    }

    @Override
    public void removed(Player closer) {
        super.removed(closer);
        clearContainer(closer, through);
    }
}
