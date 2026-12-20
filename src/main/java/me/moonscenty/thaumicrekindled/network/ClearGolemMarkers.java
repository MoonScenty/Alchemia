package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ClearGolemMarkers() implements CustomPacketPayload {
    public static final Type<ClearGolemMarkers> TYPE = new Type<>(ThaumicRekindled.id("clear_golem_markers"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClearGolemMarkers> STREAM_CODEC =
            StreamCodec.unit(new ClearGolemMarkers());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
