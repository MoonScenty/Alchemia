package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.entity.Wisp;
import me.moonscenty.thaumicrekindled.item.WispyEssenceItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class WispAndPechTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos MIDDLE = new BlockPos(8, 6, 8);

    @GameTest(template = TEMPLATE)
    public static void aWispTakesAnAspect(GameTestHelper helper) {
        Wisp wisp = helper.spawn(ModEntities.WISP.get(), MIDDLE);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(wisp.aspect() != null, "it has an aspect");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void aWispLeavesItsEssence(GameTestHelper helper) {
        Wisp wisp = helper.spawn(ModEntities.WISP.get(), MIDDLE);
        wisp.setAspect(ModAspects.FIRE);
        var scanned = Aspects.of(wisp);
        helper.assertValueEqual(scanned.get(ModAspects.FIRE), 2, "two of fire to a scan");
        helper.assertValueEqual(scanned.get(ModAspects.MAGIC), 1, "and a little praecantatio");
        wisp.kill();
        var left = helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(4)).stream()
                .map(ItemEntity::getItem).filter(stack -> stack.is(ModItems.WISPY_ESSENCE.get())).findFirst();
        helper.assertTrue(left.isPresent(), "it left its essence");
        helper.assertTrue(WispyEssenceItem.inside(left.get()).filter(aspect -> aspect.is(ModAspects.FIRE.getKey()))
                .isPresent(), "of fire");
        var worth = Aspects.of(left.get());
        helper.assertValueEqual(worth.get(ModAspects.FIRE), 2, "worth two of fire");
        helper.assertValueEqual(worth.get(ModAspects.AURA), 2, "and auram");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 300)
    public static void aWispZapsWhatItTakesAgainst(GameTestHelper helper) {
        Wisp wisp = helper.spawn(ModEntities.WISP.get(), MIDDLE);
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, MIDDLE.offset(3, -4, 0));
        wisp.hurt(helper.getLevel().damageSources().mobAttack(pig), 0.0F);
        float full = pig.getHealth();
        helper.runAfterDelay(200, () -> {
            helper.assertTrue(pig.getHealth() < full, "the pig has been zapped (wisp at "
                    + helper.relativePos(wisp.blockPosition()) + ", sight " + wisp.hasLineOfSight(pig) + ")");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void aWispIsNotFireproof(GameTestHelper helper) {
        helper.assertFalse(ModEntities.WISP.get().fireImmune(), "the original's wisp burns");
        helper.succeed();
    }

    private static me.moonscenty.thaumicrekindled.entity.Pech pech(GameTestHelper helper, BlockPos at) {
        helper.setBlock(at.below(), net.minecraft.world.level.block.Blocks.STONE);
        return helper.spawnWithNoFreeWill(ModEntities.PECH.get(), at);
    }

    @GameTest(template = TEMPLATE)
    public static void aPechIsWonOverWithEmeralds(GameTestHelper helper) {
        var pech = pech(helper, new BlockPos(4, 2, 4));
        helper.assertTrue(pech.wants(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD)),
                "a wild pech wants an emerald");
        int offered = 0;
        while (!pech.isTamed() && offered < 60) {
            var emeralds = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD, 3);
            var left = pech.take(emeralds);
            helper.assertValueEqual(left.getCount(), 2, "it eats one at a time");
            offered++;
        }
        helper.assertTrue(pech.isTamed(), "and in the end takes to whoever keeps feeding it");
        var dirt = pech.take(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIRT, 10));
        helper.assertTrue(dirt.isEmpty(), "dirt goes in its pack");
        helper.assertTrue(pech.pack().stream().anyMatch(stack -> stack.is(net.minecraft.world.item.Items.DIRT)
                && stack.getCount() == 10), "all ten");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void hittingAPechAngersTheOthers(GameTestHelper helper) {
        var struck = pech(helper, new BlockPos(4, 2, 4));
        var fellow = pech(helper, new BlockPos(8, 2, 8));
        fellow.setTamed(true);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        struck.hurt(helper.getLevel().damageSources().playerAttack(player), 1.0F);
        helper.assertTrue(struck.getAnger() > 0 && fellow.getAnger() > 0, "both are angry");
        helper.assertFalse(fellow.isTamed(), "and no friend of anybody's");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPechTradesForAnEmerald(GameTestHelper helper) {
        var pech = pech(helper, new BlockPos(4, 2, 4));
        pech.setTamed(true);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.moveTo(pech.position());
        var menu = new me.moonscenty.thaumicrekindled.menu.PechMenu(1, player.getInventory(), pech);
        menu.getSlot(me.moonscenty.thaumicrekindled.menu.PechMenu.OFFER).set(
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD, 2));
        helper.assertTrue(menu.canRoll(), "an emerald can be rolled for");
        menu.clickMenuButton(player, me.moonscenty.thaumicrekindled.menu.PechMenu.ROLL);
        helper.assertValueEqual(menu.getSlot(me.moonscenty.thaumicrekindled.menu.PechMenu.OFFER).getItem().getCount(), 1,
                "one emerald was spent");
        boolean paid = false;
        for (int slot = 1; slot <= me.moonscenty.thaumicrekindled.menu.PechMenu.GIVEN; slot++) {
            paid |= menu.getSlot(slot).hasItem();
        }
        helper.assertTrue(paid, "and something came back");
        helper.assertFalse(menu.canRoll(), "and nothing more until that is taken");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void everyLotHasSomething(GameTestHelper helper) {
        RandomSource random = RandomSource.create(4L);
        for (int kind = 0; kind < 3; kind++) {
            for (int worth = 1; worth <= 5; worth++) {
                helper.assertFalse(me.moonscenty.thaumicrekindled.entity.PechTrades.lot(helper.getLevel(), kind, worth, random)
                        .isEmpty(), "kind " + kind + " worth " + worth);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPechLeavesItsPack(GameTestHelper helper) {
        var pech = pech(helper, new BlockPos(4, 2, 4));
        pech.setKind(me.moonscenty.thaumicrekindled.entity.Pech.MAGE);
        helper.assertValueEqual(Aspects.of(pech).get(ModAspects.WEAPON), 2, "a mage fights");
        helper.assertValueEqual(Aspects.of(pech).get(ModAspects.MAN), 2, "as well as being a pech");
        for (int slot = 0; slot < pech.pack().size(); slot++) {
            pech.pack().set(slot, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_NUGGET));
        }
        pech.kill();
        long nuggets = helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(4)).stream()
                .filter(item -> item.getItem().is(net.minecraft.world.item.Items.GOLD_NUGGET)).count();
        helper.assertTrue(nuggets > 0, "it left what it carried");
        helper.succeed();
    }
}
