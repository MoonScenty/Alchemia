package me.moonscenty.thaumicrekindled.block;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;

// original BlockCustomOre metadata 1-6: stone that the aura has settled into
public class InfusedStoneBlock extends DropExperienceBlock {
    private final CrystalType type;

    public InfusedStoneBlock(CrystalType type, Properties properties) {
        super(UniformInt.of(0, 3), properties);
        this.type = type;
    }

    public CrystalType getType() {
        return type;
    }
}
