package me.moonscenty.thaumicrekindled.aura.node;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

// TC4 TileNode.onUsingWandTick: hold use on a node to draw its vis into the wand
public final class NodeTapping {
    // one map per side is enough: each side has its own player objects
    private static final Map<Player, BlockPos> TAPPING = new WeakHashMap<>();

    private NodeTapping() {
    }

    public static boolean start(Player player, InteractionHand hand, BlockPos pos) {
        if (!(player.level().getBlockEntity(pos) instanceof AuraNodeBlockEntity)) {
            return false;
        }
        TAPPING.put(player, pos.immutable());
        player.startUsingItem(hand);
        return true;
    }

    public static boolean tapping(LivingEntity using) {
        return using instanceof Player player && TAPPING.containsKey(player);
    }

    public static void stop(LivingEntity using) {
        if (using instanceof Player player) {
            BlockPos pos = TAPPING.remove(player);
            if (pos != null && player.level().getBlockEntity(pos) instanceof AuraNodeBlockEntity node) {
                node.drainer = null;
            }
        }
    }

    public static void tick(Player player, ItemStack wand, int count) {
        BlockPos pos = TAPPING.get(player);
        if (pos == null || !(player.level().getBlockEntity(pos) instanceof AuraNodeBlockEntity node)) {
            player.stopUsingItem();
            return;
        }
        HitResult hit = player.pick(player.blockInteractionRange(), 1.0F, true);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK
                || !block.getBlockPos().equals(pos)) {
            player.stopUsingItem();
        }

        if (count % 5 == 0) {
            PlayerKnowledge knowledge = PlayerKnowledge.of(player);
            int tap = 1;
            if (knowledge.hasResearch(ThaumicRekindled.id("node_tapper1"))) {
                tap++;
            }
            if (knowledge.hasResearch(ThaumicRekindled.id("node_tapper2"))) {
                tap++;
            }
            boolean preserve = !player.isShiftKeyDown() && knowledge.hasResearch(ThaumicRekindled.id("node_preserve"))
                    && WandItem.rod(wand) != ModWandParts.WOOD.get() && WandItem.cap(wand) != ModWandParts.IRON.get();
            boolean server = !player.level().isClientSide;
            boolean success = false;
            Holder<Aspect> aspect = chooseFiltered(node, WandItem.withRoom(wand), preserve, player);
            if (aspect != null) {
                int amount = node.amount(aspect);
                tap = Math.min(tap, amount);
                if (preserve && tap == amount) {
                    tap--;
                }
                if (tap > 0) {
                    int left = WandItem.addVis(wand, aspect, tap, server);
                    if (left < tap) {
                        node.drainColour = aspect.value().color();
                        if (server) {
                            node.takeFromContainer(aspect, tap - left);
                            node.sync();
                        }
                        success = true;
                    }
                }
            }
            node.drainer = success ? player.getUUID() : null;
        }

        if (player.level().isClientSide) {
            node.colour = ease(node.drainColour, node.colour);
        }
    }

    // original chooseRandomFilteredFromSource
    private static Holder<Aspect> chooseFiltered(AuraNodeBlockEntity node, List<Holder<Aspect>> room,
            boolean preserve, Player player) {
        int min = preserve ? 1 : 0;
        List<Holder<Aspect>> valid = new ArrayList<>();
        for (Holder<Aspect> aspect : node.aspectKeys()) {
            if (room.contains(aspect) && node.amount(aspect) > min) {
                valid.add(aspect);
            }
        }
        return valid.isEmpty() ? null : valid.get(player.getRandom().nextInt(valid.size()));
    }

    private static int ease(int target, int colour) {
        int red = (((target >> 16) & 0xFF) + ((colour >> 16) & 0xFF) * 4) / 5;
        int green = (((target >> 8) & 0xFF) + ((colour >> 8) & 0xFF) * 4) / 5;
        int blue = ((target & 0xFF) + (colour & 0xFF) * 4) / 5;
        return red << 16 | green << 8 | blue;
    }
}
