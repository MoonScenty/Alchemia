package me.moonscenty.thaumicrekindled.client;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.menu.GolemMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

public class GolemScreen extends AbstractContainerScreen<GolemMenu> {
    private static final ResourceLocation PANEL = ThaumicRekindled.id("textures/gui/golem.png");
    private static final int TEXT = 0xFFDDDDDD;
    private static final int LIT = 0xFFFDFDFD;
    private static final int DIM = 0xFF666666;
    private static final int THREATS = 9;
    private static final int[] GUARD_COLOURS = {0xFFFFCCCC, 0xFFFFFFCC, 0xFFCCCCFF, 0xFFCCFFCC};
    private static final String[] GUARD_LABELS = {"monsters", "animals", "players", "creepers"};
    private final int threat;

    public GolemScreen(GolemMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        Golem golem = menu.golem();
        this.threat = golem != null && golem.advanced() && golem.getRandom().nextInt(4) == 0
                ? golem.getRandom().nextInt(THREATS) : -1;
    }

    private boolean hasInventory() {
        return GolemParts.hasInventory(menu.core());
    }

    private static boolean inside(double x, double y, int left, int top, int width, int height) {
        return x >= left && y >= top && x < left + width && y < top + height;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        Golem golem = menu.golem();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(PANEL, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (golem == null) {
            return;
        }
        int core = menu.core();
        if (hasInventory()) {
            filterBacks(graphics, golem);
        }
        if (core == GolemParts.GUARD && golem.upgradeAmount(GolemParts.ORDER) > 0) {
            boolean[] on = {golem.attacksHostiles(), golem.attacksAnimals(), golem.attacksPlayers(),
                    golem.attacksCreepers()};
            for (int row = 0; row < 4; row++) {
                box(graphics, 104, 5 + 16 * row, on[row]);
                graphics.drawString(font, Component.translatable("gui.thaumicrekindled.golem." + GUARD_LABELS[row]),
                        leftPos + 122, topPos + 6 + 16 * row, GUARD_COLOURS[row], false);
            }
        }
        if (core == GolemParts.FILL) {
            boolean precise = !golem.toggle(Golem.TOGGLE_FIRST);
            box(graphics, 62, 54, precise);
            small(graphics, Component.translatable(precise ? "gui.thaumicrekindled.golem.precise" : "gui.thaumicrekindled.golem.any"),
                    66, 48, LIT, true);
        }
        if (core == GolemParts.USE) {
            String[][] labels = {{"block", "empty"}, {"right_click", "left_click"}, {"standing", "sneaking"}};
            for (int row = 0; row < 3; row++) {
                boolean first = !golem.toggle(row);
                box(graphics, 42, 40 + row * 10, first);
                small(graphics, Component.translatable("gui.thaumicrekindled.golem." + labels[row][first ? 0 : 1]), 53,
                        42 + row * 10, LIT, false);
            }
        }
        if (golem.upgradeAmount(GolemParts.ENTROPY) > 0 && GolemParts.canSort(core)) {
            int x = core == GolemParts.SORTING ? 66 : 180;
            int y = core == GolemParts.SORTING ? 12 : 0;
            boolean[] on = {golem.toggle(Golem.ORE_DICTIONARY), golem.toggle(Golem.IGNORE_DAMAGE),
                    golem.toggle(Golem.IGNORE_NBT)};
            String[] labels = {"tags", "ignore_damage", "ignore_components"};
            for (int row = 0; row < 3; row++) {
                box(graphics, x, 24 + y + row * 10, on[row]);
                small(graphics, Component.translatable("gui.thaumicrekindled.golem." + labels[row]), x + 10,
                        26 + y + row * 10, on[row] ? LIT : DIM, false);
            }
        }
        RenderSystem.disableBlend();
        drawGolem(graphics, golem, mouseX, mouseY);
    }

    // original renderToolTip: a liquid core's filter shows only the fluid's name
    @Override
    protected void renderTooltip(GuiGraphics graphics, int x, int y) {
        if (menu.core() == GolemParts.LIQUID && hoveredSlot instanceof GolemMenu.FilterSlot
                && hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
            FluidStack fluid = FluidUtil.getFluidContained(hoveredSlot.getItem()).orElse(FluidStack.EMPTY);
            if (!fluid.isEmpty()) {
                graphics.renderTooltip(font, fluid.getHoverName(), x, y);
            }
            return;
        }
        super.renderTooltip(graphics, x, y);
    }

    private void filterBacks(GuiGraphics graphics, Golem golem) {
        int slots = menu.filterSlots();
        int typeRow = golem.golemType().ordinal() * 24;
        for (int index = 0; index < Math.min(GolemMenu.SHOWN, slots); index++) {
            int x = leftPos + 96 + index / 2 * 28;
            int y = topPos + 12 + index % 2 * 31;
            graphics.blit(PANEL, x, y, 184, typeRow, 24, 24);
            if (golem.upgradeAmount(GolemParts.ORDER) > 0) {
                graphics.blit(PANEL, x, y - 8, 72, 168, 24, 12);
                int colour = golem.colour(index + menu.scroll * GolemMenu.SHOWN);
                if (colour > -1) {
                    int rgb = DyeColor.byId(colour).getFireworkColor();
                    graphics.setColor((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F,
                            1.0F);
                    graphics.blit(PANEL, x + 9, y - 5, 0, 176, 6, 6);
                    graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                }
            }
            if (menu.core() == GolemParts.LIQUID) {
                fluidUnder(graphics, menu.slots.get(index).getItem(), x + 4, y + 4);
            }
        }
        if (slots > GolemMenu.SHOWN) {
            graphics.blit(PANEL, leftPos + 111, topPos + 68, 0, menu.scroll > 0 ? 200 : 208, 24, 8);
            graphics.blit(PANEL, leftPos + 135, topPos + 68, 24, menu.scroll < menu.maxScroll ? 200 : 208, 24, 8);
        }
    }

    private void fluidUnder(GuiGraphics graphics, ItemStack stack, int x, int y) {
        FluidStack fluid = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
        if (fluid.isEmpty()) {
            return;
        }
        IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(look.getStillTexture(fluid));
        int tint = look.getTintColor(fluid);
        graphics.blit(x, y, 0, 16, 16, sprite, (tint >> 16 & 255) / 255.0F, (tint >> 8 & 255) / 255.0F,
                (tint & 255) / 255.0F, 1.0F);
    }

    private void box(GuiGraphics graphics, int x, int y, boolean ticked) {
        graphics.blit(PANEL, leftPos + x, topPos + y, 8, 168, 8, 8);
        if (ticked) {
            graphics.blit(PANEL, leftPos + x, topPos + y, 8, 176, 8, 8);
        }
    }

    private void small(GuiGraphics graphics, Component text, int x, int y, int colour, boolean centred) {
        graphics.pose().pushPose();
        graphics.pose().translate(leftPos + x, topPos + y, 0.0F);
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        graphics.drawString(font, text, centred ? -font.width(text) / 2 : 0, 0, colour, false);
        graphics.pose().popPose();
    }

    private void drawGolem(GuiGraphics graphics, Golem golem, int mouseX, int mouseY) {
        float bodyYaw = golem.yBodyRot;
        float yaw = golem.getYRot();
        float pitch = golem.getXRot();
        float headOld = golem.yHeadRotO;
        float head = golem.yHeadRot;
        golem.yBodyRot = -20.0F + 180.0F;
        golem.setYRot(180.0F);
        golem.setXRot(0.0F);
        golem.yHeadRotO = -5.0F + 180.0F;
        golem.yHeadRot = -5.0F + 180.0F;
        Quaternionf facing = new Quaternionf().rotateZ(Mth.PI);
        InventoryScreen.renderEntityInInventory(graphics, leftPos + 51, topPos + 75, 30.0F,
                new Vector3f(0.0F, 0.0F, 0.0F), facing, null, golem);
        golem.yBodyRot = bodyYaw;
        golem.setYRot(yaw);
        golem.setXRot(pitch);
        golem.yHeadRotO = headOld;
        golem.yHeadRot = head;
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.pose().pushPose();
        graphics.pose().scale(0.5F, 0.5F, 1.0F);
        String key = threat >= 0 ? "gui.thaumicrekindled.golem.threat." + threat : "gui.thaumicrekindled.golem.blurb." + menu.core();
        graphics.drawWordWrap(font, Component.translatable(key), 80, 22, 110, TEXT);
        if (menu.maxScroll > 0) {
            graphics.drawString(font, (menu.scroll + 1) + "/" + (menu.maxScroll + 1), 323, 140, TEXT, false);
        }
        graphics.pose().popPose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        Golem golem = menu.golem();
        // original names the colour above the panel, but only for a golem with the entropy upgrade
        if (golem != null && hasInventory() && golem.upgradeAmount(GolemParts.ENTROPY) > 0) {
            for (int index = 0; index < Math.min(GolemMenu.SHOWN, menu.filterSlots()); index++) {
                if (inside(mouseX, mouseY, leftPos + 96 + index / 2 * 28, topPos + 4 + index % 2 * 31, 24, 12)) {
                    int colour = golem.colour(index + menu.scroll * GolemMenu.SHOWN);
                    Component name = colour >= 0
                            ? Component.translatable("color.minecraft." + DyeColor.byId(colour).getName())
                            : Component.translatable("gui.thaumicrekindled.golem.any_colour");
                    graphics.drawString(font, name, leftPos + 133 - font.width(name) / 2, topPos - 6, 0xFFFDFDFD);
                }
            }
        }
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean used = super.mouseClicked(mouseX, mouseY, button);
        Golem golem = menu.golem();
        if (golem == null) {
            return used;
        }
        int slots = menu.filterSlots();
        int core = menu.core();
        if (hasInventory()) {
            for (int index = 0; index < Math.min(GolemMenu.SHOWN, slots); index++) {
                if (golem.upgradeAmount(GolemParts.ORDER) > 0) {
                    int left = leftPos + 96 + index / 2 * 28;
                    int top = topPos + 4 + index % 2 * 31;
                    int filter = index + menu.scroll * GolemMenu.SHOWN;
                    if (inside(mouseX, mouseY, left, top, 8, 12)) {
                        return press(filter);
                    }
                    if (inside(mouseX, mouseY, left + 16, top, 8, 12)) {
                        return press(filter + slots);
                    }
                }
            }
            if (slots > GolemMenu.SHOWN) {
                if (inside(mouseX, mouseY, leftPos + 111, topPos + 68, 24, 8) && menu.scroll > 0) {
                    menu.scroll--;
                    return press(GolemMenu.SCROLL_BACK);
                }
                if (inside(mouseX, mouseY, leftPos + 135, topPos + 68, 24, 8) && menu.scroll < menu.maxScroll) {
                    menu.scroll++;
                    return press(GolemMenu.SCROLL_ON);
                }
            }
        }
        if (core == GolemParts.GUARD) {
            for (int row = 0; row < 4; row++) {
                if (inside(mouseX, mouseY, leftPos + 104, topPos + 5 + 16 * row, 8, 8)) {
                    return press(GolemMenu.FIRST_TOGGLE + 1 + row);
                }
            }
        }
        if (core == GolemParts.FILL && inside(mouseX, mouseY, leftPos + 62, topPos + 54, 8, 8)) {
            return press(GolemMenu.FIRST_TOGGLE);
        }
        if (core == GolemParts.USE) {
            for (int row = 0; row < 3; row++) {
                if (inside(mouseX, mouseY, leftPos + 42, topPos + 40 + row * 10, 8, 8)) {
                    return press(GolemMenu.FIRST_TOGGLE + row);
                }
            }
        }
        if (golem.upgradeAmount(GolemParts.ENTROPY) > 0 && GolemParts.canSort(core)) {
            int x = core == GolemParts.SORTING ? 66 : 180;
            int y = core == GolemParts.SORTING ? 12 : 0;
            for (int row = 0; row < 3; row++) {
                if (inside(mouseX, mouseY, leftPos + x, topPos + 24 + row * 10 + y, 64, 8)) {
                    return press(GolemMenu.FIRST_TOGGLE + 5 + row);
                }
            }
        }
        return used;
    }

    private boolean press(int button) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        }
        return true;
    }
}
