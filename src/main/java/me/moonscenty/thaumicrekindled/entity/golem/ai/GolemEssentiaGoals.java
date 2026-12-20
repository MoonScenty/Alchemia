package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.entity.AlembicBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.EssentiaReservoirBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/** Original AIEssentiaGather, AIEssentiaEmpty, AIEssentiaGoto and GolemHelper.findJarWithRoom. */
public final class GolemEssentiaGoals {
    private GolemEssentiaGoals() {
    }

    private static boolean same(@Nullable Holder<Aspect> one, @Nullable Holder<Aspect> other) {
        return one != null && other != null && one.value() == other.value();
    }

    private static double fromHome(Golem golem, BlockPos pos) {
        return Vec3.atCenterOf(pos).distanceToSqr(Vec3.atLowerCornerOf(golem.home()));
    }

    private static boolean takes(EssentiaTransport transport, @Nullable Direction side, @Nullable Holder<Aspect> aspect) {
        Holder<Aspect> wanted = transport.suctionType(side);
        return transport.suctionAmount(side) > 0 && (wanted == null || same(wanted, aspect));
    }

    // original doesContainerAccept
    private static boolean accepts(JarBlockEntity jar, @Nullable Holder<Aspect> aspect) {
        return jar.label().map(label -> same(label, aspect)).orElse(true);
    }

    private static boolean holds(JarBlockEntity jar) {
        return jar.holding().isPresent();
    }

    // original findJarWithRoom: marked jars and those joined to them, by preference, then the nearest to home
    @Nullable
    public static BlockPos jarWithRoom(Golem golem) {
        Level level = golem.level();
        float range = golem.range();
        double reach = range * range;
        Holder<Aspect> carried = golem.essentia;
        boolean carrying = carried != null && golem.essentiaAmount > 0;
        List<BlockEntity> marked = new ArrayList<>();
        List<BlockEntity> others = new ArrayList<>();
        for (GolemMarker marker : golem.markers()) {
            if (!marker.dimension().equals(level.dimension())) {
                continue;
            }
            BlockEntity there = level.getBlockEntity(marker.pos());
            if (there == null || fromHome(golem, there.getBlockPos()) > reach) {
                continue;
            }
            if (there instanceof JarBlockEntity) {
                marked.add(there);
            } else if (there instanceof EssentiaReservoirBlockEntity reservoir) {
                if (takes(reservoir, reservoir.facing(), carried)) {
                    others.add(there);
                }
            } else if (there instanceof EssentiaTransport transport && carrying
                    && transport.canInputFrom(marker.side()) && takes(transport, marker.side(), carried)) {
                others.add(there);
            }
        }
        Map<BlockPos, JarBlockEntity> jars = new LinkedHashMap<>();
        if (!marked.isEmpty()) {
            ArrayDeque<JarBlockEntity> open = new ArrayDeque<>();
            for (BlockEntity jar : marked) {
                if (jars.putIfAbsent(jar.getBlockPos(), (JarBlockEntity) jar) == null) {
                    open.add((JarBlockEntity) jar);
                }
            }
            while (!open.isEmpty()) {
                JarBlockEntity from = open.poll();
                for (Direction side : Direction.values()) {
                    BlockPos next = from.getBlockPos().relative(side);
                    if (!jars.containsKey(next) && level.getBlockEntity(next) instanceof JarBlockEntity joined) {
                        jars.put(next, joined);
                        open.add(joined);
                    }
                }
            }
        } else if (others.isEmpty()) {
            return null;
        }
        List<BlockEntity> choices = new ArrayList<>(others);
        List<Predicate<JarBlockEntity>> tiers = List.of(
                jar -> holds(jar) && jar.amount() > 0 && jar.amount() < JarBlockEntity.CAPACITY
                        && jar.label().isPresent() && carrying && jar.holding().map(h -> same(h, carried)).orElse(false)
                        && accepts(jar, carried),
                jar -> (!holds(jar) || jar.amount() == 0) && jar.label().isPresent() && accepts(jar, carried),
                jar -> holds(jar) && jar.amount() >= JarBlockEntity.CAPACITY && jar.voids() && jar.label().isPresent()
                        && carrying && jar.holding().map(h -> same(h, carried)).orElse(false) && accepts(jar, carried),
                jar -> holds(jar) && jar.amount() > 0 && jar.amount() < JarBlockEntity.CAPACITY
                        && jar.label().isEmpty() && carrying && jar.holding().map(h -> same(h, carried)).orElse(false),
                jar -> (!holds(jar) || jar.amount() == 0) && jar.label().isEmpty() && !jar.voids(),
                jar -> holds(jar) && jar.voids() && jar.label().isEmpty() && carrying
                        && jar.holding().map(h -> same(h, carried)).orElse(false),
                jar -> (!holds(jar) || jar.amount() == 0) && jar.label().isEmpty() && jar.voids());
        for (Predicate<JarBlockEntity> tier : tiers) {
            if (!choices.isEmpty()) {
                break;
            }
            for (JarBlockEntity jar : jars.values()) {
                if (tier.test(jar)) {
                    choices.add(jar);
                }
            }
        }
        BlockPos best = null;
        double closest = Double.MAX_VALUE;
        for (BlockEntity choice : choices) {
            double distance = fromHome(golem, choice.getBlockPos());
            if (choice instanceof JarBlockEntity jar && jar.voids()) {
                distance += reach;
            }
            if (distance < closest) {
                closest = distance;
                best = choice.getBlockPos();
            }
        }
        return best;
    }

    private static void slosh(Golem golem, float volume) {
        golem.playSound(SoundEvents.GENERIC_SWIM, volume,
                1.0F + (golem.getRandom().nextFloat() - golem.getRandom().nextFloat()) * 0.3F);
    }

    private static boolean room(Golem golem, EssentiaTransport from, @Nullable Direction side) {
        return golem.essentiaAmount == 0 || (golem.essentia == null || same(golem.essentia, from.essentiaType(side))
                || same(golem.essentia, from.essentiaType(null))) && golem.essentiaAmount < golem.carryLimit();
    }

    /** Draws essentia from the container behind home, or the fullest alembic stacked over it. */
    public static class Gather extends GolemGoal {
        private long delay;
        private int start;

        public Gather(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            if (!idle() || delay > System.currentTimeMillis()) {
                return false;
            }
            BlockPos below = golem.homeContainer();
            Direction facing = golem.homeFacing();
            if (golem.distanceToSqr(Vec3.atCenterOf(below)) > 6.0) {
                return false;
            }
            start = 0;
            BlockEntity there = golem.level().getBlockEntity(below);
            if (there instanceof EssentiaTransport transport) {
                if ((there instanceof JarBlockEntity || there instanceof EssentiaReservoirBlockEntity
                        || transport.canOutputTo(facing)) && transport.essentiaAmount(facing) > 0
                        && room(golem, transport, facing)) {
                    delay = System.currentTimeMillis() + 1000L;
                    return true;
                }
            } else if (there != null) {
                start = -1;
                int most = -1;
                for (int up = 5; up >= 0; up--) {
                    if (golem.level().getBlockEntity(below.above(up)) instanceof AlembicBlockEntity alembic
                            && (golem.essentiaAmount == 0 || (golem.essentia == null
                                    || same(golem.essentia, alembic.essentiaType(null)))
                                    && golem.essentiaAmount < golem.carryLimit())
                            && alembic.amount() > most) {
                        delay = System.currentTimeMillis() + 1000L;
                        start = up;
                        most = alembic.amount();
                    }
                }
                return start >= 0;
            }
            return false;
        }

        @Override
        public void start() {
            BlockEntity there = golem.level().getBlockEntity(golem.homeContainer().above(start));
            if (!(there instanceof EssentiaTransport transport)) {
                return;
            }
            Direction facing = golem.homeFacing();
            if (there instanceof AlembicBlockEntity || there instanceof JarBlockEntity) {
                facing = Direction.UP;
            }
            if (there instanceof EssentiaReservoirBlockEntity reservoir) {
                facing = reservoir.facing();
            }
            if (transport.essentiaAmount(facing) == 0 || !transport.canOutputTo(facing)
                    || !room(golem, transport, facing)) {
                return;
            }
            Holder<Aspect> aspect = transport.essentiaType(facing);
            if (aspect == null) {
                aspect = transport.essentiaType(null);
            }
            if (aspect == null) {
                return;
            }
            int stored = transport.essentiaAmount(facing);
            if (there instanceof EssentiaReservoirBlockEntity reservoir) {
                stored = reservoir.held().get(aspect);
            }
            int wanted = Math.min(stored, golem.carryLimit() - golem.essentiaAmount);
            golem.essentia = aspect;
            int taken = transport.takeEssentia(aspect, wanted, facing);
            if (taken > 0) {
                golem.essentiaAmount += taken;
                slosh(golem, 0.05F);
                golem.updateCarried();
            } else {
                golem.essentia = null;
            }
            delay = System.currentTimeMillis() + 100L;
        }
    }

    /** Pours what it carries into the jar or other container it stands beside. */
    public static class Empty extends GolemGoal {
        private BlockPos jar = BlockPos.ZERO;

        public Empty(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            if (!idle() || golem.essentia == null || golem.essentiaAmount == 0) {
                return false;
            }
            BlockPos found = jarWithRoom(golem);
            if (found == null || golem.distanceToSqr(Vec3.atCenterOf(found)) > 4.0) {
                return false;
            }
            jar = found;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            BlockEntity there = golem.level().getBlockEntity(jar);
            Holder<Aspect> aspect = golem.essentia;
            if (aspect == null) {
                return;
            }
            if (there instanceof JarBlockEntity filled) {
                int left = golem.essentiaAmount;
                while (left > 0 && filled.accept(aspect)) {
                    left--;
                }
                golem.essentiaAmount = left;
                finish(0.2F);
            } else if (there instanceof EssentiaReservoirBlockEntity reservoir) {
                if (takes(reservoir, reservoir.facing(), aspect)) {
                    int added = reservoir.addEssentia(aspect, golem.essentiaAmount, reservoir.facing());
                    if (added > 0) {
                        golem.essentiaAmount -= added;
                        finish(0.2F);
                    }
                }
            } else if (there instanceof EssentiaTransport transport) {
                for (Direction side : GolemWork.markedSides(golem, jar, GolemMarker.ANY)) {
                    if (transport.canInputFrom(side) && takes(transport, side, aspect)) {
                        int added = transport.addEssentia(aspect, golem.essentiaAmount, side);
                        if (added > 0) {
                            golem.essentiaAmount -= added;
                            finish(0.2F);
                            break;
                        }
                    }
                }
            }
        }

        private void finish(float volume) {
            if (golem.essentiaAmount == 0) {
                golem.essentia = null;
            }
            slosh(golem, volume);
            golem.updateCarried();
        }
    }

    /** Walks to the jar that would best take what it carries. */
    public static class Goto extends GolemGotoGoal {
        public Goto(Golem golem) {
            super(golem);
        }

        @Override
        public boolean canUse() {
            if (!golem.due() || golem.essentia == null || golem.essentiaAmount == 0) {
                return false;
            }
            BlockPos found = jarWithRoom(golem);
            if (found == null) {
                return false;
            }
            target = found;
            return true;
        }
    }
}
