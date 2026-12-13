package me.moonscenty.alchemia.gametest;

import java.util.HashSet;
import java.util.Set;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aura.AuraGeneration;
import me.moonscenty.alchemia.aura.BiomeLeanings;
import me.moonscenty.alchemia.worldgen.MoundFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Alchemia.MODID)
@PrefixGameTestTemplate(false)
public class WorldRuleTests {
    private static final String TEMPLATE = "empty_32x40x32";

    private static Holder<Biome> biome(GameTestHelper helper, net.minecraft.resources.ResourceKey<Biome> key) {
        return helper.getLevel().registryAccess().registryOrThrow(Registries.BIOME).getHolderOrThrow(key);
    }

    @GameTest(template = TEMPLATE)
    public static void aBiomeOfManyKindsAveragesThem(GameTestHelper helper) {
        Holder<Biome> swamp = biome(helper, Biomes.SWAMP);
        int sum = 0;
        int count = 0;
        for (BiomeLeanings.Leaning leaning : BiomeLeanings.ALL) {
            if (swamp.is(leaning.where())) {
                sum += leaning.level();
                count++;
            }
        }
        helper.assertTrue(count > 1, "a swamp should be more than one kind of land, was " + count);
        helper.assertValueEqual(BiomeLeanings.aura(swamp), sum / count, "and its aura their mean");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void eachChunkLeansItsOwnWay(GameTestHelper helper) {
        Holder<Biome> swamp = biome(helper, Biomes.SWAMP);
        Set<Aspect> seen = new HashSet<>();
        RandomSource random = RandomSource.create(1L);
        for (int i = 0; i < 200; i++) {
            Holder<Aspect> leaning = AuraGeneration.leaning(swamp, random);
            if (leaning != null) {
                seen.add(leaning.value());
            }
        }
        helper.assertTrue(seen.size() > 1, "a swamp's chunks should not all lean the same way");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aSecondHelpingFillsTheChest(GameTestHelper helper) {
        BlockPos at = new BlockPos(4, 2, 4);
        helper.setBlock(at, Blocks.CHEST);
        ChestBlockEntity chest = (ChestBlockEntity) helper.getBlockEntity(at);
        MoundFeature.secondHelping(helper.getLevel(), chest, helper.absolutePos(at), RandomSource.create(3L));
        helper.assertFalse(chest.isEmpty(), "the dungeon's loot should be in the chest");
        helper.succeed();
    }
}
