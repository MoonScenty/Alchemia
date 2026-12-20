package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.CrystalBlock;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.block.StrangeCrystalBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class CrystalTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos FLOOR = new BlockPos(4, 2, 4);

    private static List<ItemStack> drops(GameTestHelper helper, BlockPos pos, ItemStack tool) {
        ServerLevel level = helper.getLevel();
        BlockPos at = helper.absolutePos(pos);
        BlockState state = level.getBlockState(at);
        return Block.getDrops(state, level, at, level.getBlockEntity(at), null, tool);
    }

    private static int count(List<ItemStack> drops, net.minecraft.world.item.Item item) {
        return drops.stream().filter(stack -> stack.is(item)).mapToInt(ItemStack::getCount).sum();
    }

    private static BlockPos cluster(GameTestHelper helper, Block block) {
        helper.setBlock(FLOOR, Blocks.STONE);
        helper.setBlock(FLOOR.above(), block.defaultBlockState().setValue(CrystalBlock.FACING, Direction.UP));
        return FLOOR.above();
    }

    @GameTest(template = TEMPLATE)
    public static void aClusterBreaksIntoSixShards(GameTestHelper helper) {
        BlockPos at = cluster(helper, ModBlocks.CRYSTALS.get(CrystalType.FIRE).get());
        List<ItemStack> drops = drops(helper, at, ItemStack.EMPTY);
        helper.assertValueEqual(count(drops, ModItems.SHARDS.get(CrystalType.FIRE).get()), 6, "fire shards");
        helper.assertValueEqual(drops.stream().mapToInt(ItemStack::getCount).sum(), 6, "and nothing else");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aMixedClusterBreaksIntoOneOfEach(GameTestHelper helper) {
        BlockPos at = cluster(helper, ModBlocks.MIXED_CRYSTAL.get());
        List<ItemStack> drops = drops(helper, at, ItemStack.EMPTY);
        for (CrystalType type : CrystalType.values()) {
            helper.assertValueEqual(count(drops, ModItems.SHARDS.get(type).get()), 1, type.getName() + " shards");
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aClusterFallsWithItsFloor(GameTestHelper helper) {
        BlockPos at = cluster(helper, ModBlocks.CRYSTALS.get(CrystalType.AIR).get());
        helper.assertTrue(helper.getBlockEntity(at) instanceof me.moonscenty.thaumicrekindled.block.entity.CrystalBlockEntity,
                "the cluster is drawn by its block entity");
        helper.setBlock(FLOOR, Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, at);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void shardsPressIntoClusters(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack water = new ItemStack(ModItems.SHARDS.get(CrystalType.WATER).get());
        CraftingInput six = CraftingInput.of(3, 2, List.of(water, water, water, water, water, water));
        ItemStack made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, six, level)
                .map(recipe -> recipe.value().assemble(six, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(made.is(ModBlocks.CRYSTALS.get(CrystalType.WATER).get().asItem()), "six water shards");
        List<ItemStack> each = java.util.Arrays.stream(CrystalType.values())
                .map(type -> new ItemStack(ModItems.SHARDS.get(type).get())).toList();
        CraftingInput mixed = CraftingInput.of(3, 2, each);
        made = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, mixed, level)
                .map(recipe -> recipe.value().assemble(mixed, level.registryAccess())).orElse(ItemStack.EMPTY);
        helper.assertTrue(made.is(ModBlocks.MIXED_CRYSTAL.get().asItem()), "one of each");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void infusedStoneGivesShards(GameTestHelper helper) {
        var stone = ModBlocks.INFUSED_STONES.get(CrystalType.ORDER).get();
        helper.setBlock(FLOOR, stone);
        for (int i = 0; i < 20; i++) {
            int shards = count(drops(helper, FLOOR, new ItemStack(Items.WOODEN_PICKAXE)),
                    ModItems.SHARDS.get(CrystalType.ORDER).get());
            helper.assertTrue(shards >= 1 && shards <= 2, "one or two order shards, got " + shards);
        }
        helper.assertTrue(stone.defaultBlockState().requiresCorrectToolForDrops(), "it wants a pickaxe");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void strangeCrystalsHangAndGiveABalancedShard(GameTestHelper helper) {
        helper.setBlock(FLOOR.above(2), ModBlocks.CRUSTED_STONE.get());
        helper.setBlock(FLOOR.above(), ModBlocks.STRANGE_CRYSTALS.get().defaultBlockState()
                .setValue(StrangeCrystalBlock.FACING, Direction.DOWN));
        helper.assertValueEqual(count(drops(helper, FLOOR.above(), ItemStack.EMPTY), ModItems.BALANCED_SHARD.get()),
                1, "balanced shards");
        helper.assertTrue(helper.getBlockState(FLOOR.above()).is(ModTags.Blocks.STABILISES_INFUSION),
                "crystals steady an infusion");
        helper.setBlock(FLOOR.above(2), Blocks.AIR);
        helper.assertBlockPresent(Blocks.AIR, FLOOR.above());
        helper.succeed();
    }
}
