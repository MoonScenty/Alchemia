package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.TaintedChicken;
import me.moonscenty.thaumicrekindled.entity.TaintedCow;
import me.moonscenty.thaumicrekindled.entity.TaintedCreeper;
import me.moonscenty.thaumicrekindled.entity.TaintedPig;
import me.moonscenty.thaumicrekindled.entity.TaintedSheep;
import me.moonscenty.thaumicrekindled.entity.TaintedVillager;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class TaintedAnimalRenderers {
    private TaintedAnimalRenderers() {
    }

    private static ResourceLocation skin(String name) {
        return ThaumicRekindled.id("textures/entity/tainted_" + name + ".png");
    }

    public static class Cow extends MobRenderer<TaintedCow, CowModel<TaintedCow>> {
        private static final ResourceLocation SKIN = skin("cow");

        public Cow(EntityRendererProvider.Context context) {
            super(context, new CowModel<>(context.bakeLayer(ModelLayers.COW)), 0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(TaintedCow cow) {
            return SKIN;
        }
    }

    public static class Pig extends MobRenderer<TaintedPig, PigModel<TaintedPig>> {
        private static final ResourceLocation SKIN = skin("pig");

        public Pig(EntityRendererProvider.Context context) {
            super(context, new PigModel<>(context.bakeLayer(ModelLayers.PIG)), 0.7F);
        }

        @Override
        public ResourceLocation getTextureLocation(TaintedPig pig) {
            return SKIN;
        }
    }

    public static class Chicken extends MobRenderer<TaintedChicken, ChickenModel<TaintedChicken>> {
        private static final ResourceLocation SKIN = skin("chicken");

        public Chicken(EntityRendererProvider.Context context) {
            super(context, new ChickenModel<>(context.bakeLayer(ModelLayers.CHICKEN)), 0.3F);
        }

        @Override
        protected float getBob(TaintedChicken chicken, float partial) {
            float flap = Mth.lerp(partial, chicken.oFlap, chicken.flap);
            float speed = Mth.lerp(partial, chicken.oFlapSpeed, chicken.flapSpeed);
            return (Mth.sin(flap) + 1.0F) * speed;
        }

        @Override
        public ResourceLocation getTextureLocation(TaintedChicken chicken) {
            return SKIN;
        }
    }

    public static class Villager extends MobRenderer<TaintedVillager, VillagerModel<TaintedVillager>> {
        private static final ResourceLocation SKIN = skin("villager");

        public Villager(EntityRendererProvider.Context context) {
            super(context, new VillagerModel<>(context.bakeLayer(ModelLayers.VILLAGER)), 0.5F);
            // the original's skin predates villager hats
            getModel().hatVisible(false);
        }

        @Override
        protected void scale(TaintedVillager villager, PoseStack pose, float partial) {
            pose.scale(0.9375F, 0.9375F, 0.9375F);
        }

        @Override
        public ResourceLocation getTextureLocation(TaintedVillager villager) {
            return SKIN;
        }
    }

    public static class Creeper extends MobRenderer<TaintedCreeper, CreeperModel<TaintedCreeper>> {
        private static final ResourceLocation SKIN = skin("creeper");

        public Creeper(EntityRendererProvider.Context context) {
            super(context, new CreeperModel<>(context.bakeLayer(ModelLayers.CREEPER)), 0.5F);
        }

        @Override
        protected void scale(TaintedCreeper creeper, PoseStack pose, float partial) {
            float swell = creeper.swelling(partial);
            float wobble = 1.0F + Mth.sin(swell * 100.0F) * swell * 0.01F;
            swell = Mth.clamp(swell, 0.0F, 1.0F);
            swell *= swell;
            swell *= swell;
            float across = (1.0F + swell * 0.4F) * wobble;
            float up = (1.0F + swell * 0.1F) / wobble;
            pose.scale(across, up, across);
        }

        @Override
        protected float getWhiteOverlayProgress(TaintedCreeper creeper, float partial) {
            float swell = creeper.swelling(partial);
            return (int) (swell * 10.0F) % 2 == 0 ? 0.0F : Mth.clamp(swell, 0.5F, 1.0F);
        }

        @Override
        public ResourceLocation getTextureLocation(TaintedCreeper creeper) {
            return SKIN;
        }
    }

    public static class Sheep extends MobRenderer<TaintedSheep, SheepBody> {
        private static final ResourceLocation SKIN = skin("sheep");

        public Sheep(EntityRendererProvider.Context context) {
            super(context, new SheepBody(context.bakeLayer(ModelLayers.SHEEP)), 0.7F);
            addLayer(new Fleece(this, new SheepBody(context.bakeLayer(ModelLayers.SHEEP_FUR))));
        }

        @Override
        public ResourceLocation getTextureLocation(TaintedSheep sheep) {
            return SKIN;
        }
    }

    public static class SheepBody extends QuadrupedModel<TaintedSheep> {
        private float headXRot;

        public SheepBody(ModelPart root) {
            super(root, false, 8.0F, 4.0F, 2.0F, 2.0F, 24);
        }

        @Override
        public void prepareMobModel(TaintedSheep sheep, float limbSwing, float limbSwingAmount, float partial) {
            super.prepareMobModel(sheep, limbSwing, limbSwingAmount, partial);
            head.y = 6.0F + sheep.headEatPositionScale(partial) * 9.0F;
            headXRot = sheep.headEatAngleScale(partial);
        }

        @Override
        public void setupAnim(TaintedSheep sheep, float limbSwing, float limbSwingAmount, float ageInTicks,
                float netHeadYaw, float headPitch) {
            super.setupAnim(sheep, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            head.xRot = headXRot;
        }
    }

    private static final class Fleece extends RenderLayer<TaintedSheep, SheepBody> {
        private static final ResourceLocation FUR = ThaumicRekindled.id("textures/entity/tainted_sheep_fur.png");
        private final SheepBody fur;

        Fleece(RenderLayerParent<TaintedSheep, SheepBody> parent, SheepBody fur) {
            super(parent);
            this.fur = fur;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, TaintedSheep sheep, float limbSwing,
                float limbSwingAmount, float partial, float age, float netHeadYaw, float headPitch) {
            if (sheep.isSheared() || sheep.isInvisible()) {
                return;
            }
            coloredCutoutModelCopyLayerRender(getParentModel(), fur, FUR, pose, buffers, light, sheep, limbSwing,
                    limbSwingAmount, age, netHeadYaw, headPitch, partial,
                    -1);
        }
    }

    // original RenderThaumicSlime: the slime drawn to the root of its size, a little larger, squashing as it lands
    public static class ThaumicSlime
            extends MobRenderer<me.moonscenty.thaumicrekindled.entity.ThaumicSlime,
                    net.minecraft.client.model.SlimeModel<me.moonscenty.thaumicrekindled.entity.ThaumicSlime>> {
        private static final ResourceLocation SKIN = ThaumicRekindled.id("textures/entity/thaumic_slime.png");

        public ThaumicSlime(EntityRendererProvider.Context context) {
            super(context, new net.minecraft.client.model.SlimeModel<>(context.bakeLayer(ModelLayers.SLIME)), 0.25F);
            addLayer(new net.minecraft.client.renderer.entity.layers.SlimeOuterLayer<>(this, context.getModelSet()));
        }

        @Override
        protected void scale(me.moonscenty.thaumicrekindled.entity.ThaumicSlime slime, PoseStack pose, float partial) {
            float root = (float) Math.sqrt(slime.slimeSize());
            float squash = Mth.lerp(partial, slime.oSquish, slime.squish) / (root * 0.25F + 1.0F);
            float wide = 1.0F / (squash + 1.0F);
            pose.scale(wide * root + 0.1F, 1.0F / wide * root + 0.1F, wide * root + 0.1F);
        }

        @Override
        public ResourceLocation getTextureLocation(me.moonscenty.thaumicrekindled.entity.ThaumicSlime slime) {
            return SKIN;
        }
    }
}
