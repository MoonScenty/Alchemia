package me.moonscenty.thaumicrekindled.block.entity;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import org.joml.Vector3f;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.item.bauble.VisAmuletItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import me.moonscenty.thaumicrekindled.particle.SparkleOptions;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RechargePedestalBlockEntity extends SyncedBlockEntity implements me.moonscenty.thaumicrekindled.aspect.ShownAspects, WorldlyContainer {
    // TC4 TileWandPedestal
    private static final int EVERY = 5;
    private static final int REACH = 8;
    private static final int LOOKS_AGAIN = 100;
    private static final int[] SLOTS = {0};

    private ItemStack held = ItemStack.EMPTY;
    private int counter;
    @Nullable
    private List<BlockPos> nodes;

    public RechargePedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RECHARGE_PEDESTAL.get(), pos, state);
    }

    public static boolean chargeable(ItemStack stack) {
        return stack.getItem() instanceof WandItem || stack.getItem() instanceof VisAmuletItem;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, RechargePedestalBlockEntity pedestal) {
        if (!(level instanceof ServerLevel served)) {
            return;
        }
        if (pedestal.nodes == null) {
            pedestal.findNodes(served, pos);
        }
        pedestal.counter++;
        boolean lookAgain = false;
        if (pedestal.counter % EVERY == 0 && !pedestal.nodes.isEmpty() && chargeable(pedestal.held)) {
            lookAgain = !pedestal.drawOnce(served, pos);
        }
        if (pedestal.counter % LOOKS_AGAIN == 0 && (lookAgain || pedestal.nodes.isEmpty())) {
            pedestal.findNodes(served, pos);
        }
    }

    // one point from the first node that can spare it
    private boolean drawOnce(ServerLevel level, BlockPos pos) {
        boolean wand = held.getItem() instanceof WandItem;
        // original: iron caps or a wooden rod may take a node's last point
        int keeps = wand && (WandItem.cap(held) == ModWandParts.IRON.get() || WandItem.rod(held) == ModWandParts.WOOD.get())
                ? 0 : 1;
        List<Holder<Aspect>> wanted = ModAspects.primals().stream()
                .filter(aspect -> wand ? WandItem.room(held, aspect) > 0 : VisAmuletItem.room(held, aspect) > 0)
                .toList();
        if (wanted.isEmpty()) {
            return true;
        }
        boolean compound = level.getBlockState(pos.above()).is(ModBlocks.COMPOUND_RECHARGE_FOCUS.get());
        for (BlockPos at : nodes) {
            if (!(level.getBlockEntity(at) instanceof AuraNodeBlockEntity node)) {
                continue;
            }
            for (Holder<Aspect> aspect : wanted) {
                if (node.amount(aspect) > keeps && node.takeFromContainer(aspect, 1)) {
                    give(level, pos, at, node, wand, aspect, aspect);
                    return true;
                }
            }
            // original: with the compound focus, a compound point gives one point of a primal in it
            if (compound) {
                for (Holder<Aspect> mixed : List.copyOf(node.aspects().asMap().keySet())) {
                    if (mixed.value().components().map(List::isEmpty).orElse(true)) {
                        continue;
                    }
                    AspectList primals = AspectList.of(mixed, 1).toPrimals();
                    for (Holder<Aspect> aspect : wanted) {
                        if (primals.get(aspect) > 0 && node.amount(mixed) > keeps
                                && node.takeFromContainer(mixed, 1)) {
                            give(level, pos, at, node, wand, aspect, mixed);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private void give(ServerLevel level, BlockPos pos, BlockPos at, AuraNodeBlockEntity node, boolean wand,
            Holder<Aspect> aspect, Holder<Aspect> taken) {
        if (wand) {
            WandItem.addFine(held, aspect, WandItem.FINE);
        } else {
            VisAmuletItem.add(held, aspect, WandItem.FINE);
        }
        node.sync();
        changed();
        Vector3f target = new Vector3f(pos.getX() + 0.5F, pos.getY() + 1.5F, pos.getZ() + 0.5F);
        level.sendParticles(new SparkleOptions(taken.value().color(), target), at.getX() + 0.5,
                at.getY() + 0.5, at.getZ() + 0.5, 1, 0.0, 0.0, 0.0, 0.0);
    }

    private void findNodes(ServerLevel level, BlockPos pos) {
        nodes = new ArrayList<>();
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-REACH, -REACH, -REACH), pos.offset(REACH, REACH, REACH))) {
            if (level.isLoaded(at) && level.getBlockEntity(at) instanceof AuraNodeBlockEntity) {
                nodes.add(at.immutable());
            }
        }
    }

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return held.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return held;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack taken = held.split(amount);
        changed();
        return taken;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack taken = held;
        held = ItemStack.EMPTY;
        changed();
        return taken;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        held = stack;
        changed();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return chargeable(stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        held = ItemStack.EMPTY;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return held.isEmpty() && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return true;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        held = tag.contains("held")
                ? ItemStack.parse(registries, tag.getCompound("held")).orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!held.isEmpty()) {
            tag.put("held", held.save(registries));
        }
    }

    @Override
    public java.util.Map<net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>, Integer> shownAspects() {
        // original: whole vis of every primal, sorted by name, empty ones as 0
        AspectList stored = held.getItem() instanceof WandItem ? WandItem.fine(held)
                : held.getItem() instanceof me.moonscenty.thaumicrekindled.item.bauble.VisAmuletItem
                        ? me.moonscenty.thaumicrekindled.item.bauble.VisAmuletItem.stored(held) : null;
        if (stored == null) {
            return java.util.Map.of();
        }
        java.util.Map<Holder<Aspect>, Integer> out = new java.util.LinkedHashMap<>();
        ModAspects.primals().stream().sorted(java.util.Comparator.comparing(aspect -> aspect.value().tag()))
                .forEach(aspect -> out.put(aspect, stored.get(aspect) / WandItem.FINE));
        return out;
    }
}
