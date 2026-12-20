package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.systems.RenderSystem;
import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

// original ClientTickEventsFML.renderRunicArmorBar: shield icons over the hearts, a pulsing glow on each
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class RunicShieldBar {
    private static final ResourceLocation SHEET = ThaumicRekindled.id("textures/misc/legacy_particles.png");
    private static int charge;
    private static int most;

    private RunicShieldBar() {
    }

    public static void set(int charge, int most) {
        RunicShieldBar.charge = charge;
        RunicShieldBar.most = most;
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.options.hideGui || player.isCreative() || player.isSpectator()
                || charge <= 0 || most <= 0) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int left = graphics.guiWidth() / 2 - 91;
        int top = graphics.guiHeight() - 39;
        float fill = (float) charge / most;
        RenderSystem.enableBlend();
        for (int a = 0; a < fill * 10.0F; a++) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.blit(SHEET, left + a * 8, top, 160, 16, 9, 9, 256, 256);
            graphics.pose().pushPose();
            graphics.pose().translate(left, top, 0.0F);
            graphics.pose().scale(0.5F, 0.5F, 1.0F);
            graphics.setColor(1.0F, 0.75F, 0.24F, Mth.sin(player.tickCount / 4.0F + a) * 0.4F + 0.6F);
            graphics.blit(SHEET, a * 16, 0, a * 16, 96, 16, 16, 256, 256);
            graphics.pose().popPose();
        }
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}
