package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.item.tool.ElementalShovelItem;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

// original's architect overlay: the elemental shovel outlines where it would lay blocks, in place of the usual box
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class ShovelPreview {
    private ShovelPreview() {
    }

    @SubscribeEvent
    public static void onHighlight(RenderHighlightEvent.Block event) {
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        // original getArchitectBlocks: only while sneaking
        if (player == null || client.level == null || !player.isShiftKeyDown()
                || !(player.getMainHandItem().getItem() instanceof ElementalShovelItem)) {
            return;
        }
        BlockPos clicked = event.getTarget().getBlockPos();
        if (client.level.getBlockEntity(clicked) != null) {
            return;
        }
        var squares = ElementalShovelItem.square(player.getMainHandItem(), clicked, event.getTarget().getDirection(),
                player.getYRot()).stream().filter(at -> client.level.getBlockState(at).canBeReplaced()).toList();
        if (squares.isEmpty()) {
            return;
        }
        ArchitectOverlay.draw(event.getPoseStack(), event.getMultiBufferSource(), event.getCamera().getPosition(),
                squares, player.tickCount);
        event.setCanceled(true);
    }
}
