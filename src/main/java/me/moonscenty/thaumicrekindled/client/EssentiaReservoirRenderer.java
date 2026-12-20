package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.EssentiaReservoirBlock;
import me.moonscenty.thaumicrekindled.block.entity.EssentiaReservoirBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

// original TileEssentiaReservoirRenderer: the cage turned to its open face, and the essentia inside
public class EssentiaReservoirRenderer implements BlockEntityRenderer<EssentiaReservoirBlockEntity> {
    private static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/essentia_reservoir.png");
    private static final ResourceLocation LIQUID = ThaumicRekindled.id("block/legacy/animatedglow");
    private static final LegacyCached<LegacyMesh> MESH = LegacyCached.flippedMesh(LegacyAssets.RESERVOIR_MESH);
    private static final float LOW = 3.0F / 16.0F;
    private static final float HIGH = 13.0F / 16.0F;
    private static final float DEPTH = 10.0F / 16.0F;
    private static final int GLOW = LightTexture.pack(12, 0);

    public EssentiaReservoirRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EssentiaReservoirBlockEntity reservoir, float partial, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        LegacyMesh mesh = MESH.get();
        if (mesh != null) {
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            turn(pose, reservoir.getBlockState().getValue(EssentiaReservoirBlock.FACING));
            pose.translate(0.0F, 0.0F, -0.5F);
            mesh.render(pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), -1, light, overlay);
            pose.popPose();
        }
        if (reservoir.showing() && reservoir.total() > 0) {
            liquid(reservoir, pose, buffers);
        }
    }

    static void turn(PoseStack pose, Direction facing) {
        switch (facing) {
            case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case UP -> pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            case SOUTH -> pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            case WEST -> pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
            case NORTH -> {
            }
        }
    }

    private static void liquid(EssentiaReservoirBlockEntity reservoir, PoseStack pose, MultiBufferSource buffers) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(LIQUID);
        float top = LOW + DEPTH * reservoir.total() / EssentiaReservoirBlockEntity.CAPACITY;
        int colour = (int) (0.9F * 255) << 24 | channel(reservoir.red()) << 16 | channel(reservoir.green()) << 8
                | channel(reservoir.blue());
        VertexConsumer buffer = buffers.getBuffer(Sheets.translucentCullBlockSheet());
        PoseStack.Pose last = pose.last();
        float[][][] faces = {
            {{LOW, top, LOW}, {LOW, top, HIGH}, {HIGH, top, HIGH}, {HIGH, top, LOW}},
            {{LOW, LOW, LOW}, {HIGH, LOW, LOW}, {HIGH, LOW, HIGH}, {LOW, LOW, HIGH}},
            {{LOW, LOW, LOW}, {LOW, top, LOW}, {HIGH, top, LOW}, {HIGH, LOW, LOW}},
            {{HIGH, LOW, HIGH}, {HIGH, top, HIGH}, {LOW, top, HIGH}, {LOW, LOW, HIGH}},
            {{LOW, LOW, HIGH}, {LOW, top, HIGH}, {LOW, top, LOW}, {LOW, LOW, LOW}},
            {{HIGH, LOW, LOW}, {HIGH, top, LOW}, {HIGH, top, HIGH}, {HIGH, LOW, HIGH}}};
        Direction[] normals = {Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST,
            Direction.EAST};
        float[][] uv = {{sprite.getU0(), sprite.getV1()}, {sprite.getU0(), sprite.getV0()},
            {sprite.getU1(), sprite.getV0()}, {sprite.getU1(), sprite.getV1()}};
        Matrix4f matrix = last.pose();
        for (int face = 0; face < faces.length; face++) {
            Direction normal = normals[face];
            for (int corner = 0; corner < 4; corner++) {
                float[] at = faces[face][corner];
                buffer.addVertex(matrix, at[0], at[1], at[2]).setColor(colour).setUv(uv[corner][0], uv[corner][1])
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(GLOW)
                        .setNormal(last, normal.getStepX(), normal.getStepY(), normal.getStepZ());
            }
        }
    }

    private static int channel(float value) {
        return Math.clamp((int) (value * 255.0F), 0, 255);
    }
}
