package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.TaintCrawler;
import me.moonscenty.thaumicrekindled.entity.TaintSpore;
import me.moonscenty.thaumicrekindled.entity.TaintSwarm;
import me.moonscenty.thaumicrekindled.entity.Taintacle;
import me.moonscenty.thaumicrekindled.entity.TaintacleTiny;
import me.moonscenty.thaumicrekindled.entity.ThaumicSlime;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class TaintMobTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static void floor(GameTestHelper helper, net.minecraft.world.level.block.Block block, BlockPos... over) {
        for (BlockPos at : over) {
            helper.setBlock(at.below(), block);
        }
    }

    @GameTest(template = TEMPLATE)
    public static void aCrawlerIsASmallSpider(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        floor(helper, Blocks.STONE, at);
        TaintCrawler crawler = helper.spawnWithNoFreeWill(ModEntities.TAINT_CRAWLER.get(), at);
        helper.assertTrue(crawler instanceof net.minecraft.world.entity.monster.Spider, "it climbs as a spider");
        helper.assertValueEqual(crawler.getMaxHealth(), 5.0F, "five health");
        helper.assertValueEqual(crawler.getVoicePitch(), 0.7F, "a lower voice");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aSporeOffItsStalkBursts(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        floor(helper, Blocks.STONE, at);
        TaintSpore spore = helper.spawnWithNoFreeWill(ModEntities.TAINT_SPORE.get(), at);
        spore.setSporeSize(9);
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(spore.isRemoved(), "it burst");
            int crawlers = helper.getLevel().getEntitiesOfClass(TaintCrawler.class, helper.getBounds().inflate(2))
                    .size();
            helper.assertTrue(crawlers >= 3 && crawlers <= 7, "into a third of its size and a few more crawlers");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void aSporeWaitsOnItsStalk(GameTestHelper helper) {
        BlockPos at = new BlockPos(8, 3, 8);
        TaintLand.paint(helper, at);
        helper.setBlock(at.below(2), Blocks.STONE);
        helper.setBlock(at.below(), ModBlocks.TAINT_FIBRE.get().defaultBlockState()
                .setValue(me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.GROWTH,
                        me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.MATURE));
        TaintSpore spore = helper.spawnWithNoFreeWill(ModEntities.TAINT_SPORE.get(), at);
        helper.runAfterDelay(30, () -> {
            helper.assertFalse(spore.isRemoved(), "it waits");
            helper.assertValueEqual(spore.sporeSize(), 2, "small yet");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void aDyingSwarmerLetsOutASwarm(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        floor(helper, Blocks.STONE, at);
        var swarmer = helper.spawnWithNoFreeWill(ModEntities.TAINT_SPORE_SWARMER.get(), at);
        helper.assertValueEqual(swarmer.getMaxHealth(), 75.0F, "seventy-five health");
        swarmer.kill();
        helper.runAfterDelay(5, () -> {
            helper.assertFalse(helper.getLevel().getEntitiesOfClass(TaintSwarm.class, helper.getBounds().inflate(2))
                    .isEmpty(), "a swarm got out");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void slimesMerge(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        floor(helper, Blocks.STONE, at);
        ThaumicSlime one = helper.spawn(ModEntities.THAUMIC_SLIME.get(), at);
        ThaumicSlime other = helper.spawn(ModEntities.THAUMIC_SLIME.get(), at);
        one.setSlimeSize(2);
        other.setSlimeSize(3);
        one.tickCount = 200;
        other.tickCount = 200;
        helper.succeedWhen(() -> {
            var left = helper.getLevel().getEntitiesOfClass(ThaumicSlime.class, helper.getBounds().inflate(2));
            helper.assertTrue(left.size() == 1 && left.getFirst().slimeSize() == 5, "one slime of five");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void taintPoisonHasItsOwnDeath(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        floor(helper, Blocks.STONE, at);
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, at);
        pig.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                me.moonscenty.thaumicrekindled.player.effect.ModEffects.TAINT_POISON, 200, 0));
        helper.succeedWhen(() -> helper.assertTrue(pig.getLastDamageSource() != null
                && pig.getLastDamageSource().is(me.moonscenty.thaumicrekindled.registry.ModDamageTypes.TAINT),
                "it was the taint"));
    }

    @GameTest(template = TEMPLATE)
    public static void taintedCreaturesKeepTogether(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        floor(helper, ModBlocks.TAINT_SOIL.get(), at, at.east(3));
        TaintCrawler crawler = helper.spawnWithNoFreeWill(ModEntities.TAINT_CRAWLER.get(), at);
        Taintacle tentacle = helper.spawnWithNoFreeWill(ModEntities.TAINTACLE.get(), at.east(3));
        helper.assertFalse(crawler.canAttack(tentacle), "a crawler leaves a taintacle be");
        helper.assertFalse(tentacle.canAttack(crawler), "and the other way round");
        helper.assertTrue(crawler.isAlliedTo(tentacle), "they are on one side");
        helper.succeed();
    }

    // the original's taintacle lives by the Tainted Land biome, not the block under it
    private static void taintLand(GameTestHelper helper, BlockPos at) {
        var level = helper.getLevel();
        me.moonscenty.thaumicrekindled.aura.BiomePaint.named(level, me.moonscenty.thaumicrekindled.worldgen.ModBiomes.TAINTED_LAND)
                .ifPresent(tainted -> me.moonscenty.thaumicrekindled.aura.BiomePaint.paint(level, helper.absolutePos(at),
                        tainted));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aTaintacleIsRooted(GameTestHelper helper) {
        BlockPos rooted = new BlockPos(3, 2, 3);
        BlockPos stranded = new BlockPos(9, 2, 9);
        floor(helper, ModBlocks.TAINT_SOIL.get(), rooted);
        floor(helper, Blocks.STONE, stranded);
        taintLand(helper, rooted);
        Taintacle onTaint = helper.spawnWithNoFreeWill(ModEntities.TAINTACLE.get(), rooted);
        Taintacle offTaint = helper.spawnWithNoFreeWill(ModEntities.TAINTACLE.get(), stranded);
        Vec3 was = onTaint.position();
        // either may roll as a champion with reduced health, so compare against starting health
        float onAtFirst = onTaint.getHealth();
        float offAtFirst = offTaint.getHealth();
        onTaint.setDeltaMovement(1.0, 0.0, 1.0);
        helper.runAfterDelay(45, () -> {
            helper.assertTrue(Math.abs(onTaint.getX() - was.x) < 0.01 && Math.abs(onTaint.getZ() - was.z) < 0.01,
                    "it does not move");
            helper.assertTrue(onTaint.getHealth() >= onAtFirst, "on the taint it does not wither");
            helper.assertTrue(offTaint.getHealth() < offAtFirst, "off it, it withers");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aTaintacleSendsATendril(GameTestHelper helper) {
        BlockPos rooted = new BlockPos(2, 2, 2);
        BlockPos prey = new BlockPos(10, 2, 2);
        floor(helper, ModBlocks.TAINT_SOIL.get(), rooted, prey);
        taintLand(helper, rooted);
        taintLand(helper, prey);
        Taintacle tentacle = helper.spawn(ModEntities.TAINTACLE.get(), rooted);
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, prey);
        tentacle.setTarget(pig);
        helper.succeedWhen(() -> helper.assertFalse(helper.getLevel().getEntitiesOfClass(TaintacleTiny.class,
                helper.getBounds()).isEmpty(), "a tendril came up under the pig"));
    }

    @GameTest(template = TEMPLATE)
    public static void aSwarmWeakens(GameTestHelper helper) {
        BlockPos at = new BlockPos(5, 2, 5);
        floor(helper, Blocks.STONE, at);
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, at);
        TaintSwarm swarm = helper.spawnWithNoFreeWill(ModEntities.TAINT_SWARM.get(), at);
        pig.setDeltaMovement(Vec3.ZERO);
        swarm.bite(pig, swarm.distanceTo(pig));
        helper.assertTrue(pig.hasEffect(MobEffects.WEAKNESS), "the pig is weakened");
        helper.assertTrue(pig.getHealth() < pig.getMaxHealth(), "and bitten");
        helper.assertTrue(pig.getDeltaMovement().horizontalDistanceSqr() < 1.0E-6, "but not knocked back");
        helper.succeed();
    }
}
