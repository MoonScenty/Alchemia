package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.ArcaneBoreBlockEntity;
import me.moonscenty.thaumicrekindled.menu.ArcaneBoreMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class ArcaneBoreScreen extends AbstractContainerScreen<ArcaneBoreMenu> {
    private static final ResourceLocation PANEL = ThaumicRekindled.id("textures/gui/arcane_bore.png");
    private static final int SHEET = 256;

    public ArcaneBoreScreen(ArcaneBoreMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 141;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PANEL, leftPos, topPos, 0, 0, imageWidth, imageHeight, SHEET, SHEET);
        // original: the broken mark is part of the background, so the pick is drawn over it
        ArcaneBoreBlockEntity bore = menu.bore();
        ItemStack pick = bore == null ? ItemStack.EMPTY : bore.getItem(ArcaneBoreBlockEntity.SLOT_PICK);
        if (!pick.isEmpty() && pick.getDamageValue() + 1 >= pick.getMaxDamage()) {
            graphics.blit(PANEL, leftPos + 74, topPos + 18, 184, 0, 16, 16, SHEET, SHEET);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        ArcaneBoreBlockEntity bore = menu.bore();
        if (bore == null) {
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(112, 8, 300);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(font, Component.translatable("gui.thaumicrekindled.arcane_bore.width", bore.width()), 0, 0,
                0xFFFFFF);
        graphics.drawString(font, Component.translatable("gui.thaumicrekindled.arcane_bore.speed", bore.speedBonus()), 0, 10,
                0xFFFFFF);
        graphics.drawString(font, Component.translatable("gui.thaumicrekindled.arcane_bore.other"), 0, 24, 0xFFFFFF);
        int line = 0;
        if (bore.clusters()) {
            graphics.drawString(font, Component.translatable("gui.thaumicrekindled.arcane_bore.clusters"),
                    4, 34 + 9 * line++, 0xC0C0C0);
        }
        if (bore.fortune() > 0) {
            graphics.drawString(font, Component.translatable("gui.thaumicrekindled.arcane_bore.fortune", bore.fortune()),
                    4, 34 + 9 * line++, 0xEEC54A);
        }
        if (bore.silk()) {
            graphics.drawString(font, Component.translatable("gui.thaumicrekindled.arcane_bore.silk"), 4, 34 + 9 * line,
                    0x8080FF);
        }
        graphics.pose().popPose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        super.render(graphics, mouseX, mouseY, partial);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
