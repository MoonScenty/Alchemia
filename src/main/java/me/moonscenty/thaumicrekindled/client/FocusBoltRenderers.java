package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyModels;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import me.moonscenty.thaumicrekindled.wand.spell.Ember;
import me.moonscenty.thaumicrekindled.wand.spell.FrostShard;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

// original RenderEmber, RenderElectricOrb, RenderExplosiveOrb, RenderFrostShard, RenderPrimalOrb
public final class FocusBoltRenderers {
    private static final ResourceLocation SHEET = ThaumicRekindled.id("textures/misc/legacy_particles.png");
    private static final ResourceLocation SHEET_2 = ThaumicRekindled.id("textures/misc/legacy_particles2.png");
    private static final ResourceLocation SHARD = ThaumicRekindled.id("textures/entity/frost_shard.png");
    private static final LegacyCached<LegacyMesh> ORB = new LegacyCached<>(() -> LegacyModels.mesh(
            LegacyAssets.ORB_MESH).map(LegacyMesh::flippedV).orElse(null));
    // original BlockCustomOreItem.colors, the six primal shards
    private static final int[] PRIMALS = {0xFFFF7E, 0xFF3C01, 0x0090FF, 0x00A000, 0xEECCFF, 0x555577};
    private static final float HALF_SQRT_3 = 0.866F;

    private FocusBoltRenderers() {
    }

    private abstract static class Billboard<T extends Entity> extends EntityRenderer<T> {
        Billboard(EntityRendererProvider.Context context) {
            super(context);
            shadowRadius = 0.0F;
        }

        void sprite(T bolt, PoseStack pose, VertexConsumer buffer, float scale, float u0, float v0, float u1,
                float v1, float alpha) {
            pose.pushPose();
            pose.translate(0.0F, bolt.getBbHeight() / 2.0F, 0.0F);
            pose.mulPose(entityRenderDispatcher.cameraOrientation());
            pose.scale(scale, scale, scale);
            Matrix4f matrix = pose.last().pose();
            corner(buffer, matrix, -0.5F, -0.5F, u0, v1, alpha);
            corner(buffer, matrix, 0.5F, -0.5F, u1, v1, alpha);
            corner(buffer, matrix, 0.5F, 0.5F, u1, v0, alpha);
            corner(buffer, matrix, -0.5F, 0.5F, u0, v0, alpha);
            pose.popPose();
        }

        private static void corner(VertexConsumer buffer, Matrix4f matrix, float x, float y, float u, float v,
                float alpha) {
            buffer.addVertex(matrix, x, y, 0.0F).setColor(1.0F, 1.0F, 1.0F, alpha).setUv(u, v)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(0.0F, 1.0F, 0.0F);
        }

        @Override
        public ResourceLocation getTextureLocation(T bolt) {
            return SHEET;
        }
    }

    public static class EmberRenderer extends Billboard<Ember> {
        public EmberRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void render(Ember ember, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
                int light) {
            float life = (float) ember.tickCount / Math.max(1, ember.lives());
            float u0 = (7 + (int) (8.0F * life)) / 16.0F;
            sprite(ember, pose, buffers.getBuffer(LegacyRenderTypes.glow(SHEET)), 0.25F + life, u0, 0.5625F,
                    u0 + 0.0625F, 0.625F, 0.9F);
            super.render(ember, yaw, partial, pose, buffers, light);
        }
    }

    public static class ShockRenderer<T extends Entity> extends Billboard<T> {
        public ShockRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void render(T orb, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            float u0 = (1 + orb.tickCount % 6) / 8.0F;
            float bob = Mth.sin(orb.tickCount / 5.0F) * 0.2F + 0.2F;
            sprite(orb, pose, buffers.getBuffer(LegacyRenderTypes.glow(SHEET)), 1.0F + bob, u0, 0.875F,
                    u0 + 0.125F, 1.0F, 0.8F);
            super.render(orb, yaw, partial, pose, buffers, light);
        }
    }

    public static class FireballRenderer<T extends Entity> extends Billboard<T> {
        public FireballRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void render(T orb, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            float u0 = (orb.tickCount % 4) / 16.0F;
            sprite(orb, pose, buffers.getBuffer(RenderType.entityTranslucent(SHEET_2)), 0.7F, u0, 0.8125F,
                    u0 + 0.0625F, 0.875F, 0.8F);
            super.render(orb, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(T orb) {
            return SHEET_2;
        }
    }

    public static class PrimalRenderer<T extends Entity> extends Billboard<T> {
        public PrimalRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void render(T orb, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
            float grown = Math.min(orb.tickCount, 10) / 10.0F;
            if (grown > 0.0F) {
                pose.pushPose();
                pose.translate(0.0F, orb.getBbHeight() / 2.0F, 0.0F);
                rays(orb, (orb.tickCount + partial) / 80.0F, grown, pose,
                        buffers.getBuffer(RenderType.dragonRays()));
                pose.popPose();
            }
            float u0 = (orb.tickCount % 13) / 16.0F;
            sprite(orb, pose, buffers.getBuffer(LegacyRenderTypes.glow(SHEET)), 0.5F, u0, 0.125F,
                    u0 + 0.0624375F, 0.1874375F, 0.8F);
            super.render(orb, yaw, partial, pose, buffers, light);
        }

        private static void rays(Entity orb, float spin, float grown, PoseStack pose, VertexConsumer buffer) {
            RandomSource random = RandomSource.create(orb.getId());
            int centre = FastColor.ARGB32.color(255, 255, 255, 255);
            Quaternionf turn = new Quaternionf();
            for (int i = 0; i < 12; i++) {
                turn.rotationXYZ(random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI,
                        random.nextFloat() * Mth.TWO_PI).rotateXYZ(random.nextFloat() * Mth.TWO_PI,
                        random.nextFloat() * Mth.TWO_PI, random.nextFloat() * Mth.TWO_PI + spin * Mth.TWO_PI);
                pose.mulPose(turn);
                float length = (random.nextFloat() * 20.0F + 5.0F) / 30.0F * grown;
                float width = (random.nextFloat() * 2.0F + 1.0F) / 30.0F * grown;
                int tip = FastColor.ARGB32.color(0, PRIMALS[i / 2]);
                PoseStack.Pose at = pose.last();
                buffer.addVertex(at, 0.0F, 0.0F, 0.0F).setColor(centre);
                buffer.addVertex(at, -HALF_SQRT_3 * width, length, -0.5F * width).setColor(tip);
                buffer.addVertex(at, HALF_SQRT_3 * width, length, -0.5F * width).setColor(tip);
                buffer.addVertex(at, 0.0F, 0.0F, 0.0F).setColor(centre);
                buffer.addVertex(at, HALF_SQRT_3 * width, length, -0.5F * width).setColor(tip);
                buffer.addVertex(at, 0.0F, length, width).setColor(tip);
                buffer.addVertex(at, 0.0F, 0.0F, 0.0F).setColor(centre);
                buffer.addVertex(at, 0.0F, length, width).setColor(tip);
                buffer.addVertex(at, -HALF_SQRT_3 * width, length, -0.5F * width).setColor(tip);
            }
        }
    }

    public static class ShardRenderer extends EntityRenderer<FrostShard> {
        public ShardRenderer(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public void render(FrostShard shard, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
                int light) {
            LegacyMesh mesh = ORB.get();
            if (mesh != null) {
                RandomSource random = RandomSource.create(shard.getId());
                float base = shard.hurts() * 0.1F;
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(Mth.lerp(partial, shard.yRotO, shard.getYRot())));
                pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(partial, shard.xRotO, shard.getXRot())));
                pose.scale(base + random.nextFloat() * 0.1F, base + random.nextFloat() * 0.1F,
                        base + random.nextFloat() * 0.1F);
                mesh.render(pose.last(), buffers.getBuffer(RenderType.entityTranslucent(SHARD)), -1, light,
                        OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
            super.render(shard, yaw, partial, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(FrostShard shard) {
            return SHARD;
        }
    }
}
