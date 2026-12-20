package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import org.joml.Matrix4f;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.NodeStabilizerBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

public class NodeStabilizerRenderer implements BlockEntityRenderer<NodeStabilizerBlockEntity> {
    private static final ResourceLocation BUBBLE = ThaumicRekindled.id("textures/entity/node_bubble.png");
    private static final ResourceLocation LEGACY_TEXTURE = ThaumicRekindled.id("textures/entity/node_stabilizer.png");
    private static final ResourceLocation LEGACY_GLOW = ThaumicRekindled.id("textures/entity/node_stabilizer_over.png");
    private static final int GLOW_DIM = 50;
    private static final int GLOW_RANGE = 170;

    private static final float SHELL = 0.9F;
    // original: an advanced stabilizer's arms glow red, and so does its bubble
    private static final int ADVANCED_GLOW = 0xFFFF3333;
    private static final int ADVANCED_BUBBLE = 0xFF4444;

    private final Minecraft client = Minecraft.getInstance();

    public NodeStabilizerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(NodeStabilizerBlockEntity stabilizer, float partialTick, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        float age = stabilizer.getLevel() == null ? 0 : stabilizer.getLevel().getGameTime() + partialTick;
        LegacyMesh legacy = MESH.get();
        boolean advanced = stabilizer.getBlockState().getBlock() instanceof me.moonscenty.thaumicrekindled.block.NodeStabilizerBlock
                block && block.lock() == 2;
        if (legacy != null) {
            renderLegacy(legacy, stabilizer.count(), age, advanced, pose, buffers, light, overlay);
        }
        if (stabilizer.count() > 0) {
            // original: the bubble over the held node, brightening as the grip closes
            float pulse = Mth.sin(age / 8.0F) * 0.1F + 0.5F;
            pose.pushPose();
            pose.translate(0.5F, 1.5F, 0.5F);
            pose.mulPose(client.getEntityRenderDispatcher().cameraOrientation());
            drawShell(pose, buffers, SHELL, (int) (stabilizer.count() / (float) NodeStabilizerBlockEntity.STROKE * pulse * 255),
                    advanced ? ADVANCED_BUBBLE : 0xFFFFFF);
            pose.popPose();
        }
    }

    private static final LegacyCached<LegacyMesh> MESH = LegacyCached.flippedMesh(LegacyAssets.STABILIZER_MESH);

    // mesh is modelled lying down
    private static void renderLegacy(LegacyMesh mesh, float count, float age, boolean advanced, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        int body = mesh.group("lock");
        int arm = mesh.group("piston");
        if (body < 0 || arm < 0) {
            return;
        }
        // original's grip counts to 37, an arm moving 1/100 block per count
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
        mesh.render(body, pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(LEGACY_TEXTURE)), -1, light,
                overlay);
        for (int index = 0; index < 4; index++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(90.0F * index));
            pose.mulPose(Axis.YP.rotationDegrees(45.0F));
            pose.translate(0.0F, 0.0F, count / 100.0F);
            mesh.render(arm, pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(LEGACY_TEXTURE)), -1,
                    light, overlay);
            float pulse = Mth.sin((age + index * 5) / 3.0F) * 0.1F + 0.9F;
            int glow = Math.min(LightTexture.FULL_BLOCK,
                    GLOW_DIM + (int) (GLOW_RANGE * (count / NodeStabilizerBlockEntity.STROKE) * pulse));
            mesh.render(arm, pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(LEGACY_GLOW)),
                    advanced ? ADVANCED_GLOW : -1, glow, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    private static void drawShell(PoseStack pose, MultiBufferSource buffers, float size, int alpha, int rgb) {
        VertexConsumer buffer = buffers.getBuffer(me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes.glow(BUBBLE));
        Matrix4f matrix = pose.last().pose();
        corner(buffer, pose, matrix, -size, -size, 0.0F, 1.0F, alpha, rgb);
        corner(buffer, pose, matrix, size, -size, 1.0F, 1.0F, alpha, rgb);
        corner(buffer, pose, matrix, size, size, 1.0F, 0.0F, alpha, rgb);
        corner(buffer, pose, matrix, -size, size, 0.0F, 0.0F, alpha, rgb);
    }

    private static void corner(VertexConsumer buffer, PoseStack pose, Matrix4f matrix, float x, float y,
            float u, float v, int alpha, int rgb) {
        buffer.addVertex(matrix, x, y, 0.0F)
                .setColor(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(pose.last(), 0.0F, 0.0F, 1.0F);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    // the bubble sits a block up, over the node
    @Override
    public AABB getRenderBoundingBox(NodeStabilizerBlockEntity stabilizer) {
        return stabilizer.renderBox();
    }
}
