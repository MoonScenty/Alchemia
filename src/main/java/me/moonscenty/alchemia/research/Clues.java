package me.moonscenty.alchemia.research;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.player.PlayerKnowledge;
import me.moonscenty.alchemia.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// original's createClue: what a scan turns up of hidden and lost research
public final class Clues {
    private Clues() {
    }

    public static List<ResourceLocation> waitingOn(Player player, ScanTarget target, AspectList aspects) {
        PlayerKnowledge knowledge = PlayerKnowledge.of(player);
        List<ResourceLocation> found = new ArrayList<>();
        for (Map.Entry<ResourceKey<ResearchEntry>, ResearchEntry> entry : player.level().registryAccess()
                .registryOrThrow(ModResearch.ENTRY_KEY).entrySet()) {
            ResourceLocation id = entry.getKey().location();
            ResearchEntry research = entry.getValue();
            if (research.requirements().isEmpty() || !research.flags().lost() && !research.flags().hidden()
                    || knowledge.hasResearch(id) || research.isFound(knowledge, id)) {
                continue;
            }
            if (matches(research.triggers(), target, aspects)) {
                found.add(id);
            }
        }
        return found;
    }

    private static boolean matches(ResearchEntry.Triggers triggers, ScanTarget target, AspectList aspects) {
        boolean thing = switch (target) {
            case ScanTarget.OfItem held -> held.stack().is(triggers.items());
            case ScanTarget.OfBlock seen -> seen.state().is(triggers.blocks())
                    || new ItemStack(seen.state().getBlock()).is(triggers.items());
            case ScanTarget.OfEntity seen -> triggers.entities().contains(seen.entity().getType().builtInRegistryHolder());
            default -> false;
        };
        if (thing) {
            return true;
        }
        for (Holder<Aspect> aspect : triggers.aspects()) {
            if (aspects.get(aspect) > 0) {
                return true;
            }
        }
        return false;
    }

    // original: one of everything a scan turns up, at random
    public static boolean find(Player player, ScanTarget target, AspectList aspects) {
        List<ResourceLocation> found = waitingOn(player, target, aspects);
        return !found.isEmpty() && give(player, found.get(player.getRandom().nextInt(found.size())));
    }

    public static boolean give(Player player, ResourceLocation research) {
        ResourceLocation found = ResearchEntry.found(research);
        PlayerKnowledge knowledge = PlayerKnowledge.of(player);
        if (knowledge.hasResearch(research) || knowledge.hasResearch(found)) {
            return false;
        }
        PlayerKnowledge.update(player, known -> known.withResearch(found));
        player.displayClientMessage(Component.translatable("research.alchemia.clue").withStyle(ChatFormatting.GREEN),
                false);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.LEARN.get(),
                SoundSource.PLAYERS, 0.2F, 1.0F + player.getRandom().nextFloat() * 0.1F);
        return true;
    }
}
