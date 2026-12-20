package me.moonscenty.thaumicrekindled.client;

import java.util.Collection;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;

// original REHWandHandler.drawOverlayBlock and drawArchitectAxis: the area in warded glass seen through walls
public final class ArchitectOverlay {
    private static final ResourceLocation ARROWS = ThaumicRekindled.id("textures/misc/architect_arrows.png");
    private static final float[][][] FACES = {
        {{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}},
        {{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}},
        {{0, 0, 0}, {0, 1, 0}, {1, 1, 0}, {1, 0, 0}},
        {{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}},
        {{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}},
        {{1, 0, 0}, {1, 1, 0}, {1, 1, 1}, {1, 0, 1}}};

    private ArchitectOverlay() {
    }

    public static void draw(PoseStack pose, MultiBufferSource buffers, Vec3 camera, Collection<BlockPos> blocks,
            int ticks) {
        Set<BlockPos> area = Set.copyOf(blocks);
        VertexConsumer glass = buffers.getBuffer(LegacyRenderTypes.glowThrough(InventoryMenu.BLOCK_ATLAS));
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        for (BlockPos at : area) {
            float r = Mth.sin(ticks / 2.0F + at.getX()) * 0.2F + 0.3F;
            float g = Mth.sin(ticks / 3.0F + at.getY()) * 0.2F + 0.3F;
            float b = Mth.sin(ticks / 4.0F + at.getZ()) * 0.2F + 0.8F;
            pose.pushPose();
            pose.translate(at.getX() - camera.x, at.getY() - camera.y, at.getZ() - camera.z);
            PoseStack.Pose matrix = pose.last();
            for (Direction side : Direction.values()) {
                if (area.contains(at.relative(side))) {
                    continue;
                }
                TextureAtlasSprite piece = atlas.apply(ThaumicRekindled.id("block/warded_glass_" + (piece(area, at, side) + 1)));
                // the original added its tint to the glass (GL_ADD); a white pass and a tinted pass stand in for it
                face(glass, matrix, side, piece, 1.0F, 1.0F, 1.0F);
                face(glass, matrix, side, piece, r, g, b);
            }
            pose.popPose();
        }
    }

    private static int piece(Set<BlockPos> area, BlockPos at, Direction side) {
        int[][] around = WardedGlassModel.around(side);
        int mask = 0;
        for (int bit = 0; bit < 8; bit++) {
            if (area.contains(at.offset(around[bit][0], around[bit][1], around[bit][2]))) {
                mask |= 1 << bit;
            }
        }
        return WardedGlassModel.PIECE_BY_NEIGHBOURS[mask];
    }

    private static void face(VertexConsumer buffer, PoseStack.Pose matrix, Direction side, TextureAtlasSprite piece,
            float r, float g, float b) {
        for (float[] corner : FACES[side.get3DDataValue()]) {
            float u = switch (side) {
                case DOWN, UP, SOUTH -> corner[0];
                case NORTH -> 1.0F - corner[0];
                case WEST -> corner[2];
                case EAST -> 1.0F - corner[2];
            };
            float v = switch (side) {
                case UP -> corner[2];
                case DOWN -> 1.0F - corner[2];
                default -> 1.0F - corner[1];
            };
            buffer.addVertex(matrix, corner[0] * 1.002F - 0.001F, corner[1] * 1.002F - 0.001F,
                    corner[2] * 1.002F - 0.001F).setColor(r, g, b, 0.2F).setUv(piece.getU(u), piece.getV(v))
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(matrix, side.getStepX(), side.getStepY(), side.getStepZ());
        }
    }

    public static void axes(PoseStack pose, MultiBufferSource buffers, Vec3 camera, BlockPos at, int ticks,
            boolean x, boolean y, boolean z) {
        if (!x && !y && !z) {
            return;
        }
        float r = Mth.sin(ticks / 4.0F + at.getX()) * 0.2F + 0.3F;
        float g = Mth.sin(ticks / 3.0F + at.getY()) * 0.2F + 0.3F;
        float b = Mth.sin(ticks / 2.0F + at.getZ()) * 0.2F + 0.8F;
        VertexConsumer buffer = buffers.getBuffer(LegacyRenderTypes.glowThrough(ARROWS));
        pose.pushPose();
        pose.translate(at.getX() + 0.5 - camera.x, at.getY() + 0.5 - camera.y, at.getZ() + 0.5 - camera.z);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        if (x) {
            pose.pushPose();
            arrow(buffer, pose, r, g, b);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            arrow(buffer, pose, r, g, b);
            pose.popPose();
        }
        if (z) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            arrow(buffer, pose, r, g, b);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            arrow(buffer, pose, r, g, b);
            pose.popPose();
        }
        if (y) {
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            arrow(buffer, pose, r, g, b);
            pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            arrow(buffer, pose, r, g, b);
        }
        pose.popPose();
    }

    private static void arrow(VertexConsumer buffer, PoseStack pose, float r, float g, float b) {
        PoseStack.Pose matrix = pose.last();
        corner(buffer, matrix, -0.5F, 0.5F, 0.0F, 1.0F, r, g, b);
        corner(buffer, matrix, 0.5F, 0.5F, 1.0F, 1.0F, r, g, b);
        corner(buffer, matrix, 0.5F, -0.5F, 1.0F, 0.0F, r, g, b);
        corner(buffer, matrix, -0.5F, -0.5F, 0.0F, 0.0F, r, g, b);
    }

    private static void corner(VertexConsumer buffer, PoseStack.Pose matrix, float x, float y, float u, float v,
            float r, float g, float b) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(r, g, b, 1.0F).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(matrix, 0, 0, 1);
    }
}
