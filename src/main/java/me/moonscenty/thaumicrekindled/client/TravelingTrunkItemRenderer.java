package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// original draws the plain chest model in the trunk's skin
public class TravelingTrunkItemRenderer extends BlockEntityWithoutLevelRenderer {
    private static TravelingTrunkItemRenderer instance;

    private TravelingTrunkItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static TravelingTrunkItemRenderer get() {
        if (instance == null) {
            instance = new TravelingTrunkItemRenderer();
        }
        return instance;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay) {
        HungryChestRenderer.draw(pose, buffers.getBuffer(RenderType.entityCutout(TravelingTrunkRenderer.TEXTURE)),
                Direction.SOUTH, 0.0F, light, overlay);
    }
}
