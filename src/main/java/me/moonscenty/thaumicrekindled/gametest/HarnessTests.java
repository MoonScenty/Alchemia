package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.item.Hover;
import me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem;
import me.moonscenty.thaumicrekindled.item.VisDiscount;
import me.moonscenty.thaumicrekindled.menu.HarnessMenu;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class HarnessTests {
    private static final String TEMPLATE = "empty_32x40x32";

    public static ItemStack energyJar(int points) {
        ItemStack jar = new ItemStack(ModBlocks.JAR.get());
        jar.set(ModDataComponents.CONTENTS.get(), AspectList.of(ModAspects.ENERGY, points));
        return jar;
    }

    @GameTest(template = TEMPLATE)
    public static void harnessFliesOnAJarOfEnergy(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack harness = new ItemStack(ModItems.THAUMOSTATIC_HARNESS.get());
        player.setItemSlot(EquipmentSlot.CHEST, harness);
        Hover.toggle(player);
        helper.assertFalse(ThaumostaticHarnessItem.hovering(harness), "nothing to fly on, it stays off");
        ThaumostaticHarnessItem.setJar(harness, energyJar(2));
        Hover.toggle(player);
        helper.assertTrue(ThaumostaticHarnessItem.hovering(harness), "switched on");
        Hover.tick(new PlayerTickEvent.Post(player));
        helper.assertTrue(player.getAbilities().mayfly, "the wearer may fly");
        for (int tick = 0; tick < ThaumostaticHarnessItem.TICKS_A_POINT; tick++) {
            Hover.tick(new PlayerTickEvent.Post(player));
        }
        helper.assertValueEqual(ThaumostaticHarnessItem.fuel(harness), 1, "a point burnt");
        helper.assertTrue(ThaumostaticHarnessItem.hovering(harness), "still flying on the last point");
        for (int tick = 0; tick <= ThaumostaticHarnessItem.TICKS_A_POINT; tick++) {
            Hover.tick(new PlayerTickEvent.Post(player));
        }
        helper.assertValueEqual(ThaumostaticHarnessItem.fuel(harness), 0, "the jar is dry");
        helper.assertFalse(ThaumostaticHarnessItem.hovering(harness), "dry, it switches off");
        helper.assertFalse(player.getAbilities().mayfly, "flight is taken back");
        helper.assertValueEqual(VisDiscount.worn(player, ModAspects.AIR), 5, "five off air");
        helper.assertValueEqual(VisDiscount.worn(player, ModAspects.FIRE), 2, "two off anything else");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void onlyAJarOfEnergyGoesIn(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack harness = new ItemStack(ModItems.THAUMOSTATIC_HARNESS.get());
        player.getInventory().setItem(0, harness);
        HarnessMenu menu = new HarnessMenu(0, player.getInventory(), 0);
        ItemStack air = new ItemStack(ModBlocks.JAR.get());
        air.set(ModDataComponents.CONTENTS.get(), AspectList.of(ModAspects.AIR, 8));
        helper.assertFalse(menu.getSlot(0).mayPlace(air), "air is no fuel");
        helper.assertFalse(menu.getSlot(0).mayPlace(new ItemStack(ModBlocks.JAR.get())), "nor is an empty jar");
        menu.getSlot(0).set(energyJar(3));
        helper.assertValueEqual(ThaumostaticHarnessItem.fuel(harness), 3, "the jar is kept on the harness");
        menu.getSlot(0).set(ItemStack.EMPTY);
        helper.assertValueEqual(ThaumostaticHarnessItem.fuel(harness), 0, "taken out again");
        helper.succeed();
    }
}
