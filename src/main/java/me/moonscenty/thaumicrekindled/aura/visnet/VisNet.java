package me.moonscenty.thaumicrekindled.aura.visnet;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import org.joml.Vector3f;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.particle.SparkleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

// TC4 VisNetHandler
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class VisNet {
    private static final int SEARCH_LIMIT = 512;

    private static final Map<ResourceKey<Level>, Map<BlockPos, WeakReference<VisNode>>> SOURCES = new HashMap<>();
    private static final Map<GlobalPos, List<WeakReference<VisNode>>> NEARBY = new HashMap<>();
    private static final Map<GlobalPos, Long> EFFECTS = new HashMap<>();

    private VisNet() {
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) {
        SOURCES.clear();
        NEARBY.clear();
        EFFECTS.clear();
        VisRelayBlockEntity.forget();
    }

    // in hundredths of a point, as a wand holds it
    public static int drainVis(Level level, BlockPos pos, Holder<Aspect> aspect, int amount) {
        GlobalPos drainer = GlobalPos.of(level.dimension(), pos.immutable());
        if (!NEARBY.containsKey(drainer)) {
            calculateNearby(level, pos);
        }
        int drained = 0;
        List<WeakReference<VisNode>> nodes = NEARBY.get(drainer);
        if (nodes == null) {
            return 0;
        }
        for (WeakReference<VisNode> reference : nodes) {
            VisNode node = reference.get();
            if (node == null) {
                continue;
            }
            int got = node.consumeVis(aspect, amount);
            if (got > 0) {
                drainEffect(level, pos, node.getBlockPos(), aspect);
            }
            drained += got;
            amount -= got;
            if (amount <= 0) {
                break;
            }
        }
        return drained;
    }

    // original generateVisEffect: one sparkle from the node to the drainer, at most twice a second
    private static void drainEffect(Level level, BlockPos drainer, BlockPos node, Holder<Aspect> aspect) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        GlobalPos key = GlobalPos.of(level.dimension(), drainer.immutable());
        long now = System.currentTimeMillis();
        Long until = EFFECTS.get(key);
        if (until != null) {
            if (until < now) {
                EFFECTS.remove(key);
            }
            return;
        }
        EFFECTS.put(key, now + 500L + server.random.nextInt(100));
        RandomSource random = server.random;
        Vector3f target = new Vector3f(drainer.getX() + random.nextFloat(), drainer.getY() + random.nextFloat(),
                drainer.getZ() + random.nextFloat());
        SparkleOptions sparkle = new SparkleOptions(aspect.value().color(), target);
        double x = node.getX() + 0.4 + random.nextFloat() * 0.2;
        double y = node.getY() + 0.4 + random.nextFloat() * 0.2;
        double z = node.getZ() + 0.4 + random.nextFloat() * 0.2;
        for (ServerPlayer player : server.players()) {
            if (player.distanceToSqr(Vec3.atCenterOf(drainer)) < 64.0 * 64.0) {
                server.sendParticles(player, sparkle, true, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
    }

    static void addSource(Level level, VisNode source) {
        SOURCES.computeIfAbsent(level.dimension(), key -> new HashMap<>())
                .put(source.getBlockPos().immutable(), new WeakReference<>(source));
        NEARBY.clear();
    }

    static void removeSource(Level level, BlockPos pos) {
        Map<BlockPos, WeakReference<VisNode>> sources = SOURCES.get(level.dimension());
        if (sources != null) {
            sources.remove(pos);
        }
    }

    @Nullable
    public static VisNode valid(@Nullable WeakReference<VisNode> reference) {
        VisNode node = reference == null ? null : reference.get();
        return node == null || node.isRemoved() ? null : node;
    }

    @Nullable
    static WeakReference<VisNode> addNode(Level level, VisNode node) {
        Map<BlockPos, WeakReference<VisNode>> sources = SOURCES.get(level.dimension());
        if (sources == null) {
            return null;
        }
        List<Candidate> nearby = new ArrayList<>();
        for (WeakReference<VisNode> root : sources.values()) {
            VisNode source = valid(root);
            if (source == null) {
                continue;
            }
            float range = inRange(node.getBlockPos(), source.getBlockPos(), node.range());
            if (range > 0.0F) {
                // a source is preferred over a relay at any distance it reaches
                nearby.add(new Candidate(source, range - node.range() * 2));
            }
            findClosest(node, source, nearby, new HashSet<>());
        }

        float best = Float.MAX_VALUE;
        VisNode closest = null;
        for (Candidate candidate : nearby) {
            if (candidate.distance < best && attuned(node, candidate.node) && canBeSeen(node, candidate.node)) {
                best = candidate.distance;
                closest = candidate.node;
            }
        }
        if (closest == null) {
            return null;
        }
        closest.children().add(new WeakReference<>(node));
        NEARBY.clear();
        return new WeakReference<>(closest);
    }

    private static boolean attuned(VisNode node, VisNode other) {
        return node.attunement() == -1 || other.attunement() == -1 || node.attunement() == other.attunement();
    }

    private record Candidate(VisNode node, float distance) {
    }

    private static void findClosest(VisNode target, VisNode parent, List<Candidate> found, Set<BlockPos> seen) {
        if (seen.size() > SEARCH_LIMIT || !seen.add(parent.getBlockPos())) {
            return;
        }
        for (WeakReference<VisNode> reference : parent.children()) {
            VisNode child = reference.get();
            if (child == null || child == target || child == parent) {
                continue;
            }
            float range = inRange(child.getBlockPos(), target.getBlockPos(), target.range());
            if (range > 0.0F) {
                found.add(new Candidate(child, range));
            }
            findClosest(target, child, found, seen);
        }
    }

    private static float inRange(BlockPos one, BlockPos two, int range) {
        float distance = (float) one.distSqr(two);
        return distance > range * range ? -1.0F : distance;
    }

    private static void calculateNearby(Level level, BlockPos pos) {
        Map<BlockPos, WeakReference<VisNode>> sources = SOURCES.get(level.dimension());
        if (sources == null) {
            return;
        }
        List<WeakReference<VisNode>> nearest = new ArrayList<>();
        for (WeakReference<VisNode> root : sources.values()) {
            VisNode source = valid(root);
            if (source == null) {
                continue;
            }
            VisNode closest = null;
            float best = Float.MAX_VALUE;
            float range = inRange(pos, source.getBlockPos(), source.range());
            if (range > 0.0F) {
                best = range;
                closest = source;
            }
            for (WeakReference<VisNode> reference : allChildren(source, new ArrayList<>())) {
                VisNode node = reference.get();
                if (node == null || node == source) {
                    continue;
                }
                float there = inRange(node.getBlockPos(), pos, node.range());
                if (there > 0.0F && there < best) {
                    best = there;
                    closest = node;
                }
            }
            if (closest != null) {
                nearest.add(new WeakReference<>(closest));
            }
        }
        NEARBY.put(GlobalPos.of(level.dimension(), pos.immutable()), nearest);
    }

    private static List<WeakReference<VisNode>> allChildren(VisNode source, List<WeakReference<VisNode>> list) {
        for (WeakReference<VisNode> reference : source.children()) {
            VisNode node = reference.get();
            if (node != null && node.getLevel() != null && node.getLevel().hasChunkAt(node.getBlockPos())) {
                list.add(reference);
                allChildren(node, list);
            }
        }
        return list;
    }

    // original rayTraceIgnoringSource: blocks without a collision box do not get in the way
    public static boolean canBeSeen(VisNode source, VisNode target) {
        Level level = source.getLevel();
        if (level == null) {
            return false;
        }
        BlockPos from = source.getBlockPos();
        BlockPos to = target.getBlockPos();
        Vec3 start = Vec3.atCenterOf(from);
        Vec3 end = Vec3.atCenterOf(to);
        ClipContext context = new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                net.minecraft.world.phys.shapes.CollisionContext.empty());
        BlockHitResult hit = BlockGetter.traverseBlocks(start, end, context, (ctx, pos) -> {
            if (pos.equals(from)) {
                return null;
            }
            var shape = level.getBlockState(pos).getCollisionShape(level, pos);
            return shape.isEmpty() ? null : shape.clip(start, end, pos);
        }, ctx -> null);
        return hit == null || hit.getBlockPos().equals(to);
    }
}
