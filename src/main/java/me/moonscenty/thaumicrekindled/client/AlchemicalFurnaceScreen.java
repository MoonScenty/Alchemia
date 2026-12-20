package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.menu.AlchemicalFurnaceMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class AlchemicalFurnaceScreen extends AbstractContainerScreen<AlchemicalFurnaceMenu> {
    private static final ResourceLocation PANEL = ThaumicRekindled.id("textures/gui/alchemical_furnace.png");
    private static final int SHEET = 256;
    private static final int PANEL_W = 176;
    private static final int PANEL_H = 166;

    private static final int FIRE_X = 80;
    private static final int FIRE_Y = 26;
    private static final int FIRE_W = 16;
    private static final int FIRE_H = 20;
    private static final int FIRE_FROM_X = 176;

    private static final int HELD_X = 61;
    private static final int HELD_Y = 12;
    private static final int HELD_W = 8;
    private static final int HELD_H = 48;
    private static final int HELD_FROM_X = 200;
    private static final int GLASS_X = 60;
    private static final int GLASS_Y = 8;
    private static final int GLASS_W = 10;
    private static final int GLASS_H = 55;
    private static final int GLASS_FROM_X = 232;

    private static final int COOKED_X = 106;
    private static final int COOKED_Y = 13;
    private static final int COOKED_W = 9;
    private static final int COOKED_H = 46;
    private static final int COOKED_FROM_X = 216;

    public AlchemicalFurnaceScreen(AlchemicalFurnaceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = PANEL_W;
        imageHeight = PANEL_H;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PANEL, leftPos, topPos, 0, 0, PANEL_W, PANEL_H, SHEET, SHEET);
        gauge(graphics, FIRE_X, FIRE_Y, FIRE_W, FIRE_H, FIRE_FROM_X, menu.burning());
        gauge(graphics, HELD_X, HELD_Y, HELD_W, HELD_H, HELD_FROM_X, menu.filled());
        gauge(graphics, COOKED_X, COOKED_Y, COOKED_W, COOKED_H, COOKED_FROM_X, menu.cooked());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PANEL, leftPos + GLASS_X, topPos + GLASS_Y, GLASS_FROM_X, 0, GLASS_W, GLASS_H, SHEET, SHEET);
        RenderSystem.disableBlend();
    }

    private void gauge(GuiGraphics graphics, int x, int y, int wide, int tall, int fromX, float share) {
        int high = Math.round(Math.max(0.0F, Math.min(1.0F, share)) * tall);
        if (high <= 0) {
            return;
        }
        graphics.blit(PANEL, leftPos + x, topPos + y + tall - high, fromX, tall - high, wide, high, SHEET, SHEET);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
