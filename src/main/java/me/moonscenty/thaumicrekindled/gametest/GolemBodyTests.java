package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.GolemFetterBlock;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemBuild;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.golem.GolemType;
import me.moonscenty.thaumicrekindled.item.golem.GolemPlacerItem;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class GolemBodyTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static Golem golem(GameTestHelper helper, GolemType type, boolean advanced, int core) {
        Golem golem = ModEntities.GOLEM.get().create(helper.getLevel());
        Vec3 at = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        golem.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        golem.setHome(BlockPos.containing(at));
        golem.build(type, advanced, core, List.of(), "", Direction.UP);
        helper.getLevel().addFreshEntity(golem);
        return golem;
    }

    private static Player holding(GameTestHelper helper, ItemStack stack) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        Vec3 at = helper.absoluteVec(new Vec3(3.5, 2.0, 3.5));
        player.moveTo(at.x, at.y, at.z);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return player;
    }

    @GameTest(template = TEMPLATE)
    public static void aPlacedGolemTakesItsMaterialsStrengths(GameTestHelper helper) {
        BlockPos floor = new BlockPos(4, 1, 4);
        helper.setBlock(floor, Blocks.STONE);
        ItemStack placer = new ItemStack(ModItems.GOLEM_PLACERS.get(GolemType.IRON).get());
        Player player = holding(helper, placer);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(floor)), Direction.UP,
                helper.absolutePos(floor), false);
        placer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        List<Golem> golems = helper.getLevel().getEntitiesOfClass(Golem.class,
                new AABB(helper.absolutePos(floor)).inflate(3.0));
        helper.assertValueEqual(golems.size(), 1, "one golem set down");
        Golem golem = golems.get(0);
        helper.assertValueEqual(golem.getMaxHealth(), 35.0F, "iron holds 35 health");
        helper.assertValueEqual(golem.getArmorValue(), 15, "and 15 armour");
        helper.assertTrue(golem.fireImmune(), "iron does not burn");
        helper.assertValueEqual(golem.carryLimit(), 32, "iron carries 32");
        helper.assertTrue(placer.isEmpty(), "the placer is used up");
        helper.assertTrue(player.getUUID().equals(golem.owner()), "the golem knows who made it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aCoreGoesOnlyIntoAnEmptyGolem(GameTestHelper helper) {
        Golem golem = golem(helper, GolemType.WOOD, false, GolemParts.NO_CORE);
        ItemStack fill = new ItemStack(ModItems.GOLEM_CORES.get(GolemParts.FILL).get());
        Player player = holding(helper, fill);
        player.interactOn(golem, InteractionHand.MAIN_HAND);
        helper.assertValueEqual(golem.core(), GolemParts.FILL, "the core is fitted");
        helper.assertTrue(fill.isEmpty(), "and taken from the hand");
        helper.assertValueEqual(golem.inventory.getContainerSize(), 6, "a fill core holds six filters");
        ItemStack guard = new ItemStack(ModItems.GOLEM_CORES.get(GolemParts.GUARD).get());
        player.setItemInHand(InteractionHand.MAIN_HAND, guard);
        player.interactOn(golem, InteractionHand.MAIN_HAND);
        helper.assertValueEqual(golem.core(), GolemParts.FILL, "a second core does not replace the first");
        helper.assertValueEqual(guard.getCount(), 1, "and stays in the hand");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void upgradesFillFreeSlotsAtMostTwoOfAKind(GameTestHelper helper) {
        Golem golem = golem(helper, GolemType.THAUMIUM, true, GolemParts.GUARD);
        helper.assertValueEqual(golem.upgradeSlots(), 3, "thaumium has two slots and advanced adds one");
        ItemStack earth = new ItemStack(ModItems.GOLEM_UPGRADES.get(GolemParts.EARTH).get(), 3);
        Player player = holding(helper, earth);
        for (int time = 0; time < 3; time++) {
            player.interactOn(golem, InteractionHand.MAIN_HAND);
        }
        helper.assertValueEqual(golem.upgradeAmount(GolemParts.EARTH), 2, "no more than two of one kind");
        helper.assertValueEqual(earth.getCount(), 1, "the third stays in the hand");
        // 2 + strength (4 + 2 earth) + 2 earth again
        helper.assertValueEqual(golem.getAttributeBaseValue(Attributes.ATTACK_DAMAGE), 10.0, "earth hits twice");
        helper.assertValueEqual(golem.carryLimit(), 32 + 16 * 2, "each earth adds up to 16 carried");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void accessoriesChangeTheGolem(GameTestHelper helper) {
        Golem golem = golem(helper, GolemType.STONE, false, GolemParts.NO_CORE);
        Player player = holding(helper, new ItemStack(ModItems.GOLEM_ACCESSORIES.get(0).get()));
        player.interactOn(golem, InteractionHand.MAIN_HAND);
        helper.assertTrue(golem.wears(GolemParts.TOP_HAT), "the hat is worn");
        helper.assertValueEqual(golem.getMaxHealth(), 35.0F, "a top hat adds five health");
        ItemStack fez = new ItemStack(ModItems.GOLEM_ACCESSORIES.get(3).get());
        player.setItemInHand(InteractionHand.MAIN_HAND, fez);
        player.interactOn(golem, InteractionHand.MAIN_HAND);
        helper.assertFalse(golem.wears(GolemParts.FEZ), "a fez will not go over a hat");
        helper.assertValueEqual(fez.getCount(), 1, "and is kept");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GOLEM_ACCESSORIES.get(6).get()));
        player.interactOn(golem, InteractionHand.MAIN_HAND);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GOLEM_ACCESSORIES.get(5).get()));
        player.interactOn(golem, InteractionHand.MAIN_HAND);
        helper.assertValueEqual(golem.getArmorValue(), 12 + 4 + 1, "plating and visor add armour");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theBellPicksAGolemUpWhole(GameTestHelper helper) {
        Golem golem = golem(helper, GolemType.CLAY, true, GolemParts.FILL);
        golem.inventory.setItem(2, new ItemStack(Blocks.COBBLESTONE, 64));
        ItemStack bell = new ItemStack(ModItems.GOLEMANCERS_BELL.get());
        Player player = holding(helper, bell);
        helper.assertTrue(bell.getItem().onLeftClickEntity(bell, player, golem), "the bell takes the golem");
        helper.assertTrue(golem.isRemoved(), "the golem is gone");
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(helper.absolutePos(new BlockPos(4, 2, 4))).inflate(3.0));
        helper.assertValueEqual(drops.size(), 1, "only its placer drops");
        ItemStack placer = drops.get(0).getItem();
        helper.assertTrue(placer.is(ModItems.GOLEM_PLACERS.get(GolemType.CLAY).get()), "a clay golem placer");
        GolemBuild build = GolemPlacerItem.build(placer);
        helper.assertTrue(build.advanced() && build.core() == GolemParts.FILL, "it keeps its core and wits");
        helper.assertValueEqual(build.inventory().size(), 1, "and what it was told to fetch");
        helper.assertValueEqual(build.inventory().get(0).count(), 64, "to the count");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theFocusKeyClearsEveryMark(GameTestHelper helper) {
        Golem golem = golem(helper, GolemType.WOOD, false, GolemParts.EMPTY);
        ItemStack bell = new ItemStack(ModItems.GOLEMANCERS_BELL.get());
        Player player = holding(helper, bell);
        player.interactOn(golem, InteractionHand.MAIN_HAND);
        List<me.moonscenty.thaumicrekindled.golem.GolemMarker> marks = List.of(new me.moonscenty.thaumicrekindled.golem.GolemMarker(
                helper.absolutePos(new BlockPos(2, 2, 2)), helper.getLevel().dimension(), net.minecraft.core.Direction.UP,
                me.moonscenty.thaumicrekindled.golem.GolemMarker.ANY));
        golem.setMarkers(marks);
        bell.set(me.moonscenty.thaumicrekindled.registry.ModDataComponents.GOLEM_MARKERS.get(), marks);
        me.moonscenty.thaumicrekindled.item.golem.GolemBellItem.clearMarkers(bell, player);
        helper.assertTrue(golem.markers().isEmpty(), "the golem forgets its marks");
        helper.assertTrue(me.moonscenty.thaumicrekindled.item.golem.GolemBellItem.markers(bell).isEmpty(),
                "and so does the bell");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPoweredFetterStillsAGolem(GameTestHelper helper) {
        BlockPos fetter = new BlockPos(4, 1, 4);
        helper.setBlock(fetter, ModBlocks.GOLEM_FETTER.get());
        helper.setBlock(fetter.east(), Blocks.REDSTONE_BLOCK);
        helper.assertBlockProperty(fetter, GolemFetterBlock.POWERED, true);
        Golem golem = golem(helper, GolemType.WOOD, false, GolemParts.GUARD);
        helper.runAfterDelay(2, () -> {
            helper.assertValueEqual(golem.getSpeed(), 0.0F, "a fettered golem does not move");
            helper.setBlock(fetter.east(), Blocks.AIR);
            helper.assertBlockProperty(fetter, GolemFetterBlock.POWERED, false);
            helper.runAfterDelay(2, () -> {
                helper.assertTrue(golem.getSpeed() > 0.0F, "freed, it moves again");
                helper.succeed();
            });
        });
    }

    @GameTest(template = TEMPLATE)
    public static void aGolemIsSavedWhole(GameTestHelper helper) {
        Golem golem = golem(helper, GolemType.TALLOW, true, GolemParts.EMPTY);
        golem.flipToggle(Golem.IGNORE_DAMAGE);
        golem.setColour(1, 4);
        Player player = holding(helper, new ItemStack(ModItems.GOLEM_UPGRADES.get(GolemParts.FIRE).get()));
        player.interactOn(golem, InteractionHand.MAIN_HAND);
        CompoundTag tag = new CompoundTag();
        golem.saveWithoutId(tag);
        Golem copy = ModEntities.GOLEM.get().create(helper.getLevel());
        copy.load(tag);
        helper.assertTrue(copy.golemType() == GolemType.TALLOW && copy.advanced(), "type and wits survive");
        helper.assertValueEqual(copy.core(), GolemParts.EMPTY, "so does the core");
        helper.assertValueEqual(copy.upgradeAmount(GolemParts.FIRE), 1, "and the upgrade");
        helper.assertValueEqual(copy.inventory.getContainerSize(), 12, "fire doubles the filters");
        helper.assertValueEqual(copy.colour(1), 4, "colours are kept");
        helper.assertTrue(copy.toggle(Golem.IGNORE_DAMAGE), "toggles are kept");
        helper.assertTrue(copy.home().equals(golem.home()), "home is kept");
        helper.succeed();
    }
}
