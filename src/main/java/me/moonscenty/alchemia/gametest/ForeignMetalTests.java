package me.moonscenty.alchemia.gametest;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.block.entity.InfernalFurnaceBlockEntity;
import me.moonscenty.alchemia.crafting.ForeignIngotRecipes;
import me.moonscenty.alchemia.entity.PechTrades;
import me.moonscenty.alchemia.item.ForeignMetal;
import me.moonscenty.alchemia.registry.ModWandParts;
import me.moonscenty.alchemia.research.ModResearch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Alchemia.MODID)
@PrefixGameTestTemplate(false)
public class ForeignMetalTests {
    private static final String TEMPLATE = "empty_32x40x32";

    // the test world has no mod bringing tin, silver or lead
    @GameTest(template = TEMPLATE)
    public static void withoutTheirIngotsTheMetalsStayAway(GameTestHelper helper) {
        var research = helper.getLevel().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        var recipes = helper.getLevel().getRecipeManager();
        for (ForeignMetal metal : ForeignMetal.values()) {
            String name = metal.getSerializedName();
            helper.assertFalse(metal.found(), name + " should not be found");
            for (String entry : new String[] {"pure_" + name, "trans_" + name}) {
                helper.assertFalse(research.get(Alchemia.id(entry)).present(), entry + " should be left out");
            }
            for (String recipe : new String[] {name + "_cluster_from_ore", name + "_nugget_transmutation",
                    name + "_ingot_from_nuggets", name + "_nugget_from_ingot", name + "_ingot_from_cluster_smelting"}) {
                helper.assertTrue(recipes.byKey(Alchemia.id(recipe)).isEmpty(), recipe + " should be left out");
            }
            helper.assertFalse(PechTrades.list(0).stream()
                            .anyMatch(lot -> lot.makes().apply(helper.getLevel()).is(metal.cluster())),
                    "a pech should not sell " + name + " clusters");
        }
        helper.assertFalse(research.get(Alchemia.id("cap_silver")).present(), "silver caps should be left out");
        helper.assertFalse(research.get(Alchemia.id("cap_silver")).isAvailableTo(
                new me.moonscenty.alchemia.player.PlayerKnowledge(java.util.Map.of(),
                java.util.Set.of(Alchemia.id("cap_gold"), Alchemia.id("infusion")), java.util.Set.of())),
                "so not even someone with its parents can take it up");
        helper.assertTrue(research.get(Alchemia.id("pure_copper")).present(), "copper is in the game itself");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aClusterWithNoIngotSmeltsIntoNothing(GameTestHelper helper) {
        ForeignIngotRecipes.Smelting smelting =
                new ForeignIngotRecipes.Smelting(Ingredient.of(ForeignMetal.TIN.cluster()), ForeignMetal.TIN);
        ItemStack made = smelting.assemble(new SingleRecipeInput(new ItemStack(ForeignMetal.TIN.cluster())),
                helper.getLevel().registryAccess());
        helper.assertTrue(made.isEmpty(), "with no tin ingot about there is nothing to make");
        helper.succeed();
    }

    // original addSmeltingBonus: clusters of each metal give back its own nugget
    @GameTest(template = TEMPLATE)
    public static void aSmelteryBonusGivesTheMetalsOwnNugget(GameTestHelper helper) {
        for (ForeignMetal metal : ForeignMetal.values()) {
            helper.assertTrue(InfernalFurnaceBlockEntity.bonus(new ItemStack(metal.cluster())).is(metal.nugget()),
                    metal.getSerializedName() + " clusters should give " + metal.getSerializedName() + " nuggets");
        }
        helper.succeed();
    }

    // original WandCap "silver": the four elements at 0.95, order and entropy at full price
    @GameTest(template = TEMPLATE)
    public static void silverSparesOnlyTheElements(GameTestHelper helper) {
        var silver = ModWandParts.SILVER.get();
        helper.assertValueEqual(silver.discount(), 1.0F, "silver's own price");
        helper.assertValueEqual(silver.specialDiscount(), 0.95F, "the elements' price");
        helper.assertValueEqual(silver.special().size(), 4, "air, earth, fire and water");
        helper.assertValueEqual(silver.craftCost(), 4, "silver's craft cost");
        helper.succeed();
    }
}
