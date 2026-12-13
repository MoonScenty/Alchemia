package me.moonscenty.alchemia.item;

import net.minecraft.world.item.ItemStack;

// carried things whose charge the meters and tooltip show
public interface Rechargeable {
    // 0 to 1; below 0 means it shows none
    default float chargeLevel(ItemStack stack) {
        return -1.0F;
    }
}
