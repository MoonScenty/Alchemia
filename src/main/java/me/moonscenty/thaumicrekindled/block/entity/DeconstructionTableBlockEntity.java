package me.moonscenty.thaumicrekindled.block.entity;

import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.menu.DeconstructionTableMenu;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

// original TileDeconstructionTable: breaks things down until a primal is left to be read
public class DeconstructionTableBlockEntity extends SyncedBlockEntity implements WorldlyContainer,
        net.minecraft.world.MenuProvider {
    public static final int BREAK_TIME = 40;
    // original: the odds out of 80 grow with the primal weight of the thing
    private static final int ODDS = 80;
    private static final int[] SLOTS = {0};
    private static final int[] NONE = {};

    private ItemStack contents = ItemStack.EMPTY;
    @Nullable
    private Holder<Aspect> aspect;
    private int breakTime;

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return breakTime;
        }

        @Override
        public void set(int index, int value) {
            breakTime = value;
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public DeconstructionTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DECONSTRUCTION_TABLE.get(), pos, state);
    }

    @Nullable
    public Holder<Aspect> aspect() {
        return aspect;
    }

    public ItemStack shown() {
        return contents;
    }

    // hands the read primal over; the menu gives the point
    @Nullable
    public Holder<Aspect> take() {
        Holder<Aspect> read = aspect;
        if (read != null) {
            aspect = null;
            changed();
        }
        return read;
    }

    public static boolean breaksDown(ItemStack stack) {
        return !stack.isEmpty() && !Aspects.of(stack).isEmpty();
    }

    private boolean canBreak() {
        return aspect == null && breaksDown(contents);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, DeconstructionTableBlockEntity table) {
        boolean changed = false;
        if (table.breakTime == 0 && table.canBreak()) {
            table.breakTime = BREAK_TIME;
            changed = true;
        }
        if (table.breakTime > 0 && table.canBreak()) {
            table.breakTime--;
            if (table.breakTime == 0) {
                table.breakItem(level);
                changed = true;
            }
        } else {
            table.breakTime = 0;
        }
        if (changed) {
            table.changed();
        }
    }

    private void breakItem(Level level) {
        AspectList primals = Aspects.of(contents).toPrimals();
        if (level.random.nextInt(ODDS) < primals.total()) {
            List<Holder<Aspect>> found = primals.sortedByName();
            aspect = found.get(level.random.nextInt(found.size()));
        }
        contents.shrink(1);
    }

    public ContainerData data() {
        return data;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        contents = tag.contains("item") ? ItemStack.parseOptional(registries, tag.getCompound("item")) : ItemStack.EMPTY;
        aspect = tag.contains("aspect") ? ModAspects.byId(tag.getString("aspect")) : null;
        breakTime = tag.getInt("break_time");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!contents.isEmpty()) {
            tag.put("item", contents.save(registries));
        }
        if (aspect != null) {
            tag.putString("aspect", aspect.value().id().toString());
        }
        tag.putInt("break_time", breakTime);
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return contents.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return contents;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack taken = contents.split(amount);
        if (!taken.isEmpty()) {
            changed();
        }
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack taken = contents;
        contents = ItemStack.EMPTY;
        return taken;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        contents = stack;
        stack.limitSize(getMaxStackSize(stack));
        changed();
    }

    @Override
    public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getCenter()) <= 64.0;
    }

    @Override
    public void clearContent() {
        contents = ItemStack.EMPTY;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return breaksDown(stack);
    }

    // original: reachable from every side but the top
    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.UP ? NONE : SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return side != Direction.UP && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return true;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.thaumicrekindled.deconstruction_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new DeconstructionTableMenu(id, inventory, this, data, worldPosition);
    }
}
