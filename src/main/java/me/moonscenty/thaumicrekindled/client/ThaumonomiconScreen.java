package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.joml.Matrix4f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.network.RequestNote;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.ResearchCategory;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import me.moonscenty.thaumicrekindled.research.ResearchPurchase;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

// original GuiResearchBrowser
public class ThaumonomiconScreen extends Screen {
    private static final ResourceLocation SHEET = ThaumicRekindled.id("textures/gui/research_browser.png");
    private static final ResourceLocation NODES = AuraNodeRenderer.NODES;
    private static final ResourceLocation SPARKLE = ThaumicRekindled.id("textures/misc/legacy_particles.png");
    private static final ResourceLocation UNKNOWN = ThaumicRekindled.id("textures/aspect/unknown.png");
    private static final Style GALACTIC = Style.EMPTY.withFont(ResourceLocation.withDefaultNamespace("alt"));
    private static final int SHEET_SIZE = 256;

    private static final int PANE_W = 256;
    private static final int PANE_H = 230;
    private static final int MAP_X = 16;
    private static final int MAP_Y = 17;
    private static final int MAP_W = 224;
    private static final int MAP_H = 196;
    private static final int DRAG_X = 8;
    private static final int GRID = 24;
    private static final int ICON = 16;
    private static final int PLATE = 26;
    private static final int PLATE_ROW = 230;
    private static final int TAB = 24;
    private static final int TABS_A_SIDE = 9;
    private static final int TAB_ROW = 232;

    private static final int BOX = 0xC0000000;
    private static final int SUBTITLE = 0xFF9090FF;
    private static final int MISSING = 0xFF705050;
    private static final int HAS_NOTE = 0xFFFFA500;
    private static final int CAN = 0xFF87CEEB;
    private static final int CANNOT = 0xFFDC143C;

    // the browser remembers where it was left, as the original's statics did
    private static int lastX = -5;
    private static int lastY = -6;
    private static ResourceKey<ResearchCategory> openCategory;
    // original highlightedItem: research and tabs learned since the book was last put away
    private static final Set<ResourceLocation> HIGHLIGHTED = new HashSet<>();

    private final List<ResourceKey<ResearchCategory>> categories = new ArrayList<>();
    private int mapTop;
    private int mapLeft;
    private int mapBottom;
    private int mapRight;
    private double prevX;
    private double prevY;
    private double mapX;
    private double mapY;
    private double goalX;
    private double goalY;
    private boolean dragging;
    private boolean hasScribeStuff;

    private ResearchEntry hovered;
    private ResourceLocation hoveredId;
    private long popupUntil;
    private Component popup = Component.empty();

    public ThaumonomiconScreen() {
        super(Component.translatable("item.thaumicrekindled.thaumonomicon"));
        prevX = mapX = goalX = lastX * GRID - 141 / 2 - 12;
        prevY = mapY = goalY = lastY * GRID - 141 / 2;
    }

    // original GuiResearchPopup: the book next opens where the new research sits
    public static void lookAt(int column, int row) {
        lastX = column;
        lastY = row;
    }

    public static void highlight(ResourceLocation research, ResourceLocation category) {
        HIGHLIGHTED.add(research);
        HIGHLIGHTED.add(category);
    }

    @Override
    protected void init() {
        categories.clear();
        PlayerKnowledge knowledge = PlayerKnowledge.of(minecraft.player);
        categoryRegistry().entrySet().stream()
                .filter(entry -> entry.getValue().isOpenTo(knowledge))
                .sorted(Comparator.comparingInt(entry -> entry.getValue().sortOrder()))
                .forEach(entry -> categories.add(entry.getKey()));
        if ((openCategory == null || !categories.contains(openCategory)) && !categories.isEmpty()) {
            openCategory = categories.getFirst();
        }
        updateResearch();
    }

    private void updateResearch() {
        hasScribeStuff = canScribe();
        int minColumn = 0;
        int maxColumn = 0;
        int minRow = 0;
        int maxRow = 0;
        for (ResearchEntry research : entries()) {
            if (research.category().equals(openCategory) && research.present()) {
                minColumn = Math.min(minColumn, research.column());
                maxColumn = Math.max(maxColumn, research.column());
                minRow = Math.min(minRow, research.row());
                maxRow = Math.max(maxRow, research.row());
            }
        }
        mapTop = minColumn * GRID - 85;
        mapLeft = minRow * GRID - 112;
        mapBottom = maxColumn * GRID - 112;
        mapRight = maxRow * GRID - 61;
    }

    private Registry<ResearchCategory> categoryRegistry() {
        return minecraft.level.registryAccess().registryOrThrow(ModResearch.CATEGORY_KEY);
    }

    private Registry<ResearchEntry> entries() {
        return minecraft.level.registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
    }

    private int paneLeft() {
        return (width - PANE_W) / 2;
    }

    private int paneTop() {
        return (height - PANE_H) / 2;
    }

    @Override
    public void tick() {
        prevX = mapX;
        prevY = mapY;
        double dx = goalX - mapX;
        double dy = goalY - mapY;
        if (dx * dx + dy * dy < 4.0) {
            mapX += dx;
            mapY += dy;
        } else {
            mapX += dx * 0.85;
            mapY += dy * 0.85;
        }
    }

    @Override
    public void removed() {
        lastX = (int) ((mapX + 141 / 2 + 12.0) / GRID);
        lastY = (int) ((mapY + 141 / 2) / GRID);
        super.removed();
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE || minecraft.options.keyInventory.matches(key, scan)) {
            HIGHLIGHTED.clear();
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        drawBrowser(graphics, mouseX, mouseY, partialTick);
        if (popupUntil > Util.getMillis()) {
            int x = paneLeft() + 128;
            int y = paneTop() + 128;
            int half = font.wordWrapHeight(popup, 150) / 2;
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 500);
            graphics.fill(x - 78, y - half - 3, x + 78, y + half + 3, BOX);
            graphics.drawWordWrap(font, popup, x - 75, y - half, 150, SUBTITLE);
            graphics.pose().popPose();
        }
        int count = 0;
        boolean swop = false;
        for (ResourceKey<ResearchCategory> key : categories) {
            if (count == TABS_A_SIDE) {
                count = 0;
                swop = true;
            }
            int x = mouseX - (paneLeft() - TAB + (swop ? 280 : 0));
            int y = mouseY - (paneTop() + count * TAB);
            if (x >= 0 && x < TAB && y >= 0 && y < TAB) {
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 500);
                graphics.drawString(font, ResearchCategory.displayName(key), mouseX, mouseY - 8, 0xFFFFFFFF, true);
                graphics.pose().popPose();
            }
            count++;
        }
    }

    private void drawBrowser(GuiGraphics graphics, int mouseX, int mouseY, float partial) {
        int viewX = Mth.clamp(Mth.floor(prevX + (mapX - prevX) * partial), mapTop, mapBottom - 1);
        int viewY = Mth.clamp(Mth.floor(prevY + (mapY - prevY) * partial), mapLeft, mapRight - 1);
        int paneLeft = paneLeft();
        int paneTop = paneTop();
        int left = paneLeft + MAP_X;
        int top = paneTop + MAP_Y;
        PlayerKnowledge knowledge = PlayerKnowledge.of(minecraft.player);
        float ticks = minecraft.player.tickCount + partial;
        long sparkle = Util.getNanos() / 50000000L;

        graphics.enableScissor(left, top, left + MAP_W, top + MAP_H);
        ResearchCategory open = openCategory == null ? null : categoryRegistry().get(openCategory);
        if (open != null) {
            int u = (int) ((float) (viewX - mapTop) / Math.abs(mapTop - mapBottom) * 288.0F) / 2;
            int v = (int) ((float) (viewY - mapLeft) / Math.abs(mapLeft - mapRight) * 316.0F) / 2;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            // original draws at half scale from left / 2, so it snaps to even pixels
            graphics.blit(open.background(), left / 2 * 2, top / 2 * 2, MAP_W, MAP_H, u, v, MAP_W / 2, MAP_H / 2,
                    SHEET_SIZE, SHEET_SIZE);
        }

        Registry<ResearchEntry> entries = entries();
        for (Map.Entry<ResourceKey<ResearchEntry>, ResearchEntry> entry : entries.entrySet()) {
            ResearchEntry research = entry.getValue();
            if (!research.category().equals(openCategory) || !research.present()) {
                continue;
            }
            ResourceLocation id = entry.getKey().location();
            int x = research.column() * GRID - viewX + 11 + left;
            int y = research.row() * GRID - viewY + 11 + top;
            boolean known = knowledge.hasResearch(id);
            for (ResourceLocation parentId : research.parents()) {
                ResearchEntry parent = entries.get(parentId);
                if (parent == null || !parent.category().equals(openCategory)) {
                    continue;
                }
                int toX = parent.column() * GRID - viewX + 11 + left;
                int toY = parent.row() * GRID - viewY + 11 + top;
                if (known) {
                    drawLine(graphics, x, y, toX, toY, 0.1F, 0.1F, 0.1F, ticks, false);
                } else if (research.leadsTo(knowledge, id)) {
                    if (knowledge.hasResearch(parentId)) {
                        drawLine(graphics, x, y, toX, toY, 0.0F, 1.0F, 0.0F, ticks, true);
                    } else if ((!parent.flags().hidden() && !research.flags().lost()
                            || parent.isFound(knowledge, parentId))
                            && (!parent.flags().concealed() || parent.isAvailableTo(knowledge))) {
                        drawLine(graphics, x, y, toX, toY, 0.0F, 0.0F, 1.0F, ticks, true);
                    }
                }
            }
            for (ResourceLocation siblingId : research.siblings()) {
                ResearchEntry sibling = entries.get(siblingId);
                if (sibling == null || !sibling.category().equals(openCategory) || sibling.parents().contains(id)) {
                    continue;
                }
                int toX = sibling.column() * GRID - viewX + 11 + left;
                int toY = sibling.row() * GRID - viewY + 11 + top;
                if (known) {
                    drawLine(graphics, x, y, toX, toY, 0.1F, 0.1F, 0.2F, ticks, false);
                } else if (research.leadsTo(knowledge, id)) {
                    if (knowledge.hasResearch(siblingId)) {
                        drawLine(graphics, x, y, toX, toY, 0.0F, 1.0F, 0.0F, ticks, true);
                    } else if ((!sibling.flags().hidden() || sibling.isFound(knowledge, siblingId))
                            && (!sibling.flags().concealed() || sibling.isAvailableTo(knowledge))) {
                        drawLine(graphics, x, y, toX, toY, 0.0F, 0.0F, 1.0F, ticks, true);
                    }
                }
            }
        }

        hovered = null;
        hoveredId = null;
        boolean overMap = mouseX >= left && mouseY >= top && mouseX < left + MAP_W && mouseY < top + MAP_H;
        for (Map.Entry<ResourceKey<ResearchEntry>, ResearchEntry> entry : entries.entrySet()) {
            ResearchEntry research = entry.getValue();
            ResourceLocation id = entry.getKey().location();
            int dx = research.column() * GRID - viewX;
            int dy = research.row() * GRID - viewY;
            if (!research.category().equals(openCategory) || dx < -GRID || dy < -GRID || dx > MAP_W || dy > MAP_H
                    || !research.isShownTo(knowledge, id)) {
                continue;
            }
            int x = left + dx;
            int y = top + dy;
            boolean unlockable = research.isAvailableTo(knowledge);
            float bright;
            if (knowledge.hasResearch(id)) {
                bright = 1.0F;
            } else if (unlockable) {
                bright = (float) Math.sin((Util.getMillis() % 600L) / 600.0 * Math.PI * 2.0) * 0.25F + 0.75F;
            } else {
                bright = 0.3F;
            }
            if (research.warp() > 0) {
                drawForbidden(graphics, x + 11, y + 11, minecraft.player.tickCount);
            }
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            graphics.setColor(bright, bright, bright, 1.0F);
            int plate;
            // original: on difficulty -1 every plate is the secondary one
            boolean lesser = research.secondary() || me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(
                    me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.RESEARCH_DIFFICULTY) == -1;
            if (research.flags().round()) {
                plate = 54;
            } else if (research.flags().hidden()) {
                plate = lesser ? 230 : 86;
            } else {
                plate = lesser ? 110 : 0;
            }
            graphics.blit(SHEET, x - 2, y - 2, plate, PLATE_ROW, PLATE, PLATE, SHEET_SIZE, SHEET_SIZE);
            if (research.flags().special()) {
                graphics.blit(SHEET, x - 2, y - 2, 26, PLATE_ROW, PLATE, PLATE, SHEET_SIZE, SHEET_SIZE);
            }
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            if (HIGHLIGHTED.contains(id)) {
                RenderSystem.enableBlend();
                graphics.blit(SPARKLE, x - 5, y - 5, (int) (sparkle % 16L) * 16, 80, 16, 16, SHEET_SIZE, SHEET_SIZE);
            }
            if (research.texture().isPresent()) {
                // original: the plate's pulse carries over to the picture
                float shade = unlockable ? bright : 0.2F;
                RenderSystem.enableBlend();
                graphics.setColor(shade, shade, shade, 1.0F);
                graphics.blit(research.texture().get(), x + 3, y + 3, 0, 0, ICON, ICON, ICON, ICON);
                graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            } else {
                graphics.renderItem(research.iconStack(), x + 3, y + 3);
                if (!unlockable) {
                    // items take no tint, so the original's darkening is laid over them
                    graphics.pose().pushPose();
                    graphics.pose().translate(0, 0, 200);
                    graphics.fill(x + 3, y + 3, x + 3 + ICON, y + 3 + ICON, 0xE6000000);
                    graphics.pose().popPose();
                }
            }
            if (overMap && mouseX >= x && mouseX <= x + 22 && mouseY >= y && mouseY <= y + 22) {
                hovered = research;
                hoveredId = id;
            }
        }
        graphics.disableScissor();

        drawTabs(graphics, paneLeft, paneTop, sparkle);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 250);
        graphics.blit(SHEET, paneLeft, paneTop, 0, 0, PANE_W, PANE_H, SHEET_SIZE, SHEET_SIZE);
        graphics.pose().popPose();

        if (hovered != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 400);
            drawTooltip(graphics, hovered, hoveredId, knowledge, mouseX + 6, mouseY - 4);
            graphics.pose().popPose();
        }
    }

    private void drawTabs(GuiGraphics graphics, int paneLeft, int paneTop, long sparkle) {
        int count = 0;
        boolean swop = false;
        for (ResourceKey<ResearchCategory> key : categories) {
            if (count == TABS_A_SIDE) {
                count = 0;
                swop = true;
            }
            boolean selected = key.equals(openCategory);
            int s0 = swop ? 264 : 0;
            int s1 = selected ? 0 : TAB;
            int s2 = swop ? (selected ? 14 : 6) : (selected ? 0 : 8);
            int y = paneTop + count * TAB;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (swop) {
                mirrored(graphics, paneLeft + s0 - 8, y, 176 + s1, TAB_ROW);
            } else {
                graphics.blit(SHEET, paneLeft - TAB + s0, y, 152 + s1, TAB_ROW, TAB, TAB, SHEET_SIZE, SHEET_SIZE);
            }
            if (HIGHLIGHTED.contains(key.location())) {
                graphics.blit(SPARKLE, paneLeft - 27 + s2 + s0, y - 4, (int) (sparkle % 16L) * 16, 80, 16, 16,
                        SHEET_SIZE, SHEET_SIZE);
            }
            RenderSystem.enableBlend();
            graphics.blit(categoryRegistry().get(key).icon(), paneLeft - 19 + s2 + s0, y + 4, 0, 0, ICON, ICON,
                    ICON, ICON);
            if (!selected) {
                if (swop) {
                    mirrored(graphics, paneLeft + s0 - 8, y, 224, TAB_ROW);
                } else {
                    graphics.blit(SHEET, paneLeft - TAB + s0, y, 200, TAB_ROW, TAB, TAB, SHEET_SIZE, SHEET_SIZE);
                }
            }
            count++;
        }
    }

    // original drawTexturedModalRectReversed: the sheet read right to left, from the given edge
    private static void mirrored(GuiGraphics graphics, int x, int y, int fromRight, int fromY) {
        graphics.pose().pushPose();
        graphics.pose().translate(x + TAB, y, 0);
        graphics.pose().scale(-1.0F, 1.0F, 1.0F);
        graphics.blit(SHEET, 0, 0, fromRight - TAB, fromY, TAB, TAB, SHEET_SIZE, SHEET_SIZE);
        graphics.pose().popPose();
    }

    private void drawTooltip(GuiGraphics graphics, ResearchEntry research, ResourceLocation id,
            PlayerKnowledge knowledge, int x, int y) {
        boolean known = knowledge.hasResearch(id);
        boolean unlockable = research.isAvailableTo(knowledge);
        Component name = ResearchEntry.displayName(id);
        if (!known && !unlockable) {
            name = name.copy().withStyle(GALACTIC);
        }
        if (!unlockable) {
            Component missing = Component.translatable("research.thaumicrekindled.locked");
            int wide = (int) Math.max(font.width(name), font.width(missing) / 1.5F);
            int tall = font.wordWrapHeight(missing, wide * 2);
            graphics.fill(x - 3, y - 3, x + wide + 3, y + tall + 10, BOX);
            half(graphics, x, y + 12, () -> graphics.drawWordWrap(font, missing, 0, 0, wide * 2, MISSING));
        } else {
            boolean secondary = !known && !research.requirements().isEmpty() && research.secondary();
            boolean primary = !secondary && !known;
            Component subtitle = ResearchEntry.description(id);
            int wide = (int) Math.max(font.width(name), font.width(subtitle) / 1.9F);
            int extra = 0;
            if (primary) {
                extra += 9;
                wide = (int) Math.max(wide, font.width(Component.translatable("research.thaumicrekindled.need_scribing")) / 1.9F);
            }
            if (secondary) {
                extra += 29;
                wide = (int) Math.max(wide, font.width(Component.translatable("research.thaumicrekindled.short")) / 1.9F);
            }
            Component forbidden = null;
            if (research.warp() > 0) {
                forbidden = Component.translatable("research.thaumicrekindled.forbidden",
                        Component.translatable("research.thaumicrekindled.forbidden." + Math.min(5, research.warp())));
                extra += 9;
                wide = (int) Math.max(wide, font.width(forbidden) / 1.9F);
            }
            int nameHeight = font.wordWrapHeight(name, Math.max(1, wide)) + 5;
            graphics.fill(x - 3, y - 3, x + wide + 3, y + nameHeight + 6 + extra, BOX);
            half(graphics, x, y + nameHeight - 1, () -> graphics.drawString(font, subtitle, 0, 0, SUBTITLE, true));
            if (forbidden != null) {
                Component warp = forbidden;
                half(graphics, x, y + nameHeight + 8, () -> graphics.drawString(font, warp, 0, 0, 0xFFFFFFFF, true));
                nameHeight += 9;
            }
            int below = y + nameHeight + 8;
            if (primary) {
                Component line;
                int colour;
                if (carriesNote(id)) {
                    line = Component.translatable("research.thaumicrekindled.has_note");
                    colour = HAS_NOTE;
                } else if (hasScribeStuff) {
                    line = Component.translatable("research.thaumicrekindled.take_note");
                    colour = CAN;
                } else {
                    line = Component.translatable("research.thaumicrekindled.need_scribing");
                    colour = CANNOT;
                }
                half(graphics, x, below, () -> graphics.drawString(font, line, 0, 0, colour, true));
            } else if (secondary) {
                boolean enough = true;
                int place = 0;
                for (Holder<Aspect> aspect : research.requirements().sortedByAmount()) {
                    int wanted = research.requirements().get(aspect);
                    if (knowledge.knows(aspect)) {
                        float alpha = 1.0F;
                        if (knowledge.points(aspect) < wanted) {
                            alpha = (float) Math.sin((Util.getMillis() % 600L) / 600.0 * Math.PI * 2.0) * 0.25F
                                    + 0.75F;
                            enough = false;
                        }
                        drawTag(graphics, font, aspect.value(), wanted, x + place * ICON, below, alpha);
                    } else {
                        enough = false;
                        RenderSystem.enableBlend();
                        RenderSystem.defaultBlendFunc();
                        graphics.setColor(0.5F, 0.5F, 0.5F, 0.5F);
                        graphics.blit(UNKNOWN, x + place * ICON, below, 0, 0, ICON, ICON, ICON, ICON);
                        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                    }
                    place++;
                }
                Component line = Component.translatable(enough ? "research.thaumicrekindled.purchase" : "research.thaumicrekindled.short");
                int colour = enough ? CAN : CANNOT;
                half(graphics, x, y + nameHeight + 27, () -> graphics.drawString(font, line, 0, 0, colour, true));
            }
        }
        int colour = unlockable ? (research.flags().special() ? 0xFFFFFF80 : 0xFFFFFFFF)
                : (research.flags().special() ? 0xFF808040 : 0xFF808080);
        graphics.drawString(font, name, x, y, colour, true);
    }

    private static void half(GuiGraphics graphics, int x, int y, Runnable draw) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        draw.run();
        graphics.pose().popPose();
    }

    // original UtilsFX.drawTag: the icon in its colour, the amount small and outlined in a corner
    private static void drawTag(GuiGraphics graphics, Font font, Aspect aspect, int amount, int x, int y,
            float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int colour = aspect.color();
        graphics.setColor(((colour >> 16) & 0xFF) / 255F, ((colour >> 8) & 0xFF) / 255F, (colour & 0xFF) / 255F,
                alpha);
        graphics.blit(aspect.icon(), x, y, 0, 0, ICON, ICON, ICON, ICON);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        String text = String.valueOf(amount);
        int textX = 32 - font.width(text) + x * 2;
        int textY = 32 - font.lineHeight + y * 2;
        graphics.pose().pushPose();
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(font, text, textX - 1, textY, 0xFF000000, false);
        graphics.drawString(font, text, textX + 1, textY, 0xFF000000, false);
        graphics.drawString(font, text, textX, textY - 1, 0xFF000000, false);
        graphics.drawString(font, text, textX, textY + 1, 0xFF000000, false);
        graphics.drawString(font, text, textX, textY, 0xFFFFFFFF, false);
        graphics.pose().popPose();
    }

    // original drawLine: a thick strip that bends towards its far end, and wriggles while still to be learned
    private static void drawLine(GuiGraphics graphics, int x, int y, int x2, int y2, float r, float g, float b,
            float ticks, boolean wiggle) {
        double d3 = x - x2;
        double d4 = y - y2;
        float distance = Mth.sqrt((float) (d3 * d3 + d4 * d4));
        int steps = (int) (distance / 2.0F);
        if (steps <= 0) {
            return;
        }
        float dx = (float) (d3 / steps);
        float dy = (float) (d4 / steps);
        boolean across = Math.abs(d3) > Math.abs(d4);
        if (across) {
            dx *= 2.0F;
        } else {
            dy *= 2.0F;
        }
        float[][] points = new float[steps + 1][6];
        for (int a = 0; a <= steps; a++) {
            float r2 = r;
            float g2 = g;
            float b2 = b;
            float mx = 0.0F;
            float my = 0.0F;
            float alpha = 0.6F;
            if (wiggle) {
                float phase = (float) a / steps;
                mx = Mth.sin((ticks + a) / 7.0F) * 5.0F * (1.0F - phase);
                my = Mth.sin((ticks + a) / 5.0F) * 5.0F * (1.0F - phase);
                r2 = r * (1.0F - phase);
                g2 = g * (1.0F - phase);
                b2 = b * (1.0F - phase);
                alpha *= phase;
            }
            points[a] = new float[] {x - dx * a + mx, y - dy * a + my, r2, g2, b2, alpha};
            if (across) {
                dx *= 1.0F - 1.0F / (steps * 3.0F / 2.0F);
            } else {
                dy *= 1.0F - 1.0F / (steps * 3.0F / 2.0F);
            }
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f matrix = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int a = 0; a < steps; a++) {
            float[] from = points[a];
            float[] to = points[a + 1];
            float ex = to[0] - from[0];
            float ey = to[1] - from[1];
            float length = Mth.sqrt(ex * ex + ey * ey);
            if (length < 1.0E-4F) {
                continue;
            }
            // original glLineWidth(3): three screen pixels, whatever the gui scale
            float half = 1.5F / (float) net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale();
            float nx = -ey / length * half;
            float ny = ex / length * half;
            buffer.addVertex(matrix, from[0] + nx, from[1] + ny, 0).setColor(from[2], from[3], from[4], from[5]);
            buffer.addVertex(matrix, from[0] - nx, from[1] - ny, 0).setColor(from[2], from[3], from[4], from[5]);
            buffer.addVertex(matrix, to[0] - nx, to[1] - ny, 0).setColor(to[2], to[3], to[4], to[5]);
            buffer.addVertex(matrix, to[0] + nx, to[1] + ny, 0).setColor(to[2], to[3], to[4], to[5]);
        }
        var built = buffer.build();
        if (built != null) {
            BufferUploader.drawWithShader(built);
        }
    }

    // original drawForbidden: a dark purple swirl from the node sheet behind forbidden research
    private static void drawForbidden(GuiGraphics graphics, int x, int y, int ticks) {
        int frames = 32;
        int frame = frames - 1 - ticks % frames;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(0x44 / 255F, 0x00 / 255F, 0x55 / 255F, 0.66F);
        graphics.blit(NODES, x - 40, y - 40, 80, 80, frame, 5, 1, 1, frames, frames);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private boolean carriesNote(ResourceLocation id) {
        for (var stack : minecraft.player.getInventory().items) {
            var note = stack.is(me.moonscenty.thaumicrekindled.registry.ModItems.RESEARCH_NOTES.get())
                    ? me.moonscenty.thaumicrekindled.item.ResearchNoteItem.noteOn(stack) : null;
            if (note != null && note.research().equals(id)) {
                return true;
            }
        }
        return false;
    }

    private boolean canScribe() {
        boolean paper = false;
        boolean ink = false;
        for (var stack : minecraft.player.getInventory().items) {
            paper |= stack.is(net.minecraft.world.item.Items.PAPER);
            ink |= stack.is(me.moonscenty.thaumicrekindled.registry.ModItems.SCRIBING_TOOLS.get())
                    && stack.getDamageValue() < stack.getMaxDamage();
        }
        return paper && ink;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        popupUntil = Util.getMillis() - 1L;
        PlayerKnowledge knowledge = PlayerKnowledge.of(minecraft.player);
        if (hovered != null && !knowledge.hasResearch(hoveredId) && hovered.isAvailableTo(knowledge)) {
            updateResearch();
            if (hovered.secondary() && !hovered.requirements().isEmpty()) {
                if (ResearchPurchase.affords(minecraft.player, hovered)) {
                    PacketDistributor.sendToServer(new me.moonscenty.thaumicrekindled.network.BuyResearch(hoveredId));
                }
            } else if (hasScribeStuff && !carriesNote(hoveredId)) {
                PacketDistributor.sendToServer(new RequestNote(hoveredId));
                popupUntil = Util.getMillis() + 3000L;
                popup = Component.translatable("research.thaumicrekindled.popup", ResearchEntry.displayName(hoveredId));
            }
            return true;
        }
        if (hovered != null && knowledge.hasResearch(hoveredId)) {
            minecraft.setScreen(new ResearchPageScreen(this, hoveredId, hovered));
            return true;
        }
        int count = 0;
        boolean swop = false;
        for (ResourceKey<ResearchCategory> key : categories) {
            if (count == TABS_A_SIDE) {
                count = 0;
                swop = true;
            }
            double x = mouseX - (paneLeft() - TAB + (swop ? 280 : 0));
            double y = mouseY - (paneTop() + count * TAB);
            if (x >= 0 && x < TAB && y >= 0 && y < TAB) {
                openCategory = key;
                updateResearch();
                minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance
                        .forUI(me.moonscenty.thaumicrekindled.registry.ModSounds.CAMERA_CLACK.get(), 1.0F, 0.4F));
                return true;
            }
            count++;
        }
        int dragLeft = paneLeft() + DRAG_X;
        int dragTop = paneTop() + MAP_Y;
        dragging = button == 0 && mouseX >= dragLeft && mouseX < dragLeft + MAP_W && mouseY >= dragTop
                && mouseY < dragTop + MAP_H;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging) {
            mapX -= dragX;
            mapY -= dragY;
            goalX = prevX = mapX;
            goalY = prevY = mapY;
            goalX = Mth.clamp(goalX, mapTop, mapBottom - 1);
            goalY = Mth.clamp(goalY, mapLeft, mapRight - 1);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
