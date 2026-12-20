package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

// original GuiResearchPopup: one banner at a time slides down from the top left, over any screen
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class ResearchPopup {
    private static final ResourceLocation BACKGROUND = ResourceLocation.withDefaultNamespace("toast/advancement");
    private static final double SHOWN_FOR = 3000.0;
    private static final List<Shown> QUEUE = new ArrayList<>();
    private static long started;

    private record Shown(ResourceLocation research, ItemStack icon, java.util.Optional<ResourceLocation> picture) {
    }

    private ResearchPopup() {
    }

    public static void show(ResourceLocation research) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        ResearchEntry entry = minecraft.level.registryAccess().registryOrThrow(ModResearch.ENTRY_KEY).get(research);
        if (QUEUE.isEmpty()) {
            started = Util.getMillis();
        }
        QUEUE.add(new Shown(research, entry == null ? ItemStack.EMPTY : entry.iconStack(),
                entry == null ? java.util.Optional.empty() : entry.texture()));
        if (entry != null) {
            ThaumonomiconScreen.highlight(research, entry.category().location());
            ThaumonomiconScreen.lookAt(entry.column(), entry.row());
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (Minecraft.getInstance().screen == null) {
            render(event.getGuiGraphics());
        }
    }

    @SubscribeEvent
    public static void onRenderScreen(ScreenEvent.Render.Post event) {
        render(event.getGuiGraphics());
    }

    private static void render(GuiGraphics graphics) {
        if (QUEUE.isEmpty()) {
            return;
        }
        double shown = (Util.getMillis() - started) / SHOWN_FOR;
        if (shown < 0.0 || shown > 1.0) {
            QUEUE.remove(0);
            started = Util.getMillis();
            return;
        }
        double out = shown * 2.0;
        if (out > 1.0) {
            out = 2.0 - out;
        }
        out = Math.max(0.0, 1.0 - out * 4.0);
        out *= out;
        out *= out;
        int top = -(int) (out * 36.0);
        Shown first = QUEUE.get(0);
        var font = Minecraft.getInstance().font;
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        graphics.blitSprite(BACKGROUND, 0, top, 160, 32);
        graphics.drawString(font, Component.translatable("research.thaumicrekindled.complete"), 30, top + 7, 0xFFFFFF00,
                false);
        Component name = ResearchEntry.displayName(first.research());
        int wide = font.width(name);
        if (wide <= 125) {
            graphics.drawString(font, name, 30, top + 18, 0xFFFFFFFF, false);
        } else {
            float squeeze = 125.0F / wide;
            graphics.pose().pushPose();
            graphics.pose().translate(30.0F, top + 16 + 2.0F / squeeze, 0.0F);
            graphics.pose().scale(squeeze, squeeze, squeeze);
            graphics.drawString(font, name, 0, 0, 0xFFFFFFFF, false);
            graphics.pose().popPose();
        }
        if (first.picture().isPresent()) {
            // original icon_resource: the research's own picture
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            graphics.blit(first.picture().get(), 8, top + 8, 0, 0, 16, 16, 16, 16);
        } else {
            graphics.renderFakeItem(first.icon(), 8, top + 8);
        }
        graphics.pose().popPose();
    }
}
