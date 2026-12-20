package me.moonscenty.thaumicrekindled.research;

import java.util.Optional;

import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

// A recipe is known once the research it is written under is.
public final class RecipeGates {
    private RecipeGates() {
    }

    public static boolean known(PlayerKnowledge knowledge, ResourceLocation recipe, Optional<ResourceLocation> research) {
        return research.map(knowledge::hasResearch).orElse(true);
    }

    public static boolean known(Player player, ResourceLocation recipe, Optional<ResourceLocation> research) {
        if (player == null) {
            return research.isEmpty();
        }
        return known(PlayerKnowledge.of(player), recipe, research);
    }
}
