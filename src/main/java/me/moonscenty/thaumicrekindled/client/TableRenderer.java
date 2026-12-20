package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.WoodenTableBlock;
import me.moonscenty.thaumicrekindled.block.entity.TableBlockEntity;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyAssets;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyCached;
import me.moonscenty.thaumicrekindled.client.legacy.LegacyModels;
import me.moonscenty.thaumicrekindled.client.legacy.model.LegacyModelBaker;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

// original TileTableRenderer: the far half of a research table is drawn by the other
public class TableRenderer implements BlockEntityRenderer<TableBlockEntity> {
    private static final ResourceLocation TEXTURE = ThaumicRekindled.id("textures/entity/table.png");
    private static final LegacyCached<ModelPart[]> PARTS = new LegacyCached<>(() -> LegacyModels.get(
            LegacyAssets.TABLE).map(read -> LegacyModelBaker.fields(read, "Top", "Leg1", "Leg2", "Crossbar"))
            .orElse(null));

    public TableRenderer(BlockEntityRendererProvider.Context context) {
    }

    public static void draw(PoseStack pose, MultiBufferSource buffers, boolean turned, int light, int overlay) {
        ModelPart[] parts = PARTS.get();
        if (parts == null) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5F, 1.0F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(180.0F));
        if (turned) {
            pose.mulPose(Axis.YP.rotationDegrees(90.0F));
        }
        var buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
        for (ModelPart part : parts) {
            part.render(pose, buffer, light, overlay);
        }
        pose.popPose();
    }

    @Override
    public void render(TableBlockEntity table, float partialTick, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        BlockState state = table.getBlockState();
        if (!state.getValue(WoodenTableBlock.JOINED)) {
            draw(pose, buffers, WoodenTableBlock.turned(state), light, overlay);
        }
    }
}
