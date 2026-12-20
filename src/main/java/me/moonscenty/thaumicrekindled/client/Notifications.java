package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.mojang.blaze3d.systems.RenderSystem;
import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.network.Notice;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

// original PlayerNotifications and REHNotifyHandler: lines in the lower right, aspects flying to the book
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class Notifications {
    private static final ResourceLocation SPARKLES = ThaumicRekindled.id("textures/misc/legacy_particles.png");
    private static final ResourceLocation BOOK = ThaumicRekindled.id("textures/item/thaumonomicon.png");
    private static final long FLIGHT = 1500L;

    private static List<Line> lines = new ArrayList<>();
    private static List<Flyer> flyers = new ArrayList<>();
    private static long quietUntil;

    private record Line(Component text, @Nullable Aspect aspect, long expire, long created) {
    }

    private record Flyer(Aspect aspect, float startX, float startY, long created, long expire) {
    }

    private Notifications() {
    }

    public static void receive(Notice notice) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        RandomSource random = minecraft.player.getRandom();
        Aspect aspect = notice.aspect().map(holder -> holder.value()).orElse(null);
        add(notice.text(), aspect);
        for (int i = 0; i < notice.flyers() && aspect != null; i++) {
            long at = Util.getMillis() + random.nextInt(1000);
            flyers.add(new Flyer(aspect, 0.4F + random.nextFloat() * 0.2F, 0.4F + random.nextFloat() * 0.2F, at,
                    at + FLIGHT));
        }
        switch (notice.sound()) {
            case Notice.DISCOVERY -> minecraft.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.2F,
                    0.5F + random.nextFloat() * 0.2F);
            case Notice.POINTS -> {
                if (Util.getMillis() > quietUntil) {
                    minecraft.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.1F,
                            0.9F + random.nextFloat() * 0.2F);
                    quietUntil = Util.getMillis() + 100L;
                }
            }
            case Notice.CLUE -> minecraft.player.playSound(ModSounds.LEARN.get(), 0.2F,
                    1.0F + random.nextFloat() * 0.1F);
            default -> {
            }
        }
    }

    public static void add(Component text, @Nullable Aspect aspect) {
        long time = Util.getMillis();
        int delay = ThaumicRekindledConfig.NOTIFICATION_DELAY.get();
        long bonus = lines.isEmpty() ? delay / 2 : 0L;
        lines.add(new Line(text, aspect, time + delay + bonus, time + delay / 4));
    }

    // only the oldest line counts down; the rest wait their turn
    private static List<Line> update(long time) {
        int delay = ThaumicRekindledConfig.NOTIFICATION_DELAY.get();
        List<Line> kept = new ArrayList<>();
        boolean first = true;
        for (Line line : lines) {
            if (line.expire() >= time) {
                kept.add(first ? line : new Line(line.text(), line.aspect(), time + delay, line.created()));
            }
            first = false;
        }
        lines = kept;
        return kept;
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (Minecraft.getInstance().player != null) {
            render(event.getGuiGraphics());
        }
    }

    public static void render(GuiGraphics graphics) {
        long time = Util.getMillis();
        if (!update(time).isEmpty()) {
            drawLines(graphics, time);
        }
        flyers.removeIf(flyer -> flyer.expire() < time);
        if (!flyers.isEmpty()) {
            drawFlyers(graphics, time);
        }
    }

    private static void drawLines(GuiGraphics graphics, long time) {
        Minecraft minecraft = Minecraft.getInstance();
        int delay = ThaumicRekindledConfig.NOTIFICATION_DELAY.get();
        int k = graphics.guiWidth();
        int l = graphics.guiHeight();
        int max = ThaumicRekindledConfig.NOTIFICATION_MAX.get();
        float shift = -8.0F;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (int entry = 0; entry < lines.size() && entry < max; entry++) {
            Line line = lines.get(entry);
            boolean newest = entry == lines.size() - 1 && line.created() > time;
            int size = minecraft.font.width(line.text()) / 2;
            int alpha = 255;
            if (newest) {
                alpha = 255 - (int) ((float) (line.created() - time) / (delay / 4.0F) * 240.0F);
            }
            if (line.expire() < time + delay) {
                alpha = (int) (255.0F - (float) (time + delay - line.expire()) / delay * 240.0F);
                shift = -8.0F * (alpha / 255.0F);
            }
            float y = l - entry * 8 + shift;
            graphics.pose().pushPose();
            graphics.pose().translate(k - size - 10, y, 0.0F);
            graphics.pose().scale(0.5F, 0.5F, 0.5F);
            graphics.drawString(minecraft.font, line.text(), -4, -8, Math.max(4, alpha / 2) << 24 | 0xFFFFFF);
            graphics.pose().popPose();
            RenderSystem.enableBlend();
            if (line.aspect() != null) {
                int colour = line.aspect().color();
                graphics.setColor((colour >> 16 & 0xFF) / 255.0F, (colour >> 8 & 0xFF) / 255.0F,
                        (colour & 0xFF) / 255.0F, alpha / 511.0F);
                graphics.pose().pushPose();
                graphics.pose().translate(k - 9, y - 6.0F, 0.0F);
                graphics.blit(line.aspect().icon(), 0, 0, 8, 8, 0.0F, 0.0F, 16, 16, 16, 16);
                graphics.pose().popPose();
                graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
            if (newest) {
                float scale = (float) (line.created() - time) / (delay / 4.0F);
                float fade = (255 - (int) (scale * 240.0F)) / 511.0F;
                float ease = (1.0F - scale) * (1.0F - scale) * (1.0F - scale);
                int frame = 16 * ((minecraft.player.tickCount + entry * 3) % 16);
                graphics.pose().pushPose();
                graphics.pose().translate(k - 5 - 8.0F * scale - ease * size * 3.0F, y - 2.0F - 8.0F * scale,
                        0.0F);
                graphics.pose().scale(scale, scale, scale);
                graphics.setColor(1.0F, 1.0F, 1.0F, 0.5F - fade);
                graphics.blit(SPARKLES, 0, 0, frame, 80, 16, 16, 256, 256);
                graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                graphics.pose().popPose();
            }
        }
        RenderSystem.disableBlend();
    }

    private static void drawFlyers(GuiGraphics graphics, long time) {
        int k = graphics.guiWidth();
        int l = graphics.guiHeight();
        float brightest = 0.0F;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (Flyer flyer : flyers) {
            if (flyer.created() > time) {
                continue;
            }
            double startX = (int) (k * flyer.startX());
            double startY = (int) (l * flyer.startY());
            double bendX = (int) (k * (0.25F + flyer.startX()));
            double bendY = (int) (l * flyer.startY());
            double t = (double) (time - flyer.created()) / (flyer.expire() - flyer.created());
            double x = (1.0 - t) * (1.0 - t) * startX + 2.0 * (1.0 - t) * t * bendX + t * t * k;
            double y = (1.0 - t) * (1.0 - t) * startY + 2.0 * (1.0 - t) * t * bendY + t * t * -8.0;
            float alpha = t < 0.3 ? (float) (t / 0.3) : t > 0.66 ? (float) (1.0 - (t - 0.66) / 0.34) : 1.0F;
            brightest = Math.max(brightest, alpha);
            int colour = flyer.aspect().color();
            graphics.setColor((colour >> 16 & 0xFF) / 255.0F, (colour >> 8 & 0xFF) / 255.0F,
                    (colour & 0xFF) / 255.0F, alpha * 0.66F);
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 0.0);
            graphics.pose().scale(0.075F * alpha, 0.075F * alpha, 1.0F);
            graphics.blit(flyer.aspect().icon(), 0, 0, 256, 256, 0.0F, 0.0F, 16, 16, 16, 16);
            graphics.pose().popPose();
        }
        if (brightest > 0.0F) {
            graphics.setColor(1.0F, 1.0F, 1.0F, brightest);
            graphics.blit(BOOK, k - 16, 0, 0.0F, 0.0F, 16, 16, 16, 16);
        }
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}
