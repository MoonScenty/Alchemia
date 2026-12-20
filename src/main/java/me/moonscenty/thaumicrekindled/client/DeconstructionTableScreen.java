package me.moonscenty.thaumicrekindled.client;

import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.entity.DeconstructionTableBlockEntity;
import me.moonscenty.thaumicrekindled.menu.DeconstructionTableMenu;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

// original GuiDeconstructionTable
public class DeconstructionTableScreen extends AbstractContainerScreen<DeconstructionTableMenu> {
    private static final ResourceLocation PANEL = ThaumicRekindled.id("textures/gui/deconstruction_table.png");
    private static final int SHEET = 256;
    private static final int BAR_X = 93;
    private static final int BAR_Y = 15;
    private static final int BAR_W = 9;
    private static final int BAR_H = 46;
    private static final int BAR_FROM_X = 176;
    private static final int ASPECT_X = 64;
    private static final int ASPECT_Y = 48;
    private static final int ICON = 16;

    public DeconstructionTableScreen(DeconstructionTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private Holder<Aspect> aspect() {
        DeconstructionTableBlockEntity table = minecraft == null || minecraft.level == null ? null
                : menu.table(minecraft.level);
        return table == null ? null : table.aspect();
    }

    private boolean overAspect(double mouseX, double mouseY) {
        double x = mouseX - (leftPos + ASPECT_X);
        double y = mouseY - (topPos + ASPECT_Y);
        return x >= 0 && y >= 0 && x < ICON && y < ICON;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PANEL, leftPos, topPos, 0, 0, imageWidth, imageHeight, SHEET, SHEET);
        int time = menu.breakTime();
        if (time > 0) {
            int filled = time * BAR_H / DeconstructionTableBlockEntity.BREAK_TIME;
            graphics.blit(PANEL, leftPos + BAR_X, topPos + BAR_Y + BAR_H - filled, BAR_FROM_X, BAR_H - filled, BAR_W,
                    filled, SHEET, SHEET);
        }
        Holder<Aspect> aspect = aspect();
        if (aspect != null) {
            int colour = aspect.value().color();
            graphics.setColor(((colour >> 16) & 0xFF) / 255F, ((colour >> 8) & 0xFF) / 255F, (colour & 0xFF) / 255F,
                    1F);
            graphics.blit(aspect.value().icon(), leftPos + ASPECT_X, topPos + ASPECT_Y, 0, 0, ICON, ICON, ICON, ICON);
            graphics.setColor(1F, 1F, 1F, 1F);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        super.render(graphics, mouseX, mouseY, partial);
        Holder<Aspect> aspect = aspect();
        if (aspect != null && overAspect(mouseX, mouseY)) {
            graphics.renderComponentTooltip(font,
                    CustomTooltip.tinted(List.of(aspect.value().displayName(), aspect.value().description())),
                    mouseX, mouseY);
        } else {
            renderTooltip(graphics, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (overAspect(mouseX, mouseY) && aspect() != null && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, DeconstructionTableMenu.TAKE_BUTTON);
            minecraft.player.playSound(ModSounds.HH_OFF.get(), 0.2F, 1.0F + minecraft.player.getRandom().nextFloat() * 0.1F);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
