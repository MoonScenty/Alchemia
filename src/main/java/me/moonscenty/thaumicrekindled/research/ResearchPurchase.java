package me.moonscenty.thaumicrekindled.research;

import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

// Secondary research is learned straight from the book for experience levels; no note is taken.
public final class ResearchPurchase {
    private ResearchPurchase() {
    }

    public static boolean canBuy(PlayerKnowledge knowledge, ResourceLocation id, ResearchEntry entry) {
        return entry.secondary() && !knowledge.hasResearch(id) && entry.isAvailableTo(knowledge);
    }

    // original: secondary research is paid for in research points
    public static boolean affords(Player player, ResearchEntry entry) {
        PlayerKnowledge known = PlayerKnowledge.of(player);
        for (var aspect : entry.requirements().sortedByName()) {
            if (known.points(aspect) < entry.requirements().get(aspect)) {
                return false;
            }
        }
        return true;
    }

    public static boolean buy(ServerPlayer player, ResourceLocation id) {
        ResearchEntry entry = player.registryAccess().registryOrThrow(ModResearch.ENTRY_KEY).get(id);
        if (entry == null || !canBuy(PlayerKnowledge.of(player), id, entry)) {
            player.displayClientMessage(Component.translatable("research.thaumicrekindled.cant_understand"), false);
            return false;
        }
        if (!affords(player, entry)) {
            return false;
        }
        PlayerKnowledge.update(player, known -> {
            for (var aspect : entry.requirements().sortedByName()) {
                known = known.withPoints(aspect, -entry.requirements().get(aspect));
            }
            return known;
        });
        ResearchCompletion.complete(player, id);
        player.level().playSound(null, player.blockPosition(), ModSounds.LEARN.get(), SoundSource.PLAYERS, 0.75F, 1.0F);
        return true;
    }
}
