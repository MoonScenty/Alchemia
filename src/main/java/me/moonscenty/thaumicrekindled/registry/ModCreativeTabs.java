package me.moonscenty.thaumicrekindled.registry;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.item.PhialItem;
import me.moonscenty.thaumicrekindled.item.CrystallizedEssenceItem;
import me.moonscenty.thaumicrekindled.item.WandItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ThaumicRekindled.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.thaumicrekindled"))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .icon(() -> ModItems.BALANCED_SHARD.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                // original keeps these out of the creative list
                java.util.Set<net.minecraft.world.item.Item> hidden = java.util.Set.of(
                        ModBlocks.GLYPHED_STONE.get().asItem(), ModBlocks.ANCIENT_DOORWAY.get().asItem(),
                        ModBlocks.ANCIENT_STONE_NO_SPAWN.get().asItem(), ModBlocks.RUNED_STONE.get().asItem());
                boolean cheats = me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.ALLOW_CHEAT_SHEET.get();
                // original getSubItems: tin, silver and lead only once their ingots are found
                java.util.Set<net.minecraft.world.item.Item> absent = new java.util.HashSet<>();
                var items = parameters.holders().lookupOrThrow(Registries.ITEM);
                for (me.moonscenty.thaumicrekindled.item.ForeignMetal metal : me.moonscenty.thaumicrekindled.item.ForeignMetal.values()) {
                    if (items.get(metal.ingots).map(set -> set.size() == 0).orElse(true)) {
                        absent.add(metal.nugget());
                        absent.add(metal.cluster());
                        if (metal == me.moonscenty.thaumicrekindled.item.ForeignMetal.SILVER) {
                            absent.add(ModItems.WAND_CAPS.get("silver").get());
                            absent.add(ModItems.INERT_CAPS.get("silver").get());
                        }
                    }
                }
                ModItems.ITEMS.getEntries().stream().map(item -> item.get()).filter(item -> !hidden.contains(item))
                        .filter(item -> !absent.contains(item))
                        .filter(item -> cheats || item != ModItems.THAUMONOMICON_CHEAT.get())
                        .forEach(item -> {
                            output.accept(item);
                            // original getSubBlocks: metas 0 to 3
                            if (item == ModBlocks.TAINT_FIBRE.get().asItem()) {
                                for (int growth = 1; growth <= me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.STALK;
                                        growth++) {
                                    output.accept(me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.grown(growth));
                                }
                            }
                        });
                output.accept(WandItem.brimming(WandItem.of(ModWandParts.SILVERWOOD, ModWandParts.VOID)));
                ModAspects.REGISTRY.holders().forEach(aspect -> {
                    output.accept(PhialItem.filled(ModItems.PHIAL.get().getDefaultInstance(), aspect));
                    output.accept(CrystallizedEssenceItem.of(aspect));
                });
            })
            .build());
}
