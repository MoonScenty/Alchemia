package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;

// ore is recognised by common tags, so raw ore and silk-touched ore blocks both count
public final class Clusters {
    private Clusters() {
    }

    public static ItemStack of(ItemStack drop) {
        Item cluster = clusterFor(drop);
        return cluster == null ? ItemStack.EMPTY : new ItemStack(cluster, drop.getCount());
    }

    public static ItemStack maybe(ItemStack drop, float chance, RandomSource random) {
        ItemStack cluster = of(drop);
        return cluster.isEmpty() || random.nextFloat() > chance * weight(cluster) ? drop : cluster;
    }

    // original Config: gold and cinnabar come up at 0.9 of the chance
    private static float weight(ItemStack cluster) {
        return cluster.is(ModItems.GOLD_CLUSTER.get()) || cluster.is(ModItems.CINNABAR_CLUSTER.get()) ? 0.9F : 1.0F;
    }

    private static Item clusterFor(ItemStack drop) {
        if (either(drop, Tags.Items.RAW_MATERIALS_IRON, Tags.Items.ORES_IRON)) {
            return ModItems.IRON_CLUSTER.get();
        }
        if (either(drop, Tags.Items.RAW_MATERIALS_GOLD, Tags.Items.ORES_GOLD)) {
            return ModItems.GOLD_CLUSTER.get();
        }
        if (either(drop, Tags.Items.RAW_MATERIALS_COPPER, Tags.Items.ORES_COPPER)) {
            return ModItems.COPPER_CLUSTER.get();
        }
        if (either(drop, ModTags.Items.RAW_MATERIALS_CINNABAR, ModTags.Items.ORES_CINNABAR)) {
            return ModItems.CINNABAR_CLUSTER.get();
        }
        // original addSpecialMiningResult: every ore the dictionary files under oreTin and the rest
        for (ForeignMetal metal : ForeignMetal.values()) {
            if (either(drop, metal.raw, metal.ores)) {
                return metal.cluster();
            }
        }
        return null;
    }

    private static boolean either(ItemStack drop, TagKey<Item> raw, TagKey<Item> ore) {
        return drop.is(raw) || drop.is(ore);
    }
}
