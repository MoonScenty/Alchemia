package me.moonscenty.alchemia.registry;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.item.PhialItem;
import me.moonscenty.alchemia.item.CrystallizedEssenceItem;
import me.moonscenty.alchemia.item.WandItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Alchemia.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.alchemia"))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .icon(() -> ModItems.BALANCED_SHARD.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                // original keeps these out of the creative list
                java.util.Set<net.minecraft.world.item.Item> hidden = java.util.Set.of(
                        ModBlocks.GLYPHED_STONE.get().asItem(), ModBlocks.ANCIENT_DOORWAY.get().asItem(),
                        ModBlocks.ANCIENT_STONE_NO_SPAWN.get().asItem(), ModBlocks.RUNED_STONE.get().asItem());
                boolean cheats = me.moonscenty.alchemia.AlchemiaConfig.ALLOW_CHEAT_SHEET.get();
                ModItems.ITEMS.getEntries().stream().map(item -> item.get()).filter(item -> !hidden.contains(item))
                        .filter(item -> cheats || item != ModItems.THAUMONOMICON_CHEAT.get())
                        .forEach(item -> {
                            output.accept(item);
                            // original getSubBlocks: metas 0 to 3
                            if (item == ModBlocks.TAINT_FIBRE.get().asItem()) {
                                for (int growth = 1; growth <= me.moonscenty.alchemia.block.taint.TaintFibreBlock.STALK;
                                        growth++) {
                                    output.accept(me.moonscenty.alchemia.block.taint.TaintFibreBlock.grown(growth));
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
