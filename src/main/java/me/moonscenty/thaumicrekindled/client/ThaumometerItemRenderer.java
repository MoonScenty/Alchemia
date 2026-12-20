package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.research.ScanTarget;
import me.moonscenty.thaumicrekindled.research.Scanning;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// original ItemThaumometerRenderer: in first person the screen shows what is aimed at
public class ThaumometerItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ThaumometerItemRenderer INSTANCE = new ThaumometerItemRenderer();

    private ThaumometerItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        Minecraft client = Minecraft.getInstance();
        ItemRenderer items = client.getItemRenderer();
        BakedModel model = items.getModel(stack, client.level, client.player, 0);
        items.renderModelLists(model, stack, light, overlay, pose,
                ItemRenderer.getFoilBufferDirect(buffers, Sheets.translucentItemSheet(), true, stack.hasFoil()));
        LocalPlayer player = client.player;
        if (player == null || !context.firstPerson() || !client.options.getCameraType().isFirstPerson()) {
            return;
        }
        pose.pushPose();
        LegacyScannerModel.toModelSpace(pose);
        pose.translate(0.0F, 0.11F, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
        pose.translate(0.0F, 0.0F, -0.01F);
        screen(pose, buffers, client.font, player);
        pose.popPose();
    }

    private static int glow(LocalPlayer player, int offset) {
        return (int) (190.0F + Mth.sin(offset + player.tickCount - player.getRandom().nextInt(2)) * 10.0F + 10.0F);
    }

    private static void screen(PoseStack pose, MultiBufferSource buffers, Font font, LocalPlayer player) {
        ScanTarget target = Scanning.lookingAt(player).orElse(null);
        if (target == null) {
            return;
        }
        boolean read = !Scanning.hasAnythingToTeach(player, target);
        AspectList aspects = read ? target.aspects() : null;
        Component text = target.displayName();
        if (target instanceof ScanTarget.OfNode(var node)) {
            text = node.getBlockState().getBlock().getName();
            if (read) {
                aspects = node.aspects();
                pose.pushPose();
                pose.scale(0.004F, 0.004F, 0.004F);
                Component kind = target.displayName();
                font.drawInBatch(kind, -font.width(kind) / 2.0F, -40, 0xEEAD16, false, pose.last().pose(), buffers,
                        Font.DisplayMode.NORMAL, 0, glow(player, 0));
                pose.popPose();
            }
        }
        if (aspects != null) {
            int posX = 0;
            int posY = 0;
            int left = aspects.size();
            int baseX = Math.min(5, left) * 8;
            for (Holder<Aspect> aspect : aspects.sortedByName()) {
                pose.pushPose();
                pose.scale(0.0075F, 0.0075F, 0.0075F);
                tag(pose, buffers, font, -baseX + posX * 16, -8 + posY * 16, aspect, aspects.get(aspect),
                        glow(player, posX));
                pose.popPose();
                if (++posX >= 5 - posY) {
                    posX = 0;
                    posY++;
                    left -= 5 - posY;
                    baseX = Math.min(5 - posY, left) * 8;
                }
            }
        }
        pose.pushPose();
        pose.translate(0.0F, -0.25F, 0.0F);
        int wide = font.width(text);
        float scale = 0.005F;
        if (wide > 90) {
            scale -= 2.5E-5F * (wide - 90);
        }
        pose.scale(scale, scale, scale);
        font.drawInBatch(text, -wide / 2.0F, 0, 0xFFFFFF, false, pose.last().pose(), buffers,
                Font.DisplayMode.NORMAL, 0, glow(player, 0));
        pose.popPose();
    }

    // original UtilsFX.drawTag with additive blend: a tinted icon and its amount, no outline
    private static void tag(PoseStack pose, MultiBufferSource buffers, Font font, int x, int y, Holder<Aspect> aspect,
            int amount, int light) {
        int colour = aspect.value().color();
        int red = (colour >> 16) & 0xFF;
        int green = (colour >> 8) & 0xFF;
        int blue = colour & 0xFF;
        VertexConsumer quad = buffers.getBuffer(RenderType.text(aspect.value().icon()));
        var matrix = pose.last().pose();
        quad.addVertex(matrix, x, y + 16, 0).setColor(red, green, blue, 255).setUv(0, 1).setLight(light);
        quad.addVertex(matrix, x + 16, y + 16, 0).setColor(red, green, blue, 255).setUv(1, 1).setLight(light);
        quad.addVertex(matrix, x + 16, y, 0).setColor(red, green, blue, 255).setUv(1, 0).setLight(light);
        quad.addVertex(matrix, x, y, 0).setColor(red, green, blue, 255).setUv(0, 0).setLight(light);
        if (amount > 0) {
            pose.pushPose();
            pose.scale(0.5F, 0.5F, 0.5F);
            pose.translate(0.0F, 0.0F, -0.01F);
            String said = String.valueOf(amount);
            font.drawInBatch(said, 32 - font.width(said) + x * 2, 32 - font.lineHeight + y * 2, 0xFFFFFF, false,
                    pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
            pose.popPose();
        }
    }
}
