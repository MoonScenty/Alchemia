package me.moonscenty.thaumicrekindled.item.tool;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.item.Clusters;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

// original's EventHandlerWorld.harvestEvent: ore broken with the pickaxe of the core or the crusher may come up
// as a native cluster
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class NativeClusters {
    private static final float CHANCE = 0.2F;
    private static final float PER_FORTUNE = 0.075F;

    private NativeClusters() {
    }

    @SubscribeEvent
    public static void onDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof Player player) || event.getDrops().isEmpty()) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof ElementalPickaxeItem) && !(held.getItem() instanceof PrimalCrusherItem)) {
            return;
        }
        int fortune = EnchantmentHelper.getItemEnchantmentLevel(event.getLevel().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FORTUNE), held);
        float chance = CHANCE + fortune * PER_FORTUNE;
        for (ItemEntity dropped : event.getDrops()) {
            ItemStack was = dropped.getItem();
            ItemStack now = Clusters.maybe(was, chance, event.getLevel().random);
            if (now != was) {
                dropped.setItem(now);
                event.getLevel().playSound(null, event.getPos(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.BLOCKS, 0.2F, 0.7F + event.getLevel().random.nextFloat() * 0.2F);
            }
        }
    }
}
