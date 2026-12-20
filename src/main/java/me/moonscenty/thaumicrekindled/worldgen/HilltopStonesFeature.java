package me.moonscenty.thaumicrekindled.worldgen;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.aura.node.NodeGeneration;
import me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

// original WorldGenHilltopStones: on high ground a slab of tile and obsidian ringed by short totem posts,
// a dungeon chest filled twice over a wisp spawner, and a dark node above
public class HilltopStonesFeature extends Feature<NoneFeatureConfiguration> {
    private static final int LOWEST = 85;

    public HilltopStonesFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        // the first open block over the ground
        return context.origin().getY() >= LOWEST && raise(context.level(), context.origin(), context.random());
    }

    public static boolean raise(WorldGenLevel level, BlockPos o, RandomSource random) {
        for (int[] at : new int[][] {{-2, -2}, {0, 0}, {2, 0}, {2, 2}, {0, 2}}) {
            if (!MoundFeature.footing(level, o.offset(at[0], 0, at[1]))) {
                return false;
            }
        }
        BlockState ground = level.getBlockState(o.below());
        // original: the biome's top block; 1.21 biomes have none, so the surface found here stands in for it,
        // and bare stone or snow, which no 1.7.10 biome had on top, reads as grass
        BlockState fill = ground.is(BlockTags.DIRT) || ground.is(BlockTags.SAND) || ground.is(BlockTags.TERRACOTTA)
                ? ground : Blocks.GRASS_BLOCK.defaultBlockState();
        // original getEnableSnow: the biome's own snow, with no cooling for height
        boolean vines = level.getBiome(o).value().getBaseTemperature() >= 0.15F;
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) == 3 && Math.abs(dz) == 3) {
                    continue;
                }
                BlockPos floor = o.offset(dx, 0, dz);
                set(level, floor, random.nextBoolean() ? ModBlocks.OBSIDIAN_TILE.get().defaultBlockState()
                        : Blocks.OBSIDIAN.defaultBlockState());
                for (int y = 1; y < 5; y++) {
                    BlockState under = level.getBlockState(floor.below(y));
                    if (under.isAir() || under.is(Blocks.SNOW) || under.is(BlockTags.SMALL_FLOWERS)
                            || under.is(Blocks.SHORT_GRASS)) {
                        set(level, floor.below(y), fill);
                    }
                }
                if (dx == 0 && dz == 0) {
                    middle(level, floor, random);
                }
                boolean post = Math.abs(dx) == 3 && Math.abs(dz % 2) == 1 || Math.abs(dz) == 3 && Math.abs(dx % 2) == 1;
                if (post) {
                    post(level, floor, dx, dz, vines, random);
                }
            }
        }
        NodeGeneration.createRandomNodeAt(level, o.above(5), random, false, true, false);
        return true;
    }

    private static void middle(WorldGenLevel level, BlockPos floor, RandomSource random) {
        set(level, floor.above(), ModBlocks.OBSIDIAN_TILE.get().defaultBlockState());
        BlockPos chest = floor.above(2);
        set(level, chest, Blocks.CHEST.defaultBlockState());
        RandomizableContainer.setBlockEntityLootTable(level, random, chest, BuiltInLootTables.SIMPLE_DUNGEON);
        if (level.getBlockEntity(chest) instanceof ChestBlockEntity box) {
            MoundFeature.secondHelping(level.getLevel(), box, chest, random);
        }
        set(level, floor, Blocks.SPAWNER.defaultBlockState());
        if (level.getBlockEntity(floor) instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(ModEntities.WISP.get(), random);
        }
    }

    private static void post(WorldGenLevel level, BlockPos floor, int dx, int dz, boolean vines, RandomSource random) {
        int top = 1;
        for (int y = 1; y < 5; y++) {
            set(level, floor.above(y), ModBlocks.OBSIDIAN_TOTEM.get().defaultBlockState());
            top = y;
            if (y >= 2 && random.nextBoolean()) {
                if (vines) {
                    BlockPos at = floor.above(y);
                    for (Direction side : new Direction[] {Direction.WEST, Direction.EAST, Direction.NORTH,
                            Direction.SOUTH}) {
                        if (random.nextInt(3) == 0 && level.isEmptyBlock(at.relative(side))) {
                            vine(level, at.relative(side), side.getOpposite());
                        }
                    }
                }
                break;
            }
        }
        for (int y = 1; y <= top; y++) {
            BlockPos at = floor.above(y);
            set(level, at, ObsidianTotemBlock.fitted(level, at, level.getBlockState(at)));
        }
    }

    // original growVines: the vine and up to four more hanging under it
    private static void vine(WorldGenLevel level, BlockPos at, Direction toward) {
        BlockState vine = Blocks.VINE.defaultBlockState().setValue(VineBlock.getPropertyForFace(toward), true);
        set(level, at, vine);
        BlockPos down = at.below();
        for (int more = 4; level.isEmptyBlock(down) && more > 0; more--) {
            set(level, down, vine);
            down = down.below();
        }
    }

    private static void set(WorldGenLevel level, BlockPos at, BlockState state) {
        level.setBlock(at, state, Block.UPDATE_CLIENTS);
    }
}
