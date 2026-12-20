package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.crafting.ArcaneSceptreRecipe;
import me.moonscenty.thaumicrekindled.entity.QuickMeleeGoal;
import me.moonscenty.thaumicrekindled.item.VisHolder;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class SceptreTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static CraftingInput bench(ItemStack cap, ItemStack rod) {
        ItemStack charm = new ItemStack(ModItems.PRIMAL_CHARM.get());
        return CraftingInput.of(3, 3, List.of(ItemStack.EMPTY, cap, charm, ItemStack.EMPTY, rod, cap, cap,
                ItemStack.EMPTY, ItemStack.EMPTY));
    }

    @GameTest(template = TEMPLATE)
    public static void aWoodSceptreHoldsThirtySevenAndAHalf(GameTestHelper helper) {
        ItemStack wood = WandItem.sceptre(ModWandParts.WOOD,
                ModWandParts.IRON);
        helper.assertValueEqual(WandItem.fineCapacity(wood), 3750, "half again twenty-five, to the hundredth");
        helper.assertValueEqual(WandItem.capacity(wood), 37, "shown as whole vis");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aSceptreIsMadeAndPricedByWhatWentIn(GameTestHelper helper) {
        ItemStack gold = new ItemStack(ModItems.WAND_CAPS.get("gold").get());
        CraftingInput grid = bench(gold, new ItemStack(ModItems.WAND_RODS.get("greatwood").get()));
        ArcaneSceptreRecipe recipe = ArcaneSceptreRecipe.INSTANCE;
        helper.assertTrue(recipe.matches(grid, helper.getLevel()), "the grid should spell a sceptre");
        ItemStack made = recipe.assemble(grid, helper.getLevel().registryAccess());
        helper.assertTrue(WandItem.isSceptre(made), "what comes out should be a sceptre");
        helper.assertValueEqual(((TranslatableContents) made.getHoverName().getContents()).getKey(),
                "item.thaumicrekindled.sceptre.named", "and called one");
        helper.assertValueEqual(WandItem.capacity(made), 75, "holding half as much again as a greatwood wand");
        helper.assertValueEqual(recipe.cost(grid).get(ModAspects.FIRE), 13, "at half again a wand's nine");

        CraftingInput staff = bench(gold, new ItemStack(ModItems.WAND_RODS.get("greatwood_staff").get()));
        helper.assertFalse(recipe.matches(staff, helper.getLevel()), "a staff core takes no crossbar");
        CraftingInput odd = CraftingInput.of(3, 3, List.of(ItemStack.EMPTY, gold,
                new ItemStack(ModItems.PRIMAL_CHARM.get()), ItemStack.EMPTY,
                new ItemStack(ModItems.WAND_RODS.get("greatwood").get()),
                new ItemStack(ModItems.WAND_CAPS.get("iron").get()), gold, ItemStack.EMPTY, ItemStack.EMPTY));
        helper.assertFalse(recipe.matches(odd, helper.getLevel()), "nor will odd caps do");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aSceptrePaysLess(GameTestHelper helper) {
        Player bearer = helper.makeMockPlayer(GameType.SURVIVAL);
        WandItem item = (WandItem) ModItems.WAND.get();
        AspectList price = AspectList.of(ModAspects.ORDER, 10);
        ItemStack sceptre = WandItem.brimming(WandItem.sceptre(ModWandParts.GREATWOOD, ModWandParts.GOLD));
        item.take(sceptre, price, bearer, VisHolder.Spending.CRAFTING);
        helper.assertValueEqual(75 - item.held(sceptre, ModAspects.ORDER), 9, "nine at the bench, not ten");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theOriginalsFightersSwingQuickly(GameTestHelper helper) {
        for (EntityType<? extends Mob> type : List.<EntityType<? extends Mob>>of(ModEntities.TAINTED_COW.get(),
                ModEntities.TAINTED_CREEPER.get(),
                ModEntities.CULTIST_KNIGHT.get(), ModEntities.ELDRITCH_GUARDIAN.get())) {
            Mob mob = type.create(helper.getLevel());
            helper.assertTrue(quick(mob), type.getDescriptionId() + " should swing every half second");
        }
        Mob crawler = ModEntities.TAINT_CRAWLER.get().create(helper.getLevel());
        helper.assertFalse(quick(crawler), "the crawler swings at the game's pace");
        helper.succeed();
    }

    private static boolean quick(Mob mob) {
        return mob.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.getGoal() instanceof QuickMeleeGoal);
    }
}
