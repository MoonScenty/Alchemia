package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.entity.PrimalArrow;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingGetProjectileEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public class PrimalArrowItem extends ArrowItem {
    private final CrystalType kind;

    public PrimalArrowItem(CrystalType kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public CrystalType kind() {
        return kind;
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, ItemStack weapon) {
        return new PrimalArrow(level, shooter, ammo.copyWithCount(1), weapon, kind);
    }

    @Override
    public boolean isInfinite(ItemStack ammo, ItemStack bow, LivingEntity shooter) {
        return false;
    }

    @SubscribeEvent
    public static void nock(LivingGetProjectileEvent event) {
        if (!(event.getProjectileWeaponItemStack().getItem() instanceof BowItem)
                || !(event.getEntity() instanceof Player player)) {
            return;
        }
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof PrimalArrowItem) {
                event.setProjectileItemStack(stack);
                return;
            }
        }
    }
}
