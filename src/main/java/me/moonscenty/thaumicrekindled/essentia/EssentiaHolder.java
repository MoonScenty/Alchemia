package me.moonscenty.thaumicrekindled.essentia;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import net.minecraft.core.Holder;

// a container; tubes reach it only through EssentiaTransport
public interface EssentiaHolder {
    AspectList held();

    default boolean wants(Holder<Aspect> aspect) {
        return false;
    }

    default boolean accept(Holder<Aspect> aspect) {
        return false;
    }

    default boolean release(Holder<Aspect> aspect) {
        return false;
    }
}
