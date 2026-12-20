package me.moonscenty.thaumicrekindled.item;

import java.util.Optional;

import com.mojang.serialization.Codec;

import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.conditions.AndCondition;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.conditions.TagEmptyCondition;

// original Config.foundTinIngot and the rest: these metals count only once another mod brings their ingots
public enum ForeignMetal implements StringRepresentable {
    TIN("tin"), SILVER("silver"), LEAD("lead");

    public static final Codec<ForeignMetal> CODEC = StringRepresentable.fromEnum(ForeignMetal::values);

    private final String id;
    public final TagKey<Item> ingots;
    public final TagKey<Item> ores;
    public final TagKey<Item> raw;
    public final TagKey<Item> dusts;
    public final TagKey<Item> nuggets;

    ForeignMetal(String id) {
        this.id = id;
        this.ingots = common("ingots/" + id);
        this.ores = common("ores/" + id);
        this.raw = common("raw_materials/" + id);
        this.dusts = common("dusts/" + id);
        this.nuggets = common("nuggets/" + id);
    }

    private static TagKey<Item> common(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public Item nugget() {
        return ModItems.FOREIGN_NUGGETS.get(this).get();
    }

    public Item cluster() {
        return ModItems.FOREIGN_CLUSTERS.get(this).get();
    }

    // original: the first ingot the ore dictionary lists stands for them all
    public Optional<Item> ingot() {
        return BuiltInRegistries.ITEM.getTag(ingots).flatMap(set -> set.stream().findFirst()).map(Holder::value);
    }

    public boolean found() {
        return ingot().isPresent();
    }

    public ICondition ingotsFound() {
        return new NotCondition(new TagEmptyCondition(ingots));
    }

    public ICondition oresFound() {
        return new AndCondition(java.util.List.of(new NotCondition(new TagEmptyCondition(ores)), ingotsFound()));
    }

    public static Optional<ForeignMetal> ofNugget(Item item) {
        for (ForeignMetal metal : values()) {
            if (metal.nugget() == item) {
                return Optional.of(metal);
            }
        }
        return Optional.empty();
    }
}
