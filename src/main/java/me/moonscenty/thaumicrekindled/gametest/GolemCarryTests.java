package me.moonscenty.thaumicrekindled.gametest;

import java.util.ArrayList;
import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.entity.golem.ai.GolemUseGoal;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.golem.GolemType;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class GolemCarryTests {
    private static final String TEMPLATE = "empty_32x40x32";
    // the golem stands on the home block, the chest behind it to the west
    private static final BlockPos HOME = new BlockPos(3, 2, 6);
    private static final BlockPos HOME_CHEST = HOME.west();

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
    }

    private static Golem golem(GameTestHelper helper, int core) {
        floor(helper);
        Golem golem = ModEntities.GOLEM.get().create(helper.getLevel());
        Vec3 at = helper.absoluteVec(Vec3.atBottomCenterOf(HOME));
        golem.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        golem.setHome(helper.absolutePos(HOME));
        golem.build(GolemType.IRON, false, core, List.of(), "", Direction.EAST);
        helper.getLevel().addFreshEntity(golem);
        return golem;
    }

    private static Container chest(GameTestHelper helper, BlockPos pos) {
        helper.setBlock(pos, Blocks.CHEST);
        return (Container) helper.getBlockEntity(pos);
    }

    private static void mark(GameTestHelper helper, Golem golem, BlockPos pos, Direction side, int colour) {
        List<GolemMarker> markers = new ArrayList<>(golem.markers());
        markers.add(new GolemMarker(helper.absolutePos(pos), helper.getLevel().dimension(), side, colour));
        golem.setMarkers(markers);
    }

    private static int count(Container container, net.minecraft.world.item.Item item) {
        return container.countItem(item);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void aFillGolemStocksHomeFromAMarkedChest(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.FILL);
        Container home = chest(helper, HOME_CHEST);
        BlockPos storePos = new BlockPos(9, 2, 6);
        Container store = chest(helper, storePos);
        store.setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        mark(helper, golem, storePos, Direction.UP, GolemMarker.ANY);
        golem.inventory.setItem(0, new ItemStack(Items.COBBLESTONE, 10));
        helper.succeedWhen(() -> {
            helper.assertValueEqual(count(home, Items.COBBLESTONE), 10, "home holds the ten asked for");
            helper.assertValueEqual(count(store, Items.COBBLESTONE), 54, "taken from the store");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void anEmptyGolemClearsHomeIntoAMarkedChest(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.EMPTY);
        Container home = chest(helper, HOME_CHEST);
        home.setItem(0, new ItemStack(Items.OAK_LOG, 20));
        BlockPos storePos = new BlockPos(9, 2, 6);
        Container store = chest(helper, storePos);
        mark(helper, golem, storePos, Direction.UP, GolemMarker.ANY);
        helper.succeedWhen(() -> {
            helper.assertValueEqual(count(store, Items.OAK_LOG), 20, "the logs are moved");
            helper.assertValueEqual(count(home, Items.OAK_LOG), 0, "home is empty");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void aGatherGolemBringsHomeWhatLiesAround(GameTestHelper helper) {
        golem(helper, GolemParts.GATHER);
        Container home = chest(helper, HOME_CHEST);
        Vec3 at = helper.absoluteVec(new Vec3(9.5, 2.0, 9.5));
        ItemEntity lying = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, new ItemStack(Items.WHEAT_SEEDS, 5));
        lying.setDeltaMovement(Vec3.ZERO);
        helper.getLevel().addFreshEntity(lying);
        helper.succeedWhen(() -> helper.assertValueEqual(count(home, Items.WHEAT_SEEDS), 5, "the seeds are home"));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 800)
    public static void aSortingGolemTakesEachThingToItsKind(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.SORTING);
        Container home = chest(helper, HOME_CHEST);
        home.setItem(0, new ItemStack(Items.DIRT, 8));
        home.setItem(1, new ItemStack(Items.SAND, 8));
        BlockPos dirtPos = new BlockPos(9, 2, 4);
        BlockPos sandPos = new BlockPos(9, 2, 8);
        Container dirt = chest(helper, dirtPos);
        Container sand = chest(helper, sandPos);
        dirt.setItem(0, new ItemStack(Items.DIRT));
        sand.setItem(0, new ItemStack(Items.SAND));
        mark(helper, golem, dirtPos, Direction.UP, GolemMarker.ANY);
        mark(helper, golem, sandPos, Direction.UP, GolemMarker.ANY);
        helper.succeedWhen(() -> {
            helper.assertValueEqual(count(dirt, Items.DIRT), 9, "dirt goes with dirt");
            helper.assertValueEqual(count(sand, Items.SAND), 9, "and sand with sand");
            helper.assertValueEqual(count(dirt, Items.SAND) + count(sand, Items.DIRT), 0, "nothing is mixed");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 600)
    public static void aUseGolemPlacesBlocksOnMarkedSpace(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.USE);
        Container home = chest(helper, HOME_CHEST);
        home.setItem(0, new ItemStack(Items.COBBLESTONE, 4));
        golem.flipToggle(GolemUseGoal.USE_ON_EMPTY);
        BlockPos spot = new BlockPos(8, 2, 6);
        mark(helper, golem, spot, Direction.UP, GolemMarker.ANY);
        helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.COBBLESTONE, spot));
    }
}
