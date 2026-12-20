package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.item.ResearchNoteItem;
import me.moonscenty.thaumicrekindled.research.ResearchNote;
import me.moonscenty.thaumicrekindled.block.ResearchTableBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.CrystalBlock;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ResearchTableBlockEntity extends SyncedBlockEntity implements Container, MenuProvider {
    public static final int SLOT_TOOLS = 0;
    public static final int SLOT_NOTES = 1;

    // original's values: how often the room is looked over, and how far
    private static final int LOOKS_EVERY = 600;
    private static final int REACH = 8;

    private final NonNullList<ItemStack> contents = NonNullList.withSize(2, ItemStack.EMPTY);
    // original bonusAspects: one free point of each, given by the room the table stands in
    private final Set<Aspect> bonus = new LinkedHashSet<>();
    private int nextLook;

    public ResearchTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RESEARCH_TABLE.get(), pos, state);
    }

    public boolean hasBonus(Holder<Aspect> aspect) {
        return bonus.contains(aspect.value());
    }

    public void useBonus(Holder<Aspect> aspect) {
        if (bonus.remove(aspect.value())) {
            changed();
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ResearchTableBlockEntity table) {
        if (table.nextLook++ > LOOKS_EVERY) {
            table.nextLook = 0;
            table.lookAround(level);
            table.changed();
        }
    }

    // original recalculateBonus: at most one new point a look, and never two of a kind
    private void lookAround(Level level) {
        RandomSource random = level.random;
        BlockPos above = worldPosition.above();
        if (!level.isDay() && level.getMaxLocalRawBrightness(above) < 4 && !level.canSeeSky(above)
                && random.nextInt(20) == 0) {
            bonus.add(ModAspects.ENTROPY.value());
        }
        // original getActualHeight: 256, or 128 where there is no sky (Nether, End), counted from y 0
        int height = level.dimensionType().hasSkyLight() ? 256 : 128;
        for (float share : new float[] {0.5F, 0.66F, 0.75F}) {
            if (worldPosition.getY() > height * share && random.nextInt(20) == 0) {
                bonus.add(ModAspects.AIR.value());
            }
        }
        for (BlockPos at : BlockPos.betweenClosed(worldPosition.offset(-REACH, -REACH, -REACH),
                worldPosition.offset(REACH, REACH, REACH))) {
            if (level.isOutsideBuildHeight(at)) {
                continue;
            }
            BlockState found = level.getBlockState(at);
            Holder<Aspect> kind = null;
            int odds = 0;
            if (found.getBlock() instanceof CrystalBlock crystal && crystal.getType() != null) {
                kind = crystal.getType().aspect();
                odds = 10;
            } else if (found.getBlock() instanceof me.moonscenty.thaumicrekindled.block.InfusedStoneBlock stone) {
                kind = stone.getType().aspect();
                odds = 20;
            } else if (found.is(BlockTags.FIRE) || found.getFluidState().is(FluidTags.LAVA)) {
                kind = ModAspects.FIRE;
                odds = 20;
            } else if (GROUND.contains(found.getBlock())) {
                kind = ModAspects.EARTH;
                odds = 20;
            } else if (found.is(Blocks.WATER)) {
                kind = ModAspects.WATER;
                odds = 15;
            } else if (circuitry(found)) {
                kind = ModAspects.ORDER;
                odds = 20;
            }
            if (kind != null && !hasBonus(kind) && random.nextInt(odds) == 0) {
                bonus.add(kind.value());
                return;
            }
            if (found.is(Blocks.BOOKSHELF) && random.nextInt(300) == 0
                    || found.is(ModBlocks.BRAIN_JAR.get()) && random.nextInt(200) == 0) {
                List<Aspect> all = ModAspects.REGISTRY.stream().toList();
                bonus.add(all.get(random.nextInt(all.size())));
                return;
            }
        }
    }

    // what the original counted as earth, and as circuits and pistons
    private static final Set<Block> GROUND = Set.of(Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.FARMLAND,
            Blocks.ROOTED_DIRT);
    private static final Set<Block> CIRCUITS = Set.of(Blocks.TORCH, Blocks.WALL_TORCH, Blocks.REDSTONE_TORCH,
            Blocks.REDSTONE_WALL_TORCH, Blocks.SOUL_TORCH, Blocks.SOUL_WALL_TORCH, Blocks.REDSTONE_WIRE,
            Blocks.REPEATER, Blocks.COMPARATOR, Blocks.LEVER, Blocks.TRIPWIRE, Blocks.TRIPWIRE_HOOK, Blocks.LADDER,
            Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.PISTON_HEAD, Blocks.MOVING_PISTON);

    private static boolean circuitry(BlockState state) {
        return CIRCUITS.contains(state.getBlock()) || state.is(BlockTags.BUTTONS) || state.is(BlockTags.RAILS)
                || state.is(BlockTags.FLOWER_POTS);
    }

    public ItemStack get(int slot) {
        return contents.get(slot);
    }

    public ItemStack put(int slot, ItemStack stack) {
        ItemStack previous = contents.get(slot);
        contents.set(slot, stack);
        setChanged();
        showWhatIsOnTheDesk();
        return previous;
    }

    public boolean accepts(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_TOOLS -> stack.is(ModItems.SCRIBING_TOOLS.get());
            // original isItemValidForSlot: a finished note cannot be fed in
            case SLOT_NOTES -> stack.is(ModItems.RESEARCH_NOTES.get())
                    && !(ResearchNoteItem.noteOn(stack) instanceof ResearchNote note && note.complete());
            default -> false;
        };
    }

    public boolean useInk() {
        ItemStack tools = contents.get(SLOT_TOOLS);
        // used to the last point, and a dry set stays in its slot to be refilled [ResearchManager.consumeInkFromTable]
        if (tools.isEmpty() || tools.getDamageValue() >= tools.getMaxDamage()) {
            return false;
        }
        tools.setDamageValue(tools.getDamageValue() + 1);
        setChanged();
        showWhatIsOnTheDesk();
        return true;
    }

    private void showWhatIsOnTheDesk() {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState updated = getBlockState()
                .setValue(ResearchTableBlock.HAS_TOOLS, !contents.get(SLOT_TOOLS).isEmpty())
                .setValue(ResearchTableBlock.HAS_NOTES, !contents.get(SLOT_NOTES).isEmpty());
        if (updated != getBlockState()) {
            level.setBlock(worldPosition, updated, Block.UPDATE_ALL);
        }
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
        if (!taken.isEmpty()) {
            setChanged();
            showWhatIsOnTheDesk();
        }
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return put(slot, ItemStack.EMPTY);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        put(slot, stack);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return accepts(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        contents.clear();
        setChanged();
        showWhatIsOnTheDesk();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.thaumicrekindled.research_table");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new me.moonscenty.thaumicrekindled.menu.ResearchTableMenu(id, inventory, this,
                ContainerLevelAccess.create(level, worldPosition), worldPosition);
    }

    public NonNullList<ItemStack> contents() {
        return contents;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        contents.clear();
        ContainerHelper.loadAllItems(tag, contents, registries);
        nextLook = tag.getInt("next_look");
        bonus.clear();
        for (net.minecraft.nbt.Tag id : tag.getList("bonus", net.minecraft.nbt.Tag.TAG_STRING)) {
            Holder<Aspect> aspect = ModAspects.byId(id.getAsString());
            if (aspect != null) {
                bonus.add(aspect.value());
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, contents, registries);
        tag.putInt("next_look", nextLook);
        net.minecraft.nbt.ListTag ids = new net.minecraft.nbt.ListTag();
        bonus.forEach(aspect -> ids.add(net.minecraft.nbt.StringTag.valueOf(aspect.id().toString())));
        tag.put("bonus", ids);
    }

    public static void drop(Level level, BlockPos pos, ResearchTableBlockEntity table) {
        net.minecraft.world.Containers.dropContents(level, pos, table.contents());
    }
}
