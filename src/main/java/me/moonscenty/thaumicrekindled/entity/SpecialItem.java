package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// original EntitySpecialItem: a drop held up against gravity, safe from blasts, drawn with rays
public class SpecialItem extends ItemEntity {
    private static final double LIFTS = 0.04;
    private static final double RISE_KEPT = 0.9;

    public SpecialItem(EntityType<? extends SpecialItem> type, Level level) {
        super(type, level);
    }

    public static SpecialItem at(Level level, double x, double y, double z, ItemStack stack) {
        return place(new SpecialItem(ModEntities.SPECIAL_ITEM.get(), level), x, y, z, stack);
    }

    protected static <T extends SpecialItem> T place(T item, double x, double y, double z, ItemStack stack) {
        item.setPos(x, y, z);
        item.setItem(stack);
        item.setYRot(item.random.nextFloat() * 360.0F);
        item.setDeltaMovement(item.random.nextFloat() * 0.2 - 0.1, 0.2, item.random.nextFloat() * 0.2 - 0.1);
        return item;
    }

    @Override
    public void tick() {
        Vec3 moving = getDeltaMovement();
        double up = moving.y > 0.0 ? moving.y * RISE_KEPT : moving.y;
        setDeltaMovement(moving.x, up + LIFTS, moving.z);
        super.tick();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !source.is(DamageTypeTags.IS_EXPLOSION) && super.hurt(source, amount);
    }
}
