package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Original InventoryUtils as golems use it: item matching and moving stacks in and out of containers. */
public final class GolemStacks {
    private GolemStacks() {
    }

    // original areItemStacksEqual; the ore dictionary is read as the item's common tag
    public static boolean same(ItemStack a, ItemStack b, boolean tags, boolean ignoreDamage,
            boolean ignoreComponents) {
        if (a.isEmpty() || b.isEmpty()) {
            return a.isEmpty() && b.isEmpty();
        }
        if (tags) {
            Optional<TagKey<Item>> ore = ore(a);
            if (ore.isPresent() && b.is(ore.get())) {
                return true;
            }
        }
        if (!a.is(b.getItem())) {
            return false;
        }
        boolean damageDiffers = a.getDamageValue() != b.getDamageValue();
        if (ignoreDamage && a.isDamageableItem() && b.isDamageableItem()) {
            damageDiffers = false;
        }
        if (damageDiffers) {
            return false;
        }
        return ignoreComponents || a.getComponentsPatch().forget(type -> type == DataComponents.DAMAGE)
                .equals(b.getComponentsPatch().forget(type -> type == DataComponents.DAMAGE));
    }

    public static boolean strict(ItemStack a, ItemStack b) {
        return same(a, b, false, false, false);
    }

    // original isItemEqual and areItemStackTagsEqual together
    public static boolean alike(ItemStack a, ItemStack b) {
        return ItemStack.isSameItemSameComponents(a, b);
    }

    // the most specific common tag stands in for the original's single ore name
    public static Optional<TagKey<Item>> ore(ItemStack stack) {
        List<TagKey<Item>> common = stack.getTags().filter(tag -> tag.location().getNamespace().equals("c"))
                .toList();
        return common.stream().filter(tag -> tag.location().getPath().contains("/"))
                .min(Comparator.comparing(tag -> tag.location().toString()))
                .or(() -> common.stream().min(Comparator.comparing(tag -> tag.location().toString())));
    }

    public static List<ItemStack> oreMates(ItemStack stack) {
        List<ItemStack> out = new ArrayList<>();
        Optional<TagKey<Item>> ore = ore(stack);
        if (ore.isEmpty()) {
            out.add(stack.copy());
            return out;
        }
        BuiltInRegistries.ITEM.getTagOrEmpty(ore.get()).forEach(item -> out.add(new ItemStack(item)));
        return out;
    }

    @Nullable
    public static IItemHandler handler(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
    }

    public static boolean isContainer(Level level, BlockPos pos) {
        return handler(level, pos, null) != null || handler(level, pos, Direction.UP) != null;
    }

    /** What is left of the stack after putting it in. */
    public static ItemStack insert(@Nullable IItemHandler handler, ItemStack stack, boolean simulate) {
        if (handler == null || stack.isEmpty()) {
            return stack.copy();
        }
        return ItemHandlerHelper.insertItemStacked(handler, stack.copy(), simulate);
    }

    public static boolean fits(@Nullable IItemHandler handler, ItemStack stack) {
        return insert(handler, stack, true).getCount() < stack.getCount();
    }

    // original extractStack: the first matching slot gives up to the wanted count
    public static ItemStack extract(@Nullable IItemHandler handler, ItemStack wanted, boolean tags,
            boolean ignoreDamage, boolean ignoreComponents, boolean simulate) {
        if (handler == null || wanted.isEmpty()) {
            return ItemStack.EMPTY;
        }
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack inSlot = handler.getStackInSlot(slot);
            if (same(inSlot, wanted, tags, ignoreDamage, ignoreComponents)) {
                ItemStack out = handler.extractItem(slot, wanted.getCount(), simulate);
                if (!out.isEmpty()) {
                    return out;
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static List<ItemStack> contents(@Nullable IItemHandler handler) {
        List<ItemStack> out = new ArrayList<>();
        if (handler != null) {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                if (!handler.getStackInSlot(slot).isEmpty()) {
                    out.add(handler.getStackInSlot(slot).copy());
                }
            }
        }
        return out;
    }

    // original openInventory: only a chest shows it, by its lid and sound
    public static void open(Level level, @Nullable BlockPos pos) {
        if (pos == null || !ThaumicRekindledConfig.server(ThaumicRekindledConfig.GOLEM_CHEST_INTERACT)
                || !(level.getBlockEntity(pos) instanceof ChestBlockEntity)) {
            return;
        }
        int openers = ChestBlockEntity.getOpenCount(level, pos);
        level.blockEvent(pos, level.getBlockState(pos).getBlock(), 1, openers + 1);
        if (openers == 0) {
            level.playSound(null, pos, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.5F,
                    level.random.nextFloat() * 0.1F + 0.9F);
        }
    }

    public static void close(Level level, @Nullable BlockPos pos) {
        if (pos == null || !ThaumicRekindledConfig.server(ThaumicRekindledConfig.GOLEM_CHEST_INTERACT)
                || !(level.getBlockEntity(pos) instanceof ChestBlockEntity)) {
            return;
        }
        int openers = ChestBlockEntity.getOpenCount(level, pos);
        level.blockEvent(pos, level.getBlockState(pos).getBlock(), 1, openers);
        if (openers == 0) {
            level.playSound(null, pos, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 0.5F,
                    level.random.nextFloat() * 0.1F + 0.9F);
        }
    }
}
