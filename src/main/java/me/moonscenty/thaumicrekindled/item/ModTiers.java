package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Tier;
import net.neoforged.neoforge.common.SimpleTier;
import net.minecraft.world.item.crafting.Ingredient;

// original's numbers, not rebalanced; void, crimson and primal mend with a primal charm
public final class ModTiers {
    public static final Tier THAUMIUM = new SimpleTier(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 400, 7.0F, 2.0F, 22,
            () -> Ingredient.of(ModItems.THAUMIUM_INGOT));

    public static final Tier VOID = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 150, 8.0F, 3.0F, 10,
            () -> Ingredient.of(ModItems.PRIMAL_CHARM));

    public static final Tier ELEMENTAL = new SimpleTier(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1500, 10.0F, 3.0F, 18,
            () -> Ingredient.of(ModItems.THAUMIUM_INGOT));

    public static final Tier PRIMAL = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 500, 8.0F, 4.0F, 20,
            () -> Ingredient.of(ModItems.PRIMAL_CHARM));

    public static final Tier CRIMSON = new SimpleTier(
            BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 200, 8.0F, 3.5F, 20,
            () -> Ingredient.of(ModItems.PRIMAL_CHARM));

    private ModTiers() {
    }
}
