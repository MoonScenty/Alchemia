package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.Champions;
import me.moonscenty.thaumicrekindled.entity.boss.ThaumcraftBoss;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class NoChanceChampions {
    private NoChanceChampions() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void joined(EntityJoinLevelEvent event) {
        if (event.getLevel().getServer() instanceof GameTestServer && event.getEntity() instanceof Monster mob
                && !(mob instanceof ThaumcraftBoss) && !Champions.isChampion(mob)) {
            mob.setData(ModAttachments.CHAMPION, Champions.ORDINARY);
        }
    }
}
