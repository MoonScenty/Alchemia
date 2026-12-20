package me.moonscenty.thaumicrekindled.research;

import java.util.Map;

import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.player.WarpData;
import me.moonscenty.thaumicrekindled.player.WarpHandler;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

// The single path for learning research (notes, rites, warp); the testing command bypasses it.
public final class ResearchCompletion {
    private ResearchCompletion() {
    }

    public static boolean complete(Player player, ResourceLocation id) {
        if (PlayerKnowledge.of(player).hasResearch(id)) {
            return false;
        }
        announce(player, id);
        entries(player).getOptional(id).ifPresent(entry -> {
            for (ResourceLocation sibling : entry.siblings()) {
                if (!PlayerKnowledge.of(player).hasResearch(sibling) && ready(player, sibling)) {
                    announce(player, sibling);
                }
            }
        });
        return true;
    }

    // original: reading the book hands over every sibling still owed, parents or not
    public static void collectSiblings(Player player) {
        for (Map.Entry<ResourceKey<ResearchEntry>, ResearchEntry> entry : entries(player).entrySet()) {
            if (PlayerKnowledge.of(player).hasResearch(entry.getKey().location())) {
                for (ResourceLocation sibling : entry.getValue().siblings()) {
                    learn(player, sibling);
                }
            }
        }
    }

    private static void announce(Player player, ResourceLocation id) {
        learn(player, id);
        if (player instanceof net.minecraft.server.level.ServerPlayer served
                && !(served instanceof net.neoforged.neoforge.common.util.FakePlayer)) {
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(served,
                    new me.moonscenty.thaumicrekindled.network.ResearchLearned(id));
        }
    }

    // original ResearchManager.completeResearch: quietly, with the entry's warp
    public static void learn(Player player, ResourceLocation id) {
        if (!PlayerKnowledge.of(player).hasResearch(id)) {
            PlayerKnowledge.update(player, known -> known.withResearch(id));
            entries(player).getOptional(id).ifPresent(entry -> settle(player, entry.warp()));
        }
    }

    // one point is permanent; more is split, the larger half permanent and the rest sticky
    public static void settle(Player player, int warp) {
        if (warp <= 0 || me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.WUSS_MODE)) {
            return;
        }
        int sticking = warp > 1 ? warp / 2 : 0;
        WarpHandler.add(player, WarpData.Kind.PERMANENT, warp - sticking);
        WarpHandler.add(player, WarpData.Kind.STICKY, sticking);
    }

    private static boolean ready(Player player, ResourceLocation id) {
        PlayerKnowledge knowledge = PlayerKnowledge.of(player);
        return entries(player).getOptional(id)
                .map(entry -> entry.isAvailableTo(knowledge))
                .orElse(false);
    }

    private static Registry<ResearchEntry> entries(Player player) {
        return player.level().registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
    }
}
