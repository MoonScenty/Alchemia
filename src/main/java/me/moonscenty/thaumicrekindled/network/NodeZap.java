package me.moonscenty.thaumicrekindled.network;

import org.joml.Vector3f;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

// TC4 PacketFXBlockZap: a bolt between two points
public record NodeZap(Vector3f from, Vector3f to) implements CustomPacketPayload {
    public static final Type<NodeZap> TYPE = new Type<>(ThaumicRekindled.id("node_zap"));
    public static final StreamCodec<RegistryFriendlyByteBuf, NodeZap> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VECTOR3F, NodeZap::from,
            ByteBufCodecs.VECTOR3F, NodeZap::to,
            NodeZap::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(ServerLevel level, BlockPos from, BlockPos to) {
        send(level, Vec3.atCenterOf(from), Vec3.atCenterOf(to));
    }

    public static void send(ServerLevel level, Vec3 from, Vec3 to) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(level, null, from.x, from.y, from.z, 32.0,
                new NodeZap(from.toVector3f(), to.toVector3f()));
    }
}
