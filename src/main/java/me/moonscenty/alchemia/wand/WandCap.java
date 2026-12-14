package me.moonscenty.alchemia.wand;

import java.util.List;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.registry.ModWandParts;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

// original WandCap: some caps spend a few aspects at their own rate
public record WandCap(float discount, int craftCost, List<ResourceKey<Aspect>> special, float specialDiscount) {

    public WandCap(float discount, int craftCost) {
        this(discount, craftCost, List.of(), discount);
    }

    public float discount(Holder<Aspect> aspect) {
        return special.stream().anyMatch(aspect::is) ? specialDiscount : discount;
    }

    public ResourceLocation id() {
        return ModWandParts.CAPS.getKey(this);
    }

    public ResourceLocation texture() {
        return Alchemia.id("item/wand/cap_" + id().getPath());
    }

    public Component displayName() {
        return Component.translatable("wand_cap." + id().getNamespace() + "." + id().getPath());
    }
}
