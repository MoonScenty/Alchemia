package me.moonscenty.thaumicrekindled.block.entity;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.MnemonicMatrixBlock;
import me.moonscenty.thaumicrekindled.block.ThaumatoriumBlock;
import me.moonscenty.thaumicrekindled.crafting.CrucibleRecipe;
import me.moonscenty.thaumicrekindled.crafting.ModRecipes;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.menu.ThaumatoriumMenu;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

// both halves have one; the upper hands everything to the lower, which does the work
public class ThaumatoriumBlockEntity extends SyncedBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects, EssentiaHolder, EssentiaTransport, WorldlyContainer, MenuProvider {
    private static final int LOOKS_ROUND_EVERY = 40;
    private static final int WORKS_EVERY = 5;
    public static final int VENTS = 0;
    private static final int VENTS_FOR = 7;
    private static final int REMEMBERS = 1;
    private static final int A_MATRIX_ADDS = 2;

    private final NonNullList<ItemStack> catalyst = NonNullList.withSize(1, ItemStack.EMPTY);
    private AspectList essentia = AspectList.EMPTY;
    private final List<ResourceLocation> recipes = new ArrayList<>();
    // original recipePlayer: who chose each recipe, to take the warp of what it makes
    private final java.util.Map<ResourceLocation, java.util.UUID> choosers = new java.util.HashMap<>();
    private int remembers = REMEMBERS;
    @Nullable
    private Holder<Aspect> drawing;
    private boolean heated;
    private int counter;
    private int venting;

    public ThaumatoriumBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THAUMATORIUM.get(), pos, state);
    }

    private boolean isTop() {
        return getBlockState().getBlock() instanceof ThaumatoriumBlock && getBlockState().getValue(ThaumatoriumBlock.TOP);
    }

    @Nullable
    public ThaumatoriumBlockEntity main() {
        if (!isTop()) {
            return this;
        }
        return level != null && level.getBlockEntity(worldPosition.below()) instanceof ThaumatoriumBlockEntity below
                && !below.isTop() ? below : null;
    }

    private Direction front() {
        return getBlockState().getValue(ThaumatoriumBlock.FACING);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ThaumatoriumBlockEntity it) {
        if (it.isTop()) {
            return;
        }
        if (it.counter % LOOKS_ROUND_EVERY == 0) {
            it.heated = heated(level, pos);
            it.countMatrices(level, pos);
        }
        it.counter++;
        if (!it.heated || it.powered(level, pos) || it.counter % WORKS_EVERY != 0 || it.recipes.isEmpty()) {
            return;
        }
        ItemStack catalyst = it.catalyst.get(0);
        RecipeHolder<CrucibleRecipe> recipe = catalyst.isEmpty() ? null : it.current(level);
        if (recipe == null) {
            it.drawing = null;
            return;
        }
        ItemStack made = recipe.value().result().copy();
        IItemHandler container = it.inFront(level, pos);
        if (container != null && !ItemHandlerHelper.insertItemStacked(container, made, true).isEmpty()) {
            return;
        }
        it.drawing = null;
        AspectList wants = recipe.value().aspects();
        for (Holder<Aspect> aspect : wants.sortedByName()) {
            if (it.essentia.get(aspect) < wants.get(aspect)) {
                it.drawing = aspect;
                break;
            }
        }
        if (it.drawing == null) {
            it.complete(level, pos, made, container);
            java.util.UUID chooser = it.choosers.get(recipe.id());
            if (chooser != null) {
                me.moonscenty.thaumicrekindled.player.CraftWarp.made(level.getPlayerByUUID(chooser), made);
            }
        } else {
            it.drawFromBeside(level, pos);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ThaumatoriumBlockEntity it) {
        if (it.venting <= 0) {
            return;
        }
        it.venting--;
        Direction front = it.front();
        var random = level.random;
        // original: a white FXVent out of the front
        me.moonscenty.thaumicrekindled.client.TubeVents.puff(level,
                pos.getX() + 0.5 + jitter(random) + front.getStepX() / 2.0, pos.getY() + 0.5 + jitter(random),
                pos.getZ() + 0.5 + jitter(random) + front.getStepZ() / 2.0,
                front.getStepX() / 4.0 + jitter(random), jitter(random), front.getStepZ() / 4.0 + jitter(random),
                0xFFFFFF);
    }

    private static double jitter(net.minecraft.util.RandomSource random) {
        return 0.1 - random.nextFloat() * 0.2;
    }

    private static boolean heated(Level level, BlockPos pos) {
        BlockPos under = pos.below(2);
        BlockState state = level.getBlockState(under);
        return state.getFluidState().is(FluidTags.LAVA) || state.getBlock() instanceof BaseFireBlock
                || state.getBlock() instanceof me.moonscenty.thaumicrekindled.block.NitorBlock;
    }

    private boolean powered(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.below())
                || level.hasNeighborSignal(pos.above());
    }

    private void countMatrices(Level level, BlockPos pos) {
        int matrices = 0;
        for (int layer = 0; layer < 2; layer++) {
            for (Direction side : Direction.values()) {
                if (side == Direction.DOWN || side == front() || (layer == 0 && side == Direction.UP)) {
                    continue;
                }
                BlockState there = level.getBlockState(pos.above(layer).relative(side));
                if (there.getBlock() instanceof MnemonicMatrixBlock
                        && there.getValue(MnemonicMatrixBlock.FACING) == side.getOpposite()) {
                    matrices++;
                }
            }
        }
        int now = REMEMBERS + A_MATRIX_ADDS * matrices;
        if (now != remembers) {
            remembers = now;
            while (recipes.size() > remembers) {
                choosers.remove(recipes.remove(recipes.size() - 1));
            }
            changed();
        }
    }

    @Nullable
    private RecipeHolder<CrucibleRecipe> current(Level level) {
        for (ResourceLocation id : recipes) {
            Optional<RecipeHolder<CrucibleRecipe>> found = recipe(level, id);
            if (found.isPresent() && found.get().value().catalyst().test(catalyst.get(0))) {
                return found.get();
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static Optional<RecipeHolder<CrucibleRecipe>> recipe(Level level, ResourceLocation id) {
        return level.getRecipeManager().byKey(id)
                .filter(holder -> holder.value().getType() == ModRecipes.CRUCIBLE.get())
                .map(holder -> (RecipeHolder<CrucibleRecipe>) holder);
    }

    @Nullable
    private IItemHandler inFront(Level level, BlockPos pos) {
        return level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(front()), front().getOpposite());
    }

    private void drawFromBeside(Level level, BlockPos pos) {
        for (int layer = 0; layer < 2; layer++) {
            for (Direction side : Direction.values()) {
                if (side == front() || side == Direction.DOWN || (layer == 0 && side == Direction.UP)) {
                    continue;
                }
                // original fill: suction 128 for the aspect the recipe still lacks
                EssentiaTransport other = EssentiaTransport.beside(level, pos.above(layer), side);
                Direction back = side.getOpposite();
                if (other != null && other.essentiaAmount(back) > 0
                        && other.suctionAmount(back) < suctionAmount(null)
                        && suctionAmount(null) >= other.minimumSuction()) {
                    int got = other.takeEssentia(drawing, 1, back);
                    if (got > 0) {
                        accept(drawing);
                        return;
                    }
                }
            }
        }
    }

    private void complete(Level level, BlockPos pos, ItemStack made, @Nullable IItemHandler container) {
        catalyst.get(0).shrink(1);
        essentia = AspectList.EMPTY;
        ItemStack left = container == null ? made : ItemHandlerHelper.insertItemStacked(container, made, false);
        if (!left.isEmpty()) {
            Direction front = front();
            ItemEntity dropped = new ItemEntity(level, pos.getX() + 0.5 + front.getStepX() * 0.66,
                    pos.getY() + 0.33, pos.getZ() + 0.5 + front.getStepZ() * 0.66, left);
            dropped.setDeltaMovement(0.075 * front.getStepX(), 0.025, 0.075 * front.getStepZ());
            level.addFreshEntity(dropped);
            level.blockEvent(pos, getBlockState().getBlock(), VENTS, 0);
        }
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25F,
                2.6F + (level.random.nextFloat() - level.random.nextFloat()) * 0.8F);
        changed();
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id == VENTS) {
            venting = VENTS_FOR;
            return true;
        }
        return super.triggerEvent(id, param);
    }

    public List<ResourceLocation> recipes() {
        ThaumatoriumBlockEntity main = main();
        return main == null ? List.of() : List.copyOf(main.recipes);
    }

    public int remembers() {
        ThaumatoriumBlockEntity main = main();
        return main == null ? REMEMBERS : main.remembers;
    }

    public void toggle(ResourceLocation recipe, @Nullable Player chooser) {
        ThaumatoriumBlockEntity main = main();
        if (main == null) {
            return;
        }
        if (main.recipes.remove(recipe)) {
            main.choosers.remove(recipe);
        } else {
            if (main.recipes.size() >= main.remembers) {
                return;
            }
            main.recipes.add(recipe);
            if (chooser != null) {
                main.choosers.put(recipe, chooser.getUUID());
            }
        }
        main.changed();
    }

    public AspectList essentia() {
        ThaumatoriumBlockEntity main = main();
        return main == null ? AspectList.EMPTY : main.essentia;
    }

    @Override
    public AspectList held() {
        return AspectList.EMPTY;
    }

    @Override
    public boolean wants(Holder<Aspect> aspect) {
        ThaumatoriumBlockEntity main = main();
        if (main == null || main.drawing == null || main.drawing.value() != aspect.value() || main.level == null) {
            return false;
        }
        RecipeHolder<CrucibleRecipe> recipe = main.current(main.level);
        return recipe != null && main.essentia.get(aspect) < recipe.value().aspects().get(aspect);
    }

    @Override
    public boolean accept(Holder<Aspect> aspect) {
        ThaumatoriumBlockEntity main = main();
        if (main == null || !wants(aspect)) {
            return false;
        }
        main.essentia = main.essentia.add(aspect, 1);
        main.changed();
        return true;
    }

    @Override
    public boolean connectable(Direction face) {
        return face != front();
    }

    @Override
    public boolean canInputFrom(Direction face) {
        return face != front();
    }

    @Override
    public boolean canOutputTo(Direction face) {
        return false;
    }

    @Nullable
    @Override
    public Holder<Aspect> suctionType(@Nullable Direction face) {
        ThaumatoriumBlockEntity main = main();
        return main == null ? null : main.drawing;
    }

    @Override
    public int suctionAmount(@Nullable Direction face) {
        return suctionType(face) != null ? 128 : 0;
    }

    @Nullable
    @Override
    public Holder<Aspect> essentiaType(@Nullable Direction face) {
        return null;
    }

    @Override
    public int essentiaAmount(@Nullable Direction face) {
        return 0;
    }

    @Override
    public int takeEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face) {
        return 0;
    }

    @Override
    public int addEssentia(Holder<Aspect> aspect, int offered, @Nullable Direction face) {
        if (face == null || !canInputFrom(face)) {
            return 0;
        }
        int done = 0;
        while (done < offered && accept(aspect)) {
            done++;
        }
        return done;
    }

    public NonNullList<ItemStack> contents() {
        ThaumatoriumBlockEntity main = main();
        return main == null ? NonNullList.withSize(1, ItemStack.EMPTY) : main.catalyst;
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return contents().get(0).isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return contents().get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack taken = ContainerHelper.removeItem(contents(), slot, amount);
        mainChanged();
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(contents(), slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        contents().set(slot, stack);
        mainChanged();
    }

    private void mainChanged() {
        ThaumatoriumBlockEntity main = main();
        if (main != null) {
            main.setChanged();
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        contents().clear();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return new int[] {0};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return true;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return true;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.thaumicrekindled.thaumatorium");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        ThaumatoriumBlockEntity main = main();
        return main == null ? null : new ThaumatoriumMenu(id, inventory, main);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        catalyst.clear();
        ContainerHelper.loadAllItems(tag, catalyst, registries);
        remembers = Math.max(REMEMBERS, tag.getInt("maxrec"));
        essentia = AspectList.read(tag, "Aspects", registries);
        recipes.clear();
        for (Tag entry : tag.getList("recipes", Tag.TAG_STRING)) {
            recipes.add(ResourceLocation.parse(entry.getAsString()));
        }
        choosers.clear();
        CompoundTag chosen = tag.getCompound("choosers");
        for (String id : chosen.getAllKeys()) {
            if (chosen.hasUUID(id)) {
                choosers.put(ResourceLocation.parse(id), chosen.getUUID(id));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, catalyst, registries);
        tag.putInt("maxrec", remembers);
        AspectList.write(tag, "Aspects", essentia, registries);
        ListTag listed = new ListTag();
        recipes.forEach(id -> listed.add(StringTag.valueOf(id.toString())));
        tag.put("recipes", listed);
        CompoundTag chosen = new CompoundTag();
        choosers.forEach((id, who) -> chosen.putUUID(id.toString(), who));
        tag.put("choosers", chosen);
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        return essentia().asMap();
    }
}
