package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// original's PacketFXEssentiaSource
public record EssentiaSource(BlockPos source, BlockPos sink, int colour) implements CustomPacketPayload {
    public static final Type<EssentiaSource> TYPE = new Type<>(ThaumicRekindled.id("essentia_source"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EssentiaSource> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, EssentiaSource::source,
            BlockPos.STREAM_CODEC, EssentiaSource::sink,
            ByteBufCodecs.INT, EssentiaSource::colour,
            EssentiaSource::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
