package me.moonscenty.thaumicrekindled.worldgen;

import java.util.stream.Stream;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

// Anywhere from below blocks under the given height to above blocks over it; vanilla offsets stop at 16.
public class AroundHeightPlacement extends PlacementModifier {
    public static final MapCodec<AroundHeightPlacement> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(0, 256).fieldOf("below").forGetter(placement -> placement.below),
            Codec.intRange(0, 256).fieldOf("above").forGetter(placement -> placement.above))
            .apply(instance, AroundHeightPlacement::new));

    private final int below;
    private final int above;

    public AroundHeightPlacement(int below, int above) {
        this.below = below;
        this.above = above;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, RandomSource random, BlockPos pos) {
        return Stream.of(pos.atY(pos.getY() - below + random.nextInt(below + above + 1)));
    }

    @Override
    public PlacementModifierType<?> type() {
        return ModFeatures.AROUND_HEIGHT.get();
    }
}
