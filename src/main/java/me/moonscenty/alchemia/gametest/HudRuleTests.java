package me.moonscenty.alchemia.gametest;



import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.item.ThaumostaticHarnessItem;
import me.moonscenty.alchemia.registry.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Alchemia.MODID)
@PrefixGameTestTemplate(false)
public class HudRuleTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void chargeLevelsReadAsTheOriginal(GameTestHelper helper) {
        ItemStack harness = new ItemStack(ModItems.THAUMOSTATIC_HARNESS.get());
        ThaumostaticHarnessItem.setFuel(harness, ThaumostaticHarnessItem.FUEL_MAX / 4);
        helper.assertTrue(Math.abs(((ThaumostaticHarnessItem) harness.getItem()).chargeLevel(harness) - 0.25F) < 0.001F,
                "a quarter tank");
        ItemStack wand = new ItemStack(ModItems.WAND.get());
        helper.assertFalse(wand.getItem() instanceof me.moonscenty.alchemia.item.Rechargeable, "wands show no meter");
        helper.succeed();
    }
}
