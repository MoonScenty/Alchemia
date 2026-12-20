package me.moonscenty.thaumicrekindled.client;

import java.util.HashMap;
import java.util.Map;

import javax.annotation.Nullable;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.BannerBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyModels;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyModelBaker;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class BannerRenderer implements BlockEntityRenderer<BannerBlockEntity> {
    private static final ResourceLocation CULT = ThaumicRekindled.id("textures/entity/banner_cultist.png");
    private static final ResourceLocation BLANK = ThaumicRekindled.id("textures/entity/banner_blank.png");

    private static final LegacyCached<Map<String, ModelPart>> PARTS = new LegacyCached<>(() -> {
        Map<String, ModelPart> baked = new HashMap<>();
        LegacyModels.get(LegacyAssets.BANNER).ifPresent(model -> {
            for (String name : new String[] {"B1", "B2", "Beam", "Banner", "Pole"}) {
                baked.put(name, LegacyModelBaker.field(model, name));
            }
        });
        return baked;
    });

    public BannerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(BannerBlockEntity banner, float partial, PoseStack pose, MultiBufferSource buffers, int light,
            int overlay) {
        long time = banner.getLevel() == null ? 0 : banner.getLevel().getGameTime();
        float t = banner.getBlockPos().getX() * 7 + banner.getBlockPos().getY() * 9 + banner.getBlockPos().getZ() * 13
                + time + partial;
        pose.pushPose();
        pose.translate(0.5F, 1.5F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.mulPose(Axis.YP.rotationDegrees(banner.facing() * 360.0F / 16.0F));
        draw(pose, buffers, banner.isCult() && banner.aspect() == null, banner.colour(), banner.aspect(),
                banner.onWall(), t, light, overlay);
        pose.popPose();
    }

    // original ItemBannerRenderer: the same model with no facing, sway or wall
    public static void drawItem(ItemStack stack, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        boolean cult = stack.is(ModItems.CRIMSON_BANNER.get());
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.translate(-0.5F, -1.0F, -0.5F);
        pose.translate(0.5F, 1.5F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        draw(pose, buffers, cult, cult ? null : stack.getOrDefault(DataComponents.BASE_COLOR, DyeColor.WHITE),
                cult ? null : stack.get(ModDataComponents.ESSENTIA.get()), false, 0.0F, light, overlay);
        pose.popPose();
    }

    private static void draw(PoseStack pose, MultiBufferSource buffers, boolean cult, @Nullable DyeColor dye,
            @Nullable Holder<Aspect> aspect, boolean onWall, float t, int light, int overlay) {
        Map<String, ModelPart> parts = PARTS.get();
        if (parts.size() != 5) {
            return;
        }
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(cult ? CULT : BLANK));
        // original Utils.colors are the firework colours
        int colour = dye == null ? -1 : FastColor.ARGB32.opaque(dye.getFireworkColor());
        if (!onWall) {
            parts.get("Pole").render(pose, buffer, light, overlay);
        } else {
            pose.translate(0.0F, 1.0F, -0.4125F);
        }
        parts.get("Beam").render(pose, buffer, light, overlay);
        parts.get("B1").render(pose, buffer, light, overlay, colour);
        parts.get("B2").render(pose, buffer, light, overlay, colour);
        float wave = (0.005F + 0.005F * Mth.cos(t * Mth.PI * 0.02F)) * Mth.PI;
        ModelPart cloth = parts.get("Banner");
        cloth.xRot = wave;
        cloth.render(pose, buffer, light, overlay, colour);

        if (aspect != null) {
            pose.pushPose();
            pose.translate(0.0F, 0.0F, 0.05001F);
            pose.scale(0.0375F, 0.0375F, 0.0375F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            pose.mulPose(Axis.XP.rotationDegrees(-wave * Mth.RAD_TO_DEG * 2.0F));
            int tint = aspect.value().color();
            VertexConsumer icon = buffers.getBuffer(RenderType.entityTranslucent(aspect.value().icon()));
            Matrix4f matrix = pose.last().pose();
            corner(icon, matrix, -8.0F, 4.0F, 0.0F, 0.0F, tint);
            corner(icon, matrix, -8.0F, 20.0F, 0.0F, 1.0F, tint);
            corner(icon, matrix, 8.0F, 20.0F, 1.0F, 1.0F, tint);
            corner(icon, matrix, 8.0F, 4.0F, 1.0F, 0.0F, tint);
            pose.popPose();
        }
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, float x, float y, float u, float v, int tint) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(tint >> 16 & 0xFF, tint >> 8 & 0xFF, tint & 0xFF, 191)
                .setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 0.0F, 1.0F);
    }

    @Override
    public AABB getRenderBoundingBox(BannerBlockEntity banner) {
        return banner.getRenderBoundingBox();
    }
}
