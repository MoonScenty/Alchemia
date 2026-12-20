package me.moonscenty.thaumicrekindled.wand;

import java.util.HashMap;
import java.util.Map;

import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class WandParts {
    private static Map<Item, Holder<WandRod>> rods;
    private static Map<Item, Holder<WandCap>> caps;

    private WandParts() {
    }

    // original WandCap/WandRod.getResearch; CAP_iron and ROD_wood unlock on their own
    public static java.util.List<net.minecraft.resources.ResourceLocation> research(Holder<WandRod> rod,
            Holder<WandCap> cap) {
        java.util.List<net.minecraft.resources.ResourceLocation> out = new java.util.ArrayList<>();
        cap.unwrapKey().map(key -> key.location().getPath()).filter(path -> !path.equals("iron"))
                .ifPresent(path -> out.add(me.moonscenty.thaumicrekindled.ThaumicRekindled.id("cap_" + path)));
        rod.unwrapKey().map(key -> key.location().getPath()).filter(path -> !path.equals("wood"))
                .ifPresent(path -> out.add(me.moonscenty.thaumicrekindled.ThaumicRekindled.id("rod_" + path)));
        return out;
    }

    public static Holder<WandRod> rodOf(ItemStack stack) {
        return rodItems().get(stack.getItem());
    }

    public static Holder<WandCap> capOf(ItemStack stack) {
        return capItems().get(stack.getItem());
    }

    private static Map<Item, Holder<WandRod>> rodItems() {
        if (rods == null) {
            rods = byItem(ModWandParts.ROD_ENTRIES, ModItems.WAND_RODS);
            rods.put(Items.STICK, ModWandParts.WOOD);
        }
        return rods;
    }

    private static Map<Item, Holder<WandCap>> capItems() {
        if (caps == null) {
            caps = byItem(ModWandParts.CAP_ENTRIES, ModItems.WAND_CAPS);
        }
        return caps;
    }

    private static <T> Map<Item, Holder<T>> byItem(DeferredRegister<T> parts, Map<String, DeferredItem<Item>> items) {
        Map<Item, Holder<T>> map = new HashMap<>();
        for (DeferredHolder<T, ? extends T> part : parts.getEntries()) {
            DeferredItem<Item> item = items.get(part.getId().getPath());
            if (item != null) {
                map.put(item.get(), part);
            }
        }
        return map;
    }
}
