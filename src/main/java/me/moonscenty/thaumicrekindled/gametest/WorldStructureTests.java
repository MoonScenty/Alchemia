package me.moonscenty.thaumicrekindled.gametest;

import java.util.List;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aura.node.AuraNodeBlockEntity;
import me.moonscenty.thaumicrekindled.aura.node.NodeType;
import me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlock;
import me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlockEntity;
import me.moonscenty.thaumicrekindled.block.totem.ObsidianTotemBlock;
import me.moonscenty.thaumicrekindled.entity.PechTrades;
import me.moonscenty.thaumicrekindled.item.ManaBeanItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModFeatures;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.village.ModProfessions;
import me.moonscenty.thaumicrekindled.worldgen.HilltopStonesFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class WorldStructureTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void totemsShowTheirFacesByWhatStandsAround(GameTestHelper helper) {
        BlockPos base = new BlockPos(4, 2, 4);
        for (int up = 0; up < 3; up++) {
            helper.setBlock(base.above(up), ModBlocks.OBSIDIAN_TOTEM.get());
        }
        helper.assertValueEqual(form(helper, base), ObsidianTotemBlock.SHADED, "the foot is shaded");
        helper.assertValueEqual(form(helper, base.above()), ObsidianTotemBlock.SHADED, "the middle is shaded");
        helper.assertTrue(form(helper, base.above(2)) >= ObsidianTotemBlock.CARVED, "the top is carved");
        helper.setBlock(base.above(2), Blocks.AIR);
        helper.assertTrue(form(helper, base.above()) >= ObsidianTotemBlock.CARVED, "the new top is carved");
        helper.setBlock(new BlockPos(8, 2, 4), ModBlocks.OBSIDIAN_TOTEM.get());
        helper.assertValueEqual(form(helper, new BlockPos(8, 2, 4)), ObsidianTotemBlock.BASE, "alone it is plain");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void obsidianWorkIsHardAndTheChargedTotemLeavesATile(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        helper.setBlock(at, ModBlocks.CHARGED_OBSIDIAN_TOTEM.get());
        ServerLevel level = helper.getLevel();
        BlockPos absolute = helper.absolutePos(at);
        BlockState state = level.getBlockState(absolute);
        helper.assertValueEqual(state.getDestroySpeed(level, absolute), 30.0F, "hardness 30");
        helper.assertValueEqual(ModBlocks.OBSIDIAN_TILE.get().getExplosionResistance(), 599.4F, "resistance");
        helper.assertTrue(level.getBlockEntity(absolute) instanceof AuraNodeBlockEntity, "a node inside");
        List<ItemStack> drops = Block.getDrops(state, level, absolute, level.getBlockEntity(absolute), null,
                new ItemStack(Items.DIAMOND_PICKAXE));
        helper.assertTrue(drops.size() == 1 && drops.getFirst().is(ModBlocks.OBSIDIAN_TILE.get().asItem()),
                "the charged totem leaves a tile");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aTotemPostHoldsADarkNode(GameTestHelper helper) {
        helper.setBlock(new BlockPos(12, 1, 12), Blocks.GRASS_BLOCK);
        ServerLevel level = helper.getLevel();
        boolean raised = ModFeatures.OBSIDIAN_TOTEM.get().place(new FeaturePlaceContext<>(java.util.Optional.empty(),
                level, level.getChunkSource().getGenerator(), level.random, helper.absolutePos(new BlockPos(12, 2, 12)),
                NoneFeatureConfiguration.INSTANCE));
        helper.assertTrue(raised, "the post was raised");
        helper.assertBlockPresent(ModBlocks.OBSIDIAN_TILE.get(), new BlockPos(12, 1, 12));
        helper.assertBlockPresent(ModBlocks.OBSIDIAN_TOTEM.get(), new BlockPos(12, 2, 12));
        boolean noded = false;
        for (int y = 3; y <= 6; y++) {
            if (level.getBlockEntity(helper.absolutePos(new BlockPos(12, y, 12))) instanceof AuraNodeBlockEntity node) {
                helper.assertBlockPresent(ModBlocks.CHARGED_OBSIDIAN_TOTEM.get(), new BlockPos(12, y, 12));
                helper.assertValueEqual(node.type(), NodeType.DARK, "the node is dark");
                noded = true;
            }
        }
        helper.assertTrue(noded, "a charged totem in the post");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void hilltopStonesKeepAChestOverAWispSpawner(GameTestHelper helper) {
        for (int x = 7; x <= 17; x++) {
            for (int z = 7; z <= 17; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        boolean raised = HilltopStonesFeature.raise(helper.getLevel(), helper.absolutePos(new BlockPos(12, 2, 12)),
                helper.getLevel().random);
        helper.assertTrue(raised, "the stones were raised");
        helper.assertBlockPresent(Blocks.SPAWNER, new BlockPos(12, 2, 12));
        helper.assertTrue(helper.getBlockEntity(new BlockPos(12, 2, 12)) instanceof SpawnerBlockEntity spawner
                && spawner.getSpawner().getOrCreateDisplayEntity(helper.getLevel(), helper.absolutePos(
                        new BlockPos(12, 2, 12))) != null
                && spawner.getSpawner().getOrCreateDisplayEntity(helper.getLevel(), helper.absolutePos(
                        new BlockPos(12, 2, 12))).getType() == ModEntities.WISP.get(), "a wisp spawner");
        helper.assertBlockPresent(ModBlocks.OBSIDIAN_TILE.get(), new BlockPos(12, 3, 12));
        helper.assertTrue(helper.getBlockEntity(new BlockPos(12, 4, 12)) instanceof ChestBlockEntity chest
                && !chest.isEmpty(), "a filled chest");
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(9, 2, 9));
        for (int[] post : new int[][] {{9, 11}, {15, 13}, {11, 9}, {13, 15}}) {
            helper.assertBlockPresent(ModBlocks.OBSIDIAN_TOTEM.get(), new BlockPos(post[0], 3, post[1]));
            helper.assertBlockPresent(ModBlocks.OBSIDIAN_TOTEM.get(), new BlockPos(post[0], 4, post[1]));
        }
        BlockState floor = helper.getBlockState(new BlockPos(10, 2, 12));
        helper.assertTrue(floor.is(ModBlocks.OBSIDIAN_TILE.get()) || floor.is(Blocks.OBSIDIAN), "a stone floor");
        helper.assertTrue(helper.getBlockEntity(new BlockPos(12, 7, 12)) instanceof AuraNodeBlockEntity node
                && node.type() == NodeType.DARK, "a dark node above");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void manaPodsDropOutsideMagicalLands(GameTestHelper helper) {
        helper.setBlock(new BlockPos(4, 3, 4), Blocks.OAK_LOG);
        helper.setBlock(new BlockPos(4, 2, 4), ModBlocks.MANA_POD.get());
        BlockPos pod = helper.absolutePos(new BlockPos(4, 2, 4));
        helper.assertFalse(ManaPodBlock.canHang(helper.getLevel(), pod), "the test lands are not magical");
        helper.getLevel().getBlockState(pod).randomTick(helper.getLevel(), pod, helper.getLevel().random);
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(4, 2, 4));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aRipePodGivesBeansOfItsAspect(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(new BlockPos(4, 2, 4), ModBlocks.MANA_POD.get().defaultBlockState()
                .setValue(ManaPodBlock.AGE, ManaPodBlock.RIPE));
        BlockPos pod = helper.absolutePos(new BlockPos(4, 2, 4));
        ((ManaPodBlockEntity) level.getBlockEntity(pod)).setAspect(ModAspects.FIRE);
        List<ItemStack> beans = Block.getDrops(level.getBlockState(pod), level, pod, level.getBlockEntity(pod));
        helper.assertTrue(beans.size() == 1 && beans.getFirst().is(ModItems.MANA_BEAN.get())
                && beans.getFirst().getCount() >= 1 && beans.getFirst().getCount() <= 2
                && ManaBeanItem.inside(beans.getFirst()).map(aspect -> aspect.value() == ModAspects.FIRE.value())
                        .orElse(false), "one or two fire beans");
        helper.setBlock(new BlockPos(6, 2, 4), ModBlocks.MANA_POD.get().defaultBlockState()
                .setValue(ManaPodBlock.AGE, 1));
        BlockPos young = helper.absolutePos(new BlockPos(6, 2, 4));
        helper.assertTrue(Block.getDrops(level.getBlockState(young), level, young, level.getBlockEntity(young))
                .isEmpty(), "a young pod gives nothing");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aPodTakesAfterItsNeighbours(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(new BlockPos(3, 2, 4), ModBlocks.MANA_POD.get());
        helper.setBlock(new BlockPos(5, 2, 4), ModBlocks.MANA_POD.get());
        ((ManaPodBlockEntity) helper.getBlockEntity(new BlockPos(3, 2, 4))).setAspect(ModAspects.AIR);
        ((ManaPodBlockEntity) helper.getBlockEntity(new BlockPos(5, 2, 4))).setAspect(ModAspects.FIRE);
        BlockPos middle = helper.absolutePos(new BlockPos(4, 2, 4));
        boolean light = false;
        for (int i = 0; i < 100; i++) {
            var made = ManaPodBlockEntity.ripened(level, middle, null, 3, level.random).value();
            helper.assertTrue(made == ModAspects.AIR.value() || made == ModAspects.FIRE.value()
                    || made == ModAspects.LIGHT.value(), "air, fire or what they make together");
            light |= made == ModAspects.LIGHT.value();
        }
        helper.assertTrue(light, "air and fire make light");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aBeanFindsAnAspectAndPechsValueIt(GameTestHelper helper) {
        ItemStack bean = new ItemStack(ModItems.MANA_BEAN.get());
        bean.inventoryTick(helper.getLevel(), helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL), 0,
                false);
        helper.assertTrue(ManaBeanItem.inside(bean).isPresent(), "a bean in a pack takes an aspect");
        helper.assertValueEqual(PechTrades.value(bean), 1, "a pech gives one for a bean");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void wizardsAndBankersHaveTheirTrades(GameTestHelper helper) {
        helper.assertValueEqual(VillagerTrades.TRADES.get(ModProfessions.WIZARD.get()).get(1).length, 15,
                "fifteen wizard trades");
        helper.assertValueEqual(VillagerTrades.TRADES.get(ModProfessions.BANKER.get()).get(1).length, 12,
                "twelve banker trades");
        Villager banker = new Villager(EntityType.VILLAGER, helper.getLevel());
        banker.setVillagerData(banker.getVillagerData().setProfession(ModProfessions.BANKER.get()));
        helper.assertTrue(banker.getOffers().stream().allMatch(offer -> offer.getBaseCostA().is(ModItems.COIN.get())),
                "a banker takes coins");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aWizardTowerStandsWithItsWizard(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        StructureTemplate tower = level.getStructureManager().get(ThaumicRekindled.id("village/desert/wizard_tower"))
                .orElse(null);
        helper.assertTrue(tower != null, "the desert tower is there");
        helper.assertValueEqual(tower.getSize(), new net.minecraft.core.Vec3i(8, 12, 6), "its size, room for the wizard");
        BlockPos corner = helper.absolutePos(new BlockPos(4, 1, 4));
        tower.placeInWorld(level, corner, corner, new StructurePlaceSettings(), level.random, Block.UPDATE_CLIENTS);
        helper.assertBlockPresent(Blocks.SANDSTONE, new BlockPos(5, 1, 6));
        helper.assertBlockPresent(Blocks.CHEST, new BlockPos(6, 7, 6));
        helper.assertBlockPresent(Blocks.LADDER, new BlockPos(8, 4, 7));
        List<Villager> wizards = level.getEntitiesOfClass(Villager.class, new AABB(corner).inflate(8),
                villager -> villager.getVillagerData().getProfession() == ModProfessions.WIZARD.get());
        helper.assertValueEqual(wizards.size(), 1, "one wizard");
        helper.assertValueEqual(wizards.getFirst().blockPosition(), corner.offset(7, 1, 1), "standing outside");
        helper.assertTrue(wizards.getFirst().getVillagerData().getType() == net.minecraft.world.entity.npc.VillagerType.DESERT,
                "a desert wizard");
        wizards.forEach(villager -> villager.discard());
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theHousesJoinEveryVillage(GameTestHelper helper) {
        var pools = helper.getLevel().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
        for (String kind : new String[] {"plains", "desert", "savanna", "snowy", "taiga"}) {
            StructureTemplatePool houses = pools.get(ResourceLocation.withDefaultNamespace("village/" + kind
                    + "/houses"));
            String all = houses.getShuffledTemplates(helper.getLevel().random).toString();
            helper.assertTrue(all.contains("thaumicrekindled:village/" + kind + "/wizard_tower")
                    && all.contains("thaumicrekindled:village/" + kind + "/banker_home_tall_2"), kind + " has both houses");
        }
        helper.succeed();
    }

    private static int form(GameTestHelper helper, BlockPos at) {
        return helper.getBlockState(at).getValue(ObsidianTotemBlock.FORM);
    }
}
