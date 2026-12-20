package me.moonscenty.thaumicrekindled.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModDamageTypes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModDamageTypeTagsProvider extends TagsProvider<DamageType> {
    public ModDamageTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
            ExistingFileHelper existingFileHelper) {
        super(output, Registries.DAMAGE_TYPE, lookupProvider, ThaumicRekindled.MODID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(DamageTypeTags.IS_PROJECTILE).add(ModDamageTypes.AIR_ARROW, ModDamageTypes.FIRE_ARROW,
                ModDamageTypes.ORDER_ARROW);
        tag(DamageTypeTags.BYPASSES_ARMOR).add(ModDamageTypes.AIR_ARROW, ModDamageTypes.ORDER_ARROW,
                ModDamageTypes.DISSOLVE, ModDamageTypes.TAINT);
        tag(DamageTypeTags.WITCH_RESISTANT_TO).add(ModDamageTypes.AIR_ARROW, ModDamageTypes.ORDER_ARROW,
                ModDamageTypes.TAINT);
        tag(DamageTypeTags.IS_FIRE).add(ModDamageTypes.FIRE_ARROW);
    }
}
