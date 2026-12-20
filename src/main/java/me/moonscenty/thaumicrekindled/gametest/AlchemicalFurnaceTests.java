package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.AlembicBlock;
import me.moonscenty.thaumicrekindled.block.entity.AlembicBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.AlchemicalFurnaceBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class AlchemicalFurnaceTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos WHERE = new BlockPos(2, 1, 2);
    private static final int POURED = 600;

    private static AlchemicalFurnaceBlockEntity smelter(GameTestHelper helper, ItemStack input) {
        return smelter(helper, input, new ItemStack(Items.COAL, 8));
    }

    private static AlchemicalFurnaceBlockEntity smelter(GameTestHelper helper, ItemStack input, ItemStack fuel) {
        helper.setBlock(WHERE, ModBlocks.ALCHEMICAL_FURNACE.get());
        AlchemicalFurnaceBlockEntity smelter =
                (AlchemicalFurnaceBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(WHERE));
        smelter.setItem(AlchemicalFurnaceBlockEntity.SLOT_INPUT, input);
        smelter.setItem(AlchemicalFurnaceBlockEntity.SLOT_FUEL, fuel);
        return smelter;
    }

    private static AlembicBlockEntity alembic(GameTestHelper helper, int up) {
        BlockPos at = WHERE.above(up);
        helper.setBlock(at, ModBlocks.ALEMBIC.get());
        return (AlembicBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
    }

    private static void hold(GameTestHelper helper, AlchemicalFurnaceBlockEntity smelter, AspectList held) {
        var registries = helper.getLevel().registryAccess();
        CompoundTag tag = smelter.saveCustomOnly(registries);
        AspectList.write(tag, "held", held, registries);
        smelter.loadCustomOnly(tag, registries);
    }

    private static void run(GameTestHelper helper, AlchemicalFurnaceBlockEntity smelter, int times) {
        BlockPos at = helper.absolutePos(WHERE);
        for (int tick = 0; tick < times; tick++) {
            AlchemicalFurnaceBlockEntity.tick(helper.getLevel(), at, helper.getLevel().getBlockState(at), smelter);
        }
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void itBoilsThingsDown(GameTestHelper helper) {
        AlchemicalFurnaceBlockEntity smelter = smelter(helper, new ItemStack(Items.IRON_INGOT, 2));
        run(helper, smelter, 2);
        helper.assertTrue(smelter.lit(), "it lit itself off the coal");

        run(helper, smelter, 300);
        helper.assertTrue(smelter.held().get(ModAspects.METAL) > 0, "there is metal in it now");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void whatRisesIsCaught(GameTestHelper helper) {
        AlchemicalFurnaceBlockEntity smelter = smelter(helper, new ItemStack(Items.IRON_INGOT, 8));
        AlembicBlockEntity alembic = alembic(helper, 1);

        run(helper, smelter, 500);
        helper.assertTrue(!alembic.isEmpty(), "the vessel caught something");
        helper.assertTrue(alembic.holding().orElseThrow().value() == ModAspects.METAL.value(),
                "and what it caught is what iron is made of");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aVesselHoldsOneKind(GameTestHelper helper) {
        AlembicBlockEntity alembic = alembic(helper, 1);
        helper.assertTrue(alembic.accept(ModAspects.METAL), "an empty vessel takes what it is offered");
        helper.assertFalse(alembic.accept(ModAspects.FIRE), "and then takes nothing else");
        helper.assertTrue(alembic.accept(ModAspects.METAL), "but more of the same is welcome");
        helper.assertValueEqual(alembic.amount(), 2, "two of them");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void stackedVesselsStandOnEachOther(GameTestHelper helper) {
        alembic(helper, 1);
        alembic(helper, 2);
        helper.assertTrue(helper.getBlockState(WHERE.above(1)).getValue(AlembicBlock.LEGS),
                "the lower one stands on its own legs");
        helper.assertFalse(helper.getBlockState(WHERE.above(2)).getValue(AlembicBlock.LEGS),
                "the upper one stands on the lower");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void alumentumBurnsLongAndHurriesThePour(GameTestHelper helper) {
        helper.assertValueEqual(new ItemStack(ModItems.ALUMENTUM.get()).getBurnTime(RecipeType.SMELTING),
                new ItemStack(Items.COAL).getBurnTime(RecipeType.SMELTING) * 4,
                "alumentum is worth four coals in anything that takes fuel");

        AlchemicalFurnaceBlockEntity coal = smelter(helper, new ItemStack(Items.IRON_INGOT, 32));
        AlembicBlockEntity caughtFromCoal = alembic(helper, 1);
        run(helper, coal, POURED);

        BlockPos aside = WHERE.east(4);
        helper.setBlock(aside, ModBlocks.ALCHEMICAL_FURNACE.get());
        helper.setBlock(aside.above(), ModBlocks.ALEMBIC.get());
        AlembicBlockEntity caughtFromFired =
                (AlembicBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(aside.above()));
        AlchemicalFurnaceBlockEntity fired =
                (AlchemicalFurnaceBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(aside));
        fired.setItem(AlchemicalFurnaceBlockEntity.SLOT_INPUT, new ItemStack(Items.IRON_INGOT, 32));
        fired.setItem(AlchemicalFurnaceBlockEntity.SLOT_FUEL, new ItemStack(ModItems.ALUMENTUM.get(), 4));
        BlockPos at = helper.absolutePos(aside);
        for (int tick = 0; tick < POURED; tick++) {
            AlchemicalFurnaceBlockEntity.tick(helper.getLevel(), at, helper.getLevel().getBlockState(at), fired);
        }

        helper.assertTrue(caughtFromCoal.amount() > 0, "the one on coal poured something");
        helper.assertTrue(caughtFromFired.amount() > caughtFromCoal.amount(),
                "and the one on alumentum poured more in the same time: "
                        + caughtFromFired.amount() + " against " + caughtFromCoal.amount());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void nothingIsLostInTheBoiling(GameTestHelper helper) {
        AlchemicalFurnaceBlockEntity smelter = smelter(helper, new ItemStack(Items.IRON_INGOT, 1));
        int metal = me.moonscenty.thaumicrekindled.aspect.Aspects.of(new ItemStack(Items.IRON_INGOT)).total();
        run(helper, smelter, 300);
        helper.assertValueEqual(smelter.held().total(), metal, "an ingot boils down whole");
        helper.assertTrue(helper.getBlockState(WHERE).getValue(
                me.moonscenty.thaumicrekindled.block.AlchemicalFurnaceBlock.FILLED), "and the top shows it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void everyFilledAlembicGetsAPointAndOneEmptyGetsAnother(GameTestHelper helper) {
        AlchemicalFurnaceBlockEntity smelter = smelter(helper, ItemStack.EMPTY, ItemStack.EMPTY);
        hold(helper, smelter, AspectList.of(ModAspects.METAL, 2).add(ModAspects.FIRE, 2));
        AlembicBlockEntity low = alembic(helper, 1);
        AlembicBlockEntity mid = alembic(helper, 2);
        AlembicBlockEntity high = alembic(helper, 3);
        low.accept(ModAspects.METAL);
        high.accept(ModAspects.FIRE);
        run(helper, smelter, 40);
        helper.assertValueEqual(low.amount(), 2, "the metal alembic got a point");
        helper.assertValueEqual(high.amount(), 2, "and so did the fire one");
        helper.assertValueEqual(mid.amount(), 0, "the empty one gets nothing already given this round");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void onlyFiveAlembicsDrink(GameTestHelper helper) {
        AlchemicalFurnaceBlockEntity smelter = smelter(helper, ItemStack.EMPTY, ItemStack.EMPTY);
        hold(helper, smelter, AspectList.of(ModAspects.METAL, 10));
        AlembicBlockEntity[] stack = new AlembicBlockEntity[7];
        for (int up = 1; up <= 6; up++) {
            stack[up] = alembic(helper, up);
            stack[up].accept(ModAspects.METAL);
        }
        run(helper, smelter, 40);
        helper.assertValueEqual(stack[5].amount(), 2, "the fifth one drinks");
        helper.assertValueEqual(stack[6].amount(), 1, "the sixth is out of reach");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aLabelledAlembicGivesItsLabelBack(GameTestHelper helper) {
        AlembicBlockEntity alembic = alembic(helper, 1);
        alembic.label(ModAspects.FIRE);
        helper.destroyBlock(WHERE.above());
        helper.assertItemEntityPresent(ModItems.JAR_LABEL.get(), WHERE.above(), 2.0);
        helper.succeed();
    }
}
