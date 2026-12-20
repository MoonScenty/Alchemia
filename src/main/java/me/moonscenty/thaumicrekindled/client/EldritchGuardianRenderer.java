package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.EldritchGuardian;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;

public class EldritchGuardianRenderer extends MobRenderer<EldritchGuardian, EldritchGuardianModel<EldritchGuardian>> {
    private static final ResourceLocation SKIN = ThaumicRekindled.id("textures/entity/eldritch_guardian.png");
    private static final float NEAR = 256.0F;
    private static final float SOLID = 0.6F;

    public EldritchGuardianRenderer(EntityRendererProvider.Context context) {
        super(context, new EldritchGuardianModel<>(), 0.5F);
    }

    @Override
    public void render(EldritchGuardian guardian, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
            int light) {
        var viewer = Minecraft.getInstance().getCameraEntity();
        float alpha = SOLID;
        // original: solid in the Outer Lands, faint elsewhere
        if (guardian.level().dimension() == me.moonscenty.thaumicrekindled.outer.OuterLands.LEVEL) {
            alpha = 1.0F;
        } else if (viewer != null) {
            float far = guardian.level().getDifficulty() == Difficulty.HARD ? 576.0F : 1024.0F;
            float away = (float) guardian.distanceToSqr(viewer);
            if (away >= NEAR) {
                alpha = (1.0F - Math.min(far - NEAR, away - NEAR) / (far - NEAR)) * SOLID;
            }
        }
        model.alpha = alpha;
        super.render(guardian, yaw, partial, pose, buffers, light);
    }

    @Override
    protected RenderType getRenderType(EldritchGuardian guardian, boolean bodyVisible, boolean translucent,
            boolean glowing) {
        return RenderType.entityTranslucent(SKIN);
    }

    @Override
    public ResourceLocation getTextureLocation(EldritchGuardian guardian) {
        return SKIN;
    }
}
