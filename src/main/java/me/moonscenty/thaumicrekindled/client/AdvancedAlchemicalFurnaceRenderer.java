package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.AdvancedAlchemicalFurnaceBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;

// original TileAlchemyFurnaceAdvancedRenderer, transform for transform
public class AdvancedAlchemicalFurnaceRenderer implements BlockEntityRenderer<AdvancedAlchemicalFurnaceBlockEntity> {
    private static final ResourceLocation BASE = ThaumicRekindled.id("textures/entity/advanced_alchemical_furnace.png");
    private static final ResourceLocation BASE_ON = ThaumicRekindled.id("textures/entity/advanced_alchemical_furnace_on.png");
    private static final ResourceLocation TANK = ThaumicRekindled.id("textures/entity/advanced_alchemical_furnace_tank.png");
    private static final ResourceLocation TANK_ON =
            ThaumicRekindled.id("textures/entity/advanced_alchemical_furnace_tank_on.png");
    private static final ResourceLocation FLUX = ThaumicRekindled.id("block/flux_goo_still");
    private static final ResourceLocation METAL = ThaumicRekindled.id("block/advanced_alchemical_furnace");
    private static final ResourceLocation FIRE = ResourceLocation.withDefaultNamespace("block/fire_0");
    private static final LegacyCached<LegacyMesh> MESH = LegacyCached.flippedMesh(LegacyAssets.ADV_FURNACE_MESH);
    // original's tessellator brightness, which is a packed light value
    private static final int METAL_LIGHT = 150;
    private static final int FLUX_LIGHT = 190;
    private static final int FIRE_LIGHT = 220;

    public AdvancedAlchemicalFurnaceRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(AdvancedAlchemicalFurnaceBlockEntity furnace, float partial, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        LegacyMesh mesh = MESH.get();
        if (mesh == null) {
            return;
        }
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        TextureAtlasSprite flux = atlas.apply(FLUX);
        TextureAtlasSprite metal = atlas.apply(METAL);
        boolean hot = furnace.heat() > AdvancedAlchemicalFurnaceBlockEntity.GLOWS_ABOVE;
        int vis = furnace.vis();
        VertexConsumer quads = buffers.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));

        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        turn(pose, 90.0F, -1, 0, 0);
        mesh.render("Base", pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(hot ? BASE_ON : BASE)), -1,
                light, overlay);
        VertexConsumer tank = buffers.getBuffer(RenderType.entityCutoutNoCull(vis <= 0 ? TANK : TANK_ON));
        for (int a = 0; a < 4; a++) {
            pose.pushPose();
            turn(pose, 90.0F * a, 0, 0, 1);
            mesh.render("Tank", pose.last(), tank, -1, light, overlay);
            pose.popPose();
        }
        if (vis > 0) {
            pose.pushPose();
            pose.translate(0.5F, -0.5F, 1.1F);
            turn(pose, 180.0F, 0, 1, 0);
            quad(pose, quads, flux, FLUX_LIGHT, 0.0F);
            pose.popPose();
            float level = 1.0F - vis / (float) AdvancedAlchemicalFurnaceBlockEntity.MAX_VIS;
            for (int a = 0; a < 4; a++) {
                pose.pushPose();
                turn(pose, 90.0F * a, 0, 0, 1);
                turn(pose, 90.0F, -1, 0, 0);
                pose.translate(0.85F, -1.8F, -1.4F);
                pose.scale(0.3F, 0.6F, 1.0F);
                quad(pose, quads, metal, METAL_LIGHT, 0.0F);
                pose.translate(0.0F, 0.0F, -0.01F);
                quad(pose, quads, flux, FLUX_LIGHT, level);
                pose.popPose();
                pose.pushPose();
                turn(pose, 90.0F * a, 0, 0, -1);
                turn(pose, 90.0F, 1, 0, 0);
                pose.translate(1.15F, 1.8F, -1.4F);
                pose.scale(-0.3F, -0.6F, -1.0F);
                quad(pose, quads, metal, METAL_LIGHT, 0.0F);
                pose.translate(0.0F, 0.0F, 0.01F);
                quad(pose, quads, flux, FLUX_LIGHT, level);
                pose.popPose();
            }
        }
        if (hot) {
            TextureAtlasSprite fire = atlas.apply(FIRE);
            float burnt = 1.0F - Math.min(1.0F,
                    furnace.heat() / (float) AdvancedAlchemicalFurnaceBlockEntity.MAX_POWER);
            pose.translate(0.0F, 0.0F, 1.0F);
            for (int a = 0; a < 4; a++) {
                pose.pushPose();
                turn(pose, 90.0F * a, 0, 0, 1);
                turn(pose, 135.0F, 1, 0, 0);
                turn(pose, 180.0F, 0, 0, 1);
                pose.translate(-0.5F, 0.0F, -1.0F);
                quad(pose, quads, fire, FIRE_LIGHT, burnt);
                pose.translate(0.0F, 0.0F, 0.05F);
                quad(pose, quads, metal, METAL_LIGHT, 0.0F);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    private static void turn(PoseStack pose, float degrees, float x, float y, float z) {
        pose.mulPose(new Quaternionf().rotateAxis((float) Math.toRadians(degrees), x, y, z));
    }

    // original renderQuadCenteredFromIcon: a unit square whose lower edge rises to `from`
    private static void quad(PoseStack pose, VertexConsumer buffer, TextureAtlasSprite icon, int light, float from) {
        PoseStack.Pose last = pose.last();
        Matrix4f matrix = last.pose();
        corner(buffer, last, matrix, 0.0F, 1.0F, icon.getU1(), icon.getV1(), light);
        corner(buffer, last, matrix, 1.0F, 1.0F, icon.getU0(), icon.getV1(), light);
        corner(buffer, last, matrix, 1.0F, from, icon.getU0(), icon.getV0(), light);
        corner(buffer, last, matrix, 0.0F, from, icon.getU1(), icon.getV0(), light);
    }

    private static void corner(VertexConsumer buffer, PoseStack.Pose last, Matrix4f matrix, float x, float y, float u,
            float v, int light) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(last, 0.0F, 0.0F, 1.0F);
    }

    @Override
    public AABB getRenderBoundingBox(AdvancedAlchemicalFurnaceBlockEntity furnace) {
        return furnace.getRenderBoundingBox();
    }
}
