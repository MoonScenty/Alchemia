package me.moonscenty.thaumicrekindled.entity.golem;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Original EntityDart: the dart launcher's arrow, never picked up. */
public class GolemDart extends AbstractArrow {
    private boolean first = true;

    public GolemDart(EntityType<? extends GolemDart> type, Level level) {
        super(type, level);
        pickup = Pickup.DISALLOWED;
    }

    public GolemDart(Level level, LivingEntity shooter, LivingEntity target, float speed, float inaccuracy) {
        this(ModEntities.GOLEM_DART.get(), level);
        setOwner(shooter);
        double y = shooter.getEyeY() - 0.1;
        double dx = target.getX() - shooter.getX();
        double dy = target.getEyeY() - 0.7 - y;
        double dz = target.getZ() - shooter.getZ();
        double flat = Math.sqrt(dx * dx + dz * dz);
        if (flat >= 1.0E-7) {
            float yaw = (float) (Mth.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            float pitch = (float) -(Mth.atan2(dy, flat) * 180.0 / Math.PI);
            moveTo(shooter.getX() + dx / flat / 5.0, y, shooter.getZ() + dz / flat / 5.0, yaw, pitch);
            shoot(dx, dy + flat * 0.2F, dz, speed, inaccuracy);
        } else {
            setPos(shooter.getX(), y, shooter.getZ());
        }
    }

    @Override
    public void tick() {
        if (first && level().isClientSide) {
            first = false;
            Vec3 motion = getDeltaMovement();
            for (int puff = 0; puff < 5; puff++) {
                level().addParticle(ParticleTypes.SMOKE, getX() - motion.x / 1.5, getY() - motion.y / 1.5,
                        getZ() - motion.z / 1.5, motion.x / 9.0 + random.nextGaussian() * 0.01,
                        motion.y / 9.0 + random.nextGaussian() * 0.01, motion.z / 9.0 + random.nextGaussian() * 0.01);
            }
        }
        super.tick();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }
}
