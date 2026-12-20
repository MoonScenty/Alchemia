package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.item.FortressArmourEvents;
import me.moonscenty.thaumicrekindled.item.LootBagItem;
import me.moonscenty.thaumicrekindled.item.PrimalArrowItem;
import me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem;
import me.moonscenty.thaumicrekindled.player.effect.ModEffects;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class GearRuleTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HERE = new BlockPos(8, 2, 8);

    private static Zombie zombie(GameTestHelper helper, BlockPos at) {
        Zombie zombie = EntityType.ZOMBIE.create(helper.getLevel());
        zombie.setData(me.moonscenty.thaumicrekindled.player.ModAttachments.CHAMPION,
                me.moonscenty.thaumicrekindled.entity.Champions.ORDINARY);
        var where = helper.absoluteVec(at.getBottomCenter());
        zombie.moveTo(where.x, where.y, where.z, 0.0F, 0.0F);
        zombie.setNoAi(true);
        helper.getLevel().addFreshEntity(zombie);
        return zombie;
    }

    private static DamageSource magic(GameTestHelper helper) {
        return helper.getLevel().damageSources().magic();
    }

    private static void wearFortress(net.minecraft.world.entity.LivingEntity wearer) {
        wearer.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.FORTRESS.get("fortress_helm").get()));
        wearer.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.FORTRESS.get("fortress_chest").get()));
        wearer.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ModItems.FORTRESS.get("fortress_legs").get()));
    }

    private static void breakWith(GameTestHelper helper, Player player, BlockPos at) {
        BlockPos where = helper.absolutePos(at);
        NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(helper.getLevel(), where, helper.getLevel().getBlockState(where),
                player));
    }

    @GameTest(template = TEMPLATE)
    public static void fortressPlateTurnsMagicAside(GameTestHelper helper) {
        Zombie plated = zombie(helper, HERE);
        wearFortress(plated);
        plated.hurt(magic(helper), 10.0F);
        float lost = plated.getMaxHealth() - plated.getHealth();
        helper.assertTrue(lost > 0.0F && lost < 10.0F, "the plate should take some of the magic, lost " + lost);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aVoidRobeTurnsMagicButNotFire(GameTestHelper helper) {
        Zombie robed = zombie(helper, HERE);
        robed.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.ROBES.get("void_robe_chest").get()));
        helper.assertTrue(FortressArmourEvents.throughBypass(robed, magic(helper)) > 0.0F, "magic is turned");
        helper.assertValueEqual(FortressArmourEvents.throughBypass(robed, helper.getLevel().damageSources().onFire()), 0.0F,
                "burning is not");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theZephyrSwordStrikesWhatStandsAbout(GameTestHelper helper) {
        Zombie struck = zombie(helper, HERE);
        Zombie beside = zombie(helper, HERE.east());
        float whole = beside.getHealth();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND,
                new ItemStack(ModItems.ELEMENTAL_TOOLS.get("elemental_sword").get()));
        CommonHooks.onPlayerAttackTarget(player, struck);
        helper.assertTrue(beside.getHealth() < whole, "the one beside should be struck too");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theStreamAxeFellsFromTheFarEnd(GameTestHelper helper) {
        for (int up = 0; up < 5; up++) {
            helper.setBlock(HERE.above(up), Blocks.OAK_LOG);
        }
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND,
                new ItemStack(ModItems.ELEMENTAL_TOOLS.get("elemental_axe").get()));
        BlockPos where = helper.absolutePos(HERE);
        BlockEvent.BreakEvent event = new BlockEvent.BreakEvent(helper.getLevel(), where,
                helper.getLevel().getBlockState(where), player);
        NeoForge.EVENT_BUS.post(event);
        helper.assertTrue(event.isCanceled(), "the struck log stays");
        helper.assertBlockPresent(Blocks.OAK_LOG, HERE);
        helper.assertBlockPresent(Blocks.OAK_LOG, HERE.above(3));
        helper.assertBlockPresent(Blocks.AIR, HERE.above(4));
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(me.moonscenty.thaumicrekindled.entity.FollowingItem.class,
                helper.getBounds().inflate(2.0)).stream().anyMatch(item -> item.getItem().is(Items.OAK_LOG)),
                "and the top one flies to the feller");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void primalArrowsAreNotSavedByInfinity(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack bow = new ItemStack(Items.BOW);
        bow.enchant(helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                .getHolderOrThrow(Enchantments.INFINITY), 1);
        var arrows = new ItemStack(ModItems.PRIMAL_ARROWS.values().iterator().next().get());
        for (int i = 0; i < 200; i++) {
            helper.assertFalse(((PrimalArrowItem) arrows.getItem()).isInfinite(arrows, bow, player), "never saved");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aHoveringWearerDigsAsIfGrounded(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setOnGround(false);
        var stone = Blocks.STONE.defaultBlockState();
        ItemStack harness = new ItemStack(ModItems.THAUMOSTATIC_HARNESS.get());
        ThaumostaticHarnessItem.setJar(harness, HarnessTests.energyJar(1));
        player.setItemSlot(EquipmentSlot.CHEST, harness);
        float idle = player.getDigSpeed(stone, helper.absolutePos(HERE));
        harness.set(ModDataComponents.HOVERING.get(), true);
        float hovering = player.getDigSpeed(stone, helper.absolutePos(HERE));
        helper.assertTrue(Math.abs(hovering - idle * 5.0F) < 0.001F, "five times, got " + idle + " then " + hovering);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void heldTaintEatsAwayAtItsCarrier(GameTestHelper helper) {
        Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, HERE);
        ItemStack goo = new ItemStack(ModItems.TAINTED_GOO.get(), 64);
        for (int i = 0; i < 5000 && !cow.hasEffect(ModEffects.TAINT_POISON); i++) {
            goo.inventoryTick(helper.getLevel(), cow, 0, false);
        }
        helper.assertTrue(cow.hasEffect(ModEffects.TAINT_POISON), "the cow should have been tainted");
        helper.assertValueEqual(goo.getCount(), 64, "only a player's stack dissolves");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        for (int i = 0; i < 5000 && goo.getCount() == 64; i++) {
            player.removeEffect(ModEffects.TAINT_POISON);
            goo.inventoryTick(helper.getLevel(), player, 0, false);
        }
        helper.assertValueEqual(goo.getCount(), 63, "and it loses one");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void richBagsSometimesHoldGear(GameTestHelper helper) {
        boolean gear = false;
        for (int i = 0; i < 4000 && !gear; i++) {
            ItemStack thing = LootBagItem.loot(helper.getLevel(), 2, helper.getLevel().random);
            gear = thing.getItem() instanceof ArmorItem || thing.is(Items.IRON_AXE);
        }
        helper.assertTrue(gear, "one roll in twenty should be gear");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void commonBagsNeverHoldGear(GameTestHelper helper) {
        for (int i = 0; i < 2000; i++) {
            helper.assertFalse(LootBagItem.loot(helper.getLevel(), 0, helper.getLevel().random).getItem() instanceof ArmorItem,
                    "no gear in a common bag");
        }
        helper.succeed();
    }
}
