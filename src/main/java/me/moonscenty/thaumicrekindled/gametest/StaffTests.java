package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.crafting.ArcaneWandRecipe;
import me.moonscenty.thaumicrekindled.item.VisHolder;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import me.moonscenty.thaumicrekindled.wand.Casting;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class StaffTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static ItemStack staff() {
        return WandItem.of(ModWandParts.GREATWOOD_STAFF, ModWandParts.GOLD);
    }

    @GameTest(template = TEMPLATE)
    public static void aStaffCoreMakesAStaff(GameTestHelper helper) {
        ItemStack cap = new ItemStack(ModItems.WAND_CAPS.get("gold").get());
        ItemStack core = new ItemStack(ModItems.WAND_RODS.get("greatwood_staff").get());
        CraftingInput bench = CraftingInput.of(3, 3, List.of(ItemStack.EMPTY, ItemStack.EMPTY, cap,
                ItemStack.EMPTY, core, ItemStack.EMPTY, cap, ItemStack.EMPTY, ItemStack.EMPTY));
        ItemStack made = ArcaneWandRecipe.INSTANCE.assemble(bench, helper.getLevel().registryAccess());

        helper.assertTrue(WandItem.isStaff(made), "what comes out should be a staff");
        helper.assertValueEqual(WandItem.capacity(made), 125, "holding what a greatwood staff holds");
        helper.assertValueEqual(((TranslatableContents) made.getHoverName().getContents()).getKey(),
                "item.thaumicrekindled.staff.named", "and called a staff");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theBenchPricesAWandByItsParts(GameTestHelper helper) {
        ItemStack gold = new ItemStack(ModItems.WAND_CAPS.get("gold").get());
        CraftingInput greatwood = CraftingInput.of(3, 3, List.of(ItemStack.EMPTY, ItemStack.EMPTY, gold,
                ItemStack.EMPTY, new ItemStack(ModItems.WAND_RODS.get("greatwood").get()), ItemStack.EMPTY,
                gold, ItemStack.EMPTY, ItemStack.EMPTY));
        helper.assertValueEqual(ArcaneWandRecipe.INSTANCE.cost(greatwood).get(ModAspects.ORDER), 9,
                "gold on greatwood asks three times three");

        ItemStack iron = new ItemStack(ModItems.WAND_CAPS.get("iron").get());
        CraftingInput plain = CraftingInput.of(3, 3, List.of(ItemStack.EMPTY, ItemStack.EMPTY, iron,
                ItemStack.EMPTY, new ItemStack(net.minecraft.world.item.Items.STICK), ItemStack.EMPTY,
                iron, ItemStack.EMPTY, ItemStack.EMPTY));
        helper.assertFalse(ArcaneWandRecipe.INSTANCE.matches(plain, helper.getLevel()),
                "the iron-capped stick is the crafting table's");

        helper.assertValueEqual(ArcaneWandRecipe.INSTANCE.research(greatwood),
                List.of(ThaumicRekindled.id("cap_gold"), ThaumicRekindled.id("rod_greatwood")),
                "gold on greatwood wants both researched");
        CraftingInput ironOnGreatwood = CraftingInput.of(3, 3, List.of(ItemStack.EMPTY, ItemStack.EMPTY, iron,
                ItemStack.EMPTY, new ItemStack(ModItems.WAND_RODS.get("greatwood").get()), ItemStack.EMPTY,
                iron, ItemStack.EMPTY, ItemStack.EMPTY));
        helper.assertValueEqual(ArcaneWandRecipe.INSTANCE.research(ironOnGreatwood),
                List.of(ThaumicRekindled.id("rod_greatwood")), "iron caps are known from the start");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aStaffHitsHarder(GameTestHelper helper) {
        double[] added = new double[1];
        staff().getAttributeModifiers().forEach(net.minecraft.world.entity.EquipmentSlot.MAINHAND,
                (attribute, modifier) -> {
                    if (attribute.is(Attributes.ATTACK_DAMAGE)) {
                        added[0] += modifier.amount();
                    }
                });
        helper.assertValueEqual(added[0], 6.0, "a staff adds six to a blow");
        helper.assertTrue(WandItem.of(ModWandParts.GREATWOOD, ModWandParts.GOLD).getAttributeModifiers()
                .modifiers().isEmpty(), "a wand adds nothing");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aStaffPaysWhatAWandPays(GameTestHelper helper) {
        Player bearer = helper.makeMockPlayer(GameType.SURVIVAL);
        AspectList price = AspectList.of(ModAspects.FIRE, 10 * WandItem.FINE);
        ItemStack wand = WandItem.brimming(WandItem.of(ModWandParts.GREATWOOD, ModWandParts.GOLD));
        ItemStack staff = WandItem.brimming(staff());
        WandItem item = (WandItem) ModItems.WAND.get();
        item.take(wand, price, bearer, VisHolder.Spending.WORKING);
        item.take(staff, price, bearer, VisHolder.Spending.WORKING);

        helper.assertValueEqual(50 - item.held(wand, ModAspects.FIRE), 10, "the wand pays ten");
        helper.assertValueEqual(125 - item.held(staff, ModAspects.FIRE), 10, "and so does the staff");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aStaffMakesAWorkbenchButStaysInHand(GameTestHelper helper) {
        Player bearer = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos at = new BlockPos(2, 2, 2);
        helper.setBlock(at, ModBlocks.WOODEN_TABLE.get());
        bearer.setItemInHand(InteractionHand.MAIN_HAND, staff());
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(at)), Direction.UP,
                helper.absolutePos(at), false);
        helper.getBlockState(at).useItemOn(bearer.getMainHandItem(), helper.getLevel(), bearer,
                InteractionHand.MAIN_HAND, hit);
        // original BlockTable.onWandRightClick: a staff is never set in the workbench
        helper.assertBlockPresent(ModBlocks.ARCANE_WORKBENCH.get(), at);
        helper.assertFalse(bearer.getMainHandItem().isEmpty(), "the staff stays in hand");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void thePrimalStaffIsPotentAndMakesEveryPrimal(GameTestHelper helper) {
        ItemStack primal = WandItem.of(ModWandParts.PRIMAL_STAFF, ModWandParts.GOLD);
        WandItem.setFocus(primal, new ItemStack(ModItems.FOCI.get("shock").get()));
        ItemStack plain = WandItem.of(ModWandParts.SILVERWOOD_STAFF, ModWandParts.GOLD);
        WandItem.setFocus(plain, new ItemStack(ModItems.FOCI.get("shock").get()));
        helper.assertValueEqual(Casting.worked(primal, FocusUpgrade.POTENCY), 1, "one step of potency for free");
        helper.assertValueEqual(Casting.worked(plain, FocusUpgrade.POTENCY), 0, "which no other staff gives");

        Player bearer = helper.makeMockPlayer(GameType.SURVIVAL);
        WandItem item = (WandItem) ModItems.WAND.get();
        for (int i = 0; i < 60; i++) {
            item.inventoryTick(primal, helper.getLevel(), bearer, 0, false);
        }
        int kinds = 0;
        for (var aspect : ModAspects.primals()) {
            if (item.held(primal, aspect) > 0) {
                kinds++;
            }
        }
        helper.assertTrue(kinds > 1, "it should make more than one primal, made " + kinds);
        helper.succeed();
    }
}
