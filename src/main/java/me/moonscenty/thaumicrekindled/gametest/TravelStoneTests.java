package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.TravelStoneBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class TravelStoneTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void steppingOnItHastens(GameTestHelper helper) {
        BlockPos stone = new BlockPos(4, 2, 4);
        helper.setBlock(stone, ModBlocks.TRAVEL_STONE.get());
        Pig pig = helper.spawn(EntityType.PIG, stone.above());
        GameTestSteps.stride(pig);
        ModBlocks.TRAVEL_STONE.get().stepOn(helper.getLevel(), helper.absolutePos(stone),
                helper.getBlockState(stone), pig);
        var speed = pig.getEffect(MobEffects.MOVEMENT_SPEED);
        var jump = pig.getEffect(MobEffects.JUMP);
        helper.assertTrue(speed != null && speed.getAmplifier() == 1, "speed II");
        helper.assertTrue(jump != null && jump.getAmplifier() == 0, "jump boost I");
        helper.assertValueEqual(speed.getDuration(), TravelStoneBlock.LASTS, "for two seconds");
        helper.assertTrue(speed.isVisible() && !speed.isAmbient(), "with its particles, as the original");
        pig.discard();
        helper.succeed();
    }
}
