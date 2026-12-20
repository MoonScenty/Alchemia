package me.moonscenty.thaumicrekindled.essentia;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.BlockGetter;

// original IEssentiaTransport: a null face is the original's UNKNOWN
public interface EssentiaTransport {
    boolean connectable(Direction face);

    boolean canInputFrom(Direction face);

    boolean canOutputTo(Direction face);

    default void setSuction(@Nullable Holder<Aspect> aspect, int amount) {
    }

    @Nullable
    Holder<Aspect> suctionType(@Nullable Direction face);

    int suctionAmount(@Nullable Direction face);

    int takeEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face);

    int addEssentia(Holder<Aspect> aspect, int amount, @Nullable Direction face);

    @Nullable
    Holder<Aspect> essentiaType(@Nullable Direction face);

    int essentiaAmount(@Nullable Direction face);

    default int minimumSuction() {
        return 0;
    }

    // original renderExtendedTube: tubes reach a little way into this block
    default boolean extendedTube() {
        return false;
    }

    static boolean same(@Nullable Holder<Aspect> one, @Nullable Holder<Aspect> other) {
        return one == null ? other == null : other != null && one.value() == other.value();
    }

    // original ThaumcraftApiHelper.getConnectableTile
    @Nullable
    static EssentiaTransport beside(BlockGetter level, BlockPos pos, Direction side) {
        return level.getBlockEntity(pos.relative(side)) instanceof EssentiaTransport other
                && other.connectable(side.getOpposite()) ? other : null;
    }

    // original fillJar / fillReservoir: one point from the neighbour when this side pulls harder;
    // fixed is the aspect asked for whatever the neighbour offers, or null to take what it has
    // original drawEssentia on lamps and the bore: one point of a set aspect, when this pulls harder
    static boolean draw(BlockGetter level, BlockPos pos, EssentiaTransport self, Direction side, Holder<Aspect> aspect) {
        EssentiaTransport other = beside(level, pos, side);
        Direction back = side.getOpposite();
        return other != null && other.canOutputTo(back) && other.suctionAmount(back) < self.suctionAmount(side)
                && other.takeEssentia(aspect, 1, back) == 1;
    }

    static int fill(BlockGetter level, BlockPos pos, EssentiaTransport self, Direction side,
            @Nullable Holder<Aspect> fixed) {
        EssentiaTransport other = beside(level, pos, side);
        if (other == null) {
            return 0;
        }
        Direction back = side.getOpposite();
        if (!other.canOutputTo(back)) {
            return 0;
        }
        int mine = self.suctionAmount(side);
        Holder<Aspect> taking = fixed;
        if (taking == null && other.essentiaAmount(back) > 0 && other.suctionAmount(back) < mine
                && mine >= other.minimumSuction()) {
            taking = other.essentiaType(back);
            if (taking == null) {
                taking = other.essentiaType(null);
            }
        }
        if (taking == null || other.suctionAmount(back) >= mine) {
            return 0;
        }
        return self.addEssentia(taking, other.takeEssentia(taking, 1, back), side);
    }
}
