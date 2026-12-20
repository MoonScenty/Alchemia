package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// original PacketRunicCharge: the wearer's shield points and their most
public record RunicCharge(int charge, int most) implements CustomPacketPayload {
    public static final Type<RunicCharge> TYPE = new Type<>(ThaumicRekindled.id("runic_charge"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RunicCharge> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RunicCharge::charge,
            ByteBufCodecs.VAR_INT, RunicCharge::most,
            RunicCharge::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
