package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;

public class ThrownAlumentum extends ThrowableItemProjectile {
    // original's value
    public static final float BLAST = 1.66F;

    public ThrownAlumentum(EntityType<? extends ThrownAlumentum> type, Level level) {
        super(type, level);
    }

    public ThrownAlumentum(Level level, LivingEntity thrower) {
        super(ModEntities.ALUMENTUM.get(), thrower, level);
    }

    public ThrownAlumentum(Level level, double x, double y, double z) {
        super(ModEntities.ALUMENTUM.get(), x, y, z, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ALUMENTUM.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            me.moonscenty.thaumicrekindled.client.ProjectileEffects.alumentum(this);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!level().isClientSide) {
            level().explode(null, getX(), getY(), getZ(), BLAST, Level.ExplosionInteraction.MOB);
            discard();
        }
    }
}
