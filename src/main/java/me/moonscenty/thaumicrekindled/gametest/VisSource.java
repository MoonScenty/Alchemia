package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.visnet.EnergizedNodeBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;

// an energized node held in place, for tests of things that draw on the vis net
final class VisSource {
    private VisSource() {
    }

    static EnergizedNodeBlockEntity place(GameTestHelper helper, BlockPos at, int each) {
        AspectList aspects = AspectList.EMPTY;
        for (var primal : ModAspects.primals()) {
            aspects = aspects.add(primal, each);
        }
        helper.setBlock(at.below(), ModBlocks.NODE_STABILIZER.get());
        helper.setBlock(at.above(), ModBlocks.NODE_TRANSDUCER.get());
        helper.setBlock(at, ModBlocks.ENERGIZED_NODE.get());
        EnergizedNodeBlockEntity node = (EnergizedNodeBlockEntity) helper.getBlockEntity(at);
        node.setAspects(aspects);
        node.setupNode();
        EnergizedNodeBlockEntity.tick(helper.getLevel(), helper.absolutePos(at), helper.getBlockState(at), node);
        return node;
    }
}
