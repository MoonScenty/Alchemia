package me.moonscenty.thaumicrekindled.datagen;

import java.util.concurrent.CompletableFuture;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import top.theillusivec4.curios.api.CuriosDataProvider;

public class ModCuriosProvider extends CuriosDataProvider {
    public ModCuriosProvider(PackOutput output, ExistingFileHelper files,
            CompletableFuture<HolderLookup.Provider> registries) {
        super(ThaumicRekindled.MODID, output, files, registries);
    }

    @Override
    public void generate(HolderLookup.Provider registries, ExistingFileHelper files) {
        createSlot("necklace");
        createSlot("ring").size(2);
        createSlot("belt");
        createEntities("baubles").addPlayer().addSlots("necklace", "ring", "belt");
    }
}
