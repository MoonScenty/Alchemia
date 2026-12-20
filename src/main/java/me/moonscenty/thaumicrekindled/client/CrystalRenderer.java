package me.moonscenty.thaumicrekindled.client;

import java.util.Random;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.CrystalBlock;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.block.StrangeCrystalBlock;
import me.moonscenty.thaumicrekindled.block.entity.CrystalBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

// original TileCrystalRenderer and TileEldritchCrystalRenderer
public class CrystalRenderer implements BlockEntityRenderer<CrystalBlockEntity> {
    private static final ResourceLocation CLUSTER = ThaumicRekindled.id("textures/entity/crystal.png");
    private static final ResourceLocation STRANGE = ThaumicRekindled.id("textures/entity/strange_crystals.png");
    private static final ResourceLocation CRUST = ThaumicRekindled.id("textures/block/crusted_stone.png");
    private static final LegacyCached<ModelPart> SHARD = LegacyCached.field(LegacyAssets.CRYSTAL, "Crystal");
    private static final LegacyCached<LegacyMesh> STRANGE_MESH = LegacyCached.flippedMesh(LegacyAssets.STRANGE_CRYSTALS_MESH);
    // original: the mixed cluster's middle shard takes colour 5
    private static final int MIXED_CORE = CrystalType.ORDER.colour();

    public CrystalRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(CrystalBlockEntity crystal, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        BlockState state = crystal.getBlockState();
        BlockPos pos = crystal.getBlockPos();
        if (state.getBlock() instanceof CrystalBlock cluster) {
            drawCluster(pose, buffers, cluster.getType(), state.getValue(CrystalBlock.FACING),
                    pos.getX() + pos.getY() * pos.getZ(), ticks());
        } else if (state.getBlock() instanceof StrangeCrystalBlock) {
            drawStrange(pose, buffers, state.getValue(StrangeCrystalBlock.FACING),
                    Math.floorMod(pos.hashCode(), 4), ticks(), light, overlay);
        }
    }

    private static int ticks() {
        var player = Minecraft.getInstance().player;
        return player == null ? 0 : player.tickCount;
    }

    // original metadata for the seed: the six primals in order, then the mixed one
    private static int metadata(CrystalType type) {
        return type == null ? 6 : type.ordinal();
    }

    public static void drawCluster(PoseStack pose, MultiBufferSource buffers, CrystalType type, Direction facing,
            int place, int ticks) {
        ModelPart shard = SHARD.get();
        if (shard == null) {
            return;
        }
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentCull(CLUSTER));
        int colour = type == null ? MIXED_CORE : type.colour();
        Random random = new Random(metadata(type) + place);
        drawShard(pose, buffer, shard, facing, (random.nextFloat() - random.nextFloat()) * 5.0F,
                (random.nextFloat() - random.nextFloat()) * 5.0F, random, colour, 1.1F, ticks);
        for (int a = 1; a < 6; a++) {
            if (type == null) {
                colour = CrystalType.values()[a == 5 ? 5 : a - 1].colour();
            }
            int around = random.nextInt(36) + 72 * a;
            int tilt = 15 + random.nextInt(15);
            drawShard(pose, buffer, shard, facing, around, tilt, random, colour, 0.8F, ticks);
        }
    }

    private static void drawShard(PoseStack pose, VertexConsumer buffer, ModelPart shard, Direction facing,
            float around, float tilt, Random random, int colour, float size, int ticks) {
        float shade = Mth.sin((ticks + random.nextInt(10)) / (5.0F + random.nextFloat())) * 0.075F + 0.925F;
        float r = Math.min(1.0F, (colour >> 16 & 0xFF) / 220.0F);
        float g = Math.min(1.0F, (colour >> 8 & 0xFF) / 220.0F);
        float b = Math.min(1.0F, (colour & 0xFF) / 220.0F);
        pose.pushPose();
        standOn(pose, facing);
        pose.mulPose(Axis.YP.rotationDegrees(around));
        pose.mulPose(Axis.XP.rotationDegrees(tilt));
        pose.scale((0.15F + random.nextFloat() * 0.075F) * size, (0.5F + random.nextFloat() * 0.1F) * size,
                (0.15F + random.nextFloat() * 0.05F) * size);
        int light = (int) (210.0F * shade);
        int argb = 0xFF000000 | (int) (r * 255) << 16 | (int) (g * 255) << 8 | (int) (b * 255);
        shard.render(pose, buffer, light, OverlayTexture.NO_OVERLAY, argb);
        pose.popPose();
    }

    // original translateFromOrientation: the shards rise from the face they were set on
    private static void standOn(PoseStack pose, Direction facing) {
        switch (facing) {
            case DOWN -> {
                pose.translate(0.5F, 1.3F, 0.5F);
                pose.mulPose(Axis.XP.rotationDegrees(180.0F));
            }
            case UP -> pose.translate(0.5F, -0.3F, 0.5F);
            case NORTH -> {
                pose.translate(0.5F, 0.5F, 1.3F);
                pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            }
            case SOUTH -> {
                pose.translate(0.5F, 0.5F, -0.3F);
                pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            }
            case WEST -> {
                pose.translate(1.3F, 0.5F, 0.5F);
                pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            }
            case EAST -> {
                pose.translate(-0.3F, 0.5F, 0.5F);
                pose.mulPose(Axis.ZP.rotationDegrees(-90.0F));
            }
        }
    }

    private static void drawStrange(PoseStack pose, MultiBufferSource buffers, Direction facing, int turn, int ticks,
            int light, int overlay) {
        LegacyMesh mesh = STRANGE_MESH.get();
        if (mesh == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        switch (facing) {
            case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            case UP -> pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case NORTH -> pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            case WEST -> pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            case SOUTH -> {
            }
        }
        pose.translate(0.0F, 0.0F, -0.5F);
        pose.mulPose(Axis.ZP.rotationDegrees(90.0F * turn));
        mesh.render("Base", pose.last(), buffers.getBuffer(RenderType.entityCutoutNoCull(CRUST)), -1, light,
                overlay);
        float shade = Mth.sin(ticks / 6.0F) * 0.075F + 0.925F;
        mesh.render("Crystal", pose.last(), buffers.getBuffer(RenderType.entityTranslucentCull(STRANGE)),
                0xB3FFFFFF, (int) (210.0F * shade), overlay);
        pose.popPose();
    }
}
