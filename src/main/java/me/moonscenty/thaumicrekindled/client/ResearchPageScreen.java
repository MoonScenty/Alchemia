package me.moonscenty.thaumicrekindled.client;

import java.util.List;
import java.util.Optional;

import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.crafting.ArcaneRecipe;
import me.moonscenty.thaumicrekindled.crafting.ArcaneShapedRecipe;
import me.moonscenty.thaumicrekindled.crafting.CrucibleRecipe;
import me.moonscenty.thaumicrekindled.crafting.InfusionRecipe;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import me.moonscenty.thaumicrekindled.research.ResearchPage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.Util;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;

public class ResearchPageScreen extends Screen {
    private static final ResourceLocation BOOK = ThaumicRekindled.id("textures/gui/research_book.png");
    private static final ResourceLocation PLATES = ThaumicRekindled.id("textures/gui/research_book_overlay.png");
    private static final int SHEET = 512;

    private static final int PANE_W = 256;
    private static final int PANE_H = 181;
    private static final float BOOK_SCALE = 1.3F;
    private static final int SIDE_STEP = 152;
    private static final int TEXT_W = 139;
    private static final java.util.regex.Pattern PICTURE = java.util.regex.Pattern.compile("<IMG>([^<]*)</IMG>");
    private static final int LINE = 9;
    private static final int TITLE_DROP = 25;
    private static final int ICON = 16;
    private static final int CYCLE_TICKS = 20;
    private static final int TITLE_COLOUR = 0xFF303030;
    private static final int HEADING_COLOUR = 0xFF505050;
    private static final int TEXT_COLOUR = 0xFF000000;

    private static final int TURN_W = 12;
    private static final int TURN_H = 8;
    private static final int BACK_W = 20;
    private static final int BACK_H = 12;

    // original history: pages left by clicking through to an ingredient's research, emptied on leaving the book
    private static final java.util.Deque<Link> HISTORY = new java.util.ArrayDeque<>();

    private record Link(ResourceLocation id, int spread) {
    }

    private final ThaumonomiconScreen parent;
    private final ResourceLocation id;
    private final List<ResearchPage> pages;

    private int spread;
    private long ticks;
    private int mouseX;
    private int mouseY;
    private List<Component> tip;
    private Holder<Aspect> pointedAspect;
    private int pointedX;
    private int pointedY;
    private static final ResourceLocation HALO = ThaumicRekindled.id("textures/aspect/background.png");
    private java.util.Map<Aspect, List<ItemStack>> carriers;
    private final java.util.Map<ItemStack, Optional<Link>> links = new java.util.HashMap<>();
    private Link pointedLink;

    public ResearchPageScreen(ThaumonomiconScreen parent, ResourceLocation id, ResearchEntry entry) {
        this(parent, id, entry, 0);
    }

    public ResearchPageScreen(ThaumonomiconScreen parent, ResourceLocation id, ResearchEntry entry, int page) {
        super(ResearchEntry.displayName(id));
        this.spread = page - page % 2;
        this.parent = parent;
        this.id = id;
        PlayerKnowledge knowledge = PlayerKnowledge.of(net.minecraft.client.Minecraft.getInstance().player);
        List<ResearchPage> shown = new java.util.ArrayList<>(entry.pagesFor(knowledge::hasResearch));
        // original: the aspects entry ends with every aspect found so far, four to a page
        if (id.equals(ThaumicRekindled.id("aspects"))) {
            List<ResourceLocation> all = knowledge.discovered().stream()
                    .map(holder -> holder.unwrapKey().orElseThrow().location()).toList();
            for (int from = 0; from < all.size(); from += 4) {
                shown.add(new ResearchPage.Aspects(all.subList(from, Math.min(all.size(), from + 4)), Optional.empty()));
            }
        }
        this.pages = List.copyOf(shown);
    }

    @Override
    public void tick() {
        ticks++;
    }

    private int paneX() {
        return (width - PANE_W) / 2;
    }

    private int paneY() {
        return (height - PANE_H) / 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        tip = null;
        pointedAspect = null;
        pointedLink = null;
        super.render(graphics, mouseX, mouseY, partialTick);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.pose().pushPose();
        graphics.pose().translate((width - PANE_W * BOOK_SCALE) / 2F, (height - PANE_H * BOOK_SCALE) / 2F, 0);
        graphics.pose().scale(BOOK_SCALE, BOOK_SCALE, 1F);
        // sheet read as 256 wide to take in the whole book
        graphics.blit(BOOK, 0, 0, PANE_W, PANE_H, 0, 0, SHEET, PANE_H * 2, SHEET, SHEET);
        graphics.pose().popPose();

        drawSheet(graphics, 0, spread);
        drawSheet(graphics, 1, spread + 1);
        drawTurns(graphics);
        if (pointedAspect != null) {
            drawCarriers(graphics, pointedAspect.value());
        }
        if (tip != null) {
            graphics.renderComponentTooltip(font, CustomTooltip.tinted(tip), mouseX, mouseY);
        }
        if (!HISTORY.isEmpty() && overBack(mouseX, mouseY)) {
            graphics.pose().pushPose();
            graphics.pose().translate(0, 0, 400);
            graphics.drawString(font, Component.translatable("research.thaumicrekindled.go_back"), mouseX, mouseY,
                    0xFFFFFFFF, true);
            graphics.pose().popPose();
        }
    }

    private boolean over(int x, int y, int size) {
        return mouseX >= x && mouseY >= y && mouseX < x + size && mouseY < y + size;
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fillGradient(0, 0, width, height, 0xB0101018, 0xC0101018);
    }

    private void drawSheet(GuiGraphics graphics, int side, int index) {
        if (index >= pages.size()) {
            return;
        }
        int x = paneX();
        int y = paneY();
        if (index == 0 && side == 0) {
            drawTitle(graphics, x, y);
            // original drawPage: the whole first page sits under the title
            y += TITLE_DROP;
        }
        ResearchPage page = pages.get(index);
        switch (page.type()) {
            case TEXT -> drawText(graphics, (ResearchPage.Text) page, x - 15 + side * SIDE_STEP, y - 10);
            case RECIPE -> drawRecipe(graphics, (ResearchPage.Recipe) page, x - 4 + side * SIDE_STEP, y - 8);
            case CONSTRUCT -> drawConstruct(graphics, (ResearchPage.Construct) page, x - 4 + side * SIDE_STEP, y - 8);
            case ASPECTS -> drawAspects(graphics, (ResearchPage.Aspects) page, x - 4 + side * SIDE_STEP, y - 8);
        }
    }

    private void drawTitle(GuiGraphics graphics, int x, int y) {
        rule(graphics, x + 4, y - 13);
        rule(graphics, x + 4, y + 4);
        Component title = ResearchEntry.displayName(id);
        int wide = font.width(title);
        if (wide <= 130) {
            graphics.drawString(font, title, x + 52 - wide / 2, y - 6, TITLE_COLOUR, false);
        } else {
            float shrink = 130F / wide;
            graphics.pose().pushPose();
            graphics.pose().translate(x + 52 - wide / 2F * shrink, y - 6 + 6 * (1 - shrink), 0);
            graphics.pose().scale(shrink, shrink, 1F);
            graphics.drawString(font, title, 0, 0, TITLE_COLOUR, false);
            graphics.pose().popPose();
        }
    }

    private static void rule(GuiGraphics graphics, int x, int y) {
        graphics.blit(BOOK, x, y, 96, 4, 48, 368, 192, 8, SHEET, SHEET);
    }

    private void drawText(GuiGraphics graphics, ResearchPage.Text page, int x, int y) {
        int floor = paneY() + 180;
        String text = Component.translatable(page.key()).getString();
        java.util.regex.Matcher picture = PICTURE.matcher(text);
        int from = 0;
        while (true) {
            boolean found = picture.find();
            String part = text.substring(from, found ? picture.start() : text.length());
            if (from > 0 && part.startsWith("\n")) {
                part = part.substring(1);
            }
            if (found && part.endsWith("\n")) {
                part = part.substring(0, part.length() - 1);
            }
            if (!part.isEmpty()) {
                for (FormattedCharSequence line : font.split(Component.literal(part), TEXT_W)) {
                    if (y > floor) {
                        return;
                    }
                    graphics.drawString(font, line, x, y, TEXT_COLOUR, false);
                    y += LINE;
                }
            }
            if (!found) {
                return;
            }
            y = drawPicture(graphics, picture.group(1).split(":"), x, y);
            from = picture.end();
        }
    }

    // original TCFontRenderer <IMG>: texture:u:v:width:height:scale out of a 256 sheet, centred on its own line
    private static int drawPicture(GuiGraphics graphics, String[] spec, int x, int y) {
        ResourceLocation sheet = ResourceLocation.fromNamespaceAndPath(spec[0], spec[1]);
        int u = Integer.parseInt(spec[2]);
        int v = Integer.parseInt(spec[3]);
        int wide = Integer.parseInt(spec[4]);
        int tall = Integer.parseInt(spec[5]);
        float scale = Float.parseFloat(spec[6]);
        graphics.pose().pushPose();
        graphics.pose().translate(x - 3 + TEXT_W / 2.0F - wide / 2 * scale, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.blit(sheet, 0, 0, u, v, wide, tall, 256, 256);
        graphics.pose().popPose();
        return y + Math.round(tall * scale);
    }

    private void drawRecipe(GuiGraphics graphics, ResearchPage.Recipe page, int x, int y) {
        Optional<RecipeHolder<?>> found = minecraft.level.getRecipeManager().byKey(page.showing(Util.getMillis()));
        if (found.isEmpty()) {
            graphics.drawString(font, Component.translatable("research.thaumicrekindled.recipe_missing"), x, y, 0xFF8A3020,
                    false);
            return;
        }
        Recipe<?> recipe = found.get().value();
        ItemStack result = recipe.getResultItem(minecraft.level.registryAccess());
        if (recipe instanceof AbstractCookingRecipe) {
            drawSmelting(graphics, recipe, result, x, y);
        } else if (recipe instanceof CrucibleRecipe crucible) {
            drawCrucible(graphics, crucible, result, x, y);
        } else if (recipe instanceof InfusionRecipe infusion && infusion.enchants().isPresent()) {
            drawEnchanting(graphics, infusion, x, y);
        } else if (recipe instanceof InfusionRecipe infusion && infusion.augments()) {
            drawAugmenting(graphics, infusion, x, y);
        } else if (recipe instanceof InfusionRecipe infusion) {
            drawInfusion(graphics, infusion, result, x, y);
        } else if (recipe instanceof me.moonscenty.thaumicrekindled.crafting.ArcaneSceptreRecipe) {
            int shown = (int) (Util.getMillis() / 1000L % me.moonscenty.thaumicrekindled.crafting.ArcaneSceptreRecipe.SHOWN);
            drawArcane(graphics, me.moonscenty.thaumicrekindled.crafting.ArcaneSceptreRecipe.shownGrid(shown), 3,
                    me.moonscenty.thaumicrekindled.crafting.ArcaneSceptreRecipe.shownCost(shown),
                    me.moonscenty.thaumicrekindled.crafting.ArcaneSceptreRecipe.shownResult(shown), x, y);
        } else if (recipe instanceof ArcaneRecipe arcane) {
            drawArcane(graphics, recipe.getIngredients(), columns(recipe), arcane.cost(), result, x, y);
        } else if (recipe instanceof me.moonscenty.thaumicrekindled.crafting.LabelRecipe label) {
            drawLabelling(graphics, label, x, y);
        } else {
            drawCrafting(graphics, recipe, result, x, y);
        }
    }

    private void heading(GuiGraphics graphics, String key, int x, int y) {
        Component heading = Component.translatable(key);
        graphics.drawString(font, heading, x + 56 - font.width(heading) / 2, y, HEADING_COLOUR, false);
    }

    private static void plate(GuiGraphics graphics, int x, int y, int fromX, int fromY, int wide, int tall) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PLATES, x, y, wide, tall, fromX, fromY, wide, tall, SHEET, SHEET);
    }

    private void drawCrafting(GuiGraphics graphics, Recipe<?> recipe, ItemStack result, int x, int y) {
        heading(graphics, "research.thaumicrekindled.crafting", x, y);
        plate(graphics, x + 4, y + 64, 120, 30, 104, 104);
        plate(graphics, x + 40, y + 24, 40, 6, 32, 32);
        drawStack(graphics, result, x + 48, y + 32);
        drawGrid(graphics, recipe, x + 16, y + 76);
    }

    // original JarLabel0..n go through every aspect in turn; JarLabelNull wipes a label of aqua
    private void drawLabelling(GuiGraphics graphics, me.moonscenty.thaumicrekindled.crafting.LabelRecipe label, int x, int y) {
        heading(graphics, "research.thaumicrekindled.crafting", x, y);
        plate(graphics, x + 4, y + 64, 120, 30, 104, 104);
        plate(graphics, x + 40, y + 24, 40, 6, 32, 32);
        ItemStack blank = new ItemStack(me.moonscenty.thaumicrekindled.registry.ModItems.JAR_LABEL.get());
        if (label.wipes()) {
            drawStack(graphics, blank, x + 48, y + 32);
            drawStack(graphics, me.moonscenty.thaumicrekindled.block.JarBlock.labelFor(
                    me.moonscenty.thaumicrekindled.registry.ModAspects.WATER), x + 16, y + 76);
            return;
        }
        List<Holder<Aspect>> all = me.moonscenty.thaumicrekindled.registry.ModAspects.REGISTRY.holders()
                .map(holder -> (Holder<Aspect>) holder).toList();
        Holder<Aspect> one = all.get((int) (Util.getMillis() / 1000L % all.size()));
        drawStack(graphics, me.moonscenty.thaumicrekindled.block.JarBlock.labelFor(one), x + 48, y + 32);
        drawStack(graphics, blank, x + 16, y + 76);
        drawStack(graphics, me.moonscenty.thaumicrekindled.item.PhialItem.filled(
                new ItemStack(me.moonscenty.thaumicrekindled.registry.ModItems.PHIAL.get()), one), x + 48, y + 76);
    }

    private void drawArcane(GuiGraphics graphics, List<Ingredient> grid, int columns, AspectList cost,
            ItemStack result, int x, int y) {
        heading(graphics, "research.thaumicrekindled.arcane_crafting", x, y);
        plate(graphics, x + 4, y + 54, 224, 30, 104, 104);
        plate(graphics, x + 40, y + 14, 40, 6, 32, 32);
        drawStack(graphics, result, x + 48, y + 22);
        drawGrid(graphics, grid, columns, x + 16, y + 66);
        // original: a faint wand by the vis it asks for
        graphics.setColor(1.0F, 1.0F, 1.0F, 0.4F);
        plate(graphics, x, y + 164, 136, 152, 24, 24);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        List<Holder<Aspect>> asked = cost.sortedByAmount();
        for (int index = 0; index < asked.size(); index++) {
            drawAspect(graphics, asked.get(index), cost.get(asked.get(index)),
                    x + 14 + 18 * index + (5 - asked.size()) * 8, y + 172);
        }
    }

    private void drawSmelting(GuiGraphics graphics, Recipe<?> recipe, ItemStack result, int x, int y) {
        heading(graphics, "research.thaumicrekindled.smelting", x, y);
        plate(graphics, x, y + 28, 0, 384, 112, 128);
        List<Ingredient> ingredients = recipe.getIngredients();
        if (!ingredients.isEmpty()) {
            drawIngredient(graphics, ingredients.getFirst(), x + 48, y + 64);
        }
        drawStack(graphics, result, x + 48, y + 144);
    }

    private void drawCrucible(GuiGraphics graphics, CrucibleRecipe crucible, ItemStack result, int x, int y) {
        heading(graphics, "research.thaumicrekindled.in_crucible", x, y);
        plate(graphics, x, y + 28, 0, 6, 112, 34);
        plate(graphics, x, y + 92, 0, 40, 112, 96);
        plate(graphics, x + 42, y + 76, 200, 168, 22, 26);
        drawStack(graphics, result, x + 48, y + 36);
        drawIngredient(graphics, crucible.catalyst(), x + 26, y + 72);
        drawAspectRows(graphics, crucible.aspects(), 3, x + 28, y + 128);
    }

    private void drawInfusion(GuiGraphics graphics, InfusionRecipe infusion, ItemStack result, int x, int y) {
        heading(graphics, "research.thaumicrekindled.in_matrix", x, y);
        plate(graphics, x, y + 20, 0, 6, 112, 34);
        plate(graphics, x, y + 58, 400, 154, 120, 88);
        drawStack(graphics, result, x + 48, y + 28);
        drawIngredient(graphics, infusion.central(), x + 48, y + 94);
        List<Ingredient> ring = infusion.ring();
        float step = ring.isEmpty() ? 0F : 360F / ring.size();
        float angle = -90F;
        for (Ingredient part : ring) {
            int at = (int) (Mth.cos(angle / 180F * Mth.PI) * 40F) - 8;
            int down = (int) (Mth.sin(angle / 180F * Mth.PI) * 40F) - 8;
            drawIngredient(graphics, part, x + 56 + at, y + 102 + down);
            angle += step;
        }
        drawAspectRows(graphics, infusion.essentia(), 5, x + 8, y + 164);
        ItemStack[] centrals = infusion.central().getItems();
        int unstable = Math.min(5, infusion.instabilityFor(centrals.length > 0 ? centrals[0] : ItemStack.EMPTY) / 2);
        Component instability = Component.translatable("research.thaumicrekindled.instability",
                Component.translatable("research.thaumicrekindled.instability." + unstable));
        graphics.drawString(font, instability, x + 56 - font.width(instability) / 2, y + 194, HEADING_COLOUR, false);
    }

    // original RUNICAUGMENTATION page: Thaumaturge's Robes hardened 0 to 4 in turn, cost and ring with them
    private void drawAugmenting(GuiGraphics graphics, InfusionRecipe infusion, int x, int y) {
        int level = (int) (Util.getMillis() / 1000L % 5);
        ItemStack central = new ItemStack(me.moonscenty.thaumicrekindled.registry.ModItems.ROBES.get("cloth_chest").get());
        if (level > 0) {
            central.set(me.moonscenty.thaumicrekindled.registry.ModDataComponents.RUNIC_HARDENING.get(), level);
        }
        ItemStack result = central.copy();
        result.set(me.moonscenty.thaumicrekindled.registry.ModDataComponents.RUNIC_HARDENING.get(), level + 1);
        heading(graphics, "research.thaumicrekindled.in_matrix", x, y);
        plate(graphics, x, y + 20, 0, 6, 112, 34);
        plate(graphics, x, y + 58, 400, 154, 120, 88);
        drawStack(graphics, result, x + 48, y + 28);
        drawStack(graphics, central, x + 48, y + 94);
        List<Ingredient> ring = infusion.components(central);
        float step = 360 / ring.size();
        float angle = -90F;
        for (Ingredient part : ring) {
            int at = (int) (Mth.cos(angle / 180F * Mth.PI) * 40F) - 8;
            int down = (int) (Mth.sin(angle / 180F * Mth.PI) * 40F) - 8;
            drawIngredient(graphics, part, x + 56 + at, y + 102 + down);
            angle += step;
        }
        drawAspectRows(graphics, infusion.essentiaFor(central), 5, x + 8, y + 164);
        int unstable = Math.min(5, infusion.instabilityFor(central) / 2);
        Component instability = Component.translatable("research.thaumicrekindled.instability",
                Component.translatable("research.thaumicrekindled.instability." + unstable));
        graphics.drawString(font, instability, x + 56 - font.width(instability) / 2, y + 194, HEADING_COLOUR, false);
    }

    // original drawInfusionEnchantingPage: the level turns once a second, cost and levels with it
    private void drawEnchanting(GuiGraphics graphics, InfusionRecipe infusion, int x, int y) {
        heading(graphics, "research.thaumicrekindled.in_matrix_enchanting", x, y);
        var found = infusion.enchants().flatMap(key -> minecraft.level.registryAccess()
                .lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).get(key));
        if (found.isEmpty()) {
            return;
        }
        int level = (int) (1 + Util.getMillis() / 1000L % Math.max(1, found.get().value().getMaxLevel()));
        Component instability = Component.translatable("research.thaumicrekindled.instability",
                Component.translatable("research.thaumicrekindled.instability." + Math.min(5, infusion.instability() / 2)));
        graphics.drawString(font, instability, x + 56 - font.width(instability) / 2, y + 194, HEADING_COLOUR, false);
        Component name = found.get().value().description().copy().append(" ")
                .append(Component.translatable("enchantment.level." + level));
        graphics.drawString(font, name, x + 56 - font.width(name) / 2, y + 24, 0xFF705090, false);
        Component levels = Component.translatable("research.thaumicrekindled.levels",
                infusion.experienceFor(ItemStack.EMPTY, minecraft.level.registryAccess()) * level);
        graphics.drawString(font, levels, x + 56 - font.width(levels) / 2, y + 40, 0xFF508850, false);
        plate(graphics, x, y + 58, 400, 154, 120, 88);
        AspectList cost = infusion.essentia().scale(level);
        drawAspectRows(graphics, cost, cost.sortedByName(), 5, x + 8, y + 164);
        List<Ingredient> ring = infusion.ring();
        float step = ring.isEmpty() ? 0F : 360 / ring.size();
        float angle = -90F;
        for (Ingredient part : ring) {
            int at = (int) (Mth.cos(angle / 180F * Mth.PI) * 40F) - 8;
            int down = (int) (Mth.sin(angle / 180F * Mth.PI) * 40F) - 8;
            drawIngredient(graphics, part, x + 56 + at, y + 102 + down);
            angle += step;
        }
    }

    private void drawConstruct(GuiGraphics graphics, ResearchPage.Construct page, int x, int y) {
        heading(graphics, "research.thaumicrekindled.construct", x, y);
        List<Holder<Aspect>> asked = page.cost().sortedByAmount();
        for (int index = 0; index < asked.size(); index++) {
            drawAspect(graphics, asked.get(index), page.cost().get(asked.get(index)),
                    x + 14 + 18 * index + (5 - asked.size()) * 8, y + 182);
        }
        int across = 64 - (page.wide() * 16 + page.deep() * 16) / 2;
        int lift = -page.tall() * 25;
        int index = 0;
        for (int layer = 0; layer < page.tall(); layer++) {
            for (int depth = page.deep() - 1; depth >= 0; depth--) {
                for (int width = page.wide() - 1; width >= 0; width--) {
                    if (index < page.blocks().size()) {
                        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(page.blocks().get(index));
                        if (item != net.minecraft.world.item.Items.AIR) {
                            ItemStack block = new ItemStack(item);
                            int bx = x + across + width * 16 + depth * 16;
                            int by = y + 100 + lift - width * 8 + depth * 8 + layer * 50;
                            graphics.renderItem(block, bx, by);
                            pointAt(block, bx, by, true);
                        }
                    }
                    index++;
                }
            }
        }
    }

    private void drawAspects(GuiGraphics graphics, ResearchPage.Aspects page, int x, int y) {
        for (int index = 0; index < page.aspects().size(); index++) {
            var found = me.moonscenty.thaumicrekindled.registry.ModAspects.REGISTRY.getHolder(page.aspects().get(index));
            if (found.isEmpty()) {
                continue;
            }
            Holder<Aspect> aspect = found.get();
            int top = y + 8 + index * 50;
            boolean pointed = over(x, top, 40);
            if (pointed) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                graphics.blit(HALO, x - 5, top - 5, 0, 0, 40, 40, 40, 40);
            }
            graphics.pose().pushPose();
            graphics.pose().translate(x, top, 0);
            graphics.pose().scale(2F, 2F, 1F);
            drawIcon(graphics, aspect, 0, 0);
            graphics.pose().translate(0, 0, 200);
            AspectOverlay.drawAmount(graphics, font, String.valueOf(knowledge().points(aspect)), 0, 0);
            graphics.pose().popPose();
            Component name = aspect.value().displayName();
            graphics.drawString(font, name, x + 16 - font.width(name) / 2, top + 33, HEADING_COLOUR, false);
            var parts = aspect.value().components();
            if (parts.isPresent() && parts.get().size() == 2) {
                for (int part = 0; part < 2; part++) {
                    Holder<Aspect> from = parts.get().get(part);
                    graphics.pose().pushPose();
                    graphics.pose().translate(x + 54 + part * 42, top + 4, 0);
                    graphics.pose().scale(1.5F, 1.5F, 1F);
                    drawIcon(graphics, from, 0, 0);
                    graphics.pose().popPose();
                    Component partName = from.value().displayName().copy().withStyle(net.minecraft.ChatFormatting.ITALIC);
                    graphics.drawString(font, partName, x + 66 + part * 42 - font.width(partName) / 2, top + 30,
                            HEADING_COLOUR, false);
                }
                graphics.drawString(font, "=", x + 39, top + 12, 0xFF999999, false);
                graphics.drawString(font, "+", x + 83, top + 12, 0xFF999999, false);
            } else {
                graphics.drawString(font, Component.translatable("research.thaumicrekindled.primal_aspect"), x + 48, top + 12,
                        0xFF444444, false);
            }
            if (pointed) {
                pointedAspect = aspect;
                pointedX = mouseX;
                pointedY = mouseY;
            }
        }
    }

    private void drawIcon(GuiGraphics graphics, Holder<Aspect> aspect, int x, int y) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int colour = aspect.value().color();
        graphics.setColor(((colour >> 16) & 0xFF) / 255F, ((colour >> 8) & 0xFF) / 255F, (colour & 0xFF) / 255F, 1F);
        graphics.blit(aspect.value().icon(), x, y, 0, 0, ICON, ICON, ICON, ICON);
        graphics.setColor(1F, 1F, 1F, 1F);
    }

    // original: pointing at an aspect shows every scanned thing that carries it, eight to a row
    private void drawCarriers(GuiGraphics graphics, Aspect aspect) {
        List<ItemStack> things = carriers().getOrDefault(aspect, List.of());
        if (things.isEmpty()) {
            return;
        }
        int shown = things.size();
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 300);
        for (int index = 0; index < shown; index++) {
            ItemStack thing = things.get(index);
            int at = pointedX + 8 + (index % 8) * 17;
            int down = pointedY - (4 + shown / 8 * 8) + (index / 8) * 17;
            graphics.renderItem(thing, at, down);
            graphics.renderItemDecorations(font, thing, at, down);
        }
        graphics.pose().popPose();
    }

    private java.util.Map<Aspect, List<ItemStack>> carriers() {
        if (carriers == null) {
            java.util.Map<Aspect, List<ItemStack>> found = new java.util.HashMap<>();
            for (String scan : knowledge().scanned().stream().sorted().toList()) {
                ItemStack stack = scannedItem(scan);
                if (stack.isEmpty()) {
                    continue;
                }
                AspectList carried = me.moonscenty.thaumicrekindled.aspect.Aspects.of(stack);
                for (Holder<Aspect> aspect : carried.sortedByName()) {
                    found.computeIfAbsent(aspect.value(), key -> new java.util.ArrayList<>())
                            .add(stack.copyWithCount(Math.max(1, carried.get(aspect))));
                }
            }
            carriers = found;
        }
        return carriers;
    }

    private static PlayerKnowledge knowledge() {
        return PlayerKnowledge.of(net.minecraft.client.Minecraft.getInstance().player);
    }

    // a scanned item key back to its item, as Scanning.itemKey wrote it
    private static ItemStack scannedItem(String key) {
        if (!key.startsWith("item:")) {
            return ItemStack.EMPTY;
        }
        String[] parts = key.substring(5).split("#", 2);
        ResourceLocation name = ResourceLocation.tryParse(parts[0]);
        if (name == null || !net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(name)) {
            return ItemStack.EMPTY;
        }
        if (parts.length == 2) {
            try {
                return me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.grown(Integer.parseInt(parts[1]));
            } catch (NumberFormatException wrong) {
                return ItemStack.EMPTY;
            }
        }
        return new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(name));
    }

    private void drawAspectRows(GuiGraphics graphics, AspectList aspects, int across, int x, int y) {
        // original getAspectsSorted: by tag name
        drawAspectRows(graphics, aspects, aspects.sortedByName(), across, x, y);
    }

    private void drawAspectRows(GuiGraphics graphics, AspectList aspects, List<Holder<Aspect>> order, int across,
            int x, int y) {
        int size = order.size();
        if (size == 0) {
            return;
        }
        int rows = (size - 1) / across;
        int nudge = (across - size % across) * 10;
        int top = y - 10 * rows;
        for (int index = 0; index < size; index++) {
            boolean shifted = index / across >= rows && (rows > 1 || size < across);
            int ax = x + (index % across) * 20 + (shifted ? nudge : 0);
            int ay = top + (index / across) * 20;
            drawAspect(graphics, order.get(index), aspects.get(order.get(index)), ax, ay);
        }
    }

    private void drawGrid(GuiGraphics graphics, Recipe<?> recipe, int x, int y) {
        drawGrid(graphics, recipe.getIngredients(), columns(recipe), x, y);
    }

    private static int columns(Recipe<?> recipe) {
        return recipe instanceof ShapedRecipe shaped ? shaped.getWidth()
                : recipe instanceof ArcaneShapedRecipe arcane ? arcane.pattern().width() : 3;
    }

    private void drawGrid(GuiGraphics graphics, List<Ingredient> ingredients, int columns, int x, int y) {
        for (int index = 0; index < ingredients.size(); index++) {
            drawIngredient(graphics, ingredients.get(index), x + (index % columns) * 32, y + (index / columns) * 32);
        }
    }

    private void drawIngredient(GuiGraphics graphics, Ingredient ingredient, int x, int y) {
        ItemStack[] options = ingredient.getItems();
        if (options.length > 0) {
            ItemStack shown = options[(int) (ticks / CYCLE_TICKS % options.length)];
            graphics.renderItem(shown, x, y);
            pointAt(shown, x, y, true);
        }
    }

    private void drawStack(GuiGraphics graphics, ItemStack stack, int x, int y) {
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(font, stack, x, y);
        pointAt(stack, x, y, false);
    }

    // original findRecipeReference: an ingredient another known research makes can be clicked through to
    private void pointAt(ItemStack stack, int x, int y, boolean ingredient) {
        if (stack.isEmpty() || !over(x, y, ICON)) {
            return;
        }
        tip = getTooltipFromItem(minecraft, stack);
        if (!ingredient) {
            return;
        }
        Link link = linkFor(stack);
        if (link != null && !link.id().equals(id)) {
            tip = new java.util.ArrayList<>(tip);
            tip.add(Component.translatable("research.thaumicrekindled.click_through")
                    .withStyle(net.minecraft.ChatFormatting.DARK_GRAY, net.minecraft.ChatFormatting.ITALIC));
            pointedLink = link;
        }
    }

    // the first research with a page making this, and only once that research is known
    private Link linkFor(ItemStack stack) {
        ItemStack key = stack.copyWithCount(1);
        for (var known : links.entrySet()) {
            if (ItemStack.isSameItemSameComponents(known.getKey(), key)) {
                return known.getValue().orElse(null);
            }
        }
        Optional<Link> found = Optional.empty();
        PlayerKnowledge knowledge = PlayerKnowledge.of(minecraft.player);
        var recipes = minecraft.level.getRecipeManager();
        search:
        for (var entry : minecraft.level.registryAccess().registryOrThrow(
                me.moonscenty.thaumicrekindled.research.ModResearch.ENTRY_KEY).entrySet()) {
            List<ResearchPage> shown = entry.getValue().pagesFor(knowledge::hasResearch);
            for (int index = 0; index < shown.size(); index++) {
                if (!(shown.get(index) instanceof ResearchPage.Recipe page)) {
                    continue;
                }
                for (ResourceLocation made : page.recipes()) {
                    var holder = recipes.byKey(made);
                    if (holder.isEmpty() || holder.get().value() instanceof InfusionRecipe infusion
                            && (infusion.enchants().isPresent() || infusion.fits().isPresent()
                                    || infusion.augments() || infusion.advances())) {
                        continue;
                    }
                    ItemStack result = holder.get().value().getResultItem(minecraft.level.registryAccess());
                    if (ItemStack.isSameItemSameComponents(result, key)) {
                        ResourceLocation target = entry.getKey().location();
                        found = knowledge.hasResearch(target) ? Optional.of(new Link(target, index))
                                : Optional.empty();
                        break search;
                    }
                }
            }
        }
        links.put(key, found);
        return found.orElse(null);
    }

    private void drawAspect(GuiGraphics graphics, Holder<Aspect> aspect, int amount, int x, int y) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int colour = aspect.value().color();
        graphics.setColor(((colour >> 16) & 0xFF) / 255F, ((colour >> 8) & 0xFF) / 255F, (colour & 0xFF) / 255F, 1F);
        graphics.blit(aspect.value().icon(), x, y, 0, 0, ICON, ICON, ICON, ICON);
        graphics.setColor(1F, 1F, 1F, 1F);
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        AspectOverlay.drawAmount(graphics, font, String.valueOf(amount), x, y);
        graphics.pose().popPose();
        if (over(x, y, ICON)) {
            tip = List.of(aspect.value().displayName(), aspect.value().description());
        }
    }

    private int turnX(boolean forward) {
        return forward ? paneX() + 262 : paneX() - 16;
    }

    private int turnY() {
        return paneY() + 190;
    }

    // original drawTexturedModalRectScaled: the arrows and the back mark swell and shrink
    private void drawTurns(GuiGraphics graphics) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        float bob = minecraft.player == null ? 0.1F : Mth.sin(minecraft.player.tickCount / 3.0F) * 0.2F + 0.1F;
        if (!HISTORY.isEmpty()) {
            swelling(graphics, backX(), backY(), BACK_W, BACK_H, 76, 404, bob);
        }
        if (spread > 0) {
            swelling(graphics, turnX(false), turnY(), TURN_W, TURN_H, 0, 368, bob);
        }
        if (spread + 2 < pages.size()) {
            swelling(graphics, turnX(true), turnY(), TURN_W, TURN_H, 24, 368, bob);
        }
    }

    private static void swelling(GuiGraphics graphics, int x, int y, int wide, int tall, int u, int v, float bob) {
        graphics.pose().pushPose();
        graphics.pose().translate(x + wide / 2.0F, y + tall / 2.0F, 0.0F);
        graphics.pose().scale(1.0F + bob, 1.0F + bob, 1.0F);
        graphics.blit(BOOK, -wide / 2, -tall / 2, wide, tall, u, v, wide * 2, tall * 2, SHEET, SHEET);
        graphics.pose().popPose();
    }

    private int backX() {
        return paneX() + 118;
    }

    private int backY() {
        return paneY() + 189;
    }

    private boolean overBack(double mouseX, double mouseY) {
        return mouseX >= backX() && mouseX < backX() + BACK_W && mouseY >= backY() && mouseY < backY() + BACK_H;
    }

    private void open(Link link) {
        ResearchEntry entry = minecraft.level.registryAccess()
                .registryOrThrow(me.moonscenty.thaumicrekindled.research.ModResearch.ENTRY_KEY).get(link.id());
        if (entry != null) {
            turned();
            minecraft.setScreen(new ResearchPageScreen(parent, link.id(), entry, link.spread()));
        }
    }

    private boolean overTurn(double mouseX, double mouseY, boolean forward) {
        int x = turnX(forward);
        int y = turnY();
        return mouseX >= x && mouseX < x + TURN_W && mouseY >= y && mouseY < y + TURN_H;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (spread > 0 && overTurn(mouseX, mouseY, false)) {
            spread -= 2;
            turned();
            return true;
        }
        if (spread + 2 < pages.size() && overTurn(mouseX, mouseY, true)) {
            spread += 2;
            turned();
            return true;
        }
        if (!HISTORY.isEmpty() && overBack(mouseX, mouseY)) {
            open(HISTORY.pop());
            return true;
        }
        if (pointedLink != null) {
            HISTORY.push(new Link(id, spread));
            open(pointedLink);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // original keyTyped: the inventory key shuts the book like escape; no page keys
    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void turned() {
        if (minecraft.player != null) {
            minecraft.player.playSound(me.moonscenty.thaumicrekindled.registry.ModSounds.PAGE.get(), 0.66F, 1.0F);
        }
    }

    @Override
    public void onClose() {
        HISTORY.clear();
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
