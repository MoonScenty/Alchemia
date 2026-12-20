package me.moonscenty.thaumicrekindled.gametest;

import java.util.UUID;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.ArcanePressurePlateBlock;
import me.moonscenty.thaumicrekindled.block.entity.OwnedBlockEntity;
import me.moonscenty.thaumicrekindled.item.ArcaneKeyItem;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class WardedArcanaTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static void door(GameTestHelper helper, BlockPos at, UUID owner) {
        helper.setBlock(at.below(), Blocks.STONE);
        BlockState lower = ModBlocks.ARCANE_DOOR.get().defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST);
        helper.setBlock(at, lower);
        helper.setBlock(at.above(), lower.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        ((OwnedBlockEntity) helper.getBlockEntity(at)).own(owner);
        ((OwnedBlockEntity) helper.getBlockEntity(at.above())).own(owner);
    }

    private static boolean open(GameTestHelper helper, BlockPos at) {
        return helper.getBlockState(at).getValue(DoorBlock.OPEN);
    }

    private static UseOnContext on(GameTestHelper helper, Player player, ItemStack stack, BlockPos at) {
        BlockPos absolute = helper.absolutePos(at);
        return new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, stack,
                new BlockHitResult(absolute.getCenter(), Direction.WEST, absolute, false));
    }

    private static void use(GameTestHelper helper, Player player, BlockPos at) {
        BlockPos absolute = helper.absolutePos(at);
        helper.getLevel().getBlockState(absolute).useWithoutItem(helper.getLevel(), player,
                new BlockHitResult(absolute.getCenter(), Direction.WEST, absolute, false));
    }

    @GameTest(template = TEMPLATE)
    public static void aDoorOpensForItsOwnerAndWhoeverHoldsItsKey(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 2, 1);
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        door(helper, at, owner.getUUID());
        use(helper, stranger, at);
        helper.assertFalse(open(helper, at), "the door will not move for a stranger");
        use(helper, owner, at.above());
        helper.assertTrue(open(helper, at), "it opens for its owner, from either half");
        use(helper, owner, at);

        ItemStack blank = new ItemStack(ModItems.IRON_ARCANE_KEY.get(), 2);
        blank.getItem().onItemUseFirst(blank, on(helper, stranger, blank, at));
        helper.assertValueEqual(blank.getCount(), 2, "a stranger cannot cut a key");
        blank.getItem().onItemUseFirst(blank, on(helper, owner, blank, at.above()));
        helper.assertValueEqual(blank.getCount(), 1, "the owner spends a blank");
        ItemStack cut = owner.getInventory().items.stream()
                .filter(stack -> stack.has(ModDataComponents.KEY_LOCK.get())).findFirst().orElseThrow();
        helper.assertValueEqual(cut.get(ModDataComponents.KEY_LOCK.get()),
                new ArcaneKeyItem.Lock(helper.absolutePos(at), false), "the key is cut for the lower half");

        cut.getItem().onItemUseFirst(cut, on(helper, stranger, cut, at));
        helper.assertTrue(cut.isEmpty(), "the key is spent");
        use(helper, stranger, at.above());
        helper.assertTrue(open(helper, at), "and its holder is let in for good");

        ItemStack iron = new ItemStack(ModItems.IRON_ARCANE_KEY.get());
        iron.getItem().onItemUseFirst(iron, on(helper, stranger, iron, at));
        helper.assertValueEqual(iron.getCount(), 1, "an iron key's holder cannot cut keys");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void anOwnersPlateOpensAndClosesTheDoor(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 2, 1);
        BlockPos plate = at.east();
        UUID owner = UUID.randomUUID();
        door(helper, at, owner);
        helper.setBlock(plate.below(), Blocks.STONE);
        helper.setBlock(plate, ModBlocks.ARCANE_PRESSURE_PLATE.get());
        ((OwnedBlockEntity) helper.getBlockEntity(plate)).own(owner);
        helper.spawnItem(Items.STONE, plate.getX() + 0.5F, plate.getY() + 0.1F, plate.getZ() + 0.5F);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(open(helper, at), "a weight on the plate opens the door"))
                .thenExecute(() -> helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                        new net.minecraft.world.phys.AABB(helper.absolutePos(plate)).inflate(1.0))
                        .forEach(ItemEntity::discard))
                .thenWaitUntil(() -> helper.assertFalse(open(helper, at), "and lifting it shuts it"))
                .thenExecute(() -> helper.assertBlockProperty(plate, ArcanePressurePlateBlock.PRESSED, false))
                .thenSucceed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aStrangersPlateDoesNothingToTheDoor(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 2, 1);
        BlockPos plate = at.east();
        door(helper, at, UUID.randomUUID());
        helper.setBlock(plate.below(), Blocks.STONE);
        helper.setBlock(plate, ModBlocks.ARCANE_PRESSURE_PLATE.get());
        ((OwnedBlockEntity) helper.getBlockEntity(plate)).own(UUID.randomUUID());
        helper.spawnItem(Items.STONE, plate.getX() + 0.5F, plate.getY() + 0.1F, plate.getZ() + 0.5F);
        helper.runAfterDelay(40, () -> {
            helper.assertBlockProperty(plate, ArcanePressurePlateBlock.PRESSED, true);
            helper.assertFalse(open(helper, at), "the door ignores a plate not of its people");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aPlateForItsPeopleAloneIgnoresEverythingElse(GameTestHelper helper) {
        BlockPos plate = new BlockPos(1, 2, 1);
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.setBlock(plate.below(), Blocks.STONE);
        helper.setBlock(plate, ModBlocks.ARCANE_PRESSURE_PLATE.get());
        ((OwnedBlockEntity) helper.getBlockEntity(plate)).own(owner.getUUID());
        use(helper, stranger, plate);
        helper.assertBlockProperty(plate, ArcanePressurePlateBlock.SETTING, 0);
        use(helper, owner, plate);
        use(helper, owner, plate);
        helper.assertBlockProperty(plate, ArcanePressurePlateBlock.SETTING, 2);
        helper.spawnItem(Items.STONE, plate.getX() + 0.5F, plate.getY() + 0.1F, plate.getZ() + 0.5F);
        helper.runAfterDelay(40, () -> {
            helper.assertBlockProperty(plate, ArcanePressurePlateBlock.PRESSED, false);
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void onlyTheOwnersWandLiftsWardedGlassOut(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 2, 1);
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.setBlock(at, ModBlocks.WARDED_GLASS.get());
        ((OwnedBlockEntity) helper.getBlockEntity(at)).own(owner.getUUID());
        ItemStack wand = ModItems.WAND.get().getDefaultInstance();
        wand.getItem().onItemUseFirst(wand, on(helper, stranger, wand, at));
        helper.assertBlockPresent(ModBlocks.WARDED_GLASS.get(), at);
        wand.getItem().onItemUseFirst(wand, on(helper, owner, wand, at));
        helper.assertBlockNotPresent(ModBlocks.WARDED_GLASS.get(), at);
        helper.assertItemEntityPresent(ModBlocks.WARDED_GLASS.get().asItem(), at, 1.0);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theOwnersWandTakesTheWholeDoor(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 2, 1);
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        door(helper, at, owner.getUUID());
        ItemStack wand = ModItems.WAND.get().getDefaultInstance();
        wand.getItem().onItemUseFirst(wand, on(helper, owner, wand, at.above()));
        helper.assertBlockNotPresent(ModBlocks.ARCANE_DOOR.get(), at);
        helper.assertBlockNotPresent(ModBlocks.ARCANE_DOOR.get(), at.above());
        helper.assertItemEntityCountIs(ModBlocks.ARCANE_DOOR.get().asItem(), at, 2.0, 1);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anEnderPearlNearAWardIsTornApart(GameTestHelper helper) {
        BlockPos at = new BlockPos(1, 2, 1);
        helper.setBlock(at, ModBlocks.WARDED_GLASS.get());
        ThrownEnderpearl near = new ThrownEnderpearl(EntityType.ENDER_PEARL, helper.getLevel());
        near.setPos(helper.absoluteVec(at.offset(4, 3, 0).getCenter()));
        helper.assertFalse(helper.getLevel().addFreshEntity(near), "a pearl within five blocks never lands");
        ThrownEnderpearl far = new ThrownEnderpearl(EntityType.ENDER_PEARL, helper.getLevel());
        far.setPos(helper.absoluteVec(at.offset(7, 0, 0).getCenter()));
        helper.assertTrue(helper.getLevel().addFreshEntity(far), "one further off flies on");
        far.discard();
        helper.succeed();
    }
}
