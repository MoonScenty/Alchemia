package me.moonscenty.thaumicrekindled.entity.golem;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.golem.GolemInventory;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.golem.GolemType;
import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemCarryGoals;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemFightGoals;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemEssentiaGoals;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemFishGoal;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemLiquidGoals;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemReapGoals;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemHomeGoals;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemPickupGoal;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemStacks;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemUseGoal;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemWork;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.item.golem.GolemCoreItem;
import me.moonscenty.thaumicrekindled.item.golem.GolemDecorationItem;
import me.moonscenty.thaumicrekindled.item.golem.GolemUpgradeItem;
import me.moonscenty.thaumicrekindled.menu.GolemMenu;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

public class Golem extends AbstractGolem {
    public static final byte ACTION = 4;
    public static final byte HEALING = 5;
    public static final byte LEFT_ARM = 6;
    public static final byte BOOTUP = 7;
    public static final byte RIGHT_ARM = 8;

    public static final int TOGGLE_FIRST = 0;
    public static final int NO_HOSTILES = 1;
    public static final int NO_ANIMALS = 2;
    public static final int NO_PLAYERS = 3;
    public static final int NO_CREEPERS = 4;
    public static final int ORE_DICTIONARY = 5;
    public static final int IGNORE_DAMAGE = 6;
    public static final int IGNORE_NBT = 7;

    private static final int HOME_RADIUS = 32;
    private static final double LEASH_SQ = 2304.0;

    private static final EntityDataAccessor<Integer> TYPE =
            SynchedEntityData.defineId(Golem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CORE =
            SynchedEntityData.defineId(Golem.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ADVANCED =
            SynchedEntityData.defineId(Golem.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> DECORATION =
            SynchedEntityData.defineId(Golem.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> UPGRADES =
            SynchedEntityData.defineId(Golem.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> COLOURS =
            SynchedEntityData.defineId(Golem.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Byte> TOGGLES =
            SynchedEntityData.defineId(Golem.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<ItemStack> CARRIED_SHOWN =
            SynchedEntityData.defineId(Golem.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<net.minecraft.nbt.CompoundTag> FLUID_SHOWN =
            SynchedEntityData.defineId(Golem.class, EntityDataSerializers.COMPOUND_TAG);

    public final GolemInventory inventory = new GolemInventory(1);
    private ItemStack carried = ItemStack.EMPTY;
    private int[] upgrades = {GolemParts.NO_UPGRADE};
    private int[] colours = {GolemMarker.ANY};
    private List<GolemMarker> markers = new ArrayList<>();
    private Direction homeFacing = Direction.DOWN;
    @Nullable
    private UUID owner;
    public boolean paused;
    public boolean inactive;
    private int regenTimer;

    public int action;
    public int leftArm;
    public int rightArm;
    public int healing;
    public float bootup = -1.0F;
    public ItemStack watched = ItemStack.EMPTY;
    public net.neoforged.neoforge.fluids.FluidStack fluidCarried = net.neoforged.neoforge.fluids.FluidStack.EMPTY;
    public net.neoforged.neoforge.fluids.FluidStack fluidWatched = net.neoforged.neoforge.fluids.FluidStack.EMPTY;
    @Nullable
    public net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect> essentia;
    public int essentiaAmount;
    public final List<GolemWork.Timeout> timeouts = new ArrayList<>();

    public Golem(EntityType<? extends Golem> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        if (getNavigation() instanceof GroundPathNavigation ground) {
            ground.setCanOpenDoors(true);
            ground.setCanPassDoors(true);
            ground.setCanFloat(true);
        }
    }

    public static AttributeSupplier.Builder attributes() {
        return AbstractGolem.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.ATTACK_DAMAGE, 1.0)
                .add(Attributes.MOVEMENT_SPEED, 0.6)
                .add(Attributes.FOLLOW_RANGE, 32.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TYPE, GolemType.WOOD.ordinal());
        builder.define(CORE, GolemParts.NO_CORE);
        builder.define(ADVANCED, false);
        builder.define(DECORATION, "");
        builder.define(UPGRADES, "");
        builder.define(COLOURS, "");
        builder.define(TOGGLES, (byte) 0);
        builder.define(CARRIED_SHOWN, ItemStack.EMPTY);
        builder.define(FLUID_SHOWN, new net.minecraft.nbt.CompoundTag());
    }

    /** Sets up a golem fresh from a placer, as the original's constructor and setup(side) did. */
    public void build(GolemType type, boolean advanced, int core, List<Integer> upgrades, String decoration,
            Direction facing) {
        entityData.set(TYPE, type.ordinal());
        entityData.set(ADVANCED, advanced);
        entityData.set(CORE, core);
        entityData.set(DECORATION, decoration);
        int[] slots = new int[type.upgrades + (advanced ? 1 : 0)];
        for (int slot = 0; slot < slots.length; slot++) {
            slots[slot] = slot < upgrades.size() ? upgrades.get(slot) : GolemParts.NO_UPGRADE;
        }
        this.upgrades = slots;
        syncUpgrades();
        this.homeFacing = facing;
        setupGolem();
        setupInventory();
        setHealth(getMaxHealth());
        updateCarried();
    }

    public GolemType golemType() {
        return GolemType.of(entityData.get(TYPE));
    }

    public int core() {
        return entityData.get(CORE);
    }

    public boolean advanced() {
        return entityData.get(ADVANCED);
    }

    public String decoration() {
        return entityData.get(DECORATION);
    }

    public boolean wears(char accessory) {
        return decoration().indexOf(accessory) >= 0;
    }

    public int upgradeSlots() {
        return entityData.get(UPGRADES).length();
    }

    public int upgrade(int slot) {
        String shown = entityData.get(UPGRADES);
        if (slot < 0 || slot >= shown.length()) {
            return GolemParts.NO_UPGRADE;
        }
        int value = Character.digit(shown.charAt(slot), 16);
        return value == 15 || value < 0 ? GolemParts.NO_UPGRADE : value;
    }

    public int upgradeAmount(int kind) {
        int count = 0;
        for (int slot = 0; slot < upgradeSlots(); slot++) {
            if (upgrade(slot) == kind) {
                count++;
            }
        }
        return count;
    }

    public List<Integer> upgradeList() {
        List<Integer> out = new ArrayList<>();
        for (int value : upgrades) {
            out.add(value);
        }
        return out;
    }

    private void syncUpgrades() {
        StringBuilder shown = new StringBuilder();
        for (int value : upgrades) {
            shown.append(value < 0 ? 'f' : Character.forDigit(value, 16));
        }
        entityData.set(UPGRADES, shown.toString());
    }

    public int colour(int slot) {
        String shown = entityData.get(COLOURS);
        if (slot < 0 || slot >= shown.length() || shown.charAt(slot) == 'h') {
            return GolemMarker.ANY;
        }
        return Character.digit(shown.charAt(slot), 16);
    }

    public void setColour(int slot, int colour) {
        if (slot < 0 || slot >= colours.length) {
            return;
        }
        colours[slot] = colour;
        syncColours();
    }

    private void syncColours() {
        StringBuilder shown = new StringBuilder();
        for (int value : colours) {
            shown.append(value < 0 ? 'h' : Character.forDigit(value, 16));
        }
        entityData.set(COLOURS, shown.toString());
    }

    public boolean toggle(int index) {
        return (entityData.get(TOGGLES) >> index & 1) == 1;
    }

    public void flipToggle(int index) {
        entityData.set(TOGGLES, (byte) (entityData.get(TOGGLES) ^ 1 << index));
    }

    public boolean attacksHostiles() {
        return !toggle(NO_HOSTILES);
    }

    public boolean attacksAnimals() {
        return !toggle(NO_ANIMALS);
    }

    public boolean attacksPlayers() {
        return !toggle(NO_PLAYERS);
    }

    public boolean matchesTags() {
        return toggle(ORE_DICTIONARY);
    }

    public boolean ignoresDamage() {
        return toggle(IGNORE_DAMAGE);
    }

    public boolean ignoresComponents() {
        return toggle(IGNORE_NBT);
    }

    // original passes the entropy upgrade as the "fuzzy" flag to its item lists
    public boolean fuzzy() {
        return upgradeAmount(GolemParts.ENTROPY) > 0;
    }

    public boolean same(ItemStack a, ItemStack b) {
        return GolemStacks.same(a, b, matchesTags(), ignoresDamage(), ignoresComponents());
    }

    // original getColorsMatching: every slot's colour when no filter is set
    public List<Integer> coloursMatching(ItemStack stack) {
        List<Integer> out = new ArrayList<>();
        int slots = inventory.getContainerSize();
        boolean anything = inventory.anything();
        for (int slot = 0; slot < slots; slot++) {
            if (!anything || same(inventory.getItem(slot), stack)) {
                out.add(colour(slot));
            }
        }
        return out;
    }

    // original isValidTarget
    public boolean isValidTarget(Entity target) {
        if (!target.isAlive() || target instanceof Player player && player.getUUID().equals(owner)
                || !isWithinRestriction(target.blockPosition())) {
            return false;
        }
        boolean beast = (target instanceof Animal || target instanceof AmbientCreature || target instanceof WaterAnimal)
                && !(target instanceof Enemy) && !(target instanceof TamableAnimal tame && tame.isTame())
                && !(target instanceof AbstractGolem);
        if (core() == GolemParts.BUTCHER) {
            return beast && !(target instanceof Animal animal && animal.isBaby());
        }
        boolean order = upgradeAmount(GolemParts.ORDER) > 0;
        if (attacksCreepers() && order && target instanceof Creeper) {
            return true;
        }
        if (attacksHostiles() && target instanceof Enemy && !(target instanceof Creeper)) {
            return true;
        }
        if (attacksAnimals() && order && beast) {
            return true;
        }
        return attacksPlayers() && order && target instanceof Player;
    }

    public void shootDart(LivingEntity target) {
        GolemDart dart = new GolemDart(level(), this, target, 1.6F, 7.0F - upgradeAmount(GolemParts.WATER) * 1.75F);
        dart.setBaseDamage(getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.4F);
        playSound(ModSounds.GOLEM_IRON_SHOOT.get(), 0.5F, 1.0F / (random.nextFloat() * 0.4F + 0.6F));
        level().addFreshEntity(dart);
        startLeftArm();
    }

    public BlockPos homeContainer() {
        return home().relative(homeFacing.getOpposite());
    }

    // original checks for work when ticksExisted % golemDelay is 0 on its every-third-tick task pass
    public boolean due() {
        int delay = ThaumicRekindledConfig.server(ThaumicRekindledConfig.GOLEM_DELAY);
        int period = delay * 3 / gcd(delay, 3);
        return tickCount % period < 2;
    }

    private static int gcd(int a, int b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    public boolean attacksCreepers() {
        return !toggle(NO_CREEPERS);
    }

    public int strength() {
        return golemType().strength + upgradeAmount(GolemParts.EARTH);
    }

    public int carryLimit() {
        int base = golemType().carry;
        return base + Math.min(16, Math.max(4, base)) * upgradeAmount(GolemParts.EARTH);
    }

    public int fluidCarryLimit() {
        return Mth.floor(Math.sqrt(carryLimit())) * 1000;
    }

    public float range() {
        float range = 16 + upgradeAmount(GolemParts.WATER) * 4;
        if (wears(GolemParts.SPECTACLES)) {
            range += Math.max(range * 0.1F, 1.0F);
        }
        if (advanced()) {
            range += Math.max(range * 0.2F, 2.0F);
        }
        return range;
    }

    public int attackSpeed() {
        return 20 - (advanced() ? 2 : 0);
    }

    public Direction homeFacing() {
        return homeFacing;
    }

    public BlockPos home() {
        return getRestrictCenter();
    }

    public void setHome(BlockPos home) {
        restrictTo(home, HOME_RADIUS);
    }

    @Override
    public boolean isWithinRestriction(BlockPos pos) {
        float range = range();
        return getRestrictCenter().distSqr(pos) < range * range;
    }

    public List<GolemMarker> markers() {
        markers.removeIf(marker -> !marker.dimension().equals(level().dimension()));
        return markers;
    }

    public void setMarkers(List<GolemMarker> markers) {
        this.markers = new ArrayList<>(markers);
    }

    public void setOwner(@Nullable UUID owner) {
        this.owner = owner;
    }

    @Nullable
    public UUID owner() {
        return owner;
    }

    public ItemStack carried() {
        return carried;
    }

    public void setCarried(ItemStack stack) {
        carried = stack;
        updateCarried();
    }

    public int carrySpace() {
        if (carried.isEmpty()) {
            return carryLimit();
        }
        return Math.min(carryLimit() - carried.getCount(), carried.getMaxStackSize() - carried.getCount());
    }

    public ItemStack carriedShown() {
        return entityData.get(CARRIED_SHOWN);
    }

    public net.neoforged.neoforge.fluids.FluidStack fluidShown() {
        net.minecraft.nbt.CompoundTag shown = entityData.get(FLUID_SHOWN);
        if (!shown.contains("Fluid")) {
            return net.neoforged.neoforge.fluids.FluidStack.EMPTY;
        }
        return new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.core.registries.BuiltInRegistries.FLUID
                .get(net.minecraft.resources.ResourceLocation.parse(shown.getString("Fluid"))), shown.getInt("Amount"));
    }

    // original updateCarried: a liquid golem shows its fluid, an essentia golem a jar filled to match
    public void updateCarried() {
        net.minecraft.nbt.CompoundTag fluid = new net.minecraft.nbt.CompoundTag();
        ItemStack shown = carried.copy();
        if (carried.isEmpty() && core() == GolemParts.LIQUID && !fluidCarried.isEmpty()) {
            fluid.putString("Fluid", net.minecraft.core.registries.BuiltInRegistries.FLUID
                    .getKey(fluidCarried.getFluid()).toString());
            fluid.putInt("Amount", fluidCarried.getAmount());
        } else if (carried.isEmpty() && core() == GolemParts.ESSENTIA) {
            shown = new ItemStack(me.moonscenty.thaumicrekindled.registry.ModBlocks.JAR.get());
            int amount = (int) (64.0F * essentiaAmount / carryLimit());
            if (essentia != null && amount > 0) {
                shown.set(me.moonscenty.thaumicrekindled.registry.ModDataComponents.CONTENTS.get(),
                        me.moonscenty.thaumicrekindled.aspect.AspectList.of(essentia, amount));
            }
        }
        entityData.set(CARRIED_SHOWN, shown);
        entityData.set(FLUID_SHOWN, fluid);
    }

    private void setupGolem() {
        boolean swims = golemType().swims();
        setPathfindingMalus(PathType.WATER, swims ? 0.0F : -1.0F);
        int hat = wears(GolemParts.TOP_HAT) ? 5 : 0;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(golemType().health + hat);
        // original adds the earth upgrades twice: once through strength
        int damage = 2 + strength() + upgradeAmount(GolemParts.EARTH);
        if (wears(GolemParts.MACE)) {
            damage += 2;
        }
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(damage);
        goalSelector.removeAllGoals(goal -> true);
        targetSelector.removeAllGoals(goal -> true);
        if (core() > GolemParts.NO_CORE) {
            // original order: goals are tried in the order added, the core's before the common ones
            goalSelector.addGoal(0, new GolemAvoidCreeperGoal(this));
            coreGoals();
            goalSelector.addGoal(5, new GolemDoorGoal(this));
            goalSelector.addGoal(6, new GolemReturnHomeGoal(this));
            goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
            goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        }
    }

    // original setupGolem's task lists, by core
    private void coreGoals() {
        switch (core()) {
            case GolemParts.FILL -> {
                goalSelector.addGoal(0, new GolemHomeGoals.Replace(this));
                goalSelector.addGoal(1, new GolemHomeGoals.Place(this));
                goalSelector.addGoal(2, new GolemHomeGoals.Drop(this));
                goalSelector.addGoal(3, new GolemCarryGoals.FillTake(this));
                goalSelector.addGoal(4, new GolemCarryGoals.FillGoto(this));
            }
            case GolemParts.EMPTY -> {
                goalSelector.addGoal(0, new GolemHomeGoals.Replace(this));
                goalSelector.addGoal(1, new GolemCarryGoals.EmptyPlace(this, false));
                goalSelector.addGoal(2, new GolemCarryGoals.EmptyDrop(this));
                goalSelector.addGoal(3, new GolemCarryGoals.EmptyGoto(this));
                goalSelector.addGoal(4, new GolemHomeGoals.Take(this));
            }
            case GolemParts.GATHER -> {
                goalSelector.addGoal(0, new GolemHomeGoals.Replace(this));
                goalSelector.addGoal(1, new GolemHomeGoals.Place(this));
                goalSelector.addGoal(2, new GolemPickupGoal(this));
            }
            case GolemParts.HARVEST -> goalSelector.addGoal(2, new GolemReapGoals.Harvest(this));
            case GolemParts.LUMBER -> goalSelector.addGoal(2, new GolemReapGoals.Lumber(this));
            case GolemParts.FISH -> goalSelector.addGoal(2, new GolemFishGoal(this));
            case GolemParts.GUARD, GolemParts.BUTCHER -> {
                if (wears(GolemParts.DART_LAUNCHER)) {
                    goalSelector.addGoal(2, new GolemFightGoals.Shoot(this));
                }
                goalSelector.addGoal(3, new GolemFightGoals.Strike(this));
                if (core() == GolemParts.GUARD) {
                    targetSelector.addGoal(1, new GolemFightGoals.Revenge(this));
                    targetSelector.addGoal(2, new GolemFightGoals.Pick(this, false));
                } else {
                    targetSelector.addGoal(1, new GolemFightGoals.Pick(this, true));
                }
            }
            case GolemParts.LIQUID -> {
                goalSelector.addGoal(1, new GolemLiquidGoals.Empty(this));
                goalSelector.addGoal(2, new GolemLiquidGoals.Gather(this));
                goalSelector.addGoal(3, new GolemLiquidGoals.Goto(this));
            }
            case GolemParts.ESSENTIA -> {
                goalSelector.addGoal(1, new GolemEssentiaGoals.Empty(this));
                goalSelector.addGoal(2, new GolemEssentiaGoals.Gather(this));
                goalSelector.addGoal(3, new GolemEssentiaGoals.Goto(this));
            }
            case GolemParts.USE -> {
                goalSelector.addGoal(0, new GolemHomeGoals.Replace(this));
                goalSelector.addGoal(0, new GolemUseGoal(this));
                goalSelector.addGoal(4, new GolemHomeGoals.Take(this));
            }
            case GolemParts.SORTING -> {
                goalSelector.addGoal(0, new GolemHomeGoals.Replace(this));
                goalSelector.addGoal(1, new GolemCarryGoals.EmptyPlace(this, true));
                goalSelector.addGoal(3, new GolemCarryGoals.SortingGoto(this));
                goalSelector.addGoal(4, new GolemHomeGoals.TakeSorting(this));
            }
            default -> {
            }
        }
    }

    private void setupInventory() {
        int core = core();
        if (!GolemParts.hasInventory(core)) {
            return;
        }
        int size = core == GolemParts.LIQUID ? 1 + upgradeAmount(GolemParts.FIRE)
                : 6 + upgradeAmount(GolemParts.FIRE) * 6;
        inventory.resize(size);
        int[] grown = new int[size];
        for (int slot = 0; slot < size; slot++) {
            grown[slot] = slot < colours.length ? colours[slot] : GolemMarker.ANY;
        }
        colours = grown;
        syncColours();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key.equals(CORE) && level().isClientSide && bootup < 0.0F && core() > GolemParts.NO_CORE) {
            bootup = 0.0F;
        }
    }

    @Override
    public float getSpeed() {
        if (paused || inactive) {
            return 0.0F;
        }
        float speed = golemType().speed * (wears(GolemParts.BOWTIE) ? 1.1F : 1.0F);
        if (wears(GolemParts.PLATING)) {
            speed *= 0.88F;
        }
        speed *= 1.0F + upgradeAmount(GolemParts.AIR) * 0.15F;
        if (advanced()) {
            speed *= 1.1F;
        }
        if (isInWater() && golemType().swims()) {
            speed *= 2.0F;
        }
        return speed;
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || paused || inactive;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (action > 0) {
            action--;
        }
        if (leftArm > 0) {
            leftArm--;
        }
        if (rightArm > 0) {
            rightArm--;
        }
        if (healing > 0) {
            healing--;
        }
        inactive = GolemFetters.holds(this);
        if (!level().isClientSide) {
            regenerate();
            leashHome();
        } else if (bootup > 0.0F && core() > GolemParts.NO_CORE) {
            bootup *= bootup / 33.1F;
            level().playLocalSound(getX(), getY(), getZ(), ModSounds.CAMERA_TICKS.get(), SoundSource.NEUTRAL,
                    bootup * 0.2F, bootup, false);
        }
    }

    private void regenerate() {
        if (regenTimer > 0) {
            regenTimer--;
            return;
        }
        regenTimer = golemType().regenDelay;
        if (wears(GolemParts.FEZ)) {
            regenTimer = (int) (regenTimer * 0.66F);
        }
        if (getHealth() < getMaxHealth()) {
            level().broadcastEntityEvent(this, HEALING);
            heal(1.0F);
        }
    }

    // original pulls a golem home when it strays 48 blocks or is stuck in a wall
    private void leashHome() {
        BlockPos home = home();
        if (distanceToSqr(home.getX(), home.getY(), home.getZ()) < LEASH_SQ && !isInWall()) {
            return;
        }
        for (int dy = 1; dy >= -1; dy--) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos spot = home.offset(dx, dy, dz);
                    BlockPos below = spot.below();
                    if (level().getBlockState(below).isFaceSturdy(level(), below, Direction.UP)
                            && !level().getBlockState(spot).isRedstoneConductor(level(), spot)) {
                        moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, getYRot(), getXRot());
                        getNavigation().stop();
                        return;
                    }
                }
            }
        }
    }

    public void startAction() {
        if (action == 0) {
            action = 6;
            level().broadcastEntityEvent(this, ACTION);
        }
    }

    public void startLeftArm() {
        if (leftArm == 0) {
            leftArm = 5;
            level().broadcastEntityEvent(this, LEFT_ARM);
        }
    }

    public void startRightArm() {
        if (rightArm == 0) {
            rightArm = 5;
            level().broadcastEntityEvent(this, RIGHT_ARM);
        }
    }

    public int actionTimer() {
        return 3 - Math.abs(action - 3);
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case ACTION -> action = 6;
            case HEALING -> healing = 5;
            case LEFT_ARM -> leftArm = 5;
            case RIGHT_ARM -> rightArm = 5;
            case BOOTUP -> bootup = 33.0F;
            default -> super.handleEntityEvent(id);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        if (core() > GolemParts.NO_CORE && held.is(ModItems.GOLEMANCERS_BELL.get())) {
            return InteractionResult.PASS;
        }
        if (core() == GolemParts.NO_CORE && held.getItem() instanceof GolemCoreItem coreItem
                && coreItem.core() != GolemParts.NO_CORE) {
            if (!level().isClientSide) {
                entityData.set(CORE, coreItem.core());
                setupGolem();
                setupInventory();
                held.shrink(1);
                playSound(ModSounds.GOLEM_UPGRADE.get(), 0.5F, 1.0F);
                level().broadcastEntityEvent(this, BOOTUP);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (held.getItem() instanceof GolemUpgradeItem upgradeItem) {
            return fitUpgrade(upgradeItem.upgrade(), held) ? InteractionResult.sidedSuccess(level().isClientSide)
                    : InteractionResult.PASS;
        }
        return interactOtherwise(player, held);
    }

    private boolean fitUpgrade(int kind, ItemStack held) {
        for (int slot = 0; slot < upgrades.length; slot++) {
            if (upgrade(slot) == GolemParts.NO_UPGRADE && upgradeAmount(kind) < 2) {
                if (!level().isClientSide) {
                    upgrades[slot] = kind;
                    syncUpgrades();
                    setupGolem();
                    setupInventory();
                    held.shrink(1);
                    playSound(ModSounds.GOLEM_UPGRADE.get(), 0.5F, 1.0F);
                }
                return true;
            }
        }
        return false;
    }

    // original's customInteraction: always lets the item act afterwards
    private InteractionResult interactOtherwise(Player player, ItemStack held) {
        if (held.getItem() instanceof GolemDecorationItem accessory) {
            wearAccessory(accessory.accessory(), held);
            player.swing(InteractionHand.MAIN_HAND);
            return InteractionResult.PASS;
        }
        if (held.is(Items.COOKIE)) {
            held.shrink(1);
            player.swing(InteractionHand.MAIN_HAND);
            for (int heart = 0; heart < 3; heart++) {
                level().addParticle(ParticleTypes.HEART, getRandomX(1.0), getRandomY() + 0.5, getRandomZ(1.0),
                        random.nextGaussian() * 0.02, random.nextGaussian() * 0.02, random.nextGaussian() * 0.02);
                playSound(SoundEvents.GENERIC_EAT, 0.3F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
            }
            heal(5.0F);
            return InteractionResult.PASS;
        }
        if (core() > GolemParts.NO_CORE && GolemParts.hasGui(core()) && !(held.getItem() instanceof WandItem)
                && player instanceof ServerPlayer server) {
            openMenu(server);
        }
        return InteractionResult.PASS;
    }

    private void wearAccessory(char accessory, ItemStack held) {
        String worn = decoration();
        if (!GolemParts.fits(worn, accessory)) {
            return;
        }
        if (!level().isClientSide) {
            entityData.set(DECORATION, worn + accessory);
            held.shrink(1);
            playSound(ModSounds.CAMERA_CLACK.get(), 1.0F, 1.0F);
            setupGolem();
        }
    }

    private void openMenu(ServerPlayer player) {
        int slots = inventory.getContainerSize();
        player.openMenu(new SimpleMenuProvider((id, playerInventory, who) -> new GolemMenu(id, playerInventory, this),
                getDisplayName()), buffer -> {
                    buffer.writeVarInt(getId());
                    buffer.writeVarInt(slots);
                });
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        paused = false;
        if (source.is(DamageTypes.CACTUS)) {
            return false;
        }
        if (golemType() == GolemType.THAUMIUM && source.is(DamageTypes.MAGIC)) {
            amount *= 0.5F;
        }
        int spikes = upgradeAmount(GolemParts.ENTROPY);
        Entity attacker = source.getDirectEntity();
        if (!level().isClientSide && attacker != null && spikes > 0 && attacker != this) {
            attacker.hurt(damageSources().thorns(this), spikes * 2 + random.nextInt(2 * spikes));
            attacker.playSound(SoundEvents.THORNS_HIT, 0.5F, 1.0F);
        }
        return super.hurt(source, amount);
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        if (source.is(DamageTypeTags.IS_FIRE) && golemType().fireResist) {
            return;
        }
        if (source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            BlockPos home = home();
            moveTo(home.getX() + 0.5, home.getY() + 0.5, home.getZ() + 0.5, 0.0F, 0.0F);
        }
        super.actuallyHurt(source, amount);
    }

    @Override
    public boolean fireImmune() {
        return golemType().fireResist || super.fireImmune();
    }

    @Override
    public int getArmorValue() {
        int armour = super.getArmorValue() + golemType().armour;
        if (wears(GolemParts.VISOR)) {
            armour++;
        }
        if (wears(GolemParts.PLATING)) {
            armour += 4;
        }
        return Math.min(armour, 20);
    }

    private static final com.mojang.authlib.GameProfile VISOR = new com.mojang.authlib.GameProfile(
            java.util.UUID.fromString("3c1e7a52-9d4b-4f6e-b2a8-5e0c7d9f1a64"), "[Thaumic Golem]");

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) {
            // original setRecentlyHit: a player-kill as far as drops go; 1.21 drops need a player to name
            if (wears(GolemParts.VISOR) && target instanceof LivingEntity living
                    && level() instanceof net.minecraft.server.level.ServerLevel server) {
                living.setLastHurtByPlayer(net.neoforged.neoforge.common.util.FakePlayerFactory.get(server, VISOR));
                living.lastHurtByPlayerTime = 100;
            }
            int fire = upgradeAmount(GolemParts.FIRE);
            if (fire > 0) {
                target.igniteForSeconds(fire * 4);
            }
        }
        return hit;
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected int decreaseAirSupply(int air) {
        return air;
    }

    @Override
    public boolean canAttackType(EntityType<?> type) {
        return type != EntityType.VILLAGER && type != EntityType.BAT && type != getType();
    }

    @Nullable
    @Override
    public LivingEntity getTarget() {
        LivingEntity target = super.getTarget();
        return target != null && !target.isAlive() ? null : target;
    }

    @Override
    protected float getSoundVolume() {
        return 0.1F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CAMERA_CLACK.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.CAMERA_CLACK.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CAMERA_CLACK.get();
    }

    @Override
    protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, DamageSource source,
            boolean recentlyHit) {
        dropCarried();
    }

    public void dropCarried() {
        if (!level().isClientSide && !carried.isEmpty()) {
            spawnAtLocation(carried, 0.5F);
            carried = ItemStack.EMPTY;
        }
    }

    @Override
    protected Component getTypeName() {
        return Component.translatable(ModItems.GOLEM_PLACERS.get(golemType()).get().getDescriptionId());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        BlockPos home = home();
        tag.putInt("HomeX", home.getX());
        tag.putInt("HomeY", home.getY());
        tag.putInt("HomeZ", home.getZ());
        tag.putByte("HomeFacing", (byte) homeFacing.get3DDataValue());
        tag.putByte("GolemType", (byte) golemType().ordinal());
        tag.putByte("Core", (byte) core());
        tag.putString("Decoration", decoration());
        tag.putByte("Toggles", entityData.get(TOGGLES));
        tag.putBoolean("Advanced", advanced());
        tag.putIntArray("Colours", colours);
        tag.putIntArray("Upgrades", upgrades);
        if (!carried.isEmpty()) {
            tag.put("ItemCarried", carried.save(registryAccess()));
        }
        if (core() == GolemParts.LIQUID && !fluidCarried.isEmpty()) {
            tag.put("FluidCarried", fluidCarried.save(registryAccess()));
        }
        if (core() == GolemParts.ESSENTIA && essentia != null && essentiaAmount > 0) {
            tag.putString("Essentia", essentia.value().id().toString());
            tag.putInt("EssentiaAmount", essentiaAmount);
        }
        if (owner != null) {
            tag.putUUID("Owner", owner);
        }
        GolemMarker.LIST_CODEC.encodeStart(registryAccess().createSerializationContext(NbtOps.INSTANCE), markers)
                .ifSuccess(encoded -> tag.put("Markers", encoded));
        GolemInventory.CODEC.encodeStart(registryAccess().createSerializationContext(NbtOps.INSTANCE),
                inventory.entries()).ifSuccess(encoded -> tag.put("Inventory", encoded));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setHome(new BlockPos(tag.getInt("HomeX"), tag.getInt("HomeY"), tag.getInt("HomeZ")));
        homeFacing = Direction.from3DDataValue(tag.getByte("HomeFacing"));
        entityData.set(TYPE, GolemType.of(tag.getByte("GolemType")).ordinal());
        entityData.set(ADVANCED, tag.getBoolean("Advanced"));
        entityData.set(CORE, (int) tag.getByte("Core"));
        entityData.set(DECORATION, tag.getString("Decoration"));
        entityData.set(TOGGLES, tag.getByte("Toggles"));
        carried = tag.contains("ItemCarried", Tag.TAG_COMPOUND)
                ? ItemStack.parseOptional(registryAccess(), tag.getCompound("ItemCarried"))
                : ItemStack.EMPTY;
        fluidCarried = core() == GolemParts.LIQUID && tag.contains("FluidCarried", Tag.TAG_COMPOUND)
                ? net.neoforged.neoforge.fluids.FluidStack.parseOptional(registryAccess(), tag.getCompound("FluidCarried"))
                : net.neoforged.neoforge.fluids.FluidStack.EMPTY;
        essentia = core() == GolemParts.ESSENTIA && tag.contains("Essentia")
                ? me.moonscenty.thaumicrekindled.registry.ModAspects.byId(tag.getString("Essentia")) : null;
        essentiaAmount = essentia != null ? tag.getInt("EssentiaAmount") : 0;
        updateCarried();
        owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;
        markers = new ArrayList<>(GolemMarker.LIST_CODEC
                .parse(registryAccess().createSerializationContext(NbtOps.INSTANCE), tag.get("Markers"))
                .result().orElse(List.of()));
        int[] saved = tag.getIntArray("Upgrades");
        int[] slots = new int[golemType().upgrades + (advanced() ? 1 : 0)];
        for (int slot = 0; slot < slots.length; slot++) {
            slots[slot] = slot < saved.length ? saved[slot] : GolemParts.NO_UPGRADE;
        }
        upgrades = slots;
        syncUpgrades();
        setupGolem();
        setupInventory();
        Optional<List<GolemInventory.Entry>> stored = GolemInventory.CODEC
                .parse(registryAccess().createSerializationContext(NbtOps.INSTANCE), tag.get("Inventory")).result();
        stored.ifPresent(inventory::load);
        int[] savedColours = tag.getIntArray("Colours");
        int[] grown = new int[inventory.getContainerSize()];
        for (int slot = 0; slot < grown.length; slot++) {
            grown[slot] = slot < savedColours.length ? savedColours[slot] : GolemMarker.ANY;
        }
        colours = grown;
        syncColours();
    }

    public Vec3 homeCentre() {
        BlockPos home = home();
        return new Vec3(home.getX() + 0.5, home.getY() + 0.5, home.getZ() + 0.5);
    }
}
