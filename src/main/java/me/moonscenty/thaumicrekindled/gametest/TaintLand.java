package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.aura.BiomePaint;
import me.moonscenty.thaumicrekindled.worldgen.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;

// taint lives only in tainted land, so its tests paint the plot first
final class TaintLand {
    private TaintLand() {
    }

    static void paint(GameTestHelper helper, BlockPos middle, int reach) {
        var tainted = BiomePaint.named(helper.getLevel(), ModBiomes.TAINTED_LAND).orElseThrow();
        BlockPos from = helper.absolutePos(middle);
        for (BlockPos at : BlockPos.betweenClosed(from.offset(-reach, -reach, -reach), from.offset(reach, reach, reach))) {
            if (at.getX() % 4 == 0 && at.getY() % 4 == 0 && at.getZ() % 4 == 0) {
                BiomePaint.paint(helper.getLevel(), at, tainted, false);
            }
        }
    }

    static void paint(GameTestHelper helper, BlockPos middle) {
        paint(helper, middle, 8);
    }
}
