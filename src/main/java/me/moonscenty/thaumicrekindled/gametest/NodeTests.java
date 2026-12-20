package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlock;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.aura.node.NodeGeneration;
import me.moonscenty.thaumicrekindled.aura.node.NodeModifier;
import me.moonscenty.thaumicrekindled.aura.node.NodeTapping;
import me.moonscenty.thaumicrekindled.aura.node.NodeType;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import me.moonscenty.thaumicrekindled.research.ScanTarget;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class NodeTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HERE = new BlockPos(4, 4, 4);

    private static AuraNodeBlockEntity node(GameTestHelper helper, NodeType type, NodeModifier modifier,
            AspectList aspects) {
        BlockPos at = helper.absolutePos(HERE);
        NodeGeneration.createNodeAt(helper.getLevel(), at, type, modifier, aspects);
        return (AuraNodeBlockEntity) helper.getLevel().getBlockEntity(at);
    }

    private static void run(GameTestHelper helper, AuraNodeBlockEntity node, int ticks) {
        ServerLevel level = helper.getLevel();
        for (int i = 0; i < ticks; i++) {
            AuraNodeBlockEntity.tick(level, node.getBlockPos(), node.getBlockState(), node);
        }
    }

    @GameTest(template = TEMPLATE)
    public static void aNodeIsMadeFromTheLandAndStartsFull(GameTestHelper helper) {
        BlockPos at = helper.absolutePos(HERE);
        NodeGeneration.createRandomNodeAt(helper.getLevel(), at, RandomSource.create(1L), false, false, false);
        helper.assertBlockPresent(ModBlocks.AURA_NODE.get(), HERE);
        AuraNodeBlockEntity node = (AuraNodeBlockEntity) helper.getLevel().getBlockEntity(at);
        helper.assertTrue(node != null && !node.aspectKeys().isEmpty(), "a node should hold some aspects");
        for (var aspect : node.aspectKeys()) {
            helper.assertValueEqual(node.amount(aspect), node.baseOf(aspect), "a new node is full of " + aspect);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void oddNodesAreAboutOneInEighteen(GameTestHelper helper) {
        BlockPos at = helper.absolutePos(HERE);
        RandomSource random = RandomSource.create(2L);
        int drawn = 2000;
        int odd = 0;
        for (int i = 0; i < drawn; i++) {
            NodeGeneration.createRandomNodeAt(helper.getLevel(), at, random, false, false, false);
            NodeType type = ((AuraNodeBlockEntity) helper.getLevel().getBlockEntity(at)).type();
            helper.assertTrue(type != NodeType.TAINTED, "no tainted node away from the tainted land");
            if (type != NodeType.NORMAL) {
                odd++;
            }
        }
        helper.assertTrue(odd > 70 && odd < 160, "about one in eighteen of 2000, got " + odd);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aSilverwoodNodeIsPure(GameTestHelper helper) {
        BlockPos at = helper.absolutePos(HERE);
        NodeGeneration.createRandomNodeAt(helper.getLevel(), at, RandomSource.create(3L), true, false, false);
        AuraNodeBlockEntity node = (AuraNodeBlockEntity) helper.getLevel().getBlockEntity(at);
        helper.assertValueEqual(node.type(), NodeType.PURE, "type");
        helper.assertTrue(node.baseOf(ModAspects.LIFE) > 0 || node.baseOf(ModAspects.ORDER) > 0,
                "a pure node holds victus or ordo");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aDrainedNodeRegrowsOneEveryThirtySeconds(GameTestHelper helper) {
        AuraNodeBlockEntity node = node(helper, NodeType.NORMAL, null, AspectList.of(ModAspects.AIR, 10));
        node.takeFromContainer(ModAspects.AIR, 5);
        run(helper, node, 599);
        helper.assertValueEqual(node.amount(ModAspects.AIR), 5, "nothing yet");
        run(helper, node, 1);
        helper.assertValueEqual(node.amount(ModAspects.AIR), 6, "one back after 600 ticks");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aStabilizerBelowSlowsRegrowth(GameTestHelper helper) {
        helper.setBlock(HERE.below(), ModBlocks.NODE_STABILIZER.get());
        AuraNodeBlockEntity node = node(helper, NodeType.NORMAL, null, AspectList.of(ModAspects.AIR, 10));
        node.takeFromContainer(ModAspects.AIR, 5);
        run(helper, node, 600);
        helper.assertValueEqual(node.lock(), 1, "held by the stabilizer");
        helper.assertValueEqual(node.amount(ModAspects.AIR), 5, "half as fast");
        run(helper, node, 600);
        helper.assertValueEqual(node.amount(ModAspects.AIR), 6, "one back after 1200 ticks");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPoweredStabilizerHoldsNothing(GameTestHelper helper) {
        helper.setBlock(HERE.below(), ModBlocks.NODE_STABILIZER.get());
        helper.setBlock(HERE.below().east(), Blocks.REDSTONE_BLOCK);
        AuraNodeBlockEntity node = node(helper, NodeType.NORMAL, null, AspectList.of(ModAspects.AIR, 10));
        run(helper, node, 1);
        helper.assertValueEqual(node.lock(), 0, "a powered stabilizer lets go");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anEmptiedKnotIsJustWoodAgain(GameTestHelper helper) {
        helper.setBlock(HERE, ModBlocks.SILVERWOOD_KNOT.get());
        AuraNodeBlockEntity node = node(helper, NodeType.PURE, NodeModifier.FADING, AspectList.of(ModAspects.AIR, 1));
        node.takeFromContainer(ModAspects.AIR, 1);
        run(helper, node, 1200);
        helper.assertBlockPresent(ModBlocks.SILVERWOOD.log().get(), HERE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aWandHeldToANodeDrawsFromIt(GameTestHelper helper) {
        AuraNodeBlockEntity node = node(helper, NodeType.NORMAL, null, AspectList.of(ModAspects.AIR, 10));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack wand = WandItem.of(ModWandParts.GREATWOOD, ModWandParts.GOLD);
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        helper.assertTrue(NodeTapping.start(player, InteractionHand.MAIN_HAND, node.getBlockPos()), "tapping starts");
        NodeTapping.tick(player, player.getMainHandItem(), 0);
        helper.assertValueEqual(node.amount(ModAspects.AIR), 9, "the node gave one");
        helper.assertValueEqual(((WandItem) wand.getItem()).held(player.getMainHandItem(), ModAspects.AIR), 1,
                "and the wand got one vis");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aNodeReadsAsWhatItIsMadeOf(GameTestHelper helper) {
        AuraNodeBlockEntity node = node(helper, NodeType.HUNGRY, null, AspectList.of(ModAspects.AIR, 50));
        AspectList read = new ScanTarget.OfNode(node).aspects();
        helper.assertValueEqual(read.get(ModAspects.AIR), 5, "a tenth of its aer");
        helper.assertValueEqual(read.get(ModAspects.HUNGER), 4, "and the mark of a hungry node");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aBrokenNodeLeavesEssence(GameTestHelper helper) {
        AuraNodeBlockEntity node = node(helper, NodeType.NORMAL, null,
                AspectList.of(ModAspects.AIR, 20).add(ModAspects.FIRE, 4));
        AuraNodeBlock.spill(helper.getLevel(), node.getBlockPos(), node);
        int essence = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                        new AABB(node.getBlockPos()).inflate(2.0))
                .stream().filter(item -> item.getItem().is(ModItems.WISPY_ESSENCE.get())).mapToInt(
                        item -> item.getItem().getCount()).sum();
        helper.assertValueEqual(essence, 3, "three for twenty aer, none for four ignis");
        helper.succeed();
    }
}
