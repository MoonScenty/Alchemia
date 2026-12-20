package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.block.AlchemicalFurnaceBlock;
import me.moonscenty.thaumicrekindled.block.BellowsBlock;
import java.util.ArrayList;
import java.util.List;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.menu.AlchemicalFurnaceMenu;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AlchemicalFurnaceBlockEntity extends SyncedBlockEntity implements WorldlyContainer, MenuProvider, EssentiaHolder {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;

    public static final int READING_BURNING = 0;
    public static final int READING_BURNS_FOR = 1;
    public static final int READING_COOKED = 2;
    public static final int READING_COOKS_FOR = 3;
    public static final int READING_HELD = 4;
    public static final int READINGS = 5;

    public static final int CAPACITY = 50;
    private static final int PER_ASPECT = 10;
    private static final float BELLOWS_HURRY = 0.125F;
    // original TileAlchemyFurnace: pours every 40 ticks, 20 on alumentum, into up to five alembics
    private static final int POURS_EVERY = 40;
    private static final int POURS_HURRIED = 20;
    private static final int ALEMBICS = 5;

    private final NonNullList<ItemStack> contents = NonNullList.withSize(2, ItemStack.EMPTY);
    private AspectList held = AspectList.EMPTY;
    private int burning;
    private int burnsFor;
    private int cooked;
    private int cooksFor;
    private int counter;
    private boolean hurried;

    // dissolved aspects do not fit in ContainerData; the screen reads the synced block entity
    private final ContainerData readings = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case READING_BURNING -> burning;
                case READING_BURNS_FOR -> burnsFor;
                case READING_COOKED -> cooked;
                case READING_COOKS_FOR -> cooksFor;
                case READING_HELD -> held.total();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return READINGS;
        }
    };

    public ContainerData readings() {
        return readings;
    }

    public AlchemicalFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALCHEMICAL_FURNACE.get(), pos, state);
    }

    @Override
    public AspectList held() {
        return held;
    }

    @Override
    public boolean release(Holder<Aspect> aspect) {
        if (held.get(aspect) <= 0) {
            return false;
        }
        held = held.reduce(aspect, 1);
        changed();
        return true;
    }

    public boolean lit() {
        return burning > 0;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AlchemicalFurnaceBlockEntity smelter) {
        boolean wasLit = smelter.burning > 0;
        boolean wasFilled = !smelter.held.isEmpty();
        AspectList was = smelter.held;
        if (smelter.burning > 0) {
            smelter.burning--;
        }

        smelter.pour(level, pos);
        smelter.burn(level);
        smelter.cook();

        if (wasLit != smelter.burning > 0 || wasFilled != !smelter.held.isEmpty()) {
            level.setBlock(pos, state.setValue(AlchemicalFurnaceBlock.LIT, smelter.burning > 0)
                    .setValue(AlchemicalFurnaceBlock.FILLED, !smelter.held.isEmpty()), Block.UPDATE_ALL);
        }
        if (!was.equals(smelter.held)) {
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        }
        smelter.setChanged();
    }

    // keeps pouring after the fire is out
    private void pour(Level level, BlockPos pos) {
        counter = (counter + 1) % POURS_EVERY;
        if (counter % (hurried ? POURS_HURRIED : POURS_EVERY) != 0 || held.isEmpty()) {
            return;
        }
        // original: every alembic already holding an aspect gets one more, then the first empty one gets one
        List<Holder<Aspect>> given = new ArrayList<>();
        for (int up = 1; up <= ALEMBICS; up++) {
            if (!(level.getBlockEntity(pos.above(up)) instanceof AlembicBlockEntity alembic)) {
                break;
            }
            Holder<Aspect> kind = alembic.holding().orElse(null);
            if (kind != null && alembic.amount() < AlembicBlockEntity.CAPACITY && held.get(kind) > 0
                    && alembic.accept(kind)) {
                held = held.reduce(kind, 1);
                given.add(kind);
            }
        }
        for (int up = 1; up <= ALEMBICS; up++) {
            if (!(level.getBlockEntity(pos.above(up)) instanceof AlembicBlockEntity alembic)) {
                break;
            }
            if (!alembic.isEmpty()) {
                continue;
            }
            Holder<Aspect> kind = alembic.filter().isEmpty() ? anyBut(level, given)
                    : held.get(alembic.filter().get()) > 0 ? alembic.filter().get() : null;
            if (kind != null && alembic.accept(kind)) {
                held = held.reduce(kind, 1);
                break;
            }
        }
    }

    private Holder<Aspect> anyBut(Level level, List<Holder<Aspect>> given) {
        List<Holder<Aspect>> left = new ArrayList<>(held.sortedByName());
        left.removeIf(aspect -> given.stream().anyMatch(other -> other.value() == aspect.value()));
        return left.isEmpty() ? null : left.get(level.random.nextInt(left.size()));
    }

    private void burn(Level level) {
        if (burning > 0 || !canCook()) {
            return;
        }
        ItemStack fuel = contents.get(SLOT_FUEL);
        int lasts = fuel.isEmpty() ? 0 : fuel.getBurnTime(RecipeType.SMELTING);
        if (lasts <= 0) {
            return;
        }
        hurried = fuel.is(ModItems.ALUMENTUM.get());
        burning = lasts;
        burnsFor = lasts;
        ItemStack left = fuel.getItem().hasCraftingRemainingItem()
                ? new ItemStack(fuel.getItem().getCraftingRemainingItem())
                : ItemStack.EMPTY;
        fuel.shrink(1);
        if (fuel.isEmpty()) {
            contents.set(SLOT_FUEL, left);
        }
    }

    private void cook() {
        if (burning <= 0 || !canCook()) {
            cooked = 0;
            return;
        }
        ItemStack input = contents.get(SLOT_INPUT);
        AspectList made = Aspects.of(input);
        cooksFor = Math.max(1, (int) (made.total() * PER_ASPECT * (1.0F - BELLOWS_HURRY * bellows())));
        if (++cooked < cooksFor) {
            return;
        }
        cooked = 0;
        held = held.add(made);
        input.shrink(1);
    }

    private int bellows() {
        return level == null ? 0 : BellowsBlock.blowingOn(level, worldPosition, Direction.values());
    }

    private boolean canCook() {
        ItemStack input = contents.get(SLOT_INPUT);
        if (input.isEmpty()) {
            return false;
        }
        AspectList made = Aspects.of(input);
        return !made.isEmpty() && made.total() <= CAPACITY - held.total();
    }

    public void spill() {
        held = AspectList.EMPTY;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new AlchemicalFurnaceMenu(id, inventory, this, readings,
                ContainerLevelAccess.create(level, worldPosition), worldPosition);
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
        return ContainerHelper.removeItem(contents, slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(contents, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        contents.set(slot, stack);
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_FUEL
                ? stack.getBurnTime(RecipeType.SMELTING) > 0
                : !Aspects.of(stack).isEmpty();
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
    public int[] getSlotsForFace(Direction side) {
        // sides take what is smelted, the bottom takes fuel, the top takes nothing
        return switch (side) {
            case UP -> new int[0];
            case DOWN -> new int[] {SLOT_FUEL};
            default -> new int[] {SLOT_INPUT};
        };
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        // original: only an emptied bucket comes back out of the fuel slot below
        return side != Direction.DOWN || slot != SLOT_FUEL || stack.is(Items.BUCKET);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        contents.clear();
        ContainerHelper.loadAllItems(tag, contents, registries);
        burning = tag.getInt("burning");
        burnsFor = tag.getInt("burnsFor");
        cooked = tag.getInt("cooked");
        hurried = tag.getBoolean("hurried");
        held = AspectList.read(tag, "held", registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, contents, registries);
        tag.putInt("burning", burning);
        tag.putInt("burnsFor", burnsFor);
        tag.putInt("cooked", cooked);
        tag.putBoolean("hurried", hurried);
        AspectList.write(tag, "held", held, registries);
    }
}
