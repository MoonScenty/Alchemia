package me.moonscenty.thaumicrekindled.worldgen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

// original EventHandlerWorld chunkSave/chunkLoad and ServerTickEventsFML.tickChunkRegeneration: land saved
// without the regen key is queued and gone over again, ten chunks a tick, with only the regen kinds
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class Regeneration {
    private static final String TAG = "ThaumicRekindled";
    private static final int PER_TICK = 10;
    private static final Map<ResourceKey<Level>, Queue<ChunkPos>> QUEUED = new ConcurrentHashMap<>();

    private Regeneration() {
    }

    static boolean any() {
        for (WorldgenSwitch.Setting setting : WorldgenSwitch.Setting.values()) {
            if (setting.regen()) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onSave(ChunkDataEvent.Save event) {
        CompoundTag mark = new CompoundTag();
        mark.putBoolean(ThaumicRekindledConfig.REGEN_KEY.get(), true);
        event.getData().put(TAG, mark);
    }

    @SubscribeEvent
    public static void onLoad(ChunkDataEvent.Load event) {
        if (event.getType() != ChunkType.LEVELCHUNK || !(event.getChunk() instanceof LevelChunk chunk)
                || event.getData().getCompound(TAG).contains(ThaumicRekindledConfig.REGEN_KEY.get()) || !any()) {
            return;
        }
        ThaumicRekindled.LOGGER.warn("Chunk {} was saved before Thaumic Rekindled went over it; queued to be gone over again",
                chunk.getPos());
        QUEUED.computeIfAbsent(chunk.getLevel().dimension(), key -> new ConcurrentLinkedQueue<>())
                .add(chunk.getPos());
    }

    @SubscribeEvent
    public static void onTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Queue<ChunkPos> queue = QUEUED.get(level.dimension());
        if (queue == null || queue.isEmpty()) {
            return;
        }
        int done = 0;
        for (ChunkPos at; done < PER_TICK && (at = queue.poll()) != null; done++) {
            regenerate(level, at);
        }
        ThaumicRekindled.LOGGER.info("Went over {} old chunks again, {} still queued", done, queue.size());
    }

    public static void regenerate(ServerLevel level, ChunkPos at) {
        ChunkGenerator generator = level.getChunkSource().getGenerator();
        BlockPos origin = SectionPos.of(at, level.getMinSection()).origin();
        List<Holder<Biome>> biomes = new ArrayList<>();
        for (int y = level.getMinBuildHeight(); y < level.getMaxBuildHeight(); y += 16) {
            Holder<Biome> biome = level.getBiome(new BlockPos(at.getMiddleBlockX(), y + 8, at.getMiddleBlockZ()));
            if (!biomes.contains(biome)) {
                biomes.add(biome);
            }
        }
        WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
        long seed = random.setDecorationSeed(level.getSeed(), origin.getX(), origin.getZ());
        WorldgenSwitch.regenerating(true);
        try {
            int index = 0;
            for (var entry : level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE).entrySet()) {
                PlacedFeature placed = entry.getValue();
                if (!entry.getKey().location().getNamespace().equals(ThaumicRekindled.MODID) || !switched(entry.getKey(), placed)
                        || biomes.stream().noneMatch(biome -> biome.value().getGenerationSettings().hasFeature(placed))) {
                    continue;
                }
                random.setFeatureSeed(seed, index++, 0);
                placed.placeWithBiomeCheck(level, generator, random, origin);
            }
        } finally {
            WorldgenSwitch.regenerating(false);
        }
    }

    private static boolean switched(ResourceKey<PlacedFeature> key, PlacedFeature placed) {
        return key.equals(ModWorldgen.SURFACE_PLACED)
                || placed.placement().stream().anyMatch(modifier -> modifier instanceof WorldgenSwitch);
    }
}
