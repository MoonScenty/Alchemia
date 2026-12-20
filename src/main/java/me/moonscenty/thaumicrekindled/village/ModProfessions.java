package me.moonscenty.thaumicrekindled.village;

import com.google.common.collect.ImmutableSet;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// original ConfigEntities.entWizardId and entBankerId: villagers with no workplace, found only in their houses
public final class ModProfessions {
    public static final DeferredRegister<VillagerProfession> PROFESSIONS =
            DeferredRegister.create(Registries.VILLAGER_PROFESSION, ThaumicRekindled.MODID);

    public static final DeferredHolder<VillagerProfession, VillagerProfession> WIZARD = PROFESSIONS.register("wizard",
            () -> new VillagerProfession("wizard", PoiType.NONE, PoiType.NONE, ImmutableSet.of(), ImmutableSet.of(),
                    null));
    public static final DeferredHolder<VillagerProfession, VillagerProfession> BANKER = PROFESSIONS.register("banker",
            () -> new VillagerProfession("banker", PoiType.NONE, PoiType.NONE, ImmutableSet.of(), ImmutableSet.of(),
                    null));

    private ModProfessions() {
    }
}
