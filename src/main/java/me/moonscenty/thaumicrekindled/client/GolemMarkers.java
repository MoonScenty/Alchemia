package me.moonscenty.thaumicrekindled.client;

import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemLink;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import me.moonscenty.thaumicrekindled.item.golem.GolemBellItem;
import me.moonscenty.thaumicrekindled.item.golem.GolemPlacerItem;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** Original's renderMarkedBlocks: a bell or placer in hand shows home, marks and the golem's links. */
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class GolemMarkers {
    private static final ResourceLocation MARK = ThaumicRekindled.id("textures/misc/golem_marker.png");
    private static final ResourceLocation HOME = ThaumicRekindled.id("textures/misc/golem_home.png");
    private static final ResourceLocation AIR = ThaumicRekindled.id("textures/misc/golem_marked_air.png");
    private static final ResourceLocation SCRIPT = ThaumicRekindled.id("textures/misc/script.png");
    private static final double SEEN_SQ = 4096.0;

    private GolemMarkers() {
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        ClientLevel level = minecraft.level;
        if (player == null || level == null) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        boolean bell = held.getItem() instanceof GolemBellItem;
        if (!bell && !(held.getItem() instanceof GolemPlacerItem)) {
            return;
        }
        List<GolemMarker> markers = held.get(ModDataComponents.GOLEM_MARKERS.get());
        if (markers == null) {
            return;
        }
        Golem golem = null;
        GolemLink link = null;
        if (bell) {
            link = GolemBellItem.link(held);
            golem = link != null && level.getEntity(link.golem()) instanceof Golem found ? found : null;
            if (golem == null) {
                return;
            }
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float time = System.nanoTime() / 30000000L;
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        if (link != null && player.distanceToSqr(Vec3.atLowerCornerOf(link.home())) < SEEN_SQ) {
            Vec3 face = Vec3.atCenterOf(link.home()).subtract(normal(link.facing()).scale(0.49));
            quad(pose, buffers.getBuffer(LegacyRenderTypes.glowBothSides(HOME)), face, link.facing(), 0.65F,
                    rainbow(time, link.facing(), 0));
        }
        for (GolemMarker marker : markers) {
            BlockPos marked = marker.pos();
            Direction side = marker.side();
            if (!marker.dimension().equals(level.dimension())
                    || player.distanceToSqr(Vec3.atLowerCornerOf(marked.relative(side))) >= SEEN_SQ) {
                continue;
            }
            int colour = colour(marker.colour(), time, side, 0);
            Vec3 face = Vec3.atCenterOf(marked).add(normal(side).scale(0.51));
            quad(pose, buffers.getBuffer(LegacyRenderTypes.glowBothSides(MARK)), face, side, 0.4F, colour);
            if (level.getBlockState(marked).isAir()) {
                for (Direction around : Direction.values()) {
                    Vec3 inner = Vec3.atCenterOf(marked).add(normal(around).scale(0.49));
                    quad(pose, buffers.getBuffer(LegacyRenderTypes.glowBothSides(AIR)), inner, around, 0.98F,
                            colour(marker.colour(), time, around, 0));
                }
            }
            if (golem != null && me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.GOLEM_LINK_QUALITY.get() >= 4) {
                link(pose, buffers.getBuffer(LegacyRenderTypes.glowBothSides(SCRIPT)), golem, marked, side,
                        marker.colour(), time, partial);
            }
        }
        pose.popPose();
        buffers.endBatch();
    }

    private static Vec3 normal(Direction side) {
        return new Vec3(side.getStepX(), side.getStepY(), side.getStepZ());
    }

    private static int rainbow(float time, Direction side, int step) {
        float offset = side.get3DDataValue() + step;
        float red = Mth.sin(time % 32767.0F / 12.0F + offset) * 0.2F + 0.8F;
        float green = Mth.sin(time % 32767.0F / 14.0F + offset) * 0.2F + 0.8F;
        float blue = Mth.sin(time % 32767.0F / 16.0F + offset) * 0.2F + 0.8F;
        return (int) (red * 255) << 16 | (int) (green * 255) << 8 | (int) (blue * 255);
    }

    private static int colour(int dye, float time, Direction side, int step) {
        return dye < 0 ? rainbow(time, side, step) : DyeColor.byId(dye).getFireworkColor();
    }

    private static void quad(PoseStack pose, VertexConsumer buffer, Vec3 centre, Direction side, float size,
            int rgb) {
        Vector3f across = side.getAxis() == Direction.Axis.Y ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
        Vector3f up = new Vector3f(side.getStepX(), side.getStepY(), side.getStepZ()).cross(across);
        across.mul(size / 2.0F);
        up.mul(size / 2.0F);
        Matrix4f matrix = pose.last().pose();
        float x = (float) centre.x;
        float y = (float) centre.y;
        float z = (float) centre.z;
        corner(buffer, matrix, x - across.x + up.x, y - across.y + up.y, z - across.z + up.z, 0, 1, rgb, 1.0F);
        corner(buffer, matrix, x + across.x + up.x, y + across.y + up.y, z + across.z + up.z, 1, 1, rgb, 1.0F);
        corner(buffer, matrix, x + across.x - up.x, y + across.y - up.y, z + across.z - up.z, 1, 0, rgb, 1.0F);
        corner(buffer, matrix, x - across.x - up.x, y - across.y - up.y, z - across.z - up.z, 0, 0, rgb, 1.0F);
    }

    private static void corner(VertexConsumer buffer, Matrix4f matrix, float x, float y, float z, float u, float v,
            int rgb, float alpha) {
        buffer.addVertex(matrix, x, y, z).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255,
                (int) (Mth.clamp(alpha, 0.0F, 1.0F) * 255)).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(0.0F, 1.0F, 0.0F);
    }

    // a wavering ribbon from the golem's head to the marked face, curling into the block at its end
    private static void link(PoseStack pose, VertexConsumer buffer, Golem golem, BlockPos marked, Direction side,
            int dye, float time, float partial) {
        int quality = me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.GOLEM_LINK_QUALITY.get();
        Vec3 from = golem.getPosition(partial);
        double headY = from.y + golem.getBbHeight();
        Vec3 corner = Vec3.atLowerCornerOf(marked.relative(side)).subtract(normal(side).scale(0.5));
        Vec3 face = corner.add(0.5, 0.5, 0.5).add(normal(side).scale(0.5)).subtract(from.x, headY, from.z);
        Vec3 centre = corner.add(0.5, 0.5, 0.5).subtract(from.x, headY, from.z);
        double dx0 = corner.x - from.x;
        double dy0 = corner.y - from.y;
        double dz0 = corner.z - from.z;
        float dist = (float) Math.sqrt(dx0 * dx0 + dy0 * dy0 + dz0 * dz0);
        float length = Math.round(dist) * quality;
        if (length <= 0.0F) {
            return;
        }
        Matrix4f matrix = pose.last().pose();
        float[] last = null;
        for (int i = 0; i <= length; i++) {
            float share = i / length;
            float rise = Math.min(0.75F, i * 1.5F / length);
            float fade = 1.0F - Math.abs(i - length / 2.0F) / (length / 2.0F);
            float into = 0.0F;
            double wave = side.get3DDataValue() * 20 + dist * (1.0F - share) * quality - time % 32767.0F / 5.0F;
            double dx = face.x + Mth.sin((float) ((corner.z % 16.0 + wave) / 4.0)) * 0.5F * fade;
            double dy = face.y + Mth.sin((float) ((corner.x % 16.0 + wave) / 3.0)) * 0.5F * fade;
            double dz = face.z + Mth.sin((float) ((corner.y % 16.0 + wave) / 2.0)) * 0.5F * fade;
            if (i > length - quality / 2) {
                double cx = centre.x + Mth.sin((float) ((corner.z % 16.0 + wave) / 4.0)) * 0.5F * fade;
                double cy = centre.y + Mth.sin((float) ((corner.x % 16.0 + wave) / 3.0)) * 0.5F * fade;
                double cz = centre.z + Mth.sin((float) ((corner.y % 16.0 + wave) / 2.0)) * 0.5F * fade;
                float stay = (length - i) / (quality / 2.0F);
                into = 1.0F - stay;
                dx = dx * stay + cx * into;
                dy = dy * stay + cy * into;
                dz = dz * stay + cz * into;
            }
            int rgb = colour(dye, time, side, i);
            float u = (1.0F - share) * dist - time * 0.005F;
            float[] here = {(float) (from.x + dx * share), (float) (headY + dy * share), (float) (from.z + dz * share),
                    u, rise * (1.0F - into), rgb};
            if (last != null) {
                int lastRgb = (int) last[5];
                corner(buffer, matrix, last[0], last[1] - 0.05F, last[2], last[3], 1, lastRgb, last[4]);
                corner(buffer, matrix, last[0], last[1] + 0.05F, last[2], last[3], 0, lastRgb, last[4]);
                corner(buffer, matrix, here[0], here[1] + 0.05F, here[2], here[3], 0, rgb, here[4]);
                corner(buffer, matrix, here[0], here[1] - 0.05F, here[2], here[3], 1, rgb, here[4]);
            }
            last = here;
        }
    }
}
