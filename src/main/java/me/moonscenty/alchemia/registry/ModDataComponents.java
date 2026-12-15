package me.moonscenty.alchemia.registry;

import com.mojang.serialization.Codec;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.item.HelmFitting;
import me.moonscenty.alchemia.research.ResearchNote;
import me.moonscenty.alchemia.wand.FocusUpgrade;
import me.moonscenty.alchemia.wand.WandCap;
import me.moonscenty.alchemia.wand.WandRod;
import net.minecraft.core.Holder;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, Alchemia.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<java.util.List<FocusUpgrade>>>
            FOCUS_UPGRADES = COMPONENTS.register("focus_upgrades",
                    () -> DataComponentType.<java.util.List<FocusUpgrade>>builder()
                            .persistent(FocusUpgrade.CODEC.listOf())
                            .networkSynchronized(FocusUpgrade.STREAM_CODEC
                                    .apply(ByteBufCodecs.list()).cast())
                            .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.core.GlobalPos>>
            MIRROR_LINK = COMPONENTS.register("mirror_link", () -> DataComponentType.<net.minecraft.core.GlobalPos>builder()
                    .persistent(net.minecraft.core.GlobalPos.CODEC)
                    .networkSynchronized(net.minecraft.core.GlobalPos.STREAM_CODEC)
                    .build());



    public static final DeferredHolder<DataComponentType<?>, DataComponentType<me.moonscenty.alchemia.golem.GolemBuild>>
            GOLEM_BUILD = COMPONENTS.register("golem_build",
                    () -> DataComponentType.<me.moonscenty.alchemia.golem.GolemBuild>builder()
                            .persistent(me.moonscenty.alchemia.golem.GolemBuild.CODEC)
                            .networkSynchronized(me.moonscenty.alchemia.golem.GolemBuild.STREAM_CODEC)
                            .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TRUNK_UPGRADE =
            COMPONENTS.register("trunk_upgrade", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> TRUNK_ITEMS =
            COMPONENTS.register("trunk_items", () -> DataComponentType.<ItemContainerContents>builder()
                    .persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC)
                    .cacheEncoding()
                    .build());

    public static final DeferredHolder<DataComponentType<?>,
            DataComponentType<java.util.List<me.moonscenty.alchemia.golem.GolemMarker>>> GOLEM_MARKERS =
            COMPONENTS.register("golem_markers",
                    () -> DataComponentType.<java.util.List<me.moonscenty.alchemia.golem.GolemMarker>>builder()
                            .persistent(me.moonscenty.alchemia.golem.GolemMarker.LIST_CODEC)
                            .networkSynchronized(me.moonscenty.alchemia.golem.GolemMarker.LIST_STREAM_CODEC)
                            .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<me.moonscenty.alchemia.golem.GolemLink>>
            GOLEM_LINK = COMPONENTS.register("golem_link",
                    () -> DataComponentType.<me.moonscenty.alchemia.golem.GolemLink>builder()
                            .persistent(me.moonscenty.alchemia.golem.GolemLink.CODEC)
                            .networkSynchronized(me.moonscenty.alchemia.golem.GolemLink.STREAM_CODEC)
                            .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> HARNESS_CHARGE =
            COMPONENTS.register("harness_charge", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> HARNESS_JAR =
            COMPONENTS.register("harness_jar", () -> DataComponentType.<ItemContainerContents>builder()
                    .persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> HOVERING =
            COMPONENTS.register("hovering", () -> DataComponentType.<Boolean>builder()
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> WARP =
            COMPONENTS.register("warp", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    public static final DeferredHolder<DataComponentType<?>,
            DataComponentType<me.moonscenty.alchemia.aura.node.JarredNode>> JARRED_NODE =
            COMPONENTS.register("jarred_node", () -> DataComponentType.<me.moonscenty.alchemia.aura.node.JarredNode>builder()
                    .persistent(me.moonscenty.alchemia.aura.node.JarredNode.CODEC)
                    .networkSynchronized(me.moonscenty.alchemia.aura.node.JarredNode.STREAM_CODEC)
                    .build());


    public static final DeferredHolder<DataComponentType<?>, DataComponentType<me.moonscenty.alchemia.wand.ArchitectArea>> FOCUS_AREA =
            COMPONENTS.register("focus_area", () -> DataComponentType.<me.moonscenty.alchemia.wand.ArchitectArea>builder()
                    .persistent(me.moonscenty.alchemia.wand.ArchitectArea.CODEC)
                    .networkSynchronized(me.moonscenty.alchemia.wand.ArchitectArea.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SHOVEL_LAYING =
            COMPONENTS.register("shovel_laying", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.intRange(0, 2))
                    .networkSynchronized(ByteBufCodecs.VAR_INT)
                    .build());

    // original: notes made from knowledge fragments, not yet read
    public static final DeferredHolder<DataComponentType<?>,
            DataComponentType<me.moonscenty.alchemia.item.ArcaneKeyItem.Lock>> KEY_LOCK =
            COMPONENTS.register("key_lock", () -> DataComponentType.<me.moonscenty.alchemia.item.ArcaneKeyItem.Lock>builder()
                    .persistent(me.moonscenty.alchemia.item.ArcaneKeyItem.Lock.CODEC)
                    .networkSynchronized(me.moonscenty.alchemia.item.ArcaneKeyItem.Lock.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.util.Unit>> UNKNOWN_NOTE =
            COMPONENTS.register("unknown_note", () -> DataComponentType.<net.minecraft.util.Unit>builder()
                    .persistent(net.minecraft.util.Unit.CODEC)
                    .networkSynchronized(net.minecraft.network.codec.StreamCodec.unit(net.minecraft.util.Unit.INSTANCE))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResearchNote>> RESEARCH_NOTE =
            COMPONENTS.register("research_note", () -> DataComponentType.<ResearchNote>builder()
                    .persistent(ResearchNote.CODEC)
                    .networkSynchronized(ResearchNote.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<WandRod>>> WAND_ROD =
            COMPONENTS.register("wand_rod", () -> DataComponentType.<Holder<WandRod>>builder()
                    .persistent(ModWandParts.RODS.holderByNameCodec())
                    .networkSynchronized(ByteBufCodecs.holderRegistry(ModWandParts.RODS_KEY))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<WandCap>>> WAND_CAP =
            COMPONENTS.register("wand_cap", () -> DataComponentType.<Holder<WandCap>>builder()
                    .persistent(ModWandParts.CAPS.holderByNameCodec())
                    .networkSynchronized(ByteBufCodecs.holderRegistry(ModWandParts.CAPS_KEY))
                    .build());

    // ItemContainerContents, not ItemStack: a component must be immutable with value equality
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> WAND_FOCUS =
            COMPONENTS.register("wand_focus", () -> DataComponentType.<ItemContainerContents>builder()
                    .persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.util.Unit>> SCEPTRE =
            COMPONENTS.register("sceptre", () -> DataComponentType.<net.minecraft.util.Unit>builder()
                    .persistent(net.minecraft.util.Unit.CODEC)
                    .networkSynchronized(net.minecraft.network.codec.StreamCodec.unit(net.minecraft.util.Unit.INSTANCE))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> POUCH_CONTENTS =
            COMPONENTS.register("pouch_contents", () -> DataComponentType.<ItemContainerContents>builder()
                    .persistent(ItemContainerContents.CODEC)
                    .networkSynchronized(ItemContainerContents.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<HelmFitting>> HELM_FITTING =
            COMPONENTS.register("helm_fitting", () -> DataComponentType.<HelmFitting>builder()
                    .persistent(HelmFitting.CODEC)
                    .networkSynchronized(HelmFitting.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<Block>>> PICKED_BLOCK =
            COMPONENTS.register("picked_block", () -> DataComponentType.<Holder<Block>>builder()
                    .persistent(BuiltInRegistries.BLOCK.holderByNameCodec())
                    .networkSynchronized(ByteBufCodecs.holderRegistry(Registries.BLOCK))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AspectList>> VIS =
            COMPONENTS.register("vis", () -> DataComponentType.<AspectList>builder()
                    .persistent(AspectList.CODEC)
                    .networkSynchronized(AspectList.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Holder<Aspect>>> ESSENTIA =
            COMPONENTS.register("essentia", () -> DataComponentType.<Holder<Aspect>>builder()
                    .persistent(ModAspects.REGISTRY.holderByNameCodec())
                    .networkSynchronized(ByteBufCodecs.holderRegistry(ModAspects.KEY))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AspectList>> CONTENTS =
            COMPONENTS.register("contents", () -> DataComponentType.<AspectList>builder()
                    .persistent(AspectList.CODEC)
                    .networkSynchronized(AspectList.STREAM_CODEC)
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> RUNIC_HARDENING =
            COMPONENTS.register("runic_hardening", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.intRange(0, 127)).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> VERDANT_KIND =
            COMPONENTS.register("verdant_kind", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.intRange(0, 2)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    private ModDataComponents() {
    }
}
