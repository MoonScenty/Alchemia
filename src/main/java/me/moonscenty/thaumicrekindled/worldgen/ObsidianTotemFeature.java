package me.moonscenty.thaumicrekindled.worldgen;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.aura.node.NodeGeneration;
import me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

// original ThaumcraftWorldGenerator.generateTotem: a tile on the ground, up to four totems on it,
// and a charged totem holding a dark node, either part way up or on the top
public class ObsidianTotemFeature extends Feature<NoneFeatureConfiguration> {
    public ObsidianTotemFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        // the origin is the first open block over the column
        BlockPos top = context.origin().below();
        if (level.getBlockState(top).is(BlockTags.LEAVES)) {
            do {
                top = top.below();
            } while (!level.getBlockState(top).is(Blocks.GRASS_BLOCK) && top.getY() > 40);
        }
        if (level.getBlockState(top).is(Blocks.SNOW) || level.getBlockState(top).is(Blocks.SHORT_GRASS)) {
            top = top.below();
        }
        BlockState ground = level.getBlockState(top);
        if (!(ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.SAND) || ground.is(Blocks.DIRT)
                || ground.is(Blocks.STONE) || ground.is(Blocks.NETHERRACK))) {
            return false;
        }
        int count = 1;
        while (open(level, top.above(count)) && count < 3) {
            count++;
        }
        if (count < 2) {
            return false;
        }
        set(level, top, ModBlocks.OBSIDIAN_TILE.get().defaultBlockState());
        BlockPos charged = null;
        count = 1;
        int highest = 0;
        while (open(level, top.above(count)) && count < 5) {
            set(level, top.above(count), ModBlocks.OBSIDIAN_TOTEM.get().defaultBlockState());
            highest = count;
            if (count > 1 && random.nextInt(4) == 0) {
                charged = top.above(count);
                count = 5;
            }
            if (++count >= 5 && charged == null) {
                charged = top.above(5);
                highest = 5;
            }
        }
        if (charged != null) {
            set(level, charged, ModBlocks.CHARGED_OBSIDIAN_TOTEM.get().defaultBlockState());
        }
        // the faces first: a block entity in a chunk still being made does not survive its block being set again
        for (int y = 1; y <= highest; y++) {
            BlockPos at = top.above(y);
            set(level, at, ObsidianTotemBlock.fitted(level, at, level.getBlockState(at)));
        }
        if (charged != null) {
            NodeGeneration.createRandomNodeAt(level, charged, random, false, true, false);
        }
        return true;
    }

    private static boolean open(WorldGenLevel level, BlockPos at) {
        BlockState there = level.getBlockState(at);
        return there.isAir() || there.is(Blocks.SNOW) || there.is(Blocks.SHORT_GRASS);
    }

    private static void set(WorldGenLevel level, BlockPos at, BlockState state) {
        level.setBlock(at, state, Block.UPDATE_CLIENTS);
    }
}
