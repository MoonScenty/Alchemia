package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.OnewayTubeBlock;
import me.moonscenty.thaumicrekindled.block.TubeBlock;
import me.moonscenty.thaumicrekindled.block.ValveTubeBlock;
import me.moonscenty.thaumicrekindled.block.entity.AlembicBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.BufferTubeBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.FilterTubeBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.TubeBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class TubeKindTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos START = new BlockPos(2, 1, 2);
    private static final int TURN = 11;

    private static JarBlockEntity sink(GameTestHelper helper, BlockPos lastTube) {
        helper.setBlock(lastTube.below(), ModBlocks.JAR.get());
        return (JarBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(lastTube.below()));
    }

    private static AlembicBlockEntity alembic(GameTestHelper helper, BlockPos at) {
        helper.setBlock(at, ModBlocks.ALEMBIC.get());
        return (AlembicBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
    }

    private static void pipe(GameTestHelper helper, BlockPos from, Block... lengths) {
        for (int step = 0; step < lengths.length; step++) {
            helper.setBlock(from.east(step), lengths[step]);
        }
    }

    private static void run(GameTestHelper helper, BlockPos at, int ticks) {
        Ticking.run(helper, ticks);
    }

    private static int suction(GameTestHelper helper, BlockPos at) {
        return ((TubeBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at))).suctionAmount(null);
    }

    private static void fill(AlembicBlockEntity vessel, int points) {
        for (int one = 0; one < points; one++) {
            vessel.accept(ModAspects.METAL);
        }
    }

    @GameTest(template = TEMPLATE)
    public static void aShutValveStopsTheRun(GameTestHelper helper) {
        AlembicBlockEntity from = alembic(helper, START);
        pipe(helper, START.east(), ModBlocks.TUBE.get(), ModBlocks.TUBE_VALVE.get(), ModBlocks.TUBE.get());
        JarBlockEntity to = sink(helper, START.east(3));
        fill(from, 4);

        BlockPos valve = START.east(2);
        helper.setBlock(valve, helper.getBlockState(valve).setValue(ValveTubeBlock.OPEN, false));
        run(helper, START.east(3), 4 * TURN);
        helper.assertTrue(to.amount() == 0, "nothing gets past a shut valve");

        helper.setBlock(valve, helper.getBlockState(valve).setValue(ValveTubeBlock.OPEN, true));
        run(helper, START.east(3), 4 * TURN);
        helper.assertTrue(to.amount() > 0, "and it flows again once it is opened");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aValveHandleIsNotASocket(GameTestHelper helper) {
        helper.setBlock(START, ModBlocks.TUBE_VALVE.get().defaultBlockState()
                .setValue(ValveTubeBlock.FACING, Direction.EAST));
        helper.setBlock(START.east(), ModBlocks.TUBE.get());
        helper.setBlock(START.west(), ModBlocks.TUBE.get());

        helper.assertValueEqual(helper.getBlockState(START).getValue(TubeBlock.SIDES.get(Direction.EAST)),
                TubeBlock.Link.NONE, "the valve keeps that side for its handle");
        helper.assertValueEqual(helper.getBlockState(START).getValue(TubeBlock.SIDES.get(Direction.WEST)),
                TubeBlock.Link.TUBE, "and joins on the other side as any pipe would");
        helper.assertValueEqual(helper.getBlockState(START.east())
                        .getValue(TubeBlock.SIDES.get(Direction.WEST)), TubeBlock.Link.NONE,
                "and the pipe against the handle knows better than to reach for it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void redstoneWorksTheValve(GameTestHelper helper) {
        BlockPos valve = START;
        helper.setBlock(valve, ModBlocks.TUBE_VALVE.get());
        helper.assertTrue(helper.getBlockState(valve).getValue(ValveTubeBlock.OPEN), "it is laid open");

        helper.setBlock(valve.above(), Blocks.REDSTONE_BLOCK);
        helper.assertTrue(!helper.getBlockState(valve).getValue(ValveTubeBlock.OPEN), "power shuts it");

        helper.setBlock(valve.above(), Blocks.AIR);
        helper.assertTrue(helper.getBlockState(valve).getValue(ValveTubeBlock.OPEN), "and losing the power opens it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aOneWayCarriesOneWay(GameTestHelper helper) {
        AlembicBlockEntity from = alembic(helper, START);
        pipe(helper, START.east(), ModBlocks.TUBE.get(), ModBlocks.TUBE_ONEWAY.get(), ModBlocks.TUBE.get());
        JarBlockEntity to = sink(helper, START.east(3));
        fill(from, 4);

        BlockPos oneway = START.east(2);
        BlockState against = helper.getBlockState(oneway).setValue(OnewayTubeBlock.FACING, Direction.WEST);
        helper.setBlock(oneway, against);
        run(helper, START.east(3), 4 * TURN);
        helper.assertTrue(to.amount() == 0, "nothing goes against a one-way");

        helper.setBlock(oneway, against.setValue(OnewayTubeBlock.FACING, Direction.EAST));
        run(helper, START.east(3), 4 * TURN);
        helper.assertTrue(to.amount() > 0, "and it flows the way the length points");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aFilterLetsOneAspectBy(GameTestHelper helper) {
        AlembicBlockEntity from = alembic(helper, START);
        pipe(helper, START.east(), ModBlocks.TUBE.get(), ModBlocks.TUBE_FILTER.get(), ModBlocks.TUBE.get());
        JarBlockEntity to = sink(helper, START.east(3));
        fill(from, 4);

        FilterTubeBlockEntity filter = (FilterTubeBlockEntity) helper.getLevel()
                .getBlockEntity(helper.absolutePos(START.east(2)));
        filter.only(ModAspects.FIRE);
        run(helper, START.east(3), 4 * TURN);
        helper.assertTrue(to.amount() == 0, "a filter set to one thing turns everything else back");

        // original: the changed pull vents the run for a while first
        filter.only(ModAspects.METAL);
        run(helper, START.east(3), 20 * TURN);
        helper.assertTrue(to.amount() > 0, "and passes what it was set to");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void twoFiltersThatDisagreePassNothing(GameTestHelper helper) {
        AlembicBlockEntity from = alembic(helper, START);
        pipe(helper, START.east(), ModBlocks.TUBE_FILTER.get(), ModBlocks.TUBE_FILTER.get(), ModBlocks.TUBE.get());
        JarBlockEntity to = sink(helper, START.east(3));
        fill(from, 4);

        ((FilterTubeBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(START.east())))
                .only(ModAspects.METAL);
        ((FilterTubeBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(START.east(2))))
                .only(ModAspects.FIRE);

        run(helper, START.east(3), 4 * TURN);
        helper.assertTrue(to.amount() == 0, "what one lets by the other turns back");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aRestrictHalvesTheFlow(GameTestHelper helper) {
        AlembicBlockEntity from = alembic(helper, START);
        pipe(helper, START.east(), ModBlocks.TUBE.get(), ModBlocks.TUBE_RESTRICT.get(), ModBlocks.TUBE.get());
        JarBlockEntity to = sink(helper, START.east(3));
        fill(from, 10);

        run(helper, START.east(3), 12);
        // original TileTubeRestrict: the jar's 32 reaches 31, is halved to 15, then 14
        helper.assertValueEqual(suction(helper, START.east(3)), 31, "next to the jar");
        helper.assertValueEqual(suction(helper, START.east(2)), 15, "the restrict halves the pull");
        helper.assertValueEqual(suction(helper, START.east()), 14, "and the run past it keeps the lower pull");
        run(helper, START.east(3), 10 * TURN);
        helper.assertTrue(to.amount() > 0, "it still carries");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aBufferFillsItself(GameTestHelper helper) {
        AlembicBlockEntity from = alembic(helper, START);
        // original: a buffer pulls at 1, too weak to draw through a plain tube, so it sits on the vessel
        pipe(helper, START.east(), ModBlocks.TUBE_BUFFER.get());
        fill(from, 12);

        run(helper, START.east(), 12 * TURN);
        BufferTubeBlockEntity buffer = (BufferTubeBlockEntity) helper.getLevel()
                .getBlockEntity(helper.absolutePos(START.east()));
        helper.assertValueEqual(buffer.held().total(), BufferTubeBlockEntity.CAPACITY, "it filled itself and no more");
        helper.assertValueEqual(from.amount(), 12 - BufferTubeBlockEntity.CAPACITY, "and it came out of the vessel");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aBufferGivesItBack(GameTestHelper helper) {
        pipe(helper, START, ModBlocks.TUBE_BUFFER.get(), ModBlocks.TUBE.get());
        JarBlockEntity to = sink(helper, START.east(1));

        BufferTubeBlockEntity buffer = (BufferTubeBlockEntity) helper.getLevel()
                .getBlockEntity(helper.absolutePos(START));
        for (int one = 0; one < 4; one++) {
            buffer.accept(ModAspects.METAL);
        }

        run(helper, START.east(), 4 * TURN);
        helper.assertTrue(to.amount() > 0, "the vessel drew on the buffer");
        int inTube = ((TubeBlockEntity) helper.getBlockEntity(START.east())).essentiaAmount(null);
        helper.assertValueEqual(buffer.held().total() + inTube + to.amount(), 4, "nothing was made or lost");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void twoLabelledJarsOnOneRunMakeItVent(GameTestHelper helper) {
        pipe(helper, START, ModBlocks.TUBE.get(), ModBlocks.TUBE.get(), ModBlocks.TUBE.get());
        sink(helper, START).label(ModAspects.FIRE);
        sink(helper, START.east(2)).label(ModAspects.WATER);

        run(helper, START, 6);
        // original TileTube.checkVenting: pulls for two aspects meet
        boolean any = false;
        for (int step = 0; step < 3; step++) {
            any |= ((TubeBlockEntity) helper.getBlockEntity(START.east(step))).venting();
        }
        helper.assertTrue(any, "the run blows off");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aFilterTakesAWrittenLabel(GameTestHelper helper) {
        helper.setBlock(START, ModBlocks.TUBE_FILTER.get());
        FilterTubeBlockEntity filter = (FilterTubeBlockEntity) helper.getBlockEntity(START);
        net.minecraft.world.entity.player.Player player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        BlockPos where = helper.absolutePos(START);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(where),
                Direction.UP, where, false);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;

        net.minecraft.world.item.ItemStack blank = new net.minecraft.world.item.ItemStack(
                me.moonscenty.thaumicrekindled.registry.ModItems.JAR_LABEL.get());
        player.setItemInHand(hand, blank);
        helper.getBlockState(START).useItemOn(blank, helper.getLevel(), player, hand, hit);
        helper.assertTrue(filter.only().isEmpty(), "a blank label sets nothing");

        net.minecraft.world.item.ItemStack written = me.moonscenty.thaumicrekindled.block.JarBlock.labelFor(ModAspects.FIRE);
        player.setItemInHand(hand, written);
        helper.getBlockState(START).useItemOn(written, helper.getLevel(), player, hand, hit);
        helper.assertTrue(filter.only().isPresent(), "a written one does");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "and is used up");

        player.setShiftKeyDown(true);
        helper.getBlockState(START).useWithoutItem(helper.getLevel(), player, hit);
        helper.assertTrue(filter.only().isEmpty(), "crouching takes it off");
        helper.assertItemEntityPresent(me.moonscenty.thaumicrekindled.registry.ModItems.JAR_LABEL.get(), START, 2.0);
        helper.succeed();
    }
}
