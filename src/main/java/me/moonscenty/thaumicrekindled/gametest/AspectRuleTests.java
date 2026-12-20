package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.item.CrystallizedEssenceItem;
import me.moonscenty.thaumicrekindled.item.PhialItem;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDamageTypes;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModWandParts;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class AspectRuleTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void containersCountWhatIsInThem(GameTestHelper helper) {
        var fire = ModAspects.FIRE;
        helper.assertValueEqual(Aspects.of(CrystallizedEssenceItem.of(fire)).get(fire), 1, "a crystal holds one");
        ItemStack phial = PhialItem.filled(new ItemStack(ModItems.PHIAL.get()), fire);
        helper.assertValueEqual(Aspects.of(phial).get(fire) - Aspects.of(ModItems.PHIAL.get()).get(fire), 8, "a phial eight");
        ItemStack jar = new ItemStack(ModBlocks.JAR.get());
        jar.set(ModDataComponents.CONTENTS.get(), AspectList.of(fire, JarBlockEntity.CAPACITY / 2));
        helper.assertValueEqual(Aspects.of(jar).get(fire) - Aspects.of(jar.getItem()).get(fire),
                Math.min(64, JarBlockEntity.CAPACITY / 2), "a jar what was poured in");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void potionsCarryTheirEffects(GameTestHelper helper) {
        AspectList water = Aspects.of(PotionContents.createItemStack(Items.POTION, Potions.WATER));
        helper.assertValueEqual(water.get(ModAspects.WATER), 1, "water");
        helper.assertValueEqual(water.get(ModAspects.CRYSTAL), 1, "and glass");

        AspectList healing = Aspects.of(PotionContents.createItemStack(Items.POTION, Potions.STRONG_HEALING));
        helper.assertValueEqual(healing.get(ModAspects.HEAL), 6, "strong healing is three a level");
        helper.assertValueEqual(healing.get(ModAspects.MAGIC), 4, "and two of magic a level");

        AspectList splash = Aspects.of(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.FIRE_RESISTANCE));
        helper.assertValueEqual(splash.get(ModAspects.ENTROPY), 2, "splashing is entropy");
        helper.assertValueEqual(splash.get(ModAspects.FIRE), 2, "fire resistance has its own mix");
        helper.assertValueEqual(splash.get(ModAspects.ARMOR), 1, "of fire and armour");
        AspectList splashedWater = Aspects.of(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.WATER));
        helper.assertValueEqual(splashedWater.get(ModAspects.ENTROPY), 0, "a splash of nothing has no entropy");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aChargedCreeperAndAPlayerHaveTheirOwnAspects(GameTestHelper helper) {
        var creeper = helper.spawnWithNoFreeWill(EntityType.CREEPER, new BlockPos(1, 2, 1));
        AspectList plain = Aspects.of(creeper);
        helper.assertValueEqual(plain.get(ModAspects.ENERGY), 0, "a plain creeper has no potentia");
        var saved = new net.minecraft.nbt.CompoundTag();
        creeper.addAdditionalSaveData(saved);
        saved.putBoolean("powered", true);
        creeper.readAdditionalSaveData(saved);
        AspectList charged = Aspects.of(creeper);
        helper.assertValueEqual(charged.get(ModAspects.PLANT), 3, "a charged creeper has herba 3");
        helper.assertValueEqual(charged.get(ModAspects.FIRE), 3, "ignis 3");
        helper.assertValueEqual(charged.get(ModAspects.ENERGY), 3, "and potentia 3");

        AspectList someone = Aspects.ofPlayer("someone");
        helper.assertTrue(someone.get(ModAspects.MAN) >= 4, "a player is humanus");
        int total = someone.sortedByName().stream().mapToInt(someone::get).sum();
        helper.assertValueEqual(total, 16, "with three more aspects of four each");
        helper.assertValueEqual(Aspects.ofPlayer("someone"), someone, "always the same three for one name");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void wandsCarryThePriceOfTheirParts(GameTestHelper helper) {
        ItemStack wand = WandItem.of(ModWandParts.GREATWOOD, ModWandParts.GOLD);
        int cost = WandItem.rod(wand).craftCost() + WandItem.cap(wand).craftCost();
        AspectList carried = Aspects.of(wand);
        helper.assertTrue(carried.get(ModAspects.MAGIC) >= cost / 2, "magic of half the parts");
        helper.assertTrue(carried.get(ModAspects.TOOL) >= cost / 3, "and tool of a third");
        helper.succeed();
    }

    // worked by hand from the original's derivation: parts are never cut to six, only the end result
    @GameTest(template = TEMPLATE)
    public static void derivedItemsMatchTheOriginalsSums(GameTestHelper helper) {
        AspectList goggles = Aspects.of(ModItems.GOGGLES.get());
        helper.assertValueEqual(goggles, AspectList.of(ModAspects.AIR, 6).add(ModAspects.BEAST, 3)
                .add(ModAspects.GREED, 7).add(ModAspects.METAL, 10).add(ModAspects.CLOTH, 6)
                .add(ModAspects.SENSES, 4), "goggles keep beast over armour");
        AspectList ear = Aspects.of(ModBlocks.ARCANE_EAR.get().asItem());
        helper.assertValueEqual(ear, AspectList.of(ModAspects.AIR, 3).add(ModAspects.MIND, 3).add(ModAspects.GREED, 6)
                .add(ModAspects.METAL, 12).add(ModAspects.ORDER, 3).add(ModAspects.SENSES, 4), "the ear");
        helper.assertValueEqual(Aspects.of(ModItems.TRIPLE_MEAT_TREAT.get()),
                AspectList.of(ModAspects.HUNGER, 2).add(ModAspects.HEAL, 1), "the treat");
        helper.assertValueEqual(Aspects.of(ModItems.WAND.get()), AspectList.of(ModAspects.METAL, 4),
                "a bare wand is its caps and stick, not the assembly's price");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void toolRanksMatchTheOriginal(GameTestHelper helper) {
        helper.assertValueEqual(Aspects.of(Items.SHEARS).get(ModAspects.HARVEST), 3, "shears");
        helper.assertValueEqual(Aspects.of(Items.GOLDEN_HOE).get(ModAspects.HARVEST), 1, "a gold hoe wears out at once");
        helper.assertValueEqual(Aspects.of(Items.DIAMOND_HOE).get(ModAspects.HARVEST), 4, "a diamond hoe");
        helper.assertValueEqual(Aspects.of(ModItems.METAL_TOOLS.get("thaumium_pickaxe").get()).get(ModAspects.MINE), 4,
                "an thaumium pickaxe digs like diamond");
        helper.assertValueEqual(Aspects.of(ModItems.METAL_TOOLS.get("void_pickaxe").get()).get(ModAspects.MINE), 5,
                "and a void one better");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aCrucibleResultIsCatalystPlusTheRootOfWhatItTook(GameTestHelper helper) {
        AspectList coal = Aspects.of(Items.COAL);
        AspectList alumentum = Aspects.of(ModItems.ALUMENTUM.get());
        helper.assertValueEqual(alumentum.get(ModAspects.ENTROPY), coal.get(ModAspects.ENTROPY) + 1, "root of three is one");
        helper.assertValueEqual(alumentum.get(ModAspects.ENERGY), coal.get(ModAspects.ENERGY) + 1, "for each aspect");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void nitorComesOutSingle(GameTestHelper helper) {
        var made = helper.getLevel().getRecipeManager().byKey(ThaumicRekindled.id("nitor")).orElseThrow();
        ItemStack result = made.value().getResultItem(helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModBlocks.NITOR.get().asItem()), "nitor, found " + result);
        helper.assertValueEqual(result.getCount(), 1, "one at a time");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void fuelsBurnAsLongAsTheOriginal(GameTestHelper helper) {
        helper.assertValueEqual(new ItemStack(ModItems.ALUMENTUM.get()).getBurnTime(RecipeType.SMELTING), 6400, "alumentum");
        helper.assertValueEqual(new ItemStack(ModBlocks.GREATWOOD.log().get()).getBurnTime(RecipeType.SMELTING), 400,
                "greatwood");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void whatDissolvesLeavesCrystals(GameTestHelper helper) {
        for (int east = 0; east < 12; east++) {
            var cow = helper.spawn(EntityType.COW, new BlockPos(4 + east * 2, 2, 8));
            cow.hurt(ModDamageTypes.dissolve(helper.getLevel()), 1000.0F);
        }
        helper.succeedWhen(() -> helper.assertTrue(helper.getLevel()
                .getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(2.0)).stream()
                .anyMatch(item -> item.getItem().is(ModItems.CRYSTALLIZED_ESSENCE.get())), "no crystals yet"));
    }
}
