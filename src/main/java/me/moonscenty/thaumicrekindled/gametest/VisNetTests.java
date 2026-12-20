package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.aura.node.NodeGeneration;
import me.moonscenty.thaumicrekindled.aura.node.NodeModifier;
import me.moonscenty.thaumicrekindled.aura.node.NodeType;
import me.moonscenty.thaumicrekindled.aura.visnet.EnergizedNodeBlockEntity;
import me.moonscenty.thaumicrekindled.aura.visnet.NodeTransducerBlockEntity;
import me.moonscenty.thaumicrekindled.aura.visnet.VisNet;
import me.moonscenty.thaumicrekindled.aura.visnet.VisRelayBlock;
import me.moonscenty.thaumicrekindled.aura.visnet.VisRelayBlockEntity;
import me.moonscenty.thaumicrekindled.aura.visnet.WorkbenchChargerBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.ArcaneWorkbenchBlockEntity;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class VisNetTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos NODE = new BlockPos(16, 8, 16);

    // the node needs its stabilizer and transducer in place first, or it bursts
    private static EnergizedNodeBlockEntity energized(GameTestHelper helper, AspectList aspects) {
        helper.setBlock(NODE.below(), ModBlocks.NODE_STABILIZER.get());
        helper.setBlock(NODE.above(), ModBlocks.NODE_TRANSDUCER.get());
        helper.setBlock(NODE, ModBlocks.ENERGIZED_NODE.get());
        EnergizedNodeBlockEntity node = (EnergizedNodeBlockEntity) helper.getBlockEntity(NODE);
        node.setAspects(aspects);
        node.setupNode();
        tick(helper, node);
        return node;
    }

    private static void tick(GameTestHelper helper, EnergizedNodeBlockEntity node) {
        EnergizedNodeBlockEntity.tick(helper.getLevel(), node.getBlockPos(), node.getBlockState(), node);
    }

    private static VisRelayBlockEntity relay(GameTestHelper helper, BlockPos at) {
        helper.setBlock(at.below(), Blocks.STONE);
        helper.setBlock(at, ModBlocks.VIS_RELAY.get().defaultBlockState().setValue(VisRelayBlock.FACING, Direction.UP));
        return (VisRelayBlockEntity) helper.getBlockEntity(at);
    }

    private static void link(GameTestHelper helper, VisRelayBlockEntity relay) {
        relay.nodeRefresh = true;
        VisRelayBlockEntity.tick(helper.getLevel(), relay.getBlockPos(), relay.getBlockState(), relay);
    }

    @GameTest(template = TEMPLATE)
    public static void anEnergizedNodeGivesTheRootOfEachPrimal(GameTestHelper helper) {
        // air 20 and light 16 make air 20 (the larger share) and fire 16
        EnergizedNodeBlockEntity node = energized(helper,
                AspectList.of(ModAspects.AIR, 20).add(ModAspects.LIGHT, 16));
        helper.assertValueEqual(node.visBase().get(ModAspects.AIR), 4, "root of 20");
        helper.assertValueEqual(node.visBase().get(ModAspects.FIRE), 4, "root of 16");
        helper.assertValueEqual(node.consumeVis(ModAspects.AIR, 10), 4, "a tick's worth");
        helper.assertValueEqual(node.consumeVis(ModAspects.AIR, 10), 0, "nothing more this tick");
        tick(helper, node);
        helper.assertValueEqual(node.consumeVis(ModAspects.AIR, 10), 4, "refilled next tick");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aBrightNodeGivesMore(GameTestHelper helper) {
        helper.setBlock(NODE.below(), ModBlocks.NODE_STABILIZER.get());
        helper.setBlock(NODE.above(), ModBlocks.NODE_TRANSDUCER.get());
        helper.setBlock(NODE, ModBlocks.ENERGIZED_NODE.get());
        EnergizedNodeBlockEntity node = (EnergizedNodeBlockEntity) helper.getBlockEntity(NODE);
        node.setModifier(NodeModifier.BRIGHT);
        node.setAspects(AspectList.of(ModAspects.AIR, 30));
        node.setupNode();
        helper.assertValueEqual(node.visBase().get(ModAspects.AIR), 6, "root of 36");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aRelayCarriesVisFromTheNode(GameTestHelper helper) {
        EnergizedNodeBlockEntity node = energized(helper, AspectList.eachPrimal(25));
        VisRelayBlockEntity near = relay(helper, NODE.east(5));
        link(helper, near);
        helper.assertTrue(near.parentNode() == node, "the relay hangs off the node");
        VisRelayBlockEntity far = relay(helper, NODE.east(11));
        link(helper, far);
        helper.assertTrue(far.parentNode() == near, "a relay out of the node's reach hangs off the near one");
        tick(helper, node);
        int got = VisNet.drainVis(helper.getLevel(), helper.absolutePos(NODE.east(16)), ModAspects.FIRE, 100);
        helper.assertValueEqual(got, 5, "five hundredths of fire a tick, through two relays");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aWallCutsTheLink(GameTestHelper helper) {
        energized(helper, AspectList.eachPrimal(25));
        for (int y = -2; y <= 2; y++) {
            for (int z = -2; z <= 2; z++) {
                helper.setBlock(NODE.east(3).offset(0, y, z), Blocks.STONE);
            }
        }
        VisRelayBlockEntity relay = relay(helper, NODE.east(5));
        link(helper, relay);
        helper.assertTrue(relay.parentNode() == null, "no link through stone");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void attunedRelaysOnlyJoinTheirOwn(GameTestHelper helper) {
        energized(helper, AspectList.eachPrimal(25));
        VisRelayBlockEntity near = relay(helper, NODE.east(5));
        near.attune(1);
        link(helper, near);
        helper.assertTrue(near.parentNode() != null, "the node takes any relay");
        VisRelayBlockEntity far = relay(helper, NODE.east(11));
        far.attune(2);
        link(helper, far);
        helper.assertTrue(far.parentNode() == null, "water does not join fire");
        far.attune(1);
        link(helper, far);
        helper.assertTrue(far.parentNode() == near, "fire joins fire");
        far.cycle();
        helper.assertValueEqual(far.colour(), 2, "a wand steps it on");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aShardSetsARelayAndABalancedOneClearsIt(GameTestHelper helper) {
        VisRelayBlockEntity relay = relay(helper, NODE);
        var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var fire = new ItemStack(me.moonscenty.thaumicrekindled.registry.ModItems.SHARDS
                .get(me.moonscenty.thaumicrekindled.block.CrystalType.FIRE).get());
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, fire);
        helper.useBlock(NODE, player);
        helper.assertValueEqual(relay.colour(), 1, "fire");
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                new ItemStack(me.moonscenty.thaumicrekindled.registry.ModItems.BALANCED_SHARD.get()));
        helper.useBlock(NODE, player);
        helper.assertValueEqual(relay.colour(), -1, "cleared");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aRelayFallsWithoutItsBlock(GameTestHelper helper) {
        relay(helper, NODE);
        helper.setBlock(NODE.below(), Blocks.AIR);
        helper.assertBlockNotPresent(ModBlocks.VIS_RELAY.get(), NODE);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theChargeRelayFillsTheWandOnTheBench(GameTestHelper helper) {
        energized(helper, AspectList.eachPrimal(25));
        BlockPos bench = NODE.east(4).below();
        helper.setBlock(bench, ModBlocks.ARCANE_WORKBENCH.get());
        helper.setBlock(bench.above(), ModBlocks.WORKBENCH_CHARGER.get());
        ArcaneWorkbenchBlockEntity table = (ArcaneWorkbenchBlockEntity) helper.getBlockEntity(bench);
        table.setItem(ArcaneWorkbenchBlockEntity.SLOT_WAND, WandItem.of(ModWandParts.GREATWOOD, ModWandParts.GOLD));
        WorkbenchChargerBlockEntity charger = (WorkbenchChargerBlockEntity) helper.getBlockEntity(bench.above());
        charger.nodeRefresh = true;
        ServerLevel level = helper.getLevel();
        EnergizedNodeBlockEntity node = (EnergizedNodeBlockEntity) helper.getBlockEntity(NODE);
        for (int i = 0; i < 10; i++) {
            tick(helper, node);
            WorkbenchChargerBlockEntity.tick(level, charger.getBlockPos(), charger.getBlockState(), charger);
        }
        AspectList fine = table.wand().get(ModDataComponents.VIS.get());
        helper.assertTrue(fine != null, "the wand took some vis");
        for (var primal : ModAspects.primals()) {
            helper.assertValueEqual(fine.get(primal), 50, "ten ticks of five hundredths of " + primal);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void aTransducerEnergizesANodeAndLetsItBack(GameTestHelper helper) {
        helper.setBlock(NODE.below(), ModBlocks.NODE_STABILIZER.get());
        BlockPos at = helper.absolutePos(NODE);
        NodeGeneration.createNodeAt(helper.getLevel(), at, NodeType.NORMAL, null,
                AspectList.of(ModAspects.AIR, 25).add(ModAspects.FIRE, 16));
        helper.setBlock(NODE.above().east(), Blocks.REDSTONE_BLOCK);
        helper.setBlock(NODE.above(), ModBlocks.NODE_TRANSDUCER.get());
        NodeTransducerBlockEntity transducer = (NodeTransducerBlockEntity) helper.getBlockEntity(NODE.above());
        ServerLevel level = helper.getLevel();
        transducer.checkStatus();
        helper.assertValueEqual(transducer.status(), 1, "charging");
        for (int i = 0; i < 1001; i++) {
            NodeTransducerBlockEntity.tick(level, transducer.getBlockPos(), transducer.getBlockState(), transducer);
        }
        helper.assertBlockPresent(ModBlocks.ENERGIZED_NODE.get(), NODE);
        EnergizedNodeBlockEntity node = (EnergizedNodeBlockEntity) helper.getBlockEntity(NODE);
        helper.assertValueEqual(node.visBase().get(ModAspects.AIR), 5, "root of 25");
        helper.assertValueEqual(transducer.status(), 2, "holding it open");

        helper.setBlock(NODE.above().east(), Blocks.AIR);
        for (int i = 0; i < 1000; i++) {
            NodeTransducerBlockEntity.tick(level, transducer.getBlockPos(), transducer.getBlockState(), transducer);
        }
        helper.assertBlockPresent(ModBlocks.AURA_NODE.get(), NODE);
        AuraNodeBlockEntity back = (AuraNodeBlockEntity) helper.getBlockEntity(NODE);
        helper.assertValueEqual(back.baseOf(ModAspects.AIR), 25, "the old make-up");
        helper.assertValueEqual(back.visSize(), 0, "and nothing in it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anEnergizedNodeBurstsWithoutItsStabilizer(GameTestHelper helper) {
        energized(helper, AspectList.eachPrimal(25));
        helper.setBlock(NODE.below(), Blocks.AIR);
        helper.assertBlockNotPresent(ModBlocks.ENERGIZED_NODE.get(), NODE);
        boolean gas = false;
        for (BlockPos pos : BlockPos.betweenClosed(NODE.offset(-7, 0, -7), NODE.offset(7, 7, 7))) {
            gas |= helper.getBlockState(pos).is(ModBlocks.FLUX_GAS.get());
        }
        helper.assertTrue(gas, "flux gas fills the air around it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void fluxGasRises(GameTestHelper helper) {
        helper.setBlock(NODE.above(4), Blocks.STONE);
        helper.setBlock(NODE, ModBlocks.FLUX_GAS.get());
        helper.succeedWhen(() -> helper.assertBlockPresent(ModBlocks.FLUX_GAS.get(), NODE.above(3)));
    }
}
