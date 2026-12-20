package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.aura.node.NodeGeneration;
import me.moonscenty.thaumicrekindled.aura.node.NodeModifier;
import me.moonscenty.thaumicrekindled.aura.node.NodeType;
import me.moonscenty.thaumicrekindled.block.ItemGrateBlock;
import me.moonscenty.thaumicrekindled.block.NodeJarBlock;
import me.moonscenty.thaumicrekindled.block.WardedBlock;
import me.moonscenty.thaumicrekindled.block.entity.NodeJarBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.RechargePedestalBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.WardedBlockEntity;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import me.moonscenty.thaumicrekindled.wand.spell.Wards;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class SmallArcanaTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void anOpenGrateLetsItemsThroughAndASignalShutsIt(GameTestHelper helper) {
        BlockPos at = new BlockPos(2, 3, 2);
        helper.setBlock(at, ModBlocks.ITEM_GRATE.get());
        BlockPos where = helper.absolutePos(at);
        ItemEntity item = new ItemEntity(EntityType.ITEM, helper.getLevel());
        BlockState open = helper.getBlockState(at);
        helper.assertTrue(open.getCollisionShape(helper.getLevel(), where, CollisionContext.of(item)).isEmpty(),
                "an open grate does not stop an item");
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertFalse(open.getCollisionShape(helper.getLevel(), where, CollisionContext.of(player)).isEmpty(),
                "but it holds a player up");

        ItemStack left = ItemGrateBlock.feed(helper.getLevel(), where, open).insertItem(0,
                new ItemStack(Items.APPLE, 3), false);
        helper.assertTrue(left.isEmpty(), "whatever is fed in is taken");
        List<ItemEntity> dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                new AABB(where).inflate(1.0));
        helper.assertTrue(dropped.stream().anyMatch(drop -> drop.getItem().is(Items.APPLE)
                && drop.getItem().getCount() == 3 && drop.getY() < where.getY() + 1.0), "and falls out underneath");

        helper.setBlock(at.east(), Blocks.REDSTONE_BLOCK);
        BlockState shut = helper.getBlockState(at);
        helper.assertFalse(shut.getValue(ItemGrateBlock.OPEN), "a signal closes it");
        helper.assertFalse(shut.getCollisionShape(helper.getLevel(), where, CollisionContext.of(item)).isEmpty(),
                "and then items rest on it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void anAdvancedStabilizerLocksTheNodeHarder(GameTestHelper helper) {
        BlockPos under = new BlockPos(2, 2, 2);
        helper.setBlock(under, ModBlocks.ADVANCED_NODE_STABILIZER.get());
        NodeGeneration.createNodeAt(helper.getLevel(), helper.absolutePos(under.above()), NodeType.NORMAL, null,
                AspectList.of(ModAspects.AIR, 20));
        helper.succeedWhen(() -> helper.assertValueEqual(
                ((AuraNodeBlockEntity) helper.getBlockEntity(under.above())).lock(), 2, "the lock"));
    }

    private static int primalsOn(RechargePedestalBlockEntity pedestal) {
        ItemStack held = pedestal.getItem(0);
        WandItem wand = (WandItem) held.getItem();
        return wand.held(held, ModAspects.AIR) + wand.held(held, ModAspects.FIRE);
    }

    private static void tick(GameTestHelper helper, BlockPos at, RechargePedestalBlockEntity pedestal, int times) {
        BlockPos where = helper.absolutePos(at);
        for (int tick = 0; tick < times; tick++) {
            RechargePedestalBlockEntity.tick(helper.getLevel(), where, helper.getLevel().getBlockState(where),
                    pedestal);
        }
    }

    @GameTest(template = TEMPLATE)
    public static void theCompoundFocusBreaksCompoundVisIntoAPrimal(GameTestHelper helper) {
        BlockPos at = new BlockPos(2, 2, 2);
        BlockPos nodeAt = at.offset(4, 2, 0);
        NodeGeneration.createNodeAt(helper.getLevel(), helper.absolutePos(nodeAt), NodeType.NORMAL, null,
                AspectList.of(ModAspects.LIGHT, 20));
        var node = (AuraNodeBlockEntity) helper.getBlockEntity(nodeAt);
        helper.setBlock(at, ModBlocks.RECHARGE_PEDESTAL.get());
        var pedestal = (RechargePedestalBlockEntity) helper.getBlockEntity(at);
        pedestal.setItem(0, WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.GOLD));
        tick(helper, at, pedestal, 5);
        helper.assertValueEqual(node.amount(ModAspects.LIGHT), 20, "a bare pedestal leaves compound vis alone");

        helper.setBlock(at.above(), ModBlocks.COMPOUND_RECHARGE_FOCUS.get());
        tick(helper, at, pedestal, 5);
        helper.assertValueEqual(node.amount(ModAspects.LIGHT), 19, "with the focus on top it takes a point of lux");
        helper.assertValueEqual(primalsOn(pedestal), 1, "and the wand gets one point of a primal in it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aWardHoldsUntilItsOwnerLiftsIt(GameTestHelper helper) {
        BlockPos at = new BlockPos(2, 2, 2);
        helper.setBlock(at, Blocks.STONE_BRICKS);
        helper.setBlock(at.east(), Blocks.CHEST);
        Player owner = helper.makeMockPlayer(GameType.SURVIVAL);
        Player stranger = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos where = helper.absolutePos(at);
        helper.assertFalse(Wards.wardable(helper.getLevel(), helper.absolutePos(at.east())),
                "a chest cannot be warded");

        Wards.ward(helper.getLevel(), where, owner);
        helper.assertBlockPresent(ModBlocks.WARDED.get(), at);
        var ward = (WardedBlockEntity) helper.getBlockEntity(at);
        helper.assertTrue(ward.held().is(Blocks.STONE_BRICKS), "it wears the block it replaced");
        helper.assertTrue(WardedBlock.held(helper.getLevel(), where).is(Blocks.STONE_BRICKS), "and lends its looks");
        helper.assertTrue(helper.getBlockState(at).getDestroySpeed(helper.getLevel(), where) < 0.0F,
                "nothing can break it");
        helper.assertFalse(helper.getBlockState(at).getCollisionShape(helper.getLevel(), where).isEmpty(),
                "it is as solid as the block was");

        Wards.lift(helper.getLevel(), where, stranger);
        helper.assertBlockPresent(ModBlocks.WARDED.get(), at);
        Wards.lift(helper.getLevel(), where, owner);
        helper.assertBlockPresent(Blocks.STONE_BRICKS, at);
        helper.succeed();
    }

    private static void jarAround(GameTestHelper helper, BlockPos centre) {
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-1, -1, -1), centre.offset(1, 1, 1))) {
            if (!pos.equals(centre)) {
                helper.setBlock(pos, Blocks.GLASS);
            }
        }
        for (BlockPos pos : BlockPos.betweenClosed(centre.offset(-1, 2, -1), centre.offset(1, 2, 1))) {
            helper.setBlock(pos, Blocks.OAK_SLAB);
        }
    }

    @GameTest(template = TEMPLATE)
    public static void aNodeIsCaughtInAJarAndLetGo(GameTestHelper helper) {
        BlockPos centre = new BlockPos(3, 3, 3);
        NodeGeneration.createNodeAt(helper.getLevel(), helper.absolutePos(centre), NodeType.HUNGRY,
                NodeModifier.BRIGHT, AspectList.of(ModAspects.AIR, 20).add(ModAspects.FIRE, 7));
        String born = ((AuraNodeBlockEntity) helper.getBlockEntity(centre)).id();
        jarAround(helper, centre);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack wand = WandItem.brimming(WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.GOLD));
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);

        helper.assertFalse(NodeJarBlock.form(helper.getLevel(), helper.absolutePos(centre.north()), player, wand),
                "not without the research");
        player.setData(ModAttachments.KNOWLEDGE, PlayerKnowledge.of(player).withResearch(ThaumicRekindled.id("node_jar")));
        // original quirk: the search misses the bottom row of glass
        helper.assertFalse(NodeJarBlock.form(helper.getLevel(), helper.absolutePos(centre.north().below()), player,
                wand), "the bottom row does not answer");
        helper.assertTrue(NodeJarBlock.form(helper.getLevel(), helper.absolutePos(centre.north().above()), player,
                wand), "the glass above it does");
        helper.assertBlockPresent(ModBlocks.NODE_JAR.get(), centre);
        helper.assertBlockPresent(Blocks.AIR, centre.north());
        helper.assertBlockPresent(Blocks.AIR, centre.above(2));
        var jar = (NodeJarBlockEntity) helper.getBlockEntity(centre);
        var caught = jar.node().orElseThrow();
        helper.assertValueEqual(caught.aspects().get(ModAspects.AIR), 20, "the node keeps its vis");
        helper.assertValueEqual(caught.type(), NodeType.HUNGRY, "and its kind");
        helper.assertTrue(caught.modifier().isEmpty() || caught.modifier().get() == NodeModifier.BRIGHT,
                "a bright node is at worst dimmed to ordinary");

        helper.assertTrue(NodeJarBlock.release(helper.getLevel(), helper.absolutePos(centre), player),
                "a wand lets it go");
        var freed = (AuraNodeBlockEntity) helper.getBlockEntity(centre);
        helper.assertValueEqual(freed.amount(ModAspects.FIRE), 7, "with what it held");
        helper.assertValueEqual(freed.type(), NodeType.HUNGRY, "as what it was");
        helper.assertValueEqual(caught.id().orElseThrow(), born, "the jar remembers which node it is");
        helper.assertValueEqual(freed.id(), born, "and so does the node set free");
        helper.succeed();
    }
}
