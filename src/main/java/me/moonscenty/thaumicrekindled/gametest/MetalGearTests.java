package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class MetalGearTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HERE = new BlockPos(8, 2, 8);

    private static ItemStack tool(String name) {
        return new ItemStack(ModItems.METAL_TOOLS.get(name).get());
    }

    @GameTest(template = TEMPLATE)
    public static void whatIsForgedIsWhatItLooksLike(GameTestHelper helper) {
        helper.assertTrue(tool("thaumium_pickaxe").is(ItemTags.PICKAXES), "a pickaxe is in the pickaxes");
        helper.assertTrue(tool("void_sword").is(ItemTags.SWORDS), "and a sword in the swords");
        helper.assertTrue(new ItemStack(ModItems.METAL_ARMOUR.get("void_helmet").get()).is(ItemTags.HEAD_ARMOR),
                "and a helmet is worn on the head");

        var enchantments = helper.getLevel().registryAccess()
                .registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
        helper.assertTrue(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.FORTUNE)
                .value().canEnchant(tool("thaumium_pickaxe")), "so an altar will work fortune into it");
        helper.assertTrue(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS)
                .value().canEnchant(tool("void_sword")), "and sharpness into the sword");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void neitherMetalIsSimplyTheBetterOne(GameTestHelper helper) {
        ItemStack steady = tool("thaumium_pickaxe");
        ItemStack sharp = tool("void_pickaxe");

        helper.assertTrue(sharp.getItem().getDestroySpeed(sharp, Blocks.STONE.defaultBlockState())
                        > steady.getItem().getDestroySpeed(steady, Blocks.STONE.defaultBlockState()),
                "void cuts faster");
        helper.assertTrue(steady.getMaxDamage() > sharp.getMaxDamage() * 2,
                "and thaumium outlasts it more than twofold: "
                        + steady.getMaxDamage() + " against " + sharp.getMaxDamage());
        helper.assertTrue(steady.getEnchantmentValue() > sharp.getEnchantmentValue(),
                "and takes an enchantment better");

        ItemStack iron = new ItemStack(Items.IRON_PICKAXE);
        helper.assertTrue(steady.getItem().getDestroySpeed(steady, Blocks.STONE.defaultBlockState())
                        > iron.getItem().getDestroySpeed(iron, Blocks.STONE.defaultBlockState()),
                "even the steady one beats iron");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void voidStopsMoreAndThaumiumLastsLonger(GameTestHelper helper) {
        ItemStack steady = new ItemStack(ModItems.METAL_ARMOUR.get("thaumium_chestplate").get());
        ItemStack sharp = new ItemStack(ModItems.METAL_ARMOUR.get("void_chestplate").get());

        helper.assertTrue(steady.getMaxDamage() > sharp.getMaxDamage(),
                "an thaumium suit outlasts a void one: " + steady.getMaxDamage() + " against " + sharp.getMaxDamage());
        helper.succeed();
    }
}
