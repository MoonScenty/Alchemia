package me.moonscenty.thaumicrekindled.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// original FXSonic: a rippling hemisphere thrown out ahead of a screeching face
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class SonicEffects {
    private static final List<Sonic> SONICS = new ArrayList<>();
    private static final LegacyCached<LegacyMesh> MESH = LegacyCached.flippedMesh(LegacyAssets.HEMIS_MESH);
    private static final int LASTS = 10;

    private record Sonic(Entity source, float yaw, float pitch, long born, int lasts) {
    }

    private SonicEffects() {
    }

    public static void screech(Entity source) {
        if (source.level() instanceof ClientLevel level) {
            SONICS.add(new Sonic(source, source.getYHeadRot(), source.getXRot(), level.getGameTime(),
                    LASTS + level.random.nextInt(LASTS / 2)));
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SONICS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LegacyMesh mesh = level == null ? null : MESH.get();
        if (mesh == null) {
            SONICS.clear();
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        for (Iterator<Sonic> it = SONICS.iterator(); it.hasNext();) {
            Sonic sonic = it.next();
            float age = level.getGameTime() - sonic.born() + partial;
            Entity source = sonic.source();
            if (age >= sonic.lasts() || source.isRemoved() || source.level() != level) {
                it.remove();
                continue;
            }
            int frame = Math.min(15, (int) (14.0F * age / sonic.lasts()) + 1);
            ResourceLocation texture = ThaumicRekindled.id("textures/entity/ripple" + frame + ".png");
            Vec3 at = source.getPosition(partial).add(0.0, source.getEyeHeight(), 0.0);
            float tall = source.getBbHeight();
            pose.pushPose();
            pose.translate(at.x - camera.x, at.y - camera.y, at.z - camera.z);
            pose.mulPose(Axis.YP.rotationDegrees(-sonic.yaw()));
            pose.mulPose(Axis.XP.rotationDegrees(sonic.pitch()));
            pose.translate(0.0F, 0.0F, 2.0F * tall + source.getBbWidth() / 2.0F);
            pose.scale(0.25F * tall, 0.25F * tall, -tall);
            mesh.render(pose.last(), buffers.getBuffer(LegacyRenderTypes.glowBothSides(texture)), 0xFF808080,
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        buffers.endBatch();
    }
}
