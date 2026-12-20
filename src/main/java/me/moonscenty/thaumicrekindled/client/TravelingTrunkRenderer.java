package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;

public class TravelingTrunkRenderer extends MobRenderer<TravelingTrunk, TravelingTrunkModel> {
    static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/traveling_trunk.png");
    private static final ResourceLocation ANGRY = ThaumicRekindled.id("textures/entity/traveling_trunk_angry.png");
    // original squash with the hop factor left at rest
    private static final float SQUASH = 1.0F / 1.4F;

    public TravelingTrunkRenderer(EntityRendererProvider.Context context) {
        super(context, new TravelingTrunkModel(), 0.5F);
        addLayer(new Badge(this));
    }

    @Override
    public ResourceLocation getTextureLocation(TravelingTrunk trunk) {
        return trunk.anger() > 0 ? ANGRY : TEXTURE;
    }

    @Override
    protected void scale(TravelingTrunk trunk, PoseStack pose, float partial) {
        float size = trunk.upgrade() == GolemParts.EARTH ? 2.0F / 1.33F : 2.0F / 1.5F;
        pose.scale(SQUASH * size, 0.5F / SQUASH * size, SQUASH * size);
        pose.translate(-0.5F, 0.5F, -0.5F);
    }

    // the upgrade icon on the lock
    private static final class Badge extends RenderLayer<TravelingTrunk, TravelingTrunkModel> {
        Badge(RenderLayerParent<TravelingTrunk, TravelingTrunkModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, TravelingTrunk trunk,
                float limbSwing, float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            ModelPart knob = TravelingTrunkModel.knob();
            if (knob == null) {
                return;
            }
            int upgrade = trunk.upgrade();
            String name = upgrade < 0 ? "empty" : GolemParts.UPGRADE_NAMES[upgrade];
            TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                    .apply(ThaumicRekindled.id("item/golem_upgrade_" + name));
            VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
            pose.pushPose();
            pose.translate(knob.x / 16.0F, knob.y / 16.0F, knob.z / 16.0F);
            pose.mulPose(Axis.XP.rotation(knob.xRot));
            pose.translate(-0.075F, -0.115F, -0.94301F);
            pose.scale(0.15F, 0.15F, 0.15F);
            PoseStack.Pose last = pose.last();
            vertex(buffer, last, 0, 0, sprite.getU1(), sprite.getV1(), light);
            vertex(buffer, last, 1, 0, sprite.getU0(), sprite.getV1(), light);
            vertex(buffer, last, 1, 1, sprite.getU0(), sprite.getV0(), light);
            vertex(buffer, last, 0, 1, sprite.getU1(), sprite.getV0(), light);
            pose.popPose();
        }

        private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v,
                int light) {
            buffer.addVertex(pose, x, y, 0.0F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
        }
    }
}
