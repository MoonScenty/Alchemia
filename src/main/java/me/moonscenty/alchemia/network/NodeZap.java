package me.moonscenty.alchemia.network;

import me.moonscenty.alchemia.Alchemia;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;

// TC4 PacketFXBlockZap: a bolt between two nodes
public record NodeZap(BlockPos from, BlockPos to) implements CustomPacketPayload {
    public static final Type<NodeZap> TYPE = new Type<>(Alchemia.id("node_zap"));
    public static final StreamCodec<RegistryFriendlyByteBuf, NodeZap> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, NodeZap::from,
            BlockPos.STREAM_CODEC, NodeZap::to,
            NodeZap::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerLevel level, BlockPos from, BlockPos to) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(level, null, from.getX(), from.getY(),
                from.getZ(), 32.0, new NodeZap(from, to));
    }
}
