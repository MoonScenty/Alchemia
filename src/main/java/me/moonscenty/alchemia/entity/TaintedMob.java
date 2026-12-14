package me.moonscenty.alchemia.entity;

import me.moonscenty.alchemia.registry.ModItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public interface TaintedMob {
    static boolean allied(Entity other) {
        return other instanceof TaintedMob;
    }

    static ItemStack gooOrTendril(RandomSource random, float goo) {
        return new ItemStack(random.nextFloat() < goo ? ModItems.TAINTED_GOO.get() : ModItems.TAINT_TENDRIL.get());
    }
}
