package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.CrystallizerBlock;
import me.moonscenty.thaumicrekindled.block.entity.CentrifugeBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.CrystallizerBlockEntity;
import me.moonscenty.thaumicrekindled.item.CrystallizedEssenceItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class EssentiaDeviceTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos WHERE = new BlockPos(2, 2, 2);

    @GameTest(template = TEMPLATE)
    public static void aCentrifugeSplitsACompoundIntoOneOfItsParts(GameTestHelper helper) {
        helper.setBlock(WHERE, ModBlocks.CENTRIFUGE.get());
        BlockPos at = helper.absolutePos(WHERE);
        CentrifugeBlockEntity centrifuge = (CentrifugeBlockEntity) helper.getLevel().getBlockEntity(at);
        helper.assertTrue(centrifuge.accept(ModAspects.CRAFT), "it takes a compound");
        helper.assertFalse(centrifuge.wants(ModAspects.FIRE), "and nothing else while that one spins");

        for (int tick = 0; tick < 40; tick++) {
            CentrifugeBlockEntity.serverTick(helper.getLevel(), at, helper.getLevel().getBlockState(at), centrifuge);
        }
        helper.assertValueEqual(centrifuge.held().total(), 1, "one point comes out");
        var out = centrifuge.held().sortedByName().get(0).value();
        helper.assertTrue(out == ModAspects.MAN.value() || out == ModAspects.TOOL.value(),
                "and it is one of the two crafting is made of");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aCentrifugeRefusesThePrimals(GameTestHelper helper) {
        helper.setBlock(WHERE, ModBlocks.CENTRIFUGE.get());
        CentrifugeBlockEntity centrifuge =
                (CentrifugeBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(WHERE));
        helper.assertFalse(centrifuge.wants(ModAspects.FIRE), "fire is not split");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void aCrystallizerSetsEssentiaIntoTheChestBeyondIt(GameTestHelper helper) {
        helper.setBlock(WHERE, ModBlocks.CRYSTALLIZER.get().defaultBlockState()
                .setValue(CrystallizerBlock.FACING, Direction.DOWN));
        helper.setBlock(WHERE.above(), Blocks.CHEST);
        BlockPos at = helper.absolutePos(WHERE);
        // earth from the vis net hurries it along
        VisSource.place(helper, WHERE.offset(3, 0, 0), 400);
        CrystallizerBlockEntity crystallizer = (CrystallizerBlockEntity) helper.getLevel().getBlockEntity(at);
        helper.assertTrue(crystallizer.accept(ModAspects.FIRE), "it takes any aspect, the primals too");

        helper.succeedWhen(() -> {
            ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel()
                    .getBlockEntity(helper.absolutePos(WHERE.above()));
            var crystal = chest.getItem(0);
            helper.assertTrue(crystal.getItem() instanceof CrystallizedEssenceItem, "a crystal is in the chest");
            helper.assertTrue(CrystallizedEssenceItem.inside(crystal).map(a -> a.value() == ModAspects.FIRE.value())
                    .orElse(false), "and it is fire");
            helper.assertTrue(crystallizer.held().isEmpty(), "and the crystallizer is ready for another");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void aThaumatoriumMakesWhatItIsToldInto(GameTestHelper helper) {
        BlockPos crucible = new BlockPos(2, 2, 2);
        helper.setBlock(crucible.below(), ModBlocks.NITOR.get());
        helper.setBlock(crucible, ModBlocks.CRUCIBLE.get());
        var made = ModBlocks.THAUMATORIUM.get().defaultBlockState()
                .setValue(me.moonscenty.thaumicrekindled.block.ThaumatoriumBlock.FACING, Direction.EAST);
        helper.setBlock(crucible.above(), made);
        helper.setBlock(crucible.above(2), made.setValue(me.moonscenty.thaumicrekindled.block.ThaumatoriumBlock.TOP, true));
        helper.setBlock(crucible.above().east(), Blocks.CHEST);

        BlockPos at = helper.absolutePos(crucible.above());
        var it = (me.moonscenty.thaumicrekindled.block.entity.ThaumatoriumBlockEntity) helper.getLevel().getBlockEntity(at);
        it.toggle(ThaumicRekindled.id("thaumium_ingot_from_iron"), null);
        it.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 2));

        for (int tick = 0; tick < 200; tick++) {
            me.moonscenty.thaumicrekindled.block.entity.ThaumatoriumBlockEntity.serverTick(helper.getLevel(), at,
                    helper.getLevel().getBlockState(at), it);
            for (var aspect : java.util.List.of(ModAspects.MAGIC)) {
                if (it.wants(aspect)) {
                    it.accept(aspect);
                }
            }
        }
        ChestBlockEntity chest =
                (ChestBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(crucible.above().east()));
        helper.assertTrue(chest.getItem(0).is(me.moonscenty.thaumicrekindled.registry.ModItems.THAUMIUM_INGOT.get()),
                "what it made is in the chest");
        helper.assertTrue(it.getItem(0).getCount() < 2, "and it used up catalyst to make it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aColdThaumatoriumDrawsNothing(GameTestHelper helper) {
        BlockPos crucible = new BlockPos(2, 2, 2);
        helper.setBlock(crucible, ModBlocks.CRUCIBLE.get());
        var made = ModBlocks.THAUMATORIUM.get().defaultBlockState();
        helper.setBlock(crucible.above(), made);
        helper.setBlock(crucible.above(2), made.setValue(me.moonscenty.thaumicrekindled.block.ThaumatoriumBlock.TOP, true));
        BlockPos at = helper.absolutePos(crucible.above());
        var it = (me.moonscenty.thaumicrekindled.block.entity.ThaumatoriumBlockEntity) helper.getLevel().getBlockEntity(at);
        it.toggle(ThaumicRekindled.id("thaumium_ingot_from_iron"), null);
        it.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT));
        for (int tick = 0; tick < 50; tick++) {
            me.moonscenty.thaumicrekindled.block.entity.ThaumatoriumBlockEntity.serverTick(helper.getLevel(), at,
                    helper.getLevel().getBlockState(at), it);
        }
        helper.assertFalse(it.wants(ModAspects.ORDER) || it.wants(ModAspects.EARTH), "a cold one asks for nothing");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aThaumatoriumWithoutItsCrucibleFallsBackToBrass(GameTestHelper helper) {
        BlockPos crucible = new BlockPos(2, 2, 2);
        helper.setBlock(crucible, ModBlocks.CRUCIBLE.get());
        var made = ModBlocks.THAUMATORIUM.get().defaultBlockState();
        helper.setBlock(crucible.above(), made);
        helper.setBlock(crucible.above(2), made.setValue(me.moonscenty.thaumicrekindled.block.ThaumatoriumBlock.TOP, true));
        helper.setBlock(crucible, Blocks.AIR);
        helper.assertBlockPresent(ModBlocks.ALCHEMICAL_CONSTRUCT.get(), crucible.above());
        helper.assertBlockPresent(ModBlocks.ALCHEMICAL_CONSTRUCT.get(), crucible.above(2));
        helper.succeed();
    }

    // vanilla folds orbs of one value into a single entity's count
    private static int orbWorth(net.minecraft.world.entity.ExperienceOrb orb) {
        return orb.getValue() * orb.saveWithoutId(new net.minecraft.nbt.CompoundTag()).getInt("Count");
    }

    @GameTest(template = TEMPLATE)
    public static void aBrainInAJarEatsExperienceAndGivesSomeBack(GameTestHelper helper) {
        helper.setBlock(WHERE, ModBlocks.BRAIN_JAR.get());
        BlockPos at = helper.absolutePos(WHERE);
        var jar = (me.moonscenty.thaumicrekindled.block.entity.BrainJarBlockEntity) helper.getLevel().getBlockEntity(at);
        var orb = new net.minecraft.world.entity.ExperienceOrb(helper.getLevel(), at.getX() + 0.5, at.getY() + 0.5,
                at.getZ() + 0.5, 10);
        helper.getLevel().addFreshEntity(orb);
        me.moonscenty.thaumicrekindled.block.entity.BrainJarBlockEntity.tick(helper.getLevel(), at,
                helper.getLevel().getBlockState(at), jar);
        helper.assertValueEqual(jar.xp(), 10, "it ate the orb");
        helper.assertFalse(orb.isAlive(), "and the orb is gone");

        jar.setXp(100);
        for (int shakes = 0; shakes < 10 && jar.xp() == 100; shakes++) {
            jar.shake(helper.getLevel());
        }
        helper.assertTrue(jar.xp() < 100, "shaken, it gave some back");

        int left = jar.xp();
        helper.killAllEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class);
        helper.getLevel().destroyBlock(at, true);
        int spilled = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class,
                new net.minecraft.world.phys.AABB(at).inflate(3)).stream()
                .mapToInt(EssentiaDeviceTests::orbWorth).sum();
        helper.assertValueEqual(spilled, left, "broken, it spills all it held");
        helper.assertItemEntityPresent(ModBlocks.BRAIN_JAR.get().asItem(), WHERE, 2.0);
        helper.succeed();
    }
}
