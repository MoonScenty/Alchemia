package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record RequestNote(ResourceLocation research) implements CustomPacketPayload {
    public static final Type<RequestNote> TYPE = new Type<>(ThaumicRekindled.id("request_note"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestNote> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, RequestNote::research,
            RequestNote::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
