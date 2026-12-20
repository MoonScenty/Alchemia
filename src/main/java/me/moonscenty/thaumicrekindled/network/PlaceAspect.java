package me.moonscenty.thaumicrekindled.network;

import java.util.Optional;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.research.HexGrid;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PlaceAspect(HexGrid.Hex at, Optional<ResourceLocation> aspect) implements CustomPacketPayload {
    public static final Type<PlaceAspect> TYPE = new Type<>(ThaumicRekindled.id("place_aspect"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlaceAspect> STREAM_CODEC = StreamCodec.composite(
            HexGrid.Hex.STREAM_CODEC, PlaceAspect::at,
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), PlaceAspect::aspect,
            PlaceAspect::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
