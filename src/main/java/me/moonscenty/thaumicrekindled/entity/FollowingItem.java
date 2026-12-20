package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// original's EntityFollowingItem: a drop that flies to whoever broke it, then floats like the original's special items
public class FollowingItem extends SpecialItem {
    private static final EntityDataAccessor<Integer> TARGET =
            SynchedEntityData.defineId(FollowingItem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TRAIL =
            SynchedEntityData.defineId(FollowingItem.class, EntityDataSerializers.INT);
    public static final int BUBBLES = 10;
    // original's values
    private static final double GRAVITY = 0.04;
    private static final double ARRIVED = 0.5;
    private static final int SLOWEST = 20;

    private int slowing = SLOWEST;

    public FollowingItem(EntityType<? extends FollowingItem> type, Level level) {
        super(type, level);
    }

    public FollowingItem(Level level, ItemEntity from, Entity target, int trail) {
        this(ModEntities.FOLLOWING_ITEM.get(), level);
        setPos(from.getX(), from.getY(), from.getZ());
        setItem(from.getItem().copy());
        setDeltaMovement(from.getDeltaMovement());
        setYRot(random.nextFloat() * 360.0F);
        entityData.set(TARGET, target.getId());
        entityData.set(TRAIL, trail);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TARGET, -1);
        builder.define(TRAIL, 3);
    }

    public int trail() {
        return entityData.get(TRAIL);
    }

    @Override
    public void tick() {
        Entity target = entityData.get(TARGET) < 0 ? null : level().getEntity(entityData.get(TARGET));
        if (target == null) {
            setDeltaMovement(getDeltaMovement().add(0.0, -GRAVITY, 0.0));
        } else {
            Vec3 away = new Vec3(target.getX(), target.getY() + target.getBbHeight() / 2.0, target.getZ())
                    .subtract(position());
            if (slowing > 1) {
                slowing--;
            }
            double distance = away.length();
            if (distance > ARRIVED) {
                setDeltaMovement(away.scale(1.0 / (distance * slowing)));
            } else {
                setDeltaMovement(getDeltaMovement().scale(0.1));
                if (!level().isClientSide) {
                    entityData.set(TARGET, -1);
                }
            }
            if (level().isClientSide) {
                me.moonscenty.thaumicrekindled.client.FollowingItemTrail.leave(this);
            }
        }
        super.tick();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putShort("trail", (short) trail());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(TRAIL, (int) tag.getShort("trail"));
    }
}
