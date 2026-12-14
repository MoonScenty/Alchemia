package me.moonscenty.alchemia.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.block.ResearchTableBlock;
import me.moonscenty.alchemia.block.entity.ResearchTableBlockEntity;
import me.moonscenty.alchemia.client.legacy.LegacyAssets;
import me.moonscenty.alchemia.client.legacy.LegacyCached;
import me.moonscenty.alchemia.client.legacy.LegacyModels;
import me.moonscenty.alchemia.client.legacy.model.LegacyModelBaker;
import me.moonscenty.alchemia.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ResearchTableRenderer implements BlockEntityRenderer<ResearchTableBlockEntity> {
    public static final ModelResourceLocation QUILL = ModelResourceLocation.standalone(Alchemia.id("block/research_table_quill"));
    private static final ResourceLocation LEGACY_TEXTURE = Alchemia.id("textures/entity/research_table.png");
    private static final ResourceLocation SCROLL_TEXTURE = Alchemia.id("textures/entity/research_table_scroll.png");
    private static final int RIBBON = 0xFF999999;
    private static final float LEGACY_QUILL_SCALE = 0.5F;
    private static final float LEGACY_QUILL_THICK = 0.0625F;

    private final Minecraft client = Minecraft.getInstance();
    private ItemStack carrier = ItemStack.EMPTY;

    private static final ResourceLocation PARCHMENT = Alchemia.id("textures/entity/research_table_parchment.png");
    private static final LegacyCached<ModelPart[]> BODY = new LegacyCached<>(() -> LegacyModels.get(
            LegacyAssets.RESEARCH_TABLE).map(read -> LegacyModelBaker.fields(read, "Top", "Leg1", "Leg2", "Leg3",
            "Leg4", "Crossbar")).orElse(null));
    private static final LegacyCached<Parts> PARTS = new LegacyCached<>(() -> LegacyModels.get(
            LegacyAssets.RESEARCH_TABLE).map(read -> new Parts(LegacyModelBaker.field(read, "Inkwell"),
            LegacyModelBaker.field(read, "ScrollTube"), LegacyModelBaker.field(read, "ScrollRibbon"))).orElse(null));

    // the item renderer skips empty stacks, so any stack carries the quill model
    private ItemStack carrier() {
        if (carrier.isEmpty()) {
            carrier = new ItemStack(ModItems.SCRIBING_TOOLS.get());
        }
        return carrier;
    }

    public ResearchTableRenderer(BlockEntityRendererProvider.Context context) {
    }

    // original TileResearchTableRenderer
    @Override
    public void render(ResearchTableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        BlockState state = table.getBlockState();
        ModelPart[] body = BODY.get();
        Parts parts = PARTS.get();
        if (body == null || parts == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 1.0F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(180F));
        pose.mulPose(Axis.YP.rotationDegrees(switch (state.getValue(ResearchTableBlock.FACING)) {
            case NORTH -> 270F;
            case SOUTH -> 90F;
            case WEST -> 180F;
            default -> 0F;
        }));
        var buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(LEGACY_TEXTURE));
        for (ModelPart part : body) {
            part.render(pose, buffer, light, OverlayTexture.NO_OVERLAY);
        }
        if (state.getValue(ResearchTableBlock.HAS_TOOLS)) {
            parts.inkwell().render(pose, buffers.getBuffer(RenderType.entityTranslucent(LEGACY_TEXTURE)), light,
                    OverlayTexture.NO_OVERLAY);
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(-90F));
            pose.mulPose(Axis.XP.rotationDegrees(180F));
            pose.translate(-0.17F, 0.1F, -0.15F);
            pose.mulPose(Axis.YP.rotationDegrees(15F));
            pose.scale(LEGACY_QUILL_SCALE, LEGACY_QUILL_SCALE, LEGACY_QUILL_SCALE);
            pose.translate(0.5F, 0.5F, -LEGACY_QUILL_THICK / 2F);
            pose.mulPose(Axis.YP.rotationDegrees(180F));
            client.getItemRenderer().render(carrier(), ItemDisplayContext.NONE, false, pose, buffers, light,
                    OverlayTexture.NO_OVERLAY, client.getModelManager().getModel(QUILL));
            pose.popPose();
        }
        var sheet = buffers.getBuffer(RenderType.entityTranslucent(PARCHMENT));
        for (int a = 0; a < 6; a++) {
            pose.pushPose();
            pose.translate(0.1F, -0.01F - a * 0.015F, 0.35F);
            pose.mulPose(Axis.XP.rotationDegrees(-90F));
            pose.mulPose(Axis.ZP.rotationDegrees(15 + a % 3 * 2));
            pose.scale(0.5F, 0.6F, 0.6F);
            var at = pose.last();
            sheet.addVertex(at, 0, 1, 0).setColor(-1).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(at, 0, 0, -1);
            sheet.addVertex(at, 1, 1, 0).setColor(-1).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(at, 0, 0, -1);
            sheet.addVertex(at, 1, 0, 0).setColor(-1).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(at, 0, 0, -1);
            sheet.addVertex(at, 0, 0, 0).setColor(-1).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(at, 0, 0, -1);
            pose.popPose();
        }
        if (state.getValue(ResearchTableBlock.HAS_NOTES)) {
            var scroll = buffers.getBuffer(RenderType.entityCutoutNoCull(SCROLL_TEXTURE));
            parts.scrollTube().render(pose, scroll, light, OverlayTexture.NO_OVERLAY);
            pose.pushPose();
            pose.scale(1.2F, 1.2F, 1.2F);
            parts.scrollRibbon().render(pose, scroll, light, OverlayTexture.NO_OVERLAY, ribbon(table));
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox(ResearchTableBlockEntity table) {
        return new net.minecraft.world.phys.AABB(table.getBlockPos()).inflate(1.0);
    }

    private record Parts(ModelPart inkwell, ModelPart scrollTube, ModelPart scrollRibbon) {
    }

    // original: the note's colour is its research's largest aspect
    private static int ribbon(ResearchTableBlockEntity table) {
        var note = me.moonscenty.alchemia.item.ResearchNoteItem.noteOn(
                table.getItem(ResearchTableBlockEntity.SLOT_NOTES));
        if (note == null || table.getLevel() == null) {
            return RIBBON;
        }
        var entry = table.getLevel().registryAccess()
                .registryOrThrow(me.moonscenty.alchemia.research.ModResearch.ENTRY_KEY).get(note.research());
        if (entry == null) {
            return RIBBON;
        }
        int colour = RIBBON;
        int highest = 0;
        for (var aspect : entry.requirements().asMap().entrySet()) {
            if (aspect.getValue() > highest) {
                highest = aspect.getValue();
                colour = 0xFF000000 | aspect.getKey().value().color();
            }
        }
        return colour;
    }
}
