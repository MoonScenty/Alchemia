package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.entity.golem.GolemDart;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.golem.GolemType;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class GolemFightTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static Golem golem(GameTestHelper helper, int core, String decoration, List<Integer> upgrades) {
        for (int x = 0; x < 20; x++) {
            for (int z = 0; z < 20; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        Golem golem = ModEntities.GOLEM.get().create(helper.getLevel());
        Vec3 at = helper.absoluteVec(new Vec3(4.5, 2.0, 4.5));
        golem.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        golem.setHome(BlockPos.containing(at));
        golem.build(GolemType.IRON, true, core, upgrades, decoration, Direction.UP);
        helper.getLevel().addFreshEntity(golem);
        return golem;
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void aGuardGoesForAHostile(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.GUARD, "", List.of());
        Spider spider = helper.spawn(EntityType.SPIDER, new BlockPos(9, 2, 9));
        helper.succeedWhen(() -> helper.assertTrue(golem.getTarget() == spider, "the spider is its target"));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aGuardLeavesAnimalsAloneWithoutOrder(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.GUARD, "", List.of());
        Cow cow = helper.spawn(EntityType.COW, new BlockPos(8, 2, 8));
        helper.assertFalse(golem.isValidTarget(cow), "no order upgrade, no animals");
        golem.flipToggle(Golem.NO_ANIMALS);
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(golem.getTarget() == null, "it does not go for the cow");
            helper.succeed();
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void aButcherWaitsForAHerdOfThree(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.BUTCHER, "", List.of());
        helper.spawn(EntityType.COW, new BlockPos(8, 2, 8));
        helper.spawn(EntityType.COW, new BlockPos(9, 2, 8));
        Cow calf = helper.spawn(EntityType.COW, new BlockPos(8, 2, 9));
        calf.setBaby(true);
        helper.assertFalse(golem.isValidTarget(calf), "calves are spared");
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(golem.getTarget() == null, "two grown cows are not a herd");
            helper.spawn(EntityType.COW, new BlockPos(9, 2, 9));
            helper.succeedWhen(() -> helper.assertTrue(golem.getTarget() instanceof Cow target && !target.isBaby(),
                    "with a third it picks a grown cow"));
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 200)
    public static void theDartLauncherShootsFromAfar(GameTestHelper helper) {
        golem(helper, GolemParts.GUARD, String.valueOf(GolemParts.DART_LAUNCHER), List.of());
        helper.spawn(EntityType.SPIDER, new BlockPos(12, 2, 12));
        helper.succeedWhen(() -> helper.assertFalse(helper.getLevel().getEntitiesOfClass(GolemDart.class,
                new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(30.0)).isEmpty(), "a dart is in the air"));
    }
}
