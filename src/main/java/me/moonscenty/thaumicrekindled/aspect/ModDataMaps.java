package me.moonscenty.thaumicrekindled.aspect;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public class ModDataMaps {
    public static final DataMapType<Item, AspectList> ITEM_ASPECTS = DataMapType
            .builder(ThaumicRekindled.id("aspects"), Registries.ITEM, AspectList.CODEC)
            .synced(AspectList.CODEC, false)
            .build();

    public static final DataMapType<Item, AspectRule> ITEM_ASPECT_RULES = DataMapType
            .builder(ThaumicRekindled.id("aspect_rules"), Registries.ITEM, AspectRule.CODEC)
            .synced(AspectRule.CODEC, false)
            .build();

    public static final DataMapType<EntityType<?>, AspectList> ENTITY_ASPECTS = DataMapType
            .builder(ThaumicRekindled.id("aspects"), Registries.ENTITY_TYPE, AspectList.CODEC)
            .synced(AspectList.CODEC, false)
            .build();

    // original getPickBlock: blocks with no item of their own are read by block
    public static final DataMapType<net.minecraft.world.level.block.Block, AspectList> BLOCK_ASPECTS = DataMapType
            .builder(ThaumicRekindled.id("aspects"), Registries.BLOCK, AspectList.CODEC)
            .synced(AspectList.CODEC, false)
            .build();

    @SubscribeEvent
    public static void register(RegisterDataMapTypesEvent event) {
        event.register(ITEM_ASPECTS);
        event.register(ITEM_ASPECT_RULES);
        event.register(ENTITY_ASPECTS);
        event.register(BLOCK_ASPECTS);
    }
}
