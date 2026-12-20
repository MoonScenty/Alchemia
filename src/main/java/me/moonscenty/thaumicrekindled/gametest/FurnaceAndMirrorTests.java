package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.InfernalFurnaceBlock;
import me.moonscenty.thaumicrekindled.block.MirrorBlock;
import me.moonscenty.thaumicrekindled.block.entity.InfernalFurnaceBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.MirrorBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class FurnaceAndMirrorTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos CORNER = new BlockPos(4, 2, 4);

    private static void layOut(GameTestHelper helper) {
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                for (int z = 0; z < 3; z++) {
                    BlockPos at = CORNER.offset(x, y, z);
                    if (x != 1 && z != 1) {
                        helper.setBlock(at, Blocks.NETHER_BRICKS);
                    } else if (x == 1 && z == 1) {
                        helper.setBlock(at, y == 0 ? Blocks.OBSIDIAN : y == 1 ? Blocks.LAVA : Blocks.AIR);
                    } else {
                        helper.setBlock(at, Blocks.OBSIDIAN);
                    }
                }
            }
        }
        helper.setBlock(CORNER.offset(1, 1, 0), Blocks.IRON_BARS);
    }

    @GameTest(template = TEMPLATE)
    public static void anInfernalFurnaceIsMadeFromItsBlueprint(GameTestHelper helper) {
        layOut(helper);
        BlockPos corner = helper.absolutePos(CORNER);
        helper.assertTrue(InfernalFurnaceBlock.fits(helper.getLevel(), corner), "the layout fits");
        InfernalFurnaceBlock.build(helper.getLevel(), corner);
        helper.assertBlockPresent(ModBlocks.INFERNAL_FURNACE.get(), CORNER.offset(1, 1, 1));
        // original keeps the bars as furnace meta 10
        helper.assertBlockState(CORNER.offset(1, 1, 0), state -> state.is(ModBlocks.FURNACE_SHELL.get())
                && state.getValue(me.moonscenty.thaumicrekindled.block.FurnaceShellBlock.CELL)
                == me.moonscenty.thaumicrekindled.block.FurnaceShellBlock.BARS, () -> "the bars become the mouth cell");
        helper.assertBlockState(CORNER.offset(2, 0, 0), state -> state.is(ModBlocks.FURNACE_SHELL.get())
                && state.getValue(me.moonscenty.thaumicrekindled.block.FurnaceShellBlock.CELL) == 3,
                () -> "cells are numbered 1 + x + 3z");
        helper.assertTrue(helper.getBlockState(CORNER.offset(1, 1, 1)).getValue(InfernalFurnaceBlock.FACING)
                == Direction.SOUTH, "it faces away from the mouth");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 300)
    public static void anInfernalFurnaceSmeltsWhatIsPutInIt(GameTestHelper helper) {
        layOut(helper);
        InfernalFurnaceBlock.build(helper.getLevel(), helper.absolutePos(CORNER));
        BlockPos heart = helper.absolutePos(CORNER.offset(1, 1, 1));
        InfernalFurnaceBlockEntity furnace = (InfernalFurnaceBlockEntity) helper.getLevel().getBlockEntity(heart);
        helper.assertTrue(furnace.take(new ItemStack(Items.RAW_IRON)), "it takes the raw iron");
        for (int tick = 0; tick < 200; tick++) {
            InfernalFurnaceBlockEntity.tick(helper.getLevel(), heart, helper.getLevel().getBlockState(heart),
                    furnace);
        }
        helper.assertItemEntityPresent(Items.IRON_INGOT, CORNER.offset(1, 1, 0), 2.0);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void aNozzleDrinksIgnisToHurryTheFurnace(GameTestHelper helper) {
        layOut(helper);
        InfernalFurnaceBlock.build(helper.getLevel(), helper.absolutePos(CORNER));
        BlockPos heart = helper.absolutePos(CORNER.offset(1, 1, 1));
        InfernalFurnaceBlockEntity furnace = (InfernalFurnaceBlockEntity) helper.getLevel().getBlockEntity(heart);
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(CORNER.offset(1, 1, 2)))
                instanceof me.moonscenty.thaumicrekindled.block.entity.FurnaceNozzleBlockEntity, "the back edge is a nozzle");
        helper.assertFalse(helper.getLevel().getBlockEntity(helper.absolutePos(CORNER.offset(0, 1, 0)))
                instanceof me.moonscenty.thaumicrekindled.block.entity.FurnaceNozzleBlockEntity, "a corner is not");
        helper.setBlock(CORNER.offset(1, 0, 3), ModBlocks.JAR.get());
        helper.setBlock(CORNER.offset(1, 1, 3), ModBlocks.TUBE.get());
        JarBlockEntity jar = (JarBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(CORNER.offset(1, 0, 3)));
        for (int point = 0; point < 5; point++) {
            jar.accept(ModAspects.FIRE);
        }
        helper.runAfterDelay(120, () -> {
            helper.assertTrue(furnace.speedy() >= 600, "a point of ignis lends it speed: " + furnace.speedy());
            helper.assertTrue(jar.amount() >= 3, "and it stops drinking while that lasts");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void breakingAnInfernalFurnacePutsItBack(GameTestHelper helper) {
        layOut(helper);
        InfernalFurnaceBlock.build(helper.getLevel(), helper.absolutePos(CORNER));
        helper.getLevel().destroyBlock(helper.absolutePos(CORNER), false);
        helper.assertBlockPresent(Blocks.LAVA, CORNER.offset(1, 1, 1));
        helper.assertBlockPresent(Blocks.IRON_BARS, CORNER.offset(1, 1, 0));
        helper.assertBlockPresent(Blocks.OBSIDIAN, CORNER.offset(1, 0, 1));
        helper.succeed();
    }

    private static MirrorBlockEntity mirror(GameTestHelper helper, BlockPos at, boolean essentia) {
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, (essentia ? ModBlocks.MIRROR_ESSENTIA : ModBlocks.MIRROR).get().defaultBlockState()
                .setValue(MirrorBlock.FACING, Direction.UP));
        return (MirrorBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void aPairOfMirrorsPassesItems(GameTestHelper helper) {
        MirrorBlockEntity near = mirror(helper, new BlockPos(2, 2, 2), false);
        MirrorBlockEntity far = mirror(helper, new BlockPos(10, 2, 10), false);
        near.remember(far.here());
        helper.assertTrue(near.paired() && far.paired(), "the two are a pair");

        BlockPos at = helper.absolutePos(new BlockPos(2, 2, 2));
        ItemEntity thrown = new ItemEntity(helper.getLevel(), at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5,
                new ItemStack(Items.DIAMOND, 3));
        helper.getLevel().addFreshEntity(thrown);
        helper.assertTrue(near.send(thrown), "the near one takes the diamonds");
        BlockPos farAt = helper.absolutePos(new BlockPos(10, 2, 10));
        for (int tick = 0; tick < 40; tick++) {
            MirrorBlockEntity.tick(helper.getLevel(), farAt, helper.getLevel().getBlockState(farAt), far);
        }
        helper.assertItemEntityPresent(Items.DIAMOND, new BlockPos(10, 2, 10), 2.0);
        helper.assertTrue(far.queued().isEmpty(), "and all three came out");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void anUnsettledMirrorLetsItemsOutSlowly(GameTestHelper helper) {
        MirrorBlockEntity near = mirror(helper, new BlockPos(2, 2, 2), false);
        MirrorBlockEntity far = mirror(helper, new BlockPos(10, 2, 10), false);
        near.remember(far.here());
        for (int stack = 0; stack < 3; stack++) {
            far.insert(new ItemStack(Items.COBBLESTONE, 64));
        }
        near.insert(new ItemStack(Items.DIAMOND, 3));
        BlockPos farAt = helper.absolutePos(new BlockPos(10, 2, 10));
        for (int tick = 0; tick < 30; tick++) {
            MirrorBlockEntity.tick(helper.getLevel(), farAt, helper.getLevel().getBlockState(farAt), far);
        }
        helper.assertValueEqual(far.queued().stream().mapToInt(ItemStack::getCount).sum(), 2,
                "at 192 unrest one item comes out every nine ticks");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anEssentiaMirrorDrawsOnTheJarsByItsPartner(GameTestHelper helper) {
        MirrorBlockEntity near = mirror(helper, new BlockPos(2, 2, 2), true);
        MirrorBlockEntity far = mirror(helper, new BlockPos(10, 2, 10), true);
        near.remember(far.here());
        helper.setBlock(new BlockPos(10, 3, 10), ModBlocks.JAR.get());
        JarBlockEntity jar = (JarBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(
                new BlockPos(10, 3, 10)));
        for (int i = 0; i < 5; i++) {
            jar.accept(ModAspects.FIRE);
        }
        helper.assertValueEqual(near.held().get(ModAspects.FIRE), 5, "the near one shows the far jar's fire");
        helper.assertTrue(near.release(ModAspects.FIRE), "and gives it up");
        helper.assertValueEqual(jar.held().get(ModAspects.FIRE), 4, "out of that jar");
        helper.succeed();
    }
}
