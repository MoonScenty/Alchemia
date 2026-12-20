package me.moonscenty.thaumicrekindled.client;

import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.network.ChooseFocus;
import me.moonscenty.thaumicrekindled.wand.Foci;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class FocusWheelScreen extends Screen {
    private static final ResourceLocation RING = ThaumicRekindled.id("textures/gui/focus_wheel.png");
    private static final ResourceLocation RING_BACK = ThaumicRekindled.id("textures/gui/focus_wheel_back.png");

    private static final float ROOM = 16.0F;
    private static final float ROOM_EACH = 2.5F;
    private static final float RING_SHADE = 0.5F;
    private static final float OUTER = 2.75F;
    private static final float INNER = 2.55F;

    private static final int HALF = 8;
    private static final int OVER = 10;
    private static final float GROWS = 1.3F;
    // original REHWandHandler: one step a frame, no faster than one each 5 ms
    private static final long STEP_MS = 5L;
    private static final float OPENS_BY = 0.05F;
    private static final float GROWS_BY = 0.025F;
    private static final int TIP_X = -4;
    private static final int TIP_Y = 20;

    private final List<ItemStack> carried;
    private final ItemStack fitted;
    private final int key;
    private final float[] grown;

    private float open;
    private long nextStep;
    private int under = -1;
    private boolean closing;

    public FocusWheelScreen(List<ItemStack> carried, ItemStack fitted, int key) {
        super(CommonComponents.EMPTY);
        java.util.Map<String, ItemStack> once = new java.util.LinkedHashMap<>();
        carried.forEach(stack -> once.putIfAbsent(Foci.name(stack), stack));
        this.carried = List.copyOf(once.values());
        this.fitted = fitted;
        this.key = key;
        this.grown = new float[this.carried.size()];
        java.util.Arrays.fill(grown, 1.0F);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (minecraft == null || minecraft.player == null
                || !(minecraft.player.getMainHandItem().getItem() instanceof WandItem)) {
            onClose();
            return;
        }
        // a key release (e.g. a mouse button) may never reach a screen, so poll it too
        if (!WandKeys.CHANGE_FOCUS.isDown()) {
            shut(true);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        step();
        if (closing && open <= 0.0F) {
            onClose();
            return;
        }
        int middleX = width / 2;
        int middleY = height / 2;
        float room = ROOM + carried.size() * ROOM_EACH;
        float age = minecraft == null || minecraft.player == null ? 0.0F
                : minecraft.player.tickCount % 720 / 2.0F + partial;

        rings(graphics, middleX, middleY, room * open, age);
        ItemStack tip = null;
        if (!fitted.isEmpty()) {
            graphics.renderItem(fitted, middleX - HALF, middleY - HALF);
            if (Math.abs(mouseX - middleX) <= OVER && Math.abs(mouseY - middleY) <= OVER) {
                tip = fitted;
            }
        }

        if (!closing) {
            under = -1;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(middleX, middleY, 0.0F);
        graphics.pose().scale(open, open, 1.0F);
        for (int which = 0; which < carried.size(); which++) {
            // original: the foci swing a quarter turn into place as the wheel opens
            float round = -90.0F * open + 360.0F * which / carried.size();
            float x = Mth.cos(round * Mth.DEG_TO_RAD) * room;
            float y = Mth.sin(round * Mth.DEG_TO_RAD) * room;
            graphics.pose().pushPose();
            graphics.pose().translate(x, y, 100.0F);
            graphics.pose().scale(grown[which], grown[which], 1.0F);
            graphics.pose().translate(-HALF, -HALF, 0.0F);
            graphics.renderItem(carried.get(which), 0, 0);
            graphics.pose().popPose();
            if (!closing && Math.abs(mouseX - middleX - (int) x) <= OVER
                    && Math.abs(mouseY - middleY - (int) y) <= OVER) {
                under = which;
            }
        }
        graphics.pose().popPose();
        if (!closing && under >= 0) {
            tip = carried.get(under);
        }

        if (tip != null && minecraft != null) {
            List<Component> lines = new java.util.ArrayList<>(getTooltipFromItem(minecraft, tip));
            lines.set(0, lines.get(0).copy().withStyle(ChatFormatting.AQUA));
            // original: the tip sits in the top left corner, not by the mouse
            graphics.renderComponentTooltip(font, lines, TIP_X, TIP_Y);
        }
    }

    private void step() {
        long now = net.minecraft.Util.getMillis();
        if (now <= nextStep) {
            return;
        }
        nextStep = now + STEP_MS;
        open = closing ? Math.max(0.0F, open - OPENS_BY) : Math.min(1.0F, open + OPENS_BY);
        for (int which = 0; which < grown.length; which++) {
            grown[which] = which == under ? Math.min(GROWS, grown[which] + GROWS_BY)
                    : Math.max(1.0F, grown[which] - GROWS_BY);
        }
    }

    private void rings(GuiGraphics graphics, int middleX, int middleY, float room, float age) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(RING_SHADE, RING_SHADE, RING_SHADE, RING_SHADE);
        ring(graphics, RING, middleX, middleY, room * OUTER, age);
        ring(graphics, RING_BACK, middleX, middleY, room * INNER, -age);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void ring(GuiGraphics graphics, ResourceLocation sheet, int middleX, int middleY, float size,
            float turn) {
        graphics.pose().pushPose();
        graphics.pose().translate(middleX, middleY, 0.0F);
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(turn));
        graphics.pose().translate(-size / 2.0F, -size / 2.0F, 0.0F);
        graphics.blit(sheet, 0, 0, 0.0F, 0.0F, (int) size, (int) size, (int) size, (int) size);
        graphics.pose().popPose();
    }

    @Override
    public boolean keyReleased(int pressed, int scancode, int modifiers) {
        if (pressed == key) {
            shut(true);
            return true;
        }
        return super.keyReleased(pressed, scancode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!closing && under >= 0 && button == 0) {
            shut(true);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // original: the focus under the mouse is fitted, then the wheel shrinks away
    private void shut(boolean choose) {
        if (closing) {
            return;
        }
        closing = true;
        WandKeys.lock();
        if (choose && under >= 0) {
            PacketDistributor.sendToServer(new ChooseFocus(Foci.name(carried.get(under))));
        }
    }

    @Override
    public void onClose() {
        if (minecraft != null) {
            minecraft.setScreen(null);
        }
    }
}
