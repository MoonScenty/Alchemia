package me.moonscenty.alchemia.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.menu.ResearchTableMenu;
import me.moonscenty.alchemia.network.MixAspects;
import me.moonscenty.alchemia.network.PlaceAspect;
import me.moonscenty.alchemia.player.PlayerKnowledge;
import me.moonscenty.alchemia.registry.ModSounds;
import me.moonscenty.alchemia.research.HexGrid;
import me.moonscenty.alchemia.research.NoteSolving;
import me.moonscenty.alchemia.research.ResearchEntry;
import me.moonscenty.alchemia.research.ResearchNote;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

// original GuiResearchTable
public class ResearchTableScreen extends AbstractContainerScreen<ResearchTableMenu> {
    private static final ResourceLocation PANEL = Alchemia.id("textures/gui/research_table.png");
    private static final ResourceLocation PARCHMENT = Alchemia.id("textures/gui/research_parchment.png");
    private static final ResourceLocation HEX = Alchemia.id("textures/gui/research_hex.png");
    private static final ResourceLocation HEX_LIT = Alchemia.id("textures/gui/research_hex_lit.png");
    private static final ResourceLocation SCRIPT = Alchemia.id("textures/misc/script.png");
    private static final ResourceLocation PARTICLES = Alchemia.id("textures/misc/legacy_particles.png");
    private static final ResourceLocation UNKNOWN = Alchemia.id("textures/aspect/unknown.png");
    private static final ResourceLocation DISC = Alchemia.id("textures/aspect/background.png");

    private static final int SHEET = 256;
    private static final int CENTRE_X = 169;
    private static final int CENTRE_Y = 83;
    private static final double CELL = 9.0;
    private static final int ICON = 16;
    private static final int POOL_X = 10;
    private static final int POOL_Y = 40;
    private static final long MIX_HELD = 200_000_000L;

    private Holder<Aspect> dragged;
    private Holder<Aspect> select1;
    private Holder<Aspect> select2;
    private int page;
    private long mixUntil;

    private record Rune(long born, long gone, int letter) {
    }

    private final Map<HexGrid.Hex, Rune> runes = new HashMap<>();
    private final RandomSource random = RandomSource.create();
    private long nextRune;
    private ResourceLocation written;

    public ResearchTableScreen(ResearchTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 255;
        imageHeight = 255;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        blitPanel(graphics, 0, 0, 0, 0, 255, 167);
        blitPanel(graphics, 40, 167, 0, 166, 184, 88);
        if (page < lastPage()) {
            blitPanel(graphics, 51, 121, 208, 208, 24, 8);
        }
        if (page > 0) {
            blitPanel(graphics, 27, 121, 184, 208, 24, 8);
        }
        if (select1 != null && select2 != null) {
            blitPanel(graphics, 35, 139, 184, 184, 32, 16);
            if (mixUntil < System.nanoTime()) {
                drawOrb(graphics, leftPos + 43, topPos + 139);
            } else {
                blitPanel(graphics, 35, 139, 184, 168, 32, 16);
            }
        }
        if (copyOffered()) {
            blitPanel(graphics, 37, 5, 232, 200, 24, 24);
        }
        drawPool(graphics, leftPos + POOL_X, topPos + POOL_Y);
        drawSheet(graphics, mouseX, mouseY);
    }

    private void blitPanel(GuiGraphics graphics, int x, int y, int u, int v, int w, int h) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PANEL, leftPos + x, topPos + y, u, v, w, h, SHEET, SHEET);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        ResearchNote note = menu.note();
        if (copyOffered() && within(mouseX, mouseY, 37, 5, 24, 24)) {
            drawCopyCost(graphics, note);
        }
        if (dragged != null) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 300);
            drawOrb(graphics, mouseX - 8, mouseY - 8, dragged.value().color());
            graphics.pose().popPose();
        }
        drawAspectText(graphics, mouseX, mouseY);
        ItemStack tools = menu.toolStack();
        if (note != null && (tools.isEmpty() || tools.getDamageValue() >= tools.getMaxDamage())) {
            List<Component> lines = List.of(Component.translatable("gui.alchemia.no_ink.0"),
                    Component.translatable("gui.alchemia.no_ink.1"));
            int wide = Math.max(font.width(lines.get(0)), font.width(lines.get(1))) / 2;
            tooltip(graphics, lines, leftPos + 157 - wide, topPos + 84);
        }
        // original GuiResearchTable: notifications stay readable at the table
        Notifications.render(graphics);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    // original drawCustomTooltip(..., 11): first line aqua, the rest grey
    private void tooltip(GuiGraphics graphics, List<Component> lines, int x, int y) {
        List<Component> coloured = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            coloured.add(lines.get(i).copy().withStyle(i == 0 ? ChatFormatting.AQUA : ChatFormatting.GRAY));
        }
        graphics.renderComponentTooltip(font, coloured, x, y);
    }

    private void drawCopyCost(GuiGraphics graphics, ResearchNote note) {
        ResearchEntry entry = minecraft.level.registryAccess()
                .registryOrThrow(me.moonscenty.alchemia.research.ModResearch.ENTRY_KEY).get(note.research());
        if (entry == null) {
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 300);
        blitPanel(graphics, 100, 21, 184, 224, 48, 16);
        AspectList cost = ResearchTableMenu.copyCost(entry, note);
        int count = 0;
        for (Holder<Aspect> aspect : cost.sortedByName()) {
            drawTag(graphics, aspect, leftPos + 148 + count * 16, topPos + 21, cost.get(aspect), false, 1F, false);
            count++;
        }
        graphics.drawString(font, Component.translatable("note.alchemia.copy"), leftPos + 100, topPos + 12,
                0xFFFFFFFF, true);
        graphics.pose().popPose();
    }

    private double cellX(HexGrid.Hex at) {
        return leftPos + CENTRE_X + CELL * 1.5 * at.q();
    }

    private double cellY(HexGrid.Hex at) {
        return topPos + CENTRE_Y + CELL * Math.sqrt(3.0) * (at.r() + at.q() / 2.0);
    }

    private void drawSheet(GuiGraphics graphics, int mouseX, int mouseY) {
        ResearchNote note = menu.note();
        if (note == null) {
            runes.clear();
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PARCHMENT, leftPos + 94, topPos + 8, 0, 0, 150, 150, SHEET, SHEET);
        drawScript(graphics, note);

        PlayerKnowledge known = knowledge();
        Map<String, HexGrid.Hex[]> lines = new java.util.LinkedHashMap<>();
        Set<HexGrid.Hex> checked = new HashSet<>();
        Set<HexGrid.Hex> highlight = new HashSet<>();
        for (ResearchNote.Cell cell : note.cells()) {
            if (cell.pinned() && cell.aspect().filter(known::knows).isPresent()) {
                connect(note, cell.at(), known, lines, checked, highlight);
            }
        }
        int ticks = minecraft.player == null ? 0 : minecraft.player.tickCount;
        for (HexGrid.Hex[] link : lines.values()) {
            drawLine(graphics, cellX(link[0]), cellY(link[0]), cellX(link[1]), cellY(link[1]), ticks);
        }

        HexGrid.Hex over = toHex(mouseX - leftPos - CENTRE_X, mouseY - topPos - CENTRE_Y);
        if (!note.complete()) {
            for (ResearchNote.Cell cell : note.cells()) {
                if (!cell.pinned()) {
                    if (cell.at().equals(over)) {
                        drawPlate(graphics, cell.at(), HEX_LIT, 1F, true);
                    }
                    drawPlate(graphics, cell.at(), HEX, 0.25F, false);
                } else {
                    drawOrb(graphics, cellX(cell.at()) - 8, cellY(cell.at()) - 8);
                }
            }
        }
        for (ResearchNote.Cell cell : note.cells()) {
            Holder<Aspect> aspect = cell.aspect().orElse(null);
            if (aspect == null) {
                continue;
            }
            double x = cellX(cell.at()) - 8;
            double y = cellY(cell.at()) - 8;
            if (!known.knows(aspect)) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                graphics.setColor(0F, 0F, 0F, 0.5F);
                graphics.pose().pushPose();
                graphics.pose().translate(x, y, 0);
                graphics.blit(UNKNOWN, 0, 0, 0, 0, ICON, ICON, ICON, ICON);
                graphics.pose().popPose();
                graphics.setColor(1F, 1F, 1F, 1F);
            } else if (cell.pinned() || highlight.contains(cell.at())) {
                drawTag(graphics, aspect, x, y, 0, false, 1F, false);
            } else {
                drawTag(graphics, aspect, x, y, 0, false, 0.66F, true);
            }
        }
    }

    // original checkConnections: a walk out from each given aspect, one line to each newly reached cell
    private static void connect(ResearchNote note, HexGrid.Hex from, PlayerKnowledge known,
            Map<String, HexGrid.Hex[]> lines, Set<HexGrid.Hex> checked, Set<HexGrid.Hex> highlight) {
        checked.add(from);
        Holder<Aspect> here = note.cellAt(from).flatMap(ResearchNote.Cell::aspect).orElse(null);
        for (HexGrid.Hex to : from.neighbours()) {
            if (checked.contains(to)) {
                continue;
            }
            Holder<Aspect> there = note.cellAt(to).flatMap(ResearchNote.Cell::aspect).orElse(null);
            if (here == null || there == null || !known.knows(here) || !known.knows(there)
                    || !NoteSolving.linked(here, there)) {
                continue;
            }
            String one = from + ":" + to;
            String other = to + ":" + from;
            if (!lines.containsKey(one) && !lines.containsKey(other)) {
                lines.put(one, new HexGrid.Hex[] {from, to});
                highlight.add(to);
            }
            connect(note, to, known, lines, checked, highlight);
        }
    }

    // original drawLine: 3 px, blue, added onto what is under it
    private void drawLine(GuiGraphics graphics, double x1, double y1, double x2, double y2, int ticks) {
        graphics.flush();
        float alpha = 0.3F + Mth.sin((float) (ticks + x1)) * 0.3F + 0.3F;
        double length = Math.hypot(x2 - x1, y2 - y1);
        if (length <= 0) {
            return;
        }
        float nx = (float) (-(y2 - y1) / length * 1.5);
        float ny = (float) ((x2 - x1) / length * 1.5);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var at = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        buffer.addVertex(at, (float) x1 - nx, (float) y1 - ny, 0).setColor(0F, 0.6F, 0.8F, alpha);
        buffer.addVertex(at, (float) x1 + nx, (float) y1 + ny, 0).setColor(0F, 0.6F, 0.8F, alpha);
        buffer.addVertex(at, (float) x2 + nx, (float) y2 + ny, 0).setColor(0F, 0.6F, 0.8F, alpha);
        buffer.addVertex(at, (float) x2 - nx, (float) y2 - ny, 0).setColor(0F, 0.6F, 0.8F, alpha);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.defaultBlendFunc();
    }

    private void drawPlate(GuiGraphics graphics, HexGrid.Hex at, ResourceLocation plate, float alpha, boolean glow) {
        RenderSystem.enableBlend();
        if (glow) {
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        } else {
            RenderSystem.defaultBlendFunc();
        }
        graphics.setColor(1F, 1F, 1F, alpha);
        graphics.pose().pushPose();
        graphics.pose().translate(cellX(at), cellY(at), 0);
        graphics.blit(plate, -8, -8, 16, 16, 0, 0, 1, 1, 1, 1);
        graphics.pose().popPose();
        graphics.setColor(1F, 1F, 1F, 1F);
        RenderSystem.defaultBlendFunc();
    }

    // original drawOrb(x, y): the colour drifts with time and place
    private void drawOrb(GuiGraphics graphics, double x, double y) {
        int count = minecraft.player == null ? 0 : minecraft.player.tickCount;
        float red = 0.7F + Mth.sin((float) ((count + x) / 10.0)) * 0.15F + 0.15F;
        float green = 0.7F + Mth.sin((float) ((count + x + y) / 11.0)) * 0.15F + 0.15F;
        float blue = 0.7F + Mth.sin((float) ((count + y) / 12.0)) * 0.15F + 0.15F;
        drawOrb(graphics, x, y, rgb(red) << 16 | rgb(green) << 8 | rgb(blue));
    }

    private static int rgb(float channel) {
        return Mth.clamp((int) (channel * 255.0F + 0.5F), 0, 255);
    }

    // original drawOrb(x, y, colour): eight frames of the particle sheet's orb
    private void drawOrb(GuiGraphics graphics, double x, double y, int colour) {
        int count = minecraft.player == null ? 0 : minecraft.player.tickCount;
        float red = ((colour >> 16) & 0xFF) / 255F;
        float green = ((colour >> 8) & 0xFF) / 255F;
        float blue = (colour & 0xFF) / 255F;
        if (me.moonscenty.alchemia.AlchemiaConfig.COLOR_BLIND.get()) {
            red /= 1.8F;
            green /= 1.8F;
            blue /= 1.8F;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.setColor(red, green, blue, 1F);
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.blit(PARTICLES, 0, 0, 128 + count % 8 * 16, 128, 16, 16, SHEET, SHEET);
        graphics.pose().popPose();
        graphics.setColor(1F, 1F, 1F, 1F);
    }

    private void drawScript(GuiGraphics graphics, ResearchNote note) {
        if (!note.research().equals(written)) {
            runes.clear();
            written = note.research();
        }
        long now = System.currentTimeMillis();
        if (nextRune < now) {
            nextRune = now + 250L;
            HexGrid.Hex at = toHex(random.nextInt(120) - 60, random.nextInt(120) - 60);
            if (!runes.containsKey(at) && note.cellAt(at).isEmpty()) {
                runes.put(at, new Rune(now, nextRune + 15_000L + random.nextInt(10_000), random.nextInt(16)));
            }
        }
        runes.values().removeIf(rune -> rune.gone() < now);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        for (Map.Entry<HexGrid.Hex, Rune> entry : runes.entrySet()) {
            Rune rune = entry.getValue();
            float through = (float) (now - rune.born()) / (rune.gone() - rune.born());
            float alpha = through < 0.25F ? through * 2F : through > 0.5F ? 1F - through : 0.5F;
            drawRune(graphics, cellX(entry.getKey()), cellY(entry.getKey()), rune.letter(), alpha * 0.66F);
        }
    }

    // original drawRune: a letter laid on its side, then turned back up
    private static void drawRune(GuiGraphics graphics, double x, double y, int letter, float alpha) {
        graphics.flush();
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().mulPose(com.mojang.math.Axis.ZN.rotationDegrees(90.0F));
        float u0 = 0.0625F * letter;
        float u1 = u0 + 0.0625F;
        RenderSystem.setShaderTexture(0, SCRIPT);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        var at = graphics.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX_COLOR);
        buffer.addVertex(at, -5, 5, 0).setUv(u1, 1).setColor(0F, 0F, 0F, alpha);
        buffer.addVertex(at, 5, 5, 0).setUv(u1, 0).setColor(0F, 0F, 0F, alpha);
        buffer.addVertex(at, 5, -5, 0).setUv(u0, 0).setColor(0F, 0F, 0F, alpha);
        buffer.addVertex(at, -5, -5, 0).setUv(u0, 1).setColor(0F, 0F, 0F, alpha);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        graphics.pose().popPose();
    }

    private static HexGrid.Hex toHex(double x, double y) {
        double q = 2.0 / 3.0 * x / CELL;
        double r = (Math.sqrt(3.0) / 3.0 * y - x / 3.0) / CELL;
        double s = -q - r;
        long rq = Math.round(q);
        long rr = Math.round(r);
        long rs = Math.round(s);
        double dq = Math.abs(rq - q);
        double dr = Math.abs(rr - r);
        double ds = Math.abs(rs - s);
        if (dq > dr && dq > ds) {
            rq = -rr - rs;
        } else if (dr > ds) {
            rr = -rq - rs;
        }
        return new HexGrid.Hex((int) rq, (int) rr);
    }

    private HexGrid.Hex cellAt(double mouseX, double mouseY) {
        return toHex(mouseX - leftPos - CENTRE_X, mouseY - topPos - CENTRE_Y);
    }

    private PlayerKnowledge knowledge() {
        return PlayerKnowledge.of(minecraft.player);
    }

    private boolean bonus(Holder<Aspect> aspect) {
        return menu.hasBonus(minecraft.level, aspect);
    }

    private boolean spendable(Holder<Aspect> aspect) {
        return knowledge().points(aspect) > 0 || bonus(aspect);
    }

    private List<Holder<Aspect>> pool() {
        return knowledge().discovered();
    }

    // original: (count - 20) / 5, so the last page may stop short of a full grid
    private int lastPage() {
        return (pool().size() - 20) / 5;
    }

    private List<Holder<Aspect>> shown() {
        List<Holder<Aspect>> stock = pool();
        int from = page * 5;
        return stock.subList(Math.min(from, stock.size()), Math.min(from + 25, stock.size()));
    }

    private int poolX(int place) {
        return leftPos + POOL_X + place / 5 * 16;
    }

    private int poolY(int place) {
        return topPos + POOL_Y + place % 5 * 16;
    }

    private void drawPool(GuiGraphics graphics, int x, int y) {
        List<Holder<Aspect>> shown = shown();
        for (int place = 0; place < shown.size(); place++) {
            Holder<Aspect> aspect = shown.get(place);
            boolean faded = !spendable(aspect);
            drawTag(graphics, aspect, poolX(place), poolY(place), knowledge().points(aspect), bonus(aspect),
                    faded ? 0.33F : 1F, false);
        }
        // original: a dish whose aspect has run out empties itself
        if (select1 != null && !spendable(select1)) {
            select1 = null;
        }
        if (select2 != null && !spendable(select2)) {
            select2 = null;
        }
        if (select1 != null) {
            drawTag(graphics, select1, x + 3, y + 99, 0, false, 1F, false);
        }
        if (select2 != null) {
            drawTag(graphics, select2, x + 61, y + 99, 0, false, 1F, false);
        }
    }

    // original UtilsFX.drawTag: tinted icon, outlined count, sparkle for the table's bonus
    private void drawTag(GuiGraphics graphics, Holder<Aspect> aspect, double x, double y, int amount,
            boolean bonus, float alpha, boolean dark) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int colour = aspect.value().color();
        if (dark) {
            graphics.setColor(0.1F, 0.1F, 0.1F, alpha * 0.8F);
        } else {
            graphics.setColor(((colour >> 16) & 0xFF) / 255F, ((colour >> 8) & 0xFF) / 255F, (colour & 0xFF) / 255F,
                    alpha);
        }
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.blit(aspect.value().icon(), 0, 0, 0, 0, ICON, ICON, ICON, ICON);
        graphics.pose().popPose();
        graphics.setColor(1F, 1F, 1F, 1F);
        if (amount > 0) {
            graphics.pose().pushPose();
            graphics.pose().scale(0.5F, 0.5F, 1F);
            String text = String.valueOf(amount);
            int tx = 32 - font.width(text) + (int) x * 2;
            int ty = 32 - font.lineHeight + (int) y * 2;
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if ((a == 0 || b == 0) && (a != 0 || b != 0)) {
                        graphics.drawString(font, text, tx + a, ty + b, 0xFF000000, false);
                    }
                }
            }
            graphics.drawString(font, text, tx, ty, 0xFFFFFFFF, false);
            graphics.pose().popPose();
        }
        if (bonus) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            int frame = 16 * (minecraft.player.tickCount % 16);
            graphics.blit(PARTICLES, (int) x - 4, (int) y - 4, frame, 80, 16, 16, SHEET, SHEET);
        }
    }

    private void drawAspectText(GuiGraphics graphics, int mouseX, int mouseY) {
        List<Holder<Aspect>> shown = shown();
        for (int place = 0; place < shown.size(); place++) {
            if (over(mouseX, mouseY, poolX(place), poolY(place))) {
                Holder<Aspect> aspect = shown.get(place);
                tooltip(graphics, List.of(aspect.value().displayName(), aspect.value().description()), mouseX,
                        mouseY - 8);
                if (knows(ResearchTableMenu.RESEARCHER_1)) {
                    drawParts(graphics, aspect, mouseX, mouseY);
                }
                return;
            }
        }
        for (int dish = 0; dish < 2; dish++) {
            Holder<Aspect> aspect = dish == 0 ? select1 : select2;
            if (aspect != null && over(mouseX, mouseY, leftPos + POOL_X + (dish == 0 ? 3 : 61), topPos + POOL_Y + 99)) {
                tooltip(graphics, List.of(aspect.value().displayName(), aspect.value().description()), mouseX,
                        mouseY - 8);
                return;
            }
        }
    }

    // original: the two parts on discs beside the cursor
    private void drawParts(GuiGraphics graphics, Holder<Aspect> aspect, int mouseX, int mouseY) {
        aspect.value().components().ifPresent(parts -> {
            if (parts.size() != 2) {
                return;
            }
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 500);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            for (int part = 0; part < 2; part++) {
                graphics.pose().pushPose();
                graphics.pose().translate(mouseX + 6 + part * 18, mouseY + 6, 0);
                graphics.pose().scale(1.25F, 1.25F, 1F);
                graphics.blit(DISC, 0, 0, 0, 0, ICON, ICON, ICON, ICON);
                graphics.pose().popPose();
            }
            drawTag(graphics, parts.get(1), mouseX + 26, mouseY + 8, 0, false, 1F, false);
            drawTag(graphics, parts.get(0), mouseX + 8, mouseY + 8, 0, false, 1F, false);
            graphics.pose().popPose();
        });
    }

    private boolean knows(ResourceLocation research) {
        return minecraft != null && minecraft.player != null
                && ResearchTableMenu.knows(minecraft.player, research);
    }

    private boolean copyOffered() {
        ResearchNote note = menu.note();
        return note != null && note.complete() && knows(ResearchTableMenu.RESEARCH_DUPE);
    }

    private boolean within(double mouseX, double mouseY, int x, int y, int wide, int tall) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + wide
                && mouseY >= topPos + y && mouseY < topPos + y + tall;
    }

    private static boolean over(double mouseX, double mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + ICON && mouseY >= y && mouseY < y + ICON;
    }

    private Holder<Aspect> poolAt(double mouseX, double mouseY, boolean anyAmount) {
        List<Holder<Aspect>> shown = shown();
        for (int place = 0; place < shown.size(); place++) {
            Holder<Aspect> aspect = shown.get(place);
            if ((anyAmount || spendable(aspect)) && over(mouseX, mouseY, poolX(place), poolY(place))) {
                return aspect;
            }
        }
        return null;
    }

    // original mouseClicked
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean slot = super.mouseClicked(mouseX, mouseY, button);
        if (mixUntil > System.nanoTime()) {
            return true;
        }
        if (within(mouseX, mouseY, 35, 139, 32, 16) && select1 != null && select2 != null) {
            mixUntil = System.nanoTime() + MIX_HELD;
            click(ModSounds.CAMERA_CLACK.get(), 0.4F, 1.0F);
            click(ModSounds.HH_ON.get(), 0.3F, 1.0F);
            PacketDistributor.sendToServer(new MixAspects(id(select1), id(select2)));
            return true;
        }
        if (page > 0 && within(mouseX, mouseY, 27, 121, 24, 8)) {
            page--;
            click(ModSounds.KEY.get(), 0.3F, 1.0F);
            return true;
        }
        if (page < lastPage() && within(mouseX, mouseY, 51, 121, 24, 8)) {
            page++;
            click(ModSounds.KEY.get(), 0.3F, 1.0F);
            return true;
        }
        if (select1 != null && within(mouseX, mouseY, 11, 137, 16, 16)) {
            select1 = null;
            pick();
            return true;
        }
        if (select2 != null && within(mouseX, mouseY, 71, 137, 16, 16)) {
            select2 = null;
            pick();
            return true;
        }
        ResearchNote note = menu.note();
        if (note != null) {
            HexGrid.Hex at = cellAt(mouseX, mouseY);
            ResearchNote.Cell cell = note.cellAt(at).orElse(null);
            if (cell != null && !cell.pinned() && cell.aspect().isPresent()) {
                click(ModSounds.HH_ON.get(), 0.3F, 1.0F);
                click(ModSounds.ERASE.get(), 0.2F, 1.0F + random.nextFloat() * 0.1F);
                PacketDistributor.sendToServer(new PlaceAspect(at, Optional.empty()));
            }
            if (copyOffered() && within(mouseX, mouseY, 37, 5, 24, 24)) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ResearchTableMenu.COPY_BUTTON);
                click(ModSounds.CAMERA_CLACK.get(), 0.4F, 1.0F);
                return true;
            }
        }
        if (hasShiftDown() && knows(ResearchTableMenu.RESEARCHER_2)) {
            Holder<Aspect> aspect = poolAt(mouseX, mouseY, true);
            List<Holder<Aspect>> parts = aspect == null ? List.of() : aspect.value().components().orElse(List.of());
            if (parts.size() == 2 && spendable(parts.get(0)) && spendable(parts.get(1))) {
                click(ModSounds.HH_ON.get(), 0.3F, 1.0F);
                PacketDistributor.sendToServer(new MixAspects(id(parts.get(0)), id(parts.get(1))));
                return true;
            }
        }
        if (button == 0 && within(mouseX, mouseY, POOL_X, POOL_Y, 80, 80)) {
            Holder<Aspect> aspect = poolAt(mouseX, mouseY, false);
            if (aspect != null) {
                pick();
                dragged = aspect;
                return true;
            }
        }
        return slot;
    }

    // original: letting go of a dragged aspect on the note, a dish, or where it came from
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button != 0 || dragged == null) {
            return super.mouseReleased(mouseX, mouseY, button);
        }
        ResearchNote note = menu.note();
        if (note != null) {
            HexGrid.Hex at = cellAt(mouseX, mouseY);
            if (note.cellAt(at).filter(ResearchNote.Cell::isEmpty).isPresent()) {
                click(ModSounds.HH_ON.get(), 0.3F, 1.0F);
                click(ModSounds.WRITE.get(), 0.2F, 1.0F);
                PacketDistributor.sendToServer(new PlaceAspect(at, Optional.of(id(dragged))));
                dragged = null;
            }
        }
        if (dragged != null) {
            double ax = mouseX - (leftPos + 20);
            double ay = mouseY - (topPos + 146);
            double bx = mouseX - (leftPos + 79);
            if (ax >= -16 && ay >= -16 && ax < 16 && ay < 16) {
                pick();
                select1 = dragged;
            } else if (bx >= -16 && ay >= -16 && bx < 16 && ay < 16) {
                pick();
                select2 = dragged;
            } else if (dragged.equals(poolAt(mouseX, mouseY, false))) {
                if (select1 == null) {
                    select1 = dragged;
                } else if (select2 == null) {
                    select2 = dragged;
                }
            }
        }
        dragged = null;
        return true;
    }

    private static ResourceLocation id(Holder<Aspect> aspect) {
        return aspect.value().id();
    }

    private void click(SoundEvent sound, float volume, float pitch) {
        if (minecraft != null && minecraft.player != null) {
            minecraft.player.playSound(sound, volume, pitch);
        }
    }

    private void pick() {
        click(ModSounds.HH_OFF.get(), 0.2F, 1.0F + random.nextFloat() * 0.1F);
    }
}
