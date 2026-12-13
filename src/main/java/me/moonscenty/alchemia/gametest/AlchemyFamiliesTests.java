package me.moonscenty.alchemia.gametest;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.research.ModResearch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Alchemia.MODID)
@PrefixGameTestTemplate(false)
public class AlchemyFamiliesTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void theFamiliesAreAllThere(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        for (String id : new String[] {"gunpowder_duplication", "clay_ball_duplication", "ice_from_snow",
                "cracked_stone_bricks_from_stone_bricks", "bone_meal_from_bone", "iron_cluster_from_ore",
                "gold_nugget_transmutation"}) {
            helper.assertTrue(recipes.byKey(Alchemia.id(id)).isPresent(), "no recipe " + id);
        }
        var research = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        for (String id : new String[] {"alchemical_duplication", "alchemical_manufacture", "entropic_processing",
                "pure_iron", "trans_iron"}) {
            helper.assertTrue(research.containsKey(ResourceKey.create(ModResearch.ENTRY_KEY, Alchemia.id(id))),
                    "no research " + id);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theMatrixHasTheOriginalCentre(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        var nitor = new net.minecraft.world.item.ItemStack(me.moonscenty.alchemia.registry.ModBlocks.NITOR.get());
        helper.assertTrue(recipes.byKey(Alchemia.id("infusion_matrix")).orElseThrow().value().getIngredients().get(4)
                .test(nitor), "the matrix is built round nitor");
        helper.succeed();
    }
}
