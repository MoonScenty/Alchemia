package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.AlchemicalFurnaceBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class EssentiaFittingsTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos JAR = new BlockPos(3, 2, 3);

    @GameTest(template = TEMPLATE)
    public static void aSmelterIsFedFromTheSidesAndFuelledFromBelow(GameTestHelper helper) {
        helper.setBlock(JAR, ModBlocks.ALCHEMICAL_FURNACE.get());
        AlchemicalFurnaceBlockEntity smelter = (AlchemicalFurnaceBlockEntity) helper.getLevel()
                .getBlockEntity(helper.absolutePos(JAR));
        helper.assertValueEqual(smelter.getSlotsForFace(Direction.UP).length, 0, "nothing goes in at the top");
        helper.assertValueEqual(smelter.getSlotsForFace(Direction.DOWN)[0], AlchemicalFurnaceBlockEntity.SLOT_FUEL,
                "fuel goes in at the bottom");
        for (Direction side : Direction.Plane.HORIZONTAL) {
            helper.assertValueEqual(smelter.getSlotsForFace(side)[0], AlchemicalFurnaceBlockEntity.SLOT_INPUT,
                    "what is smelted goes in at the " + side.getName());
        }
        helper.succeed();
    }
}
