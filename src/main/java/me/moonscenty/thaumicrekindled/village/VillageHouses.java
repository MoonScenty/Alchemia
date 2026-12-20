package me.moonscenty.thaumicrekindled.village;

import java.lang.reflect.Field;
import java.util.Locale;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorList;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

// original ComponentWizardTower and ComponentBankerHome, built into each village's house pool.
// The original allowed at most one of each per village; a pool cannot count, so the weights are kept low.
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class VillageHouses {
    public static final int WIZARD_TOWER_WEIGHT = 3;
    // one for each of the six banker homes, as the original rolled the roof and the table
    public static final int BANKER_HOME_WEIGHT = 1;
    public static final int TABLES = 3;
    private static final Field TEMPLATES = ObfuscationReflectionHelper.findField(StructureTemplatePool.class,
            "templates");

    public enum Kind {
        PLAINS, DESERT, SAVANNA, SNOWY, TAIGA;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private VillageHouses() {
    }

    public static String wizardTower(Kind kind) {
        return "village/" + kind.id() + "/wizard_tower";
    }

    public static String bankerHome(Kind kind, boolean tall, int table) {
        return "village/" + kind.id() + "/banker_home_" + (tall ? "tall" : "short") + "_" + table;
    }

    @SubscribeEvent
    public static void build(ServerAboutToStartEvent event) {
        var registries = event.getServer().registryAccess();
        Registry<StructureTemplatePool> pools = registries.registryOrThrow(Registries.TEMPLATE_POOL);
        Holder<StructureProcessorList> plain = registries.registryOrThrow(Registries.PROCESSOR_LIST)
                .getHolderOrThrow(ResourceKey.create(Registries.PROCESSOR_LIST,
                        ResourceLocation.withDefaultNamespace("empty")));
        for (Kind kind : Kind.values()) {
            StructureTemplatePool houses = pools.get(ResourceLocation.withDefaultNamespace(
                    "village/" + kind.id() + "/houses"));
            if (houses == null) {
                continue;
            }
            add(houses, wizardTower(kind), plain, WIZARD_TOWER_WEIGHT);
            for (boolean tall : new boolean[] {false, true}) {
                for (int table = 0; table < TABLES; table++) {
                    add(houses, bankerHome(kind, tall, table), plain, BANKER_HOME_WEIGHT);
                }
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void add(StructureTemplatePool pool, String template, Holder<StructureProcessorList> processors,
            int weight) {
        StructurePoolElement element = StructurePoolElement.single(ThaumicRekindled.id(template).toString(), processors)
                .apply(StructureTemplatePool.Projection.RIGID);
        try {
            ObjectArrayList<StructurePoolElement> templates = (ObjectArrayList<StructurePoolElement>) TEMPLATES
                    .get(pool);
            for (int i = 0; i < weight; i++) {
                templates.add(element);
            }
        } catch (IllegalAccessException failed) {
            ThaumicRekindled.LOGGER.error("Could not add {} to a village", template, failed);
        }
    }
}
