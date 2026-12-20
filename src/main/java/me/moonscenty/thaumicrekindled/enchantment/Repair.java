package me.moonscenty.thaumicrekindled.enchantment;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem;
import me.moonscenty.thaumicrekindled.item.VisInventory;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// TC4 EventHandlerEntity.doRepair: vis from the inventory buys back a point or two of wear
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class Repair {
    public static final int EVERY = 40;

    private Repair() {
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || player.tickCount % EVERY != 0 || player.getAbilities().instabuild) {
            return;
        }
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            ItemStack held = inventory.items.get(slot);
            if (!(held.getItem() instanceof ThaumostaticHarnessItem)) {
                mend(held, player);
            }
        }
        for (ItemStack worn : inventory.armor) {
            mend(worn, player);
        }
    }

    public static int level(Level level, ItemStack stack) {
        return Math.min(ModEnchantments.REPAIR_LEVELS, ModEnchantments.level(level, ModEnchantments.REPAIR, stack));
    }

    // in hundredths: the root of twice each primal the item is made of, times the level
    public static AspectList cost(ItemStack stack, int points) {
        AspectList primals = Aspects.of(stack).toPrimals();
        AspectList cost = AspectList.EMPTY;
        for (Holder<Aspect> aspect : primals.sortedByName()) {
            int each = (int) Math.sqrt(primals.get(aspect) * 2.0) * points;
            if (each > 0) {
                cost = cost.add(aspect, each);
            }
        }
        return cost;
    }

    public static boolean mend(ItemStack stack, Player player) {
        if (stack.isEmpty() || !stack.isDamaged()) {
            return false;
        }
        int points = level(player.level(), stack);
        if (points <= 0) {
            return false;
        }
        AspectList cost = cost(stack, points);
        if (cost.isEmpty() || !VisInventory.consume(player, cost)) {
            return false;
        }
        stack.setDamageValue(Math.max(0, stack.getDamageValue() - points));
        return true;
    }
}
