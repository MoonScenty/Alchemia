package me.moonscenty.thaumicrekindled.client;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.network.EssentiaSource;
import me.moonscenty.thaumicrekindled.particle.EssenceOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// original EssentiaHandler.sourceFX: a stream runs fifteen ticks, one drop a tick, the last five shrinking
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class EssentiaStreams {
    private static final int RUNS = 15;
    private static final int FADES = 5;
    private static final Map<EssentiaSource, int[]> STREAMS = new LinkedHashMap<>();
    private static int ticks;

    private EssentiaStreams() {
    }

    // original: a stream already running just starts its fifteen ticks again
    public static void start(EssentiaSource stream) {
        STREAMS.computeIfAbsent(stream, key -> new int[1])[0] = RUNS;
    }

    @SubscribeEvent
    public static void ticked(ClientTickEvent.Pre event) {
        ticks++;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            STREAMS.clear();
            return;
        }
        Iterator<Map.Entry<EssentiaSource, int[]>> it = STREAMS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<EssentiaSource, int[]> entry = it.next();
            int[] left = entry.getValue();
            if (left[0] <= 0) {
                it.remove();
                continue;
            }
            EssentiaSource stream = entry.getKey();
            boolean fading = left[0] <= FADES;
            float scale = fading ? left[0] * left[0] / (float) (FADES * FADES) : 1.0F;
            int count = fading ? ticks - (FADES - left[0]) : ticks;
            Vec3 from = Vec3.atCenterOf(stream.source());
            minecraft.particleEngine.createParticle(new EssenceOptions(stream.colour(),
                    Vec3.atCenterOf(stream.sink()).toVector3f(), count, scale), from.x, from.y, from.z, 0, 0, 0);
            left[0]--;
        }
    }
}
