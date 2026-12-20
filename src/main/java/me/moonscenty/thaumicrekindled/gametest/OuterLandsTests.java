package me.moonscenty.thaumicrekindled.gametest;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.outer.Cell;
import me.moonscenty.thaumicrekindled.outer.Labyrinth;
import me.moonscenty.thaumicrekindled.outer.MazeBuilder;
import me.moonscenty.thaumicrekindled.outer.OuterLands;
import me.moonscenty.thaumicrekindled.outer.OuterLandsChunkGenerator;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ThaumicRekindled.MODID)
@PrefixGameTestTemplate(false)
public class OuterLandsTests {
    private static final String TEMPLATE = "empty_32x40x32";

    @GameTest(template = TEMPLATE)
    public static void aMazeHangsTogether(GameTestHelper helper) {
        Labyrinth labyrinth = new Labyrinth();
        BlockPos altar = new BlockPos(16 * 20000, 64, 16 * 20000);
        helper.assertFalse(labyrinth.ensureMaze(altar, helper.getLevel().random), "there was no maze yet");
        helper.assertTrue(labyrinth.ensureMaze(altar, helper.getLevel().random), "and now there is one");
        int portals = 0;
        int keys = 0;
        int hall = 0;
        int doors = 0;
        Set<Long> cells = new HashSet<>();
        for (int x = 20000 - 20; x <= 20000 + 20; x++) {
            for (int z = 20000 - 20; z <= 20000 + 20; z++) {
                Cell cell = labyrinth.get(x, z);
                if (cell == null) {
                    continue;
                }
                cells.add(net.minecraft.world.level.ChunkPos.asLong(x, z));
                portals += cell.feature == Cell.PORTAL ? 1 : 0;
                keys += cell.feature == Cell.KEY_ROOM ? 1 : 0;
                if (cell.isBossRoom()) {
                    hall++;
                    doors += cell.exits();
                }
            }
        }
        int minX = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (long c : cells) {
            var chunk = new net.minecraft.world.level.ChunkPos(c);
            minX = Math.min(minX, chunk.x);
            maxX = Math.max(maxX, chunk.x);
            minZ = Math.min(minZ, chunk.z);
            maxZ = Math.max(maxZ, chunk.z);
            int feature = labyrinth.get(chunk.x, chunk.z).feature;
            helper.assertTrue(feature >= 0 && feature <= Cell.WEBBED, "only the original's rooms: " + feature);
        }
        helper.assertTrue(maxX - minX + 1 <= 21 && maxZ - minZ + 1 <= 21, "no wider than 21: "
                + (maxX - minX + 1) + " by " + (maxZ - minZ + 1));
        helper.assertTrue(portals == 1 && labyrinth.get(20000, 20000).feature == Cell.PORTAL,
                "one portal, in the altar's chunk");
        helper.assertTrue(keys == 1, "one key room: " + keys);
        helper.assertTrue(hall == 4 && doors == 1, "a hall of four with one door: " + hall + ", " + doors);
        Set<Long> reached = new HashSet<>();
        Deque<int[]> open = new ArrayDeque<>();
        open.add(new int[] {20000, 20000});
        reached.add(net.minecraft.world.level.ChunkPos.asLong(20000, 20000));
        while (!open.isEmpty()) {
            int[] at = open.poll();
            Cell cell = labyrinth.get(at[0], at[1]);
            int[][] steps = {{0, -1, cell.north ? 1 : 0}, {0, 1, cell.south ? 1 : 0}, {1, 0, cell.east ? 1 : 0},
                    {-1, 0, cell.west ? 1 : 0}};
            for (int[] step : steps) {
                long next = net.minecraft.world.level.ChunkPos.asLong(at[0] + step[0], at[1] + step[1]);
                if (step[2] == 1 && reached.add(next)) {
                    open.add(new int[] {at[0] + step[0], at[1] + step[1]});
                }
            }
        }
        long hallReached = cells.stream().filter(reached::contains)
                .filter(c -> labyrinth.get(new net.minecraft.world.level.ChunkPos(c).x,
                        new net.minecraft.world.level.ChunkPos(c).z).isBossRoom()).count();
        helper.assertTrue(hallReached >= 1, "the hall's door is reached from the portal");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400)
    public static void theOuterLandsAreCarved(GameTestHelper helper) {
        // the test server builds its world from its preset only, so the stem is absent here
        helper.assertTrue(helper.getLevel().registryAccess().registryOrThrow(Registries.DIMENSION_TYPE)
                .containsKey(OuterLands.TYPE), "the Outer Lands' kind of dimension is there");
        helper.assertTrue(net.minecraft.core.registries.BuiltInRegistries.CHUNK_GENERATOR.get(ThaumicRekindled.id("outer_lands"))
                == OuterLandsChunkGenerator.CODEC, "and their generator");
        Labyrinth labyrinth = new Labyrinth();
        int cx = 30000;
        int cz = 30000;
        labyrinth.ensureMaze(new BlockPos(cx * 16 + 5, 70, cz * 16 + 5), helper.getLevel().random);
        ServerLevel level = helper.getLevel();
        level.getChunk(cx, cz);
        MazeBuilder.generate(level, labyrinth, cx, cz);
        int x = cx * 16 + 8;
        int z = cz * 16 + 8;
        int y = MazeBuilder.Y;
        helper.assertTrue(level.getBlockState(new BlockPos(x, y + 2, z)).is(ModBlocks.ELDRITCH_CAP.get()),
                "the cap: " + level.getBlockState(new BlockPos(x, y + 2, z)));
        helper.assertTrue(level.getBlockState(new BlockPos(x, y + 3, z)).is(ModBlocks.ELDRITCH_PORTAL.get()),
                "the way out over it");
        helper.assertTrue(level.getBlockState(new BlockPos(x, y + 4, z)).is(ModBlocks.ELDRITCH_OBELISK.get()),
                "and the obelisk over that");
        helper.assertTrue(level.getBlockState(new BlockPos(x, y + 1, z)).is(ModBlocks.ANCIENT_STONE_NO_SPAWN.get()),
                "on a floor nothing spawns on: " + level.getBlockState(new BlockPos(x, y + 1, z)));
        int x0 = cx * 16;
        int z0 = cz * 16;
        helper.assertTrue(level.getBlockState(new BlockPos(x0 + 1, y + 5, z0 + 1)).is(net.minecraft.world.level.block.Blocks.BEDROCK),
                "bedrock outside");
        BlockState wall = level.getBlockState(new BlockPos(x0 + 2, y + 5, z0 + 3));
        helper.assertTrue(wall.is(ModBlocks.ELDRITCH_NOTHING.get())
                && wall.getValue(me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlock.EXPOSED),
                "nothing within, open beside the empty corner: " + wall);
        helper.assertTrue(level.getBlockState(new BlockPos(x0 + 2, y + 5, z0 + 2)).is(ModBlocks.ELDRITCH_NOTHING.get()),
                "and nothing in the corner of the shell");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void aGuardianIsWardedOnlyInTheOuterLands(GameTestHelper helper) {
        var difficulty = new net.minecraft.world.DifficultyInstance(net.minecraft.world.Difficulty.NORMAL, 0L, 0L, 0.0F);
        var home = me.moonscenty.thaumicrekindled.registry.ModEntities.ELDRITCH_GUARDIAN.get().create(helper.getLevel());
        home.moveTo(helper.absolutePos(new BlockPos(4, 2, 4)), 0.0F, 0.0F);
        home.finalizeSpawn(helper.getLevel(), difficulty, net.minecraft.world.entity.MobSpawnType.STRUCTURE, null);
        helper.assertValueEqual(home.getAbsorptionAmount(), 0.0F, "no ward at home");

        helper.assertFalse(home.warded(), "home is not the Outer Lands");
        // the test server has no Outer Lands, so the ward is applied by hand
        home.putOnWard();
        helper.assertValueEqual(home.getAbsorptionAmount(), (float) home.ward(), "half its health as a ward");
        helper.assertTrue(home.ward() > 0, "which is something");
        helper.succeed();
    }
}
