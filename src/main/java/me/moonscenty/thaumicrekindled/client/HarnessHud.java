package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

// original ClientTickEventsFML.renderHoverHUD: the jar's energy as a gauge on the left, the harness above it
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class HarnessHud {
    private static final ResourceLocation SHEET = ThaumicRekindled.id("textures/misc/legacy_particles.png");

    private HarnessHud() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || minecraft.options.hideGui || minecraft.screen != null) {
            return;
        }
        ItemStack harness = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(harness.getItem() instanceof ThaumostaticHarnessItem)) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int middle = graphics.guiHeight() / 2;
        int level = Math.round(ThaumostaticHarnessItem.fuel(harness) / 64.0F * 48.0F);
        RenderSystem.enableBlend();
        graphics.setColor(0.0F, 1.0F, 0.75F, 1.0F);
        graphics.blit(SHEET, 6, middle + 24 - level, 224, 48 - level, 8, level, 256, 256);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(SHEET, 5, middle - 28, 240, 0, 10, 56, 256, 256);
        if (ThaumostaticHarnessItem.hovering(harness)) {
            graphics.setColor(1.0F, 1.0F, 1.0F, 0.66F);
            graphics.blit(SHEET, 2, middle - 43, 16 * ((int) (Util.getMillis() % 700L) / 50), 32, 16, 16, 256, 256);
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        RenderSystem.disableBlend();
        graphics.renderFakeItem(harness, 2, middle - 43);
    }
}
