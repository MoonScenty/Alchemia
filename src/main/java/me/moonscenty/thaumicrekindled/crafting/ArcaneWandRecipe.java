package me.moonscenty.thaumicrekindled.crafting;

import java.util.Optional;

import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.wand.WandParts;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import me.moonscenty.thaumicrekindled.wand.WandCap;
import me.moonscenty.thaumicrekindled.wand.WandRod;

// original ArcaneWandRecipe: cap price times rod price of each primal; the iron-capped
// wooden wand is left to the crafting table
public class ArcaneWandRecipe extends UnitArcaneRecipe {
    public static final ArcaneWandRecipe INSTANCE = new ArcaneWandRecipe();

    // the rod runs corner to corner; caps sit at the two free corners
    private static final int LOWER_CAP = 6;
    private static final int ROD = 4;
    private static final int UPPER_CAP = 2;

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return assembled(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack made = assembled(input);
        return made == null ? ItemStack.EMPTY : made;
    }

    private static ItemStack assembled(CraftingInput input) {
        if (!ArcaneRecipe.onlyFilled(input, LOWER_CAP, ROD, UPPER_CAP)) {
            return null;
        }

        Holder<WandCap> lower = WandParts.capOf(input.getItem(LOWER_CAP));
        Holder<WandCap> upper = WandParts.capOf(input.getItem(UPPER_CAP));
        Holder<WandRod> rod = WandParts.rodOf(input.getItem(ROD));
        if (lower == null || upper == null || rod == null || !lower.equals(upper)
                || rod.is(me.moonscenty.thaumicrekindled.registry.ModWandParts.WOOD.getKey())
                && lower.is(me.moonscenty.thaumicrekindled.registry.ModWandParts.IRON.getKey())) {
            return null;
        }
        return WandItem.of(rod, lower);
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return WandItem.of(me.moonscenty.thaumicrekindled.registry.ModWandParts.GREATWOOD,
                me.moonscenty.thaumicrekindled.registry.ModWandParts.GOLD);
    }

    @Override
    public AspectList cost(CraftingInput input) {
        ItemStack made = assembled(input);
        return made == null ? AspectList.EMPTY : price(WandItem.cap(made), WandItem.rod(made));
    }

    public static AspectList price(me.moonscenty.thaumicrekindled.wand.WandCap cap, me.moonscenty.thaumicrekindled.wand.WandRod rod) {
        return AspectList.eachPrimal(cap.craftCost() * rod.craftCost());
    }

    @Override
    public AspectList cost() {
        return price(me.moonscenty.thaumicrekindled.registry.ModWandParts.GOLD.get(),
                me.moonscenty.thaumicrekindled.registry.ModWandParts.GREATWOOD.get());
    }

    // original checkMatch: the cap's and the rod's research must be known
    @Override
    public java.util.List<ResourceLocation> research(CraftingInput input) {
        ItemStack made = assembled(input);
        return made == null ? java.util.List.of()
                : WandParts.research(WandParts.rodOf(input.getItem(ROD)), WandParts.capOf(input.getItem(LOWER_CAP)));
    }

    @Override
    public Optional<ResourceLocation> research() {
        return Optional.empty();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.ARCANE_WAND.get();
    }
}
