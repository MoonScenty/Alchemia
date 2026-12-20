package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.item.bauble.VisAmuletItem;
import me.moonscenty.thaumicrekindled.crafting.InfusionInput;
import me.moonscenty.thaumicrekindled.crafting.InfusionRecipe;
import me.moonscenty.thaumicrekindled.crafting.ModRecipes;
import me.moonscenty.thaumicrekindled.item.VisDiscount;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.item.bauble.RunicGear;
import me.moonscenty.thaumicrekindled.item.bauble.RunicShield;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class BaubleTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static void wear(Player player, String slot, ItemStack bauble) {
        CuriosApi.getCuriosInventory(player).orElseThrow().getStacksHandler(slot).orElseThrow().getStacks()
                .setStackInSlot(0, bauble);
    }

    @GameTest(template = TEMPLATE)
    public static void aPlayerHasBaubleSlots(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        var curios = CuriosApi.getCuriosInventory(player).orElseThrow();
        helper.assertTrue(curios.getStacksHandler("necklace").isPresent(), "an amulet's slot");
        helper.assertTrue(curios.getStacksHandler("ring").map(ring -> ring.getSlots() >= 2).orElse(false),
                "two rings'");
        helper.assertTrue(curios.getStacksHandler("belt").isPresent(), "and a belt's");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void runicGearHoldsUpAShield(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(helper.absoluteVec(new BlockPos(4, 2, 4).getBottomCenter()));
        // the shield is paid for out of a carried wand
        player.getInventory().setItem(0, WandItem.brimming(WandItem.of(ModWandParts.GREATWOOD, ModWandParts.GOLD)));
        wear(player, "ring", new ItemStack(ModItems.RUNIC_RING.get()));
        ItemStack chest = new ItemStack(ModItems.ROBES.get("cloth_chest").get());
        chest.set(ModDataComponents.RUNIC_HARDENING.get(), 2);
        player.setItemSlot(EquipmentSlot.CHEST, chest);
        RunicShield.markDirty(player);
        RunicShield.tick(player);
        helper.assertValueEqual(RunicShield.most(player), 7, "a ring of five and a robe hardened twice");
        helper.succeedWhen(() -> {
            RunicShield.tick(player);
            helper.assertTrue(RunicShield.charge(player) >= 1, "a point of shield came back");
            helper.assertValueEqual(player.getAbsorptionAmount(), 0.0F, "kept apart from golden hearts");
        });
    }

    @GameTest(template = TEMPLATE)
    public static void anApprenticesRingKnowsItsPrimal(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        wear(player, "ring", new ItemStack(ModItems.APPRENTICE_RINGS.get("fire").get()));
        helper.assertValueEqual(VisDiscount.worn(player, ModAspects.FIRE), 1, "one off fire");
        helper.assertValueEqual(VisDiscount.worn(player, ModAspects.WATER), 0, "nothing off water");
        helper.assertValueEqual(VisDiscount.worn(player), 0, "nothing off in general");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void augmentationHardensRunicGear(GameTestHelper helper) {
        InfusionRecipe recipe = helper.getLevel().getRecipeManager().byKey(ThaumicRekindled.id("runic_augmentation"))
                .map(holder -> (InfusionRecipe) holder.value()).orElseThrow();
        ItemStack ring = new ItemStack(ModItems.RUNIC_RING.get());
        List<ItemStack> six = new java.util.ArrayList<>(List.of(new ItemStack(Items.DIAMOND)));
        for (int i = 0; i < 6; i++) {
            six.add(new ItemStack(ModItems.SALIS_MUNDUS.get()));
        }
        helper.assertTrue(recipe.matches(new InfusionInput(ring, six), helper.getLevel()),
                "a ring of five wants six salis");
        helper.assertFalse(recipe.matches(new InfusionInput(ring, six.subList(0, 3)), helper.getLevel()),
                "and not two");
        helper.assertValueEqual(recipe.essentiaFor(ring).get(ModAspects.ENERGY), 1024, "and doubles its essentia");
        ItemStack hardened = recipe.assemble(new InfusionInput(ring, six), helper.getLevel().registryAccess());
        helper.assertValueEqual(RunicGear.charge(hardened), 6, "it comes out holding six");
        helper.assertTrue(helper.getLevel().getRecipeManager().getAllRecipesFor(ModRecipes.INFUSION.get()).size() > 0,
                "among the altar's works");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theAmuletFillsTheWandInHand(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.moveTo(helper.absoluteVec(new BlockPos(4, 2, 4).getBottomCenter()));
        ItemStack wand = WandItem.of(ModWandParts.GREATWOOD, ModWandParts.GOLD);
        player.getInventory().setItem(0, wand);
        player.getInventory().selected = 0;
        ItemStack amulet = new ItemStack(ModItems.VIS_AMULET.get());
        VisAmuletItem.add(amulet, ModAspects.AIR, 1000);
        int room = WandItem.room(wand, ModAspects.AIR);
        ModItems.VIS_AMULET.get().curioTick(new SlotContext("necklace", player, 0, false, true), amulet);
        helper.assertValueEqual(WandItem.room(wand, ModAspects.AIR), room - VisAmuletItem.STEP,
                "five hundredths of aer went into the wand");
        helper.assertValueEqual(VisAmuletItem.stored(amulet).get(ModAspects.AIR), 1000 - VisAmuletItem.STEP,
                "out of the amulet");
        helper.assertValueEqual(VisAmuletItem.capacity(amulet), 25000, "which holds two hundred and fifty");
        helper.assertValueEqual(VisAmuletItem.capacity(new ItemStack(ModItems.VIS_STONE.get())), 2500,
                "and the lesser twenty-five");
        helper.succeed();
    }
}
