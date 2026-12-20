package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.block.CrucibleBlock;
import me.moonscenty.thaumicrekindled.block.entity.CrucibleBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class CrucibleTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);

    private static CrucibleBlockEntity lit(GameTestHelper helper) {
        helper.setBlock(WHERE.below(), Blocks.LAVA);
        helper.setBlock(WHERE, ModBlocks.CRUCIBLE.get());
        CrucibleBlockEntity crucible =
                (CrucibleBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(WHERE));
        crucible.fill();
        BlockPos at = helper.absolutePos(WHERE);
        for (int tick = 0; tick < 220; tick++) {
            CrucibleBlockEntity.tick(helper.getLevel(), at, helper.getLevel().getBlockState(at), crucible);
        }
        return crucible;
    }

    private static void drop(GameTestHelper helper, ItemStack stack) {
        var where = helper.absolutePos(WHERE).getCenter();
        ItemEntity item = new ItemEntity(helper.getLevel(), where.x, where.y, where.z, stack);
        item.setDeltaMovement(0, 0, 0);
        helper.getLevel().addFreshEntity(item);
    }

    private static void run(GameTestHelper helper, CrucibleBlockEntity crucible, int times) {
        BlockPos at = helper.absolutePos(WHERE);
        for (int tick = 0; tick < times; tick++) {
            CrucibleBlockEntity.tick(helper.getLevel(), at, helper.getLevel().getBlockState(at), crucible);
        }
    }

    @GameTest(template = TEMPLATE)
    public static void aCrouchingWandPoursThePotOut(GameTestHelper helper) {
        CrucibleBlockEntity crucible = lit(helper);
        drop(helper, new ItemStack(Items.IRON_INGOT, 3));
        run(helper, crucible, 1);
        helper.assertFalse(crucible.dissolved().isEmpty(), "the iron came apart");
        net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        ItemStack wand = new ItemStack(me.moonscenty.thaumicrekindled.registry.ModItems.WAND.get());
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, wand);
        BlockPos at = helper.absolutePos(WHERE);
        wand.useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(at.getCenter(), net.minecraft.core.Direction.UP, at, false)));
        helper.assertValueEqual(crucible.water(), 0, "the water is gone");
        helper.assertTrue(crucible.dissolved().isEmpty(), "and all that was in it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aColdPotDoesNothing(GameTestHelper helper) {
        helper.setBlock(WHERE, ModBlocks.CRUCIBLE.get());
        CrucibleBlockEntity crucible =
                (CrucibleBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(WHERE));
        crucible.fill();
        drop(helper, new ItemStack(Items.IRON_INGOT, 4));
        run(helper, crucible, 40);

        helper.assertTrue(crucible.dissolved().isEmpty(), "nothing came apart in cold water");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void itTakesThingsApart(GameTestHelper helper) {
        CrucibleBlockEntity crucible = lit(helper);
        helper.assertTrue(crucible.working(), "the pot came up to heat");

        drop(helper, new ItemStack(Items.IRON_INGOT, 3));
        run(helper, crucible, 1);
        helper.assertValueEqual(crucible.dissolved().total(), 3 * Aspects.of(new ItemStack(Items.IRON_INGOT)).total(),
                "all three ingots came apart together, as the original took a stack");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void whatRunsOverFoulsTheAir(GameTestHelper helper) {
        CrucibleBlockEntity crucible = lit(helper);
        drop(helper, new ItemStack(Items.IRON_INGOT, 40));
        run(helper, crucible, 1);
        int over = crucible.dissolved().total();
        helper.assertTrue(over > CrucibleBlockEntity.CAPACITY + 1, "it should be over the brim, at " + over);

        run(helper, crucible, 5);
        helper.assertValueEqual(crucible.dissolved().total(), over - 1, "running over loses a point every fifth tick");
        run(helper, crucible, over * 5);
        helper.assertTrue(crucible.dissolved().total() <= CrucibleBlockEntity.CAPACITY,
                "until the pot holds no more than it holds");
        helper.assertTrue(fluxAround(helper), "and what ran over left flux about");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void breakingItLetsTheLotGo(GameTestHelper helper) {
        CrucibleBlockEntity crucible = lit(helper);
        drop(helper, new ItemStack(Items.IRON_INGOT, 20));
        run(helper, crucible, 3);
        helper.assertTrue(crucible.dissolved().total() > 40, "there was plenty in it to lose");

        helper.setBlock(WHERE, Blocks.AIR);
        helper.assertTrue(fluxAround(helper), "half of it came out as flux");
        helper.succeed();
    }

    private static boolean fluxAround(GameTestHelper helper) {
        for (BlockPos near : BlockPos.betweenClosed(WHERE.offset(-1, -1, -1), WHERE.offset(1, 1, 1))) {
            if (helper.getBlockState(near).is(ModBlocks.FLUX_GOO.get())
                    || helper.getBlockState(near).is(ModBlocks.FLUX_GAS.get())) {
                return true;
            }
        }
        return false;
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void aLittleWaterStillWorksAndTheWorkIsLeftBe(GameTestHelper helper) {
        helper.setBlock(WHERE.below(), Blocks.LAVA);
        helper.setBlock(WHERE, ModBlocks.CRUCIBLE.get());
        CrucibleBlockEntity crucible =
                (CrucibleBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(WHERE));
        crucible.pour(10, true);
        run(helper, crucible, 220);
        helper.assertTrue(crucible.working(), "ten water is enough to come up to heat");

        Player maker = helper.makeMockPlayer(GameType.SURVIVAL);
        maker.setData(ModAttachments.KNOWLEDGE, PlayerKnowledge.of(maker).withResearch(ThaumicRekindled.id("tallow")));
        helper.assertTrue(crucible.throwIn(new ItemStack(Items.BLAZE_ROD), maker), "a blaze rod goes in by hand");
        helper.assertTrue(crucible.throwIn(new ItemStack(Items.ROTTEN_FLESH), maker), "and so does the flesh");
        helper.assertValueEqual(crucible.water(), 0, "the work drank what water there was");

        helper.runAfterDelay(60, () -> {
            var made = helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(2.0),
                    item -> item.getItem().is(ModItems.TALLOW.get()));
            helper.assertFalse(made.isEmpty(), "the tallow should still be about, not melted back down");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void aHotPotScalds(GameTestHelper helper) {
        CrucibleBlockEntity crucible = lit(helper);
        var zombie = helper.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, WHERE.above(3));
        float whole = zombie.getHealth();
        for (int touch = 0; touch < 9; touch++) {
            crucible.touched(zombie);
        }
        helper.assertValueEqual(zombie.getHealth(), whole, "nine touches are nothing");
        crucible.touched(zombie);
        helper.assertTrue(zombie.getHealth() < whole, "the tenth scalds");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theWaterDarkensWithWhatIsInIt(GameTestHelper helper) {
        CrucibleBlockEntity crucible = lit(helper);
        int plain = crucible.colour();
        drop(helper, new ItemStack(ModItems.SHARDS.get(me.moonscenty.thaumicrekindled.block.CrystalType.FIRE).get()));
        run(helper, crucible, 1);

        helper.assertTrue(crucible.colour() != plain, "the water stopped looking like water");
        helper.assertTrue(helper.getLevel().getBlockState(helper.absolutePos(WHERE))
                .getValue(CrucibleBlock.LEVEL) > 0, "and it is still shown as wet");
        helper.succeed();
    }
}
