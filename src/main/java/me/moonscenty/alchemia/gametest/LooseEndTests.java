package me.moonscenty.alchemia.gametest;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.entity.PechTrades;
import me.moonscenty.alchemia.item.HandMirrorItem;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Alchemia.MODID)
@PrefixGameTestTemplate(false)
public class LooseEndTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void aPechPrizesTheEnchantedApple(GameTestHelper helper) {
        helper.assertValueEqual(PechTrades.value(new ItemStack(Items.ENCHANTED_GOLDEN_APPLE)), 2,
                "an enchanted apple is a golden apple to a pech");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aMirrorNamesItsWorld(GameTestHelper helper) {
        helper.assertValueEqual(((TranslatableContents) HandMirrorItem.where(Level.OVERWORLD).getContents()).getKey(),
                "dimension.minecraft.overworld", "the overworld by name, not by id");
        helper.succeed();
    }
}
