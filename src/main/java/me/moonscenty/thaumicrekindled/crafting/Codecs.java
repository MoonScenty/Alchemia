package me.moonscenty.thaumicrekindled.crafting;

import java.util.Optional;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.aspect.AspectList;
import net.minecraft.resources.ResourceLocation;

final class Codecs {
    static final MapCodec<String> GROUP = com.mojang.serialization.Codec.STRING
            .optionalFieldOf("group", "");
    // omitted means free
    static final MapCodec<AspectList> COST = AspectList.CODEC
            .optionalFieldOf("vis", AspectList.EMPTY);
    static final MapCodec<Optional<ResourceLocation>> RESEARCH = ResourceLocation.CODEC
            .optionalFieldOf("research");

    private Codecs() {
    }
}
