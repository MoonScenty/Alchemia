package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.BannerBlockEntity;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchAltarBlockEntity;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchObeliskBlockEntity;
import me.moonscenty.thaumicrekindled.entity.Champions;
import me.moonscenty.thaumicrekindled.entity.EldritchCrab;
import me.moonscenty.thaumicrekindled.item.PhialItem;
import me.moonscenty.thaumicrekindled.player.ModAttachments;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.player.WarpHandler;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class EldritchRingTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void aRingIsRaisedOnOpenGround(GameTestHelper helper) {
        for (int x = 4; x <= 20; x++) {
            for (int z = 4; z <= 20; z++) {
                helper.setBlock(new BlockPos(x, 5, z), Blocks.STONE);
            }
        }
        BlockPos above = helper.absolutePos(new BlockPos(12, 6, 12));
        boolean raised = ModFeatures.ELDRITCH_RING.get().place(new FeaturePlaceContext<>(java.util.Optional.empty(),
                helper.getLevel(), helper.getLevel().getChunkSource().getGenerator(), helper.getLevel().random,
                above, NoneFeatureConfiguration.INSTANCE));
        helper.assertTrue(raised, "the ring was raised");
        helper.assertBlockPresent(ModBlocks.ELDRITCH_ALTAR.get(), new BlockPos(12, 6, 12));
        // original: a sinister node over the altar until the altar is opened
        helper.assertTrue(helper.getBlockEntity(new BlockPos(12, 7, 12))
                instanceof me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity node
                && node.type() == me.moonscenty.thaumicrekindled.aura.node.NodeType.DARK, "a sinister node over the altar");
        helper.assertBlockPresent(ModBlocks.ELDRITCH_OBELISK.get(), new BlockPos(12, 8, 12));
        helper.assertBlockPresent(ModBlocks.ELDRITCH_CAP.get(), new BlockPos(15, 6, 13));
        // original: a tile under the altar on a slab of tile and obsidian, its corners left as they were
        helper.assertBlockPresent(ModBlocks.OBSIDIAN_TILE.get(), new BlockPos(12, 5, 12));
        for (BlockPos floor : new BlockPos[] {new BlockPos(9, 5, 12), new BlockPos(12, 1, 14), new BlockPos(14, 3, 15)}) {
            net.minecraft.world.level.block.state.BlockState there = helper.getBlockState(floor);
            helper.assertTrue(there.is(ModBlocks.OBSIDIAN_TILE.get()) || there.is(Blocks.OBSIDIAN), "a slab of tile");
        }
        helper.assertBlockPresent(Blocks.STONE, new BlockPos(9, 5, 9));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theAltarTakesFourEyes(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        helper.setBlock(at, ModBlocks.ELDRITCH_ALTAR.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ELDRITCH_EYE.get(), 6));
        BlockPos absolute = helper.absolutePos(at);
        for (int i = 0; i < 6; i++) {
            helper.getLevel().getBlockState(absolute).useItemOn(player.getMainHandItem(), helper.getLevel(), player,
                    InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(absolute),
                            net.minecraft.core.Direction.UP, absolute, false));
        }
        EldritchAltarBlockEntity altar = (EldritchAltarBlockEntity) helper.getLevel().getBlockEntity(absolute);
        helper.assertValueEqual(altar.eyes(), 4, "four eyes went in");
        helper.assertValueEqual(player.getMainHandItem().getCount(), 2, "and the other two stayed in hand");
        helper.assertTrue(altar.isSpawner(), "and it has woken to call up guardians");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void anObeliskKeepsTheOuterLandsStrong(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        helper.setBlock(at, ModBlocks.ELDRITCH_OBELISK.get());
        var guardian = new me.moonscenty.thaumicrekindled.entity.EldritchGuardian(helper.getLevel());
        guardian.setData(ModAttachments.CHAMPION, Champions.ORDINARY);
        guardian.moveTo(helper.absoluteVec(new BlockPos(6, 2, 4).getBottomCenter()));
        guardian.setNoAi(true);
        helper.getLevel().addFreshEntity(guardian);
        EldritchCrab crab = new EldritchCrab(helper.getLevel());
        crab.setData(ModAttachments.CHAMPION, Champions.ORDINARY);
        crab.moveTo(helper.absoluteVec(new BlockPos(4, 2, 6).getBottomCenter()));
        crab.setNoAi(true);
        helper.getLevel().addFreshEntity(crab);
        BlockPos absolute = helper.absolutePos(at);
        EldritchObeliskBlockEntity.tick(helper.getLevel(), absolute, helper.getLevel().getBlockState(absolute),
                (EldritchObeliskBlockEntity) helper.getLevel().getBlockEntity(absolute));
        helper.assertTrue(guardian.hasEffect(MobEffects.DAMAGE_BOOST), "the guardian is strong");
        helper.assertFalse(crab.hasEffect(MobEffects.DAMAGE_BOOST), "the crab is not of the eldritch side");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPhialPaintsABanner(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        helper.setBlock(at, ModBlocks.BANNER.get());
        BlockPos absolute = helper.absolutePos(at);
        BannerBlockEntity banner = (BannerBlockEntity) helper.getLevel().getBlockEntity(absolute);
        banner.setColour(DyeColor.RED);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND,
                PhialItem.filled(ModItems.PHIAL.get().getDefaultInstance(), ModAspects.FIRE));
        helper.getLevel().getBlockState(absolute).useItemOn(player.getMainHandItem(), helper.getLevel(), player,
                InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(absolute),
                        net.minecraft.core.Direction.NORTH, absolute, false));
        helper.assertTrue(banner.aspect() != null && banner.aspect().value() == ModAspects.FIRE.value(),
                "fire is painted on it");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void settledWarpTeaches(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        WarpHandler.epiphany(player, 30);
        helper.assertTrue(PlayerKnowledge.of(player).hasResearch(ThaumicRekindled.id("eldritch_minor")), "the minor lore");
        helper.assertFalse(PlayerKnowledge.of(player).hasResearch(ThaumicRekindled.id("eldritch_major")), "not the major");
        WarpHandler.epiphany(player, 51);
        helper.assertTrue(PlayerKnowledge.of(player).hasResearch(ThaumicRekindled.id("eldritch_major")), "and then the major");
        helper.succeed();
    }
}
