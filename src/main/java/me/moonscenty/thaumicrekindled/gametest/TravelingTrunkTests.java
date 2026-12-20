package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.item.golem.TravelingTrunkItem;
import me.moonscenty.thaumicrekindled.menu.TravelingTrunkMenu;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class TravelingTrunkTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static TravelingTrunk trunk(GameTestHelper helper, int upgrade) {
        for (int x = 0; x < 10; x++) {
            for (int z = 0; z < 10; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        TravelingTrunk trunk = ModEntities.TRAVELING_TRUNK.get().create(helper.getLevel());
        Vec3 at = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        trunk.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        trunk.setUpgrade(upgrade);
        helper.getLevel().addFreshEntity(trunk);
        return trunk;
    }

    private static AABB around(GameTestHelper helper) {
        return new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(12.0);
    }

    @GameTest(template = TEMPLATE)
    public static void aWaterTrunkShrugsOffHarm(GameTestHelper helper) {
        TravelingTrunk plain = trunk(helper, GolemParts.NO_UPGRADE);
        TravelingTrunk warded = trunk(helper, GolemParts.WATER);
        warded.hurt(helper.getLevel().damageSources().generic(), 20.0F);
        plain.hurt(helper.getLevel().damageSources().cactus(), 20.0F);
        helper.assertTrue(warded.getHealth() == 75.0F, "water keeps every hit off");
        helper.assertTrue(plain.getHealth() == 75.0F, "cactus never hurts a trunk");
        plain.invulnerableTime = 0;
        plain.hurt(helper.getLevel().damageSources().generic(), 20.0F);
        helper.assertTrue(plain.getHealth() < 75.0F, "a plain trunk can be hurt");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anEarthTrunkHoldsARowMore(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        TravelingTrunk plain = trunk(helper, GolemParts.NO_UPGRADE);
        TravelingTrunk earth = trunk(helper, GolemParts.EARTH);
        TravelingTrunkMenu small = new TravelingTrunkMenu(0, player.getInventory(), plain);
        TravelingTrunkMenu large = new TravelingTrunkMenu(1, player.getInventory(), earth);
        helper.assertTrue(small.slots.size() == 27 + 36, "three rows by default");
        helper.assertTrue(large.slots.size() == 36 + 36, "four rows with earth");
        helper.assertTrue(earth.isOpen(), "opening lifts the lid");
        small.clickMenuButton(player, TravelingTrunkMenu.STAY);
        helper.assertTrue(plain.stays(), "the button tells it to stay");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aFedTrunkHealsAndTakesOneUpgrade(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        TravelingTrunk trunk = trunk(helper, GolemParts.NO_UPGRADE);
        trunk.setHealth(50.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD, 2));
        trunk.interact(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(trunk.getHealth() == 55.0F, "bread heals five");
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "one loaf eaten");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GOLEM_UPGRADES.get(GolemParts.AIR)
                .get()));
        trunk.interact(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(trunk.upgrade() == GolemParts.AIR, "the upgrade is fitted");
        helper.assertTrue(player.getMainHandItem().isEmpty(), "the upgrade is used up");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.GOLEM_UPGRADES.get(GolemParts.FIRE)
                .get()));
        trunk.interact(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(trunk.upgrade() == GolemParts.AIR, "only one upgrade fits");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void anEntropyTrunkSwallowsLooseItems(GameTestHelper helper) {
        TravelingTrunk trunk = trunk(helper, GolemParts.ENTROPY);
        Vec3 at = helper.absoluteVec(new Vec3(6.5, 2.2, 4.5));
        ItemEntity loose = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, new ItemStack(Items.APPLE, 3));
        loose.setDeltaMovement(Vec3.ZERO);
        helper.getLevel().addFreshEntity(loose);
        helper.succeedWhen(() -> helper.assertTrue(trunk.inventory.countItem(Items.APPLE) == 3,
                "the apples end up inside"));
    }

    @GameTest(template = TEMPLATE)
    public static void theBellPacksAnOrderTrunkWithItsBelongings(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        TravelingTrunk ordered = trunk(helper, GolemParts.ORDER);
        ordered.inventory.setItem(3, new ItemStack(Items.DIAMOND, 5));
        helper.assertTrue(TravelingTrunkItem.pickUp(ordered, player), "the bell takes it");
        helper.assertTrue(ordered.isRemoved(), "the trunk is gone");
        ItemStack packed = helper.getLevel().getEntitiesOfClass(ItemEntity.class, around(helper)).stream()
                .map(ItemEntity::getItem).filter(stack -> stack.is(ModItems.TRAVELING_TRUNK.get())).findFirst()
                .orElseThrow();
        helper.assertTrue(packed.has(ModDataComponents.TRUNK_ITEMS.get()), "the diamonds travel inside");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, around(helper)).stream()
                .noneMatch(item -> item.getItem().is(Items.DIAMOND)), "nothing spills");
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 2.0, 2.5));
        TravelingTrunk unpacked = TravelingTrunkItem.spawn(helper.getLevel(), at.x, at.y, at.z, packed, player);
        helper.assertTrue(unpacked.inventory.getItem(3).is(Items.DIAMOND) && unpacked.inventory.getItem(3)
                .getCount() == 5, "the diamonds come back out");
        helper.assertTrue(unpacked.upgrade() == GolemParts.ORDER, "the upgrade stays");
        helper.assertTrue(player.getUUID().equals(unpacked.getOwnerUUID()), "the placer owns it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theBellEmptiesAPlainTrunk(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        TravelingTrunk plain = trunk(helper, GolemParts.NO_UPGRADE);
        plain.inventory.setItem(0, new ItemStack(Items.EMERALD, 2));
        TravelingTrunk warded = trunk(helper, GolemParts.WATER);
        warded.setOwner(java.util.UUID.randomUUID());
        helper.assertFalse(TravelingTrunkItem.pickUp(warded, player), "a stranger cannot take a water trunk");
        helper.assertTrue(TravelingTrunkItem.pickUp(plain, player), "the bell takes it");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, around(helper)).stream()
                .anyMatch(item -> item.getItem().is(Items.EMERALD)), "its items drop");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void advancingAGolemKeepsItsCore(GameTestHelper helper) {
        me.moonscenty.thaumicrekindled.crafting.InfusionRecipe recipe = helper.getLevel().getRecipeManager()
                .byKey(ThaumicRekindled.id("advanced_golem"))
                .map(holder -> (me.moonscenty.thaumicrekindled.crafting.InfusionRecipe) holder.value()).orElseThrow();
        ItemStack golem = new ItemStack(ModItems.GOLEM_PLACERS.get(me.moonscenty.thaumicrekindled.golem.GolemType.IRON).get());
        golem.set(ModDataComponents.GOLEM_BUILD.get(), new me.moonscenty.thaumicrekindled.golem.GolemBuild(GolemParts.GUARD,
                false, java.util.List.of(GolemParts.FIRE), "", java.util.List.of()));
        var input = new me.moonscenty.thaumicrekindled.crafting.InfusionInput(golem, java.util.List.of(
                new ItemStack(Items.REDSTONE), new ItemStack(Items.GLOWSTONE_DUST), new ItemStack(Items.GUNPOWDER),
                new ItemStack(me.moonscenty.thaumicrekindled.registry.ModBlocks.JAR.get()),
                new ItemStack(ModItems.ZOMBIE_BRAIN.get())));
        helper.assertTrue(recipe.matches(input, helper.getLevel()), "any golem goes in");
        ItemStack made = recipe.assemble(input, helper.getLevel().registryAccess());
        var build = me.moonscenty.thaumicrekindled.item.golem.GolemPlacerItem.build(made);
        helper.assertTrue(made.is(golem.getItem()), "the same golem comes out");
        helper.assertTrue(build.advanced(), "now advanced");
        helper.assertTrue(build.core() == GolemParts.GUARD && build.upgrades().equals(java.util.List.of(
                GolemParts.FIRE)), "core and upgrades stay");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aTrunkKeepsItselfThroughSaving(GameTestHelper helper) {
        TravelingTrunk trunk = trunk(helper, GolemParts.FIRE);
        java.util.UUID owner = java.util.UUID.randomUUID();
        trunk.setOwner(owner);
        trunk.setStay(true);
        trunk.inventory.setItem(20, new ItemStack(Items.STICK, 7));
        CompoundTag saved = trunk.saveWithoutId(new CompoundTag());
        TravelingTrunk loaded = ModEntities.TRAVELING_TRUNK.get().create(helper.getLevel());
        loaded.load(saved);
        helper.assertTrue(loaded.upgrade() == GolemParts.FIRE, "upgrade kept");
        helper.assertTrue(loaded.stays(), "stay kept");
        helper.assertTrue(owner.equals(loaded.getOwnerUUID()), "owner kept");
        helper.assertTrue(loaded.inventory.getItem(20).getCount() == 7, "items kept");
        helper.succeed();
    }
}
