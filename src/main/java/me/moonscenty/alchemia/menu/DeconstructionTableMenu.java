package me.moonscenty.alchemia.menu;

import me.moonscenty.alchemia.block.entity.DeconstructionTableBlockEntity;
import me.moonscenty.alchemia.player.PlayerKnowledge;
import me.moonscenty.alchemia.registry.ModMenus;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// original ContainerDeconstructionTable
public class DeconstructionTableMenu extends AlchemiaMenu {
    public static final int TAKE_BUTTON = 1;
    private static final int TABLE_SLOTS = 1;

    private final Container table;
    private final ContainerData data;
    private final BlockPos pos;

    public DeconstructionTableMenu(int id, Inventory inventory, RegistryFriendlyByteBuf extra) {
        this(id, inventory, new SimpleContainer(TABLE_SLOTS), new SimpleContainerData(1), extra.readBlockPos());
    }

    public DeconstructionTableMenu(int id, Inventory inventory, Container table, ContainerData data, BlockPos pos) {
        super(ModMenus.DECONSTRUCTION_TABLE.get(), id);
        this.table = table;
        this.data = data;
        this.pos = pos;
        checkContainerSize(table, TABLE_SLOTS);
        addSlot(new Slot(table, 0, 64, 16) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return DeconstructionTableBlockEntity.breaksDown(stack);
            }
        });
        addPlayerInventory(inventory, 8, 84);
        addDataSlots(data);
    }

    public int breakTime() {
        return data.get(0);
    }

    public DeconstructionTableBlockEntity table(Level level) {
        return level.getBlockEntity(pos) instanceof DeconstructionTableBlockEntity found ? found : null;
    }

    // original enchantItem: a point of the read primal goes to the reader
    @Override
    public boolean clickMenuButton(Player player, int button) {
        DeconstructionTableBlockEntity found = table(player.level());
        if (button != TAKE_BUTTON || found == null || !found.stillValid(player)) {
            return false;
        }
        var aspect = found.take();
        if (aspect == null) {
            return false;
        }
        PlayerKnowledge.update(player, known -> known.withPoints(aspect, 1));
        player.displayClientMessage(Component.translatable("scan.alchemia.points", aspect.value().displayName(), 1)
                .withStyle(ChatFormatting.DARK_AQUA), true);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 0.1F, 0.9F + player.getRandom().nextFloat() * 0.2F);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (index != 0 && slot.hasItem() && !DeconstructionTableBlockEntity.breaksDown(slot.getItem())) {
            ItemStack held = slot.getItem();
            ItemStack copy = held.copy();
            int belt = TABLE_SLOTS + 27;
            boolean moved = index < belt ? moveItemStackTo(held, belt, slots.size(), false)
                    : moveItemStackTo(held, TABLE_SLOTS, belt, false);
            if (!moved) {
                return ItemStack.EMPTY;
            }
            slot.setChanged();
            return copy;
        }
        return quickMoveBetween(index, TABLE_SLOTS);
    }

    @Override
    public boolean stillValid(Player player) {
        return table.stillValid(player);
    }
}
