package me.moonscenty.thaumicrekindled.entity;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

// TC4 EntityAspectOrb: a mote of one aspect that flies to a wand with room for it
public class AspectOrb extends Entity {
    private static final EntityDataAccessor<String> ASPECT =
            SynchedEntityData.defineId(AspectOrb.class, EntityDataSerializers.STRING);
    public static final int LASTS = 150;
    private static final double SEEKS = 8.0;

    public int age;
    private int health = 5;
    private int value;
    @Nullable
    private Player following;

    public AspectOrb(EntityType<? extends AspectOrb> type, Level level) {
        super(type, level);
    }

    public AspectOrb(Level level, double x, double y, double z, Holder<Aspect> aspect, int value) {
        this(ModEntities.ASPECT_ORB.get(), level);
        setPos(x, y, z);
        setYRot((float) (Math.random() * 360.0));
        setDeltaMovement((Math.random() * 0.2F - 0.1F) * 2.0F, Math.random() * 0.2 * 2.0F,
                (Math.random() * 0.2F - 0.1F) * 2.0F);
        this.value = value;
        entityData.set(ASPECT, aspect.value().id().toString());
    }

    @Nullable
    public Holder<Aspect> aspect() {
        String id = entityData.get(ASPECT);
        return id.isEmpty() ? null : ModAspects.byId(id);
    }

    public int value() {
        return value;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ASPECT, "");
    }

    @Override
    public void tick() {
        super.tick();
        xo = getX();
        yo = getY();
        zo = getZ();
        setDeltaMovement(getDeltaMovement().add(0.0, -0.03, 0.0));
        if (level().getFluidState(blockPosition()).is(FluidTags.LAVA)) {
            setDeltaMovement((random.nextFloat() - random.nextFloat()) * 0.2F, 0.2F,
                    (random.nextFloat() - random.nextFloat()) * 0.2F);
            playSound(SoundEvents.FIRE_EXTINGUISH, 0.4F, 2.0F + random.nextFloat() * 0.4F);
        }
        moveTowardsClosestSpace(getX(), (getBoundingBox().minY + getBoundingBox().maxY) / 2.0, getZ());

        Holder<Aspect> aspect = aspect();
        if (tickCount % 5 == 0 && following == null && aspect != null) {
            double nearest = Double.MAX_VALUE;
            for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(SEEKS))) {
                double away = player.distanceToSqr(this);
                if (away < nearest && wandWithRoom(player, aspect, value) >= 0) {
                    nearest = away;
                    following = player;
                }
            }
        }
        if (following != null) {
            double dx = (following.getX() - getX()) / SEEKS;
            double dy = (following.getY() + following.getEyeHeight() - getY()) / SEEKS;
            double dz = (following.getZ() - getZ()) / SEEKS;
            double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double pull = 1.0 - far;
            if (pull > 0.0) {
                pull *= pull;
                setDeltaMovement(getDeltaMovement().add(dx / far * pull * 0.1, dy / far * pull * 0.1,
                        dz / far * pull * 0.1));
            }
        }
        move(MoverType.SELF, getDeltaMovement());
        float friction = 0.98F;
        if (onGround()) {
            BlockPos under = BlockPos.containing(getX(), getBoundingBox().minY - 1.0, getZ());
            if (!level().getBlockState(under).isAir()) {
                friction = level().getBlockState(under).getFriction(level(), under, this) * 0.98F;
            } else {
                friction = 0.58800006F;
            }
        }
        Vec3 motion = getDeltaMovement();
        setDeltaMovement(motion.x * friction, motion.y * 0.98F, motion.z * friction);
        if (onGround()) {
            setDeltaMovement(getDeltaMovement().multiply(1.0, -0.9, 1.0));
        }
        if (++age >= LASTS) {
            discard();
        }
    }

    // original isWandInHotbarWithRoom
    public static int wandWithRoom(Player player, Holder<Aspect> aspect, int amount) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().items.get(slot);
            if (stack.getItem() instanceof WandItem && WandItem.addVis(stack, aspect, amount, false) < amount) {
                return slot;
            }
        }
        return -1;
    }

    @Override
    public void playerTouch(Player player) {
        Holder<Aspect> aspect = aspect();
        if (level().isClientSide || aspect == null || !aspect.value().isPrimal()) {
            return;
        }
        int slot = wandWithRoom(player, aspect, value);
        if (slot >= 0 && player.takeXpDelay == 0) {
            WandItem.addVis(player.getInventory().items.get(slot), aspect, value, true);
            player.takeXpDelay = 2;
            playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.1F,
                    0.5F * ((random.nextFloat() - random.nextFloat()) * 0.7F + 1.8F));
            discard();
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source)) {
            return false;
        }
        markHurt();
        health = (int) (health - amount);
        if (health <= 0) {
            discard();
        }
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double range = 0.5 * 64.0 * getViewScale();
        return distance < range * range;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        health = tag.getShort("Health") & 255;
        age = tag.getShort("Age");
        value = tag.getShort("Value");
        entityData.set(ASPECT, tag.getString("Aspect"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putShort("Health", (short) health);
        tag.putShort("Age", (short) age);
        tag.putShort("Value", (short) value);
        tag.putString("Aspect", entityData.get(ASPECT));
    }

    // original livingTick: a mob a player struck lately gives off motes of its primals
    @net.neoforged.fml.common.EventBusSubscriber(modid = me.moonscenty.thaumicrekindled.ThaumicRekindled.MODID)
    public static final class FromTheSlain {
        private FromTheSlain() {
        }

        @net.neoforged.bus.api.SubscribeEvent
        public static void onDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
            var dead = event.getEntity();
            // original: else-if after the taint, so what rises tainted leaves no orbs
            if (dead.level().isClientSide || !event.isRecentlyHit() || TaintConversion.rises(dead)) {
                return;
            }
            var primals = me.moonscenty.thaumicrekindled.aspect.Aspects.of(dead).toPrimals();
            for (Holder<Aspect> aspect : primals.sortedByName()) {
                if (dead.getRandom().nextBoolean()) {
                    dead.level().addFreshEntity(new AspectOrb(dead.level(), dead.getX(), dead.getY(), dead.getZ(),
                            aspect, 1 + dead.getRandom().nextInt(primals.get(aspect))));
                }
            }
        }
    }
}
