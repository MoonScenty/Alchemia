package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class GolemRenderer extends MobRenderer<Golem, GolemModel> {
    private static final ResourceLocation DECORATION = ThaumicRekindled.id("textures/entity/golem/decoration.png");
    private static final ResourceLocation DAMAGE = ThaumicRekindled.id("textures/entity/golem/damage.png");

    public GolemRenderer(EntityRendererProvider.Context context) {
        super(context, new GolemModel(true), 0.25F);
        addLayer(new Fittings(this, context.getItemRenderer()));
        addLayer(new Accessories(this));
        addLayer(new Damage(this));
        addLayer(new Carried(this, context.getItemRenderer()));
        addLayer(new Rod(this, context.getItemRenderer()));
        addLayer(new Bucket(this));
    }

    @Override
    public ResourceLocation getTextureLocation(Golem golem) {
        return ThaumicRekindled.id("textures/entity/golem/" + golem.golemType().id() + ".png");
    }

    @Override
    protected void setupRotations(Golem golem, PoseStack pose, float bob, float bodyYaw, float partial,
            float scale) {
        super.setupRotations(golem, pose, bob, bodyYaw, partial, scale);
        if (golem.walkAnimation.speed(partial) >= 0.01F) {
            pose.mulPose(Axis.ZP.rotationDegrees(6.5F * GolemModel.triangle(golem.walkAnimation.position(partial)
                    + 6.0F, 13.0F)));
        }
    }

    /** The core on the chest and the upgrades along the shoulders. */
    private static final class Fittings extends RenderLayer<Golem, GolemModel> {
        private static final float UPGRADE_SHIFT = 0.08F;
        private final ItemRenderer items;

        Fittings(RenderLayerParent<Golem, GolemModel> parent, ItemRenderer items) {
            super(parent);
            this.items = items;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Golem golem, float limbSwing,
                float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            int core = golem.core();
            if (core > GolemParts.NO_CORE) {
                pose.pushPose();
                pose.mulPose(Axis.XP.rotationDegrees(180.0F));
                pose.translate(0.0875F, -0.96F, 0.15F + (golem.wears(GolemParts.PLATING) ? 0.03F : 0.0F));
                pose.scale(0.175F, 0.175F, 0.175F);
                pose.mulPose(Axis.YP.rotationDegrees(180.0F));
                // the original's 0.2 deep sprite, from our item model centred and 1/16 deep
                pose.translate(0.5F, 0.5F, -0.1F);
                pose.mulPose(Axis.YP.rotationDegrees(180.0F));
                pose.scale(1.0F, 1.0F, 3.2F);
                items.renderStatic(new ItemStack(ModItems.GOLEM_CORES.get(core).get()), ItemDisplayContext.NONE,
                        light, OverlayTexture.NO_OVERLAY, pose, buffers, golem.level(), golem.getId());
                pose.popPose();
            }
            int slots = golem.upgradeSlots();
            VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
            for (int slot = 0; slot < slots; slot++) {
                int upgrade = golem.upgrade(slot);
                String name = upgrade < 0 ? "empty" : GolemParts.UPGRADE_NAMES[upgrade];
                TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        .apply(ThaumicRekindled.id("item/golem_upgrade_" + name));
                pose.pushPose();
                pose.mulPose(Axis.XP.rotationDegrees(180.0F));
                pose.translate(-0.05F - UPGRADE_SHIFT * (slots - 1) / 2.0F + UPGRADE_SHIFT * slot, -1.106F, 0.099F);
                pose.scale(0.1F, 0.1F, 0.1F);
                PoseStack.Pose last = pose.last();
                vertex(buffer, last, 0, 0, sprite.getU1(), sprite.getV1(), light);
                vertex(buffer, last, 1, 0, sprite.getU0(), sprite.getV1(), light);
                vertex(buffer, last, 1, 1, sprite.getU0(), sprite.getV0(), light);
                vertex(buffer, last, 0, 1, sprite.getU1(), sprite.getV0(), light);
                pose.popPose();
            }
        }

        private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v,
                int light) {
            buffer.addVertex(pose, x, y, 0.0F).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(pose, 0.0F, 0.0F, 1.0F);
        }
    }

    private static final class Accessories extends RenderLayer<Golem, GolemModel> {
        private final GolemAccessoriesModel model = new GolemAccessoriesModel();

        Accessories(RenderLayerParent<Golem, GolemModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Golem golem, float limbSwing,
                float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            if (golem.decoration().isEmpty() && !golem.advanced()) {
                return;
            }
            model.prepareMobModel(golem, limbSwing, limbSwingAmount, partial);
            model.setupAnim(golem, limbSwing, limbSwingAmount, age, headYaw, headPitch);
            model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(DECORATION)), light,
                    LivingEntityRenderer.getOverlayCoords(golem, 0.0F), -1);
        }
    }

    private static final class Damage extends RenderLayer<Golem, GolemModel> {
        private final GolemModel model = new GolemModel(false);

        Damage(RenderLayerParent<Golem, GolemModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Golem golem, float limbSwing,
                float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            // original reads the health as a whole number
            float health = Mth.floor(golem.getHealth()) / golem.getMaxHealth();
            if (health >= 1.0F) {
                return;
            }
            int colour = FastColor.ARGB32.colorFromFloat(1.0F - health, 1.0F, 1.0F, 1.0F);
            model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(DAMAGE)), light,
                    LivingEntityRenderer.getOverlayCoords(golem, 0.0F), colour);
        }
    }

    public static final net.minecraft.client.resources.model.ModelResourceLocation CAST_ROD =
            net.minecraft.client.resources.model.ModelResourceLocation.standalone(
                    ResourceLocation.withDefaultNamespace("item/fishing_rod_cast"));

    /** The cast rod a fishing golem keeps in its right hand. */
    private static final class Rod extends RenderLayer<Golem, GolemModel> {
        private final ItemRenderer items;

        Rod(RenderLayerParent<Golem, GolemModel> parent, ItemRenderer items) {
            super(parent);
            this.items = items;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Golem golem, float limbSwing,
                float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            if (golem.core() != GolemParts.FISH) {
                return;
            }
            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(5.0F + 90.0F * GolemModel.rightArmPitch() / Mth.PI));
            pose.translate(-0.26875F, 1.6F, -0.53F);
            pose.mulPose(Axis.YN.rotationDegrees(90.0F));
            pose.mulPose(Axis.ZN.rotationDegrees(30.0F));
            pose.scale(0.66F, -0.66F, 0.66F);
            // the original's flat sprite spans one block from its corner, 1/16 deep
            pose.translate(0.5F, 0.5F, -1.0F / 32.0F);
            pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            BakedModel rod = Minecraft.getInstance().getModelManager().getModel(CAST_ROD);
            items.render(new ItemStack(net.minecraft.world.item.Items.FISHING_ROD), ItemDisplayContext.NONE, false,
                    pose, buffers, light, OverlayTexture.NO_OVERLAY, rod);
            pose.popPose();
        }
    }

    /** The bucket a liquid golem carries, and the fluid rising in it. */
    private static final class Bucket extends RenderLayer<Golem, GolemModel> {
        private static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/golem/bucket.png");
        private static final me.moonscenty.thaumicrekindled.client.legacy.LegacyCached<
                me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh> MESH =
                me.moonscenty.thaumicrekindled.client.legacy.LegacyCached.flippedMesh(
                        me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets.GOLEM_BUCKET_MESH);

        Bucket(RenderLayerParent<Golem, GolemModel> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Golem golem, float limbSwing,
                float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            var mesh = MESH.get();
            if (golem.core() != GolemParts.LIQUID || mesh == null) {
                return;
            }
            pose.pushPose();
            pose.scale(0.4F, 0.4F, 0.4F);
            pose.translate(0.0F, 3.0F, -1.1F);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            mesh.render("Bucket", pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), -1, light,
                    OverlayTexture.NO_OVERLAY);
            net.neoforged.neoforge.fluids.FluidStack fluid = golem.fluidShown();
            if (!fluid.isEmpty()) {
                float fill = fluid.getAmount() / (float) Math.max(fluid.getAmount(), golem.fluidCarryLimit());
                pose.translate(0.0F, 0.0F, 0.2F + 0.8F * fill);
                pose.scale(0.8F, 0.8F, 0.8F);
                var look = net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions
                        .of(fluid.getFluid());
                TextureAtlasSprite icon = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        .apply(look.getStillTexture(fluid));
                int glow = fluid.getFluid().getFluidType().getLightLevel(fluid);
                int lit = net.minecraft.client.renderer.LightTexture.pack(
                        Math.max(net.minecraft.client.renderer.LightTexture.block(light), glow), 15);
                int tint = look.getTintColor(fluid);
                VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
                PoseStack.Pose last = pose.last();
                // original renderQuadCenteredFromIcon: a unit square about the origin
                buffer.addVertex(last, -0.5F, 0.5F, 0.0F).setColor(tint).setUv(icon.getU1(), icon.getV1())
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(lit).setNormal(last, 0.0F, 0.0F, -1.0F);
                buffer.addVertex(last, 0.5F, 0.5F, 0.0F).setColor(tint).setUv(icon.getU0(), icon.getV1())
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(lit).setNormal(last, 0.0F, 0.0F, -1.0F);
                buffer.addVertex(last, 0.5F, -0.5F, 0.0F).setColor(tint).setUv(icon.getU0(), icon.getV0())
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(lit).setNormal(last, 0.0F, 0.0F, -1.0F);
                buffer.addVertex(last, -0.5F, -0.5F, 0.0F).setColor(tint).setUv(icon.getU1(), icon.getV0())
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(lit).setNormal(last, 0.0F, 0.0F, -1.0F);
            }
            pose.popPose();
        }
    }

    /** What the golem holds up before it. */
    private static final class Carried extends RenderLayer<Golem, GolemModel> {
        private final ItemRenderer items;

        Carried(RenderLayerParent<Golem, GolemModel> parent, ItemRenderer items) {
            super(parent);
            this.items = items;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, Golem golem, float limbSwing,
                float limbSwingAmount, float partial, float age, float headYaw, float headPitch) {
            ItemStack carried = golem.carriedShown();
            if (carried.isEmpty() || golem.deathTime != 0 || golem.core() == GolemParts.LIQUID) {
                return;
            }
            pose.pushPose();
            pose.scale(0.4F, 0.4F, 0.4F);
            BakedModel baked = items.getModel(carried, golem.level(), golem, golem.getId());
            boolean jar = carried.getItem() instanceof me.moonscenty.thaumicrekindled.item.JarBlockItem
                    && (golem.core() == GolemParts.ESSENTIA
                            || carried.has(me.moonscenty.thaumicrekindled.registry.ModDataComponents.CONTENTS.get()));
            if (jar) {
                // original drew a filled jar as a whole block from its corner
                pose.translate(0.0F, 2.5F, -1.0F);
                if (golem.core() == GolemParts.ESSENTIA) {
                    float size = 0.5F + Math.min(64, golem.carryLimit()) / 128.0F;
                    pose.scale(size, size, size);
                }
                pose.translate(-0.5F, 0.0F, -0.8F);
                pose.mulPose(Axis.XP.rotationDegrees(180.0F));
                pose.mulPose(Axis.YP.rotationDegrees(180.0F));
                pose.mulPose(Axis.ZN.rotationDegrees(335.0F));
                pose.mulPose(Axis.YN.rotationDegrees(50.0F));
                pose.translate(0.5F, 0.5F, 0.5F);
            } else if (carried.getItem() instanceof BlockItem && baked.isGui3d()) {
                pose.translate(0.0F, 2.5F, -1.25F);
                pose.mulPose(Axis.XP.rotationDegrees(180.0F));
            } else {
                pose.translate(-0.5F, 2.5F, -1.25F);
                pose.mulPose(Axis.XP.rotationDegrees(180.0F));
                pose.mulPose(Axis.YP.rotationDegrees(180.0F));
                pose.mulPose(Axis.ZP.rotationDegrees(-335.0F));
                pose.mulPose(Axis.YP.rotationDegrees(-50.0F));
                // the original's flat sprite spans one block from its corner, 1/16 deep
                pose.translate(0.5F, 0.5F, -1.0F / 32.0F);
                pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            }
            items.render(carried, ItemDisplayContext.NONE, false, pose, buffers, light, OverlayTexture.NO_OVERLAY,
                    baked);
            pose.popPose();
        }
    }
}
