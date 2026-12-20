package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.golem.GolemType;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class GolemFluidTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HOME = new BlockPos(3, 2, 6);
    private static final BlockPos HOME_CONTAINER = HOME.west();

    private static Golem golem(GameTestHelper helper, int core) {
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        Golem golem = ModEntities.GOLEM.get().create(helper.getLevel());
        Vec3 at = helper.absoluteVec(Vec3.atBottomCenterOf(HOME));
        golem.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
        golem.setHome(helper.absolutePos(HOME));
        golem.build(GolemType.IRON, false, core, List.of(), "", Direction.EAST);
        helper.getLevel().addFreshEntity(golem);
        return golem;
    }

    private static void mark(GameTestHelper helper, Golem golem, BlockPos pos, Direction side) {
        golem.setMarkers(List.of(new GolemMarker(helper.absolutePos(pos), helper.getLevel().dimension(), side,
                GolemMarker.ANY)));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 800)
    public static void aLiquidGolemFillsTheHomeCauldron(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.LIQUID);
        helper.setBlock(HOME_CONTAINER, Blocks.CAULDRON);
        BlockPos pool = new BlockPos(9, 1, 6);
        helper.setBlock(pool, Blocks.WATER);
        mark(helper, golem, pool, Direction.UP);
        helper.succeedWhen(() -> {
            helper.assertBlockState(HOME_CONTAINER,
                    state -> state.is(Blocks.WATER_CAULDRON) && state.getValue(LayeredCauldronBlock.LEVEL) == 3,
                    () -> "the cauldron is full of water");
            helper.assertBlockNotPresent(Blocks.WATER, pool);
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 800)
    public static void anEssentiaGolemMovesEssentiaToAMarkedJar(GameTestHelper helper) {
        Golem golem = golem(helper, GolemParts.ESSENTIA);
        helper.setBlock(HOME_CONTAINER, ModBlocks.JAR.get());
        JarBlockEntity home = (JarBlockEntity) helper.getBlockEntity(HOME_CONTAINER);
        for (int point = 0; point < 10; point++) {
            home.accept(ModAspects.FIRE);
        }
        BlockPos far = new BlockPos(10, 2, 6);
        helper.setBlock(far, ModBlocks.JAR.get());
        mark(helper, golem, far, Direction.UP);
        JarBlockEntity target = (JarBlockEntity) helper.getBlockEntity(far);
        helper.succeedWhen(() -> {
            helper.assertValueEqual(target.amount(), 10, "the marked jar holds all ten");
            helper.assertValueEqual(home.amount(), 0, "the home jar is empty");
            helper.assertTrue(golem.essentia == null && golem.essentiaAmount == 0, "the golem holds nothing");
        });
    }

    @GameTest(template = TEMPLATE)
    public static void whatAGolemCarriesOutlastsASave(GameTestHelper helper) {
        Golem liquid = golem(helper, GolemParts.LIQUID);
        liquid.fluidCarried = new FluidStack(Fluids.LAVA, 2000);
        CompoundTag saved = liquid.saveWithoutId(new CompoundTag());
        Golem loaded = ModEntities.GOLEM.get().create(helper.getLevel());
        loaded.load(saved);
        helper.assertTrue(loaded.fluidCarried.is(Fluids.LAVA) && loaded.fluidCarried.getAmount() == 2000,
                "the lava is still carried");
        Golem alchemist = golem(helper, GolemParts.ESSENTIA);
        alchemist.essentia = ModAspects.FIRE;
        alchemist.essentiaAmount = 7;
        Golem again = ModEntities.GOLEM.get().create(helper.getLevel());
        again.load(alchemist.saveWithoutId(new CompoundTag()));
        helper.assertTrue(again.essentia != null && again.essentia.value() == ModAspects.FIRE.value()
                && again.essentiaAmount == 7, "the fire essentia is still carried");
        helper.succeed();
    }
}
