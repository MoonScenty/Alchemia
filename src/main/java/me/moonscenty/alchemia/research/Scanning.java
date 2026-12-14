package me.moonscenty.alchemia.research;

import java.util.List;
import java.util.Optional;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.aura.node.AuraNodeBlockEntity;
import me.moonscenty.alchemia.player.PlayerKnowledge;
import net.minecraft.ChatFormatting;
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
            case ScanTarget.OfBlock seen -> seen.state().getBlock().asItem() != Items.AIR
                    ? itemKey(new ItemStack(seen.state().getBlock()))
                    : "block:" + BuiltInRegistries.BLOCK.getKey(seen.state().getBlock());
            case ScanTarget.OfEntity seen -> entityKey(seen.entity());
            case ScanTarget.OfNode node -> "node:" + node.node().getLevel().dimension().location() + ":"
                    + node.node().getBlockPos().asLong();
        };
    }

    public static String itemKey(ItemStack stack) {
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
            say(player, Component.translatable("scan.alchemia.already_known", target.displayName()), ChatFormatting.GRAY);
            return AspectList.EMPTY;
        }
        AspectList aspects = target.aspects();
        if (aspects.isEmpty()) {
            say(player, Component.translatable("scan.alchemia.nothing", target.displayName()), ChatFormatting.DARK_PURPLE);
            return AspectList.EMPTY;
        }
        for (Holder<Aspect> aspect : aspects.sortedByName()) {
            if (!before.knowsParts(aspect)) {
                Holder<Aspect> missing = aspect.value().components().orElseThrow().stream()
                        .filter(part -> !before.knows(part)).findFirst().orElseThrow();
                say(player, Component.translatable("scan.alchemia.parent", missing.value().displayName()),
                        ChatFormatting.DARK_PURPLE);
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
        report(player, target, gained);
        Clues.find(player, target, gained);
        return gained;
    }

    // original checkAndSyncAspectKnowledge: a new aspect brings two more, a full pool far fewer
    public static int gain(Player player, Holder<Aspect> aspect, int amount) {
        PlayerKnowledge known = PlayerKnowledge.of(player);
        if (!known.knows(aspect)) {
            amount += DISCOVERY_BONUS;
            say(player, Component.translatable("scan.alchemia.discovered", aspect.value().displayName()),
                    ChatFormatting.DARK_AQUA);
        }
        int held = known.points(aspect);
        int cap = me.moonscenty.alchemia.AlchemiaConfig.server(me.moonscenty.alchemia.AlchemiaConfig.ASPECT_TOTAL_CAP);
        if (held >= cap) {
            amount = (int) Math.sqrt(amount);
        }
        if (amount > 1 && held >= cap * 1.25F) {
            amount = 1;
        }
        int added = amount;
        PlayerKnowledge.update(player, knowledge -> knowledge.withPoints(aspect, added));
        return added;
    }

    private static void report(Player player, ScanTarget target, AspectList gained) {
        Component list = gained.sortedByName().stream()
                .map(aspect -> (Component) Component.translatable("scan.alchemia.points",
                        aspect.value().displayName(), gained.get(aspect)))
                .reduce((a, b) -> Component.empty().append(a).append(", ").append(b))
                .orElse(Component.empty());
        say(player, Component.translatable("scan.alchemia.learned", target.displayName(), list), ChatFormatting.AQUA);
        Alchemia.LOGGER.debug("{} gained {} from {}", player.getName().getString(), gained,
                target.displayName().getString());
    }

    private static void say(Player player, Component message, ChatFormatting colour) {
        player.sendSystemMessage(message.copy().withStyle(colour));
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
