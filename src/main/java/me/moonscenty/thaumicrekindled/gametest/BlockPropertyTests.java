package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class BlockPropertyTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static void check(GameTestHelper helper, Block block, float hardness, float resistance) {
        helper.assertValueEqual(block.defaultDestroyTime(), hardness, block.getDescriptionId() + " hardness");
        helper.assertValueEqual(block.getExplosionResistance(), resistance, block.getDescriptionId() + " resistance");
    }

    @GameTest(template = TEMPLATE)
    public static void blocksHaveTheOriginalProperties(GameTestHelper helper) {
        check(helper, ModBlocks.TUBE.get(), 0.5F, 3.0F);
        check(helper, ModBlocks.CRUCIBLE.get(), 2.0F, 12.0F);
        check(helper, ModBlocks.RESEARCH_TABLE.get(), 2.5F, 2.5F);
        check(helper, ModBlocks.INFUSION_MATRIX.get(), 2.0F, 12.0F);
        check(helper, ModBlocks.BELLOWS.get(), 1.0F, 12.0F);
        check(helper, ModBlocks.ARCANE_STONE.get(), 4.0F, 20.0F);
        check(helper, ModBlocks.ARCANE_STONE_BRICKS.slab().get(), 2.0F, 6.0F);
        check(helper, ModBlocks.THAUMIUM_BLOCK.get(), 4.0F, 20.0F);
        check(helper, ModBlocks.TRAVEL_STONE.get(), 2.0F, 6.0F);
        check(helper, ModBlocks.GLYPHED_STONE.get(), 2.0F, 30.0F);
        check(helper, ModBlocks.ANCIENT_DOORWAY.get(), -1.0F, 3600000.0F);
        check(helper, ModBlocks.GREATWOOD.log().get(), 2.5F, 2.5F);
        check(helper, ModBlocks.GREATWOOD.planks().get(), 2.5F, 6.0F);
        check(helper, ModBlocks.GREATWOOD.slab().get(), 2.0F, 3.0F);
        check(helper, ModBlocks.TAINT_SOIL.get(), 1.5F, 6.0F);
        check(helper, ModBlocks.TAINT_CRUST.get(), 1.75F, 6.0F);
        check(helper, ModBlocks.TAINT_FIBRE.get(), 1.0F, 3.0F);
        check(helper, ModBlocks.JAR.get(), 0.3F, 12.0F);
        check(helper, ModBlocks.AMBER_ORE.get(), 1.5F, 3.0F);
        check(helper, ModBlocks.CINNABAR_ORE.get(), 1.5F, 3.0F);
        // original BlockAiry sets no hardness: Nitor breaks at a touch
        check(helper, ModBlocks.NITOR.get(), 0.0F, 0.0F);
        check(helper, ModBlocks.FLESH_BLOCK.get(), 0.2F, 6.0F);

        helper.assertValueEqual(ModBlocks.INFUSION_MATRIX.get().defaultBlockState().getLightEmission(), 10,
                "the matrix gives light 10");
        SoundType jar = ModBlocks.JAR.get().defaultBlockState().getSoundType();
        helper.assertValueEqual(jar.getBreakSound(), ModSounds.JAR.get(), "a jar sounds like a jar");
        SoundType crystal = ModBlocks.CRYSTALS.get(CrystalType.AIR).get().defaultBlockState().getSoundType();
        helper.assertValueEqual(crystal.getBreakSound(), ModSounds.CRYSTAL.get(), "a crystal like a crystal");
        helper.succeed();
    }
}
