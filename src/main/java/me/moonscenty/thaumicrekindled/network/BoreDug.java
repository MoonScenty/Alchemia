package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// original TileArcaneBore's client side dig: the break sound and ten bits flying back to the bore
public record BoreDug(BlockPos front, BlockPos at, int state) implements CustomPacketPayload {
    public static final Type<BoreDug> TYPE = new Type<>(ThaumicRekindled.id("bore_dug"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BoreDug> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BoreDug::front,
            BlockPos.STREAM_CODEC, BoreDug::at,
            ByteBufCodecs.VAR_INT, BoreDug::state,
            BoreDug::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(net.minecraft.server.level.ServerLevel level, BlockPos front, BlockPos at, int state) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(level, null, at.getX(), at.getY(),
                at.getZ(), 64.0, new BoreDug(front, at, state));
    }
}
