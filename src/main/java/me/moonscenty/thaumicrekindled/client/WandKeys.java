package me.moonscenty.thaumicrekindled.client;

import com.mojang.blaze3d.platform.InputConstants;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.network.ChangeFocus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class WandKeys {
    private static final String CATEGORY = "key.categories.thaumicrekindled";

    // V, not the original's F: F is vanilla's swap-hands and both bindings would fire
    public static final KeyMapping CHANGE_FOCUS = new KeyMapping("key.thaumicrekindled.change_focus",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_V, CATEGORY);

    public static final KeyMapping TOOL_SETTING = new KeyMapping("key.thaumicrekindled.tool_setting",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_G, CATEGORY);

    public static final KeyMapping HOVER = new KeyMapping("key.thaumicrekindled.hover",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_H, CATEGORY);

    // original KeyHandler.radialLock: once the wheel is shut, it waits for the key to come up
    private static boolean locked;
    private static boolean wasDown;

    private WandKeys() {
    }

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(CHANGE_FOCUS);
        event.register(TOOL_SETTING);
        event.register(HOVER);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null) {
            return;
        }
        boolean focusKey = drain(CHANGE_FOCUS);
        if (focusKey && client.screen == null
                && player.getMainHandItem().getItem() instanceof me.moonscenty.thaumicrekindled.item.golem.GolemBellItem) {
            PacketDistributor.sendToServer(new me.moonscenty.thaumicrekindled.network.ClearGolemMarkers());
        }
        // drain before anything else reads it, or this never fires
        boolean setting = drain(TOOL_SETTING);
        if (drain(HOVER) && client.screen == null && !me.moonscenty.thaumicrekindled.item.Hover.worn(player).isEmpty()) {
            PacketDistributor.sendToServer(new me.moonscenty.thaumicrekindled.network.ToggleHover());
        }
        var inHand = player.getMainHandItem().getItem();
        if (setting && client.screen == null && (inHand instanceof WandItem
                || inHand instanceof me.moonscenty.thaumicrekindled.item.tool.ElementalShovelItem)) {
            PacketDistributor.sendToServer(new me.moonscenty.thaumicrekindled.network.ToolSetting());
        }
        boolean down = CHANGE_FOCUS.isDown();
        boolean pressed = down && !wasDown;
        wasDown = down;
        if (pressed) {
            locked = false;
        }
        if (!down || locked || client.screen != null || !(inHand instanceof WandItem)
                || WandItem.isSceptre(player.getMainHandItem())) {
            return;
        }
        // original: held down the wheel is up at once; held down crouching, the focus comes off
        if (player.isShiftKeyDown()) {
            if (pressed) {
                PacketDistributor.sendToServer(new ChangeFocus());
            }
            return;
        }
        openWheel(client, player);
    }

    public static void lock() {
        locked = true;
    }

    private static void openWheel(Minecraft client, LocalPlayer player) {
        var carried = me.moonscenty.thaumicrekindled.wand.Foci.carried(player);
        if (carried.isEmpty()) {
            locked = true;
            return;
        }
        client.setScreen(new FocusWheelScreen(carried,
                WandItem.focus(player.getMainHandItem()), CHANGE_FOCUS.getKey().getValue()));
    }

    private static boolean drain(KeyMapping key) {
        boolean any = false;
        while (key.consumeClick()) {
            any = true;
        }
        return any;
    }
}
