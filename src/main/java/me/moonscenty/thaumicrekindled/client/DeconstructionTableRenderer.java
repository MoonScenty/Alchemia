package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.entity.DeconstructionTableBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyModels;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyModelBaker;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

// original TileDeconstructionTableRenderer: the workbench model, a thaumometer, the item and the primal read
public class DeconstructionTableRenderer implements BlockEntityRenderer<DeconstructionTableBlockEntity> {
    public static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/deconstruction_table.png");
    private static final LegacyCached<ModelPart[]> PARTS = new LegacyCached<>(() -> LegacyModels.get(
            LegacyAssets.WORKBENCH).map(read -> LegacyModelBaker.fields(read, "Top", "Base", "Leg1", "Leg2", "Leg3",
            "Leg4")).orElse(null));

    private ItemStack thaumometer = ItemStack.EMPTY;

    public DeconstructionTableRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void drawTable(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        drawTable(pose, buffers, TEXTURE, light, overlay);
    }

    // original ModelArcaneWorkbench, shared by the worktable and the focal manipulator
    public static void drawTable(PoseStack pose, MultiBufferSource buffers, ResourceLocation texture, int light,
            int overlay) {
        ModelPart[] parts = PARTS.get();
        if (parts == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 1.0F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
        for (ModelPart part : parts) {
            part.render(pose, buffer, light, overlay);
        }
        pose.popPose();
    }

    @Override
    public void render(DeconstructionTableBlockEntity table, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        drawTable(pose, buffers, light, overlay);
        Minecraft client = Minecraft.getInstance();
        if (thaumometer.isEmpty()) {
            thaumometer = new ItemStack(ModItems.THAUMOMETER.get());
        }
        pose.pushPose();
        pose.translate(0.5F, 0.92F, 0.5F);
        pose.scale(0.8F, 0.8F, 0.8F);
        client.getItemRenderer().renderStatic(thaumometer, ItemDisplayContext.GROUND, light, overlay, pose, buffers,
                table.getLevel(), 0);
        pose.popPose();

        float ticks = (client.player == null ? 0 : client.player.tickCount) + partialTick;
        ItemStack held = table.shown();
        if (!held.isEmpty()) {
            // the original's dropped-item bob and turn, from a hover start that itself drifts
            float start = Mth.sin(ticks / 14.0F) * 0.2F + 0.2F;
            pose.pushPose();
            pose.translate(0.5F, 1.15F + Mth.sin(start) * 0.1F + 0.1F, 0.5F);
            pose.mulPose(Axis.YP.rotationDegrees(ticks % 360.0F + start * Mth.RAD_TO_DEG));
            ItemStack one = held.copyWithCount(1);
            client.getItemRenderer().renderStatic(one, ItemDisplayContext.GROUND, light, overlay, pose, buffers,
                    table.getLevel(), 0);
            pose.popPose();
        }

        Holder<Aspect> aspect = table.aspect();
        if (aspect != null) {
            pose.pushPose();
            pose.translate(0.5F, 1.081F, 0.5F);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(ticks % 360.0F));
            pose.scale(0.024F, 0.024F, 0.024F);
            VertexConsumer glow = buffers.getBuffer(LegacyRenderTypes.glowBothSides(aspect.value().icon()));
            Matrix4f matrix = pose.last().pose();
            int tint = aspect.value().color();
            corner(glow, matrix, -8.0F, -8.0F, 0.0F, 0.0F, tint);
            corner(glow, matrix, -8.0F, 8.0F, 0.0F, 1.0F, tint);
            corner(glow, matrix, 8.0F, 8.0F, 1.0F, 1.0F, tint);
            corner(glow, matrix, 8.0F, -8.0F, 1.0F, 0.0F, tint);
            pose.popPose();
        }
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, float x, float y, float u, float v, int tint) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(tint >> 16 & 0xFF, tint >> 8 & 0xFF, tint & 0xFF, 204)
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 0.0F, 1.0F);
    }
}
