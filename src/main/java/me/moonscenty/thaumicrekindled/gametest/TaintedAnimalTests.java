package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.taint.FluxGooBlock;
import me.moonscenty.thaumicrekindled.entity.ThaumicSlime;
import me.moonscenty.thaumicrekindled.entity.TaintedCow;
import me.moonscenty.thaumicrekindled.entity.TaintedCreeper;
import me.moonscenty.thaumicrekindled.entity.TaintedSheep;
import me.moonscenty.thaumicrekindled.player.effect.ModEffects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class TaintedAnimalTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos AT = new BlockPos(5, 2, 5);

    private static <T extends net.minecraft.world.entity.Mob> T poisoned(GameTestHelper helper, EntityType<T> type) {
        helper.setBlock(AT.below(), Blocks.STONE);
        T creature = helper.spawnWithNoFreeWill(type, AT);
        creature.addEffect(new MobEffectInstance(ModEffects.TAINT_POISON, 200, 0));
        return creature;
    }

    private static <T extends net.minecraft.world.entity.Entity> java.util.List<T> around(GameTestHelper helper,
            Class<T> kind) {
        return helper.getLevel().getEntitiesOfClass(kind, helper.getBounds().inflate(2)).stream()
                .map(kind::cast).toList();
    }

    @GameTest(template = TEMPLATE)
    public static void aPoisonedCowIsMadeOver(GameTestHelper helper) {
        var cow = poisoned(helper, EntityType.COW);
        cow.kill();
        helper.assertTrue(cow.isRemoved(), "the cow is gone");
        helper.assertValueEqual(around(helper, TaintedCow.class).size(), 1, "and a tainted cow stands there");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPoisonedGolemLeavesASlimeAndItsLoot(GameTestHelper helper) {
        var golem = poisoned(helper, EntityType.IRON_GOLEM);
        golem.kill();
        helper.assertTrue(golem.isRemoved(), "the golem is gone at once");
        var slimes = helper.getLevel().getEntitiesOfClass(ThaumicSlime.class, golem.getBoundingBox().inflate(1.0));
        helper.assertTrue(slimes.stream().anyMatch(s -> s.slimeSize() == 7 && s.position().equals(golem.position())), "a slime of seven");
        helper.assertTrue(!helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                golem.getBoundingBox().inflate(2.0)).isEmpty(), "with what it dropped");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPoisonedZombieLeavesASlime(GameTestHelper helper) {
        var zombie = poisoned(helper, EntityType.ZOMBIE);
        // adult only: a baby leaves a smaller slime; slimes from other plots may wander near
        if (zombie instanceof net.minecraft.world.entity.monster.Zombie grown) {
            grown.setBaby(false);
            // a leader zombie may roll extra health
            grown.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).removeModifiers();
        }
        zombie.kill();
        var slimes = helper.getLevel().getEntitiesOfClass(ThaumicSlime.class, zombie.getBoundingBox().inflate(1.0));
        helper.assertTrue(slimes.stream().anyMatch(s -> s.slimeSize() == 3 && s.position().equals(zombie.position())), "a slime of three");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anUnpoisonedCowStaysDead(GameTestHelper helper) {
        helper.setBlock(AT.below(), Blocks.STONE);
        var cow = helper.spawnWithNoFreeWill(EntityType.COW, AT);
        cow.kill();
        helper.assertTrue(around(helper, TaintedCow.class).isEmpty(), "nothing gets up");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aTaintedCreeperSpreadsPoison(GameTestHelper helper) {
        helper.setBlock(AT.below(), Blocks.STONE);
        helper.setBlock(AT.east(2).below(), Blocks.STONE);
        TaintedCreeper creeper = helper.spawnWithNoFreeWill(ModEntities.TAINTED_CREEPER.get(), AT);
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, AT.east(2));
        creeper.setSwelling(1);
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(creeper.isRemoved(), "it went off");
            helper.assertTrue(pig.hasEffect(ModEffects.TAINT_POISON), "the pig is poisoned");
            helper.assertBlockPresent(Blocks.STONE, AT.below());
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void aTaintedSheepShearsPurple(GameTestHelper helper) {
        helper.setBlock(AT.below(), Blocks.STONE);
        TaintedSheep sheep = helper.spawnWithNoFreeWill(ModEntities.TAINTED_SHEEP.get(), AT);
        helper.assertTrue(sheep.isShearable(null, new ItemStack(Items.SHEARS), helper.getLevel(),
                sheep.blockPosition()),
                "it can be shorn");
        var wool = sheep.onSheared(null, new ItemStack(Items.SHEARS), helper.getLevel(), sheep.blockPosition());
        helper.assertTrue(!wool.isEmpty() && wool.getFirst().is(Items.PURPLE_WOOL), "purple wool");
        helper.assertTrue(sheep.isSheared(), "and it is shorn");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aSlimeGrowsInGoo(GameTestHelper helper) {
        helper.setBlock(AT.below(), Blocks.STONE);
        helper.setBlock(AT, ModBlocks.FLUX_GOO.get());
        ThaumicSlime slime = helper.spawnWithNoFreeWill(ModEntities.THAUMIC_SLIME.get(), AT);
        slime.setSlimeSize(1);
        BlockPos where = helper.absolutePos(AT);
        for (int wade = 0; wade < 50 && slime.slimeSize() == 1; wade++) {
            helper.getLevel().getBlockState(where).entityInside(helper.getLevel(), where, slime);
        }
        helper.assertValueEqual(slime.slimeSize(), 2, "it grew");
        helper.assertTrue(helper.getLevel().getBlockState(where).getValue(FluxGooBlock.LEVEL) == FluxGooBlock.FULL - 1,
                "out of a depth of the goo");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aSlimeBursts(GameTestHelper helper) {
        helper.setBlock(AT.below(), Blocks.STONE);
        ThaumicSlime slime = helper.spawnWithNoFreeWill(ModEntities.THAUMIC_SLIME.get(), AT);
        slime.setSlimeSize(9);
        slime.kill();
        helper.runAfterDelay(30, () -> {
            var little = around(helper, ThaumicSlime.class).stream().filter(s -> s.slimeSize() == 1).count();
            helper.assertValueEqual((int) little, 3, "a little slime for each root of its nine");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void gooCongeals(GameTestHelper helper) {
        helper.setBlock(AT.below(), Blocks.STONE);
        helper.setBlock(AT, ModBlocks.FLUX_GOO.get());
        BlockPos where = helper.absolutePos(AT);
        RandomSource random = RandomSource.create(5L);
        for (int turn = 0; turn < 500 && helper.getLevel().getBlockState(where).is(ModBlocks.FLUX_GOO.get());
                turn++) {
            helper.setBlock(AT, ModBlocks.FLUX_GOO.get());
            helper.getLevel().getBlockState(where).randomTick(helper.getLevel(), where, random);
        }
        helper.assertFalse(around(helper, ThaumicSlime.class).isEmpty(), "a slime came of it");
        helper.succeed();
    }
}
