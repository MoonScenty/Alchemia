package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock;
import me.moonscenty.thaumicrekindled.block.taint.TaintSpread;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class TaintTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HERE = new BlockPos(8, 4, 8);

    private static void spreadInto(GameTestHelper helper, BlockPos at, long seed) {
        TaintSpread.spread(helper.getLevel(), helper.absolutePos(at), RandomSource.create(seed));
    }

    @GameTest(template = TEMPLATE)
    public static void hemmedDirtTurnsToTaintedSoil(GameTestHelper helper) {
        TaintLand.paint(helper, HERE);
        helper.setBlock(HERE, Blocks.DIRT);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            helper.setBlock(HERE.relative(side), ModBlocks.TAINT_SOIL.get());
        }
        helper.setBlock(HERE.below(), ModBlocks.TAINT_SOIL.get());

        spreadInto(helper, HERE, 1L);
        helper.assertBlockPresent(ModBlocks.TAINT_SOIL.get(), HERE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void obsidianIsBeyondTheTaint(GameTestHelper helper) {
        TaintLand.paint(helper, HERE);
        helper.setBlock(HERE, Blocks.OBSIDIAN);
        for (Direction side : Direction.values()) {
            helper.setBlock(HERE.relative(side), ModBlocks.TAINT_SOIL.get());
        }

        spreadInto(helper, HERE, 2L);
        helper.assertBlockPresent(Blocks.OBSIDIAN, HERE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void fibresTakeHoldOnOpenGround(GameTestHelper helper) {
        TaintLand.paint(helper, HERE);
        helper.setBlock(HERE, ModBlocks.TAINT_SOIL.get());
        helper.setBlock(HERE.east(), Blocks.STONE);
        BlockPos onto = HERE.east().above();
        spreadInto(helper, onto, 3L);
        BlockState grown = helper.getBlockState(onto);
        helper.assertTrue(grown.is(ModBlocks.TAINT_FIBRE.get()), "fibres should have crept onto the stone, found " + grown);
        helper.assertTrue(grown.getValue(TaintFibreBlock.DOWN), "and they should be clinging to the floor under them");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void fibresDieOutsideTaintedLand(GameTestHelper helper) {
        helper.setBlock(HERE.below(), Blocks.STONE);
        BlockPos at = helper.absolutePos(HERE);
        helper.getLevel().setBlock(at, TaintSpread.fibres(helper.getLevel(), at), Block.UPDATE_CLIENTS);
        helper.assertBlockPresent(ModBlocks.TAINT_FIBRE.get(), HERE);
        helper.getBlockState(HERE).randomTick(helper.getLevel(), at, RandomSource.create(4L));
        helper.assertBlockPresent(Blocks.AIR, HERE);
        helper.assertFalse(ModBlocks.TAINT_FIBRE.get().getStateForPlacement(new net.minecraft.world.item.context
                .BlockPlaceContext(helper.getLevel(), null, net.minecraft.world.InteractionHand.MAIN_HAND,
                        new ItemStack(ModBlocks.TAINT_FIBRE.get()), new net.minecraft.world.phys.BlockHitResult(
                                net.minecraft.world.phys.Vec3.atCenterOf(at), net.minecraft.core.Direction.UP,
                                at.below(), false))) != null, "and cannot be set down there");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void starvedSoilTurnsBackToDirt(GameTestHelper helper) {
        helper.setBlock(HERE, ModBlocks.TAINT_SOIL.get());

        RandomSource random = RandomSource.create(5L);
        for (int i = 0; i < 100 && helper.getBlockState(HERE).is(ModBlocks.TAINT_SOIL.get()); i++) {
            helper.getBlockState(HERE).randomTick(helper.getLevel(), helper.absolutePos(HERE), random);
        }
        helper.assertBlockPresent(Blocks.DIRT, HERE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void fibresWitherOnceTheGroundUnderThemHasTurned(GameTestHelper helper) {
        TaintLand.paint(helper, HERE);
        // find a spot whose fibres grow nothing
        BlockPos spot = null;
        for (int x = 2; x < 30 && spot == null; x++) {
            BlockPos candidate = new BlockPos(x, 4, 8);
            helper.setBlock(candidate.below(), Blocks.STONE);
            BlockState fibres = TaintSpread.fibres(helper.getLevel(), helper.absolutePos(candidate));
            if (fibres.getValue(TaintFibreBlock.GROWTH) == 0) {
                spot = candidate;
                helper.setBlock(candidate, fibres);
            }
        }
        helper.assertTrue(spot != null, "somewhere along a row of thirty there should be a plain fibre");
        helper.assertBlockPresent(ModBlocks.TAINT_FIBRE.get(), spot);

        helper.setBlock(spot.below(), ModBlocks.TAINT_SOIL.get());
        helper.assertBlockPresent(Blocks.AIR, spot);
        helper.succeed();
    }

    private static final BooleanProperty[] SIDES = {
            TaintFibreBlock.NORTH, TaintFibreBlock.EAST, TaintFibreBlock.SOUTH,
            TaintFibreBlock.WEST, TaintFibreBlock.UP, TaintFibreBlock.DOWN,
    };

    @GameTest(template = TEMPLATE)
    public static void fibresTakeHoldOfLeaves(GameTestHelper helper) {
        for (Direction side : Direction.values()) {
            helper.setBlock(HERE.relative(side), Blocks.OAK_LEAVES);
        }
        BlockState fibres = TaintSpread.fibres(helper.getLevel(), helper.absolutePos(HERE));
        for (BooleanProperty side : SIDES) {
            helper.assertTrue(fibres.getValue(side), "a fibre walled in by leaves should hold on at " + side.getName());
        }

        helper.setBlock(HERE, fibres);
        helper.assertTrue(fibres.canSurvive(helper.getLevel(), helper.absolutePos(HERE)), "and it should stay there");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aFibreWithNothingToHoldGoes(GameTestHelper helper) {
        helper.setBlock(HERE.below(), Blocks.STONE);
        helper.setBlock(HERE, TaintSpread.fibres(helper.getLevel(), helper.absolutePos(HERE)));
        helper.assertBlockPresent(ModBlocks.TAINT_FIBRE.get(), HERE);

        helper.setBlock(HERE.below(), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, HERE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void walkingOnTaintedGroundPoisons(GameTestHelper helper) {
        BlockPos ground = new BlockPos(4, 1, 4);
        helper.setBlock(ground, ModBlocks.TAINT_SOIL.get());
        BlockPos at = helper.absolutePos(ground);
        var state = helper.getLevel().getBlockState(at);
        var pig = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.PIG, ground.above());
        var zombie = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.ZOMBIE, ground.above());
        // original onEntityWalking: standing still is no step
        for (int step = 0; step < 10000; step++) {
            pig.xo = pig.getX();
            pig.zo = pig.getZ();
            state.getBlock().stepOn(helper.getLevel(), at, state, pig);
        }
        helper.assertFalse(pig.hasEffect(me.moonscenty.thaumicrekindled.player.effect.ModEffects.TAINT_POISON),
                "a pig standing still is not poisoned");
        for (int step = 0; step < 10000; step++) {
            GameTestSteps.stride(pig);
            GameTestSteps.stride(zombie);
            state.getBlock().stepOn(helper.getLevel(), at, state, pig);
            state.getBlock().stepOn(helper.getLevel(), at, state, zombie);
        }
        helper.assertTrue(pig.hasEffect(me.moonscenty.thaumicrekindled.player.effect.ModEffects.TAINT_POISON),
                "the pig was poisoned");
        helper.assertFalse(zombie.hasEffect(me.moonscenty.thaumicrekindled.player.effect.ModEffects.TAINT_POISON),
                "the zombie was not");
        pig.discard();
        zombie.discard();
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void taintPoisonHealsTheTaintsOwn(GameTestHelper helper) {
        var poison = me.moonscenty.thaumicrekindled.player.effect.ModEffects.TAINT_POISON;
        var crawler = helper.spawnWithNoFreeWill(me.moonscenty.thaumicrekindled.registry.ModEntities.TAINT_CRAWLER.get(),
                new BlockPos(3, 2, 3));
        var pig = helper.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.PIG, new BlockPos(6, 2, 6));
        crawler.setHealth(crawler.getMaxHealth() / 2);
        float crawlerWas = crawler.getHealth();
        float pigWas = pig.getHealth();
        poison.value().applyEffectTick(crawler, 0);
        poison.value().applyEffectTick(pig, 0);
        helper.assertTrue(crawler.getHealth() > crawlerWas, "the crawler was healed");
        helper.assertTrue(pig.getHealth() < pigWas, "the pig was hurt");
        helper.succeed();
    }
}
