package me.moonscenty.thaumicrekindled.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchLockBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class EldritchLockRenderer implements BlockEntityRenderer<EldritchLockBlockEntity> {
    private static final ResourceLocation FRONT = ThaumicRekindled.id("block/eldritch_lock");
    private static final ResourceLocation SIDE = ThaumicRekindled.id("block/ancient_doorway");
    // corners of each face as seen from outside: top left, top right, bottom right, bottom left
    private static final float[][][] FACES = {
        {{0, 0, 1}, {1, 0, 1}, {1, 0, 0}, {0, 0, 0}},
        {{0, 1, 0}, {1, 1, 0}, {1, 1, 1}, {0, 1, 1}},
        {{1, 1, 0}, {0, 1, 0}, {0, 0, 0}, {1, 0, 0}},
        {{0, 1, 1}, {1, 1, 1}, {1, 0, 1}, {0, 0, 1}},
        {{0, 1, 0}, {0, 1, 1}, {0, 0, 1}, {0, 0, 0}},
        {{1, 1, 1}, {1, 1, 0}, {1, 0, 0}, {1, 0, 1}}};
    private static final ResourceLocation ARM = ThaumicRekindled.id("textures/entity/eldritch_cube.png");
    private static final double STARS_IN_RANGE = 512.0;

    private static final LegacyCached<ModelPart> CUBE = LegacyCached.field(LegacyAssets.CUBE, "cube");
    private ItemStack tablet;

    public EldritchLockRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(EldritchLockBlockEntity lock, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        Direction facing = lock.facing();
        Minecraft minecraft = Minecraft.getInstance();
        float time = (minecraft.player == null ? 0 : minecraft.player.tickCount) + partial;
        block(lock, pose, buffers.getBuffer(RenderType.solid()), facing);
        ModelPart cube = CUBE.get();
        if (cube != null) {
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);

            VertexConsumer arms = buffers.getBuffer(RenderType.entityCutoutNoCull(ARM));
            for (int i = 0; i < 4; i++) {
                pose.pushPose();
                pose.mulPose(Axis.of(new org.joml.Vector3f(facing.getStepX(), facing.getStepY(), facing.getStepZ()))
                        .rotationDegrees(90.0F * i));
                int left = 5 - (lock.count() + i * 5) / 20;
                for (int j = 1; j < left; j++) {
                    pose.pushPose();
                    pose.translate(0.0F, 0.25F + 0.5F * j, 0.0F);
                    float s = Mth.sin((time + j * 10 + i * 20) / 20.0F) * 0.1F;
                    if (j == 1 || j == 4) {
                        s = s / 2.0F + 0.2F;
                    }
                    pose.scale(0.5F + s, 0.5F, 0.5F + s);
                    pose.translate(-0.5F, -0.5F, -0.5F);
                    cube.render(pose, arms, light, overlay);
                    pose.popPose();
                }
                pose.popPose();
            }
            pose.popPose();
        }

        if (lock.count() >= 0) {
            if (tablet == null) {
                tablet = new ItemStack(ModItems.RUNED_TABLET.get());
            }
            pose.pushPose();
            pose.translate(0.5F + facing.getStepX() * 0.525F, 0.5F, 0.5F + facing.getStepZ() * 0.525F);
            pose.mulPose(Axis.YP.rotationDegrees(switch (facing) {
                case NORTH -> 180.0F;
                case WEST -> 270.0F;
                case EAST -> 90.0F;
                default -> 0.0F;
            }));
            pose.scale(0.5F, 0.5F, 0.5F);
            minecraft.getItemRenderer().renderStatic(tablet, ItemDisplayContext.FIXED, light, overlay, pose, buffers,
                    lock.getLevel(), 0);
            pose.popPose();
        }

        if (minecraft.getCameraEntity() != null
                && minecraft.getCameraEntity().distanceToSqr(lock.getBlockPos().getCenter()) < STARS_IN_RANGE) {
            stars(pose, buffers.getBuffer(RenderType.endPortal()), facing);
        }
    }

    // original BlockEldritch meta 8: deco_2 on the face it looks out of, deco_3 on the rest
    private static void block(EldritchLockBlockEntity lock, PoseStack pose, VertexConsumer buffer, Direction facing) {
        if (lock.getLevel() == null) {
            return;
        }
        var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
        PoseStack.Pose last = pose.last();
        for (Direction side : Direction.values()) {
            BlockPos out = lock.getBlockPos().relative(side);
            if (lock.getLevel().getBlockState(out).isSolidRender(lock.getLevel(), out)) {
                continue;
            }
            TextureAtlasSprite sprite = atlas.apply(side == facing ? FRONT : SIDE);
            int light = LevelRenderer.getLightColor(lock.getLevel(), out);
            int shade = (int) (lock.getLevel().getShade(side, true) * 255.0F);
            float[][] corners = FACES[side.get3DDataValue()];
            // original RenderBlocks: the bottom's v runs with z
            float[][] uv = side == Direction.DOWN ? new float[][] {{0, 1}, {1, 1}, {1, 0}, {0, 0}}
                    : new float[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
            for (int i = 0; i < 4; i++) {
                buffer.addVertex(last, corners[i][0], corners[i][1], corners[i][2])
                        .setColor(shade, shade, shade, 255)
                        .setUv(sprite.getU(uv[i][0]), sprite.getV(uv[i][1]))
                        .setLight(light)
                        .setNormal(last, side.getStepX(), side.getStepY(), side.getStepZ());
            }
        }
    }

    private static void stars(PoseStack pose, VertexConsumer buffer, Direction facing) {
        Matrix4f matrix = pose.last().pose();
        float low = -2.0F;
        float high = 3.0F;
        if (facing.getAxis() == Direction.Axis.Z) {
            for (float z : new float[] {-0.002F, 1.002F}) {
                quad(buffer, matrix, low, low, z, high, low, z, high, high, z, low, high, z);
                quad(buffer, matrix, low, high, z, high, high, z, high, low, z, low, low, z);
            }
        } else {
            for (float x : new float[] {-0.002F, 1.002F}) {
                quad(buffer, matrix, x, low, low, x, high, low, x, high, high, x, low, high);
                quad(buffer, matrix, x, low, high, x, high, high, x, high, low, x, low, low);
            }
        }
    }

    private static void quad(VertexConsumer buffer, Matrix4f matrix, float x1, float y1, float z1, float x2,
            float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4) {
        buffer.addVertex(matrix, x1, y1, z1);
        buffer.addVertex(matrix, x2, y2, z2);
        buffer.addVertex(matrix, x3, y3, z3);
        buffer.addVertex(matrix, x4, y4, z4);
    }

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public AABB getRenderBoundingBox(EldritchLockBlockEntity lock) {
        return lock.getRenderBoundingBox();
    }
}
