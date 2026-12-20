package me.moonscenty.thaumicrekindled.network;

import java.util.Optional;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;

// original PlayerNotifications, fed by PacketAspectPool, PacketAspectDiscovery, PacketResearchComplete and PacketWarpMessage
public record Notice(Component text, Optional<Holder<Aspect>> aspect, int flyers, int sound)
        implements CustomPacketPayload {
    public static final int QUIET = 0;
    public static final int DISCOVERY = 1;
    public static final int POINTS = 2;
    public static final int CLUE = 3;

    public static final Type<Notice> TYPE = new Type<>(ThaumicRekindled.id("notice"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Notice> STREAM_CODEC = StreamCodec.composite(
            ComponentSerialization.STREAM_CODEC, Notice::text,
            ByteBufCodecs.optional(ByteBufCodecs.holderRegistry(ModAspects.KEY)), Notice::aspect,
            ByteBufCodecs.VAR_INT, Notice::flyers,
            ByteBufCodecs.VAR_INT, Notice::sound,
            Notice::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void tell(Player player, Component text) {
        send(player, new Notice(text, Optional.empty(), 0, QUIET));
    }

    public static void points(Player player, Holder<Aspect> aspect, int amount) {
        if (amount > 0) {
            send(player, new Notice(Component.translatable("notice.thaumicrekindled.points", amount,
                    aspect.value().displayName()), Optional.of(aspect), amount, POINTS));
        }
    }

    public static void discovered(Player player, Holder<Aspect> aspect) {
        send(player, new Notice(Component.translatable("notice.thaumicrekindled.discovered", aspect.value().displayName())
                .withStyle(ChatFormatting.GOLD), Optional.of(aspect), 0, DISCOVERY));
    }

    public static void clue(Player player) {
        send(player, new Notice(Component.translatable("research.thaumicrekindled.clue").withStyle(ChatFormatting.GREEN),
                Optional.empty(), 0, CLUE));
    }

    private static void send(Player player, Notice notice) {
        if (player instanceof ServerPlayer served && !(served instanceof FakePlayer)) {
            PacketDistributor.sendToPlayer(served, notice);
        }
    }
}
