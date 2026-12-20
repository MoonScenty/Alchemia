package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.crafting.CrucibleInput;
import me.moonscenty.thaumicrekindled.crafting.CrucibleRecipe;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class VoidMetalTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static CrucibleRecipe recipe(GameTestHelper helper, String name) {
        RecipeHolder<?> found = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(ThaumicRekindled.MODID, name)).orElse(null);
        helper.assertTrue(found != null && found.value() instanceof CrucibleRecipe, name + " is a crucible recipe");
        return (CrucibleRecipe) found.value();
    }

    @GameTest(template = TEMPLATE)
    public static void seedsBoilIntoAVoidSeed(GameTestHelper helper) {
        CrucibleRecipe recipe = recipe(helper, "void_seed");
        AspectList water = AspectList.of(ModAspects.DARKNESS, 8)
                .add(ModAspects.VOID, 8).add(ModAspects.ELDRITCH, 2);

        CrucibleInput ready = new CrucibleInput(new ItemStack(Items.WHEAT_SEEDS), water);
        helper.assertTrue(recipe.matches(ready, helper.getLevel()), "the water was right");
        helper.assertTrue(recipe.assemble(ready, helper.getLevel().registryAccess())
                .is(ModItems.VOID_SEED.get()), "and a void seed came out");

        CrucibleInput thin = new CrucibleInput(new ItemStack(Items.WHEAT_SEEDS),
                water.reduce(ModAspects.ELDRITCH, 1));
        helper.assertTrue(!recipe.matches(thin, helper.getLevel()), "a point short is not nearly enough");

        CrucibleInput wrong = new CrucibleInput(new ItemStack(Items.PUMPKIN_SEEDS), water);
        helper.assertTrue(!recipe.matches(wrong, helper.getLevel()), "and it wants wheat seeds, not any seed");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aVoidSeedSetsAsMetal(GameTestHelper helper) {
        CrucibleRecipe recipe = recipe(helper, "void_ingot");
        AspectList water = AspectList.of(ModAspects.METAL, 8);

        CrucibleInput ready = new CrucibleInput(new ItemStack(ModItems.VOID_SEED.get()), water);
        helper.assertTrue(recipe.matches(ready, helper.getLevel()), "the water was right");
        helper.assertTrue(recipe.assemble(ready, helper.getLevel().registryAccess())
                .is(ModItems.VOID_INGOT.get()), "and an ingot came out");

        CrucibleInput clean = new CrucibleInput(new ItemStack(ModItems.VOID_SEED.get()),
                AspectList.of(ModAspects.METAL, 7));
        helper.assertTrue(!recipe.matches(clean, helper.getLevel()), "too little metallum sets nothing");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theVoidCapIsMadeOfIt(GameTestHelper helper) {
        RecipeHolder<?> found = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath(ThaumicRekindled.MODID, "wand_cap_void")).orElse(null);
        helper.assertTrue(found != null, "there is a recipe for the void cap");
        helper.assertTrue(found.value().getResultItem(helper.getLevel().registryAccess())
                .is(ModItems.WAND_CAPS.get("void").get()), "and it makes the cap");
        helper.succeed();
    }
}
