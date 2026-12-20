package me.moonscenty.thaumicrekindled.aura.node;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.BiomePaint;
import me.moonscenty.thaumicrekindled.block.taint.TaintSpread;
import me.moonscenty.thaumicrekindled.entity.AspectOrb;
import me.moonscenty.thaumicrekindled.network.NodeZap;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.worldgen.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

// TC4 TileNode.updateEntity and its handle* steps, in the original order
public final class NodeBehaviour {
    private static final int REGROWS = 600;
    private static final int REGROWS_BRIGHT = 400;
    private static final int REGROWS_PALE = 900;
    private static final int DECAYS = 1200;
    // original: catching up goes at 75 ms a tick of regrowth
    private static final double CATCH_UP_TICKS = 1.5;
    private static final double HUNGRY_REACH = 15.0;
    private static final double HUNGRY_BITES = 2.0;
    private static final float HUNGRY_EATS_BELOW = 5.0F;

    private NodeBehaviour() {
    }

    static void tick(Level level, BlockPos pos, AuraNodeBlockEntity node) {
        boolean change = hungryFirst(level, pos, node, false);
        node.count++;
        checkLock(level, pos, node);
        if (level instanceof ServerLevel server) {
            change = discharge(server, pos, node, change);
            change = recharge(server, pos, node, change);
            change = taint(server, pos, node, change);
            change = stability(server, pos, node, change);
            change = dark(server, pos, node, change);
            change = pure(server, pos, node, change);
            change = hungrySecond(server, pos, node, change);
            if (change) {
                node.sync();
            }
        } else {
            me.moonscenty.thaumicrekindled.client.NodeEffects.tick(level, pos, node);
            // original: a sinister node makes itself known every 50 ticks
            if (node.type == NodeType.DARK && node.count % 50 == 0) {
                me.moonscenty.thaumicrekindled.item.SinisterStoneItem.heard(
                        net.minecraft.core.GlobalPos.of(level.dimension(), pos));
            }
        }
    }

    private static boolean hungryFirst(Level level, BlockPos pos, AuraNodeBlockEntity node, boolean change) {
        // original hard_mode_nodes
        if (node.type != NodeType.HUNGRY || !me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.HARD_MODE_NODES)) {
            return change;
        }
        Vec3 centre = Vec3.atCenterOf(pos);
        for (Entity entity : level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(HUNGRY_REACH))) {
            if (entity instanceof Player player && player.getAbilities().invulnerable) {
                continue;
            }
            if (entity.isAlive() && !entity.isInvulnerable()) {
                double close = entity.position().distanceToSqr(centre);
                if (close < HUNGRY_BITES) {
                    entity.hurt(level.damageSources().fellOutOfWorld(), 1.0F);
                    if (!entity.isAlive() && level instanceof ServerLevel) {
                        change = digest(level.random, node, entity) || change;
                    }
                }
            }
            double dx = (centre.x - entity.getX()) / HUNGRY_REACH;
            double dy = (centre.y - entity.getY()) / HUNGRY_REACH;
            double dz = (centre.z - entity.getZ()) / HUNGRY_REACH;
            double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double pull = 1.0 - far;
            if (pull > 0.0) {
                pull *= pull;
                entity.setDeltaMovement(entity.getDeltaMovement().add(dx / far * pull * 0.15, dy / far * pull * 0.25,
                        dz / far * pull * 0.15));
            }
        }
        return change;
    }

    private static boolean digest(RandomSource random, AuraNodeBlockEntity node, Entity eaten) {
        AspectList primals = AuraNodeBlockEntity.primalsOf(eaten);
        if (primals.isEmpty()) {
            return false;
        }
        List<Holder<Aspect>> found = new ArrayList<>(primals.asMap().keySet());
        Holder<Aspect> aspect = found.get(random.nextInt(found.size()));
        if (node.amount(aspect) < node.baseOf(aspect)) {
            node.addToContainer(aspect, 1);
            return true;
        }
        if (random.nextInt(1 + node.baseOf(aspect) * 2) < primals.get(aspect)) {
            node.base.merge(aspect, 1, Integer::sum);
            return true;
        }
        return false;
    }

    private static boolean discharge(ServerLevel level, BlockPos pos, AuraNodeBlockEntity node, boolean change) {
        if (!node.inAir() || node.lock == 1 || node.modifier == NodeModifier.FADING) {
            return change;
        }
        boolean shiny = node.type == NodeType.HUNGRY || node.modifier == NodeModifier.BRIGHT;
        int every = node.modifier == null ? 2 : shiny ? 1 : node.modifier == NodeModifier.PALE ? 3 : 2;
        if (node.count % every != 0) {
            return change;
        }
        RandomSource random = level.random;
        int x = random.nextInt(5) - random.nextInt(5);
        int y = random.nextInt(5) - random.nextInt(5);
        int z = random.nextInt(5) - random.nextInt(5);
        if (node.modifier == NodeModifier.PALE && random.nextBoolean()) {
            return change;
        }
        if (x == 0 && y == 0 && z == 0) {
            return change;
        }
        BlockPos at = pos.offset(x, y, z);
        if (!(level.getBlockEntity(at) instanceof AuraNodeBlockEntity other) || !other.inAir() || other.lock > 0) {
            return change;
        }
        int theirs = (other.visSize() + other.baseVisSize()) / 2;
        int ours = (node.visSize() + node.baseVisSize()) / 2;
        if (theirs >= ours || other.aspects.isEmpty()) {
            return change;
        }
        List<Holder<Aspect>> keys = other.aspectKeys();
        Holder<Aspect> aspect = keys.get(random.nextInt(keys.size()));
        boolean moved = false;
        if (node.amount(aspect) < node.baseOf(aspect) && other.takeFromContainer(aspect, 1)) {
            node.addToContainer(aspect, 1);
            moved = true;
        } else if (other.takeFromContainer(aspect, 1)) {
            if (random.nextInt(1 + (int) (node.baseOf(aspect) / (shiny ? 1.5 : 1.0))) == 0) {
                node.base.merge(aspect, 1, Integer::sum);
                if (node.modifier == NodeModifier.PALE && random.nextInt(100) == 0) {
                    node.modifier = null;
                    node.regeneration = -1;
                }
                if (random.nextInt(3) == 0) {
                    other.setBase(aspect, other.baseOf(aspect) - 1);
                }
            }
            moved = true;
        }
        if (moved) {
            other.wait = other.regeneration / 2;
            other.sync();
            NodeZap.send(level, at, pos);
            return true;
        }
        return change;
    }

    private static boolean recharge(ServerLevel level, BlockPos pos, AuraNodeBlockEntity node, boolean change) {
        RandomSource random = level.random;
        if (node.regeneration < 0) {
            node.regeneration = node.modifier == null ? REGROWS : switch (node.modifier) {
                case BRIGHT -> REGROWS_BRIGHT;
                case PALE -> REGROWS_PALE;
                case FADING -> 0;
            };
            if (node.lock == 1) {
                node.regeneration *= 2;
            }
            if (node.lock == 2) {
                node.regeneration *= 20;
            }
        }
        long now = level.getGameTime();
        if (node.catchUp) {
            node.catchUp = false;
            double each = node.regeneration * CATCH_UP_TICKS;
            int owed = each > 0 && now > node.lastActive + each ? (int) ((now - node.lastActive) / each) : 0;
            for (int i = 0; i < Math.min(owed, node.baseVisSize()); i++) {
                Holder<Aspect> short_ = belowBase(node, random);
                if (short_ != null) {
                    node.addToContainer(short_, 1);
                }
            }
        }
        if (node.count % DECAYS == 0) {
            for (Holder<Aspect> aspect : node.aspectKeys()) {
                if (node.amount(aspect) > 0) {
                    continue;
                }
                node.setBase(aspect, node.baseOf(aspect) - 1);
                if (random.nextInt(20) == 0 || node.baseOf(aspect) <= 0) {
                    node.aspects.remove(aspect);
                    if (random.nextInt(5) == 0) {
                        if (node.modifier == NodeModifier.BRIGHT) {
                            node.modifier = null;
                        } else if (node.modifier == null) {
                            node.modifier = NodeModifier.PALE;
                        }
                        if (node.modifier == NodeModifier.PALE && random.nextInt(5) == 0) {
                            node.modifier = NodeModifier.FADING;
                        }
                    }
                    node.nodeChange();
                    break;
                }
                node.nodeChange();
            }
            if (node.aspects.isEmpty()) {
                // original: a totem keeps its block, only the node is spent
                if (node.inLog()) {
                    level.setBlockAndUpdate(pos, ModBlocks.SILVERWOOD.log().get().defaultBlockState());
                } else if (node.inAir()) {
                    level.removeBlock(pos, false);
                }
                return false;
            }
        }
        if (node.wait > 0) {
            node.wait--;
        }
        if (node.regeneration > 0 && node.wait == 0 && node.count % node.regeneration == 0) {
            node.lastActive = now;
            Holder<Aspect> short_ = belowBase(node, random);
            if (short_ != null) {
                node.addToContainer(short_, 1);
                change = true;
            }
        }
        return change;
    }

    @Nullable
    private static Holder<Aspect> belowBase(AuraNodeBlockEntity node, RandomSource random) {
        List<Holder<Aspect>> short_ = new ArrayList<>();
        for (Holder<Aspect> aspect : node.aspectKeys()) {
            if (node.amount(aspect) < node.baseOf(aspect)) {
                short_.add(aspect);
            }
        }
        return short_.isEmpty() ? null : short_.get(random.nextInt(short_.size()));
    }

    private static boolean taint(ServerLevel level, BlockPos pos, AuraNodeBlockEntity node, boolean change) {
        RandomSource random = level.random;
        if (node.type == NodeType.TAINTED && node.count % 50 == 0) {
            BlockPos spot = pos.offset(random.nextInt(8) - random.nextInt(8), 0, random.nextInt(8) - random.nextInt(8));
            paint(level, spot, ModBiomes.TAINTED_LAND);
            if (me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.HARD_MODE_NODES) && random.nextBoolean()) {
                BlockPos fibre = pos.offset(random.nextInt(5) - random.nextInt(5), random.nextInt(5) - random.nextInt(5),
                        random.nextInt(5) - random.nextInt(5));
                TaintSpread.spreadFibres(level, fibre);
            }
        } else if (node.type != NodeType.PURE && node.type != NodeType.TAINTED && node.count % 100 == 0) {
            if (BiomePaint.at(level, pos).is(ModBiomes.TAINTED_LAND) && random.nextInt(500) == 0) {
                node.type = NodeType.TAINTED;
                node.nodeChange();
            }
        }
        return change;
    }

    private static boolean stability(ServerLevel level, BlockPos pos, AuraNodeBlockEntity node, boolean change) {
        if (node.count % 100 != 0) {
            return change;
        }
        RandomSource random = level.random;
        if (node.type == NodeType.UNSTABLE && random.nextBoolean()) {
            if (node.lock == 0) {
                Holder<Aspect> primal = randomPrimal(node, random);
                if (primal != null && node.takeFromContainer(primal, 1)) {
                    level.addFreshEntity(new AspectOrb(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                            primal, 1));
                    change = true;
                }
            } else if (random.nextInt(10000 / node.lock) == 42) {
                node.type = NodeType.NORMAL;
                change = true;
            }
        }
        if (node.modifier == NodeModifier.FADING && node.lock > 0 && random.nextInt(12500 / node.lock) == 69) {
            node.modifier = NodeModifier.PALE;
            change = true;
        }
        return change;
    }

    @Nullable
    private static Holder<Aspect> randomPrimal(AuraNodeBlockEntity node, RandomSource random) {
        List<Holder<Aspect>> primals = node.aspectKeys().stream().filter(aspect -> aspect.value().isPrimal()).toList();
        return primals.isEmpty() ? null : primals.get(random.nextInt(primals.size()));
    }

    private static boolean overworldly(ServerLevel level) {
        return level.dimension() != Level.NETHER && level.dimension() != Level.END;
    }

    private static boolean pure(ServerLevel level, BlockPos pos, AuraNodeBlockEntity node, boolean change) {
        if (!overworldly(level) || node.type != NodeType.PURE || node.count % 50 != 0) {
            return change;
        }
        RandomSource random = level.random;
        BlockPos spot = pos.offset(random.nextInt(8) - random.nextInt(8), 0, random.nextInt(8) - random.nextInt(8));
        Holder<Biome> there = BiomePaint.at(level, spot);
        if (!there.is(ModBiomes.MAGICAL_FOREST) && (there.is(ModBiomes.TAINTED_LAND) || node.inLog())) {
            paint(level, spot, ModBiomes.MAGICAL_FOREST);
        }
        return change;
    }

    private static boolean dark(ServerLevel level, BlockPos pos, AuraNodeBlockEntity node, boolean change) {
        if (!overworldly(level) || node.type != NodeType.DARK || node.count % 50 != 0) {
            return change;
        }
        RandomSource random = level.random;
        BlockPos spot = pos.offset(random.nextInt(12) - random.nextInt(12), 0,
                random.nextInt(12) - random.nextInt(12));
        paint(level, spot, ModBiomes.EERIE);
        if (me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.HARD_MODE_NODES) && random.nextBoolean()
                && level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 24.0, false) != null) {
            var zombie = ModEntities.FURIOUS_ZOMBIE.get().create(level);
            if (zombie != null && level.getEntitiesOfClass(zombie.getClass(), new AABB(pos).inflate(10.0, 6.0, 10.0))
                    .size() <= 3) {
                double x = pos.getX() + (random.nextDouble() - random.nextDouble()) * 5.0;
                double y = pos.getY() + random.nextInt(3) - 1;
                double z = pos.getZ() + (random.nextDouble() - random.nextDouble()) * 5.0;
                zombie.moveTo(x, y, z, random.nextFloat() * 360.0F, 0.0F);
                if (zombie.checkSpawnRules(level, MobSpawnType.MOB_SUMMONED) && zombie.checkSpawnObstruction(level)) {
                    level.addFreshEntity(zombie);
                    level.levelEvent(2004, pos, 0);
                    zombie.spawnAnim();
                }
            }
        }
        return change;
    }

    private static boolean hungrySecond(ServerLevel level, BlockPos pos, AuraNodeBlockEntity node, boolean change) {
        if (node.type != NodeType.HUNGRY || node.count % 50 != 0) {
            return change;
        }
        BlockPos hit = hungryTarget(level, pos, level.random);
        if (hit != null) {
            BlockState state = level.getBlockState(hit);
            float hardness = state.getDestroySpeed(level, hit);
            if (!state.isAir() && hardness >= 0.0F && hardness < HUNGRY_EATS_BELOW) {
                level.destroyBlock(hit, true);
            }
        }
        return change;
    }

    // a random spot within 16, lowered to the ground, then the first block on the way there
    @Nullable
    public static BlockPos hungryTarget(Level level, BlockPos pos, RandomSource random) {
        int x = pos.getX() + random.nextInt(16) - random.nextInt(16);
        int y = pos.getY() + random.nextInt(16) - random.nextInt(16);
        int z = pos.getZ() + random.nextInt(16) - random.nextInt(16);
        int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        if (y > ground) {
            y = ground;
        }
        BlockPos hit = clipPast(level, Vec3.atCenterOf(pos), Vec3.atCenterOf(new BlockPos(x, y, z)), pos);
        return hit != null && hit.distSqr(pos) < 256.0 ? hit : null;
    }

    @Nullable
    private static BlockPos clipPast(BlockGetter level, Vec3 from, Vec3 to, BlockPos source) {
        // original rayTraceIgnoringSource(true, false, false): selection boxes, still liquid only
        ClipContext context = new ClipContext(from, to, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY,
                net.minecraft.world.phys.shapes.CollisionContext.empty());
        return BlockGetter.traverseBlocks(from, to, context, (ctx, at) -> {
            if (at.equals(source)) {
                return null;
            }
            BlockState state = level.getBlockState(at);
            BlockHitResult block = level.clipWithInteractionOverride(from, to, at, ctx.getBlockShape(state, level, at),
                    state);
            if (block != null) {
                return at.immutable();
            }
            BlockHitResult fluid = ctx.getFluidShape(level.getFluidState(at), level, at).clip(from, to, at);
            return fluid != null ? at.immutable() : null;
        }, ctx -> null);
    }

    private static void paint(ServerLevel level, BlockPos at, net.minecraft.resources.ResourceKey<Biome> biome) {
        BiomePaint.named(level, biome).ifPresent(into -> BiomePaint.paint(level, at, into));
    }

    // original checkLock: a stabilizer directly under, unpowered
    private static void checkLock(Level level, BlockPos pos, AuraNodeBlockEntity node) {
        if ((node.count > 1 && node.count % 50 != 0) || !node.inAir()) {
            return;
        }
        int was = node.lock;
        node.lock = 0;
        BlockPos under = pos.below();
        if (!level.hasNeighborSignal(under)
                && level.getBlockState(under).getBlock() instanceof me.moonscenty.thaumicrekindled.block.NodeStabilizerBlock stabilizer) {
            node.lock = stabilizer.lock();
        }
        if (was != node.lock) {
            node.regeneration = -1;
        }
    }
}
