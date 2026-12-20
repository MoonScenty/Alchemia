package me.moonscenty.thaumicrekindled.gametest;

import java.util.Map;
import java.util.function.Supplier;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class ComplexAspectTests {
    private static final String TEMPLATE = "empty_32x40x32";

    // by aspect, not holder: lists hold the registry's own holders
    private static int amount(AspectList list, Supplier<Aspect> aspect) {
        return list.asMap().entrySet().stream().filter(entry -> entry.getKey().value() == aspect.get())
                .mapToInt(Map.Entry::getValue).sum();
    }

    @GameTest(template = TEMPLATE)
    public static void aChestIsItsPlanksAndSomeRoom(GameTestHelper helper) {
        AspectList chest = Aspects.of(Items.CHEST);
        helper.assertTrue(amount(chest, ModAspects.VOID) >= 4, "the listed room: " + chest);
        helper.assertTrue(amount(chest, ModAspects.TREE) > 0, "and the wood it is made of: " + chest);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void sandstoneIsWorkedOutFromItsSand(GameTestHelper helper) {
        AspectList sandstone = Aspects.of(Items.SANDSTONE);
        helper.assertTrue(amount(sandstone, ModAspects.EARTH) > 0, "earth from the sand: " + sandstone);
        AspectList chiseled = Aspects.of(Items.CHISELED_SANDSTONE);
        helper.assertTrue(amount(chiseled, ModAspects.EARTH) == amount(sandstone, ModAspects.EARTH) - 1
                && amount(chiseled, ModAspects.MAGIC) == amount(sandstone, ModAspects.MAGIC) + 1,
                "chiseled trades one earth for magic: " + chiseled);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void borrowedAspectsFollowWhatTheyBorrowFrom(GameTestHelper helper) {
        helper.assertTrue(Aspects.of(Items.ENCHANTED_BOOK).equals(Aspects.of(Items.BOOK)),
                "an enchanted book is a book");
        AspectList book = Aspects.of(ModItems.THAUMONOMICON.get());
        AspectList shelf = Aspects.of(Items.BOOKSHELF);
        helper.assertTrue(amount(book, ModAspects.MAGIC) == amount(shelf, ModAspects.MAGIC) + 2,
                "the thaumonomicon is a bookshelf with magic: " + book);
        helper.succeed();
    }
}
