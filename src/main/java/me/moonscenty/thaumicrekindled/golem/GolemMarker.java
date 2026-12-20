package me.moonscenty.thaumicrekindled.golem;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public record GolemMarker(BlockPos pos, ResourceKey<Level> dimension, Direction side, int colour) {
    public static final int ANY = -1;

    public static final Codec<GolemMarker> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BlockPos.CODEC.fieldOf("pos").forGetter(GolemMarker::pos),
            ResourceKey.codec(Registries.DIMENSION).fieldOf("dimension").forGetter(GolemMarker::dimension),
            Direction.CODEC.fieldOf("side").forGetter(GolemMarker::side),
            Codec.INT.fieldOf("colour").forGetter(GolemMarker::colour)).apply(instance, GolemMarker::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, GolemMarker> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, GolemMarker::pos,
            ResourceKey.streamCodec(Registries.DIMENSION), GolemMarker::dimension,
            Direction.STREAM_CODEC, GolemMarker::side,
            ByteBufCodecs.VAR_INT, GolemMarker::colour,
            GolemMarker::new);

    public static final Codec<List<GolemMarker>> LIST_CODEC = CODEC.listOf();
    public static final StreamCodec<RegistryFriendlyByteBuf, List<GolemMarker>> LIST_STREAM_CODEC =
            STREAM_CODEC.apply(ByteBufCodecs.list());

    public GolemMarker withColour(int colour) {
        return new GolemMarker(pos, dimension, side, colour);
    }

    // original's equalsFuzzy: an any-colour marker matches every colour
    public boolean sameSpot(GolemMarker other) {
        return pos.equals(other.pos) && dimension.equals(other.dimension) && side == other.side
                && (colour == other.colour || colour == ANY);
    }
}
