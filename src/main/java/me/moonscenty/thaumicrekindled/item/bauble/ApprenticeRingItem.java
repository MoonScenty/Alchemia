package me.moonscenty.thaumicrekindled.item.bauble;

import java.util.function.Supplier;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.item.VisDiscount;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ApprenticeRingItem extends BaubleItem implements VisDiscount {
    // original ItemBaubleBlanks.getVisDiscount
    public static final int OFF = 1;
    private final Supplier<Holder<Aspect>> primal;

    public ApprenticeRingItem(Properties properties, Supplier<Holder<Aspect>> primal) {
        super(properties);
        this.primal = primal;
    }

    public Holder<Aspect> primal() {
        return primal.get();
    }

    @Override
    public int visDiscount(ItemStack stack, Player wearer) {
        return 0;
    }

    @Override
    public int visDiscount(ItemStack stack, Player wearer, Holder<Aspect> aspect) {
        return aspect.value() == primal.get().value() ? OFF : 0;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.thaumicrekindled.apprentice_ring", primal.get().value().displayName());
    }
}
