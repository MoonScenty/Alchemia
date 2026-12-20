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
import net.minecraft.util.Mth;

public class GolemAccessoriesModel extends EntityModel<Golem> {
    private static final float SCALE = 0.4F;
    private static final float DROOP = 0.57595867F;
    private static int bakedFrom = -1;
    private static ModelPart fez;
    private static ModelPart glasses;
    private static ModelPart hat;
    private static ModelPart hatRim;
    private static ModelPart bowtie;
    private static ModelPart dartgun;
    private static ModelPart mace;
    private static ModelPart visor;
    private static ModelPart plate;
    private static ModelPart plateLeft;
    private static ModelPart plateRight;
    private static ModelPart jar;
    private static ModelPart brain;
    private static ModelPart evilHead;

    private Golem golem;

    @Override
    public void prepareMobModel(Golem golem, float limbSwing, float limbSwingAmount, float partial) {
        if (!refresh()) {
            return;
        }
        int action = golem.actionTimer();
        if (action > 0) {
            float swing = -2.0F + 1.5F * GolemModel.triangle(action - partial, 10.0F);
            dartgun.xRot = swing;
            mace.xRot = swing;
        } else if (golem.leftArm <= 0 && golem.rightArm <= 0) {
            if (!golem.carriedShown().isEmpty()) {
                dartgun.xRot = -1.0F;
                mace.xRot = -1.0F;
            } else {
                dartgun.xRot = (-0.2F - 1.5F * GolemModel.triangle(limbSwing, 13.0F)) * limbSwingAmount;
                mace.xRot = (-0.2F + 1.5F * GolemModel.triangle(limbSwing, 13.0F)) * limbSwingAmount;
            }
        } else {
            if (golem.leftArm > 0) {
                dartgun.xRot = -2.0F + 1.5F * GolemModel.triangle(golem.leftArm - partial, 10.0F);
            }
            if (golem.rightArm > 0) {
                mace.xRot = -2.0F + 1.5F * GolemModel.triangle(golem.rightArm - partial, 10.0F);
            }
        }
    }

    @Override
    public void setupAnim(Golem golem, float limbSwing, float limbSwingAmount, float age, float headYaw,
            float headPitch) {
        this.golem = golem;
        if (!refresh()) {
            return;
        }
        float yaw;
        float pitch;
        if (golem.core() == GolemParts.NO_CORE || golem.bootup < 0.0F || golem.inactive) {
            yaw = 0.0F;
            pitch = DROOP;
        } else if (golem.bootup > 0.0F) {
            yaw = 0.0F;
            pitch = golem.bootup * Mth.DEG_TO_RAD;
        } else {
            yaw = headYaw * Mth.DEG_TO_RAD;
            pitch = headPitch * Mth.DEG_TO_RAD;
        }
        for (ModelPart part : new ModelPart[] {fez, glasses, jar, brain, evilHead, visor, hat, hatRim}) {
            part.yRot = yaw;
            part.xRot = pitch;
        }
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int colour) {
        if (!refresh() || golem == null) {
            return;
        }
        boolean advanced = golem.advanced();
        pose.pushPose();
        pose.scale(SCALE, SCALE, SCALE);
        if (golem.wears(GolemParts.DART_LAUNCHER)) {
            dartgun.render(pose, buffer, light, overlay, colour);
        }
        pose.pushPose();
        if (golem.wears(GolemParts.FEZ)) {
            if (advanced) {
                pose.translate(0.0F, -0.01F, 0.0F);
            }
            fez.render(pose, buffer, light, overlay, colour);
        }
        if (golem.wears(GolemParts.TOP_HAT)) {
            if (advanced) {
                pose.translate(0.0F, -0.01F, 0.0F);
            }
            hat.render(pose, buffer, light, overlay, colour);
            hatRim.render(pose, buffer, light, overlay, colour);
        }
        pose.popPose();
        if (golem.wears(GolemParts.BOWTIE)) {
            bowtie.render(pose, buffer, light, overlay, colour);
        }
        if (golem.wears(GolemParts.PLATING)) {
            plate.render(pose, buffer, light, overlay, colour);
            plateLeft.render(pose, buffer, light, overlay, colour);
            plateRight.render(pose, buffer, light, overlay, colour);
        }
        if (golem.wears(GolemParts.SPECTACLES)) {
            glasses.render(pose, buffer, light, overlay, colour);
        }
        if (golem.wears(GolemParts.VISOR)) {
            visor.render(pose, buffer, light, overlay, colour);
        }
        if (golem.wears(GolemParts.MACE)) {
            mace.render(pose, buffer, light, overlay, colour);
        }
        if (advanced) {
            brain.render(pose, buffer, light, overlay, colour);
            jar.render(pose, buffer, light, overlay, colour);
            if (golem.core() > GolemParts.NO_CORE) {
                pose.pushPose();
                pose.scale(1.01F, 1.0F, 1.01F);
                evilHead.render(pose, buffer, light, overlay, colour);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    private static boolean refresh() {
        int generation = LegacyModels.generation();
        if (generation != bakedFrom) {
            bakedFrom = generation;
            ModelPart[] parts = LegacyModels.get(LegacyAssets.GOLEM_ACCESSORIES).map(read -> LegacyModelBaker.fields(
                    read, "golemHeadFez", "golemHeadGlasses", "golemHeadHat", "golemHeadHatRim", "golemBowtie",
                    "golemDartgun", "golemMace", "golemVisor", "golemPlate", "golemPlateLeft", "golemPlateRight",
                    "golemHeadJar", "golemHeadBrain", "golemEvilHead")).orElse(null);
            if (parts == null) {
                fez = null;
                return false;
            }
            fez = parts[0];
            glasses = parts[1];
            hat = parts[2];
            hatRim = parts[3];
            bowtie = parts[4];
            dartgun = parts[5];
            mace = parts[6];
            visor = parts[7];
            plate = parts[8];
            plateLeft = parts[9];
            plateRight = parts[10];
            jar = parts[11];
            brain = parts[12];
            evilHead = parts[13];
        }
        return fez != null;
    }
}
