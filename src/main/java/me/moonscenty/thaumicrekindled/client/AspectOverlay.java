package me.moonscenty.thaumicrekindled.client;

import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public class AspectOverlay {
    private static final ResourceLocation BACKGROUND = ThaumicRekindled.id("textures/aspect/background.png");
    private static final ResourceLocation UNKNOWN = ThaumicRekindled.id("textures/aspect/unknown.png");
    private static final int ICON = 16;
    private static final int SPACING = 18;
    private static final int RIGHT = 9;
    private static final int RISE = 34;
    private static final float BACK_SCALE = 1.25F;

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen) || !shouldShow()) {
            return;
        }

        Slot slot = screen.getSlotUnderMouse();
        if (slot == null || !slot.hasItem()) {
            return;
        }

        AspectList aspects = Aspects.of(slot.getItem());
        PlayerKnowledge knowledge = PlayerKnowledge.of(screen.getMinecraft().player);
        // original: only what has been scanned shows its aspects
        if (!aspects.isEmpty() && knowledge.hasScanned(me.moonscenty.thaumicrekindled.research.Scanning.itemKey(slot.getItem()))) {
            draw(event.getGuiGraphics(), screen, event.getMouseX(), event.getMouseY(), aspects, knowledge);
        }
    }

    private static boolean shouldShow() {
        return Screen.hasShiftDown() != ThaumicRekindledConfig.ALWAYS_SHOW_ASPECTS.get();
    }

    // original renderAspectsInGui: a row up and to the right of the mouse
    private static void draw(GuiGraphics graphics, AbstractContainerScreen<?> screen, int mouseX, int mouseY,
            AspectList aspects, PlayerKnowledge knowledge) {
        List<Holder<Aspect>> order = aspects.sortedByAmount();
        int left = mouseX + RIGHT;
        int top = mouseY - RISE;

        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 400);
        RenderSystem.enableBlend();

        for (int index = 0; index < order.size(); index++) {
            Holder<Aspect> holder = order.get(index);
            int x = left + index * SPACING;
            if (knowledge.knows(holder)) {
                drawIcon(graphics, holder.value(), x, top);
                drawAmount(graphics, screen.getMinecraft().font, aspects.get(holder), x, top);
            } else {
                drawUnknown(graphics, x, top);
            }
        }

        RenderSystem.disableBlend();
        graphics.pose().popPose();
    }

    // blend re-enabled per call: drawing text turns it back off
    private static void drawIcon(GuiGraphics graphics, Aspect aspect, int x, int y) {
        back(graphics, x, y);
        int color = aspect.color();
        graphics.setColor(((color >> 16) & 0xFF) / 255F, ((color >> 8) & 0xFF) / 255F, (color & 0xFF) / 255F, 1F);
        graphics.blit(aspect.icon(), x, y, 0, 0, ICON, ICON, ICON, ICON);
        graphics.setColor(1F, 1F, 1F, 1F);
    }

    private static void drawUnknown(GuiGraphics graphics, int x, int y) {
        back(graphics, x, y);
        graphics.blit(UNKNOWN, x, y, 0, 0, ICON, ICON, ICON, ICON);
    }

    private static void back(GuiGraphics graphics, int x, int y) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.pose().pushPose();
        graphics.pose().translate(x - 2, y - 2, 0);
        graphics.pose().scale(BACK_SCALE, BACK_SCALE, 1F);
        graphics.blit(BACKGROUND, 0, 0, 0, 0, ICON, ICON, ICON, ICON);
        graphics.pose().popPose();
    }

    private static void drawAmount(GuiGraphics graphics, Font font, int amount, int x, int y) {
        drawAmount(graphics, font, String.valueOf(amount), x, y);
    }

    // original UtilsFX.drawTag's count: half size in the corner, rimmed in black
    static void drawAmount(GuiGraphics graphics, Font font, String text, int x, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate(x + ICON - font.width(text) * 0.5F, y + ICON - font.lineHeight * 0.5F, 0);
        graphics.pose().scale(0.5F, 0.5F, 1F);
        // original: a black rim on four sides, not a shadow
        graphics.drawString(font, text, -1, 0, 0, false);
        graphics.drawString(font, text, 1, 0, 0, false);
        graphics.drawString(font, text, 0, -1, 0, false);
        graphics.drawString(font, text, 0, 1, 0, false);
        graphics.drawString(font, text, 0, 0, 0xFFFFFF, false);
        graphics.pose().popPose();
    }
}
