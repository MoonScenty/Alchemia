package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.enchantment.ModEnchantments;
import me.moonscenty.thaumicrekindled.enchantment.Repair;
import me.moonscenty.thaumicrekindled.entity.PechTrades;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class RepairTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void repairGoesOnThaumaturgicalGearAlone(GameTestHelper helper) {
        var enchantments = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var repair = enchantments.getHolderOrThrow(ModEnchantments.REPAIR);
        helper.assertValueEqual(repair.value().getMaxLevel(), 2, "two levels");
        helper.assertTrue(repair.value().canEnchant(new ItemStack(ModItems.METAL_TOOLS.get("thaumium_pickaxe").get())),
                "on an thaumium pickaxe");
        helper.assertTrue(repair.value().canEnchant(new ItemStack(ModItems.GOGGLES.get())), "on the goggles");
        helper.assertFalse(repair.value().canEnchant(new ItemStack(Items.IRON_PICKAXE)), "not on an iron pickaxe");
        helper.assertFalse(Enchantment.areCompatible(repair, enchantments.getHolderOrThrow(Enchantments.UNBREAKING)),
                "not with unbreaking");

        boolean sold = PechTrades.list(1).stream().map(lot -> lot.makes().apply(helper.getLevel()))
                .anyMatch(stack -> stack.is(Items.ENCHANTED_BOOK) && stack.get(DataComponents.STORED_ENCHANTMENTS) != null
                        && stack.get(DataComponents.STORED_ENCHANTMENTS).getLevel(repair) == 1);
        helper.assertTrue(sold, "a mage pech sells the book");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void repairIsPaidOutOfACarriedWand(GameTestHelper helper) {
        var repair = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(ModEnchantments.REPAIR);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        ItemStack pick = new ItemStack(ModItems.METAL_TOOLS.get("thaumium_pickaxe").get());
        pick.setDamageValue(10);
        ItemStack wand = me.moonscenty.thaumicrekindled.item.WandItem.brimming(me.moonscenty.thaumicrekindled.item.WandItem.of(
                me.moonscenty.thaumicrekindled.registry.ModWandParts.GREATWOOD, me.moonscenty.thaumicrekindled.registry.ModWandParts.GOLD));
        player.getInventory().setItem(5, wand);
        helper.assertFalse(Repair.mend(pick, player), "nothing without the enchantment");

        ItemEnchantments.Mutable enchants = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        enchants.set(repair, 2);
        pick.set(DataComponents.ENCHANTMENTS, enchants.toImmutable());
        var cost = Repair.cost(pick, 2);
        helper.assertFalse(cost.isEmpty(), "the pickaxe has a price");
        var before = wand.get(me.moonscenty.thaumicrekindled.registry.ModDataComponents.VIS.get());
        helper.assertTrue(Repair.mend(pick, player), "mends");
        helper.assertValueEqual(pick.getDamageValue(), 8, "two points at level two");
        var after = wand.get(me.moonscenty.thaumicrekindled.registry.ModDataComponents.VIS.get());
        for (var aspect : cost.sortedByName()) {
            helper.assertValueEqual(before.get(aspect) - after.get(aspect), cost.get(aspect),
                    "paid out of the wand: " + aspect.value().tag());
        }
        helper.succeed();
    }
}
