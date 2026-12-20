package me.moonscenty.thaumicrekindled.aspect;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

// original ConfigAspects: registerComplexObjectTag adds to what the recipes give, and
// new AspectList(new ItemStack(x)) starts from another item's aspects
public record AspectRule(boolean derive, Optional<Holder<Item>> like, AspectList add, AspectList take) {
    public static final Codec<AspectRule> CODEC = RecordCodecBuilder.create(rule -> rule.group(
            Codec.BOOL.optionalFieldOf("derive", false).forGetter(AspectRule::derive),
            BuiltInRegistries.ITEM.holderByNameCodec().optionalFieldOf("like").forGetter(AspectRule::like),
            AspectList.CODEC.optionalFieldOf("add", AspectList.EMPTY).forGetter(AspectRule::add),
            AspectList.CODEC.optionalFieldOf("take", AspectList.EMPTY).forGetter(AspectRule::take))
            .apply(rule, AspectRule::new));

    public static AspectRule derived(AspectList add) {
        return new AspectRule(true, Optional.empty(), add, AspectList.EMPTY);
    }

    public static AspectRule like(Item item, AspectList add, AspectList take) {
        return new AspectRule(false, Optional.of(item.builtInRegistryHolder()), add, take);
    }
}
