package me.moonscenty.alchemia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import com.mojang.math.Axis;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.block.entity.InfusionMatrixBlockEntity;
import me.moonscenty.alchemia.client.legacy.LegacyAssets;
import me.moonscenty.alchemia.client.legacy.LegacyCached;
import me.moonscenty.alchemia.client.legacy.LegacyRenderTypes;
import me.moonscenty.alchemia.client.legacy.model.LegacyMesh;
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
import net.minecraft.world.phys.AABB;

public class InfusionMatrixRenderer implements BlockEntityRenderer<InfusionMatrixBlockEntity> {
    // mesh leans to its south-east; these turns are counter-clockwise, unlike blockstate rotation
    private static final float[][] PILLARS = {
            {1, -2, -1, 270},
            {1, -2, 1, 180},
            {-1, -2, 1, 90},
            {-1, -2, -1, 0},
    };

    private static final float OUT = 0.25F;
    private static final float SMALL = 0.45F;
    private static final float TIP_X = 35.0F, TIP_Z = 45.0F;
    private static final float[] WANDERS_IN = {15.0F, 14.0F, 13.0F};

    private static final ResourceLocation STONE_TEXTURE = Alchemia.id("textures/entity/infusion_matrix.png");
    private static final ResourceLocation PILLAR_TEXTURE = Alchemia.id("textures/entity/arcane_pillar.png");
    private static final float GLOW_R = 0.8F, GLOW_G = 0.1F, GLOW_B = 1.0F;

    private static final LegacyCached<ModelPart> STONE = LegacyCached.field(LegacyAssets.INFUSER, "cube");
    private static final LegacyCached<ModelPart> GLOW = LegacyCached.field(LegacyAssets.INFUSER_GLOW, "cube");
    private static final LegacyCached<LegacyMesh> PILLAR = LegacyCached.mesh(LegacyAssets.PILLAR_MESH);

    public InfusionMatrixRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(InfusionMatrixBlockEntity matrix, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        LegacyMesh pillarMesh = PILLAR.get();
        if (matrix.getLevel() == null || pillarMesh == null) {
            return;
        }
        var viewer = Minecraft.getInstance().player;
        float ticks = (viewer == null ? 0 : viewer.tickCount) + partial;
        if (matrix.awake()) {
            for (float[] corner : PILLARS) {
                pose.pushPose();
                pose.translate(corner[0] + 0.5, corner[1], corner[2] + 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(corner[3]));
                pose.translate(-0.5, 0.0, -0.5);
                // mesh is modelled from the block's corner, two blocks tall
                pillarMesh.render(pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(PILLAR_TEXTURE)),
                        0xFFFFFFFF, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(ticks % 360.0F * matrix.startUp()));
        pose.mulPose(Axis.XP.rotationDegrees(TIP_X * matrix.startUp()));
        pose.mulPose(Axis.ZP.rotationDegrees(TIP_Z * matrix.startUp()));
        float shake = Math.min(6.0F, 1.0F + matrix.instability() * 0.66F * Math.min(matrix.craftCount(), 50) / 50.0F);
        drawStones(pose, buffers, ticks, matrix.awake(), matrix.startUp(), shake, light);
        pose.popPose();
        if (matrix.busy() && matrix.awake()) {
            drawHalo(pose, buffers, matrix.craftCount());
        }
    }

    // original renderInfusionMatrix: the item is the same eight stones, at rest
    public static void drawItem(PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        drawStones(pose, buffers, 0.0F, false, 0.0F, 1.0F, light);
        pose.popPose();
    }

    private static void drawStones(PoseStack pose, MultiBufferSource buffers, float ticks, boolean active,
            float startUp, float shake, int light) {
        ModelPart stone = STONE.get();
        ModelPart glow = GLOW.get();
        if (stone == null) {
            return;
        }
        for (int pass = 0; pass < (active && glow != null ? 2 : 1); pass++) {
            for (int east = 0; east < 2; east++) {
                for (int up = 0; up < 2; up++) {
                    for (int south = 0; south < 2; south++) {
                        pose.pushPose();
                        pose.translate(
                                wander(ticks, east, 0, active, startUp, shake) + (east == 0 ? -OUT : OUT),
                                wander(ticks, up, 1, active, startUp, shake) + (up == 0 ? -OUT : OUT),
                                wander(ticks, south, 2, active, startUp, shake) + (south == 0 ? -OUT : OUT));
                        if (east > 0) {
                            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
                        }
                        if (up > 0) {
                            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
                        }
                        if (south > 0) {
                            pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
                        }
                        pose.scale(SMALL, SMALL, SMALL);
                        if (pass == 0) {
                            stone.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(STONE_TEXTURE)),
                                    light, OverlayTexture.NO_OVERLAY);
                        } else {
                            glow.render(pose, buffers.getBuffer(LegacyRenderTypes.glow(STONE_TEXTURE)),
                                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                                    glow(ticks, east, up, south, startUp));
                        }
                        pose.popPose();
                    }
                }
            }
        }
    }

    private static int glow(float ticks, int east, int up, int south, float startUp) {
        float strength = (Mth.sin((ticks + east * 2 + up * 3 + south * 4) / 4.0F) * 0.1F + 0.2F) * startUp;
        return FastColor.ARGB32.colorFromFloat(strength, GLOW_R, GLOW_G, GLOW_B);
    }

    private static float wander(float ticks, int which, int axis, boolean active, float startUp, float shake) {
        return !active ? 0.0F
                : Mth.sin((ticks + which * 10.0F) / (WANDERS_IN[axis] - shake / 2.0F)) * 0.01F * startUp * shake;
    }

    // original drawHalo: rays from the middle, longer as the craft goes on
    private static void drawHalo(PoseStack pose, MultiBufferSource buffers, int count) {
        float grown = Math.min(count, 50) / 50.0F;
        if (grown <= 0.0F) {
            return;
        }
        int rays = Minecraft.getInstance().options.graphicsMode().get() == GraphicsStatus.FAST ? 10 : 20;
        java.util.Random random = new java.util.Random(245L);
        VertexConsumer buffer = buffers.getBuffer(RenderType.dragonRays());
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        for (int ray = 0; ray < rays; ray++) {
            pose.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            pose.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
            pose.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
            pose.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + count / 500.0F * 360.0F));
            float length = (random.nextFloat() * 20.0F + 5.0F) * grown / 20.0F;
            float width = (random.nextFloat() * 2.0F + 1.0F) * grown / 20.0F;
            Matrix4f at = pose.last().pose();
            float side = 0.866F * width;
            ray(buffer, at, -side, length, -0.5F * width, side, length, -0.5F * width);
            ray(buffer, at, side, length, -0.5F * width, 0.0F, length, width);
            ray(buffer, at, 0.0F, length, width, -side, length, -0.5F * width);
        }
        pose.popPose();
    }

    private static void ray(VertexConsumer buffer, Matrix4f at, float x1, float y1, float z1, float x2, float y2,
            float z2) {
        buffer.addVertex(at, 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, 255);
        buffer.addVertex(at, x1, y1, z1).setColor(0xCC, 0x00, 0xFF, 0);
        buffer.addVertex(at, x2, y2, z2).setColor(0xCC, 0x00, 0xFF, 0);
    }

    // covers the pillars below too, or they get culled at some angles
    @Override
    public AABB getRenderBoundingBox(InfusionMatrixBlockEntity matrix) {
        return new AABB(matrix.getBlockPos()).inflate(2.0, 3.0, 2.0);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
