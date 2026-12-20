package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.ShownAspects;
import me.moonscenty.thaumicrekindled.block.entity.RechargePedestalBlockEntity;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// original's goggles: what a container holds floats over it (notes are NoteSight)
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class GogglesTags {
    private static final int ROW = 5;
    private static float scale;
    private static final ResourceLocation UNKNOWN = ThaumicRekindled.id("textures/aspect/unknown.png");

    private GogglesTags() {
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && client.level != null && NodeSight.wearsLenses(client.player)
                && client.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos at = hit.getBlockPos();
            Map<Holder<Aspect>, Integer> shown = client.level.getBlockEntity(at) instanceof ShownAspects container
                    ? container.shownAspects() : Map.of();
            if (!shown.isEmpty()) {
                if (scale < 0.3F) {
                    scale += 0.031F - scale / 10.0F;
                }
                boolean roomAbove = client.level.isEmptyBlock(at.above());
                float lift = client.level.getBlockEntity(at) instanceof RechargePedestalBlockEntity ? 0.6F : 0.0F;
                MultiBufferSource.BufferSource buffers = client.renderBuffers().bufferSource();
                tags(event.getPoseStack(), buffers, client.font, event.getCamera().getPosition(), at.getX(),
                        at.getY() + (roomAbove ? 0.4F : 0.0F) + lift, at.getZ(), shown,
                        roomAbove ? Direction.UP : hit.getDirection(), PlayerKnowledge.of(client.player));
                buffers.endBatch();
            }
        }
        // original: shrinks every frame, so a fresh look grows from what is left
        if (scale > 0.0F) {
            scale = Math.max(0.0F, scale - 0.005F);
        }
    }

    private static void tags(PoseStack pose, MultiBufferSource buffers, Font font, Vec3 camera, double x, double y,
            double z, Map<Holder<Aspect>, Integer> tags, Direction side, PlayerKnowledge knowledge) {
        int current = 0;
        float down = 0.0F;
        int left = tags.size();
        for (Map.Entry<Holder<Aspect>, Integer> entry : tags.entrySet()) {
            Holder<Aspect> tag = entry.getKey();
            int across = Math.min(left, ROW);
            if (current >= ROW) {
                current = 0;
                down -= scale * 1.05F;
                left -= ROW;
                if (left < ROW) {
                    across = left % ROW;
                }
            }
            float shift = (current - across / 2.0F + 0.5F) * scale * 4.0F * scale;
            pose.pushPose();
            pose.translate(x + 0.5 + scale * 2.0F * side.getStepX() - camera.x,
                    y - down + 0.5 + scale * 2.0F * side.getStepY() - camera.y,
                    z + 0.5 + scale * 2.0F * side.getStepZ() - camera.z);
            float yaw = (float) Math.toDegrees(Math.atan2(camera.x - (x + 0.5), camera.z - (z + 0.5)));
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.translate(shift, 0.0F, 0.0F);
            pose.scale(scale, scale, scale);
            int colour = tag.value().color();
            ResourceLocation icon = knowledge.knows(tag) ? tag.value().icon() : UNKNOWN;
            VertexConsumer quad = buffers.getBuffer(RenderType.textSeeThrough(icon));
            var matrix = pose.last().pose();
            int red = (colour >> 16) & 0xFF;
            int green = (colour >> 8) & 0xFF;
            int blue = colour & 0xFF;
            // original bright 220: a touch under full
            int light = 220;
            quad.addVertex(matrix, -0.5F, -0.5F, 0.0F).setColor(red, green, blue, 191).setUv(1, 1).setLight(light);
            quad.addVertex(matrix, 0.5F, -0.5F, 0.0F).setColor(red, green, blue, 191).setUv(0, 1).setLight(light);
            quad.addVertex(matrix, 0.5F, 0.5F, 0.0F).setColor(red, green, blue, 191).setUv(0, 0).setLight(light);
            quad.addVertex(matrix, -0.5F, 0.5F, 0.0F).setColor(red, green, blue, 191).setUv(1, 0).setLight(light);
            if (entry.getValue() >= 0) {
                String amount = String.valueOf(entry.getValue());
                pose.scale(-0.04F, -0.04F, 0.04F);
                pose.translate(0.0F, -6.0F, -0.1F);
                int wide = font.width(amount);
                font.drawInBatch(amount, 14 - wide, 1, 0x111111, false, pose.last().pose(), buffers,
                        Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
                pose.translate(0.0F, 0.0F, -0.1F);
                font.drawInBatch(amount, 13 - wide, 0, 0xFFFFFF, false, pose.last().pose(), buffers,
                        Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
            }
            pose.popPose();
            current++;
        }
    }
}
