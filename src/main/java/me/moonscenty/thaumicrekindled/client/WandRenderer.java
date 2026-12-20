package me.moonscenty.thaumicrekindled.client;

import java.time.LocalDate;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyRenderTypes;
import me.moonscenty.thaumicrekindled.item.FocusItem;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrade;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrades;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

// original ItemWandRenderer + ModelWand
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public class WandRenderer extends BlockEntityWithoutLevelRenderer {
    public static final ModelResourceLocation STAFF = ModelResourceLocation.standalone(ThaumicRekindled.id("item/staff"));
    private static final ResourceLocation ORB = ThaumicRekindled.id("textures/item/wand/focus_orb.png");
    private static final ResourceLocation ORB_HALLOWEEN = ThaumicRekindled.id("textures/item/wand/focus_orb_halloween.png");
    private static final ResourceLocation SCRIPT = ThaumicRekindled.id("textures/misc/script.png");
    private static final LegacyCached<ModelPart[]> PARTS = LegacyCached.fields(LegacyAssets.WAND, "Rod", "Focus",
            "Cap", "CapBottom");
    private static final List<String> ORNAMENTED = List.of("hellbat", "trade", "warding");
    private static final List<String> DEEP = List.of("pech", "hole", "primal", "warding");
    // the item transforms were set for a wand this size, centred here
    private static final float SHRINK = 0.8F;
    private static final float WAND_MIDDLE = 1.1315F;
    private static final float STAFF_MIDDLE = 1.595F;

    private static WandRenderer instance;
    @Nullable
    private static LivingEntity holder;

    private WandRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static WandRenderer get() {
        if (instance == null) {
            instance = new WandRenderer();
        }
        return instance;
    }

    // third person hands carry no wielder, so remember whose turn it is
    @SubscribeEvent
    public static void before(RenderLivingEvent.Pre<?, ?> event) {
        holder = event.getEntity();
    }

    @SubscribeEvent
    public static void after(RenderLivingEvent.Post<?, ?> event) {
        holder = null;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        ModelPart[] parts = PARTS.get();
        if (parts == null) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        boolean staff = WandItem.isStaff(stack);
        boolean firstPerson = context.firstPerson();
        LivingEntity wielder = firstPerson ? client.player
                : context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                        || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND ? holder : null;
        float partial = client.getTimer().getGameTimeDeltaPartialTick(false);
        int ticks = client.player == null ? 0 : client.player.tickCount;

        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        pose.scale(SHRINK, SHRINK, SHRINK);
        pose.translate(0.0F, (staff ? STAFF_MIDDLE : WAND_MIDDLE) - 0.5F, 0.0F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        if (wielder != null && wielder.isUsingItem() && wielder.getUseItem().is(stack.getItem())) {
            raise(pose, wielder, stack, firstPerson, partial);
        }
        draw(stack, staff, parts, pose, buffers, light, ticks);
        pose.popPose();
    }

    private static void raise(PoseStack pose, LivingEntity wielder, ItemStack stack, boolean firstPerson,
            float partial) {
        float used = wielder.getTicksUsingItem() + partial;
        float t = Math.min(used, 3.0F);
        pose.translate(0.0F, 1.0F, 0.0F);
        if (!firstPerson) {
            pose.mulPose(Axis.ZP.rotationDegrees(33.0F));
        } else {
            pose.mulPose(Axis.XP.rotationDegrees(10.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(10.0F));
        }
        pose.mulPose(Axis.XN.rotationDegrees(60.0F * (t / 3.0F)));
        switch (animation(wielder, stack)) {
            case WAVE -> {
                pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(used / 10.0F) * 10.0F));
                pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(used / 15.0F) * 10.0F));
            }
            case CHARGE -> {
                pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(used / 0.8F)));
                pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(used / 0.7F)));
            }
            case NONE -> {
            }
        }
        pose.translate(0.0F, -1.0F, 0.0F);
    }

    private enum Animation {
        NONE, WAVE, CHARGE
    }

    // original getAnimation: excavation, plain fire and plain shock charge; every other focus waves
    private static Animation animation(LivingEntity wielder, ItemStack wand) {
        if (me.moonscenty.thaumicrekindled.aura.node.NodeTapping.tapping(wielder)) {
            return Animation.WAVE;
        }
        ItemStack focus = WandItem.focus(wand);
        if (focus.isEmpty()) {
            return Animation.NONE;
        }
        String name = focusName(focus);
        boolean charges = name.equals("excavation")
                || name.equals("fire") && !FocusUpgrades.has(focus, FocusUpgrade.FIREBALL)
                || name.equals("shock") && !FocusUpgrades.has(focus, FocusUpgrade.EARTH_SHOCK);
        return charges ? Animation.CHARGE : Animation.WAVE;
    }

    private static String focusName(ItemStack focus) {
        return BuiltInRegistries.ITEM.getKey(focus.getItem()).getPath().substring("focus_".length());
    }

    private static void draw(ItemStack stack, boolean staff, ModelPart[] parts, PoseStack pose,
            MultiBufferSource buffers, int light, int ticks) {
        ModelPart rod = parts[0];
        ModelPart orb = parts[1];
        ModelPart cap = parts[2];
        ModelPart capBottom = parts[3];
        boolean sceptre = WandItem.isSceptre(stack);
        ResourceLocation rodLook = WandItem.rod(stack).texture();
        ResourceLocation capId = ModWandParts.CAPS.getKey(WandItem.cap(stack));
        ResourceLocation rodId = ModWandParts.RODS.getKey(WandItem.rod(stack));

        pose.pushPose();
        if (staff) {
            pose.translate(0.0F, 0.2F, 0.0F);
        }
        pose.pushPose();
        boolean glowing = rodId != null && rodId.getPath().startsWith("blaze");
        int rodLight = glowing ? (int) (200.0F + Mth.sin(ticks) * 5.0F + 5.0F) : light;
        if (staff) {
            pose.translate(0.0F, -0.1F, 0.0F);
            pose.scale(1.2F, 2.0F, 1.2F);
        }
        rod.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(sheet(rodLook))), rodLight,
                OverlayTexture.NO_OVERLAY);
        pose.popPose();

        if (capId != null) {
            VertexConsumer caps = buffers.getBuffer(RenderType.entityCutoutNoCull(
                    sheet(ThaumicRekindled.id("item/wand/cap_" + capId.getPath()))));
            pose.pushPose();
            if (staff) {
                pose.scale(1.3F, 1.1F, 1.3F);
            } else {
                pose.scale(1.2F, 1.0F, 1.2F);
            }
            if (sceptre) {
                pose.pushPose();
                pose.scale(1.3F, 1.3F, 1.3F);
                cap.render(pose, caps, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
                pose.pushPose();
                pose.translate(0.0F, 0.3F, 0.0F);
                pose.scale(1.0F, 0.66F, 1.0F);
                cap.render(pose, caps, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            } else {
                cap.render(pose, caps, light, OverlayTexture.NO_OVERLAY);
            }
            if (staff) {
                pose.translate(0.0F, 0.225F, 0.0F);
                pose.pushPose();
                pose.scale(1.0F, 0.66F, 1.0F);
                cap.render(pose, caps, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
                pose.translate(0.0F, 0.65F, 0.0F);
            }
            capBottom.render(pose, caps, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }

        ItemStack focus = WandItem.focus(stack);
        if (focus.getItem() instanceof FocusItem fitted) {
            String name = focusName(focus);
            var atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
            if (ORNAMENTED.contains(name)) {
                TextureAtlasSprite ornament = atlas.apply(ThaumicRekindled.id("item/wand/focus_" + name + "_ornament"));
                pose.pushPose();
                pose.mulPose(Axis.XP.rotationDegrees(180.0F));
                for (int turn = 0; turn < 2; turn++) {
                    pose.pushPose();
                    pose.mulPose(Axis.YP.rotationDegrees(90.0F * turn));
                    pose.translate(-0.25F, -0.1F, 0.0275F);
                    pose.scale(0.5F, 0.5F, 0.5F);
                    flatIcon(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS)),
                            ornament, 0.1F, light);
                    pose.popPose();
                }
                pose.popPose();
            }
            float alpha = 0.95F;
            if (DEEP.contains(name)) {
                pose.pushPose();
                if (staff) {
                    pose.translate(0.0F, -0.15F, 0.0F);
                    pose.scale(0.165F, 0.1765F, 0.165F);
                } else {
                    pose.translate(0.0F, -0.09F, 0.0F);
                    pose.scale(0.16F, 0.16F, 0.16F);
                }
                cube(pose, buffers.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS)),
                        atlas.apply(ThaumicRekindled.id("item/wand/focus_" + name + "_depth")), light);
                pose.popPose();
                alpha = 0.6F;
            }
            pose.pushPose();
            if (staff) {
                pose.translate(0.0F, -0.0475F, 0.0F);
                pose.scale(0.525F, 0.5525F, 0.525F);
            } else {
                pose.scale(0.5F, 0.5F, 0.5F);
            }
            int colour = (int) (alpha * 255.0F) << 24 | fitted.base().colour() & 0xFFFFFF;
            int glow = (int) (195.0F + Mth.sin(ticks / 3.0F) * 10.0F + 10.0F);
            boolean halloween = me.moonscenty.thaumicrekindled.worldgen.HalloweenSpawnsModifier.isHalloween(LocalDate.now());
            orb.render(pose, buffers.getBuffer(RenderType.entityTranslucent(halloween ? ORB_HALLOWEEN : ORB)), glow,
                    OverlayTexture.NO_OVERLAY, colour);
            pose.popPose();
        }

        if (sceptre) {
            for (int rune = 0; rune < 10; rune++) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(36 * rune + ticks));
                rune(pose, buffers, 0.16F, -0.01F, -0.125F, rune, ticks);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    private static ResourceLocation sheet(ResourceLocation look) {
        return look.withPath(path -> "textures/" + path + "_mat.png");
    }

    private static void rune(PoseStack pose, MultiBufferSource buffers, float x, float y, float z, int rune,
            int ticks) {
        float r = Mth.sin((ticks + rune * 5) / 5.0F) * 0.1F + 0.88F;
        float g = Mth.sin((ticks + rune * 5) / 7.0F) * 0.1F + 0.63F;
        float alpha = Mth.sin((ticks + rune * 5) / 10.0F) * 0.2F;
        int colour = (int) ((alpha + 0.6F) * 255.0F) << 24 | (int) (r * 255.0F) << 16 | (int) (g * 255.0F) << 8
                | (int) (0.2F * 255.0F);
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(90.0F));
        pose.translate(x, y, z);
        float u0 = 0.0625F * rune;
        float u1 = u0 + 0.0625F;
        float s = 0.06F + alpha / 40.0F;
        VertexConsumer buffer = buffers.getBuffer(LegacyRenderTypes.glowBothSides(SCRIPT));
        var at = pose.last();
        vertex(buffer, at, -s, s, 0.0F, u1, 1.0F, colour, 0xF000F0, 0.0F, 0.0F, 1.0F);
        vertex(buffer, at, s, s, 0.0F, u1, 0.0F, colour, 0xF000F0, 0.0F, 0.0F, 1.0F);
        vertex(buffer, at, s, -s, 0.0F, u0, 0.0F, colour, 0xF000F0, 0.0F, 0.0F, 1.0F);
        vertex(buffer, at, -s, -s, 0.0F, u0, 1.0F, colour, 0xF000F0, 0.0F, 0.0F, 1.0F);
        pose.popPose();
    }

    // original ItemRenderer.renderItemIn2D(maxU, minV, minU, maxV): faces at z 0 and -depth, a strip per texel
    static void flatIcon(PoseStack pose, VertexConsumer buffer, TextureAtlasSprite icon, float depth, int light) {
        float u1 = icon.getU1();
        float v0 = icon.getV0();
        float u0 = icon.getU0();
        float v1 = icon.getV1();
        int w = icon.contents().width();
        int h = icon.contents().height();
        var at = pose.last();
        int c = -1;
        vertex(buffer, at, 0, 0, 0, u1, v1, c, light, 0, 0, 1);
        vertex(buffer, at, 1, 0, 0, u0, v1, c, light, 0, 0, 1);
        vertex(buffer, at, 1, 1, 0, u0, v0, c, light, 0, 0, 1);
        vertex(buffer, at, 0, 1, 0, u1, v0, c, light, 0, 0, 1);
        vertex(buffer, at, 0, 1, -depth, u1, v0, c, light, 0, 0, -1);
        vertex(buffer, at, 1, 1, -depth, u0, v0, c, light, 0, 0, -1);
        vertex(buffer, at, 1, 0, -depth, u0, v1, c, light, 0, 0, -1);
        vertex(buffer, at, 0, 0, -depth, u1, v1, c, light, 0, 0, -1);
        float halfU = 0.5F * (u1 - u0) / w;
        float halfV = 0.5F * (v1 - v0) / h;
        for (int k = 0; k < w; k++) {
            float x = (float) k / w;
            float u = u1 + (u0 - u1) * x - halfU;
            vertex(buffer, at, x, 0, -depth, u, v1, c, light, -1, 0, 0);
            vertex(buffer, at, x, 0, 0, u, v1, c, light, -1, 0, 0);
            vertex(buffer, at, x, 1, 0, u, v0, c, light, -1, 0, 0);
            vertex(buffer, at, x, 1, -depth, u, v0, c, light, -1, 0, 0);
            float next = x + 1.0F / w;
            vertex(buffer, at, next, 1, -depth, u, v0, c, light, 1, 0, 0);
            vertex(buffer, at, next, 1, 0, u, v0, c, light, 1, 0, 0);
            vertex(buffer, at, next, 0, 0, u, v1, c, light, 1, 0, 0);
            vertex(buffer, at, next, 0, -depth, u, v1, c, light, 1, 0, 0);
        }
        for (int k = 0; k < h; k++) {
            float y = (float) k / h;
            float v = v1 + (v0 - v1) * y - halfV;
            float next = y + 1.0F / h;
            vertex(buffer, at, 0, next, 0, u1, v, c, light, 0, 1, 0);
            vertex(buffer, at, 1, next, 0, u0, v, c, light, 0, 1, 0);
            vertex(buffer, at, 1, next, -depth, u0, v, c, light, 0, 1, 0);
            vertex(buffer, at, 0, next, -depth, u1, v, c, light, 0, 1, 0);
            vertex(buffer, at, 1, y, 0, u0, v, c, light, 0, -1, 0);
            vertex(buffer, at, 0, y, 0, u1, v, c, light, 0, -1, 0);
            vertex(buffer, at, 0, y, -depth, u1, v, c, light, 0, -1, 0);
            vertex(buffer, at, 1, y, -depth, u0, v, c, light, 0, -1, 0);
        }
    }

    // original BlockRenderer.drawFaces: a whole block about the origin with one icon on every face
    private static void cube(PoseStack pose, VertexConsumer buffer, TextureAtlasSprite icon, int light) {
        float u0 = icon.getU0();
        float u1 = icon.getU1();
        float v0 = icon.getV0();
        float v1 = icon.getV1();
        var at = pose.last();
        float a = -0.5F;
        float b = 0.5F;
        int c = -1;
        vertex(buffer, at, a, a, b, u0, v1, c, light, 0, -1, 0);
        vertex(buffer, at, a, a, a, u0, v0, c, light, 0, -1, 0);
        vertex(buffer, at, b, a, a, u1, v0, c, light, 0, -1, 0);
        vertex(buffer, at, b, a, b, u1, v1, c, light, 0, -1, 0);
        vertex(buffer, at, b, b, b, u1, v1, c, light, 0, 1, 0);
        vertex(buffer, at, b, b, a, u1, v0, c, light, 0, 1, 0);
        vertex(buffer, at, a, b, a, u0, v0, c, light, 0, 1, 0);
        vertex(buffer, at, a, b, b, u0, v1, c, light, 0, 1, 0);
        vertex(buffer, at, a, b, a, u1, v0, c, light, 0, 0, -1);
        vertex(buffer, at, b, b, a, u0, v0, c, light, 0, 0, -1);
        vertex(buffer, at, b, a, a, u0, v1, c, light, 0, 0, -1);
        vertex(buffer, at, a, a, a, u1, v1, c, light, 0, 0, -1);
        vertex(buffer, at, a, b, b, u0, v0, c, light, 0, 0, 1);
        vertex(buffer, at, a, a, b, u0, v1, c, light, 0, 0, 1);
        vertex(buffer, at, b, a, b, u1, v1, c, light, 0, 0, 1);
        vertex(buffer, at, b, b, b, u1, v0, c, light, 0, 0, 1);
        vertex(buffer, at, a, b, b, u1, v0, c, light, -1, 0, 0);
        vertex(buffer, at, a, b, a, u0, v0, c, light, -1, 0, 0);
        vertex(buffer, at, a, a, a, u0, v1, c, light, -1, 0, 0);
        vertex(buffer, at, a, a, b, u1, v1, c, light, -1, 0, 0);
        vertex(buffer, at, b, a, b, u0, v1, c, light, 1, 0, 0);
        vertex(buffer, at, b, a, a, u1, v1, c, light, 1, 0, 0);
        vertex(buffer, at, b, b, a, u1, v0, c, light, 1, 0, 0);
        vertex(buffer, at, b, b, b, u0, v0, c, light, 1, 0, 0);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose at, float x, float y, float z, float u,
            float v, int colour, int light, float nx, float ny, float nz) {
        buffer.addVertex(at, x, y, z).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(at, nx, ny, nz);
    }

    // a staff takes the staff's item transforms
    public static final class Switch extends BakedModelWrapper<BakedModel> {
        private final net.minecraft.client.renderer.block.model.ItemOverrides overrides;

        public Switch(BakedModel wand) {
            super(wand);
            this.overrides = new net.minecraft.client.renderer.block.model.ItemOverrides() {
                @Override
                public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level,
                        @Nullable LivingEntity holder, int seed) {
                    return WandItem.isStaff(stack) ? Minecraft.getInstance().getModelManager().getModel(STAFF)
                            : wand;
                }
            };
        }

        @Override
        public net.minecraft.client.renderer.block.model.ItemOverrides getOverrides() {
            return overrides;
        }
    }
}
