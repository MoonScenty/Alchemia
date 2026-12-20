package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// the crouching press of the focus key: the fitted focus comes off
public record ChangeFocus() implements CustomPacketPayload {
    public static final Type<ChangeFocus> TYPE = new Type<>(ThaumicRekindled.id("change_focus"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChangeFocus> STREAM_CODEC =
            StreamCodec.unit(new ChangeFocus());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
