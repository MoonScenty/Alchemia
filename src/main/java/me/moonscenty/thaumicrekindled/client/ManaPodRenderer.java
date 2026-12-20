package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlock;
import me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

// original TileManaPodRenderer: the pod, greening toward its aspect as it ripens, and a glowing core inside
public class ManaPodRenderer implements BlockEntityRenderer<ManaPodBlockEntity> {
    private static final ResourceLocation GLOW = ThaumicRekindled.id("textures/entity/mana_pod_glow.png");
    private static final ResourceLocation POD = ThaumicRekindled.id("textures/entity/mana_pod.png");
    private static final float[] UNRIPE = {0.14509805F, 0.6156863F, 0.45882353F};

    private static final LegacyCached<ModelPart[]> PARTS = LegacyCached.fields(LegacyAssets.MANA_POD, "pod0", "pod2");

    public ManaPodRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ManaPodBlockEntity pod, float partial, PoseStack pose, MultiBufferSource buffers, int light,
            int overlay) {
        int age = pod.getBlockState().getValue(ManaPodBlock.AGE);
        ModelPart[] parts = PARTS.get();
        if (age <= 1 || parts == null) {
            return;
        }
        float red = UNRIPE[0];
        float green = UNRIPE[1];
        float blue = UNRIPE[2];
        if (pod.aspect() != null) {
            int colour = pod.aspect().value().color();
            float ar = FastColor.ARGB32.red(colour) / 255.0F;
            float ag = FastColor.ARGB32.green(colour) / 255.0F;
            float ab = FastColor.ARGB32.blue(colour) / 255.0F;
            float m = age - 2;
            red = age == ManaPodBlock.RIPE ? ar : (red + ar * m) / (m + 1.0F);
            green = age == ManaPodBlock.RIPE ? ag : (green + ag * m) / (m + 1.0F);
            blue = age == ManaPodBlock.RIPE ? ab : (blue + ab * m) / (m + 1.0F);
        }

        pose.pushPose();
        pose.translate(0.5, 0.75, 0.5);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        if (age > 2) {
            int ticks = Minecraft.getInstance().player == null ? 0 : Minecraft.getInstance().player.tickCount;
            float wave = Mth.sin((ticks + pod.hashCode() % 100) / 8.0F);
            float scale = wave * 0.1F + 0.9F;
            int glow = Math.min(15, (age * 10 + (int) (150.0F * scale)) / 16);
            // original setLightmapTextureCoords(j, 0): no sky light, and it stays set for the body drawn next
            light = LightTexture.pack(glow, 0);
            pose.pushPose();
            pose.translate(0.0, 0.1, 0.0);
            float size = 0.125F * age * scale;
            pose.scale(size, size, size);
            parts[0].render(pose, buffers.getBuffer(RenderType.entityTranslucent(GLOW)), light, overlay);
            pose.popPose();
        }
        float size = 0.15F * age;
        pose.scale(size, size, size);
        int colour = FastColor.ARGB32.colorFromFloat(0.9F, red, green, blue);
        parts[1].render(pose, buffers.getBuffer(RenderType.entityTranslucent(POD)), light, overlay, colour);
        pose.popPose();
    }
}
