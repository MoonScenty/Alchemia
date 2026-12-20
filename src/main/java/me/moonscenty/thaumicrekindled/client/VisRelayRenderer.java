package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aura.visnet.VisNode;
import me.moonscenty.thaumicrekindled.aura.visnet.VisRelayBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyMesh;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// TC4 TileVisRelayRenderer, with FXBeamPower drawn from the parent to here
public class VisRelayRenderer implements BlockEntityRenderer<VisRelayBlockEntity> {
    static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/vis_relay.png");
    private static final ResourceLocation BEAM = ThaumicRekindled.id("textures/misc/bore_beam_1.png");
    private static final ResourceLocation SHEET = ThaumicRekindled.id("textures/misc/legacy_particles.png");
    private static final LegacyCached<LegacyMesh> MESH = LegacyCached.flippedMesh(LegacyAssets.RELAY_MESH);
    private static final float BEAM_WIDTH = 0.15F * 0.7F;

    public VisRelayRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(VisRelayBlockEntity relay, float partial, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        Player viewer = Minecraft.getInstance().player;
        float age = viewer == null ? 0.0F : viewer.tickCount + partial;
        VisNode parent = relay.parentNode();
        draw(pose, buffers, relay.facing(), relay.colour(), parent != null,
                relay instanceof me.moonscenty.thaumicrekindled.aura.visnet.WorkbenchChargerBlockEntity, age, light, overlay);
        if (parent != null) {
            beam(relay, parent, pose, buffers, age);
        }
    }

    // the workbench charger: no base ring, four struts down to the bench
    static void draw(PoseStack pose, MultiBufferSource buffers, Direction facing, int colour, boolean linked,
            boolean charger, float age, int light, int overlay) {
        LegacyMesh mesh = MESH.get();
        if (mesh == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        switch (charger ? Direction.DOWN : facing) {
            case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(-90.0F));
            case UP -> pose.mulPose(Axis.XP.rotationDegrees(90.0F));
            case SOUTH -> pose.mulPose(Axis.YP.rotationDegrees(180.0F));
            case WEST -> pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            case EAST -> pose.mulPose(Axis.YP.rotationDegrees(-90.0F));
            default -> {
            }
        }
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(45.0F));
        VertexConsumer solid = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        if (charger) {
            mesh.render("RingFloat", pose.last(), solid, -1, light, overlay);
            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(180.0F));
            pose.translate(0.0F, 0.0F, 0.5F);
            for (int strut = 0; strut < 4; strut++) {
                mesh.render("Support", pose.last(), solid, -1, light, overlay);
                pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
            }
            pose.popPose();
        } else {
            pose.pushPose();
            pose.scale(0.75F, 0.75F, 0.75F);
            pose.translate(0.0F, 0.0F, -0.16F);
            mesh.render("RingBase", pose.last(), solid, -1, light, overlay);
            pose.popPose();
            mesh.render("RingFloat", pose.last(), solid, -1, light, overlay);
        }
        int tint = 0xFFFFFFFF;
        if (colour >= 0) {
            int c = VisRelayBlockEntity.COLOURS[colour];
            tint = 0xFF000000 | brighter(c >> 16) << 16 | brighter(c >> 8) << 8 | brighter(c);
        }
        float pulse = Mth.sin(age / 2.0F) * 0.05F + 0.95F;
        int glow = Math.min(LightTexture.FULL_BLOCK, (linked ? 50 : 0) + (int) (150.0F * pulse));
        mesh.render("Crystal", pose.last(), buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), tint,
                glow, overlay);
        pose.popPose();
    }

    // original divides by 200, so the crystal tint runs a little over full
    private static int brighter(int channel) {
        return Math.min(255, (channel & 0xFF) * 255 / 200);
    }

    private static void beam(VisRelayBlockEntity relay, VisNode parent, PoseStack pose, MultiBufferSource buffers,
            float age) {
        Minecraft client = Minecraft.getInstance();
        Vec3 origin = Vec3.atLowerCornerOf(relay.getBlockPos());
        Direction theirs = parent instanceof VisRelayBlockEntity up ? up.facing() : null;
        Vec3 from = Vec3.atCenterOf(parent.getBlockPos()).subtract(origin);
        if (theirs != null) {
            from = from.subtract(Vec3.atLowerCornerOf(theirs.getNormal()).scale(0.05));
        }
        Vec3 to = new Vec3(0.5, 0.5, 0.5).subtract(Vec3.atLowerCornerOf(relay.facing().getNormal()).scale(0.05));
        int range = client.options.graphicsMode().get().getId() > 0 ? 50 : 25;
        if (client.getCameraEntity() == null
                || client.getCameraEntity().position().distanceTo(from.add(origin)) > range) {
            return;
        }
        boolean lenses = client.player != null && NodeSight.wearsLenses(client.player);
        float opacity = relay.opacity();
        int red = (int) (relay.red() * 255);
        int green = (int) (relay.green() * 255);
        int blue = (int) (relay.blue() * 255);

        Vec3 along = to.subtract(from);
        float length = (float) along.length();
        float scroll = -age * 0.2F - Mth.floor(-age * 0.1F);
        int alpha = (int) (Mth.clamp(opacity * (lenses ? 1.0F : 0.1F), 0.0F, 1.0F) * 255);
        VertexConsumer buffer = buffers.getBuffer(LegacyRenderTypes.glowBothSides(BEAM));
        pose.pushPose();
        pose.translate(from.x, from.y, from.z);
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), along.toVector3f().normalize()));
        for (int side = 0; side < 2; side++) {
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
            Matrix4f matrix = pose.last().pose();
            float v0 = -1.0F + scroll + side / 3.0F;
            float v1 = length + v0;
            vertex(buffer, pose, matrix, -BEAM_WIDTH, length, 1.0F, v1, red, green, blue, alpha);
            vertex(buffer, pose, matrix, -BEAM_WIDTH, 0.0F, 1.0F, v0, red, green, blue, alpha);
            vertex(buffer, pose, matrix, BEAM_WIDTH, 0.0F, 0.0F, v0, red, green, blue, alpha);
            vertex(buffer, pose, matrix, BEAM_WIDTH, length, 0.0F, v1, red, green, blue, alpha);
        }
        pose.popPose();

        // original renderFlare: a spark from the particle sheet where the beam lands
        int frame = (int) age % 16;
        float u0 = frame / 16.0F;
        float u1 = u0 + 0.0624375F;
        float v0 = 0.3125F;
        float v1 = v0 + 0.0624375F;
        float size = 0.66F * opacity;
        int flare = (int) (Mth.clamp(opacity * (lenses ? 1.0F : 0.2F), 0.0F, 1.0F) * 255);
        VertexConsumer spark = buffers.getBuffer(LegacyRenderTypes.glow(SHEET));
        pose.pushPose();
        pose.translate(to.x, to.y, to.z);
        pose.mulPose(client.getEntityRenderDispatcher().cameraOrientation());
        Matrix4f matrix = pose.last().pose();
        vertex(spark, pose, matrix, -size, -size, u1, v1, red, green, blue, flare);
        vertex(spark, pose, matrix, -size, size, u1, v0, red, green, blue, flare);
        vertex(spark, pose, matrix, size, size, u0, v0, red, green, blue, flare);
        vertex(spark, pose, matrix, size, -size, u0, v1, red, green, blue, flare);
        pose.popPose();
    }

    private static void vertex(VertexConsumer buffer, PoseStack pose, Matrix4f matrix, float x, float y, float u,
            float v, int red, int green, int blue, int alpha) {
        buffer.addVertex(matrix, x, y, 0.0F).setColor(red, green, blue, alpha).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose.last(), 0.0F, 0.0F, 1.0F);
    }

    @Override
    public boolean shouldRenderOffScreen(VisRelayBlockEntity relay) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(VisRelayBlockEntity relay) {
        return new AABB(relay.getBlockPos()).inflate(9.0);
    }
}
