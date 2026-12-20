package me.moonscenty.thaumicrekindled.research;

import java.util.Map;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

// Re-applied on every login, so entries added to the pack later reach existing players.
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public class StartingResearch {
    private StartingResearch() {
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            boolean first = !player.hasData(ModAttachments.KNOWLEDGE);
            grant(player);
            if (first) {
                PlayerKnowledge.update(player, known -> firstPoints(known, player.getRandom()));
            }
        }
    }

    // original ResearchManager.loadPlayerData: a player with no save gets 15 to 19 of each primal
    public static PlayerKnowledge firstPoints(PlayerKnowledge knowledge, net.minecraft.util.RandomSource random) {
        PlayerKnowledge result = knowledge;
        for (net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect> primal
                : me.moonscenty.thaumicrekindled.registry.ModAspects.primals()) {
            result = result.withPoints(primal, 15 + random.nextInt(5));
        }
        return result;
    }

    public static void grant(ServerPlayer player) {
        Registry<ResearchEntry> entries = player.registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
        PlayerKnowledge before = PlayerKnowledge.of(player);
        PlayerKnowledge after = fold(before, entries);
        if (after != before) {
            player.setData(ModAttachments.KNOWLEDGE, after);
        }
    }

    public static PlayerKnowledge fold(PlayerKnowledge knowledge, Registry<ResearchEntry> entries) {
        PlayerKnowledge result = knowledge;
        for (Map.Entry<ResourceKey<ResearchEntry>, ResearchEntry> entry : entries.entrySet()) {
            if (entry.getValue().autoUnlock()) {
                result = result.withResearch(entry.getKey().location());
            }
        }
        return result;
    }
}
