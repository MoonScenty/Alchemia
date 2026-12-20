package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ToggleHover() implements CustomPacketPayload {
    public static final Type<ToggleHover> TYPE = new Type<>(ThaumicRekindled.id("toggle_hover"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ToggleHover> STREAM_CODEC =
            StreamCodec.unit(new ToggleHover());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
