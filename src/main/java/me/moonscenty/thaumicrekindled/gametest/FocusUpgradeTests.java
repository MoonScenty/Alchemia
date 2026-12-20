package me.moonscenty.thaumicrekindled.gametest;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.entity.FocalManipulatorBlockEntity;
import me.moonscenty.thaumicrekindled.item.VisHolder;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import me.moonscenty.thaumicrekindled.wand.Casting;
import me.moonscenty.thaumicrekindled.wand.Focus;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrade;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrades;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class FocusUpgradeTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static ItemStack focus(String kind) {
        return new ItemStack(ModItems.FOCI.get(kind).get());
    }

    @GameTest(template = TEMPLATE)
    public static void everyUpgradeIsReachable(GameTestHelper helper) {
        Set<FocusUpgrade> found = EnumSet.noneOf(FocusUpgrade.class);
        for (String kind : ModItems.FOCI.keySet()) {
            for (int rank = 1; rank <= FocusUpgrades.RANKS; rank++) {
                found.addAll(FocusUpgrades.offers(focus(kind), rank));
            }
        }
        for (FocusUpgrade upgrade : FocusUpgrade.values()) {
            helper.assertTrue(found.contains(upgrade), upgrade.getSerializedName() + " is offered somewhere");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theTableIsTheOriginals(GameTestHelper helper) {
        helper.assertTrue(FocusUpgrades.offers(focus("fire"), 3).contains(FocusUpgrade.FIREBALL),
                "fire offers a fireball at the third rank");
        helper.assertFalse(FocusUpgrades.offers(focus("fire"), 1).contains(FocusUpgrade.FIREBALL),
                "and nowhere shallower");
        helper.assertTrue(FocusUpgrades.offers(focus("primal"), 1).equals(List.of(FocusUpgrade.FRUGAL)),
                "the primal focus will only ever be made cheaper");
        helper.assertTrue(FocusUpgrades.offers(focus("hole"), 1).contains(FocusUpgrade.EXTEND),
                "a hole can be made to stay open longer from the first rank");
        helper.assertTrue(FocusUpgrades.offers(focus("shock"), 0).isEmpty(), "there is no nought-th rank");
        helper.assertTrue(FocusUpgrades.offers(focus("shock"), 6).isEmpty(), "nor a sixth");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void fiveGoInAndNoMore(GameTestHelper helper) {
        ItemStack focus = focus("shock");
        helper.assertValueEqual(FocusUpgrades.nextRank(focus), 1, "an untouched focus starts at the first rank");

        for (int rank = 1; rank <= FocusUpgrades.RANKS; rank++) {
            helper.assertValueEqual(FocusUpgrades.nextRank(focus), rank, "the ranks fill in order");
            FocusUpgrades.apply(focus, FocusUpgrade.FRUGAL);
        }
        helper.assertValueEqual(FocusUpgrades.level(focus, FocusUpgrade.FRUGAL), 5, "five ranks of thrift");
        helper.assertValueEqual(FocusUpgrades.nextRank(focus), 0, "and no room for a sixth");
        helper.assertTrue(FocusUpgrades.offers(focus, 0).isEmpty(), "so nothing is offered");

        FocusUpgrades.apply(focus, FocusUpgrade.POTENCY);
        helper.assertValueEqual(FocusUpgrades.on(focus).size(), 5, "a full focus is left alone");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aDeeperRankCostsMore(GameTestHelper helper) {
        AspectList first = FocusUpgrades.price(FocusUpgrade.FRUGAL, 1);
        AspectList third = FocusUpgrades.price(FocusUpgrade.FRUGAL, 3);
        helper.assertTrue(third.total() > first.total(), "the third rank is dearer than the first");
        for (Holder<Aspect> aspect : third.sortedByName()) {
            helper.assertTrue(aspect.value().isPrimal(), "a bill is paid in primals: " + aspect.value().tag());
        }
        helper.assertValueEqual(FocusUpgrades.levels(1), 8, "the first rank is eight levels");
        helper.assertValueEqual(FocusUpgrades.levels(5), 40, "and the fifth is forty");
        helper.assertValueEqual(third.total(), first.total() * 4, "each rank doubles the vis");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPriceBreaksDownIntoPrimals(GameTestHelper helper) {
        AspectList broken = AspectList.of(ModAspects.HUNGER, 100).toPrimals();
        helper.assertValueEqual(broken.get(ModAspects.AIR), 100, "a hundred air out of the void in it");
        helper.assertValueEqual(broken.get(ModAspects.WATER), 100, "and water from the life in it");
        helper.assertTrue(broken.get(ModAspects.HUNGER) == 0, "and nothing of what was asked for");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anUpgradeCanChangeTheFocusOutright(GameTestHelper helper) {
        ItemStack focus = focus("fire");
        Focus plain = FocusUpgrades.tuned(focus);
        helper.assertTrue(plain.perTick(), "a spray of fire is charged by the tick");

        FocusUpgrades.apply(focus, FocusUpgrade.FIREBALL);
        Focus thrown = FocusUpgrades.tuned(focus);
        helper.assertFalse(thrown.perTick(), "a fireball is charged when it is thrown");
        helper.assertValueEqual(thrown.cooldown(), 1000, "and waits a second afterwards");
        helper.assertValueEqual(thrown.cost().get(ModAspects.FIRE), 66, "and costs two thirds of a fire");
        helper.assertValueEqual(thrown.cost().get(ModAspects.ENTROPY), 33, "and a third of an entropy");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aShockIsHeldAndFiresAtItsOwnPace(GameTestHelper helper) {
        Focus plain = FocusUpgrades.tuned(focus("shock"));
        helper.assertTrue(plain.perTick() && plain.cooldown() == 250, "held down, a bolt every quarter second");
        helper.assertFalse(plain.chargedByTheTick(), "and paid for by the bolt");

        ItemStack chained = focus("shock");
        FocusUpgrades.apply(chained, FocusUpgrade.CHAIN_LIGHTNING);
        helper.assertValueEqual(FocusUpgrades.tuned(chained).cooldown(), 500, "chain lightning waits half a second");

        ItemStack earth = focus("shock");
        FocusUpgrades.apply(earth, FocusUpgrade.EARTH_SHOCK);
        helper.assertFalse(FocusUpgrades.tuned(earth).perTick(), "earth shock is thrown with a click");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void excavationPaysForWhatIsAskedOfIt(GameTestHelper helper) {
        ItemStack focus = focus("excavation");
        helper.assertValueEqual(FocusUpgrades.tuned(focus).cost().get(ModAspects.EARTH), 15, "fifteen hundredths a block");

        FocusUpgrades.apply(focus, FocusUpgrade.POTENCY);
        FocusUpgrades.apply(focus, FocusUpgrade.ENLARGE);
        helper.assertValueEqual(FocusUpgrades.tuned(focus).cost().get(ModAspects.EARTH), 15,
                "wider asks the same, each extra block paying again");

        FocusUpgrades.apply(focus, FocusUpgrade.TREASURE);
        FocusUpgrades.apply(focus, FocusUpgrade.ENLARGE);
        FocusUpgrades.apply(focus, FocusUpgrade.SILK_TOUCH);
        AspectList whole = FocusUpgrades.tuned(focus).cost();
        helper.assertValueEqual(whole.get(ModAspects.EARTH), 16, "silk adds one to earth");
        helper.assertValueEqual(whole.get(ModAspects.ORDER), 1, "and one of each of the others");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void thriftOnlyPaysForTheWorking(GameTestHelper helper) {
        Player holder = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack wand = WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.GOLD);
        ItemStack focus = focus("shock");
        FocusUpgrades.apply(focus, FocusUpgrade.FRUGAL);
        FocusUpgrades.apply(focus, FocusUpgrade.FRUGAL);
        WandItem.setFocus(wand, focus);

        AspectList filled = AspectList.EMPTY;
        for (Holder<Aspect> primal : ModAspects.primals()) {
            filled = filled.add(primal, 100 * WandItem.FINE);
        }
        wand.set(ModDataComponents.VIS.get(), filled);
        WandItem item = (WandItem) wand.getItem();

        AspectList price = AspectList.of(ModAspects.AIR, 10);
        int before = item.held(wand, ModAspects.AIR);
        item.take(wand, price.scale(WandItem.FINE), holder, VisHolder.Spending.WORKING);
        int working = before - item.held(wand, ModAspects.AIR);

        wand.set(ModDataComponents.VIS.get(), filled);
        item.take(wand, price, holder, VisHolder.Spending.CRAFTING);
        int crafting = before - item.held(wand, ModAspects.AIR);

        helper.assertTrue(working < crafting, "two ranks of thrift take a fifth off a working");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void theBenchWorksOneThingIn(GameTestHelper helper) {
        BlockPos at = new BlockPos(2, 2, 2);
        FocalManipulatorBlockEntity bench = bench(helper, at);
        bench.setItem(0, focus("shock"));
        Player smith = helper.makeMockPlayer(GameType.CREATIVE);

        helper.assertTrue(bench.start(FocusUpgrade.FRUGAL, smith), "the bench took the work on");
        helper.assertTrue(bench.bill() > 0, "and there is a bill to pay");
        helper.runAfterDelay(500, () -> {
            helper.assertValueEqual(FocusUpgrades.level(bench.getItem(0), FocusUpgrade.FRUGAL), 1,
                    "thrift was worked into it");
            helper.assertValueEqual(bench.bill(), 0, "and the bench is idle again");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void theBenchRefusesWhatTheFocusWillNotTake(GameTestHelper helper) {
        FocalManipulatorBlockEntity bench = bench(helper, new BlockPos(2, 2, 2));
        Player smith = helper.makeMockPlayer(GameType.CREATIVE);

        helper.assertFalse(bench.start(FocusUpgrade.FRUGAL, smith), "an empty bench does nothing");
        bench.setItem(0, focus("primal"));
        helper.assertFalse(bench.start(FocusUpgrade.POTENCY, smith),
                "a primal focus is never offered more force");
        helper.assertTrue(bench.start(FocusUpgrade.FRUGAL, smith), "only thrift");
        helper.assertFalse(bench.start(FocusUpgrade.FRUGAL, smith), "and not twice at once");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void takingTheFocusOffLosesTheWork(GameTestHelper helper) {
        FocalManipulatorBlockEntity bench = bench(helper, new BlockPos(2, 2, 2));
        bench.setItem(0, focus("shock"));
        Player smith = helper.makeMockPlayer(GameType.CREATIVE);
        helper.assertTrue(bench.start(FocusUpgrade.FRUGAL, smith), "it started");

        ItemStack taken = bench.removeItemNoUpdate(0);
        helper.assertValueEqual(bench.bill(), 0, "and gave up when the focus went");
        helper.assertTrue(FocusUpgrades.on(taken).isEmpty(), "with nothing written on it");
        helper.succeed();
    }

    // a bright node on the vis net beside it
    private static FocalManipulatorBlockEntity bench(GameTestHelper helper, BlockPos at) {
        helper.setBlock(at, ModBlocks.FOCAL_MANIPULATOR.get());
        VisSource.place(helper, at.offset(3, 0, 0), 10000);
        return (FocalManipulatorBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
    }

    private static ItemStack wand(String kind, FocusUpgrade... worked) {
        ItemStack wand = WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.GOLD);
        ItemStack focus = focus(kind);
        for (FocusUpgrade upgrade : worked) {
            FocusUpgrades.apply(focus, upgrade);
        }
        WandItem.setFocus(wand, focus);
        AspectList filled = AspectList.EMPTY;
        for (Holder<Aspect> primal : ModAspects.primals()) {
            filled = filled.add(primal, 100 * WandItem.FINE);
        }
        wand.set(ModDataComponents.VIS.get(), filled);
        return wand;
    }

    @GameTest(template = TEMPLATE)
    public static void forceMakesABoltHurtMore(GameTestHelper helper) {
        Player caster = helper.makeMockPlayer(GameType.SURVIVAL);
        LivingEntity plain = helper.spawn(EntityType.PIG, new BlockPos(2, 2, 2));
        LivingEntity forced = helper.spawn(EntityType.PIG, new BlockPos(4, 2, 2));
        float whole = plain.getHealth();

        me.moonscenty.thaumicrekindled.wand.spell.Shock.cast(helper.getLevel(), caster, wand("shock"),
                new net.minecraft.world.phys.EntityHitResult(plain), 0);
        me.moonscenty.thaumicrekindled.wand.spell.Shock.cast(helper.getLevel(), caster,
                wand("shock", FocusUpgrade.POTENCY, FocusUpgrade.POTENCY),
                new net.minecraft.world.phys.EntityHitResult(forced), 0);

        helper.assertTrue(plain.getHealth() < whole, "the plain bolt landed");
        helper.assertTrue(forced.getHealth() < plain.getHealth(), "and the forced one landed harder");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void chainingJumpsToWhatIsStandingNear(GameTestHelper helper) {
        Player caster = helper.makeMockPlayer(GameType.SURVIVAL);
        LivingEntity first = helper.spawn(EntityType.PIG, new BlockPos(3, 2, 3));
        LivingEntity beside = helper.spawn(EntityType.PIG, new BlockPos(4, 2, 3));
        float whole = beside.getHealth();

        me.moonscenty.thaumicrekindled.wand.spell.Shock.cast(helper.getLevel(), caster,
                wand("shock", FocusUpgrade.CHAIN_LIGHTNING),
                new net.minecraft.world.phys.EntityHitResult(first), 0);

        helper.assertTrue(beside.getHealth() < whole, "the bolt jumped to the one standing beside it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void earthShockNeedsNothingToAimAt(GameTestHelper helper) {
        Player caster = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertTrue(me.moonscenty.thaumicrekindled.wand.spell.Shock.cast(helper.getLevel(), caster,
                        wand("shock"), net.minecraft.world.phys.BlockHitResult.miss(
                                net.minecraft.world.phys.Vec3.ZERO, Direction.UP, BlockPos.ZERO), 0),
                "a plain bolt goes off at nothing too");
        helper.assertTrue(me.moonscenty.thaumicrekindled.wand.spell.Shock.cast(helper.getLevel(), caster,
                        wand("shock", FocusUpgrade.EARTH_SHOCK), net.minecraft.world.phys.BlockHitResult.miss(
                                net.minecraft.world.phys.Vec3.ZERO, Direction.UP, BlockPos.ZERO), 0),
                "a ball only wants a floor");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anArchitectChoosesTheTradeArea(GameTestHelper helper) {
        Player caster = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack wand = wand("trade", FocusUpgrade.ARCHITECT);
        helper.assertValueEqual(me.moonscenty.thaumicrekindled.wand.spell.Swapping.chosen(wand),
                new me.moonscenty.thaumicrekindled.wand.ArchitectArea(3, 3, 0), "it starts at its widest");

        me.moonscenty.thaumicrekindled.wand.spell.Swapping.setArea(caster, wand);
        helper.assertValueEqual(me.moonscenty.thaumicrekindled.wand.spell.Swapping.chosen(wand),
                new me.moonscenty.thaumicrekindled.wand.ArchitectArea(0, 0, 0), "past the most it wraps to one block");
        me.moonscenty.thaumicrekindled.wand.spell.Swapping.setArea(caster, wand);
        caster.setShiftKeyDown(true);
        me.moonscenty.thaumicrekindled.wand.spell.Swapping.setArea(caster, wand);
        caster.setShiftKeyDown(false);
        me.moonscenty.thaumicrekindled.wand.spell.Swapping.setArea(caster, wand);
        helper.assertValueEqual(me.moonscenty.thaumicrekindled.wand.spell.Swapping.chosen(wand),
                new me.moonscenty.thaumicrekindled.wand.ArchitectArea(2, 1, 1), "sneaking picks one side to widen");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void withoutAnArchitectTheKeyDoesNothing(GameTestHelper helper) {
        Player caster = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack wand = wand("trade");
        me.moonscenty.thaumicrekindled.wand.spell.Swapping.setArea(caster, wand);
        helper.assertTrue(WandItem.focus(wand).get(ModDataComponents.FOCUS_AREA.get()) == null,
                "nothing was set");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void silkTouchTakesTheBlockUpWhole(GameTestHelper helper) {
        Player caster = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos at = new BlockPos(2, 2, 2);
        helper.setBlock(at, net.minecraft.world.level.block.Blocks.STONE);
        ItemStack wand = wand("excavation", FocusUpgrade.POTENCY, FocusUpgrade.POTENCY,
                FocusUpgrade.POTENCY, FocusUpgrade.POTENCY, FocusUpgrade.SILK_TOUCH);

        net.minecraft.world.phys.BlockHitResult struck = new net.minecraft.world.phys.BlockHitResult(
                net.minecraft.world.phys.Vec3.ZERO, Direction.UP, helper.absolutePos(at), false);
        for (int tick = 0; tick < 20; tick++) {
            me.moonscenty.thaumicrekindled.wand.spell.Excavation.cast(helper.getLevel(), caster, wand, struck, tick);
        }
        helper.runAfterDelay(5, () -> {
            helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.AIR, at);
            helper.assertItemEntityPresent(net.minecraft.world.level.block.Blocks.STONE.asItem(), at, 3.0);
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void aPlainFocusIsUnchanged(GameTestHelper helper) {
        for (String kind : ModItems.FOCI.keySet()) {
            ItemStack focus = focus(kind);
            helper.assertTrue(FocusUpgrades.on(focus).isEmpty(), kind + " starts with nothing in it");
            helper.assertTrue(FocusUpgrades.tuned(focus) == ModItems.FOCI.get(kind).get().base(),
                    kind + " is itself until something is worked in");
        }
        ItemStack wand = WandItem.of(ModWandParts.GREATWOOD, ModWandParts.IRON);
        WandItem.setFocus(wand, focus("frost"));
        helper.assertTrue(Casting.fitted(wand) != null, "and a wand can read it off the end of itself");
        helper.succeed();
    }
}
