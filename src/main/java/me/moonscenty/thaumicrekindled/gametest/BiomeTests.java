package me.moonscenty.thaumicrekindled.gametest;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aura.BiomePaint;
import me.moonscenty.thaumicrekindled.block.taint.TaintSpread;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import me.moonscenty.thaumicrekindled.worldgen.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.FeatureSorter;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class BiomeTests {
    private static final String TEMPLATE = "empty_32x40x32";
    private static final BlockPos HERE = new BlockPos(8, 4, 8);

    private static Holder<Biome> biome(GameTestHelper helper, ResourceKey<Biome> key) {
        return BiomePaint.named(helper.getLevel(), key).orElseThrow();
    }

    private static boolean in(GameTestHelper helper, ResourceKey<Biome> key, TagKey<Biome> tag) {
        return biome(helper, key).is(tag);
    }

    private static boolean landIs(GameTestHelper helper, BlockPos at, ResourceKey<Biome> key) {
        return BiomePaint.at(helper.getLevel(), helper.absolutePos(at)).is(key);
    }

    private static void putBack(GameTestHelper helper, BlockPos at) {
        ServerLevel level = helper.getLevel();
        BlockPos where = helper.absolutePos(at);
        BiomePaint.paint(level, where, BiomePaint.generated(level, where), false);
    }

    @GameTest(template = TEMPLATE)
    public static void theLandsAreThereAndSorted(GameTestHelper helper) {
        for (ResourceKey<Biome> land : java.util.List.of(ModBiomes.MAGICAL_FOREST, ModBiomes.EERIE,
                ModBiomes.TAINTED_LAND)) {
            helper.assertTrue(helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).containsKey(land),
                    land.location() + " should be a biome");
            helper.assertTrue(in(helper, land, Tags.Biomes.IS_MAGICAL), land.location() + " should be magical");
        }
        helper.assertTrue(in(helper, ModBiomes.MAGICAL_FOREST, Tags.Biomes.IS_FOREST), "the forest is a forest");
        helper.assertTrue(in(helper, ModBiomes.EERIE, Tags.Biomes.IS_SPOOKY), "the eerie land is spooky");
        helper.assertTrue(in(helper, ModBiomes.TAINTED_LAND, Tags.Biomes.IS_WASTELAND), "the tainted land is waste");
        // original: the eldritch lands are magical, spooky and of the End, so their aura is (100+80+80)/3
        helper.assertTrue(in(helper, ModBiomes.ELDRITCH, Tags.Biomes.IS_MAGICAL), "the eldritch lands are magical");
        helper.assertTrue(in(helper, ModBiomes.ELDRITCH, Tags.Biomes.IS_SPOOKY), "and spooky");
        helper.assertTrue(in(helper, ModBiomes.ELDRITCH, net.minecraft.tags.BiomeTags.IS_END), "and of the End");
        helper.assertValueEqual(me.moonscenty.thaumicrekindled.aura.BiomeLeanings.aura(biome(helper, ModBiomes.ELDRITCH)), 86,
                "the eldritch aura");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void overworldFeaturesKeepOneOrder(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).holders()
                .filter(biome -> biome.is(BiomeTags.IS_OVERWORLD)).map(Holder::value).toList();
        try {
            FeatureSorter.buildFeaturesPerStep(biomes, biome -> biome.getGenerationSettings().features(), true);
        } catch (IllegalStateException cycle) {
            helper.fail(cycle.getMessage());
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void darkNodesMakeTheLandEerie(GameTestHelper helper) {
        Holder<Biome> into = BiomePaint.oneOf(helper.getLevel(), ModTags.Biomes.NODE_DARKENS_INTO,
                RandomSource.create(1L)).orElseThrow();
        helper.assertTrue(into.is(ModBiomes.EERIE), "a dark node should make eerie land, not " + into);
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void paintedLandCanBeGivenBack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos at = helper.absolutePos(HERE);
        Holder<Biome> made = BiomePaint.generated(level, at);

        helper.assertTrue(BiomePaint.paint(level, at, biome(helper, ModBiomes.TAINTED_LAND), false),
                "the land should have been painted");
        helper.assertTrue(landIs(helper, HERE, ModBiomes.TAINTED_LAND), "the land should now be tainted");
        helper.assertFalse(BiomePaint.restore(level, at, ModBiomes.EERIE, false),
                "tainted land is not eerie land, so asking to undo eerie land should leave it be");
        helper.assertTrue(BiomePaint.restore(level, at, ModBiomes.TAINTED_LAND, false),
                "the tainted land should have been given back");
        helper.assertTrue(BiomePaint.at(level, at).value() == made.value(), "the land should be what it was made as");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void rootedTaintSpreadsTheLandBeside(GameTestHelper helper) {
        helper.setBlock(HERE, ModBlocks.TAINT_SOIL.get());
        helper.setBlock(HERE.below(), ModBlocks.TAINT_SOIL.get());
        helper.setBlock(HERE.east(), ModBlocks.TAINT_SOIL.get());
        BiomePaint.paint(helper.getLevel(), helper.absolutePos(HERE), biome(helper, ModBiomes.TAINTED_LAND), false);

        RandomSource random = RandomSource.create(2L);
        boolean spread = false;
        for (int i = 0; i < 20000 && !spread; i++) {
            TaintSpread.spreadLand(helper.getLevel(), helper.absolutePos(HERE), random);
            spread = besideIsTainted(helper);
        }
        for (int dx = -4; dx <= 4; dx += 4) {
            for (int dz = -4; dz <= 4; dz += 4) {
                putBack(helper, HERE.offset(dx, 0, dz));
            }
        }
        helper.assertTrue(spread, "the land beside a rooted patch should turn in time");
        helper.succeed();
    }

    private static boolean besideIsTainted(GameTestHelper helper) {
        for (int dx = -4; dx <= 4; dx += 4) {
            for (int dz = -4; dz <= 4; dz += 4) {
                if ((dx != 0 || dz != 0) && landIs(helper, HERE.offset(dx, 0, dz), ModBiomes.TAINTED_LAND)) {
                    return true;
                }
            }
        }
        return false;
    }

    @GameTest(template = TEMPLATE)
    public static void taintOutsideTaintedLandDies(GameTestHelper helper) {
        helper.setBlock(HERE, ModBlocks.TAINT_SOIL.get());
        RandomSource random = RandomSource.create(5L);
        for (int i = 0; i < 200 && helper.getBlockState(HERE).is(ModBlocks.TAINT_SOIL.get()); i++) {
            helper.getBlockState(HERE).randomTick(helper.getLevel(), helper.absolutePos(HERE), random);
        }
        helper.assertBlockPresent(net.minecraft.world.level.block.Blocks.DIRT, HERE);
        helper.assertFalse(landIs(helper, HERE, ModBiomes.TAINTED_LAND), "and the land stays as it was");
        helper.succeed();
    }

    private static Holder<Biome> any(GameTestHelper helper, ResourceKey<Biome> key) {
        return helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(key);
    }

    @GameTest(template = TEMPLATE)
    public static void theWildGrowsWhereTheOriginalPutsIt(GameTestHelper helper) {
        Holder<Biome> forest = any(helper, ModBiomes.MAGICAL_FOREST);
        helper.assertTrue(forest.is(ModTags.Biomes.HAS_GREATWOOD), "greatwood grows in the magical forest too");
        helper.assertFalse(forest.is(ModTags.Biomes.HAS_ANGRY_ZOMBIES), "angry zombies keep to the plain lands");
        helper.assertFalse(forest.is(ModTags.Biomes.HAS_SILVERWOOD), "the forest grows its own silverwood");
        helper.assertTrue(any(helper, net.minecraft.world.level.biome.Biomes.FOREST).is(ModTags.Biomes.HAS_SILVERWOOD),
                "silverwood stands in plain forest");
        helper.assertTrue(any(helper, net.minecraft.world.level.biome.Biomes.TAIGA).is(ModTags.Biomes.HAS_LITTLE_GREATWOOD),
                "a little greatwood in the taiga");
        helper.assertFalse(any(helper, ModBiomes.TAINTED_LAND).is(ModTags.Biomes.HAS_PECHS), "no pechs in tainted land");
        helper.assertFalse(any(helper, ModBiomes.TAINTED_LAND).is(ModTags.Biomes.HAS_SILVERWOOD),
                "no silverwood in tainted land");
        helper.assertTrue(any(helper, ModBiomes.EERIE).is(ModTags.Biomes.HAS_PECHS), "but in the eerie land");
        Holder<Biome> nether = any(helper, net.minecraft.world.level.biome.Biomes.NETHER_WASTES);
        helper.assertTrue(nether.is(ModTags.Biomes.HAS_NODES), "nodes form in the nether");
        helper.assertFalse(nether.is(ModTags.Biomes.HAS_ORES), "ores and crystals do not");
        // original: the End gets nothing at all
        var end = any(helper, net.minecraft.world.level.biome.Biomes.THE_END);
        helper.assertFalse(end.is(ModTags.Biomes.HAS_ORES), "nor in the end");
        helper.assertFalse(end.is(ModTags.Biomes.HAS_NODES), "where no nodes form either");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void theLandsSpawnWhatTheOriginalsDid(GameTestHelper helper) {
        var forest = any(helper, ModBiomes.MAGICAL_FOREST).value().getMobSettings()
                .getMobs(net.minecraft.world.entity.MobCategory.MONSTER).unwrap();
        int pechWeight = 0;
        int most = 0;
        for (var data : forest) {
            if (data.type == me.moonscenty.thaumicrekindled.registry.ModEntities.PECH.get()) {
                pechWeight += data.getWeight().asInt();
                most = Math.max(most, data.maxCount);
            }
        }
        helper.assertValueEqual(pechWeight, 20, "pech weight in the magical forest");
        helper.assertValueEqual(most, 2, "the forest's own pechs come up to two");

        var eerie = any(helper, ModBiomes.EERIE).value().getMobSettings()
                .getMobs(net.minecraft.world.entity.MobCategory.CREATURE).unwrap();
        helper.assertTrue(eerie.isEmpty(), "the eerie land has no animals, had " + eerie);

        Biome tainted = any(helper, ModBiomes.TAINTED_LAND).value();
        helper.assertTrue(tainted.getMobSettings().getMobs(net.minecraft.world.entity.MobCategory.AMBIENT).unwrap().stream()
                .anyMatch(data -> data.type == net.minecraft.world.entity.EntityType.BAT), "bats still haunt tainted caves");
        helper.assertValueEqual(tainted.getBaseTemperature(), 0.5F, "tainted land temperature");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void fireBatsComeOutOnHalloween(GameTestHelper helper) {
        helper.assertTrue(me.moonscenty.thaumicrekindled.worldgen.HalloweenSpawnsModifier.isHalloween(java.time.LocalDate.of(2026, 10, 31)),
                "31 October is halloween");
        helper.assertFalse(me.moonscenty.thaumicrekindled.worldgen.HalloweenSpawnsModifier.isHalloween(java.time.LocalDate.of(2026, 10, 30)),
                "30 October is not");
        helper.assertFalse(me.moonscenty.thaumicrekindled.worldgen.HalloweenSpawnsModifier.isHalloween(java.time.LocalDate.of(2026, 11, 1)),
                "nor 1 November");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void squidSwimInTheMagicalLands(GameTestHelper helper) {
        for (ResourceKey<Biome> land : java.util.List.of(ModBiomes.MAGICAL_FOREST, ModBiomes.EERIE)) {
            helper.assertTrue(any(helper, land).value().getMobSettings()
                    .getMobs(net.minecraft.world.entity.MobCategory.WATER_CREATURE).unwrap().stream()
                    .anyMatch(data -> data.type == net.minecraft.world.entity.EntityType.SQUID), "squid in " + land.location());
        }
        helper.assertTrue(any(helper, ModBiomes.TAINTED_LAND).value().getMobSettings()
                .getMobs(net.minecraft.world.entity.MobCategory.WATER_CREATURE).isEmpty(), "but not in tainted land");
        helper.succeed();
    }
}
