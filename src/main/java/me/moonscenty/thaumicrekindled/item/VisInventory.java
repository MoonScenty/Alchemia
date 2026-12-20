package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.item.bauble.VisAmuletItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// TC4 WandManager.consumeVisFromInventory, the cost in hundredths
public final class VisInventory {
    private VisInventory() {
    }

    public static boolean consume(Player player, AspectList cost) {
        if (cost.isEmpty()) {
            return false;
        }
        for (ItemStack worn : Worn.baubles(player)) {
            if (worn.getItem() instanceof VisAmuletItem && VisAmuletItem.spend(worn, cost)) {
                return true;
            }
        }
        Inventory inventory = player.getInventory();
        for (int slot = inventory.items.size() - 1; slot >= 0; slot--) {
            ItemStack carried = inventory.items.get(slot);
            if (carried.getItem() instanceof WandItem && WandItem.spendFine(carried, cost, player)) {
                return true;
            }
        }
        return false;
    }
}
