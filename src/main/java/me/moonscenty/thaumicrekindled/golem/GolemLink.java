package me.moonscenty.thaumicrekindled.golem;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The golem a bell was rung at: its entity id and home. */
public record GolemLink(int golem, BlockPos home, Direction facing) {
    public static final Codec<GolemLink> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("golem").forGetter(GolemLink::golem),
            BlockPos.CODEC.fieldOf("home").forGetter(GolemLink::home),
            Direction.CODEC.fieldOf("facing").forGetter(GolemLink::facing)).apply(instance, GolemLink::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GolemLink> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, GolemLink::golem,
            BlockPos.STREAM_CODEC, GolemLink::home,
            Direction.STREAM_CODEC, GolemLink::facing,
            GolemLink::new);
}
