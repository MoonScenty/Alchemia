package me.moonscenty.thaumicrekindled.network;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;

// TC4 PacketFXWispZap: a bolt from a wisp to what it struck at
public record WispZap(int wisp, int target) implements CustomPacketPayload {
    public static final Type<WispZap> TYPE = new Type<>(ThaumicRekindled.id("wisp_zap"));
    public static final StreamCodec<RegistryFriendlyByteBuf, WispZap> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, WispZap::wisp,
            ByteBufCodecs.VAR_INT, WispZap::target,
            WispZap::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void send(Entity wisp, Entity target) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntity(wisp,
                new WispZap(wisp.getId(), target.getId()));
    }
}
