package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// original PacketConfig: the server's warded stone setting, so breaking matches on the client
public record WardingSync(boolean wards) implements CustomPacketPayload {
    public static final Type<WardingSync> TYPE = new Type<>(ThaumicRekindled.id("warding_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WardingSync> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, WardingSync::wards, WardingSync::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
