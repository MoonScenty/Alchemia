package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.ArcaneBoreBlock;
import me.moonscenty.thaumicrekindled.block.entity.ArcaneBoreBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ArcaneBoreRenderer implements BlockEntityRenderer<ArcaneBoreBlockEntity> {
    static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/bore.png");
    private static final ResourceLocation GLASS = ThaumicRekindled.id("textures/entity/jar.png");
    private static final ResourceLocation BEAM_GREEN = ThaumicRekindled.id("textures/misc/bore_beam_1.png");
    private static final ResourceLocation BEAM_ORANGE = ThaumicRekindled.id("textures/misc/bore_beam_2.png");
    private static final ResourceLocation VORTEX = ThaumicRekindled.id("textures/misc/vortex.png");
    // original setBrightness(200)
    private static final int VORTEX_LIGHT = 200;
    private static final String[] BASE = {"Base", "Side1", "Side2", "NozCrossbar"};
    private static final String[] NOZZLE = {"NozFront", "NozMid"};
    private static final String[] EMITTER = {"Cross1", "Cross3", "Cross2", "Rod"};

    private static final LegacyCached<ModelPart[]> BASE_PARTS = LegacyCached.fields(LegacyAssets.BORE, BASE);
    private static final LegacyCached<ModelPart[]> NOZZLE_PARTS = LegacyCached.fields(LegacyAssets.BORE, NOZZLE);
    private static final LegacyCached<ModelPart[]> EMITTER_PARTS =
            LegacyCached.fields(LegacyAssets.BORE_EMITTER, EMITTER);
    private static final LegacyCached<ModelPart> KNOB = LegacyCached.field(LegacyAssets.BORE_EMITTER, "Knob");
    private static final LegacyCached<ModelPart> CORE = LegacyCached.field(LegacyAssets.JAR, "Core");

    public ArcaneBoreRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ArcaneBoreBlockEntity bore, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        Direction facing = bore.getBlockState().getValue(ArcaneBoreBlock.FACING);
        boolean hanging = bore.getLevel() != null
                && bore.getLevel().getBlockState(bore.getBlockPos().above()).is(ModBlocks.ARCANE_BORE_BASE.get());
        float aimX = 0.0F;
        float aimZ = 0.0F;
        BlockPos target = bore.target();
        if (bore.working() && target != null) {
            float[] aim = aim(bore.getBlockPos(), target, facing);
            aimX = aim[0];
            aimZ = aim[1];
        }
        draw(pose, buffers, facing, hanging, bore.hasFocus(), bore.spin(partial), aimX, aimZ, light, overlay);
        if (bore.working() && target != null) {
            beams(pose, buffers, bore.getBlockPos(), target, bore.getLevel() == null ? 0.0F
                    : bore.getLevel().getGameTime() + partial);
        }
    }

    private static void vortex(PoseStack pose, VertexConsumer buffer, float down, float spin, float tilt, float size,
            float opacity) {
        pose.pushPose();
        pose.translate(0.0F, down, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(spin));
        pose.mulPose(Axis.YP.rotationDegrees(tilt));
        pose.scale(size, size, size);
        PoseStack.Pose at = pose.last();
        swirlCorner(buffer, at, -0.5F, 0.5F, 0.0F, 1.0F, opacity);
        swirlCorner(buffer, at, 0.5F, 0.5F, 1.0F, 1.0F, opacity);
        swirlCorner(buffer, at, 0.5F, -0.5F, 1.0F, 0.0F, opacity);
        swirlCorner(buffer, at, -0.5F, -0.5F, 0.0F, 0.0F, opacity);
        pose.popPose();
    }

    private static void swirlCorner(VertexConsumer buffer, PoseStack.Pose at, float x, float y, float u, float v,
            float opacity) {
        buffer.addVertex(at, x, y, 0.0F).setColor(1.0F, 1.0F, 1.0F, opacity).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(VORTEX_LIGHT).setNormal(at, 0.0F, 0.0F, 1.0F);
    }

    private static float[] turns(Direction facing) {
        return switch (facing) {
            case DOWN -> new float[] {0.0F, 180.0F};
            case UP -> new float[] {0.0F, 0.0F};
            case NORTH -> new float[] {270.0F, 90.0F};
            case SOUTH -> new float[] {90.0F, 90.0F};
            case WEST -> new float[] {0.0F, 90.0F};
            case EAST -> new float[] {180.0F, 90.0F};
        };
    }

    private static float[] aim(BlockPos bore, BlockPos target, Direction facing) {
        float[] turns = turns(facing);
        double dx = bore.getX() - target.getX();
        double dy = bore.getY() - target.getY();
        double dz = bore.getZ() - target.getZ();
        double across = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG);
        float pitch = (float) -(Mth.atan2(dy, across) * Mth.RAD_TO_DEG) + 90.0F;
        float x = Mth.wrapDegrees(turns[0]) + yaw;
        if (facing == Direction.EAST) {
            x = Mth.wrapDegrees(x);
        }
        float z = pitch - turns[1];
        if (facing.getAxis() == Direction.Axis.Y) {
            z += 180.0F;
        }
        return new float[] {Mth.wrapDegrees(x), Mth.wrapDegrees(z)};
    }

    static void draw(PoseStack pose, MultiBufferSource buffers, Direction facing, boolean hanging, boolean focus,
            float spin, float aimX, float aimZ, int light, int overlay) {
        ModelPart[] base = BASE_PARTS.get();
        ModelPart[] nozzle = NOZZLE_PARTS.get();
        ModelPart[] emitter = EMITTER_PARTS.get();
        ModelPart knob = KNOB.get();
        ModelPart core = CORE.get();
        if (base == null || nozzle == null || emitter == null || knob == null || core == null) {
            return;
        }
        float[] turns = turns(facing);
        VertexConsumer solid = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(turns[0] - aimX));
        pose.pushPose();
        if (hanging) {
            pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
        pose.translate(0.0F, -0.5F, 0.0F);
        for (ModelPart part : base) {
            part.render(pose, solid, light, overlay);
        }
        pose.popPose();
        pose.mulPose(Axis.ZP.rotationDegrees(turns[1] - aimZ));
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
        pose.translate(0.0F, -0.5F, 0.0F);
        for (ModelPart part : nozzle) {
            part.render(pose, solid, light, overlay);
        }
        pose.popPose();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        pose.translate(0.0F, 0.5F, 0.0F);
        if (focus) {
            knob.render(pose, solid, light, overlay);
        }
        for (ModelPart part : emitter) {
            part.render(pose, solid, light, overlay);
        }
        pose.popPose();
        // original: three swirls in the nozzle mouth, turning against each other
        net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
        float rotation = (minecraft.player == null ? 0 : minecraft.player.tickCount % 45)
                + minecraft.getTimer().getGameTimeDeltaPartialTick(false);
        VertexConsumer swirl = buffers.getBuffer(RenderType.entityTranslucent(VORTEX));
        vortex(pose, swirl, -0.17F, -rotation * 8.0F, 10.0F, 0.4F, 1.0F);
        vortex(pose, swirl, -0.21F, rotation * 8.0F, 10.0F, 0.3F, 0.8F);
        vortex(pose, swirl, -0.25F, -rotation * 8.0F, -10.0F, 0.2F, 0.8F);
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(180.0F));
        pose.translate(0.0F, 0.3F, 0.0F);
        pose.scale(0.6F, 0.6F, 0.6F);
        core.render(pose, buffers.getBuffer(RenderType.entityTranslucent(GLASS)), light, overlay);
        pose.popPose();
        pose.popPose();
    }

    private static void beams(PoseStack pose, MultiBufferSource buffers, BlockPos from, BlockPos to, float age) {
        Vec3 along = Vec3.atCenterOf(to).subtract(Vec3.atCenterOf(from));
        ribbon(pose, buffers.getBuffer(LegacyRenderTypes.glowBothSides(BEAM_GREEN)), along, 0.15F, age * 4.0F,
                0xFF00FF66, -age * 0.1F);
        ribbon(pose, buffers.getBuffer(LegacyRenderTypes.glowBothSides(BEAM_ORANGE)), along, 0.1F, -age * 3.0F,
                0xFFFF8855, age * 0.1F);
    }

    private static void ribbon(PoseStack pose, VertexConsumer buffer, Vec3 along, float width, float turn, int colour,
            float scroll) {
        float length = (float) along.length();
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        Vector3f dir = along.toVector3f().normalize();
        pose.mulPose(new org.joml.Quaternionf().rotationTo(new Vector3f(0, 1, 0), dir));
        pose.mulPose(Axis.YP.rotationDegrees(turn));
        for (int side = 0; side < 2; side++) {
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            Matrix4f matrix = pose.last().pose();
            float v0 = scroll;
            float v1 = scroll + length;
            corner(buffer, matrix, pose, -width, 0.0F, 0.0F, v0, colour);
            corner(buffer, matrix, pose, width, 0.0F, 1.0F, v0, colour);
            corner(buffer, matrix, pose, width, length, 1.0F, v1, colour);
            corner(buffer, matrix, pose, -width, length, 0.0F, v1, colour);
        }
        pose.popPose();
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, PoseStack pose, float x, float y, float u,
            float v, int colour) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0.0F, 0.0F, 1.0F);
    }

    @Override
    public boolean shouldRenderOffScreen(ArcaneBoreBlockEntity bore) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(ArcaneBoreBlockEntity bore) {
        return new AABB(bore.getBlockPos()).inflate(66.0);
    }
}
