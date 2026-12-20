package me.moonscenty.thaumicrekindled.client;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.entity.FocalManipulatorBlockEntity;
import me.moonscenty.thaumicrekindled.menu.FocalManipulatorMenu;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrade;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrades;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class FocalManipulatorScreen extends AbstractContainerScreen<FocalManipulatorMenu> {
    private static final ResourceLocation PANEL = ThaumicRekindled.id("textures/gui/focal_manipulator.png");
    private static final int SHEET = 256;
    private static final int PANEL_W = 192;
    private static final int PANEL_H = 233;

    private static final int ICON = 16;
    private static final int PICKED_U = 200;
    private static final int PICKED_V = 0;
    private static final int READY_U = 200;
    private static final int READY_V = 16;

    private static final int WORKED_X = 56;
    private static final int WORKED_Y = 32;
    private static final int OFFERED_X = 48;
    private static final int OFFERED_Y = 104;

    private static final int BAR_X = 48;
    private static final int BAR_Y = 88;
    private static final int BAR_W = 96;
    private static final int BAR_H = 8;
    private static final int BAR_EMPTY_U = 8;
    private static final int BAR_FULL_U = 112;
    private static final int BAR_V = 240;

    private static final int LEVELS_X = 125;
    private static final int LEVELS_Y = 64;
    private static final int READY_X = 108;
    private static final int READY_Y = 59;
    private static final int LIST_X = 49;
    private static final int LIST_Y = 68;
    private static final float HALF = 0.5F;
    private static final int LINE = 10;
    private static final int AMOUNT_X = 48;

    private static final ResourceLocation SPARKS = ThaumicRekindled.id("textures/misc/legacy_particles.png");
    private static final DecimalFormat VIS = new DecimalFormat("#######.#");
    private static final RandomSource RANDOM = RandomSource.create();

    private FocusUpgrade picked;
    private final List<Sparkle> sparkles = new ArrayList<>();
    private long nextSparkle;

    public FocalManipulatorScreen(FocalManipulatorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = PANEL_W;
        imageHeight = PANEL_H;
    }

    private FocalManipulatorBlockEntity bench() {
        return menu.bench();
    }

    private ItemStack focus() {
        return menu.getSlot(0).getItem();
    }

    private List<FocusUpgrade> offered() {
        return FocusUpgrades.offers(focus(), FocusUpgrades.nextRank(focus()), minecraft.player);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partial, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PANEL, leftPos, topPos, 0, 0, PANEL_W, PANEL_H, SHEET, SHEET);

        FocalManipulatorBlockEntity bench = bench();
        if (bench == null) {
            return;
        }
        if (!offered().contains(picked)) {
            picked = null;
        }

        worked(graphics);
        offers(graphics);
        bill(graphics, bench);
        sparkle(bench);
    }

    private void worked(GuiGraphics graphics) {
        List<FocusUpgrade> fitted = FocusUpgrades.on(focus());
        for (int rank = 0; rank < fitted.size(); rank++) {
            graphics.blit(fitted.get(rank).icon(), leftPos + WORKED_X + rank * ICON, topPos + WORKED_Y,
                    0, 0, ICON, ICON, ICON, ICON);
        }
    }

    private void offers(GuiGraphics graphics) {
        List<FocusUpgrade> offered = offered();
        for (int which = 0; which < offered.size(); which++) {
            int x = leftPos + OFFERED_X + which * ICON;
            if (offered.get(which) == picked) {
                graphics.blit(PANEL, x, topPos + OFFERED_Y, PICKED_U, PICKED_V, ICON, ICON, SHEET, SHEET);
            }
            graphics.blit(offered.get(which).icon(), x, topPos + OFFERED_Y, 0, 0, ICON, ICON, ICON, ICON);
        }
    }

    private void bill(GuiGraphics graphics, FocalManipulatorBlockEntity bench) {
        boolean busy = bench.bill() > 0;
        int rank = busy ? bench.rank() : FocusUpgrades.nextRank(focus());
        FocusUpgrade shown = busy ? bench.working() : picked;
        if (rank < 1 || shown == null) {
            return;
        }
        int levels = FocusUpgrades.levels(rank);
        boolean affordable = minecraft != null && minecraft.player != null
                && (minecraft.player.experienceLevel >= levels || minecraft.player.getAbilities().instabuild);
        // original: the empty bar is the start button, shown only when it can be pressed
        if (!busy && affordable) {
            graphics.blit(PANEL, leftPos + BAR_X, topPos + BAR_Y, BAR_EMPTY_U, BAR_V, BAR_W, BAR_H, SHEET, SHEET);
        }
        graphics.blit(PANEL, leftPos + READY_X, topPos + READY_Y, READY_U, READY_V, ICON, ICON, SHEET, SHEET);
        if (busy) {
            int along = 0;
            AspectList owing = bench.owed();
            for (Holder<Aspect> aspect : owing.sortedByName()) {
                int width = (int) ((float) owing.get(aspect) / bench.bill() * BAR_W);
                int colour = aspect.value().color();
                RenderSystem.setShaderColor((colour >> 16 & 255) / 255.0F, (colour >> 8 & 255) / 255.0F,
                        (colour & 255) / 255.0F, 0.9F);
                graphics.blit(PANEL, leftPos + BAR_X + along, topPos + BAR_Y, BAR_FULL_U + along, BAR_V,
                        width, BAR_H, SHEET, SHEET);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                along += width;
                if (RANDOM.nextInt(66) == 0) {
                    float x = BAR_X + along;
                    float y = 92.0F;
                    sparkles.add(new Sparkle(x, y, (46 + rank * 16 - x) / 9.0F, (38.0F - y) / 9.0F,
                            (colour >> 16 & 255) / 255.0F, (colour >> 8 & 255) / 255.0F, (colour & 255) / 255.0F));
                }
            }
        }

        graphics.drawString(font, String.valueOf(levels), leftPos + LEVELS_X, topPos + LEVELS_Y,
                affordable ? 0x99FF8D : 0xF66D78);

        AspectList listed = busy ? bench.owed() : FocusUpgrades.price(shown, rank);
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos + LIST_X, topPos + LIST_Y - listed.size() * 2.5F, 0.0F);
        graphics.pose().scale(HALF, HALF, 1.0F);
        int line = 0;
        for (Holder<Aspect> aspect : listed.sortedByName()) {
            int y = line * LINE;
            graphics.drawString(font, aspect.value().displayName(), 0, y, aspect.value().color());
            graphics.drawString(font, VIS.format(listed.get(aspect) / 100.0F), AMOUNT_X, y,
                    aspect.value().color());
            line++;
        }
        graphics.pose().popPose();
    }

    // original sparkles: idle ones over the next rank's place, and ones flying off the bar while it works
    private void sparkle(FocalManipulatorBlockEntity bench) {
        long now = System.currentTimeMillis();
        int rank = bench.bill() > 0 ? bench.rank() : FocusUpgrades.nextRank(focus());
        if (focus().isEmpty() || rank < 1) {
            return;
        }
        if (nextSparkle < now) {
            nextSparkle = now + (bench.bill() > 0 ? 10 : 500) + RANDOM.nextInt(200);
            sparkles.add(new Sparkle(42 + rank * 16 + RANDOM.nextInt(12), 34 + RANDOM.nextInt(12), 0.0F, 0.0F,
                    0.5F + RANDOM.nextFloat() * 0.4F, 1.0F - RANDOM.nextFloat() * 0.4F,
                    1.0F - RANDOM.nextFloat() * 0.4F));
        }
    }

    private void drawSparkles(GuiGraphics graphics) {
        long now = System.currentTimeMillis();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        for (Iterator<Sparkle> it = sparkles.iterator(); it.hasNext();) {
            Sparkle spark = it.next();
            RenderSystem.setShaderColor(spark.r, spark.g, spark.b, 0.9F);
            graphics.pose().pushPose();
            graphics.pose().translate(spark.x, spark.y, 200.0F);
            graphics.blit(SPARKS, -4, -4, 8, 8, spark.frame * 16.0F, 112.0F, 16, 16, SHEET, SHEET);
            graphics.pose().popPose();
            if (spark.nextFrame < now) {
                spark.frame++;
                spark.nextFrame = now + 50L;
                spark.x += spark.mx;
                spark.y += spark.my;
            }
            if (spark.frame == 9) {
                it.remove();
            }
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
    }

    private static final class Sparkle {
        float x;
        float y;
        final float mx;
        final float my;
        final float r;
        final float g;
        final float b;
        long nextFrame = System.currentTimeMillis() + 50L;
        int frame;

        Sparkle(float x, float y, float mx, float my, float r, float g, float b) {
            this.x = x;
            this.y = y;
            this.mx = mx;
            this.my = my;
            this.r = r;
            this.g = g;
            this.b = b;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        FocalManipulatorBlockEntity bench = bench();
        if (bench != null && bench.bill() <= 0) {
            List<FocusUpgrade> offered = offered();
            for (int which = 0; which < offered.size(); which++) {
                if (over(mouseX, mouseY, OFFERED_X + which * ICON, OFFERED_Y, ICON, ICON)) {
                    picked = offered.get(which) == picked ? null : offered.get(which);
                    clack();
                    return true;
                }
            }
            if (picked != null && over(mouseX, mouseY, BAR_X, BAR_Y, BAR_W, BAR_H)) {
                begin();
                clack();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void clack() {
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.CAMERA_CLACK.get(), 1.0F, 0.4F));
        }
    }

    private void begin() {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, picked.ordinal());
        }
    }

    private boolean over(double mouseX, double mouseY, int x, int y, int width, int height) {
        double inX = mouseX - (leftPos + x);
        double inY = mouseY - (topPos + y);
        return inX >= 0 && inY >= 0 && inX < width && inY < height;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        super.render(graphics, mouseX, mouseY, partial);
        renderTooltip(graphics, mouseX, mouseY);
        hint(graphics, mouseX, mouseY);

        List<FocusUpgrade> offered = offered();
        for (int which = 0; which < offered.size(); which++) {
            if (over(mouseX, mouseY, OFFERED_X + which * ICON, OFFERED_Y, ICON, ICON)) {
                explain(graphics, offered.get(which), mouseX, mouseY);
                return;
            }
        }
        List<FocusUpgrade> fitted = FocusUpgrades.on(focus());
        for (int rank = 0; rank < fitted.size(); rank++) {
            if (over(mouseX, mouseY, WORKED_X + rank * ICON, WORKED_Y, ICON, ICON)) {
                explain(graphics, fitted.get(rank), mouseX, mouseY);
                return;
            }
        }
    }

    // original's hints for the parts of the bench once an upgrade is picked
    private void hint(GuiGraphics graphics, int mouseX, int mouseY) {
        FocalManipulatorBlockEntity bench = bench();
        if (picked == null || bench == null) {
            return;
        }
        String key = null;
        if (over(mouseX, mouseY, 48, 48, 36, 36)) {
            key = "gui.thaumicrekindled.manipulator.vis_cost";
        } else if (over(mouseX, mouseY, 108, 58, 36, 16)) {
            key = "gui.thaumicrekindled.manipulator.experience_cost";
        } else if (bench.bill() <= 0 && minecraft != null && minecraft.player != null
                && (minecraft.player.experienceLevel >= FocusUpgrades.levels(FocusUpgrades.nextRank(focus()))
                        || minecraft.player.getAbilities().instabuild)
                && over(mouseX, mouseY, BAR_X, BAR_Y, BAR_W, BAR_H)) {
            key = "gui.thaumicrekindled.manipulator.start";
        }
        if (key != null) {
            graphics.renderTooltip(font, Component.translatable(key), mouseX, mouseY);
        }
    }

    // original drawHoveringTextFixed: pinned right of the bench, wrapped to the room left on screen
    private void explain(GuiGraphics graphics, FocusUpgrade upgrade, int mouseX, int mouseY) {
        int room = Math.max(1, width - (leftPos + imageWidth - 16));
        List<net.minecraft.util.FormattedCharSequence> lines = new java.util.ArrayList<>();
        lines.addAll(font.split(Component.translatable(upgrade.translationKey())
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.UNDERLINE), room));
        lines.addAll(font.split(Component.translatable(upgrade.translationKey() + ".note"), room));
        graphics.renderTooltip(font, lines, leftPos + imageWidth - 36, topPos + 24);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        drawSparkles(graphics);
    }
}
