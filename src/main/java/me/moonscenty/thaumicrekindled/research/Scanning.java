package me.moonscenty.thaumicrekindled.research;

import java.util.Optional;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.network.Notice;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Scanning {
    public static final double REACH = 9.0;
    // original's values: the scanning soft cap per aspect, and what a new aspect adds
    private static final int DISCOVERY_BONUS = 2;

    private Scanning() {
    }

    public static Optional<ScanTarget> lookingAt(Player player) {
        Level level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 aim = eye.add(player.getLookAngle().scale(REACH));

        // an entity in the way is read before the block behind it
        BlockHitResult block = level.clip(new ClipContext(eye, aim, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        double blockDistance = block.getType() == HitResult.Type.MISS ? REACH * REACH : eye.distanceToSqr(block.getLocation());

        EntityHitResult hit = findEntity(player, eye, aim, blockDistance);
        if (hit != null) {
            return Optional.of(ScanTarget.of(hit.getEntity()));
        }
        if (block.getType() == HitResult.Type.BLOCK
                && level.getBlockEntity(block.getBlockPos()) instanceof AuraNodeBlockEntity node) {
            return Optional.of(new ScanTarget.OfNode(node));
        }
        if (block.getType() == HitResult.Type.BLOCK) {
            return Optional.of(new ScanTarget.OfBlock(level, block.getBlockPos(), level.getBlockState(block.getBlockPos())));
        }
        return Optional.empty();
    }

    // original isValidScanTarget: a thing is read only once
    public static boolean hasAnythingToTeach(Player player, ScanTarget target) {
        return !PlayerKnowledge.of(player).hasScanned(key(target));
    }

    // original generateItemHash / generateEntityHash / the node's id
    public static String key(ScanTarget target) {
        return switch (target) {
            case ScanTarget.OfItem held -> itemKey(held.stack());
            case ScanTarget.OfBlock seen when seen.state().getBlock()
                    instanceof me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock -> itemKey(
                            me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.grown(
                                    seen.state().getValue(me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.GROWTH)));
            case ScanTarget.OfBlock seen -> seen.state().getBlock().asItem() != Items.AIR
                    ? itemKey(new ItemStack(seen.state().getBlock()))
                    : "block:" + BuiltInRegistries.BLOCK.getKey(seen.state().getBlock());
            case ScanTarget.OfEntity seen -> entityKey(seen.entity());
            case ScanTarget.OfNode node -> "node:" + node.node().id();
        };
    }

    public static String itemKey(ItemStack stack) {
        int growth = me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.growthOf(stack);
        if (growth != 0) {
            return "item:" + BuiltInRegistries.ITEM.getKey(stack.getItem()) + "#" + growth;
        }
        return "item:" + BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    private static String entityKey(Entity entity) {
        String key = "entity:" + BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (entity instanceof Player other) {
            key += ":" + other.getGameProfile().getName();
        }
        if (entity instanceof LivingEntity living && living.isBaby()) {
            key += ":child";
        }
        if (entity instanceof Creeper creeper) {
            key += (creeper.getSwellDir() > 0 ? ":flashing" : "") + (creeper.isPowered() ? ":powered" : "");
        }
        return key;
    }

    // original completeScan: returns the points gained, empty if nothing could be read
    public static AspectList scan(Player player, ScanTarget target) {
        PlayerKnowledge before = PlayerKnowledge.of(player);
        String key = key(target);
        if (before.hasScanned(key)) {
            return AspectList.EMPTY;
        }
        AspectList aspects = target.aspects();
        if (aspects.isEmpty()) {
            Notice.tell(player, Component.translatable("notice.thaumicrekindled.unknown"));
            return AspectList.EMPTY;
        }
        for (Holder<Aspect> aspect : aspects.sortedByName()) {
            if (!before.knowsParts(aspect)) {
                Holder<Aspect> missing = aspect.value().components().orElseThrow().stream()
                        .filter(part -> !before.knows(part)).findFirst().orElseThrow();
                Notice.tell(player, Component.translatable("notice.thaumicrekindled.study", missing.value().description()));
                return AspectList.EMPTY;
            }
        }

        PlayerKnowledge.update(player, known -> known.withScanned(key));
        AspectList gained = AspectList.EMPTY;
        for (Holder<Aspect> aspect : aspects.sortedByName()) {
            int got = gain(player, aspect, aspects.get(aspect));
            if (got > 0) {
                gained = gained.add(aspect, got);
            }
        }
        ThaumicRekindled.LOGGER.debug("{} gained {} from {}", player.getName().getString(), gained,
                target.displayName().getString());
        // original: a node scan leaves the clue unset, so it never hints at hidden research
        if (!(target instanceof ScanTarget.OfNode)) {
            Clues.find(player, target, gained);
        }
        return gained;
    }

    // original checkAndSyncAspectKnowledge: a new aspect brings two more, a full pool far fewer
    public static int gain(Player player, Holder<Aspect> aspect, int amount) {
        PlayerKnowledge known = PlayerKnowledge.of(player);
        if (!known.knows(aspect)) {
            amount += DISCOVERY_BONUS;
            Notice.discovered(player, aspect);
        }
        int held = known.points(aspect);
        int cap = me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.ASPECT_TOTAL_CAP);
        if (held >= cap) {
            amount = (int) Math.sqrt(amount);
        }
        if (amount > 1 && held >= cap * 1.25F) {
            amount = 1;
        }
        int added = amount;
        PlayerKnowledge.update(player, knowledge -> knowledge.withPoints(aspect, added));
        Notice.points(player, aspect, added);
        return added;
    }

    public static boolean readable(Entity entity) {
        return !entity.isSpectator() && entity.isPickable();
    }

    private static EntityHitResult findEntity(Player player, Vec3 eye, Vec3 aim, double maxDistanceSqr) {
        AABB search = player.getBoundingBox().expandTowards(player.getLookAngle().scale(REACH)).inflate(1);
        EntityHitResult closest = null;
        double closestDistance = maxDistanceSqr;

        for (Entity candidate : player.level().getEntities(player, search, Scanning::readable)) {
            Optional<Vec3> touch = candidate.getBoundingBox().inflate(0.3).clip(eye, aim);
            if (touch.isEmpty()) {
                continue;
            }
            double distance = eye.distanceToSqr(touch.get());
            if (distance < closestDistance) {
                closestDistance = distance;
                closest = new EntityHitResult(candidate, touch.get());
            }
        }
        return closest;
    }
}
