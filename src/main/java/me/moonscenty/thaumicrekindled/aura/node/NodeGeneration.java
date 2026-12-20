package me.moonscenty.thaumicrekindled.aura.node;

import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.BiomeLeanings;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.worldgen.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

// TC4 ThaumcraftWorldGenerator.createRandomNodeAt / createNodeAt
public final class NodeGeneration {
    // original Config defaults
    public static int nodeRarity() {
        return me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.NODE_RARITY.get();
    }

    public static int specialNodeRarity() {
        return me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.SPECIAL_NODE_RARITY.get();
    }

    private NodeGeneration() {
    }

    public static void createRandomNodeAt(LevelAccessor level, BlockPos pos, RandomSource random, boolean silverwood,
            boolean eerie, boolean small) {
        NodeType type = NodeType.NORMAL;
        if (silverwood) {
            type = NodeType.PURE;
        } else if (eerie) {
            type = NodeType.DARK;
        } else if (random.nextInt(specialNodeRarity()) == 0) {
            type = switch (random.nextInt(10)) {
                case 0, 1, 2 -> NodeType.DARK;
                case 3, 4, 5 -> NodeType.UNSTABLE;
                case 6, 7, 8 -> NodeType.PURE;
                default -> NodeType.HUNGRY;
            };
        }

        NodeModifier modifier = null;
        if (random.nextInt(specialNodeRarity() / 2) == 0) {
            modifier = NodeModifier.values()[random.nextInt(3)];
        }

        Holder<Biome> biome = level.getBiome(pos);
        int aura = BiomeLeanings.aura(biome);
        if (type != NodeType.PURE && biome.is(ModBiomes.TAINTED_LAND)) {
            aura = (int) (aura * 1.5F);
            if (random.nextBoolean()) {
                type = NodeType.TAINTED;
                aura = (int) (aura * 1.5F);
            }
        }
        if (silverwood || small) {
            aura /= 4;
        }
        int value = random.nextInt(aura / 2) + aura / 2;

        List<Holder<Aspect>> basics = ModAspects.primals();
        List<Holder<Aspect>> complexes = ModAspects.compounds();
        Holder<Aspect> leaning = BiomeLeanings.anyOf(biome, random);
        AspectList found = AspectList.EMPTY;
        if (leaning != null) {
            found = found.add(leaning, 2);
        } else {
            found = found.add(complexes.get(random.nextInt(complexes.size())), 1);
            found = found.add(basics.get(random.nextInt(basics.size())), 1);
        }
        for (int i = 0; i < 3; i++) {
            if (random.nextBoolean()) {
                List<Holder<Aspect>> pool = random.nextInt(specialNodeRarity()) == 0 ? complexes : basics;
                found = found.mergeMax(pool.get(random.nextInt(pool.size())), 1);
            }
        }

        if (type == NodeType.HUNGRY) {
            found = found.mergeMax(ModAspects.HUNGER, 2);
            if (random.nextBoolean()) {
                found = found.mergeMax(ModAspects.GREED, 1);
            }
        } else if (type == NodeType.PURE) {
            found = found.mergeMax(random.nextBoolean() ? ModAspects.LIFE : ModAspects.ORDER, 2);
        } else if (type == NodeType.DARK) {
            if (random.nextBoolean()) {
                found = found.mergeMax(ModAspects.DEATH, 1);
            }
            if (random.nextBoolean()) {
                found = found.mergeMax(ModAspects.UNDEAD, 1);
            }
            if (random.nextBoolean()) {
                found = found.mergeMax(ModAspects.ENTROPY, 1);
            }
            if (random.nextBoolean()) {
                found = found.mergeMax(ModAspects.DARKNESS, 1);
            }
        }

        int water = 0;
        int lava = 0;
        int stone = 0;
        int foliage = 0;
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-5, -5, -5), pos.offset(5, 5, 5))) {
            if (!level.hasChunkAt(at)) {
                continue;
            }
            BlockState state = level.getBlockState(at);
            if (state.getFluidState().is(FluidTags.WATER)) {
                water++;
            } else if (state.getFluidState().is(FluidTags.LAVA)) {
                lava++;
            } else if (state.is(Blocks.STONE)) {
                stone++;
            }
            if (foliage(state)) {
                foliage++;
            }
        }
        if (water > 100) {
            found = found.mergeMax(ModAspects.WATER, 1);
        }
        if (lava > 100) {
            found = found.mergeMax(ModAspects.FIRE, 1);
            found = found.mergeMax(ModAspects.EARTH, 1);
        }
        if (stone > 500) {
            found = found.mergeMax(ModAspects.EARTH, 1);
        }
        if (foliage > 100) {
            found = found.mergeMax(ModAspects.PLANT, 1);
        }

        List<Holder<Aspect>> sorted = found.sortedByName();
        int[] spread = new int[sorted.size()];
        float total = 0.0F;
        for (int i = 0; i < spread.length; i++) {
            spread[i] = found.get(sorted.get(i)) == 2 ? 50 + random.nextInt(25) : 25 + random.nextInt(50);
            total += spread[i];
        }
        for (int i = 0; i < spread.length; i++) {
            found = found.mergeMax(sorted.get(i), (int) (spread[i] / total * value));
        }
        createNodeAt(level, pos, type, modifier, found);
    }

    private static boolean foliage(BlockState state) {
        return state.is(BlockTags.LEAVES) || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN) || state.is(Blocks.VINE);
    }

    public static void createNodeAt(LevelAccessor level, BlockPos pos, NodeType type, NodeModifier modifier,
            AspectList aspects) {
        if (level.isEmptyBlock(pos)) {
            level.setBlock(pos, ModBlocks.AURA_NODE.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        if (level.getBlockEntity(pos) instanceof AuraNodeBlockEntity node) {
            node.setType(type);
            node.setModifier(modifier);
            node.setAspects(aspects);
            node.sync();
        }
    }
}
