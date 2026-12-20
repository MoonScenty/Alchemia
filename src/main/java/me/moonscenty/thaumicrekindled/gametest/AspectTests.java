package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class AspectTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void registryHoldsEveryAspect(GameTestHelper helper) {
        helper.assertTrue(ModAspects.REGISTRY.size() == 48, "expected 48 aspects but found " + ModAspects.REGISTRY.size());
        helper.assertTrue(ModAspects.primals().size() == 6, "expected 6 primals but found " + ModAspects.primals().size());
        helper.assertTrue(ModAspects.compounds().size() == 42, "expected 42 compounds but found " + ModAspects.compounds().size());
        helper.assertTrue(ModAspects.AIR.get().isPrimal(), "aer should be primal");
        helper.assertTrue(!ModAspects.VOID.get().isPrimal(), "vacuos should be a compound");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void everyCompoundReducesToPrimals(GameTestHelper helper) {
        for (Holder<Aspect> holder : ModAspects.compounds()) {
            int complexity = holder.value().complexity();
            helper.assertTrue(complexity > 0 && complexity < 10,
                    holder.value().tag() + " has an implausible complexity of " + complexity);
        }
        helper.assertTrue(ModAspects.VOID.get().complexity() == 1, "vacuos should sit one step above the primals");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aspectsCombineEitherWayRound(GameTestHelper helper) {
        // compare aspects, not holders: the registry hands back its own holder
        helper.assertTrue(ModAspects.combine(ModAspects.AIR, ModAspects.ENTROPY).map(Holder::value).orElse(null) == ModAspects.VOID.get(),
                "aer + perditio should make vacuos");
        helper.assertTrue(ModAspects.combine(ModAspects.ENTROPY, ModAspects.AIR).map(Holder::value).orElse(null) == ModAspects.VOID.get(),
                "the order of the two aspects should not matter");
        helper.assertTrue(ModAspects.combine(ModAspects.AIR, ModAspects.AIR).isEmpty(), "aer twice should make nothing");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void listAddsAndTakesAway(GameTestHelper helper) {
        AspectList list = AspectList.EMPTY.add(ModAspects.FIRE, 3).add(ModAspects.FIRE, 2).add(ModAspects.WATER, 4);
        helper.assertTrue(list.get(ModAspects.FIRE) == 5, "ignis should have added up to 5, was " + list.get(ModAspects.FIRE));
        helper.assertTrue(list.total() == 9, "the total should be 9, was " + list.total());
        helper.assertTrue(list.sortedByAmount().getFirst().value() == ModAspects.FIRE.get(),
                "ignis totals 5 against aqua's 4, so it should sort first");

        helper.assertTrue(list.reduce(ModAspects.WATER, 4).contains(ModAspects.WATER) == false, "aqua should be gone once spent");
        helper.assertTrue(list.scale(0.5F).get(ModAspects.FIRE) == 2, "half of 5 should round down to 2");
        helper.assertTrue(list.capAt(4).get(ModAspects.FIRE) == 4, "ignis should have been capped to 4");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void cullKeepsTheTellingAspects(GameTestHelper helper) {
        AspectList tied = AspectList.EMPTY
                .add(ModAspects.AIR, 10).add(ModAspects.EARTH, 10).add(ModAspects.FIRE, 10)
                .add(ModAspects.WATER, 10).add(ModAspects.ORDER, 10).add(ModAspects.ENTROPY, 10)
                .add(ModAspects.MAN, 10);
        helper.assertTrue(tied.size() == 7, "the test list should start with 7 aspects");

        AspectList culled = tied.cull();
        helper.assertTrue(culled.size() == AspectList.MAX_ASPECTS, "the cull should leave 6, left " + culled.size());
        helper.assertTrue(culled.contains(ModAspects.MAN), "humanus outweighs a primal at the same amount");

        AspectList lopsided = AspectList.EMPTY
                .add(ModAspects.AIR, 20).add(ModAspects.EARTH, 20).add(ModAspects.FIRE, 20)
                .add(ModAspects.WATER, 20).add(ModAspects.ORDER, 20).add(ModAspects.ENTROPY, 20)
                .add(ModAspects.MAN, 1);
        helper.assertTrue(!lopsided.cull().contains(ModAspects.MAN), "a lone point of humanus should have been dropped");

        helper.assertTrue(AspectList.EMPTY.add(ModAspects.AIR, 1).cull().size() == 1, "a short list should come through untouched");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void listSurvivesSavingAndLoading(GameTestHelper helper) {
        AspectList original = AspectList.EMPTY.add(ModAspects.SOUL, 7).add(ModAspects.TAINT, 2);

        Tag saved = AspectList.CODEC.encodeStart(NbtOps.INSTANCE, original).getOrThrow();
        AspectList loaded = AspectList.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
        helper.assertTrue(loaded.equals(original), "the list changed on the way through nbt: " + loaded);

        Tag emptySaved = AspectList.CODEC.encodeStart(NbtOps.INSTANCE, AspectList.EMPTY).getOrThrow();
        helper.assertTrue(AspectList.CODEC.parse(NbtOps.INSTANCE, emptySaved).getOrThrow().isEmpty(), "an empty list should stay empty");

        List<Holder<Aspect>> order = original.sortedByName();
        helper.assertTrue(order.getFirst().value() == ModAspects.SOUL.get(), "spiritus sorts before vitium by name");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void writtenDownItemsUseTheirOwnAspects(GameTestHelper helper) {
        AspectList iron = Aspects.of(Items.IRON_INGOT);
        helper.assertTrue(iron.get(ModAspects.METAL) == 4, "an iron ingot should be metallum 4, was " + iron);

        helper.assertTrue(Aspects.of(Items.APPLE).get(ModAspects.CROP) == 2, "an apple should be messis 2");
        helper.assertTrue(Aspects.of(Items.STICK).get(ModAspects.TREE) == 1, "a stick should be arbor 1");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void craftedItemsTraceBackThroughTheirRecipe(GameTestHelper helper) {
        AspectList pickaxe = Aspects.of(Items.IRON_PICKAXE);
        ThaumicRekindled.LOGGER.info("iron pickaxe traced back to {}", pickaxe);

        helper.assertTrue(pickaxe.get(ModAspects.METAL) == 9, "the pickaxe should carry metallum 9, was " + pickaxe);
        helper.assertTrue(pickaxe.get(ModAspects.TREE) == 1, "the pickaxe should carry arbor 1, was " + pickaxe);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void makingSeveralAtOnceSplitsTheAspects(GameTestHelper helper) {
        AspectList plank = Aspects.of(Items.OAK_PLANKS);
        AspectList stairs = Aspects.of(Items.OAK_STAIRS);
        ThaumicRekindled.LOGGER.info("oak planks {} -> oak stairs {}", plank, stairs);

        helper.assertTrue(stairs.total() <= plank.total(), "stairs should not out-weigh the planks they came from");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void ourOwnMaterialsAreWrittenDown(GameTestHelper helper) {
        helper.assertTrue(Aspects.of(ModItems.AMBER.get()).get(ModAspects.TRAP) == 2, "amber should be vinculum 2");
        helper.assertTrue(Aspects.of(ModItems.SHARDS.get(CrystalType.FIRE).get()).get(ModAspects.FIRE) == 2,
                "a fire shard should be ignis 2");
        helper.assertTrue(Aspects.of(ModItems.BALANCED_SHARD.get()).size() == AspectList.MAX_ASPECTS,
                "the balanced shard holds six aspects once culled");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void mobsCarryTheirOwnAspects(GameTestHelper helper) {
        helper.assertTrue(Aspects.of(EntityType.ZOMBIE).get(ModAspects.UNDEAD) == 2, "a zombie should be exanimis 2");
        helper.assertTrue(Aspects.of(EntityType.COW).get(ModAspects.BEAST) == 3, "a cow should be bestia 3");
        helper.assertTrue(Aspects.of(EntityType.BLAZE).get(ModAspects.ELDRITCH) == 4, "a blaze should be alienis 4");
        helper.assertTrue(Aspects.of(me.moonscenty.thaumicrekindled.registry.ModEntities.ELDRITCH_GOLEM.get()).isEmpty(),
                "the original lists nothing for the eldritch golem");
        helper.assertTrue(Aspects.of(EntityType.PHANTOM).isEmpty(), "an unlisted mob should come back empty");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void unknownThingsComeBackEmpty(GameTestHelper helper) {
        helper.assertTrue(Aspects.of(Items.BARRIER).isEmpty(), "a barrier should have no aspects");
        helper.assertTrue(Aspects.of(ItemStack.EMPTY).isEmpty(), "an empty stack should have no aspects");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void toolsAndArmourEarnTheirOwnAspects(GameTestHelper helper) {
        AspectList pickaxe = Aspects.of(Items.IRON_PICKAXE);
        ThaumicRekindled.LOGGER.info("iron pickaxe with bonuses: {}", pickaxe);
        helper.assertTrue(pickaxe.get(ModAspects.MINE) == 3, "an iron pickaxe should be perfodio 3, was " + pickaxe);

        helper.assertTrue(Aspects.of(Items.WOODEN_PICKAXE).get(ModAspects.MINE) == 1, "a wooden pickaxe should be perfodio 1");
        helper.assertTrue(Aspects.of(Items.DIAMOND_PICKAXE).get(ModAspects.MINE) == 4, "a diamond pickaxe should be perfodio 4");

        AspectList sword = Aspects.of(Items.IRON_SWORD);
        helper.assertTrue(sword.get(ModAspects.WEAPON) == 3, "an iron sword should be telum 3, was " + sword);
        helper.assertTrue(sword.get(ModAspects.TOOL) == 0, "a sword is no tool");

        AspectList chestplate = Aspects.of(Items.IRON_CHESTPLATE);
        helper.assertTrue(chestplate.get(ModAspects.ARMOR) == 6, "an iron chestplate should be tutamen 6, was " + chestplate);

        AspectList bow = Aspects.of(Items.BOW);
        helper.assertTrue(bow.get(ModAspects.WEAPON) == 3 && bow.get(ModAspects.FLIGHT) == 1, "a bow should be telum 3 and volatus 1");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void whatWasBoiledIntoItCounts(GameTestHelper helper) {
        AspectList seed = Aspects.of(new ItemStack(ModItems.VOID_SEED.get()));
        ThaumicRekindled.LOGGER.info("void seed reads as {}", seed);
        helper.assertTrue(seed.get(ModAspects.DARKNESS) > 0, "a void seed should reek of tenebrae, was " + seed);
        helper.assertTrue(seed.get(ModAspects.VOID) > 0, "and of vacuos, was " + seed);

        AspectList ingot = Aspects.of(new ItemStack(ModItems.THAUMIUM_INGOT.get()));
        ThaumicRekindled.LOGGER.info("thaumium ingot reads as {}", ingot);
        helper.assertTrue(ingot.get(ModAspects.METAL) > 0, "it is still metal, was " + ingot);
        helper.assertTrue(ingot.get(ModAspects.MAGIC) > 0, "with the praecantatio it was steeped in, was " + ingot);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void whatWasInfusedIntoItCounts(GameTestHelper helper) {
        AspectList rod = Aspects.of(new ItemStack(ModItems.WAND_RODS.get("obsidian").get()));
        ThaumicRekindled.LOGGER.info("obsidian rod reads as {}", rod);
        helper.assertTrue(rod.get(ModAspects.MAGIC) > 0, "an infused rod carries the praecantatio it drank, was " + rod);
        helper.assertTrue(rod.get(ModAspects.DARKNESS) > 0, "and the tenebrae, was " + rod);

        AspectList stone = Aspects.of(new ItemStack(net.minecraft.world.item.Items.OBSIDIAN));
        helper.assertTrue(rod.total() > stone.total(),
                "and is worth more than the block it was cut from, " + rod + " against " + stone);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void enchantmentsAddToTheOneStack(GameTestHelper helper) {
        Holder<Enchantment> sharpness = helper.getLevel().registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS);

        ItemStack plain = new ItemStack(Items.IRON_SWORD);
        ItemStack keen = plain.copy();
        keen.enchant(sharpness, 4);

        AspectList plainAspects = Aspects.of(plain);
        AspectList keenAspects = Aspects.of(keen);
        ThaumicRekindled.LOGGER.info("plain sword {} vs sharpness IV {}", plainAspects, keenAspects);

        helper.assertTrue(keenAspects.get(ModAspects.WEAPON) == 4, "sharpness IV should lift telum to 4, was " + keenAspects);
        helper.assertTrue(keenAspects.get(ModAspects.MAGIC) == 4, "four levels of enchanting should show as praecantatio 4");
        helper.assertTrue(plainAspects.get(ModAspects.MAGIC) == 0, "an unenchanted sword should carry no praecantatio");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void someItemsCarryTheOriginalsAspects(GameTestHelper helper) {
        AspectList glowstone = Aspects.of(Items.GLOWSTONE_DUST);
        helper.assertTrue(glowstone.get(ModAspects.LIGHT) == 2 && glowstone.get(ModAspects.SENSES) == 1,
                "glowstone dust should be lux 2, sensus 1, was " + glowstone);
        helper.assertTrue(Aspects.of(Items.CHICKEN).get(ModAspects.FLESH) == 3, "raw chicken is corpus 3");
        helper.assertTrue(Aspects.of(Items.LAPIS_LAZULI).get(ModAspects.SENSES) == 1, "lapis should be sensus 1");
        helper.assertTrue(Aspects.of(Items.COPPER_INGOT).get(ModAspects.EXCHANGE) == 1, "copper should be permutatio 1");
        helper.assertTrue(Aspects.of(Items.POPPY).get(ModAspects.LIFE) == 1, "a flower should be victus 1");
        AspectList balanced = Aspects.of(ModItems.BALANCED_SHARD.get());
        helper.assertTrue(balanced.get(ModAspects.MAGIC) == 1 && balanced.get(ModAspects.CRYSTAL) == 1,
                "a balanced shard keeps the shard it was boiled from, was " + balanced);
        helper.succeed();
    }
}
