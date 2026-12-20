package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.entity.golem.TravelingTrunk;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public class TravelingTrunkModel extends EntityModel<TravelingTrunk> {
    private static final LegacyCached<ModelPart[]> PARTS = LegacyCached.fields(LegacyAssets.TRAVELING_TRUNK,
            "chestLid", "chestBelow", "chestKnob");

    @Nullable
    static ModelPart knob() {
        ModelPart[] parts = PARTS.get();
        return parts == null ? null : parts[2];
    }

    @Override
    public void setupAnim(TravelingTrunk trunk, float limbSwing, float limbSwingAmount, float age, float headYaw,
            float headPitch) {
        ModelPart[] parts = PARTS.get();
        if (parts == null) {
            return;
        }
        float shut = 1.0F - trunk.lid;
        parts[0].xRot = -((1.0F - shut * shut * shut) * Mth.HALF_PI);
        parts[2].xRot = parts[0].xRot;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, int colour) {
        ModelPart[] parts = PARTS.get();
        if (parts == null) {
            return;
        }
        for (ModelPart part : parts) {
            part.render(pose, buffer, light, overlay, colour);
        }
    }
}
