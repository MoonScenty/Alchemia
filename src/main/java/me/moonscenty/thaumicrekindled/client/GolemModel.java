package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyModels;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyModelBaker;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

public class GolemModel extends EntityModel<Golem> {
    private static final float SCALE = 0.4F;
    // original's drooped head for a golem without a core or held by a fetter
    private static final float DROOP = 0.57595867F;
    private static int bakedFrom = -1;
    private static ModelPart head;
    private static ModelPart body;
    private static ModelPart rightArm;
    private static ModelPart leftArm;
    private static ModelPart rightLeg;
    private static ModelPart leftLeg;

    private final boolean tinted;
    private int tint = -1;

    public static float rightArmPitch() {
        return rightArm == null ? 0.0F : rightArm.xRot;
    }

    public GolemModel(boolean tinted) {
        this.tinted = tinted;
    }

    static float triangle(float value, float period) {
        return (Math.abs(value % period - period * 0.5F) - period * 0.25F) / (period * 0.25F);
    }

    @Override
    public void prepareMobModel(Golem golem, float limbSwing, float limbSwingAmount, float partial) {
        if (!refresh()) {
            return;
        }
        int action = golem.actionTimer();
        if (action > 0) {
            float swing = -2.0F + 1.5F * triangle(action - partial, 5.0F);
            rightArm.xRot = swing;
            leftArm.xRot = swing;
        } else if (golem.leftArm <= 0 && golem.rightArm <= 0) {
            if (golem.carriedShown().isEmpty() && golem.core() != GolemParts.LIQUID) {
                rightArm.xRot = (-0.2F + 1.5F * triangle(limbSwing, 13.0F)) * limbSwingAmount;
                leftArm.xRot = (-0.2F - 1.5F * triangle(limbSwing, 13.0F)) * limbSwingAmount;
            } else {
                rightArm.xRot = -1.0F;
                leftArm.xRot = -1.0F;
            }
        } else {
            if (golem.leftArm > 0) {
                leftArm.xRot = -2.0F + 1.5F * triangle(golem.leftArm - partial, 20.0F);
            }
            if (golem.rightArm > 0) {
                rightArm.xRot = -2.0F + 1.5F * triangle(golem.rightArm - partial, 20.0F);
            }
        }
    }

    @Override
    public void setupAnim(Golem golem, float limbSwing, float limbSwingAmount, float age, float headYaw,
            float headPitch) {
        if (!refresh()) {
            return;
        }
        tint = -1;
        if (tinted && golem.healing > 0) {
            float h1 = golem.healing / 10.0F;
            float h2 = golem.healing / 5.0F;
            tint = FastColor.ARGB32.colorFromFloat(1.0F, Math.min(1.0F, 0.5F + h1), Math.min(1.0F, 0.9F + h2),
                    Math.min(1.0F, 0.5F + h1));
        }
        rightArm.zRot = 0.0F;
        leftArm.zRot = 0.0F;
        rightLeg.yRot = 0.0F;
        leftLeg.yRot = 0.0F;
        if (golem.core() == GolemParts.NO_CORE || golem.bootup < 0.0F) {
            head.yRot = 0.0F;
            head.xRot = DROOP;
            rightLeg.xRot = 0.0F;
            leftLeg.xRot = 0.0F;
            rightArm.xRot = 0.0F;
            leftArm.xRot = 0.0F;
            return;
        }
        if (golem.inactive) {
            head.yRot = 0.0F;
            head.xRot = DROOP;
        } else if (golem.bootup > 0.0F) {
            head.yRot = 0.0F;
            head.xRot = golem.bootup * Mth.DEG_TO_RAD;
        } else {
            head.yRot = headYaw * Mth.DEG_TO_RAD;
            head.xRot = headPitch * Mth.DEG_TO_RAD;
        }
        rightLeg.xRot = -1.5F * triangle(limbSwing, 13.0F) * limbSwingAmount;
        leftLeg.xRot = 1.5F * triangle(limbSwing, 13.0F) * limbSwingAmount;
        if (golem.core() == GolemParts.ESSENTIA) {
            float spread = (1.0F - (0.5F + Math.min(64, golem.carryLimit()) / 128.0F)) * 25.0F * Mth.DEG_TO_RAD;
            leftArm.zRot = spread;
            rightArm.zRot = -spread;
        }
    }

    public ModelPart head() {
        return head;
    }

    public ModelPart rightArm() {
        return rightArm;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int colour) {
        if (!refresh()) {
            return;
        }
        int shade = tint == -1 ? colour : FastColor.ARGB32.multiply(colour, tint);
        pose.pushPose();
        pose.scale(SCALE, SCALE, SCALE);
        for (ModelPart part : new ModelPart[] {head, body, rightLeg, leftLeg, rightArm, leftArm}) {
            part.render(pose, buffer, light, overlay, shade);
        }
        pose.popPose();
    }

    static boolean refresh() {
        int generation = LegacyModels.generation();
        if (generation != bakedFrom) {
            bakedFrom = generation;
            ModelPart[] parts = LegacyModels.get(LegacyAssets.GOLEM).map(read -> LegacyModelBaker.fields(read,
                    "golemHead", "golemBody", "golemRightArm", "golemLeftArm", "golemRightLeg", "golemLeftLeg"))
                    .orElse(null);
            head = parts == null ? null : parts[0];
            body = parts == null ? null : parts[1];
            rightArm = parts == null ? null : parts[2];
            leftArm = parts == null ? null : parts[3];
            rightLeg = parts == null ? null : parts[4];
            leftLeg = parts == null ? null : parts[5];
        }
        return head != null;
    }
}
