package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// original's PacketFXBlockSparkle
public record BlockSparkle(BlockPos at, int colour, int count) implements CustomPacketPayload {
    public static final Type<BlockSparkle> TYPE = new Type<>(ThaumicRekindled.id("block_sparkle"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlockSparkle> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BlockSparkle::at,
            ByteBufCodecs.INT, BlockSparkle::colour,
            ByteBufCodecs.VAR_INT, BlockSparkle::count,
            BlockSparkle::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // original PacketFXBlockSparkle: seven
    public static void send(net.minecraft.server.level.ServerLevel level, BlockPos at, int colour) {
        send(level, at, colour, 7);
    }

    public static void send(net.minecraft.server.level.ServerLevel level, BlockPos at, int colour, int count) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(level, null, at.getX(), at.getY(),
                at.getZ(), 32.0, new BlockSparkle(at, colour, count));
    }
}
