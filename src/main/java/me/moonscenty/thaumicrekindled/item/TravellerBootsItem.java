package me.moonscenty.thaumicrekindled.item;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Rarity;

public class TravellerBootsItem extends ArmorItem {
    // added to vanilla's 0.6 step height
    public static final double STRIDES = 0.4;
    // original's value
    public static final int LASTS = 350;

    public TravellerBootsItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.BOOTS, properties.durability(LASTS).rarity(Rarity.RARE));
    }
}
