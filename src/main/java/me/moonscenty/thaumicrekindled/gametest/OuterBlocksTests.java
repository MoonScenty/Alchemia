package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlock;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlockEntity;
import me.moonscenty.thaumicrekindled.block.eldritch.RunedStoneBlockEntity;
import me.moonscenty.thaumicrekindled.entity.Champions;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class OuterBlocksTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void nothingShowsOnlyWhereItIsOpen(GameTestHelper helper) {
        BlockPos at = new BlockPos(16, 10, 16);
        for (Direction side : Direction.values()) {
            helper.setBlock(at.relative(side), Blocks.STONE);
        }
        helper.setBlock(at, ModBlocks.ELDRITCH_NOTHING.get());
        helper.assertFalse(helper.getBlockState(at).getValue(EldritchNothingBlock.EXPOSED), "hidden");
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(at)) == null, "and nothing to draw");
        helper.setBlock(at.above(), Blocks.AIR);
        helper.assertTrue(helper.getBlockState(at).getValue(EldritchNothingBlock.EXPOSED), "open once a side is");
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(at)) instanceof EldritchNothingBlockEntity,
                "with its face drawn");
        helper.setBlock(at.above(), ModBlocks.ELDRITCH_NOTHING.get());
        helper.assertFalse(helper.getBlockState(at).getValue(EldritchNothingBlock.EXPOSED), "and shut again");
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(at)) == null, "drawing nothing");
        helper.assertValueEqual(helper.getBlockState(at).getDestroySpeed(helper.getLevel(), helper.absolutePos(at)),
                -1.0F, "unbreakable");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void nothingHurtsWhatSinksIntoIt(GameTestHelper helper) {
        BlockPos at = new BlockPos(16, 2, 16);
        helper.setBlock(at, ModBlocks.ELDRITCH_NOTHING.get());
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, at.above());
        zombie.setData(me.moonscenty.thaumicrekindled.player.ModAttachments.CHAMPION, Champions.ORDINARY);
        float before = zombie.getHealth();
        helper.succeedWhen(() -> helper.assertTrue(zombie.getHealth() < before || !zombie.isAlive(),
                "it is torn at"));
    }

    @GameTest(template = TEMPLATE)
    public static void theImpassableIsUnseenButSolid(GameTestHelper helper) {
        BlockPos at = new BlockPos(16, 2, 16);
        helper.setBlock(at, ModBlocks.IMPASSABLE.get());
        var state = helper.getBlockState(at);
        var pos = helper.absolutePos(at);
        helper.assertTrue(state.getCollisionShape(helper.getLevel(), pos).bounds().getSize() >= 1.0,
                "a full block to walk into");
        helper.assertTrue(state.getShape(helper.getLevel(), pos).isEmpty(), "and nothing to point at");
        helper.assertValueEqual(state.getRenderShape(), net.minecraft.world.level.block.RenderShape.INVISIBLE,
                "unseen");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void runedStoneIsATrapThatDropsNothing(GameTestHelper helper) {
        BlockPos at = new BlockPos(16, 2, 16);
        helper.setBlock(at, ModBlocks.RUNED_STONE.get());
        var pos = helper.absolutePos(at);
        var state = helper.getBlockState(at);
        helper.assertTrue(helper.getLevel().getBlockEntity(pos) instanceof RunedStoneBlockEntity, "the trap");
        helper.assertTrue(Block.getDrops(state, helper.getLevel(), pos, helper.getLevel().getBlockEntity(pos))
                .isEmpty(), "drops nothing");
        helper.assertValueEqual(state.getDestroySpeed(helper.getLevel(), pos), 15.0F, "hardness 15");
        helper.assertValueEqual(ModBlocks.RUNED_STONE.get().getExplosionResistance(), 30.0F, "resistance 30");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void silkTouchStillGetsExperienceFromTrappedStone(GameTestHelper helper) {
        var level = helper.getLevel();
        ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
        pick.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        var player = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        for (Block block : new Block[] {ModBlocks.RUNED_STONE.get(), ModBlocks.CRAB_SPAWNER.get()}) {
            BlockPos at = new BlockPos(16, 2, 16);
            helper.setBlock(at, block);
            var pos = helper.absolutePos(at);
            Block.dropResources(helper.getBlockState(at), level, pos, level.getBlockEntity(pos), player, pick);
            int worth = level.getEntitiesOfClass(ExperienceOrb.class, new AABB(pos).inflate(2)).stream()
                    .mapToInt(ExperienceOrb::getValue).sum();
            helper.assertTrue(worth > 0, block + " still pays out under silk touch");
            helper.killAllEntitiesOfClass(ExperienceOrb.class);
            helper.setBlock(at, Blocks.AIR);
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void researchTableAndChargedTotemReadAsTheOriginal(GameTestHelper helper) {
        var table = new me.moonscenty.thaumicrekindled.research.ScanTarget.OfBlock(helper.getLevel(), BlockPos.ZERO,
                ModBlocks.RESEARCH_TABLE.get().defaultBlockState()).aspects();
        helper.assertValueEqual(table.get(me.moonscenty.thaumicrekindled.registry.ModAspects.MIND), 4, "Mind 4");
        helper.assertTrue(table.get(me.moonscenty.thaumicrekindled.registry.ModAspects.TOOL) >= 1, "over the table's Tool");
        helper.assertTrue(ModBlocks.CHARGED_OBSIDIAN_TOTEM.get().asItem() != Items.AIR, "the charged totem has an item");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void liquidDeathDissolves(GameTestHelper helper) {
        BlockPos at = new BlockPos(16, 2, 16);
        helper.setBlock(at, ModBlocks.LIQUID_DEATH.get());
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, at);
        zombie.setData(me.moonscenty.thaumicrekindled.player.ModAttachments.CHAMPION, Champions.ORDINARY);
        float before = zombie.getHealth();
        helper.succeedWhen(() -> helper.assertTrue(zombie.getHealth() < before || !zombie.isAlive(),
                "it is dissolving"));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void liquidDeathThinsOutAsItSpreads(GameTestHelper helper) {
        BlockPos at = new BlockPos(16, 2, 16);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                helper.setBlock(at.offset(x, -1, z), net.minecraft.world.level.block.Blocks.STONE);
            }
        }
        helper.setBlock(at, ModBlocks.LIQUID_DEATH.get());
        helper.runAfterDelay(300, () -> {
            int total = 0;
            int wet = 0;
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    int quanta = me.moonscenty.thaumicrekindled.block.eldritch.LiquidDeathFluid.quanta(
                            helper.getBlockState(at.offset(x, 0, z)));
                    total += quanta;
                    wet += quanta > 0 ? 1 : 0;
                }
            }
            helper.assertValueEqual(total, 4, "a bucket's worth is four quanta, no more and no less");
            helper.assertTrue(wet > 1, "and it has spread out into " + wet + " blocks");
            helper.succeed();
        });
    }
}
