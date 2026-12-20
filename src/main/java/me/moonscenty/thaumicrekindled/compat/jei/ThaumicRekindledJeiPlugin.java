package me.moonscenty.thaumicrekindled.compat.jei;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.crafting.ModRecipes;
import me.moonscenty.thaumicrekindled.menu.ArcaneWorkbenchMenu;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModMenus;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;

@JeiPlugin
public class ThaumicRekindledJeiPlugin implements IModPlugin {
    private static final ResourceLocation ID = ThaumicRekindled.id("jei");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModItems.PHIAL.get(), ESSENTIA);
        registration.registerSubtypeInterpreter(ModItems.CRYSTALLIZED_ESSENCE.get(), ESSENTIA);
        registration.registerSubtypeInterpreter(ModItems.WAND.get(), WAND_PARTS);
    }

    private static final ISubtypeInterpreter<ItemStack> ESSENTIA = new ISubtypeInterpreter<>() {
        @Override
        public Object getSubtypeData(ItemStack stack, UidContext context) {
            return stack.get(ModDataComponents.ESSENTIA.get());
        }

        @Override
        public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
            var aspect = stack.get(ModDataComponents.ESSENTIA.get());
            return aspect == null ? "" : aspect.getRegisteredName();
        }
    };

    private static final ISubtypeInterpreter<ItemStack> WAND_PARTS = new ISubtypeInterpreter<>() {
        @Override
        public Object getSubtypeData(ItemStack stack, UidContext context) {
            return List.of(String.valueOf(stack.get(ModDataComponents.WAND_ROD.get())),
                    String.valueOf(stack.get(ModDataComponents.WAND_CAP.get())),
                    stack.has(ModDataComponents.SCEPTRE.get()));
        }

        @Override
        public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
            return getSubtypeData(stack, context).toString();
        }
    };

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new ArcaneCategory(gui), new CrucibleCategory(gui), new InfusionCategory(gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        RecipeManager recipes = Minecraft.getInstance().level.getRecipeManager();
        registration.addRecipes(ArcaneCategory.TYPE, List.copyOf(recipes.getAllRecipesFor(ModRecipes.ARCANE.get())));
        registration.addRecipes(CrucibleCategory.TYPE,
                List.copyOf(recipes.getAllRecipesFor(ModRecipes.CRUCIBLE.get())));
        registration.addRecipes(InfusionCategory.TYPE,
                List.copyOf(recipes.getAllRecipesFor(ModRecipes.INFUSION.get())));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.ARCANE_WORKBENCH.get()), ArcaneCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CRUCIBLE.get()), CrucibleCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.INFUSION_MATRIX.get()), InfusionCategory.TYPE);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(ArcaneWorkbenchMenu.class, ModMenus.ARCANE_WORKBENCH.get(),
                ArcaneCategory.TYPE, ArcaneWorkbenchMenu.FIRST_GRID, 9, ArcaneWorkbenchMenu.SLOT_WAND + 1, 36);
    }
}
