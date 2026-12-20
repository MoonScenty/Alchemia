package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.FireBat;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class FireBatRenderer extends MobRenderer<FireBat, FireBatModel> {
    private static final ResourceLocation FIRE = ThaumicRekindled.id("textures/entity/firebat.png");
    private static final ResourceLocation VAMPIRE = ThaumicRekindled.id("textures/entity/vampirebat.png");
    private static final float SMALL = 0.35F;
    private static final float LARGE = 0.6F;

    public FireBatRenderer(EntityRendererProvider.Context context) {
        super(context, new FireBatModel(), 0.25F);
    }

    @Override
    public ResourceLocation getTextureLocation(FireBat bat) {
        return bat.isVampire() ? VAMPIRE : FIRE;
    }

    @Override
    protected void scale(FireBat bat, PoseStack pose, float partial) {
        float size = bat.isDevil() || bat.isVampire() ? LARGE : SMALL;
        pose.scale(size, size, size);
    }

    @Override
    protected void setupRotations(FireBat bat, PoseStack pose, float bob, float yBodyRot, float partial,
            float scale) {
        pose.translate(0.0F, bat.isHanging() ? -0.1F : Mth.cos(bob * 0.3F) * 0.1F, 0.0F);
        super.setupRotations(bat, pose, bob, yBodyRot, partial, scale);
    }

    @Override
    protected int getBlockLightLevel(FireBat bat, BlockPos pos) {
        return 15;
    }

    @Override
    protected int getSkyLightLevel(FireBat bat, BlockPos pos) {
        return 15;
    }
}
