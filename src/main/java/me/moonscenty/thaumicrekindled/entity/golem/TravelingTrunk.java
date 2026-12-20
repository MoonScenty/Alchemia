package me.moonscenty.thaumicrekindled.entity.golem;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.item.golem.GolemUpgradeItem;
import me.moonscenty.thaumicrekindled.menu.TravelingTrunkMenu;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public class TravelingTrunk extends Mob implements OwnableEntity {
    public static final int SLOTS = 36;
    private static final EntityDataAccessor<Boolean> OPEN = SynchedEntityData.defineId(TravelingTrunk.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> STAY = SynchedEntityData.defineId(TravelingTrunk.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(TravelingTrunk.class,
            EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Byte> UPGRADE = SynchedEntityData.defineId(TravelingTrunk.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> ROWS = SynchedEntityData.defineId(TravelingTrunk.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> ANGER = SynchedEntityData.defineId(TravelingTrunk.class,
            EntityDataSerializers.INT);
    private static final byte BITE = 17;
    private static final byte FED = 18;
    // original keeps a weak list of trunks per owner to pull them through dimensions
    private static final Map<UUID, List<WeakReference<TravelingTrunk>>> LINKED = new HashMap<>();

    public final SimpleContainer inventory = new SimpleContainer(SLOTS);
    public float lid;
    private int jumpDelay;
    private int biteDelay;
    private float hopSpeed = 0.03F;

    public TravelingTrunk(EntityType<? extends TravelingTrunk> type, Level level) {
        super(type, level);
        jumpDelay = random.nextInt(20) + 10;
        setPersistenceRequired();
        setSpeed(0.1F);
        // hops are steered by hand, so the stock controller must not zero them
        moveControl = new MoveControl(this) {
            @Override
            public void tick() {
            }
        };
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 75.0)
                .add(Attributes.ATTACK_DAMAGE, 4.0)
                .add(Attributes.MOVEMENT_SPEED, 0.1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(OPEN, false);
        builder.define(STAY, false);
        builder.define(OWNER, Optional.empty());
        builder.define(UPGRADE, (byte) GolemParts.NO_UPGRADE);
        builder.define(ROWS, (byte) 3);
        builder.define(ANGER, 0);
    }

    public boolean isOpen() {
        return entityData.get(OPEN);
    }

    public void setOpen(boolean open) {
        entityData.set(OPEN, open);
    }

    public boolean stays() {
        return entityData.get(STAY);
    }

    public void setStay(boolean stay) {
        entityData.set(STAY, stay);
    }

    public int upgrade() {
        return entityData.get(UPGRADE);
    }

    public void setUpgrade(int upgrade) {
        entityData.set(UPGRADE, (byte) upgrade);
        entityData.set(ROWS, (byte) (upgrade == GolemParts.EARTH ? 4 : 3));
    }

    public int rows() {
        return entityData.get(ROWS);
    }

    public int anger() {
        return entityData.get(ANGER);
    }

    public void setAnger(int anger) {
        entityData.set(ANGER, anger);
    }

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return entityData.get(OWNER).orElse(null);
    }

    public void setOwner(@Nullable UUID owner) {
        entityData.set(OWNER, Optional.ofNullable(owner));
    }

    private boolean ownedBy(Player player) {
        return player.getUUID().equals(getOwnerUUID());
    }

    @Nullable
    private Player owner() {
        UUID id = getOwnerUUID();
        return id == null ? null : level().getPlayerByUUID(id);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || source.is(DamageTypes.CACTUS)
                || upgrade() == GolemParts.WATER && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType type) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public boolean canChangeDimensions(Level from, Level to) {
        return !stays() && super.canChangeDimensions(from, to);
    }

    @Override
    protected float getFlyingSpeed() {
        return hopSpeed;
    }

    @Override
    public void tick() {
        super.tick();
        if (isInWater()) {
            setDeltaMovement(getDeltaMovement().add(0.0, 0.033, 0.0));
        }
        if (level().isClientSide) {
            boolean open = isOpen();
            if (!onGround() && getDeltaMovement().y < 0.0 && !isInWater()) {
                lid += 0.015F;
            }
            if ((onGround() || isInWater()) && !open) {
                lid = Math.max(0.0F, lid - 0.1F);
            }
            if (open) {
                lid += 0.035F;
            }
            lid = Math.min(lid, open ? 0.5F : 0.2F);
        } else if (getHealth() < getMaxHealth() && (upgrade() == GolemParts.WATER || tickCount % 50 == 0)) {
            heal(1.0F);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (upgrade() == GolemParts.ENTROPY) {
            pullItems();
        }
    }

    @Override
    protected void customServerAiStep() {
        if (anger() > 0) {
            setAnger(anger() - 1);
        }
        if (biteDelay > 0) {
            biteDelay--;
        }
        fallDistance = 0.0F;
        Player owner = owner();
        if (owner == null) {
            return;
        }
        link(owner.getUUID());
        if (!stays() && distanceTo(owner) > 20.0F && hopToOwner(owner)) {
            return;
        }
        LivingEntity target = getTarget();
        if (target != null && !target.isAlive()) {
            setTarget(null);
            setAnger(5);
            target = null;
        }
        LivingEntity attacker = owner.getLastHurtByMob();
        if (!stays() && upgrade() == GolemParts.FIRE && anger() == 0 && target == null && attacker != null
                && attacker.isAlive() && hasLineOfSight(attacker)) {
            setAnger(600);
            setTarget(attacker);
            target = attacker;
        }
        boolean move = false;
        if (anger() > 0 && target != null && target != owner) {
            lookAt(target, 10.0F, 20.0F);
            move = true;
            if (biteDelay <= 0 && distanceTo(target) < 1.5 && target.getBoundingBox().maxY > getBoundingBox().minY
                    && target.getBoundingBox().minY < getBoundingBox().maxY) {
                biteDelay = 10 + random.nextInt(5);
                target.hurt(damageSources().mobAttack(this), 4.0F);
                level().broadcastEntityEvent(this, BITE);
                playSound(SoundEvents.BLAZE_HURT, 0.5F, random.nextFloat() * 0.1F + 0.9F);
            }
        }
        if (distanceTo(owner) > 5.0F && anger() == 0 && !stays()) {
            lookAt(owner, 10.0F, 20.0F);
            move = true;
        }
        if ((onGround() || isInWater()) && jumpDelay-- <= 0 && move) {
            boolean fast = upgrade() == GolemParts.AIR;
            jumpDelay = (random.nextInt(10) + 5) / 3;
            getJumpControl().jump();
            xxa = 1.0F - random.nextFloat() * 2.0F;
            zza = (fast ? 8.0F : 6.0F) * (isInWater() ? 0.75F : 1.0F);
            hopSpeed = fast ? 0.04F : 0.03F;
            playSound(SoundEvents.CHEST_CLOSE, 0.1F, random.nextFloat() * 0.1F + 0.9F);
        } else {
            if (onGround()) {
                xxa = 0.0F;
                zza = 0.0F;
            }
        }
    }

    private boolean hopToOwner(Player owner) {
        int x = Mth.floor(owner.getX()) - 2;
        int z = Mth.floor(owner.getZ()) - 2;
        int y = Mth.floor(owner.getBoundingBox().minY);
        for (int dx = 0; dx <= 4; dx++) {
            for (int dz = 0; dz <= 4; dz++) {
                if (dx >= 1 && dz >= 1 && dx <= 3 && dz <= 3) {
                    continue;
                }
                BlockPos floor = new BlockPos(x + dx, y - 1, z + dz);
                if ((solid(floor) || level().getFluidState(floor).is(FluidTags.WATER)) && !solid(floor.above())
                        && !solid(floor.above(2))) {
                    double tx = x + dx + 0.5;
                    double tz = z + dz + 0.5;
                    level().playSound(null, tx, y, tz, SoundEvents.ENDERMAN_TELEPORT, getSoundSource(), 0.5F, 1.0F);
                    moveTo(tx, y, tz, getYRot(), getXRot());
                    setTarget(null);
                    return true;
                }
            }
        }
        return false;
    }

    private boolean solid(BlockPos pos) {
        return level().getBlockState(pos).isRedstoneConductor(level(), pos);
    }

    private void link(UUID owner) {
        List<WeakReference<TravelingTrunk>> trunks = LINKED.computeIfAbsent(owner, id -> new ArrayList<>());
        trunks.removeIf(trunk -> trunk.get() == null || trunk.get().isRemoved());
        if (trunks.stream().noneMatch(trunk -> trunk.get() == this)) {
            trunks.add(new WeakReference<>(this));
        }
    }

    @SubscribeEvent
    public static void followThroughDimensions(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        List<WeakReference<TravelingTrunk>> trunks = LINKED.get(player.getUUID());
        if (trunks == null) {
            return;
        }
        for (WeakReference<TravelingTrunk> reference : List.copyOf(trunks)) {
            TravelingTrunk trunk = reference.get();
            if (trunk != null && trunk.isAlive() && !trunk.stays() && trunk.level() != player.level()
                    && !trunk.isOnPortalCooldown()) {
                trunk.setPortalCooldown();
                trunk.changeDimension(new DimensionTransition(player.serverLevel(),
                        player.position().add(0.0, 0.25, 0.0), Vec3.ZERO, trunk.getYRot(), trunk.getXRot(),
                        DimensionTransition.DO_NOTHING));
            }
        }
    }

    private void pullItems() {
        if (!isAlive()) {
            return;
        }
        if (level().isClientSide) {
            return;
        }
        RangedWrapper slots = new RangedWrapper(new InvWrapper(inventory), 0, rows() * 9);
        for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, new AABB(position(), position())
                .inflate(0.5))) {
            ItemStack held = item.getItem();
            ItemStack left = ItemHandlerHelper.insertItemStacked(slots, held.copy(), false);
            if (left.getCount() != held.getCount()) {
                playSound(SoundEvents.GENERIC_EAT, 0.5F, random.nextFloat() * 0.5F + 0.5F);
                level().broadcastEntityEvent(this, BITE);
                if (left.isEmpty()) {
                    item.discard();
                } else {
                    item.setItem(left);
                }
            }
        }
        for (ItemEntity item : level().getEntitiesOfClass(ItemEntity.class, new AABB(position(), position())
                .inflate(3.0))) {
            double dx = item.getX() - getX();
            double dy = item.getY() - getY() + getBbHeight() * 0.8F;
            double dz = item.getZ() - getZ();
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (length > 0.0) {
                item.setDeltaMovement(item.getDeltaMovement().subtract(dx / length * 0.075, dy / length * 0.075,
                        dz / length * 0.075));
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.is(me.moonscenty.thaumicrekindled.registry.ModItems.GOLEMANCERS_BELL.get())) {
            return upgrade() == GolemParts.WATER && !ownedBy(player) ? InteractionResult.SUCCESS
                    : InteractionResult.PASS;
        }
        if (upgrade() == GolemParts.NO_UPGRADE && held.getItem() instanceof GolemUpgradeItem upgrade) {
            setUpgrade(upgrade.upgrade());
            held.consume(1, player);
            playSound(ModSounds.GOLEM_UPGRADE.get(), 0.5F, 1.0F);
            player.swing(hand);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        FoodProperties food = held.get(DataComponents.FOOD);
        if (food != null && getHealth() < getMaxHealth()) {
            held.shrink(1);
            heal(food.nutrition());
            if (getHealth() >= getMaxHealth()) {
                playSound(SoundEvents.PLAYER_BURP, 0.5F, random.nextFloat() * 0.5F + 0.5F);
            } else {
                playSound(SoundEvents.GENERIC_EAT, 0.5F, random.nextFloat() * 0.5F + 0.5F);
            }
            level().broadcastEntityEvent(this, FED);
            lid = 0.15F;
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (player instanceof ServerPlayer server && (upgrade() != GolemParts.WATER || ownedBy(player))) {
            int rows = rows();
            server.openMenu(new SimpleMenuProvider((id, inventory, who) -> new TravelingTrunkMenu(id, inventory,
                    this), getDisplayName()), buffer -> {
                        buffer.writeVarInt(getId());
                        buffer.writeVarInt(rows);
                    });
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (event == BITE) {
            lid = 0.15F;
        } else if (event == FED) {
            lid = 0.15F;
            level().addParticle(ParticleTypes.HEART, getRandomX(1.0), getRandomY() + 0.5, getRandomZ(1.0),
                    random.nextGaussian() * 0.02, random.nextGaussian() * 0.02, random.nextGaussian() * 0.02);
        } else {
            super.handleEntityEvent(event);
        }
    }

    public void dropContents() {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.removeItemNoUpdate(slot);
            if (!stack.isEmpty()) {
                spawnAtLocation(stack, 0.0F);
            }
        }
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        dropContents();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.WOOD_STEP;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ITEM_BREAK;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5F;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Stay", stays());
        tag.putByte("Upgrade", (byte) upgrade());
        UUID owner = getOwnerUUID();
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        ContainerHelper.saveAllItems(tag, inventory.getItems(), registryAccess());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setStay(tag.getBoolean("Stay"));
        setUpgrade(tag.contains("Upgrade") ? tag.getByte("Upgrade") : GolemParts.NO_UPGRADE);
        setOwner(tag.hasUUID("Owner") ? tag.getUUID("Owner") : null);
        inventory.clearContent();
        ContainerHelper.loadAllItems(tag, inventory.getItems(), registryAccess());
    }
}
