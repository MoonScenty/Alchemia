package me.moonscenty.thaumicrekindled.item.golem;

import java.util.List;

import me.moonscenty.thaumicrekindled.golem.GolemParts;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

public class GolemCoreItem extends Item {
    private final int core;

    public GolemCoreItem(int core, Properties properties) {
        super(properties.rarity(core == GolemParts.NO_CORE ? Rarity.COMMON : Rarity.UNCOMMON));
        this.core = core;
    }

    public int core() {
        return core;
    }

    public static MutableComponent coreName(int core) {
        return Component.translatable("tooltip.thaumicrekindled.golem_core."
                + (core == GolemParts.NO_CORE ? "blank" : GolemParts.CORE_NAMES[core]));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(coreName(core));
    }
}
