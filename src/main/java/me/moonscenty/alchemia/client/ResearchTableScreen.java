package me.moonscenty.alchemia.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.aspect.Aspect;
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
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class ResearchTableScreen extends AbstractContainerScreen<ResearchTableMenu> {
    private static final ResourceLocation PANEL = Alchemia.id("textures/gui/research_table.png");
    private static final ResourceLocation PARCHMENT = Alchemia.id("textures/gui/research_parchment.png");
    private static final ResourceLocation HEX = Alchemia.id("textures/gui/research_hex.png");
    private static final ResourceLocation HEX_LIT = Alchemia.id("textures/gui/research_hex_lit.png");
    private static final ResourceLocation ORB = Alchemia.id("textures/particle/mote.png");
    private static final ResourceLocation SCRIPT = Alchemia.id("textures/misc/script.png");

    private static final int SHEET = 256;
    private static final int PANEL_W = 255;
    private static final int PANEL_H = 167;
    private static final int PLATE_X = 40;
    private static final int PLATE_FROM_Y = 166;
    private static final int PLATE_W = 184;
    private static final int PLATE_H = 88;

    private static final int BOARD_X = 94;
    private static final int BOARD_Y = 8;
    private static final int BOARD_SIZE = 150;
    private static final int CENTRE_X = BOARD_X + BOARD_SIZE / 2;
    private static final int CENTRE_Y = BOARD_Y + BOARD_SIZE / 2;
    private static final double CELL = 9.0;
    private static final int PLATE = 16;
    private static final float EMPTY_ALPHA = 0.25F;
    private static final float LOOSE_ALPHA = 0.66F;

    private static final int POOL_X = 10;
    private static final int POOL_Y = 40;
    private static final int POOL_SIDE = 5;
    private static final int POOL_STEP = 16;
    private static final int POOL_PAGE = POOL_SIDE * POOL_SIDE;

    private static final int ARROW_W = 24;
    private static final int ARROW_H = 8;
    private static final int PREV_X = 27;
    private static final int NEXT_X = 51;
    private static final int ARROW_Y = 121;
    private static final int PREV_FROM_X = 184;
    private static final int NEXT_FROM_X = 208;
    private static final int ARROW_FROM_Y = 208;

    private static final int DISH_A_X = 13;
    private static final int DISH_B_X = 71;
    private static final int DISH_Y = 139;
    private static final int MIX_X = 35;
    private static final int MIX_Y = 139;
    private static final int MIX_W = 32;
    private static final int MIX_H = 16;
    private static final int MIX_FROM_X = 184;
    private static final int MIX_FROM_Y = 184;
    private static final int MIX_PRESSED_FROM_Y = 168;

    private static final int ICON = 16;

    private static final ResourceLocation SPARKLE = Alchemia.id("textures/misc/legacy_particles.png");
    private static final int SPARKLE_ROW = 80;
    private static final float FADED = 0.33F;

    private static final int COPY_X = 37;
    private static final int COPY_Y = 5;
    private static final int COPY_SIZE = 24;
    private static final int COPY_FROM_X = 232;
    private static final int COPY_FROM_Y = 200;

    private static final int LETTERS = 16;
    private static final int LETTER = 16;
    private static final int LETTER_DRAWN = 10;
    private static final long SETTLES = 250L;
    private static final int SPAN = 60;
    private static final long LASTS = 15_000L;
    private static final long LASTS_UP_TO = 10_000L;
    private static final float FAINTEST = 0.33F;

    private Holder<Aspect> held;
    private Holder<Aspect> dishA;
    private Holder<Aspect> dishB;
    private int page;

    private record Rune(long born, long gone, int letter) {
    }

    private final Map<HexGrid.Hex, Rune> runes = new HashMap<>();
    private final RandomSource random = RandomSource.create();
    private long nextRune;
    private ResourceLocation written;

    public ResearchTableScreen(ResearchTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = PANEL_W;
        imageHeight = PANEL_H + PLATE_H;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PANEL, leftPos, topPos, 0, 0, PANEL_W, PANEL_H, SHEET, SHEET);
        graphics.blit(PANEL, leftPos + PLATE_X, topPos + PANEL_H, 0, PLATE_FROM_Y, PLATE_W, PLATE_H, SHEET, SHEET);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        drawBoard(graphics, mouseX, mouseY, partialTick);
        drawPool(graphics);
        drawButtons(graphics, mouseX, mouseY);
        drawDishes(graphics);
        renderTooltip(graphics, mouseX, mouseY);
        // original GuiResearchTable: notifications stay readable at the table
        Notifications.render(graphics);
        ItemStack tools = menu.toolStack();
        // original: a note on the table with no ink to work it
        if (menu.note() != null && (tools.isEmpty() || tools.getDamageValue() >= tools.getMaxDamage())) {
            var lines = java.util.List.<Component>of(Component.translatable("gui.alchemia.no_ink.0"),
                    Component.translatable("gui.alchemia.no_ink.1"));
            int wide = Math.max(font.width(lines.get(0)), font.width(lines.get(1))) / 2;
            graphics.renderComponentTooltip(font, lines, leftPos + imageWidth / 2 - wide, topPos + 84);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    private double cellX(HexGrid.Hex at) {
        return leftPos + CENTRE_X + CELL * 1.5 * at.q();
    }

    private double cellY(HexGrid.Hex at) {
        return topPos + CENTRE_Y + CELL * Math.sqrt(3.0) * (at.r() + at.q() / 2.0);
    }

    private void drawBoard(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ResearchNote note = menu.note();
        if (note == null) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PARCHMENT, leftPos + BOARD_X, topPos + BOARD_Y, 0, 0, BOARD_SIZE, BOARD_SIZE, SHEET, SHEET);
        graphics.enableScissor(leftPos + BOARD_X, topPos + BOARD_Y,
                leftPos + BOARD_X + BOARD_SIZE, topPos + BOARD_Y + BOARD_SIZE);
        drawScript(graphics, note);

        Set<HexGrid.Hex> joined = joinedToPinned(note);
        float ticks = minecraft != null && minecraft.player != null ? minecraft.player.tickCount + partialTick : 0F;
        drawLinks(graphics, note, joined, ticks);

        HexGrid.Hex over = cellUnder(mouseX, mouseY);
        if (!note.complete()) {
            for (ResearchNote.Cell cell : note.cells()) {
                if (cell.pinned()) {
                    drawOrb(graphics, cell.at(), ticks);
                } else if (cell.at().equals(over)) {
                    drawPlate(graphics, cell.at(), HEX_LIT, 1F, true);
                } else {
                    drawPlate(graphics, cell.at(), HEX, EMPTY_ALPHA, false);
                }
            }
        }
        for (ResearchNote.Cell cell : note.cells()) {
            float alpha = cell.pinned() || joined.contains(cell.at()) ? 1F : LOOSE_ALPHA;
            cell.aspect().ifPresent(aspect -> drawAspect(graphics, aspect,
                    cellX(cell.at()) - ICON / 2.0, cellY(cell.at()) - ICON / 2.0, alpha));
        }
        graphics.disableScissor();
    }

    private Set<HexGrid.Hex> joinedToPinned(ResearchNote note) {
        PlayerKnowledge known = knowledge();
        Set<HexGrid.Hex> joined = new HashSet<>();
        for (ResearchNote.Cell pinned : note.pinnedCells()) {
            joined.addAll(NoteSolving.reach(note, pinned.at(), known::knows));
        }
        return joined;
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
        graphics.blit(plate, -PLATE / 2, -PLATE / 2, PLATE, PLATE, 0, 0, 1, 1, 1, 1);
        graphics.pose().popPose();
        graphics.setColor(1F, 1F, 1F, 1F);
        RenderSystem.defaultBlendFunc();
    }

    private void drawOrb(GuiGraphics graphics, HexGrid.Hex at, float ticks) {
        float red = 0.7F + Mth.sin((float) (ticks / 10.0)) * 0.15F;
        float green = 0.7F + Mth.sin((float) (ticks / 11.0)) * 0.15F;
        float blue = 0.7F + Mth.sin((float) (ticks / 12.0)) * 0.15F;
        if (me.moonscenty.alchemia.AlchemiaConfig.COLOR_BLIND.get()) {
            red /= 1.8F;
            green /= 1.8F;
            blue /= 1.8F;
        }
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        graphics.setColor(red, green, blue, 1F);
        graphics.pose().pushPose();
        graphics.pose().translate(cellX(at), cellY(at), 0);
        graphics.blit(ORB, -PLATE, -PLATE, 2 * PLATE, 2 * PLATE, 0, 0, 1, 1, 1, 1);
        graphics.pose().popPose();
        graphics.setColor(1F, 1F, 1F, 1F);
        RenderSystem.defaultBlendFunc();
    }

    private void drawLinks(GuiGraphics graphics, ResearchNote note, Set<HexGrid.Hex> joined, float ticks) {
        float bright = 0.3F + Mth.sin(ticks * 0.3F) * 0.3F + 0.3F;
        int colour = 0xCC000000 | Math.round(bright * 255) << 16 | Math.round(0.6F * 255) << 8 | Math.round(0.8F * 255);
        Set<HexGrid.Hex> done = new HashSet<>();
        for (HexGrid.Hex from : joined) {
            Holder<Aspect> here = note.cellAt(from).flatMap(ResearchNote.Cell::aspect).orElse(null);
            if (here == null) {
                continue;
            }
            done.add(from);
            for (HexGrid.Hex to : from.neighbours()) {
                Holder<Aspect> there = note.cellAt(to).flatMap(ResearchNote.Cell::aspect).orElse(null);
                if (there != null && !done.contains(to) && joined.contains(to) && NoteSolving.linked(here, there)) {
                    line(graphics, cellX(from), cellY(from), cellX(to), cellY(to), colour);
                }
            }
        }
    }

    private static void line(GuiGraphics graphics, double x1, double y1, double x2, double y2, int colour) {
        double length = Math.hypot(x2 - x1, y2 - y1);
        graphics.pose().pushPose();
        graphics.pose().translate(x1, y1, 0);
        graphics.pose().mulPose(Axis.ZP.rotation((float) Math.atan2(y2 - y1, x2 - x1)));
        graphics.fill(0, -1, (int) Math.round(length), 1, colour);
        graphics.pose().popPose();
    }

    private void drawScript(GuiGraphics graphics, ResearchNote note) {
        if (!note.research().equals(written)) {
            runes.clear();
            written = note.research();
        }
        long now = System.currentTimeMillis();
        settle(note, now);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        runes.values().removeIf(rune -> rune.gone() <= now);
        for (Map.Entry<HexGrid.Hex, Rune> entry : runes.entrySet()) {
            Rune rune = entry.getValue();
            float through = (float) (now - rune.born()) / (rune.gone() - rune.born());
            float alpha = through < 0.25F ? through * 2F : through > 0.5F ? 1F - through : 0.5F;

            graphics.setColor(0F, 0F, 0F, alpha * FAINTEST);
            graphics.pose().pushPose();
            graphics.pose().translate(cellX(entry.getKey()), cellY(entry.getKey()), 0);
            graphics.pose().mulPose(Axis.ZN.rotationDegrees(90F));
            graphics.blit(SCRIPT, -LETTER_DRAWN / 2, -LETTER_DRAWN / 2, LETTER_DRAWN, LETTER_DRAWN,
                    rune.letter() * LETTER, 0, LETTER, LETTER, LETTERS * LETTER, LETTER);
            graphics.pose().popPose();
        }
        graphics.setColor(1F, 1F, 1F, 1F);
    }

    private void settle(ResearchNote note, long now) {
        if (now < nextRune) {
            return;
        }
        nextRune = now + SETTLES;
        HexGrid.Hex at = toHex(random.nextInt(2 * SPAN) - SPAN, random.nextInt(2 * SPAN) - SPAN);
        if (runes.containsKey(at) || note.cellAt(at).isPresent()) {
            return;
        }
        runes.put(at, new Rune(now, now + LASTS + random.nextInt((int) LASTS_UP_TO), random.nextInt(LETTERS)));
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

    private HexGrid.Hex cellUnder(int mouseX, int mouseY) {
        ResearchNote note = menu.note();
        if (note == null || !within(mouseX, mouseY, BOARD_X, BOARD_Y, BOARD_SIZE, BOARD_SIZE)) {
            return null;
        }
        HexGrid.Hex at = toHex(mouseX - leftPos - CENTRE_X, mouseY - topPos - CENTRE_Y);
        return note.cellAt(at).isPresent() ? at : null;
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

    // original: every aspect the reader has discovered, the spent ones faded
    private List<Holder<Aspect>> pool() {
        return knowledge().discovered();
    }

    private int lastPage() {
        int over = pool().size() - POOL_PAGE;
        return over <= 0 ? 0 : (over + POOL_SIDE - 1) / POOL_SIDE;
    }

    private int page() {
        page = Math.max(0, Math.min(page, lastPage()));
        return page;
    }

    private List<Holder<Aspect>> shown() {
        List<Holder<Aspect>> stock = pool();
        int from = page() * POOL_SIDE;
        return stock.subList(Math.min(from, stock.size()), Math.min(from + POOL_PAGE, stock.size()));
    }

    private int poolX(int place) {
        return leftPos + POOL_X + (place / POOL_SIDE) * POOL_STEP;
    }

    private int poolY(int place) {
        return topPos + POOL_Y + (place % POOL_SIDE) * POOL_STEP;
    }

    private void drawPool(GuiGraphics graphics) {
        List<Holder<Aspect>> shown = shown();
        for (int place = 0; place < shown.size(); place++) {
            Holder<Aspect> aspect = shown.get(place);
            int x = poolX(place);
            int y = poolY(place);

            if (aspect.equals(held)) {
                graphics.fill(x - 1, y - 1, x + ICON + 1, y + ICON + 1, 0x80FFD37A);
            }
            drawAspect(graphics, aspect, x, y, spendable(aspect) ? 1F : FADED);
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 200);
            int points = knowledge().points(aspect);
            if (points > 0) {
                graphics.pose().pushPose();
                graphics.pose().scale(0.5F, 0.5F, 1F);
                String amount = String.valueOf(points);
                graphics.drawString(font, amount, 2 * x + 32 - font.width(amount), 2 * y + 32 - font.lineHeight,
                        0xFFFFFFFF, true);
                graphics.pose().popPose();
            }
            if (bonus(aspect)) {
                RenderSystem.enableBlend();
                int frame = 16 * (minecraft.player.tickCount % 16);
                graphics.blit(SPARKLE, x - 4, y - 4, frame, SPARKLE_ROW, 16, 16, SHEET, SHEET);
            }
            graphics.pose().popPose();
        }
    }

    private void drawButtons(GuiGraphics graphics, int mouseX, int mouseY) {
        if (page() > 0) {
            graphics.blit(PANEL, leftPos + PREV_X, topPos + ARROW_Y, PREV_FROM_X, ARROW_FROM_Y, ARROW_W, ARROW_H,
                    SHEET, SHEET);
        }
        if (page() < lastPage()) {
            graphics.blit(PANEL, leftPos + NEXT_X, topPos + ARROW_Y, NEXT_FROM_X, ARROW_FROM_Y, ARROW_W, ARROW_H,
                    SHEET, SHEET);
        }
        if (mixResult().isPresent()) {
            boolean pressing = within(mouseX, mouseY, MIX_X, MIX_Y, MIX_W, MIX_H);
            graphics.blit(PANEL, leftPos + MIX_X, topPos + MIX_Y, MIX_FROM_X,
                    pressing ? MIX_PRESSED_FROM_Y : MIX_FROM_Y, MIX_W, MIX_H, SHEET, SHEET);
        }
        if (copyOffered()) {
            graphics.blit(PANEL, leftPos + COPY_X, topPos + COPY_Y, COPY_FROM_X, COPY_FROM_Y, COPY_SIZE, COPY_SIZE,
                    SHEET, SHEET);
        }
    }

    private boolean knows(ResourceLocation research) {
        return minecraft != null && minecraft.player != null
                && ResearchTableMenu.knows(minecraft.player, research);
    }

    private boolean copyOffered() {
        ResearchNote note = menu.note();
        return note != null && note.complete() && knows(ResearchTableMenu.RESEARCH_DUPE);
    }

    private void drawParts(GuiGraphics graphics, Holder<Aspect> aspect, int mouseX, int mouseY) {
        if (!knows(ResearchTableMenu.RESEARCHER_1)) {
            return;
        }
        aspect.value().components().ifPresent(parts -> {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 500);
            for (int part = 0; part < parts.size(); part++) {
                drawAspect(graphics, parts.get(part), mouseX + 8 + part * 18, mouseY + 8, 1F);
            }
            graphics.pose().popPose();
        });
    }

    private boolean within(double mouseX, double mouseY, int x, int y, int wide, int tall) {
        return mouseX >= leftPos + x && mouseX < leftPos + x + wide
                && mouseY >= topPos + y && mouseY < topPos + y + tall;
    }

    private void drawDishes(GuiGraphics graphics) {
        // original: a dish whose aspect has run out empties itself
        if (dishA != null && !spendable(dishA)) {
            dishA = null;
        }
        if (dishB != null && !spendable(dishB)) {
            dishB = null;
        }
        if (dishA != null) {
            drawAspect(graphics, dishA, leftPos + DISH_A_X, topPos + DISH_Y, 1F);
        }
        if (dishB != null) {
            drawAspect(graphics, dishB, leftPos + DISH_B_X, topPos + DISH_Y, 1F);
        }
    }

    private Optional<Holder<Aspect>> mixResult() {
        if (dishA == null || dishB == null || minecraft == null || minecraft.level == null) {
            return Optional.empty();
        }
        return NoteSolving.mixOf(
                minecraft.level.registryAccess().registryOrThrow(me.moonscenty.alchemia.registry.ModAspects.KEY),
                dishA, dishB);
    }

    // blend re-enabled per call: drawing text turns it back off
    private void drawAspect(GuiGraphics graphics, Holder<Aspect> aspect, double x, double y, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int colour = aspect.value().color();
        graphics.setColor(((colour >> 16) & 0xFF) / 255F, ((colour >> 8) & 0xFF) / 255F, (colour & 0xFF) / 255F,
                alpha);
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.blit(aspect.value().icon(), 0, 0, 0, 0, ICON, ICON, ICON, ICON);
        graphics.pose().popPose();
        graphics.setColor(1F, 1F, 1F, 1F);
    }

    private static boolean over(double mouseX, double mouseY, int x, int y) {
        return mouseX >= x && mouseX < x + ICON && mouseY >= y && mouseY < y + ICON;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (within(mouseX, mouseY, PREV_X, ARROW_Y, ARROW_W, ARROW_H) && page() > 0) {
            page--;
            click(ModSounds.KEY.get(), 0.3F, 1.0F);
            return true;
        }
        if (within(mouseX, mouseY, NEXT_X, ARROW_Y, ARROW_W, ARROW_H) && page() < lastPage()) {
            page++;
            click(ModSounds.KEY.get(), 0.3F, 1.0F);
            return true;
        }
        if (within(mouseX, mouseY, COPY_X, COPY_Y, COPY_SIZE, COPY_SIZE) && copyOffered()) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, ResearchTableMenu.COPY_BUTTON);
            click(ModSounds.CAMERA_CLACK.get(), 0.4F, 1.0F);
            return true;
        }

        List<Holder<Aspect>> shown = shown();
        for (int place = 0; place < shown.size(); place++) {
            if (over(mouseX, mouseY, poolX(place), poolY(place))) {
                Holder<Aspect> aspect = shown.get(place);
                if (hasShiftDown() && knows(ResearchTableMenu.RESEARCHER_2) && makeFromParts(aspect)) {
                    return true;
                }
                if (spendable(aspect)) {
                    held = aspect.equals(held) ? null : aspect;
                    pick();
                }
                return true;
            }
        }

        if (over(mouseX, mouseY, leftPos + DISH_A_X, topPos + DISH_Y)) {
            dishA = held;
            pick();
            return true;
        }
        if (over(mouseX, mouseY, leftPos + DISH_B_X, topPos + DISH_Y)) {
            dishB = held;
            pick();
            return true;
        }
        if (within(mouseX, mouseY, MIX_X, MIX_Y, MIX_W, MIX_H)) {
            mixResult().ifPresent(result -> {
                PacketDistributor.sendToServer(new MixAspects(id(dishA), id(dishB)));
                click(ModSounds.CAMERA_CLACK.get(), 0.4F, 1.0F);
                click(ModSounds.HH_ON.get(), 0.3F, 1.0F);
            });
            return true;
        }

        ResearchNote note = menu.note();
        HexGrid.Hex at = note == null || note.complete() ? null : cellUnder((int) mouseX, (int) mouseY);
        if (at != null) {
            if (button == 1) {
                PacketDistributor.sendToServer(new PlaceAspect(at, Optional.empty()));
                click(ModSounds.HH_ON.get(), 0.3F, 1.0F);
                click(ModSounds.ERASE.get(), 0.2F, 1.0F + random.nextFloat() * 0.1F);
            } else if (held != null && spendable(held)) {
                PacketDistributor.sendToServer(new PlaceAspect(at, Optional.of(id(held))));
                click(ModSounds.HH_ON.get(), 0.3F, 1.0F);
                click(ModSounds.WRITE.get(), 0.2F, 1.0F);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean makeFromParts(Holder<Aspect> aspect) {
        List<Holder<Aspect>> parts = aspect.value().components().orElse(List.of());
        if (parts.size() != 2 || !spendable(parts.get(0)) || !spendable(parts.get(1))) {
            return false;
        }
        PacketDistributor.sendToServer(new MixAspects(id(parts.get(0)), id(parts.get(1))));
        click(ModSounds.CAMERA_CLACK.get(), 0.4F, 1.0F);
        click(ModSounds.HH_ON.get(), 0.3F, 1.0F);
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

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        ResearchNote note = menu.note();
        if (note != null) {
            HexGrid.Hex at = cellUnder(mouseX, mouseY);
            if (at != null) {
                List<Component> lines = describeCell(note, at);
                if (!lines.isEmpty()) {
                    graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                    note.cellAt(at).flatMap(ResearchNote.Cell::aspect)
                            .ifPresent(aspect -> drawParts(graphics, aspect, mouseX, mouseY));
                    return;
                }
            }
        }
        List<Holder<Aspect>> shown = shown();
        for (int place = 0; place < shown.size(); place++) {
            if (over(mouseX, mouseY, poolX(place), poolY(place))) {
                graphics.renderTooltip(font, shown.get(place).value().displayName(), mouseX, mouseY);
                drawParts(graphics, shown.get(place), mouseX, mouseY);
                return;
            }
        }
        if (within(mouseX, mouseY, MIX_X, MIX_Y, MIX_W, MIX_H)) {
            graphics.renderTooltip(font, mixResult()
                    .map(result -> result.value().displayName())
                    .orElse(Component.translatable("note.alchemia.no_such_mix")), mouseX, mouseY);
            return;
        }
        if (within(mouseX, mouseY, COPY_X, COPY_Y, COPY_SIZE, COPY_SIZE) && copyOffered()) {
            graphics.renderComponentTooltip(font, copyLines(note), mouseX, mouseY);
            return;
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }

    private List<Component> copyLines(ResearchNote note) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("note.alchemia.copy"));
        ResearchEntry entry = minecraft.level.registryAccess()
                .registryOrThrow(me.moonscenty.alchemia.research.ModResearch.ENTRY_KEY).get(note.research());
        if (entry != null) {
            var cost = ResearchTableMenu.copyCost(entry, note);
            for (Holder<Aspect> aspect : cost.sortedByName()) {
                boolean enough = knowledge().points(aspect) >= cost.get(aspect);
                lines.add(Component.translatable("note.alchemia.copy_cost", aspect.value().displayName(),
                        cost.get(aspect)).withStyle(enough ? ChatFormatting.GRAY : ChatFormatting.RED));
            }
        }
        return lines;
    }

    private List<Component> describeCell(ResearchNote note, HexGrid.Hex at) {
        List<Component> lines = new ArrayList<>();
        ResearchNote.Cell cell = note.cellAt(at).orElse(null);
        if (cell == null) {
            return lines;
        }

        cell.aspect().ifPresent(aspect -> lines.add(aspect.value().displayName()));
        if (cell.pinned()) {
            lines.add(Component.translatable("note.alchemia.pinned").withStyle(ChatFormatting.GOLD));
        } else if (cell.isEmpty() && held != null) {
            boolean holds = at.neighbours().stream()
                    .map(next -> note.cellAt(next).flatMap(ResearchNote.Cell::aspect).orElse(null))
                    .filter(Objects::nonNull)
                    .anyMatch(other -> NoteSolving.linked(held, other));
            lines.add(Component.translatable(holds ? "note.alchemia.would_hold" : "note.alchemia.would_not_hold")
                    .withStyle(holds ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        }

        if (note.complete()) {
            lines.add(Component.translatable("note.alchemia.claim",
                    ResearchEntry.displayName(note.research())).withStyle(ChatFormatting.AQUA));
        }
        return lines;
    }
}
