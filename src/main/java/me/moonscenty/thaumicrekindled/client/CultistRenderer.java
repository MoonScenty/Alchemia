package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.cult.Cultist;
import me.moonscenty.thaumicrekindled.entity.cult.CultistCleric;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

public class CultistRenderer extends HumanoidMobRenderer<Cultist, HumanoidModel<Cultist>> {
    private static final ResourceLocation SKIN = ThaumicRekindled.id("textures/entity/cultist.png");
    private static final ResourceLocation THREAD = ThaumicRekindled.id("textures/misc/wispy.png");
    private static final int THREAD_COLOUR = 0x110011;

    public CultistRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(
                LayerDefinition.create(HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F), 64, 32).bakeRoot()),
                0.5F);
        addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()));
    }

    @Override
    public void render(Cultist cultist, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
            int light) {
        if (!(cultist instanceof CultistCleric cleric) || !cleric.isRitualist() || cleric.altar().isEmpty()) {
            super.render(cultist, yaw, partial, pose, buffers, light);
            return;
        }
        int seed = RandomSource.create(cleric.getId()).nextInt(1000);
        float bob = Mth.sin((cleric.tickCount + partial + seed) / 9.0F) * 0.1F + 0.21F;
        pose.pushPose();
        pose.translate(0.0F, bob, 0.0F);
        super.render(cultist, yaw, partial, pose, buffers, light);
        pose.popPose();
        thread(cleric, cleric.altar().get(), bob, partial, pose, buffers);
    }

    // original RenderCultist.drawFloatyLine: two crossed sheets to the altar, growing out over ten ticks
    private static void thread(CultistCleric cleric, BlockPos altar, float bob, float partial, PoseStack pose,
            MultiBufferSource buffers) {
        Vec3 here = cleric.getPosition(partial);
        Vec3 from = here.add(0.0, cleric.getEyeHeight() * 1.2, 0.0);
        Vec3 to = new Vec3(altar.getX() + 0.5, altar.getY() + 1.5 - bob, altar.getZ() + 0.5);
        pose.pushPose();
        pose.translate(to.x - here.x, to.y - here.y, to.z - here.z);
        FloatyLine.draw(pose, buffers, from, to, THREAD_COLOUR, THREAD, -0.03F, Math.min(cleric.tickCount, 10) / 10.0F,
                0.25F, 0.8F);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(Cultist cultist) {
        return SKIN;
    }

    @Override
    public boolean shouldRender(Cultist cultist, net.minecraft.client.renderer.culling.Frustum frustum, double x,
            double y, double z) {
        return super.shouldRender(cultist, frustum, x, y, z)
                || cultist instanceof CultistCleric cleric && cleric.isRitualist();
    }
}
