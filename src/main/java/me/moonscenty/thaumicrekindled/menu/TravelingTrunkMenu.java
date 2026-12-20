package me.moonscenty.thaumicrekindled.menu;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk;
import me.moonscenty.thaumicrekindled.registry.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class TravelingTrunkMenu extends ThaumicRekindledMenu {
    public static final int STAY = 1;
    @Nullable
    private final TravelingTrunk trunk;
    private final int rows;

    public TravelingTrunkMenu(int id, Inventory inventory, RegistryFriendlyByteBuf extra) {
        this(id, inventory, inventory.player.level().getEntity(extra.readVarInt()) instanceof TravelingTrunk found
                ? found : null, extra.readVarInt());
    }

    public TravelingTrunkMenu(int id, Inventory inventory, TravelingTrunk trunk) {
        this(id, inventory, trunk, trunk.rows());
        trunk.setOpen(true);
        trunk.playSound(SoundEvents.CHEST_OPEN, 0.5F, trunk.getRandom().nextFloat() * 0.1F + 0.9F);
    }

    private TravelingTrunkMenu(int id, Inventory inventory, @Nullable TravelingTrunk trunk, int rows) {
        super(ModMenus.TRAVELING_TRUNK.get(), id);
        this.trunk = trunk;
        this.rows = rows;
        Container held = trunk != null ? trunk.inventory : new SimpleContainer(TravelingTrunk.SLOTS);
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(held, column + row * 9, 8 + column * 18, 15 + row * 23));
            }
        }
        addPlayerInventory(inventory, 8, 118);
    }

    @Nullable
    public TravelingTrunk trunk() {
        return trunk;
    }

    public int rows() {
        return rows;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == STAY && trunk != null) {
            trunk.setStay(!trunk.stays());
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return quickMoveBetween(index, rows * 9);
    }

    @Override
    public boolean stillValid(Player player) {
        return trunk != null && trunk.isAlive();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (trunk != null && !player.level().isClientSide) {
            trunk.setOpen(false);
            trunk.playSound(SoundEvents.CHEST_CLOSE, 0.5F, trunk.getRandom().nextFloat() * 0.1F + 0.9F);
        }
    }
}
