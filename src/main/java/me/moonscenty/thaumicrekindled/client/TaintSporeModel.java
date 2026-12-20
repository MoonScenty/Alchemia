package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyModels;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyModelBaker;
import me.moonscenty.thaumicrekindled.entity.TaintSpore;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

// original ModelTaintSpore and ModelTaintSporeSwarmer: a quivering cube, the swarmer's sac glowing above its base
public class TaintSporeModel<T extends TaintSpore> extends EntityModel<T> {
    private final boolean swarmer;
    private int bakedFrom = -1;
    private ModelPart cube;
    private ModelPart base;
    private float size;
    private float pulse;

    public TaintSporeModel(boolean swarmer) {
        super(RenderType::entityTranslucent);
        this.swarmer = swarmer;
    }

    @Override
    public void prepareMobModel(T spore, float limbSwing, float limbSwingAmount, float partial) {
        size = spore.displaySize;
        pulse = 0.025F * Mth.sin(spore.tickCount * 0.075F);
    }

    @Override
    public void setupAnim(T spore, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch) {
        if (!refresh()) {
            return;
        }
        float intensity = spore.hurtTime > 0 ? 0.04F : 0.02F;
        cube.xRot = intensity * Mth.sin(ageInTicks * 0.05F);
        cube.zRot = intensity * Mth.sin(ageInTicks * 0.1F);
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int colour) {
        if (!refresh()) {
            return;
        }
        if (!swarmer) {
            cube.render(pose, buffer, light, overlay, colour);
            return;
        }
        float scale = -0.07F * size;
        pose.pushPose();
        pose.translate(0.0F, 1.6F, 0.0F);
        pose.scale(scale - pulse, scale + pulse, scale - pulse);
        pose.translate(0.0F, -(scale + pulse) / 2.0F, 0.0F);
        cube.render(pose, buffer, LightTexture.FULL_BRIGHT, overlay, colour);
        pose.popPose();
        base.render(pose, buffer, light, overlay, colour);
    }

    private boolean refresh() {
        int generation = LegacyModels.generation();
        if (generation != bakedFrom) {
            bakedFrom = generation;
            var read = LegacyModels.get(swarmer ? LegacyAssets.TAINT_SPORE_SWARMER : LegacyAssets.TAINT_SPORE);
            cube = read.map(model -> LegacyModelBaker.field(model, "cube")).orElse(null);
            base = swarmer ? read.map(model -> LegacyModelBaker.field(model, "cube2")).orElse(null) : null;
        }
        return cube != null && (!swarmer || base != null);
    }
}
