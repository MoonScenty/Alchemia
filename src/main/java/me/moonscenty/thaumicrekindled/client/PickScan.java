package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.item.tool.ElementalPickaxeItem;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.Tags;

// original's RenderEventHandler.startScan and showScannedBlocks, for the pickaxe of the core
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class PickScan {
    private static final int SIDE = 2 * ElementalPickaxeItem.HEARS + 1;
    private static final int NOTHING = -1;
    private static final int WATER = -5;
    private static final int LAVA = -10;
    private static final int WATER_COLOUR = 0x3CD4FC;
    private static final int LAVA_COLOUR = 0xFF5A01;
    private static final int INNER_COLOUR = 0xAAAA11;
    private static final int OUTER_COLOUR = 0xAA1122;
    private static final int FRAMES = 32;
    private static final ResourceLocation CORE = ThaumicRekindled.id("textures/entity/node_core.png");
    private static final ResourceLocation WARDED = ThaumicRekindled.id("textures/misc/warded_glass.png");

    private static int[][][] found = new int[SIDE][SIDE][SIDE];
    private static BlockPos centre = BlockPos.ZERO;
    private static long until;

    private PickScan() {
    }

    public static void start(Level level, BlockPos at) {
        int hears = ElementalPickaxeItem.HEARS;
        found = new int[SIDE][SIDE][SIDE];
        centre = at;
        until = Util.getMillis() + ElementalPickaxeItem.HEARD_FOR;
        for (int x = -hears; x <= hears; x++) {
            for (int y = -hears; y <= hears; y++) {
                for (int z = -hears; z <= hears; z++) {
                    found[x + hears][y + hears][z + hears] = reading(level.getBlockState(at.offset(x, y, z)));
                }
            }
        }
    }

    private static int reading(BlockState state) {
        if (state.isAir() || state.is(Blocks.BEDROCK)) {
            return NOTHING;
        }
        if (state.getFluidState().is(FluidTags.LAVA)) {
            return LAVA;
        }
        if (state.getFluidState().is(FluidTags.WATER)) {
            return WATER;
        }
        return state.is(Tags.Blocks.ORES) ? Aspects.of(state.getBlock().asItem()).total() : NOTHING;
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        long now = Util.getMillis();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || now >= until) {
            return;
        }
        long left = until - now;
        float fade = 1.0F;
        if (left > 4750L) {
            fade = 1.0F - (left - 4750L) / 5.0F;
        }
        if (left < 1500L) {
            fade = left / 1500.0F;
        }
        if (fade <= 0.0F) {
            return;
        }
        Camera camera = event.getCamera();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        readings(pose, buffers.getBuffer(LegacyRenderTypes.glowThrough(WARDED)), camera, true, fade, 0);
        readings(pose, buffers.getBuffer(LegacyRenderTypes.glowThrough(CORE)), camera, false, fade,
                (int) (now / 50L % FRAMES));
        buffers.endBatch();
    }

    private static void readings(PoseStack pose, VertexConsumer buffer, Camera camera, boolean liquids, float fade,
            int frame) {
        Vec3 eye = camera.getPosition();
        int hears = ElementalPickaxeItem.HEARS;
        for (int x = -hears; x <= hears; x++) {
            for (int y = -hears; y <= hears; y++) {
                for (int z = -hears; z <= hears; z++) {
                    int value = found[x + hears][y + hears][z + hears];
                    float alpha = fade * (1.0F - (x * x + y * y + z * z) / 64.0F);
                    boolean liquid = value == WATER || value == LAVA;
                    if (value == NOTHING || alpha <= 0.0F || liquid != liquids) {
                        continue;
                    }
                    pose.pushPose();
                    pose.translate(centre.getX() + x + 0.5 - eye.x, centre.getY() + y + 0.5 - eye.y,
                            centre.getZ() + z + 0.5 - eye.z);
                    if (liquid) {
                        box(pose, buffer, value == WATER ? WATER_COLOUR : LAVA_COLOUR, alpha);
                    } else {
                        pose.mulPose(camera.rotation());
                        facing(pose, buffer, frame, 0.2F * value / 7.0F, INNER_COLOUR, alpha);
                        facing(pose, buffer, frame, 0.5F * value / 7.0F, OUTER_COLOUR, alpha);
                    }
                    pose.popPose();
                }
            }
        }
    }

    private static void box(PoseStack pose, VertexConsumer buffer, int colour, float alpha) {
        for (Direction side : Direction.values()) {
            pose.pushPose();
            pose.mulPose(side.getRotation());
            pose.translate(0.0, 0.5, 0.0);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            quad(pose.last().pose(), buffer, 0.5F, 0.0F, 1.0F, 0.0F, 1.0F, colour, alpha);
            pose.popPose();
        }
    }

    private static void facing(PoseStack pose, VertexConsumer buffer, int frame, float size, int colour,
            float alpha) {
        quad(pose.last().pose(), buffer, size, frame / (float) FRAMES, (frame + 1) / (float) FRAMES, 0.0F, 1.0F,
                colour, alpha);
    }

    private static void quad(Matrix4f matrix, VertexConsumer buffer, float half, float u0, float u1, float v0,
            float v1, int colour, float alpha) {
        int a = (int) (Math.min(1.0F, alpha) * 255);
        vertex(matrix, buffer, -half, -half, u0, v1, colour, a);
        vertex(matrix, buffer, half, -half, u1, v1, colour, a);
        vertex(matrix, buffer, half, half, u1, v0, colour, a);
        vertex(matrix, buffer, -half, half, u0, v0, colour, a);
    }

    private static void vertex(Matrix4f matrix, VertexConsumer buffer, float x, float y, float u, float v,
            int colour, int alpha) {
        buffer.addVertex(matrix, x, y, 0.0F)
                .setColor((colour >> 16) & 0xFF, (colour >> 8) & 0xFF, colour & 0xFF, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(0xF000F0)
                .setNormal(0.0F, 0.0F, 1.0F);
    }
}
