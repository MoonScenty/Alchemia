package me.moonscenty.thaumicrekindled.block.entity;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.authlib.GameProfile;

import me.moonscenty.thaumicrekindled.block.ArcaneBoreBaseBlock;
import me.moonscenty.thaumicrekindled.block.ArcaneBoreBlock;
import me.moonscenty.thaumicrekindled.item.Clusters;
import me.moonscenty.thaumicrekindled.menu.ArcaneBoreMenu;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrade;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrades;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class ArcaneBoreBlockEntity extends SyncedBlockEntity implements Container, MenuProvider {
    public static final int SLOT_FOCUS = 0;
    public static final int SLOT_PICK = 1;
    public static final int RADIUS = 2;
    private static final int A_POINT_DIGS = 20;
    // hundredths of entropy asked of the vis net each tick
    private static final int DRAWS = 100;
    private static final int REACHES = 64;
    // digging with no entropy at hand is this many times slower
    private static final int SLOW = 4;
    public static final int DUG = 99;
    private static final int RUMBLES_EVERY = 24;
    private static final GameProfile BORE = new GameProfile(java.util.UUID.fromString(
            "6b0f6a16-5b6b-4d0e-8a10-6f3a6e0b0b0e"), "[Thaumic Bore]");

    private final NonNullList<ItemStack> contents = NonNullList.withSize(2, ItemStack.EMPTY);

    private int area;
    private int speed;
    private static final float CLUSTERS = 0.2F;
    private static final float CLUSTERS_PER_FORTUNE = 0.075F;
    private int fortune;

    private int spiral;
    private float radius;
    private float radiusStep;
    private BlockPos lastColumn = BlockPos.ZERO;
    private int count;
    private boolean toDig;
    @Nullable
    private BlockPos dig;

    private float speedy;
    private long repairCounter;
    private AspectList repairCost = AspectList.EMPTY;
    private AspectList repairVis = AspectList.EMPTY;

    private int sinceDug = 100;
    private float spin;
    @Nullable
    private BlockPos lastDug;
    private long nextRumble;

    public ArcaneBoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANE_BORE.get(), pos, state);
    }

    private Direction facing() {
        return getBlockState().getValue(ArcaneBoreBlock.FACING);
    }

    private Direction baseSide() {
        return level != null && level.getBlockState(worldPosition.above()).is(ModBlocks.ARCANE_BORE_BASE.get())
                ? Direction.UP : Direction.DOWN;
    }

    @Nullable
    private ArcaneBoreBaseBlockEntity base() {
        return level != null && level.getBlockEntity(worldPosition.relative(baseSide()))
                instanceof ArcaneBoreBaseBlockEntity base ? base : null;
    }

    private boolean powered(Level level) {
        return level.hasNeighborSignal(worldPosition) || level.hasNeighborSignal(worldPosition.relative(baseSide()));
    }

    public boolean ready() {
        ItemStack pick = contents.get(SLOT_PICK);
        return isFocus(contents.get(SLOT_FOCUS)) && isPick(pick) && pick.isDamageableItem()
                && pick.getDamageValue() + 1 < pick.getMaxDamage();
    }

    public static boolean isFocus(ItemStack stack) {
        return stack.is(ModItems.FOCI.get("excavation").get());
    }

    public static boolean isPick(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES);
    }

    boolean wantsEssentia() {
        return speedy < A_POINT_DIGS;
    }

    void fuel() {
        speedy += A_POINT_DIGS;
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ArcaneBoreBlockEntity bore) {
        ArcaneBoreBaseBlockEntity base = bore.base();
        // original: entropy from the vis net first, a point of essentia from the base if that falls short
        if (bore.wantsEssentia()) {
            bore.speedy += me.moonscenty.thaumicrekindled.aura.visnet.VisNet.drainVis(level, pos, ModAspects.ENTROPY, DRAWS)
                    / 5.0F;
            if (base != null && bore.wantsEssentia()) {
                base.drawFromBeside(bore);
            }
        }
        bore.repair(level, pos);
        if (bore.powered(level) && bore.ready() && level instanceof ServerLevel served) {
            bore.dig(served, base);
        }
    }

    // TC4 bore doRepair: the price is gathered from the vis net a little at a time
    private void repair(Level level, BlockPos pos) {
        ItemStack pick = contents.get(SLOT_PICK);
        if (pick.isEmpty()) {
            return;
        }
        if (repairCounter++ % me.moonscenty.thaumicrekindled.enchantment.Repair.EVERY == 0 && pick.isDamaged()) {
            int points = me.moonscenty.thaumicrekindled.enchantment.Repair.level(level, pick);
            if (points > 0) {
                AspectList cost = me.moonscenty.thaumicrekindled.enchantment.Repair.cost(pick, points);
                for (Holder<Aspect> aspect : cost.sortedByName()) {
                    repairCost = repairCost.withAmount(aspect, Math.max(repairCost.get(aspect), cost.get(aspect)));
                }
                boolean paid = !repairCost.isEmpty();
                for (Holder<Aspect> aspect : repairCost.sortedByName()) {
                    paid &= repairVis.get(aspect) >= repairCost.get(aspect);
                }
                if (paid) {
                    for (Holder<Aspect> aspect : repairCost.sortedByName()) {
                        repairVis = repairVis.reduce(aspect, repairCost.get(aspect));
                    }
                    pick.setDamageValue(Math.max(0, pick.getDamageValue() - points));
                    setChanged();
                }
            }
        }
        if (!repairCost.isEmpty() && repairCounter % 5 == 0) {
            for (Holder<Aspect> aspect : repairCost.sortedByName()) {
                if (repairVis.get(aspect) < repairCost.get(aspect)) {
                    repairVis = repairVis.add(aspect, me.moonscenty.thaumicrekindled.aura.visnet.VisNet.drainVis(level, pos,
                            aspect, repairCost.get(aspect)));
                }
            }
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ArcaneBoreBlockEntity bore) {
        bore.sinceDug++;
        if (bore.sinceDug < 40) {
            bore.spin += 10.0F;
        } else if (bore.spin % 90.0F != 0.0F) {
            bore.spin += Math.min(10.0F, 90.0F - bore.spin % 90.0F);
        }
        if (bore.working() && level.getGameTime() >= bore.nextRumble) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, ModSounds.RUMBLE.get(),
                    SoundSource.BLOCKS, 0.25F, 0.9F + level.random.nextFloat() * 0.2F, false);
            bore.nextRumble = level.getGameTime() + RUMBLES_EVERY + level.random.nextInt(3);
        }
        // original: a bit flies back from where the beam bites, every tick it works
        BlockPos at = bore.dig;
        if (bore.working() && at != null && !level.getBlockState(at).isAir()) {
            me.moonscenty.thaumicrekindled.client.BoreEffects.bit(level, at, pos.relative(bore.facing()),
                    level.getBlockState(at));
        }
    }

    private void dig(ServerLevel level, @Nullable ArcaneBoreBaseBlockEntity base) {
        if (--count > 0) {
            return;
        }
        boolean did = false;
        if (toDig && dig != null) {
            toDig = false;
            did = take(level, dig, base);
        }
        nextBlock(level);
        if (did) {
            if (speedy > 0) {
                speedy--;
            }
        }
    }

    private boolean take(ServerLevel level, BlockPos at, @Nullable ArcaneBoreBaseBlockEntity base) {
        BlockState state = level.getBlockState(at);
        if (state.isAir() || state.getDestroySpeed(level, at) < 0) {
            return false;
        }
        FakePlayer digger = FakePlayerFactory.get(level, BORE);
        if (NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, at, state, digger)).isCanceled()) {
            return false;
        }
        ItemStack tool = tool(level);
        boolean whole = EnchantmentHelper.getItemEnchantmentLevel(enchantment(level, Enchantments.SILK_TOUCH), tool) > 0;
        List<ItemStack> drops = new ArrayList<>(Block.getDrops(state, level, at, level.getBlockEntity(at), digger,
                tool));
        state.spawnAfterBreak(level, at, tool, false);
        me.moonscenty.thaumicrekindled.network.BoreDug.send(level, worldPosition.relative(facing()), at, Block.getId(state));
        level.removeBlock(at, false);
        for (ItemEntity loose : level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(1.0))) {
            drops.add(loose.getItem().copy());
            loose.discard();
        }
        // original: fortune is lost under silk touch, and only fortune betters the odds
        float clusters = CLUSTERS + (whole ? 0 : fortune) * CLUSTERS_PER_FORTUNE;
        for (ItemStack drop : drops) {
            ItemStack out = !whole && clusters() ? Clusters.maybe(drop, clusters, level.random) : drop;
            eject(level, out, base);
        }
        level.blockEvent(worldPosition, getBlockState().getBlock(), DUG, 0);
        contents.get(SLOT_PICK).hurtAndBreak(1, level, null, item -> {
        });
        lightTunnel(level, base);
        setChanged();
        return true;
    }

    private ItemStack tool(ServerLevel level) {
        ItemStack tool = contents.get(SLOT_PICK).copy();
        ItemStack focus = contents.get(SLOT_FOCUS);
        Holder<Enchantment> luck = enchantment(level, Enchantments.FORTUNE);
        int treasure = FocusUpgrades.level(focus, FocusUpgrade.TREASURE);
        if (treasure > EnchantmentHelper.getItemEnchantmentLevel(luck, tool)) {
            tool.enchant(luck, treasure);
        }
        if (FocusUpgrades.has(focus, FocusUpgrade.SILK_TOUCH)) {
            tool.enchant(enchantment(level, Enchantments.SILK_TOUCH), 1);
        }
        return tool;
    }

    private static Holder<Enchantment> enchantment(Level level, ResourceKey<Enchantment> key) {
        return level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
    }

    private void eject(ServerLevel level, ItemStack stack, @Nullable ArcaneBoreBaseBlockEntity base) {
        if (stack.isEmpty()) {
            return;
        }
        if (base == null) {
            Block.popResource(level, worldPosition, stack);
            return;
        }
        Direction nozzle = base.getBlockState().getValue(ArcaneBoreBaseBlock.FACING);
        BlockPos at = base.getBlockPos();
        IItemHandler container = level.getCapability(Capabilities.ItemHandler.BLOCK, at.relative(nozzle),
                nozzle.getOpposite());
        ItemStack left = container == null ? stack : ItemHandlerHelper.insertItemStacked(container, stack, false);
        if (!left.isEmpty()) {
            ItemEntity out = new ItemEntity(level, at.getX() + 0.5 + nozzle.getStepX() * 0.66, at.getY() + 0.4,
                    at.getZ() + 0.5 + nozzle.getStepZ() * 0.66, left);
            out.setDeltaMovement(0.075 * nozzle.getStepX(), 0.025, 0.075 * nozzle.getStepZ());
            level.addFreshEntity(out);
        }
    }

    private void lightTunnel(ServerLevel level, @Nullable ArcaneBoreBaseBlockEntity base) {
        if (base == null) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(base.getBlockPos().relative(side)).is(ModBlocks.ARCANE_LAMP.get())) {
                continue;
            }
            Direction f = facing();
            int d = level.random.nextInt(32) * 2;
            int quarter = (d / 2) % 4;
            int across = quarter == 0 ? 3 : quarter == 2 ? -3 : 0;
            BlockPos spot = worldPosition.relative(f, 1 + d);
            spot = f.getStepX() != 0 ? spot.offset(0, 0, across) : spot.offset(across, 0, 0);
            if (quarter == 3 && f.getAxis().isHorizontal()) {
                spot = spot.below(2);
            }
            if (level.isEmptyBlock(spot) && !level.getBlockState(spot).is(ModBlocks.LAMP_LIGHT.get())
                    && level.getMaxLocalRawBrightness(spot) < 15) {
                level.setBlock(spot, ModBlocks.LAMP_LIGHT.get().defaultBlockState(), Block.UPDATE_ALL);
            }
            return;
        }
    }

    // original findNextBlockToDig: two degrees a step, the radius swinging in and out across each turn
    private void nextBlock(ServerLevel level) {
        int widest = RADIUS + area;
        if (radiusStep == 0.0F) {
            radiusStep = widest / 360.0F;
        }
        Direction f = facing();
        BlockPos column = lastColumn;
        while (column.equals(lastColumn)) {
            spiral += 2;
            if (spiral >= 360) {
                spiral -= 360;
            }
            radius += radiusStep;
            if (radius > widest || radius < -widest) {
                radiusStep = -radiusStep;
            }
            Vec3 out = turned(new Vec3(0.0, radius, 0.0), spiral * Mth.DEG_TO_RAD, f);
            column = BlockPos.containing(worldPosition.getX() + f.getStepX() + 0.5 + out.x,
                    worldPosition.getY() + f.getStepY() + 0.5 + out.y,
                    worldPosition.getZ() + f.getStepZ() + 0.5 + out.z);
        }
        lastColumn = column;
        BlockPos at = column.relative(f);
        for (int depth = 0; depth < REACHES; depth++) {
            at = at.relative(f);
            BlockState state = level.getBlockState(at);
            float hardness = state.getDestroySpeed(level, at);
            if (hardness < 0) {
                break;
            }
            if (!state.isAir() && !state.getCollisionShape(level, at).isEmpty()) {
                dig = at;
                count = delay(hardness);
                toDig = true;
                // anything between the bore and its target is dug first
                Vec3 front = Vec3.atCenterOf(worldPosition.relative(f));
                BlockHitResult hit = level.clip(new ClipContext(front, Vec3.atCenterOf(at), ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
                if (hit.getType() == HitResult.Type.BLOCK) {
                    BlockState inWay = level.getBlockState(hit.getBlockPos());
                    float inWayHardness = inWay.getDestroySpeed(level, hit.getBlockPos());
                    if (inWayHardness > -1 && !inWay.getCollisionShape(level, hit.getBlockPos()).isEmpty()) {
                        count = delay(inWayHardness);
                        dig = hit.getBlockPos();
                    }
                }
                setChanged();
                if (level.getBlockState(worldPosition).is(getBlockState().getBlock())) {
                    level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
                }
                return;
            }
        }
    }

    // original's formula
    private int delay(float hardness) {
        int ticks = Math.max(10 - speed, (int) (hardness * 2.0F) - speed * 2);
        return speedy < 1 ? ticks * SLOW : ticks;
    }

    private static Vec3 turned(Vec3 v, float angle, Direction f) {
        float c = Mth.cos(angle);
        float s = Mth.sin(angle);
        v = new Vec3(v.x * c + v.y * s, v.y * c - v.x * s, v.z);
        float yaw = Mth.HALF_PI * f.getStepX();
        c = Mth.cos(yaw);
        s = Mth.sin(yaw);
        v = new Vec3(v.x * c + v.z * s, v.y, v.z * c - v.x * s);
        float pitch = Mth.HALF_PI * f.getStepY();
        c = Mth.cos(pitch);
        s = Mth.sin(pitch);
        return new Vec3(v.x, v.y * c + v.z * s, v.z * c - v.y * s);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == DUG) {
            sinceDug = 0;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    @Nullable
    public BlockPos target() {
        return dig;
    }

    public boolean working() {
        return sinceDug < 40;
    }

    public float spin(float partial) {
        return spin + (working() ? 10.0F * partial : 0.0F);
    }

    public boolean hasFocus() {
        return isFocus(contents.get(SLOT_FOCUS));
    }

    public int width() {
        return 1 + (RADIUS + area) * 2;
    }

    public int speedBonus() {
        return speed;
    }

    public int fortune() {
        return fortune;
    }

    public boolean clusters() {
        return contents.get(SLOT_PICK).getItem() instanceof me.moonscenty.thaumicrekindled.item.tool.ElementalPickaxeItem
                || FocusUpgrades.has(contents.get(SLOT_FOCUS), FocusUpgrade.DOWSING);
    }

    public boolean silk() {
        return level != null && (FocusUpgrades.has(contents.get(SLOT_FOCUS), FocusUpgrade.SILK_TOUCH)
                || EnchantmentHelper.getItemEnchantmentLevel(enchantment(level, Enchantments.SILK_TOUCH),
                        contents.get(SLOT_PICK)) > 0);
    }

    private void reckon() {
        ItemStack focus = contents.get(SLOT_FOCUS);
        ItemStack pick = contents.get(SLOT_PICK);
        area = 0;
        speed = 0;
        fortune = 0;
        if (isFocus(focus)) {
            area = FocusUpgrades.level(focus, FocusUpgrade.ENLARGE);
            speed = FocusUpgrades.level(focus, FocusUpgrade.POTENCY);
            fortune = FocusUpgrades.level(focus, FocusUpgrade.TREASURE);
        }
        if (isPick(pick) && level != null) {
            fortune = Math.max(fortune,
                    EnchantmentHelper.getItemEnchantmentLevel(enchantment(level, Enchantments.FORTUNE), pick));
            speed += EnchantmentHelper.getItemEnchantmentLevel(enchantment(level, Enchantments.EFFICIENCY), pick);
        }
    }

    public void aim(Direction toward) {
        if (level == null) {
            return;
        }
        level.setBlock(worldPosition, getBlockState().setValue(ArcaneBoreBlock.FACING, toward), Block.UPDATE_ALL);
        lastColumn = BlockPos.ZERO;
        toDig = false;
        radiusStep = 0.0F;
        dig = null;
        setChanged();
    }

    public NonNullList<ItemStack> contents() {
        return contents;
    }

    @Override
    public int getContainerSize() {
        return contents.size();
    }

    @Override
    public boolean isEmpty() {
        return contents.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return contents.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack taken = ContainerHelper.removeItem(contents, slot, amount);
        changed();
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(contents, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        contents.set(slot, stack);
        changed();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_FOCUS ? isFocus(stack) : isPick(stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        contents.clear();
    }

    @Override
    protected void changed() {
        reckon();
        super.changed();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.thaumicrekindled.arcane_bore");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new ArcaneBoreMenu(id, inventory, this);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        contents.clear();
        ContainerHelper.loadAllItems(tag, contents, registries);
        speedy = tag.getShort("SpeedyTime");
        dig = tag.contains("dig") ? BlockPos.of(tag.getLong("dig")) : null;
        if (level != null && level.isClientSide && dig != null && !dig.equals(lastDug)) {
            lastDug = dig;
        }
        reckon();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, contents, registries);
        tag.putShort("SpeedyTime", (short) speedy);
        if (dig != null) {
            tag.putLong("dig", dig.asLong());
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        reckon();
    }
}
