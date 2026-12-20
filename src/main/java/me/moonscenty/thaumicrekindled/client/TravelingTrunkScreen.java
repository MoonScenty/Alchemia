package me.moonscenty.thaumicrekindled.client;

import java.util.UUID;

import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.menu.TravelingTrunkMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;

public class TravelingTrunkScreen extends AbstractContainerScreen<TravelingTrunkMenu> {
    private static final ResourceLocation PANEL = ThaumicRekindled.id("textures/gui/traveling_trunk.png");
    private static final int SHEET = 256;
    private static final int PANEL_W = 176;
    private static final int PANEL_H = 200;
    private static final int STAY_X = 112;
    private static final int STAY_SIZE = 10;
    private static final int HEALTH_W = 39;
    private static final int NAME_COLOUR = 0xC0A0F0;

    public TravelingTrunkScreen(TravelingTrunkMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = PANEL_W;
        imageHeight = PANEL_H;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        TravelingTrunk trunk = menu.trunk();
        if ((trunk == null || !trunk.isAlive()) && minecraft != null && minecraft.player != null) {
            minecraft.player.closeContainer();
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        TravelingTrunk trunk = menu.trunk();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PANEL, leftPos, topPos, 0, 0, PANEL_W, PANEL_H, SHEET, SHEET);
        if (trunk != null) {
            int health = Math.round(trunk.getHealth() / trunk.getMaxHealth() * HEALTH_W);
            graphics.blit(PANEL, leftPos + 134, topPos + 2, 176, 16, health, 6, SHEET, SHEET);
            if (trunk.upgrade() == GolemParts.EARTH) {
                graphics.blit(PANEL, leftPos, topPos + 80, 0, 206, PANEL_W, 27, SHEET, SHEET);
            }
            if (trunk.stays()) {
                graphics.blit(PANEL, leftPos + STAY_X, topPos, 176, 0, STAY_SIZE, STAY_SIZE, SHEET, SHEET);
            }
        }
        RenderSystem.disableBlend();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        TravelingTrunk trunk = menu.trunk();
        UUID owner = trunk == null ? null : trunk.getOwnerUUID();
        PlayerInfo info = owner == null || minecraft == null || minecraft.getConnection() == null ? null
                : minecraft.getConnection().getPlayerInfo(owner);
        String name = info == null ? "?" : info.getProfile().getName();
        graphics.pose().pushPose();
        graphics.pose().scale(0.5F, 0.5F, 0.5F);
        graphics.drawString(font, Component.translatable("gui.thaumicrekindled.traveling_trunk", name), 8, 4, NAME_COLOUR,
                false);
        graphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        TravelingTrunk trunk = menu.trunk();
        double dx = mouseX - (leftPos + STAY_X);
        double dy = mouseY - topPos;
        if (trunk != null && dx >= 0 && dy >= 0 && dx < STAY_SIZE && dy <= STAY_SIZE && minecraft != null
                && minecraft.gameMode != null && minecraft.player != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(),
                    0.6F + (trunk.stays() ? 0.0F : 0.2F), 0.3F));
            minecraft.player.displayClientMessage(Component.translatable(trunk.stays()
                    ? "message.thaumicrekindled.traveling_trunk.move" : "message.thaumicrekindled.traveling_trunk.stay"), false);
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, TravelingTrunkMenu.STAY);
            return true;
        }
        return handled;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
