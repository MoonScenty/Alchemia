package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aura.visnet.NodeTransducerBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// TC4 TileNodeConverterRenderer: the stabilizer's mesh hung upside down, glowing by status
public class NodeTransducerRenderer implements BlockEntityRenderer<NodeTransducerBlockEntity> {
    private static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/node_converter.png");
    private static final ResourceLocation GLOW = ThaumicRekindled.id("textures/entity/node_converter_over.png");
    private static final LegacyCached<LegacyMesh> MESH = LegacyCached.flippedMesh(LegacyAssets.STABILIZER_MESH);

    public NodeTransducerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(NodeTransducerBlockEntity transducer, float partial, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        var viewer = Minecraft.getInstance().player;
        draw(pose, buffers, transducer.count(), transducer.status(), viewer == null ? 0 : viewer.tickCount, light,
                overlay, transducer.getLevel() != null);
    }

    static void draw(PoseStack pose, MultiBufferSource buffers, int count, int status, int ticks, int light,
            int overlay, boolean inWorld) {
        LegacyMesh mesh = MESH.get();
        if (mesh == null) {
            return;
        }
        int tint = switch (status) {
            case 2 -> 0xFFFF004C;
            case 1 -> 0xFFFF9919;
            default -> 0xFF7FFF7F;
        };
        float v = Math.min(NodeTransducerBlockEntity.SPARKS, Math.max(0, count)) / 137.0F;
        pose.pushPose();
        pose.translate(0.5F, 1.0F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        for (boolean glowing : new boolean[] {false, true}) {
            var buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(glowing ? GLOW : TEXTURE));
            int colour = glowing ? tint : -1;
            boolean shines = glowing && inWorld;
            mesh.render("lock", pose.last(), buffer, colour, shines ? shine(ticks, v) : light, overlay);
            for (int arm = 0; arm < 4; arm++) {
                pose.pushPose();
                pose.mulPose(Axis.ZP.rotationDegrees(90.0F * arm));
                pose.mulPose(Axis.YP.rotationDegrees(45.0F));
                pose.translate(0.0F, 0.0F, v);
                mesh.render("piston", pose.last(), buffer, colour, shines ? shine(ticks + arm * 5, v) : light,
                        overlay);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    private static int shine(int ticks, float v) {
        float scale = Mth.sin(ticks / 3.0F) * 0.1F + 0.9F;
        return Math.min(LightTexture.FULL_BLOCK, 50 + (int) (170.0F * v * 2.5F * scale));
    }
}
