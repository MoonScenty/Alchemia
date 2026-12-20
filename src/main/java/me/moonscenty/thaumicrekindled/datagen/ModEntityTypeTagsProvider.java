package me.moonscenty.thaumicrekindled.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, ThaumicRekindled.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.Entities.CHAMPION_CANDIDATES)
                .add(EntityType.ZOMBIE, EntityType.HUSK, EntityType.DROWNED, EntityType.ZOMBIE_VILLAGER,
                        EntityType.ZOMBIFIED_PIGLIN, EntityType.SPIDER, EntityType.CAVE_SPIDER, EntityType.BLAZE,
                        EntityType.ENDERMAN, EntityType.SKELETON, EntityType.STRAY, EntityType.WITHER_SKELETON,
                        EntityType.BOGGED, EntityType.WITCH)
                .add(ModEntities.CULTIST_KNIGHT.get(), ModEntities.CULTIST_CLERIC.get())
                .add(ModEntities.ELDRITCH_CRAB.get(), ModEntities.INHABITED_ZOMBIE.get())
                .add(ModEntities.ANGRY_ZOMBIE.get(), ModEntities.FURIOUS_ZOMBIE.get(), ModEntities.TAINTACLE.get())
                .add(ModEntities.PECH.get());

        tag(EntityTypeTags.ARTHROPOD).add(ModEntities.TAINT_CRAWLER.get(), ModEntities.ELDRITCH_CRAB.get());
        tag(EntityTypeTags.UNDEAD).add(ModEntities.ANGRY_ZOMBIE.get(), ModEntities.FURIOUS_ZOMBIE.get(),
                ModEntities.INHABITED_ZOMBIE.get(), ModEntities.ELDRITCH_GUARDIAN.get());
        tag(EntityTypeTags.ARTHROPOD).add(ModEntities.MIND_SPIDER.get());
        tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).add(ModEntities.ELDRITCH_WARDEN.get(),
                ModEntities.ELDRITCH_GOLEM.get(), ModEntities.CULTIST_LEADER.get(), ModEntities.TAINTACLE_GIANT.get());
        tag(EntityTypeTags.ZOMBIES).add(ModEntities.ANGRY_ZOMBIE.get(), ModEntities.FURIOUS_ZOMBIE.get(),
                ModEntities.INHABITED_ZOMBIE.get());
    }
}
