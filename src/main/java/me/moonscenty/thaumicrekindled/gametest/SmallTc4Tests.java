package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.entity.PechTrades;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class SmallTc4Tests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static boolean sells(GameTestHelper helper, int kind, int worth, Item item) {
        return PechTrades.list(kind).stream().filter(lot -> lot.worth() == worth)
                .anyMatch(lot -> lot.makes().apply(helper.getLevel()).is(item));
    }

    @GameTest(template = TEMPLATE)
    public static void aMageSellsClustersAndAVisStone(GameTestHelper helper) {
        for (CrystalType type : List.of(CrystalType.AIR, CrystalType.FIRE, CrystalType.WATER, CrystalType.EARTH,
                CrystalType.ORDER, CrystalType.ENTROPY)) {
            helper.assertTrue(sells(helper, 1, 4, ModBlocks.CRYSTALS.get(type).get().asItem()), type + " cluster");
        }
        helper.assertTrue(sells(helper, 1, 4, ModBlocks.MIXED_CRYSTAL.get().asItem()), "a mixed cluster");
        helper.assertTrue(sells(helper, 1, 5, ModItems.FOCUS_POUCH.get()), "a focus pouch");
        helper.assertTrue(sells(helper, 1, 5, ModItems.VIS_STONE.get()), "a vis stone");
        helper.assertFalse(sells(helper, 1, 4, ModItems.ROBES.get("cloth_chest").get()), "no robes");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theOtherPechsSellWhatTheyDidInTheOriginal(GameTestHelper helper) {
        helper.assertTrue(sells(helper, 0, 4, ModItems.METAL_TOOLS.get("thaumium_pickaxe").get()), "a pickaxe");
        helper.assertFalse(sells(helper, 0, 4, ModItems.METAL_TOOLS.get("thaumium_axe").get()), "no axe");
        helper.assertTrue(sells(helper, 2, 4, ModItems.METAL_ARMOUR.get("thaumium_boots").get()), "boots");
        helper.assertFalse(sells(helper, 2, 4, ModItems.BONE_BOW.get()), "no bow");
        helper.assertFalse(PechTrades.list(2).stream().anyMatch(lot -> lot.makes().apply(helper.getLevel())
                .is(ModItems.PRIMAL_ARROWS.get(CrystalType.FIRE).get())), "no arrows");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void copperCapsSpendOrderAndEntropyAsGoldDoes(GameTestHelper helper) {
        var copper = ModWandParts.COPPER.get();
        helper.assertValueEqual(copper.discount(ModAspects.ORDER), 1.0F, "order");
        helper.assertValueEqual(copper.discount(ModAspects.ENTROPY), 1.0F, "entropy");
        helper.assertValueEqual(copper.discount(ModAspects.FIRE), 1.1F, "fire, as iron");
        helper.assertValueEqual(ModWandParts.GOLD.get().discount(ModAspects.ORDER), 1.0F, "gold is plain");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void copperIngotsBreakIntoNuggets(GameTestHelper helper) {
        var level = helper.getLevel();
        var input = CraftingInput.of(1, 1, List.of(new ItemStack(Items.COPPER_INGOT)));
        ItemStack out = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(recipe -> recipe.value().assemble(input, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(out.is(ModItems.COPPER_NUGGET.get()) && out.getCount() == 9, "nine nuggets: " + out);
        helper.succeed();
    }
}
