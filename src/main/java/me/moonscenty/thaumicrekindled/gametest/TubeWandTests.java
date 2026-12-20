package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.BellowsBlock;
import me.moonscenty.thaumicrekindled.block.entity.AlembicBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.BufferTubeBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.TubeBlockEntity;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class TubeWandTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos START = new BlockPos(2, 1, 2);

    private static JarBlockEntity sink(GameTestHelper helper, BlockPos lastTube) {
        helper.setBlock(lastTube.below(), ModBlocks.JAR.get());
        return (JarBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(lastTube.below()));
    }

    private static AlembicBlockEntity alembic(GameTestHelper helper, BlockPos at, int water) {
        helper.setBlock(at, ModBlocks.ALEMBIC.get());
        AlembicBlockEntity alembic = (AlembicBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
        for (int one = 0; one < water; one++) {
            alembic.accept(ModAspects.WATER);
        }
        return alembic;
    }

    private static <T> T entity(GameTestHelper helper, BlockPos at) {
        @SuppressWarnings("unchecked")
        T found = (T) helper.getLevel().getBlockEntity(helper.absolutePos(at));
        return found;
    }

    private static void run(GameTestHelper helper, BlockPos at, int ticks) {
        Ticking.run(helper, ticks);
    }

    private static void wandOn(GameTestHelper helper, Player player, BlockPos at, Direction arm) {
        BlockPos where = helper.absolutePos(at);
        player.setItemInHand(InteractionHand.MAIN_HAND, WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.GOLD));
        Vec3 hit = Vec3.atCenterOf(where).add(arm.getStepX() * 0.35, arm.getStepY() * 0.35, arm.getStepZ() * 0.35);
        helper.getLevel().getBlockState(where).useItemOn(player.getMainHandItem(), helper.getLevel(), player,
                InteractionHand.MAIN_HAND, new BlockHitResult(hit, arm, where, false));
    }

    @GameTest(template = TEMPLATE)
    public static void aWandShutsAJoint(GameTestHelper helper) {
        AlembicBlockEntity from = alembic(helper, START, 6);
        helper.setBlock(START.east(), ModBlocks.TUBE.get());
        helper.setBlock(START.east(2), ModBlocks.TUBE.get());
        JarBlockEntity to = sink(helper, START.east(2));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        wandOn(helper, player, START.east(), Direction.EAST);
        helper.assertTrue(isShut(helper, START.east(), Direction.EAST), "the side clicked is shut");
        helper.assertTrue(isShut(helper, START.east(2), Direction.WEST), "and so is the far end of the joint");
        run(helper, START.east(2), 60);
        helper.assertTrue(to.amount() == 0, "nothing gets through a shut joint");

        wandOn(helper, player, START.east(), Direction.EAST);
        helper.assertTrue(!isShut(helper, START.east(2), Direction.WEST), "a second click opens it again");
        run(helper, START.east(2), 60);
        helper.assertTrue(to.amount() > 0, "and then it carries");
        int carried = helper.<TubeBlockEntity>getBlockEntity(START.east()).essentiaAmount(null)
                + helper.<TubeBlockEntity>getBlockEntity(START.east(2)).essentiaAmount(null);
        helper.assertValueEqual(from.amount() + carried + to.amount(), 6, "nothing was made or lost");
        helper.succeed();
    }

    private static boolean isShut(GameTestHelper helper, BlockPos at, Direction side) {
        return helper.<TubeBlockEntity>getBlockEntity(at).shut(side);
    }

    @GameTest(template = TEMPLATE)
    public static void theMiddleIsNoArm(GameTestHelper helper) {
        alembic(helper, START, 1);
        helper.setBlock(START.east(), ModBlocks.TUBE.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos where = helper.absolutePos(START.east());
        player.setItemInHand(InteractionHand.MAIN_HAND, WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.GOLD));
        helper.getLevel().getBlockState(where).useItemOn(player.getMainHandItem(), helper.getLevel(), player,
                InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(where), Direction.UP, where, false));
        for (Direction side : Direction.values()) {
            helper.assertTrue(!isShut(helper, START.east(), side), "nothing was shut");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aCrouchingWandChokesABuffer(GameTestHelper helper) {
        alembic(helper, START, 6);
        helper.setBlock(START.east(), ModBlocks.TUBE_BUFFER.get());
        BufferTubeBlockEntity buffer = entity(helper, START.east());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);

        wandOn(helper, player, START.east(), Direction.WEST);
        helper.assertValueEqual(buffer.choked(Direction.WEST), 1, "once is choked");
        helper.assertTrue(!buffer.shut(Direction.WEST), "which is not shut");
        wandOn(helper, player, START.east(), Direction.WEST);
        helper.assertValueEqual(buffer.choked(Direction.WEST), 2, "twice is shut");
        run(helper, START.east(), 60);
        helper.assertTrue(buffer.held().isEmpty(), "and fills nothing that way");

        wandOn(helper, player, START.east(), Direction.WEST);
        helper.assertValueEqual(buffer.choked(Direction.WEST), 0, "three times round is open again");
        run(helper, START.east(), 60);
        helper.assertTrue(!buffer.held().isEmpty(), "and it fills");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void bellowsHurryABuffer(GameTestHelper helper) {
        alembic(helper, START, 8);
        helper.setBlock(START.east(), ModBlocks.TUBE_BUFFER.get());
        helper.setBlock(START.east().north(), ModBlocks.BELLOWS.get().defaultBlockState()
                .setValue(BellowsBlock.FACING, Direction.SOUTH));
        BufferTubeBlockEntity buffer = entity(helper, START.east());

        // original TileTubeBuffer: bellows only raise the pull, 32 each, on sides not choked
        run(helper, START.east(), 1);
        helper.assertValueEqual(buffer.suctionAmount(Direction.WEST), 32, "one bellows pulls at 32");

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        wandOn(helper, player, START.east(), Direction.WEST);
        helper.assertValueEqual(buffer.suctionAmount(Direction.WEST), 1, "choked, back to 1");
        helper.assertValueEqual(buffer.suctionAmount(Direction.EAST), 32, "the other sides keep it");
        wandOn(helper, player, START.east(), Direction.WEST);
        helper.assertValueEqual(buffer.suctionAmount(Direction.WEST), 0, "shut, nothing");
        int held = buffer.held().total();
        run(helper, START.east(), 11);
        helper.assertValueEqual(buffer.held().total(), held, "and nothing comes in that way");
        helper.succeed();
    }
}
