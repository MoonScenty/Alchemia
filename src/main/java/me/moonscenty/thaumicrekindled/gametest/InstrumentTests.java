package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.item.EssentiaResonatorItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class InstrumentTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HERE = new BlockPos(8, 2, 8);

    private static String key(Component line) {
        return line.getContents() instanceof TranslatableContents words ? words.getKey() : "";
    }

    private static Object argument(Component line, int index) {
        return ((TranslatableContents) line.getContents()).getArgs()[index];
    }

    @GameTest(template = TEMPLATE)
    public static void theResonatorReadsAJar(GameTestHelper helper) {
        helper.setBlock(HERE, ModBlocks.JAR.get());
        JarBlockEntity jar = (JarBlockEntity) helper.getBlockEntity(HERE);
        for (int i = 0; i < 3; i++) {
            jar.accept(ModAspects.FIRE);
        }

        List<Component> lines = EssentiaResonatorItem.report(helper.getLevel(), helper.absolutePos(HERE),
                Direction.UP);
        helper.assertValueEqual(lines.size(), 2, "one line for what it holds and one for its suction");
        helper.assertValueEqual(key(lines.get(0)), "item.thaumicrekindled.essentia_resonator.contains", "the first line");
        helper.assertValueEqual(argument(lines.get(0), 0), 3, "it holds three");
        helper.assertValueEqual(argument(lines.get(1), 0), 32, "an unlabelled jar pulls at 32");
        Component type = (Component) argument(lines.get(1), 1);
        helper.assertTrue(type.getString().equals(ModAspects.FIRE.value().displayName().getString()),
                "a jar with fire in it pulls for fire, not " + type.getString());

        helper.setBlock(HERE.east(2), ModBlocks.ALCHEMICAL_FURNACE.get());
        helper.assertTrue(EssentiaResonatorItem.report(helper.getLevel(), helper.absolutePos(HERE.east(2)),
                Direction.UP).isEmpty(), "a smelter is no essentia transport, so it keeps its own click");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theResonatorReadsATube(GameTestHelper helper) {
        helper.setBlock(HERE, ModBlocks.TUBE.get());
        List<Component> lines = EssentiaResonatorItem.report(helper.getLevel(), helper.absolutePos(HERE),
                Direction.EAST);
        helper.assertValueEqual(lines.size(), 1, "an empty tube only tells its suction");
        helper.assertValueEqual(key((Component) argument(lines.get(0), 1)),
                "item.thaumicrekindled.essentia_resonator.untyped", "a lone tube pulls for nothing in particular");

        helper.setBlock(HERE.above(), Blocks.STONE);
        helper.assertTrue(EssentiaResonatorItem.report(helper.getLevel(), helper.absolutePos(HERE.above()),
                Direction.UP).isEmpty(), "stone has nothing to say");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void coinsAreWorthGold(GameTestHelper helper) {
        var recipes = helper.getLevel().getRecipeManager();
        ItemStack coin = new ItemStack(ModItems.COIN.get());
        CraftingInput nine = CraftingInput.of(3, 3, java.util.Collections.nCopies(9, coin));
        ItemStack ingot = recipes.getRecipeFor(RecipeType.CRAFTING, nine, helper.getLevel())
                .map(recipe -> recipe.value().assemble(nine, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        // original: coins only melt down
        helper.assertTrue(ingot.isEmpty(), "nine coins are no recipe, not " + ingot);

        SingleRecipeInput one = new SingleRecipeInput(coin);
        ItemStack nugget = recipes.getRecipeFor(RecipeType.SMELTING, one, helper.getLevel())
                .map(recipe -> recipe.value().assemble(one, helper.getLevel().registryAccess()))
                .orElse(ItemStack.EMPTY);
        helper.assertTrue(nugget.is(Items.GOLD_NUGGET), "a coin should melt to a gold nugget, not " + nugget);
        helper.succeed();
    }
}
