package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

// original's PacketFXBlockBubble
public record BlockBubble(BlockPos at, int colour) implements CustomPacketPayload {
    public static final Type<BlockBubble> TYPE = new Type<>(ThaumicRekindled.id("block_bubble"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BlockBubble> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, BlockBubble::at,
            ByteBufCodecs.INT, BlockBubble::colour,
            BlockBubble::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(net.minecraft.server.level.ServerLevel level, BlockPos at, int colour) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(level, null, at.getX(), at.getY(),
                at.getZ(), 32.0, new BlockBubble(at, colour));
    }
}
