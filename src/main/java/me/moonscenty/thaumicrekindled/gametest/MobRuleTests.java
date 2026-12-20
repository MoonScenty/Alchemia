package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.ChampionModifier;
import me.moonscenty.thaumicrekindled.entity.Champions;
import me.moonscenty.thaumicrekindled.entity.EldritchGuardian;
import me.moonscenty.thaumicrekindled.entity.Pech;
import me.moonscenty.thaumicrekindled.entity.Wisp;
import me.moonscenty.thaumicrekindled.entity.cult.GolemOrb;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class MobRuleTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos AT = new BlockPos(8, 2, 8);

    private static boolean thornsLand(GameTestHelper helper, float shield) {
        var crab = helper.spawnWithNoFreeWill(ModEntities.ELDRITCH_GUARDIAN.get(), AT);
        Zombie biter = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, AT.east(2));
        Champions.make(crab, ChampionModifier.SPINED);
        crab.getAttribute(Attributes.MAX_ABSORPTION).setBaseValue(20.0);
        crab.setAbsorptionAmount(shield);
        float whole = biter.getHealth();
        crab.hurt(crab.damageSources().mobAttack(biter), 1.0F);
        boolean landed = biter.getHealth() < whole;
        crab.discard();
        biter.discard();
        return landed;
    }

    @GameTest(template = TEMPLATE)
    public static void aShieldedEldritchMobKeepsItsSpinesIn(GameTestHelper helper) {
        helper.assertFalse(thornsLand(helper, 10.0F), "while the shield holds, nothing else happens");
        helper.assertTrue(thornsLand(helper, 0.0F), "with it down, the spines bite");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aBurningGuardianSetsAlight(GameTestHelper helper) {
        EldritchGuardian guardian = helper.spawnWithNoFreeWill(ModEntities.ELDRITCH_GUARDIAN.get(), AT);
        LivingEntity pig = helper.spawnWithNoFreeWill(EntityType.PIG, AT.east());
        guardian.igniteForSeconds(100.0F);
        for (int i = 0; i < 60 && !pig.isOnFire(); i++) {
            pig.invulnerableTime = 0;
            pig.setHealth(pig.getMaxHealth());
            guardian.doHurtTarget(pig);
        }
        helper.assertTrue(pig.isOnFire(), "its blows should set the pig alight");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aWispDoesNotDrown(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(AT.offset(-2, 0, -2), AT.offset(2, 3, 2))) {
            helper.setBlock(pos, Blocks.WATER);
        }
        Wisp wisp = helper.spawnWithNoFreeWill(ModEntities.WISP.get(), AT.above());
        int full = wisp.getMaxAirSupply();
        helper.runAfterDelay(40, () -> {
            helper.assertValueEqual(wisp.getAirSupply(), full, "its air should not run down");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE)
    public static void pechAndTaintedBeastsKeepOutOfWater(GameTestHelper helper) {
        Pech pech = helper.spawnWithNoFreeWill(ModEntities.PECH.get(), AT);
        LivingEntity cow = helper.spawnWithNoFreeWill(ModEntities.TAINTED_COW.get(), AT.east(2));
        LivingEntity chicken = helper.spawnWithNoFreeWill(ModEntities.TAINTED_CHICKEN.get(), AT.west(2));
        helper.assertTrue(pech.getPathfindingMalus(PathType.WATER) < 0.0F, "the pech keeps out");
        helper.assertTrue(((net.minecraft.world.entity.Mob) cow).getPathfindingMalus(PathType.WATER) < 0.0F, "the cow keeps out");
        helper.assertTrue(((net.minecraft.world.entity.Mob) chicken).getPathfindingMalus(PathType.WATER) >= 0.0F,
                "the chicken does not mind");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aGolemOrbCannotBeStruck(GameTestHelper helper) {
        Zombie thrower = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, AT);
        GolemOrb orb = new GolemOrb(helper.getLevel(), thrower, null, true);
        helper.assertFalse(orb.isPickable(), "a swing should pass through it");
        helper.succeed();
    }
}
