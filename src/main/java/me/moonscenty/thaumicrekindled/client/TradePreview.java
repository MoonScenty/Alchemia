package me.moonscenty.thaumicrekindled.client;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.wand.ArchitectArea;
import me.moonscenty.thaumicrekindled.wand.spell.Swapping;
import me.moonscenty.thaumicrekindled.wand.spell.Wards;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class TradePreview {
    private static BlockPos lastAt;
    private static Direction lastFace;
    private static ArchitectArea lastArea;
    private static int lastBeat = -1;
    private static List<BlockPos> blocks = List.of();

    private TradePreview() {
    }

    @SubscribeEvent
    public static void onHighlight(RenderHighlightEvent.Block event) {
        Minecraft client = Minecraft.getInstance();
        var player = client.player;
        if (player == null || client.level == null) {
            return;
        }
        ItemStack wand = player.getMainHandItem();
        if (!(wand.getItem() instanceof WandItem)) {
            return;
        }
        boolean warding = Wards.architect(wand);
        if (!warding && !Swapping.architect(wand)) {
            return;
        }
        BlockPos at = event.getTarget().getBlockPos();
        if (!warding && client.level.getBlockEntity(at) != null) {
            return;
        }
        Direction face = event.getTarget().getDirection();
        ArchitectArea area = warding ? Wards.chosen(wand) : Swapping.chosen(wand);
        int beat = player.tickCount / 5;
        if (!at.equals(lastAt) || face != lastFace || !area.equals(lastArea) || beat != lastBeat) {
            lastAt = at;
            lastFace = face;
            lastArea = area;
            lastBeat = beat;
            blocks = warding ? Wards.area(client.level, player, wand, at, face)
                    : Swapping.area(client.level, player, wand, at, face);
        }
        if (blocks.isEmpty()) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        int dim = area.changing();
        int side = face.get3DDataValue();
        boolean ax;
        boolean ay;
        boolean az;
        // original ItemFocusWarding.showAxis and ItemFocusTrade.showAxis
        if (warding) {
            boolean flat = side <= 1;
            boolean upright = side == 2 || side == 3;
            ax = dim == 0 || (flat ? dim == 1 : upright ? dim == 2 : dim == 3);
            ay = dim == 0 || (flat ? dim == 3 : dim == 1);
            az = dim == 0 || (flat ? dim == 2 : upright ? dim == 3 : dim == 2);
        } else {
            boolean wide = dim == 0 || dim == 1;
            boolean tall = dim == 0 || dim == 2;
            ax = side <= 1 ? wide : side <= 3 && tall;
            ay = side >= 2 && wide;
            az = side <= 1 ? tall : side >= 4 && tall;
        }
        ArchitectOverlay.axes(event.getPoseStack(), event.getMultiBufferSource(), camera, at, player.tickCount, ax, ay,
                az);
        ArchitectOverlay.draw(event.getPoseStack(), event.getMultiBufferSource(), camera, blocks, player.tickCount);
        event.setCanceled(true);
    }
}
