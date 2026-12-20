package me.moonscenty.thaumicrekindled.block;

import java.util.Locale;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.core.Holder;

public enum CrystalType {
    AIR,
    FIRE,
    WATER,
    EARTH,
    ORDER,
    ENTROPY;

    public String getName() {
        return name().toLowerCase(Locale.ROOT);
    }

    // original BlockCustomOreItem.colors, one past the cinnabar slot
    public int colour() {
        return switch (this) {
            case AIR -> 0xFFFF7E;
            case FIRE -> 0xFF3C01;
            case WATER -> 0x0090FF;
            case EARTH -> 0x00A000;
            case ORDER -> 0xEECCFF;
            case ENTROPY -> 0x555577;
        };
    }

    // original UtilsFX.infusedStoneSparkle colour types
    public int sparkle() {
        return switch (this) {
            case AIR -> 1;
            case FIRE -> 4;
            case WATER -> 2;
            case EARTH -> 3;
            case ORDER -> 6;
            case ENTROPY -> 5;
        };
    }

    public Holder<Aspect> aspect() {
        return switch (this) {
            case AIR -> ModAspects.AIR;
            case FIRE -> ModAspects.FIRE;
            case WATER -> ModAspects.WATER;
            case EARTH -> ModAspects.EARTH;
            case ORDER -> ModAspects.ORDER;
            case ENTROPY -> ModAspects.ENTROPY;
        };
    }
}
