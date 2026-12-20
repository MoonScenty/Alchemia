package me.moonscenty.thaumicrekindled.research;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

// original's ResearchItem
public record ResearchEntry(
        ResourceKey<ResearchCategory> category,
        AspectList requirements,
        int column,
        int row,
        Icon icon,
        Optional<ResourceLocation> texture,
        List<ResourceLocation> parents,
        List<ResourceLocation> hiddenParents,
        List<ResourceLocation> siblings,
        List<ResearchPage> pages,
        int complexity,
        int warp,
        Flags flags,
        Triggers triggers,
        List<net.minecraft.tags.TagKey<Item>> needs) {

    public static final Codec<ResearchEntry> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceKey.codec(ModResearch.CATEGORY_KEY).fieldOf("category").forGetter(ResearchEntry::category),
            AspectList.ORDERED_CODEC.optionalFieldOf("requirements", AspectList.EMPTY).forGetter(ResearchEntry::requirements),
            Codec.INT.fieldOf("column").forGetter(ResearchEntry::column),
            Codec.INT.fieldOf("row").forGetter(ResearchEntry::row),
            Icon.CODEC.forGetter(ResearchEntry::icon),
            ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(ResearchEntry::texture),
            ResourceLocation.CODEC.listOf().optionalFieldOf("parents", List.of()).forGetter(ResearchEntry::parents),
            ResourceLocation.CODEC.listOf().optionalFieldOf("hidden_parents", List.of())
                    .forGetter(ResearchEntry::hiddenParents),
            ResourceLocation.CODEC.listOf().optionalFieldOf("siblings", List.of()).forGetter(ResearchEntry::siblings),
            ResearchPage.CODEC.listOf().optionalFieldOf("pages", List.of()).forGetter(ResearchEntry::pages),
            Codec.intRange(0, 3).optionalFieldOf("complexity", 1).forGetter(ResearchEntry::complexity),
            Codec.intRange(0, 100).optionalFieldOf("warp", 0).forGetter(ResearchEntry::warp),
            Flags.CODEC.forGetter(ResearchEntry::flags),
            Triggers.CODEC.optionalFieldOf("triggers", Triggers.NONE).forGetter(ResearchEntry::triggers),
            net.minecraft.tags.TagKey.codec(net.minecraft.core.registries.Registries.ITEM).listOf()
                    .optionalFieldOf("needs", List.of()).forGetter(ResearchEntry::needs))
            .apply(instance, ResearchEntry::new));

    // original cycleItemStack: an icon of many kinds shows the next one each second
    public record Icon(Holder<Item> item, net.minecraft.core.component.DataComponentPatch components,
            List<ItemStack> cycle) {
        public static final MapCodec<Icon> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("icon").forGetter(Icon::item),
                net.minecraft.core.component.DataComponentPatch.CODEC.optionalFieldOf("icon_components",
                        net.minecraft.core.component.DataComponentPatch.EMPTY).forGetter(Icon::components),
                ItemStack.CODEC.listOf().optionalFieldOf("icon_cycle", List.of()).forGetter(Icon::cycle))
                .apply(instance, Icon::new));

        public ItemStack now() {
            if (cycle.isEmpty()) {
                return new ItemStack(item, 1, components);
            }
            return cycle.get((int) (System.currentTimeMillis() / 1000L % cycle.size())).copy();
        }
    }

    public record Flags(boolean autoUnlock, boolean round, boolean special, boolean secondary, boolean concealed,
            boolean hidden, boolean lost) {
        public static final Flags NONE = new Flags(false, false, false, false, false, false, false);
        public static final MapCodec<Flags> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                Codec.BOOL.optionalFieldOf("auto_unlock", false).forGetter(Flags::autoUnlock),
                Codec.BOOL.optionalFieldOf("round", false).forGetter(Flags::round),
                Codec.BOOL.optionalFieldOf("special", false).forGetter(Flags::special),
                Codec.BOOL.optionalFieldOf("secondary", false).forGetter(Flags::secondary),
                Codec.BOOL.optionalFieldOf("concealed", false).forGetter(Flags::concealed),
                Codec.BOOL.optionalFieldOf("hidden", false).forGetter(Flags::hidden),
                Codec.BOOL.optionalFieldOf("lost", false).forGetter(Flags::lost))
                .apply(instance, Flags::new));
    }

    // original's item, entity and aspect triggers: scanning one of them can turn up hidden or lost research
    public record Triggers(HolderSet<Item> items, HolderSet<Block> blocks, HolderSet<EntityType<?>> entities,
            List<Holder<Aspect>> aspects) {
        public static final Triggers NONE = new Triggers(HolderSet.empty(), HolderSet.empty(), HolderSet.empty(),
                List.of());
        public static final Codec<Triggers> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                RegistryCodecs.homogeneousList(Registries.ITEM).optionalFieldOf("items", HolderSet.empty())
                        .forGetter(Triggers::items),
                RegistryCodecs.homogeneousList(Registries.BLOCK).optionalFieldOf("blocks", HolderSet.empty())
                        .forGetter(Triggers::blocks),
                RegistryCodecs.homogeneousList(Registries.ENTITY_TYPE).optionalFieldOf("entities", HolderSet.empty())
                        .forGetter(Triggers::entities),
                ModAspects.REGISTRY.holderByNameCodec().listOf().optionalFieldOf("aspects", List.of())
                        .forGetter(Triggers::aspects))
                .apply(instance, Triggers::new));

        public boolean any() {
            return items.size() > 0 || blocks.size() > 0 || entities.size() > 0 || !aspects.isEmpty();
        }
    }

    public boolean autoUnlock() {
        return flags.autoUnlock();
    }

    // original research_difficulty: -1 all bought with points, 1 all from notes
    public boolean secondary() {
        return switch (me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.RESEARCH_DIFFICULTY)) {
            case -1 -> !requirements.isEmpty();
            case 1 -> false;
            default -> flags.secondary();
        };
    }

    // original's "@" keys: the mark that hidden or lost research has turned up
    public static ResourceLocation found(ResourceLocation id) {
        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "found/" + id.getPath());
    }

    public List<ResearchPage> pagesFor(java.util.function.Predicate<ResourceLocation> hasResearch) {
        return pages.stream().filter(page -> page.isVisibleTo(hasResearch)).toList();
    }

    public ItemStack iconStack() {
        return icon.now();
    }

    public static Component displayName(ResourceLocation id) {
        return Component.translatable("research." + id.getNamespace() + "." + id.getPath());
    }

    public static Component description(ResourceLocation id) {
        return Component.translatable("research." + id.getNamespace() + "." + id.getPath() + ".description");
    }

    public boolean isFound(PlayerKnowledge knowledge, ResourceLocation id) {
        return knowledge.hasResearch(found(id));
    }

    // original's research browser
    public boolean isShownTo(PlayerKnowledge knowledge, ResourceLocation id) {
        if (knowledge.hasResearch(id) || isFound(knowledge, id)) {
            return true;
        }
        return !flags.lost() && !flags.hidden() && (!flags.concealed() || isAvailableTo(knowledge));
    }

    // original's lines run only to research that could be shown for its own sake
    public boolean leadsTo(PlayerKnowledge knowledge, ResourceLocation id) {
        return !flags.lost() && (!flags.hidden() || isFound(knowledge, id))
                && (!flags.concealed() || isAvailableTo(knowledge));
    }

    // original Config.found*: left unregistered while no mod brings the metal; tags load too late to skip it
    public boolean present() {
        return needs.stream().allMatch(tag -> BuiltInRegistries.ITEM.getTag(tag).map(set -> set.size() > 0)
                .orElse(false));
    }

    public boolean isAvailableTo(PlayerKnowledge knowledge) {
        return present() && parents.stream().allMatch(knowledge::hasResearch)
                && hiddenParents.stream().allMatch(knowledge::hasResearch);
    }
}
