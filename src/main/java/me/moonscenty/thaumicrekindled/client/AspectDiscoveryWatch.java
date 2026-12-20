package me.moonscenty.thaumicrekindled.client;

import java.util.HashSet;
import java.util.Set;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// original PacketAspectDiscovery lights up the aspects entry and its tab; knowledge arrives here by sync instead
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class AspectDiscoveryWatch {
    // the first sync after joining carries everything already known, so it is taken in quietly
    private static final int SETTLING = 40;

    private static final Set<Aspect> SEEN = new HashSet<>();
    private static int watched;

    private AspectDiscoveryWatch() {
    }

    @SubscribeEvent
    public static void ticked(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            SEEN.clear();
            watched = 0;
            return;
        }
        boolean fresh = false;
        for (Holder<Aspect> aspect : PlayerKnowledge.of(minecraft.player).discovered()) {
            fresh |= SEEN.add(aspect.value());
        }
        if (watched < SETTLING) {
            watched++;
        } else if (fresh) {
            ThaumonomiconScreen.highlight(ThaumicRekindled.id("aspects"), ModResearch.BASICS.location());
        }
    }
}
