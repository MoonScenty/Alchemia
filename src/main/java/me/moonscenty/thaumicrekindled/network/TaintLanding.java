package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;

// original EntityFallingTaint: gobbets as the crust sets off and as it lands
public record TaintLanding(double x, double y, double z) implements CustomPacketPayload {
    public static final Type<TaintLanding> TYPE = new Type<>(ThaumicRekindled.id("taint_landing"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TaintLanding> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, TaintLanding::x,
            ByteBufCodecs.DOUBLE, TaintLanding::y,
            ByteBufCodecs.DOUBLE, TaintLanding::z,
            TaintLanding::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(net.minecraft.server.level.ServerLevel level, Entity falling) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersNear(level, null, falling.getX(),
                falling.getY(), falling.getZ(), 32.0, new TaintLanding(falling.getX(),
                        (falling.getBoundingBox().minY + falling.getBoundingBox().maxY) / 2.0, falling.getZ()));
    }
}
