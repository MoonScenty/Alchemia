package me.moonscenty.thaumicrekindled.item.golem;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class GolemDecorationItem extends Item {
    private final char accessory;

    public GolemDecorationItem(char accessory, Properties properties) {
        super(properties);
        this.accessory = accessory;
    }

    public char accessory() {
        return accessory;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.thaumicrekindled.golem_accessory", super.getName(stack));
    }
}
