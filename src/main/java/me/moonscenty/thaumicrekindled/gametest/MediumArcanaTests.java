package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.aura.node.NodeGeneration;
import me.moonscenty.thaumicrekindled.aura.node.NodeType;
import me.moonscenty.thaumicrekindled.block.AdvancedAlchemicalFurnaceBlock;
import me.moonscenty.thaumicrekindled.block.EssentiaReservoirBlock;
import me.moonscenty.thaumicrekindled.block.entity.AdvancedAlchemicalFurnaceBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.AdvancedAlchemicalFurnaceNozzleBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.EssentiaReservoirBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class MediumArcanaTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final int TURN = 11;

    private static Player researched(GameTestHelper helper, String... research) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        PlayerKnowledge knowledge = PlayerKnowledge.of(player);
        for (String name : research) {
            knowledge = knowledge.withResearch(ThaumicRekindled.id(name));
        }
        player.setData(ModAttachments.KNOWLEDGE, knowledge);
        return player;
    }

    @GameTest(template = TEMPLATE)
    public static void aPearlPressedIntoANodeIsSpentAndNeverFeedsItsCompounds(GameTestHelper helper) {
        BlockPos at = new BlockPos(16, 20, 16);
        NodeGeneration.createNodeAt(helper.getLevel(), helper.absolutePos(at), NodeType.NORMAL, null,
                AspectList.of(ModAspects.AIR, 20).add(ModAspects.MAGIC, 10));
        var node = (AuraNodeBlockEntity) helper.getBlockEntity(at);
        Player player = researched(helper);
        ItemStack pearl = new ItemStack(ModItems.PRIMORDIAL_PEARL.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, pearl);
        var hit = new BlockHitResult(Vec3.atCenterOf(helper.absolutePos(at)), Direction.UP, helper.absolutePos(at),
                false);
        pearl.getItem().onItemUseFirst(pearl, new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertTrue(pearl.isEmpty(), "the pearl is spent");
        helper.assertTrue(node.baseOf(ModAspects.MAGIC) <= 10, "a compound aspect can only wear down");
        int air = node.baseOf(ModAspects.AIR);
        helper.assertTrue(air >= 18 && air <= 23, "a primal moves by -2 to +3 without the research, got " + air);
        helper.succeed();
    }

    private static EssentiaReservoirBlockEntity reservoir(GameTestHelper helper, BlockPos at, Direction facing) {
        helper.setBlock(at, ModBlocks.ESSENTIA_RESERVOIR.get().defaultBlockState()
                .setValue(EssentiaReservoirBlock.FACING, facing));
        return (EssentiaReservoirBlockEntity) helper.getBlockEntity(at);
    }

    @GameTest(template = TEMPLATE)
    public static void anInfusionDrinksFromAReservoir(GameTestHelper helper) {
        EssentiaReservoirBlockEntity reservoir = reservoir(helper, new BlockPos(4, 2, 2), Direction.DOWN);
        reservoir.accept(ModAspects.FIRE);
        BlockPos from = me.moonscenty.thaumicrekindled.essentia.EssentiaReach.drainForInfusion(helper.getLevel(),
                helper.absolutePos(new BlockPos(2, 2, 2)), ModAspects.FIRE, 12);
        helper.assertValueEqual(from, helper.absolutePos(new BlockPos(4, 2, 2)), "the reservoir gave the point");
        helper.assertValueEqual(reservoir.held().get(ModAspects.FIRE), 0, "and it is gone");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aReservoirHoldsAnyMixUpToItsBrimAndOpensOneWay(GameTestHelper helper) {
        BlockPos at = new BlockPos(2, 2, 2);
        EssentiaReservoirBlockEntity reservoir = reservoir(helper, at, Direction.DOWN);
        for (int i = 0; i < 200; i++) {
            reservoir.accept(ModAspects.FIRE);
        }
        for (int i = 0; i < 56; i++) {
            reservoir.accept(ModAspects.WATER);
        }
        helper.assertFalse(reservoir.accept(ModAspects.AIR), "256 is the brim");
        helper.assertValueEqual(reservoir.held().get(ModAspects.WATER), 56, "different aspects sit together");
        helper.assertTrue(reservoir.connectable(Direction.DOWN), "open on its facing");
        helper.assertFalse(reservoir.connectable(Direction.UP), "and nowhere else");
        var state = helper.getBlockState(at);
        helper.assertValueEqual(state.getAnalogOutputSignal(helper.getLevel(), helper.absolutePos(at)), 15,
                "a full reservoir reads 15");

        EssentiaReservoirBlock.turn(helper.getLevel(), helper.absolutePos(at), state, Direction.NORTH, false);
        helper.assertValueEqual(helper.getBlockState(at).getValue(EssentiaReservoirBlock.FACING), Direction.SOUTH,
                "a wand turns the opening away from the face struck");
        EssentiaReservoirBlock.turn(helper.getLevel(), helper.absolutePos(at), helper.getBlockState(at),
                Direction.NORTH, true);
        helper.assertValueEqual(helper.getBlockState(at).getValue(EssentiaReservoirBlock.FACING), Direction.NORTH,
                "or toward it when sneaking");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void breakingAFullReservoirLetsOutFlux(GameTestHelper helper) {
        BlockPos at = new BlockPos(8, 8, 8);
        EssentiaReservoirBlockEntity reservoir = reservoir(helper, at, Direction.DOWN);
        for (int i = 0; i < 128; i++) {
            reservoir.accept(ModAspects.FIRE);
        }
        helper.setBlock(at, Blocks.AIR);
        int flux = 0;
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-4, -4, -4), at.offset(4, 4, 4))) {
            Block block = helper.getBlockState(pos).getBlock();
            if (block == ModBlocks.FLUX_GOO.get() || block == ModBlocks.FLUX_GAS.get()) {
                flux++;
            }
        }
        helper.assertTrue(flux > 0 && flux <= 128 / 16 + 1, "one flux block per sixteen held, got " + flux);
        helper.succeed();
    }

    private static void run(GameTestHelper helper, BlockPos at, int ticks) {
        Ticking.run(helper, ticks);
    }

    @GameTest(template = TEMPLATE)
    public static void aJarDrawsFromAReservoirButNotTheOtherWay(GameTestHelper helper) {
        BlockPos start = new BlockPos(2, 2, 2);
        EssentiaReservoirBlockEntity reservoir = reservoir(helper, start.below(), Direction.UP);
        helper.setBlock(start.east().below(), ModBlocks.JAR.get());
        var jar = (JarBlockEntity) helper.getBlockEntity(start.east().below());
        helper.setBlock(start, ModBlocks.TUBE.get());
        helper.setBlock(start.east(), ModBlocks.TUBE.get());
        for (int i = 0; i < 3; i++) {
            reservoir.accept(ModAspects.FIRE);
        }
        run(helper, start.east(), TURN * 10);
        helper.assertValueEqual(jar.amount(), 3, "the jar pulls the reservoir dry");
        run(helper, start, TURN * 5);
        helper.assertValueEqual(reservoir.total(), 0, "and the reservoir does not pull it back");
        helper.succeed();
    }

    private static final BlockPos CORE = new BlockPos(3, 2, 3);

    private static void lay(GameTestHelper helper) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                boolean centre = x == 0 && z == 0;
                boolean corner = x != 0 && z != 0;
                helper.setBlock(CORE.offset(x, 0, z), centre ? ModBlocks.ALCHEMICAL_FURNACE.get()
                        : ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get());
                if (!centre) {
                    helper.setBlock(CORE.offset(x, 1, z), corner ? ModBlocks.ALEMBIC.get()
                            : ModBlocks.ALCHEMICAL_CONSTRUCT.get());
                }
            }
        }
    }

    private static AdvancedAlchemicalFurnaceBlock.Part part(GameTestHelper helper, BlockPos at) {
        return helper.getBlockState(at).getValue(AdvancedAlchemicalFurnaceBlock.PART);
    }

    private static AdvancedAlchemicalFurnaceBlockEntity formed(GameTestHelper helper) {
        lay(helper);
        Player player = researched(helper);
        ItemStack wand = WandItem.brimming(WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.GOLD));
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        helper.assertFalse(AdvancedAlchemicalFurnaceBlock.form(helper.getLevel(), helper.absolutePos(CORE.east()),
                player, wand), "not without the research");
        player = researched(helper, "adv_alchemy_furnace");
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        helper.assertTrue(AdvancedAlchemicalFurnaceBlock.form(helper.getLevel(),
                helper.absolutePos(CORE.above().east()), player, wand), "a top construct answers too");
        return (AdvancedAlchemicalFurnaceBlockEntity) helper.getBlockEntity(CORE);
    }

    @GameTest(template = TEMPLATE)
    public static void aWandBuildsTheAdvancedFurnaceAndBreakingAPartUndoesIt(GameTestHelper helper) {
        AdvancedAlchemicalFurnaceBlockEntity furnace = formed(helper);
        helper.assertValueEqual(part(helper, CORE), AdvancedAlchemicalFurnaceBlock.Part.CORE, "the furnace");
        helper.assertValueEqual(part(helper, CORE.east()), AdvancedAlchemicalFurnaceBlock.Part.NOZZLE, "edges");
        helper.assertValueEqual(part(helper, CORE.east().north()), AdvancedAlchemicalFurnaceBlock.Part.BOTTOM_CORNER,
                "corners");
        helper.assertValueEqual(part(helper, CORE.above().east()), AdvancedAlchemicalFurnaceBlock.Part.TOP_EDGE,
                "top edges");
        helper.assertValueEqual(part(helper, CORE.above().east().north()),
                AdvancedAlchemicalFurnaceBlock.Part.TOP_CORNER, "top corners");
        helper.assertBlockPresent(Blocks.AIR, CORE.above());

        helper.setBlock(CORE.south(), Blocks.AIR);
        AdvancedAlchemicalFurnaceBlockEntity.serverTick(helper.getLevel(), helper.absolutePos(CORE),
                helper.getBlockState(CORE), furnace);
        helper.assertBlockPresent(ModBlocks.ALCHEMICAL_FURNACE.get(), CORE);
        helper.assertBlockPresent(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(), CORE.east());
        helper.assertBlockPresent(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(), CORE.east().north());
        helper.assertBlockPresent(ModBlocks.ALCHEMICAL_CONSTRUCT.get(), CORE.above().east());
        helper.assertBlockPresent(ModBlocks.ALEMBIC.get(), CORE.above().east().north());
        helper.assertBlockPresent(Blocks.AIR, CORE.south());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theAdvancedFurnaceMeltsWhatItCanPayForAndNozzlesGiveItOut(GameTestHelper helper) {
        AdvancedAlchemicalFurnaceBlockEntity furnace = formed(helper);
        helper.assertFalse(furnace.process(new ItemStack(Items.GUNPOWDER)), "a cold furnace melts nothing");

        CompoundTag warm = new CompoundTag();
        warm.putInt("heat", 500);
        warm.putInt("entropy", 500);
        warm.putInt("water", 500);
        furnace.loadCustomOnly(warm, helper.getLevel().registryAccess());
        helper.assertTrue(furnace.process(new ItemStack(Items.GUNPOWDER)), "a hot one does");
        helper.assertValueEqual(furnace.aspects().get(ModAspects.FIRE), 4, "gunpowder gives its fire");
        helper.assertValueEqual(furnace.heat(), 500 - 16, "for twice its size in heat");
        helper.assertFalse(furnace.process(new ItemStack(Items.GUNPOWDER)), "then it rests a moment");

        var nozzle = (AdvancedAlchemicalFurnaceNozzleBlockEntity) helper.getBlockEntity(CORE.east());
        helper.assertTrue(nozzle.connectable(Direction.EAST), "a nozzle opens away from the furnace");
        helper.assertFalse(nozzle.connectable(Direction.WEST), "not into it");
        helper.assertTrue(nozzle.release(ModAspects.FIRE), "and gives out the furnace's essentia");
        helper.assertValueEqual(furnace.aspects().get(ModAspects.FIRE), 3, "from the furnace itself");
        helper.assertValueEqual(helper.getBlockState(CORE.east()).getAnalogOutputSignal(helper.getLevel(),
                helper.absolutePos(CORE.east())), 1, "its comparator only says something is inside");
        helper.succeed();
    }
}
