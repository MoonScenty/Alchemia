package me.moonscenty.thaumicrekindled.golem;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The golem's filter slots; a slot may hold more than a stack, as the original's ghost slots allow. */
public class GolemInventory implements Container {
    public static final int GHOST_LIMIT = 256;

    public record Entry(int slot, ItemStack item, int count) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.INT.fieldOf("slot").forGetter(Entry::slot),
                ItemStack.CODEC.fieldOf("item").forGetter(Entry::item),
                Codec.INT.fieldOf("count").forGetter(Entry::count)).apply(instance, Entry::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Entry::slot,
                ItemStack.STREAM_CODEC, Entry::item,
                ByteBufCodecs.VAR_INT, Entry::count,
                Entry::new);
    }

    public static final Codec<List<Entry>> CODEC = Entry.CODEC.listOf();
    public static final StreamCodec<RegistryFriendlyByteBuf, List<Entry>> STREAM_CODEC =
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list());

    private NonNullList<ItemStack> items;

    public GolemInventory(int size) {
        this.items = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    public void resize(int size) {
        NonNullList<ItemStack> grown = NonNullList.withSize(size, ItemStack.EMPTY);
        for (int slot = 0; slot < Math.min(size, items.size()); slot++) {
            grown.set(slot, items.get(slot));
        }
        items = grown;
    }

    public List<Entry> entries() {
        List<Entry> out = new ArrayList<>();
        for (int slot = 0; slot < items.size(); slot++) {
            ItemStack stack = items.get(slot);
            if (!stack.isEmpty()) {
                out.add(new Entry(slot, stack.copyWithCount(1), stack.getCount()));
            }
        }
        return out;
    }

    public void load(List<Entry> entries) {
        for (int slot = 0; slot < items.size(); slot++) {
            items.set(slot, ItemStack.EMPTY);
        }
        for (Entry entry : entries) {
            if (entry.slot() >= 0 && entry.slot() < items.size() && !entry.item().isEmpty()) {
                items.set(entry.slot(), entry.item().copyWithCount(entry.count()));
            }
        }
    }

    public boolean anything() {
        return items.stream().anyMatch(stack -> !stack.isEmpty());
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return !anything();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ContainerHelper.removeItem(items, slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < items.size()) {
            items.set(slot, stack);
        }
    }

    @Override
    public int getMaxStackSize() {
        return GHOST_LIMIT;
    }

    @Override
    public void setChanged() {
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void clearContent() {
        items.replaceAll(stack -> ItemStack.EMPTY);
    }
}
