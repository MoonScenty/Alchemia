package me.moonscenty.alchemia.item.golem;

import java.util.List;

import me.moonscenty.alchemia.golem.GolemParts;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

public class GolemUpgradeItem extends Item {
    private final int upgrade;

    public GolemUpgradeItem(int upgrade, Properties properties) {
        super(properties.rarity(Rarity.UNCOMMON));
        this.upgrade = upgrade;
    }

    public int upgrade() {
        return upgrade;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.alchemia.golem_upgrade." + GolemParts.UPGRADE_NAMES[upgrade]));
    }
}
