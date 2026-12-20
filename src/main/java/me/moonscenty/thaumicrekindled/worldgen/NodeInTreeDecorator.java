package me.moonscenty.thaumicrekindled.worldgen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.aura.node.NodeGeneration;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecoratorType;

// TC4 WorldGenSilverwoodTrees: trunk blocks may come out as knots, each holding a pure node
public class NodeInTreeDecorator extends TreeDecorator {
    public static final NodeInTreeDecorator INSTANCE = new NodeInTreeDecorator();
    public static final MapCodec<NodeInTreeDecorator> CODEC = MapCodec.unit(() -> INSTANCE);

    @Override
    protected TreeDecoratorType<?> type() {
        return ModFeatures.NODE_IN_TREE.get();
    }

    @Override
    public void place(TreeDecorator.Context context) {
        // only a reader is handed in, but during worldgen it is a WorldGenLevel
        if (!(context.level() instanceof WorldGenLevel level) || context.logs().isEmpty()) {
            return;
        }
        RandomSource random = context.random();
        List<BlockPos> heart = heartwood(level, context.logs());
        // original: the cap log over the trunk is not counted and never a knot
        int height = heart.size() - 1;
        int chance = (int) (height * 1.5);
        boolean last = false;
        for (int i = 0; i < height; i++) {
            if (i > 0 && !last && random.nextInt(chance) == 0) {
                BlockPos at = heart.get(i);
                context.setBlock(at, ModBlocks.SILVERWOOD_KNOT.get().defaultBlockState());
                NodeGeneration.createRandomNodeAt(level, at, random, true, false, false);
                chance += height;
                last = true;
            } else {
                last = false;
            }
        }
    }

    // the trunk is the column running the full height; roots and knots are logs too
    private static List<BlockPos> heartwood(WorldGenLevel level, List<BlockPos> logs) {
        Map<Long, List<BlockPos>> columns = new HashMap<>();
        for (BlockPos log : logs) {
            // the dirt put under the trunk is listed among the logs
            if (!level.getBlockState(log).is(BlockTags.LOGS)) {
                continue;
            }
            columns.computeIfAbsent(BlockPos.asLong(log.getX(), 0, log.getZ()), key -> new ArrayList<>()).add(log);
        }
        List<BlockPos> tallest = List.of();
        for (List<BlockPos> column : columns.values()) {
            if (column.size() > tallest.size()) {
                tallest = column;
            }
        }
        // still sorted by height
        return tallest;
    }
}
