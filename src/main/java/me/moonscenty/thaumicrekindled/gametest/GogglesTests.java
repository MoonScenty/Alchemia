package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import java.util.Map;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.ShownAspects;
import me.moonscenty.thaumicrekindled.block.entity.RechargePedestalBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class GogglesTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void nodesAreSeenThroughThem(GameTestHelper helper) {
        helper.assertTrue(new ItemStack(ModItems.GOGGLES.get()).is(ModTags.Items.REVEALS),
                "an aura node can be seen through them");
        helper.assertTrue(new ItemStack(ModItems.ROBES.get("void_robe_helm").get()).is(ModTags.Items.REVEALS),
                "the void robe's hood sees what the goggles see");
        helper.assertFalse(new ItemStack(Items.IRON_HELMET).is(ModTags.Items.REVEALS),
                "and not through an iron helmet");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theyAreWornOnTheHead(GameTestHelper helper) {
        helper.assertTrue(new ItemStack(ModItems.GOGGLES.get()).is(ItemTags.HEAD_ARMOR),
                "they go on the head");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theyReadWhatTheOriginalShowed(GameTestHelper helper) {
        BlockPos pedestal = new BlockPos(2, 2, 2);
        helper.setBlock(pedestal, ModBlocks.RECHARGE_PEDESTAL.get());
        RechargePedestalBlockEntity held = (RechargePedestalBlockEntity) helper.getBlockEntity(pedestal);
        held.setItem(0, new ItemStack(ModItems.WAND.get()));
        Map<Holder<Aspect>, Integer> shown = held.shownAspects();
        helper.assertValueEqual(shown.size(), 6, "a wand on a pedestal shows every primal");
        helper.assertValueEqual(shown.get(ModAspects.AIR), 0, "an empty one as 0");

        BlockPos crucible = new BlockPos(4, 2, 2);
        helper.setBlock(crucible, ModBlocks.CRUCIBLE.get());
        helper.assertTrue(helper.getBlockEntity(crucible) instanceof ShownAspects, "the crucible shows what is in it");
        BlockPos furnace = new BlockPos(6, 2, 2);
        helper.setBlock(furnace, ModBlocks.ALCHEMICAL_FURNACE.get());
        helper.assertFalse(helper.getBlockEntity(furnace) instanceof ShownAspects,
                "the alchemical furnace shows nothing");
        helper.succeed();
    }
}
