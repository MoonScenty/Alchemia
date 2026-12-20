package me.moonscenty.thaumicrekindled.essentia;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

// Pipeless essentia draw for the matrix and similar.
public final class EssentiaReach {
    private EssentiaReach() {
    }

    // original IAspectSource: jars, essentia mirrors and reservoirs feed an infusion, nearest first
    public static BlockPos drainForInfusion(Level level, BlockPos from, Holder<Aspect> aspect, int range) {
        for (BlockEntity holding : nearby(level, from, range * 2)) {
            BlockPos at = holding.getBlockPos();
            // original: one block short of the range upward
            if (Math.abs(at.getX() - from.getX()) > range || at.getY() - from.getY() < -range
                    || at.getY() - from.getY() >= range
                    || Math.abs(at.getZ() - from.getZ()) > range) {
                continue;
            }
            if ((holding instanceof me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity
                    || holding instanceof me.moonscenty.thaumicrekindled.block.entity.MirrorBlockEntity
                    || holding instanceof me.moonscenty.thaumicrekindled.block.entity.EssentiaReservoirBlockEntity)
                    && holding instanceof EssentiaHolder holder && holder.held().get(aspect) > 0
                    && holder.release(aspect)) {
                return at;
            }
        }
        return null;
    }

    public static List<BlockEntity> holders(Level level, BlockPos from, int range) {
        return nearby(level, from, range);
    }

    private static List<BlockEntity> nearby(Level level, BlockPos from, int range) {
        List<BlockEntity> found = new ArrayList<>();
        int reach = range * range;
        for (int chunkX = (from.getX() - range) >> 4; chunkX <= (from.getX() + range) >> 4; chunkX++) {
            for (int chunkZ = (from.getZ() - range) >> 4; chunkZ <= (from.getZ() + range) >> 4; chunkZ++) {
                if (!level.hasChunk(chunkX, chunkZ)) {
                    continue;
                }
                for (BlockEntity holding : level.getChunk(chunkX, chunkZ).getBlockEntities().values()) {
                    if (holding instanceof EssentiaHolder && holding.getBlockPos().distSqr(from) <= reach) {
                        found.add(holding);
                    }
                }
            }
        }
        found.sort(Comparator.comparingDouble(holding -> holding.getBlockPos().distSqr(from)));
        return found;
    }

    // original PacketFXEssentiaSource: the clients near the sink run the stream themselves
    public static void thread(ServerLevel level, BlockPos source, BlockPos sink, int colour) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(level, null, sink.getX(), sink.getY(),
                sink.getZ(), 32.0, new me.moonscenty.thaumicrekindled.network.EssentiaSource(source, sink, colour));
    }
}
