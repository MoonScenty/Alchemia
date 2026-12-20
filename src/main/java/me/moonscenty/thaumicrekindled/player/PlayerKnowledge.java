package me.moonscenty.thaumicrekindled.player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

// TC4 PlayerKnowledge: a discovered aspect is a key of the pool, its value the research points held
public record PlayerKnowledge(Map<Aspect, Integer> pool, Set<ResourceLocation> completedResearch,
        Set<String> scanned) {
    public static final Codec<PlayerKnowledge> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ModAspects.REGISTRY.byNameCodec(), Codec.INT).optionalFieldOf("aspect_pool", Map.of())
                    .forGetter(PlayerKnowledge::pool),
            ModAspects.REGISTRY.byNameCodec().listOf().optionalFieldOf("discovered_aspects", List.of())
                    .forGetter(knowledge -> List.of()),
            ResourceLocation.CODEC.listOf().fieldOf("completed_research")
                    .forGetter(knowledge -> List.copyOf(knowledge.completedResearch)),
            Codec.STRING.listOf().optionalFieldOf("scanned", List.of())
                    .forGetter(knowledge -> List.copyOf(knowledge.scanned)))
            .apply(instance, (pool, older, research, scanned) -> {
                Map<Aspect, Integer> joined = new LinkedHashMap<>(pool);
                older.forEach(aspect -> joined.putIfAbsent(aspect, 0));
                return withPrimals(new PlayerKnowledge(joined, new LinkedHashSet<>(research),
                        new LinkedHashSet<>(scanned)));
            }));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerKnowledge> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(LinkedHashMap::new, ByteBufCodecs.holderRegistry(ModAspects.KEY), ByteBufCodecs.VAR_INT),
            knowledge -> {
                Map<Holder<Aspect>, Integer> held = new LinkedHashMap<>();
                knowledge.pool.forEach((aspect, amount) -> held.put(ModAspects.REGISTRY.wrapAsHolder(aspect), amount));
                return held;
            },
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()),
            knowledge -> List.copyOf(knowledge.completedResearch),
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()),
            knowledge -> List.copyOf(knowledge.scanned),
            (held, research, scanned) -> {
                Map<Aspect, Integer> pool = new LinkedHashMap<>();
                held.forEach((aspect, amount) -> pool.put(aspect.value(), amount));
                return new PlayerKnowledge(pool, new LinkedHashSet<>(research), new LinkedHashSet<>(scanned));
            });

    public static PlayerKnowledge fresh() {
        return withPrimals(new PlayerKnowledge(Map.of(), Set.of(), Set.of()));
    }

    private static PlayerKnowledge withPrimals(PlayerKnowledge knowledge) {
        PlayerKnowledge result = knowledge;
        for (Holder<Aspect> primal : ModAspects.primals()) {
            result = result.withAspect(primal);
        }
        return result;
    }

    public boolean knows(Holder<Aspect> aspect) {
        return pool.containsKey(aspect.value());
    }

    // original hasDiscoveredParentAspects
    public boolean knowsParts(Holder<Aspect> aspect) {
        return aspect.value().components().map(parts -> parts.stream().allMatch(this::knows)).orElse(true);
    }

    public int points(Holder<Aspect> aspect) {
        return pool.getOrDefault(aspect.value(), 0);
    }

    public List<Holder<Aspect>> discovered() {
        List<Holder<Aspect>> known = new ArrayList<>();
        pool.keySet().forEach(aspect -> known.add(ModAspects.REGISTRY.wrapAsHolder(aspect)));
        known.sort(Comparator.comparing(aspect -> aspect.value().tag()));
        return known;
    }

    public AspectList pointsHeld() {
        AspectList held = AspectList.EMPTY;
        for (Holder<Aspect> aspect : discovered()) {
            if (points(aspect) > 0) {
                held = held.add(aspect, points(aspect));
            }
        }
        return held;
    }

    public boolean hasResearch(ResourceLocation research) {
        return completedResearch.contains(research);
    }

    public boolean hasScanned(String key) {
        return scanned.contains(key);
    }

    public PlayerKnowledge withAspect(Holder<Aspect> aspect) {
        if (knows(aspect)) {
            return this;
        }
        Map<Aspect, Integer> grown = new LinkedHashMap<>(pool);
        grown.put(aspect.value(), 0);
        return new PlayerKnowledge(grown, completedResearch, scanned);
    }

    public PlayerKnowledge withAspects(AspectList aspects) {
        PlayerKnowledge result = this;
        for (Holder<Aspect> aspect : aspects.sortedByName()) {
            result = result.withAspect(aspect);
        }
        return result;
    }

    // discovers it too; points never fall below nothing
    public PlayerKnowledge withPoints(Holder<Aspect> aspect, int change) {
        Map<Aspect, Integer> changed = new LinkedHashMap<>(pool);
        changed.put(aspect.value(), Math.max(0, points(aspect) + change));
        return new PlayerKnowledge(changed, completedResearch, scanned);
    }

    public PlayerKnowledge withResearch(ResourceLocation research) {
        if (hasResearch(research)) {
            return this;
        }
        Set<ResourceLocation> grown = new LinkedHashSet<>(completedResearch);
        grown.add(research);
        return new PlayerKnowledge(pool, grown, scanned);
    }

    public PlayerKnowledge withScanned(String key) {
        if (hasScanned(key)) {
            return this;
        }
        Set<String> grown = new LinkedHashSet<>(scanned);
        grown.add(key);
        return new PlayerKnowledge(pool, completedResearch, grown);
    }

    public PlayerKnowledge withoutResearch() {
        return new PlayerKnowledge(pool, Set.of(), scanned);
    }

    public PlayerKnowledge withoutAspects() {
        return withPrimals(new PlayerKnowledge(Map.of(), completedResearch, Set.of()));
    }

    public static PlayerKnowledge of(Player player) {
        return player.getData(ModAttachments.KNOWLEDGE);
    }

    public static void update(Player player, UnaryOperator<PlayerKnowledge> change) {
        player.setData(ModAttachments.KNOWLEDGE, change.apply(of(player)));
    }
}
