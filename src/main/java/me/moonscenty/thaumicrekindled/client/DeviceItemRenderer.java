package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DeviceItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final DeviceItemRenderer INSTANCE = new DeviceItemRenderer();
    private static final JarRenderer JAR = new JarRenderer(null);

    private DeviceItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    private static float clientTicks() {
        var player = Minecraft.getInstance().player;
        return player == null ? 0.0F : player.tickCount;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        if (stack.getItem() instanceof net.minecraft.world.item.BlockItem item
                && item.getBlock() instanceof me.moonscenty.thaumicrekindled.block.CrystalBlock crystal) {
            // original BlockCrystalRenderer: turned a quarter, set on its foot
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
            pose.translate(-0.5F, -0.5F, -0.5F);
            CrystalRenderer.drawCluster(pose, buffers, crystal.getType(), Direction.UP, 0, (int) clientTicks());
            pose.popPose();
        } else if (stack.is(ModBlocks.WOODEN_TABLE.get().asItem())) {
            // original BlockTableRenderer turns every table a quarter in the hand
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
            pose.translate(-0.5F, -0.5F, -0.5F);
            TableRenderer.draw(pose, buffers, false, light, overlay);
            pose.popPose();
        } else if (stack.is(ModItems.BANNER.get()) || stack.is(ModItems.CRIMSON_BANNER.get())) {
            BannerRenderer.drawItem(stack, pose, buffers, light, overlay);
        } else if (stack.is(ModBlocks.ARCANE_WORKBENCH.get().asItem())) {
            // original BlockTableRenderer turns the worktable a quarter in the hand
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
            pose.translate(-0.5F, -0.5F, -0.5F);
            DeconstructionTableRenderer.drawTable(pose, buffers, ArcaneWorkbenchRenderer.TEXTURE, light, overlay);
            pose.popPose();
        } else if (stack.is(ModBlocks.FOCAL_MANIPULATOR.get().asItem())) {
            DeconstructionTableRenderer.drawTable(pose, buffers, FocalManipulatorRenderer.TEXTURE, light, overlay);
        } else if (stack.is(ModBlocks.DECONSTRUCTION_TABLE.get().asItem())) {
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
            pose.translate(-0.5F, -0.5F, -0.5F);
            DeconstructionTableRenderer.drawTable(pose, buffers, light, overlay);
            pose.popPose();
        } else if (stack.is(ModBlocks.CENTRIFUGE.get().asItem())) {
            CentrifugeRenderer.draw(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(CentrifugeRenderer.TEXTURE)),
                    0.0F, light, overlay);
        } else if (stack.is(ModBlocks.ARCANE_BORE.get().asItem())) {
            ArcaneBoreRenderer.draw(pose, buffers, Direction.UP, false, false, 0.0F, 0.0F, 0.0F, light, overlay);
        } else if (stack.is(ModBlocks.ARCANE_BORE_BASE.get().asItem())) {
            ArcaneBoreBaseRenderer.draw(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(
                    ArcaneBoreRenderer.TEXTURE)), Direction.NORTH, light, overlay);
        } else if (stack.is(ModBlocks.VIS_RELAY.get().asItem())) {
            VisRelayRenderer.draw(pose, buffers, Direction.UP, -1, false, false, clientTicks(), light, overlay);
        } else if (stack.is(ModBlocks.WORKBENCH_CHARGER.get().asItem())) {
            VisRelayRenderer.draw(pose, buffers, Direction.UP, -1, false, true, clientTicks(), light, overlay);
        } else if (stack.is(ModBlocks.NODE_TRANSDUCER.get().asItem())) {
            NodeTransducerRenderer.draw(pose, buffers, 0, 0, 0, light, overlay, false);
        } else if (stack.is(ModBlocks.BRAIN_JAR.get().asItem())) {
            // original BlockJarRenderer: the brain turned a quarter, then the jar round it
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(90.0F));
            pose.translate(-0.5F, -0.5F, -0.5F);
            BrainJarRenderer.draw(pose, buffers, 0.0F, light, overlay);
            pose.popPose();
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                    ModBlocks.BRAIN_JAR.get().defaultBlockState(), pose, buffers, light, overlay);
        } else if (stack.getItem() instanceof me.moonscenty.thaumicrekindled.item.JarBlockItem item) {
            // original ItemJarFilledRenderer: a jar entity turned to face the side, then the glass round it
            var state = item.getBlock().defaultBlockState().setValue(me.moonscenty.thaumicrekindled.block.JarBlock.FACING,
                    Direction.NORTH);
            var jar = new me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity(net.minecraft.core.BlockPos.ZERO, state);
            jar.applyComponentsFromItemStack(stack);
            JAR.render(jar, 0.0F, pose, buffers, light, overlay);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffers, light, overlay);
        } else if (stack.is(ModBlocks.INFUSION_MATRIX.get().asItem())) {
            InfusionMatrixRenderer.drawItem(pose, buffers, light);
        } else if (stack.is(ModBlocks.CRYSTALLIZER.get().asItem())) {
            float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            CrystallizerRenderer.draw(pose, buffers, Direction.UP, 0.0F, 0xFFFFFFFF,
                    CrystallizerRenderer.clientAge(partial), light, overlay);
        }
    }
}
