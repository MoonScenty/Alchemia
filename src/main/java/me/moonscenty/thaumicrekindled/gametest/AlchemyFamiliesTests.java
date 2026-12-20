package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class AlchemyFamiliesTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void theFamiliesAreAllThere(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : new String[] {"gunpowder_duplication", "clay_ball_duplication", "ice_from_snow",
                "cracked_stone_bricks_from_stone_bricks", "bone_meal_from_bone", "iron_cluster_from_ore",
                "gold_nugget_transmutation"}) {
            helper.assertTrue(recipes.byKey(ThaumicRekindled.id(id)).isPresent(), "no recipe " + id);
        }
        var research = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        for (String id : new String[] {"alchemical_duplication", "alchemical_manufacture", "entropic_processing",
                "pure_iron", "trans_iron"}) {
            helper.assertTrue(research.containsKey(ResourceKey.create(ModResearch.ENTRY_KEY, ThaumicRekindled.id(id))),
                    "no research " + id);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theMatrixHasTheOriginalCentre(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        var ingredients = recipes.byKey(ThaumicRekindled.id("infusion_matrix")).orElseThrow().value().getIngredients();
        helper.assertTrue(ingredients.get(4).test(new net.minecraft.world.item.ItemStack(
                net.minecraft.world.item.Items.ENDER_PEARL)), "the matrix is built round an ender pearl");
        helper.assertTrue(ingredients.get(0).test(new net.minecraft.world.item.ItemStack(
                me.moonscenty.thaumicrekindled.registry.ModBlocks.ARCANE_STONE.get())), "in arcane stone");
        var pedestal = recipes.byKey(ThaumicRekindled.id("arcane_pedestal")).orElseThrow().value();
        helper.assertValueEqual(pedestal.getResultItem(helper.getLevel().registryAccess()).getCount(), 2,
                "and pedestals come in pairs");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void soapIsBoiledFromTallow(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        var soap = (me.moonscenty.thaumicrekindled.crafting.CrucibleRecipe) recipes.byKey(ThaumicRekindled.id("sanity_soap"))
                .orElseThrow().value();
        helper.assertTrue(soap.catalyst().test(new net.minecraft.world.item.ItemStack(
                me.moonscenty.thaumicrekindled.registry.ModBlocks.TALLOW_BLOCK.get())), "the soap starts from a tallow block");
        helper.assertTrue(me.moonscenty.thaumicrekindled.block.entity.InfernalFurnaceBlockEntity.bonus(
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COPPER_ORE))
                .is(me.moonscenty.thaumicrekindled.registry.ModItems.COPPER_NUGGET.get()), "and copper ore smelts with a nugget over");
        helper.succeed();
    }
}
