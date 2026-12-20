package me.moonscenty.thaumicrekindled.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public final class Looting {
    private Looting() {
    }

    // 1.7.10 dropRareDrop: only when lately hit by a player, (5 + looting) in 200
    public static boolean rare(LivingEntity mob, boolean recentlyHit, int looting) {
        return recentlyHit && mob.getRandom().nextInt(200) - looting < 5;
    }

    public static int of(DamageSource source) {
        return source.getEntity() instanceof LivingEntity killer ? of(killer) : 0;
    }

    public static int of(LivingEntity killer) {
        return EnchantmentHelper.getEnchantmentLevel(killer.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), killer);
    }
}
