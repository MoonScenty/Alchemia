package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// original EntityPermanentItem: a special item that never despawns
public class PermanentItem extends SpecialItem {
    public PermanentItem(EntityType<? extends PermanentItem> type, Level level) {
        super(type, level);
        lifespan = Integer.MAX_VALUE;
    }

    public static PermanentItem at(Level level, double x, double y, double z, ItemStack stack) {
        return place(new PermanentItem(ModEntities.PERMANENT_ITEM.get(), level), x, y, z, stack);
    }

    @Override
    public void tick() {
        lifespan = Integer.MAX_VALUE;
        super.tick();
    }
}
