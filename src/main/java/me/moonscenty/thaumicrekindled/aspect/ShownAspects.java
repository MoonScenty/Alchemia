package me.moonscenty.thaumicrekindled.aspect;

import java.util.Map;

import net.minecraft.core.Holder;

// original IAspectContainer.getAspects as goggles read it: insertion order, 0 shown, below 0 icon only
public interface ShownAspects {
    Map<Holder<Aspect>, Integer> shownAspects();
}
