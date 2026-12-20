package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.entity.golem.GolemBobber;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.golem.GolemType;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class GolemReapTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HOME = new BlockPos(3, 2, 6);

    private static Golem golem(GameTestHelper helper, int core, List<Integer> upgrades) {
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        Golem golem = ModEntities.GOLEM.get().create(helper.getLevel());
        Vec3 at = helper.absoluteVec(Vec3.atBottomCenterOf(HOME));
        golem.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        golem.setHome(helper.absolutePos(HOME));
        golem.build(GolemType.IRON, true, core, upgrades, "", Direction.EAST);
        helper.getLevel().addFreshEntity(golem);
        return golem;
    }

    private static void wheatField(GameTestHelper helper) {
        for (int x = 5; x <= 7; x++) {
            for (int z = 5; z <= 7; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.FARMLAND);
                helper.setBlock(new BlockPos(x, 2, z),
                        Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE));
            }
        }
    }

    private static int count(GameTestHelper helper, java.util.function.Predicate<BlockState> wanted) {
        int found = 0;
        for (int x = 0; x < 16; x++) {
            for (int y = 2; y < 8; y++) {
                for (int z = 0; z < 16; z++) {
                    if (wanted.test(helper.getBlockState(new BlockPos(x, y, z)))) {
                        found++;
                    }
                }
            }
        }
        return found;
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 2000)
    public static void aHarvestGolemReapsRipeWheat(GameTestHelper helper) {
        golem(helper, GolemParts.HARVEST, List.of());
        wheatField(helper);
        helper.succeedWhen(() -> {
            helper.assertTrue(count(helper, state -> state.is(Blocks.WHEAT)) < 9, "some wheat is cut");
            helper.assertFalse(helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                    new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(20.0),
                    item -> item.getItem().is(Items.WHEAT)).isEmpty(), "the wheat lies on the ground");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 2000)
    public static void anOrderedHarvestGolemSowsAgain(GameTestHelper helper) {
        golem(helper, GolemParts.HARVEST, List.of(GolemParts.ORDER));
        wheatField(helper);
        helper.succeedWhen(() -> helper.assertTrue(
                count(helper, state -> state.is(Blocks.WHEAT) && state.getValue(CropBlock.AGE) == 0) > 0,
                "a seed is sown where wheat was cut"));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 1200)
    public static void aLumberGolemFellsATrunk(GameTestHelper helper) {
        golem(helper, GolemParts.LUMBER, List.of());
        for (int x = 6; x <= 7; x++) {
            for (int z = 6; z <= 7; z++) {
                for (int y = 2; y <= 4; y++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.OAK_LOG);
                }
            }
        }
        helper.succeedWhen(() -> helper.assertTrue(count(helper, state -> state.is(Blocks.OAK_LOG)) <= 9,
                "three logs are down"));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 800)
    public static void aFishingGolemCastsIntoWater(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.FISH, List.of());
        for (int x = 6; x <= 10; x++) {
            for (int z = 4; z <= 8; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.WATER);
            }
        }
        helper.succeedWhen(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(GolemBobber.class,
                new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(20.0)).stream()
                .anyMatch(bobber -> bobber.fisher() == golem && bobber.isInWater()), "a bobber floats on the water"));
    }
}
