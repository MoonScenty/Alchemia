package me.moonscenty.thaumicrekindled.outer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import me.moonscenty.thaumicrekindled.aura.BiomePaint;
import me.moonscenty.thaumicrekindled.block.LootBlock;
import me.moonscenty.thaumicrekindled.block.StrangeCrystalBlock;
import me.moonscenty.thaumicrekindled.block.eldritch.CrabSpawnerBlockEntity;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchLockBlockEntity;
import me.moonscenty.thaumicrekindled.block.eldritch.EldritchNothingBlock;
import me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock;
import me.moonscenty.thaumicrekindled.entity.Champions;
import me.moonscenty.thaumicrekindled.entity.EldritchGuardian;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.worldgen.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkType;

// Builds one maze cell per chunk with the original's shapes, odds and dice order.
public final class MazeBuilder {
    public static final int Y = 50;

    // the original placeBlock's block codes
    private static final int BEDROCK = 1;
    private static final int STONE = 2;
    private static final int CORNER_LOW_LEFT = 3;
    private static final int CORNER_LOW_RIGHT = 4;
    private static final int CORNER_HIGH_LEFT = 5;
    private static final int CORNER_HIGH_RIGHT = 6;
    private static final int GLOW = 7;
    private static final int VOID = 8;
    private static final int AIR = 9;
    private static final int STAIRS = 10;
    private static final int STAIRS_HIGH = 11;
    private static final int DOORWAY = 15;
    private static final int LOCK = 16;
    private static final int IMPASSABLE = 17;
    private static final int ROCK = 18;
    private static final int STONE_NO_SPAWN = 19;
    private static final int TRAPPED = 20;
    private static final int CRUST = 21;

    // rows top to bottom
    private static final int[][] CONNECT = {
            {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0},
            {1, 8, 8, 8, 8, 8, 8, 8, 8, 8, 1},
            {1, 8, 8, 2, 2, 2, 2, 2, 8, 8, 1},
            {1, 8, 2, 5, 9, 9, 9, 6, 2, 8, 1},
            {1, 8, 2, 9, 9, 9, 9, 9, 2, 8, 1},
            {1, 8, 2, 9, 9, 9, 9, 9, 2, 8, 1},
            {1, 8, 2, 9, 9, 9, 9, 9, 2, 8, 1},
            {1, 8, 2, 3, 9, 9, 9, 4, 2, 8, 1},
            {1, 8, 8, 2, 2, 2, 2, 2, 8, 8, 1},
            {1, 8, 8, 8, 8, 8, 8, 8, 8, 8, 1},
            {0, 1, 1, 1, 1, 1, 1, 1, 1, 1, 0}};

    // across and up
    private static final int[][] DOORWAY_PATTERN = {
            {0, 2, 2, 2, 2, 2, 0},
            {2, 2, 9, 9, 9, 2, 2},
            {2, 9, 9, 9, 9, 9, 2},
            {2, 9, 9, 1, 9, 9, 2},
            {2, 9, 9, 9, 9, 9, 2},
            {2, 2, 9, 9, 9, 2, 2},
            {0, 2, 2, 2, 2, 2, 0}};

    // the original's order, which keeps the dice in step
    private static final Direction[] SIDES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH,
            Direction.WEST, Direction.EAST};

    private final WorldGenLevel level;
    private final Random random;
    private final Random world;
    private final Cell cell;
    private final List<BlockPos> decoCommon = new ArrayList<>();
    private final List<BlockPos> crabSpawner = new ArrayList<>();
    private final List<BlockPos> decoUrn = new ArrayList<>();
    private final List<BlockPos> stairs = new ArrayList<>();

    private MazeBuilder(WorldGenLevel level, Random random, Random world, Cell cell) {
        this.level = level;
        this.random = random;
        this.world = world;
        this.cell = cell;
    }

    public static void generate(WorldGenLevel level, Labyrinth labyrinth, int cx, int cz) {
        Cell cell = labyrinth.get(cx, cz);
        if (cell == null) {
            return;
        }
        long seed = level.getSeed() ^ (cx * 341873128712L + cz * 132897987541L);
        MazeBuilder builder = new MazeBuilder(level, new Random(seed), new Random(seed * 31L + 17L), cell);
        builder.build(cx, cz);
    }

    private void build(int cx, int cz) {
        switch (cell.feature) {
            case Cell.PORTAL -> portal(cx, cz);
            case Cell.BOSS_UPPER_LEFT, Cell.BOSS_UPPER_RIGHT, Cell.BOSS_LOWER_LEFT, Cell.BOSS_LOWER_RIGHT ->
                    bossRoom(cx, cz);
            case Cell.KEY_ROOM -> keyRoom(cx, cz);
            case Cell.NEST -> nest(cx, cz);
            case Cell.LIBRARY -> library(cx, cz);
            default -> {
                random.nextInt(1);
                passage(cx, cz);
            }
        }
        decorate();
        for (BlockPos at : stairs) {
            BlockState there = level.getBlockState(at);
            if (there.getBlock() instanceof StairBlock) {
                level.setBlock(at, Block.updateFromNeighbourShapes(there, level, at), Block.UPDATE_CLIENTS);
            }
        }
        openNothing(cx, cz);
    }

    private static BlockState ancientStone() {
        return ModBlocks.ANCIENT_STONE.block().get().defaultBlockState();
    }

    private static BlockState pedestal() {
        return ModBlocks.ANCIENT_TILE.get().defaultBlockState();
    }

    private static BlockState glyphed() {
        return ModBlocks.GLYPHED_STONE.get().defaultBlockState();
    }

    private static BlockState glowing() {
        return ModBlocks.GLOWING_CRUSTED_STONE.get().defaultBlockState();
    }

    private static BlockState strangeCrystals(Direction facing) {
        return ModBlocks.STRANGE_CRYSTALS.get().defaultBlockState().setValue(StrangeCrystalBlock.FACING, facing);
    }

    private static BlockState slab(boolean top) {
        return ModBlocks.ANCIENT_STONE.slab().get().defaultBlockState()
                .setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
    }

    private boolean isNothing(BlockPos pos) {
        return level.getBlockState(pos).is(ModBlocks.ELDRITCH_NOTHING.get());
    }

    // the original's blockEldritch
    private static boolean isEldritch(BlockState state) {
        return state.is(ModBlocks.ELDRITCH_ALTAR.get()) || state.is(ModBlocks.ELDRITCH_OBELISK.get())
                || state.is(ModBlocks.ELDRITCH_OBELISK_BODY.get()) || state.is(ModBlocks.ELDRITCH_CAP.get())
                || state.is(ModBlocks.GLOWING_CRUSTED_STONE.get()) || state.is(ModBlocks.GLYPHED_STONE.get())
                || state.is(ModBlocks.ANCIENT_DOORWAY.get()) || state.is(ModBlocks.ELDRITCH_LOCK.get())
                || state.is(ModBlocks.CRAB_SPAWNER.get()) || state.is(ModBlocks.RUNED_STONE.get());
    }

    // the maze's kinds of the original's blockCosmeticSolid
    private static boolean isCosmeticSolid(BlockState state) {
        return state.is(ModBlocks.ANCIENT_STONE.block().get()) || state.is(ModBlocks.ANCIENT_ROCK.get())
                || state.is(ModBlocks.ANCIENT_STONE_NO_SPAWN.get()) || state.is(ModBlocks.CRUSTED_STONE.get())
                || state.is(ModBlocks.ANCIENT_TILE.get());
    }

    private void place(int x, int y, int z, int type) {
        place(x, y, z, type, null);
    }

    private void place(int x, int y, int z, int type, Direction dir) {
        BlockPos pos = new BlockPos(x, y, z);
        BlockState state = null;
        switch (type) {
            case BEDROCK -> {
                if (level.isEmptyBlock(pos)) {
                    state = Blocks.BEDROCK.defaultBlockState();
                }
            }
            case DOORWAY -> {
                state = ModBlocks.ANCIENT_DOORWAY.get().defaultBlockState();
                forget(pos);
            }
            case LOCK -> {
                state = ModBlocks.ELDRITCH_LOCK.get().defaultBlockState();
                forget(pos);
            }
            case VOID -> state = ModBlocks.ELDRITCH_NOTHING.get().defaultBlockState();
            case IMPASSABLE -> state = ModBlocks.IMPASSABLE.get().defaultBlockState();
            case AIR -> {
                state = Blocks.AIR.defaultBlockState();
                forget(pos);
            }
            case STONE -> {
                if (cell.feature == Cell.NEST && world.nextInt(3) == 0) {
                    state = crust(pos);
                } else if (!isNothing(pos)) {
                    if (world.nextInt(25) == 0) {
                        boolean crab = cell.feature == Cell.NEST || world.nextInt(50) == 0;
                        if (crab && (cell.feature == Cell.PASSAGE || cell.feature == Cell.NEST)) {
                            crabSpawner.add(pos);
                        } else {
                            decoCommon.add(pos);
                        }
                    }
                    state = ancientStone();
                }
            }
            case CRUST -> state = crust(pos);
            case ROCK -> {
                if (!isNothing(pos)) {
                    state = ModBlocks.ANCIENT_ROCK.get().defaultBlockState();
                }
            }
            case STONE_NO_SPAWN -> {
                if (!isNothing(pos)) {
                    state = ModBlocks.ANCIENT_STONE_NO_SPAWN.get().defaultBlockState();
                }
            }
            case TRAPPED -> {
                if (!isNothing(pos)) {
                    state = ModBlocks.RUNED_STONE.get().defaultBlockState();
                }
            }
            case STAIRS -> state = OuterBlocks.ancientStairs(switch (dir) {
                case NORTH -> 3;
                case SOUTH -> 2;
                case WEST -> 1;
                default -> 0;
            });
            case STAIRS_HIGH -> state = OuterBlocks.ancientStairs(switch (dir) {
                case NORTH -> 7;
                case SOUTH -> 6;
                case WEST -> 5;
                default -> 4;
            });
            case CORNER_LOW_LEFT -> {
                if (world.nextFloat() < 0.005F) {
                    decoUrn.add(pos);
                }
                state = OuterBlocks.ancientStairs(dir.getAxis() == Direction.Axis.Z ? 1 : 3);
            }
            case CORNER_LOW_RIGHT -> {
                if (world.nextFloat() < 0.005F) {
                    decoUrn.add(pos);
                }
                state = OuterBlocks.ancientStairs(dir.getAxis() == Direction.Axis.Z ? 0 : 2);
            }
            case CORNER_HIGH_LEFT -> state = OuterBlocks.ancientStairs(dir.getAxis() == Direction.Axis.Z ? 5 : 7);
            case CORNER_HIGH_RIGHT -> state = OuterBlocks.ancientStairs(dir.getAxis() == Direction.Axis.Z ? 4 : 6);
            case GLOW -> state = glowing();
            default -> {
            }
        }
        if (state != null) {
            set(pos, state);
        }
    }

    private BlockState crust(BlockPos pos) {
        if (isNothing(pos)) {
            return null;
        }
        if (world.nextInt(25) == 0) {
            return glowing();
        }
        if (world.nextInt(25) == 0) {
            boolean crab = cell.feature == Cell.NEST || (cell.feature == Cell.CRUSTED && world.nextBoolean())
                    || world.nextInt(25) == 0;
            if (crab && (cell.feature == Cell.PASSAGE || cell.feature == Cell.NEST || cell.feature == Cell.CRUSTED)) {
                crabSpawner.add(pos);
            }
        }
        return ModBlocks.CRUSTED_STONE.get().defaultBlockState();
    }

    private void set(BlockPos pos, BlockState state) {
        ChunkAccess chunk = level.getChunk(pos);
        if (state.getBlock() instanceof EldritchNothingBlock && !state.getValue(EldritchNothingBlock.EXPOSED)
                && chunk.getPersistedStatus().getChunkType() == ChunkType.PROTOCHUNK) {
            // a hidden one holds no block entity, so it skips the region's placeholder for one
            chunk.setBlockState(pos, state, false);
            chunk.removeBlockEntity(pos);
            return;
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (state.getBlock() instanceof StairBlock) {
            stairs.add(pos);
        }
    }

    private void forget(BlockPos pos) {
        decoCommon.remove(pos);
        crabSpawner.remove(pos);
        decoUrn.remove(pos);
    }

    private void obelisk(BlockPos pos) {
        OuterBlocks.obelisk(pos, this::set);
    }

    private void decorate() {
        for (BlockPos at : decoUrn) {
            if (level.isEmptyBlock(at.above())) {
                set(at, pedestal());
                float roll = world.nextFloat();
                int rarity = roll < 0.025F ? 2 : roll < 0.1F ? 1 : 0;
                set(at.above(), ModBlocks.LOOT_URN.get().defaultBlockState().setValue(LootBlock.RARITY, rarity));
            }
        }
        for (BlockPos at : decoCommon) {
            int exposed = exposed(at);
            if (exposed > 0 && (exposed == 1 || !bedrockShowing(at)) && !nearEldritch(at)) {
                int kind = world.nextInt(3) != 0 ? 0 : world.nextInt(8) != 0 ? 1 : 2;
                switch (kind) {
                    case 0 -> set(at, glowing());
                    case 1 -> set(at, glyphed());
                    default -> set(at, ModBlocks.RUNED_STONE.get().defaultBlockState());
                }
                if (kind == 0 && world.nextInt(12) == 0) {
                    for (Direction side : SIDES) {
                        if (level.isEmptyBlock(at.relative(side))) {
                            level.setBlock(at.relative(side), strangeCrystals(side), Block.UPDATE_CLIENTS);
                            break;
                        }
                    }
                }
            }
        }
        for (BlockPos at : crabSpawner) {
            if (exposed(at) == 1 && !nearEldritch(at)) {
                set(at, ModBlocks.CRAB_SPAWNER.get().defaultBlockState());
                if (level.getBlockEntity(at) instanceof CrabSpawnerBlockEntity vent) {
                    for (Direction side : SIDES) {
                        if (level.isEmptyBlock(at.relative(side))) {
                            vent.setFacing(side);
                            break;
                        }
                    }
                }
            }
        }
    }

    private int exposed(BlockPos pos) {
        int open = 0;
        for (Direction side : SIDES) {
            if (level.isEmptyBlock(pos.relative(side))) {
                open++;
            }
        }
        return open;
    }

    private boolean nearEldritch(BlockPos pos) {
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
            if (!at.equals(pos) && isEldritch(level.getBlockState(at))) {
                return true;
            }
        }
        return false;
    }

    private boolean bedrockShowing(BlockPos pos) {
        for (Direction side : SIDES) {
            BlockState behind = level.getBlockState(pos.relative(side.getOpposite()));
            if (!EldritchNothingBlock.opaque(level, pos.relative(side))
                    && (behind.is(Blocks.BEDROCK) || behind.is(ModBlocks.ELDRITCH_NOTHING.get()))) {
                return true;
            }
        }
        return false;
    }

    // the original showed nothing's void once a neighbour changed; here every face left open shows it at once
    private void openNothing(int cx, int cz) {
        int x0 = cx * 16;
        int z0 = cz * 16;
        for (BlockPos at : BlockPos.betweenClosed(x0, Y - 2, z0, x0 + 15, Y + 14, z0 + 15)) {
            BlockState state = level.getBlockState(at);
            if (!state.is(ModBlocks.ELDRITCH_NOTHING.get()) || state.getValue(EldritchNothingBlock.EXPOSED)) {
                continue;
            }
            for (Direction side : Direction.values()) {
                BlockPos next = at.relative(side);
                if ((next.getX() >> 4) == cx && (next.getZ() >> 4) == cz && !EldritchNothingBlock.opaque(level, next)) {
                    level.setBlock(at.immutable(), state.setValue(EldritchNothingBlock.EXPOSED, true),
                            Block.UPDATE_CLIENTS);
                    break;
                }
            }
        }
    }

    // inclusive, as the original's helper
    private int between(int low, int high) {
        return low >= high ? low : world.nextInt(high - low + 1) + low;
    }

    private void connections(int cx, int cz, int y, int depth, boolean tip) {
        int x = cx * 16;
        int z = cz * 16;
        if (cell.north) {
            connection(depth, tip, (w, h, d) -> place(x + 3 + w, y + 10 - h, z + d, CONNECT[h][w], Direction.NORTH));
        }
        if (cell.south) {
            connection(depth, tip,
                    (w, h, d) -> place(x + 3 + w, y + 10 - h, z + 16 - d, CONNECT[h][w], Direction.SOUTH));
        }
        if (cell.east) {
            connection(depth, tip,
                    (w, h, d) -> place(x + 16 - d, y + 10 - h, z + 3 + w, CONNECT[h][w], Direction.EAST));
        }
        if (cell.west) {
            connection(depth, tip, (w, h, d) -> place(x + d, y + 10 - h, z + 3 + w, CONNECT[h][w], Direction.WEST));
        }
    }

    @FunctionalInterface
    private interface Layer {
        void put(int w, int h, int d);
    }

    private static void connection(int depth, boolean tip, Layer layer) {
        for (int d = 0; d <= depth; d++) {
            int low = d == depth && tip ? 2 : d == depth - 1 && tip ? 1 : 0;
            int high = d == depth && tip ? 9 : d == depth - 1 && tip ? 10 : 11;
            for (int w = low; w < high; w++) {
                for (int h = low; h < high; h++) {
                    if (d == depth && tip && CONNECT[h][w] == VOID) {
                        continue;
                    }
                    layer.put(w, h, d);
                }
            }
        }
    }

    // GenPassage: an 11 runs runed traps through a third of its faces
    private int faceStone() {
        return cell.feature == Cell.TRAPPED && random.nextInt(3) == 0 ? TRAPPED : STONE;
    }

    private void passage(int cx, int cz) {
        int x = cx * 16;
        int z = cz * 16;
        int y = Y;
        connections(cx, cz, y, 4, false);
        int mod = cell.north && cell.south && cell.west && cell.east && random.nextBoolean() ? 1 : 0;
        for (int w = 1; w < 8; w++) {
            for (int h = 1; h < 8; h++) {
                if (w == 4 && h == 4 && mod == 1) {
                    place(x + 4 + w, y + 2, z + 4 + h, GLOW);
                    place(x + 4 + w, y + 8, z + 4 + h, GLOW);
                } else {
                    place(x + 4 + w, y + 2, z + 4 + h, faceStone());
                    place(x + 4 + w, y + 8, z + 4 + h, faceStone());
                }
                place(x + 4 + w, y, z + 4 + h, BEDROCK);
                place(x + 4 + w, y + 10, z + 4 + h, BEDROCK);
                place(x + 4 + w, y + 1, z + 4 + h, VOID);
                place(x + 4 + w, y + 9, z + 4 + h, VOID);
            }
        }
        if (cell.north) {
            for (int w = 2 + mod; w < 9 - mod; w++) {
                for (int h = 2 + mod; h < 9 - mod; h++) {
                    place(x + 3 + w, y + 10 - h, z + 5, CONNECT[h][w], Direction.NORTH);
                }
            }
            if (mod == 0) {
                if (cell.west) {
                    place(x + 6, y + 3, z + 6, CORNER_LOW_LEFT, Direction.EAST);
                    place(x + 6, y + 7, z + 6, CORNER_HIGH_LEFT, Direction.EAST);
                }
                if (cell.east) {
                    place(x + 10, y + 3, z + 6, CORNER_LOW_LEFT, Direction.EAST);
                    place(x + 10, y + 7, z + 6, CORNER_HIGH_LEFT, Direction.EAST);
                }
            }
        } else {
            for (int w = 1; w < 8; w++) {
                for (int h = 1; h < 8; h++) {
                    place(x + 4 + w, y + 9 - h, z + 5, faceStone());
                    place(x + 4 + w, y + 9 - h, z + 4, VOID);
                    place(x + 4 + w, y + 9 - h, z + 3, BEDROCK);
                    if (h == 7) {
                        place(x + 4 + w, y + 1, z + 4, BEDROCK);
                        place(x + 4 + w, y + 9, z + 4, BEDROCK);
                    }
                    if (w == 7) {
                        place(x + 4, y + 9 - h, z + 4, BEDROCK);
                        place(x + 12, y + 9 - h, z + 4, BEDROCK);
                    }
                }
            }
            for (int w = 2; w < 7; w++) {
                place(x + 4 + w, y + 3, z + 6, CORNER_LOW_LEFT, Direction.EAST);
                place(x + 4 + w, y + 7, z + 6, CORNER_HIGH_LEFT, Direction.EAST);
            }
        }
        if (cell.south) {
            for (int w = 2 + mod; w < 9 - mod; w++) {
                for (int h = 2 + mod; h < 9 - mod; h++) {
                    place(x + 3 + w, y + 10 - h, z + 11, CONNECT[h][w], Direction.SOUTH);
                }
            }
            if (mod == 0) {
                if (cell.west) {
                    place(x + 6, y + 3, z + 10, CORNER_LOW_RIGHT, Direction.EAST);
                    place(x + 6, y + 7, z + 10, CORNER_HIGH_RIGHT, Direction.EAST);
                }
                if (cell.east) {
                    place(x + 10, y + 3, z + 10, CORNER_LOW_RIGHT, Direction.EAST);
                    place(x + 10, y + 7, z + 10, CORNER_HIGH_RIGHT, Direction.EAST);
                }
            }
        } else {
            for (int w = 1; w < 8; w++) {
                for (int h = 1; h < 8; h++) {
                    place(x + 4 + w, y + 9 - h, z + 11, faceStone());
                    place(x + 4 + w, y + 9 - h, z + 12, VOID);
                    place(x + 4 + w, y + 9 - h, z + 13, BEDROCK);
                    if (h == 7) {
                        place(x + 4 + w, y + 1, z + 12, BEDROCK);
                        place(x + 4 + w, y + 9, z + 12, BEDROCK);
                    }
                    if (w == 7) {
                        place(x + 4, y + 9 - h, z + 12, BEDROCK);
                        place(x + 12, y + 9 - h, z + 12, BEDROCK);
                    }
                }
            }
            for (int w = 2; w < 7; w++) {
                place(x + 4 + w, y + 3, z + 10, CORNER_LOW_RIGHT, Direction.EAST);
                place(x + 4 + w, y + 7, z + 10, CORNER_HIGH_RIGHT, Direction.EAST);
            }
        }
        if (cell.east) {
            for (int w = 2 + mod; w < 9 - mod; w++) {
                for (int h = 2 + mod; h < 9 - mod; h++) {
                    place(x + 11, y + 10 - h, z + 3 + w, CONNECT[h][w], Direction.EAST);
                }
            }
            if (mod == 0) {
                if (cell.north) {
                    place(x + 10, y + 3, z + 6, CORNER_LOW_RIGHT, Direction.NORTH);
                    place(x + 10, y + 7, z + 6, CORNER_HIGH_RIGHT, Direction.NORTH);
                }
                if (cell.south) {
                    place(x + 10, y + 3, z + 10, CORNER_LOW_RIGHT, Direction.NORTH);
                    place(x + 10, y + 7, z + 10, CORNER_HIGH_RIGHT, Direction.NORTH);
                }
            }
        } else {
            for (int w = 1; w < 8; w++) {
                for (int h = 1; h < 8; h++) {
                    place(x + 11, y + 9 - h, z + 4 + w, faceStone());
                    place(x + 12, y + 9 - h, z + 4 + w, VOID);
                    place(x + 13, y + 9 - h, z + 4 + w, BEDROCK);
                    if (h == 7) {
                        place(x + 12, y + 1, z + 4 + w, BEDROCK);
                        place(x + 12, y + 9, z + 4 + w, BEDROCK);
                    }
                    if (w == 7) {
                        place(x + 12, y + 9 - h, z + 4, BEDROCK);
                        place(x + 12, y + 9 - h, z + 12, BEDROCK);
                    }
                }
            }
            for (int w = 2; w < 7; w++) {
                place(x + 10, y + 3, z + 4 + w, CORNER_LOW_RIGHT, Direction.NORTH);
                place(x + 10, y + 7, z + 4 + w, CORNER_HIGH_RIGHT, Direction.NORTH);
            }
        }
        if (cell.west) {
            for (int w = 2 + mod; w < 9 - mod; w++) {
                for (int h = 2 + mod; h < 9 - mod; h++) {
                    place(x + 5, y + 10 - h, z + 3 + w, CONNECT[h][w], Direction.WEST);
                }
            }
            if (mod == 0) {
                if (cell.north) {
                    place(x + 6, y + 3, z + 6, CORNER_LOW_LEFT, Direction.NORTH);
                    place(x + 6, y + 7, z + 6, CORNER_HIGH_LEFT, Direction.NORTH);
                }
                if (cell.south) {
                    place(x + 6, y + 3, z + 10, CORNER_LOW_LEFT, Direction.NORTH);
                    place(x + 6, y + 7, z + 10, CORNER_HIGH_LEFT, Direction.NORTH);
                }
            }
        } else {
            for (int w = 1; w < 8; w++) {
                for (int h = 1; h < 8; h++) {
                    place(x + 5, y + 9 - h, z + 4 + w, faceStone());
                    place(x + 4, y + 9 - h, z + 4 + w, VOID);
                    place(x + 3, y + 9 - h, z + 4 + w, BEDROCK);
                    if (h == 7) {
                        place(x + 4, y + 1, z + 4 + w, BEDROCK);
                        place(x + 4, y + 9, z + 4 + w, BEDROCK);
                    }
                    if (w == 7) {
                        place(x + 4, y + 9 - h, z + 4, BEDROCK);
                        place(x + 4, y + 9 - h, z + 12, BEDROCK);
                    }
                }
            }
            for (int w = 2; w < 7; w++) {
                place(x + 6, y + 3, z + 4 + w, CORNER_LOW_LEFT, Direction.NORTH);
                place(x + 6, y + 7, z + 4 + w, CORNER_HIGH_LEFT, Direction.NORTH);
            }
        }
        if (mod == 1) {
            place(x + 5, y + 3, z + 5, CORNER_LOW_LEFT, Direction.EAST);
            place(x + 5, y + 7, z + 5, CORNER_HIGH_LEFT, Direction.EAST);
            place(x + 5, y + 3, z + 6, CORNER_LOW_LEFT, Direction.NORTH);
            place(x + 5, y + 7, z + 6, CORNER_HIGH_LEFT, Direction.NORTH);
            place(x + 11, y + 3, z + 5, CORNER_LOW_LEFT, Direction.EAST);
            place(x + 11, y + 7, z + 5, CORNER_HIGH_LEFT, Direction.EAST);
            place(x + 11, y + 3, z + 6, CORNER_LOW_RIGHT, Direction.NORTH);
            place(x + 11, y + 7, z + 6, CORNER_HIGH_RIGHT, Direction.NORTH);
            place(x + 5, y + 3, z + 11, CORNER_LOW_LEFT, Direction.NORTH);
            place(x + 5, y + 7, z + 11, CORNER_HIGH_LEFT, Direction.NORTH);
            place(x + 6, y + 3, z + 11, CORNER_LOW_RIGHT, Direction.EAST);
            place(x + 6, y + 7, z + 11, CORNER_HIGH_RIGHT, Direction.EAST);
            place(x + 11, y + 3, z + 11, CORNER_LOW_RIGHT, Direction.NORTH);
            place(x + 11, y + 7, z + 11, CORNER_HIGH_RIGHT, Direction.NORTH);
            place(x + 10, y + 3, z + 11, CORNER_LOW_RIGHT, Direction.EAST);
            place(x + 10, y + 7, z + 11, CORNER_HIGH_RIGHT, Direction.EAST);
        }
        if (cell.feature == Cell.CRUSTED) {
            for (int w = -4; w <= 4; w++) {
                for (int h = -4; h < 5; h++) {
                    for (int j = -4; j <= 4; j++) {
                        BlockPos at = new BlockPos(x + 8 + w, y + 4 + h, z + 8 + j);
                        BlockState there = level.getBlockState(at);
                        if ((there.isAir() || isCosmeticSolid(there)
                                || there.is(ModBlocks.ANCIENT_STONE.stairs().get())) && random.nextBoolean()) {
                            place(at.getX(), at.getY(), at.getZ(), CRUST);
                        }
                    }
                }
            }
        }
        if (cell.feature == Cell.TAINTED) {
            var tainted = BiomePaint.named(level.getLevel(), ModBiomes.TAINTED_LAND);
            for (int w = -4; w <= 4; w++) {
                for (int h = -3; h <= 3; h++) {
                    for (int j = -4; j <= 4; j++) {
                        BlockPos at = new BlockPos(x + 8 + w, y + 4 + h, z + 8 + j);
                        if (level.isEmptyBlock(at) && OuterBlocks.nextToSolid(level, at)) {
                            if (random.nextInt(3) != 0) {
                                BlockState fibre = TaintFibreBlock.fitted(level, at,
                                        ModBlocks.TAINT_FIBRE.get().defaultBlockState()).setValue(
                                                TaintFibreBlock.GROWTH, random.nextInt(4) == 0 ? TaintFibreBlock.GRASS : 0);
                                level.setBlock(at, fibre, Block.UPDATE_CLIENTS);
                            }
                            tainted.ifPresent(biome -> BiomePaint.paintGenerating(level, at, biome));
                        }
                    }
                }
            }
        }
        if (cell.feature == Cell.WEBBED) {
            BlockPos nest = new BlockPos(x + 8, y + 4, z + 8);
            level.setBlock(nest, Blocks.SPAWNER.defaultBlockState(), Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(nest) instanceof SpawnerBlockEntity spawner) {
                spawner.setEntityId(ModEntities.MIND_SPIDER.get(), level.getRandom());
            }
            for (int w = -3; w <= 3; w++) {
                for (int h = -3; h <= 3; h++) {
                    for (int j = -3; j <= 3; j++) {
                        BlockPos at = new BlockPos(x + 8 + w, y + 4 + h, z + 8 + j);
                        if (level.isEmptyBlock(at) && random.nextFloat() < 0.35F) {
                            level.setBlock(at, Blocks.COBWEB.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }
        }
    }

    // the shell the single rooms share: bedrock, then nothing with gaps for the ways in
    private void roomShell(int x, int y, int z, int height) {
        for (int a = 1; a <= 15; a++) {
            for (int b = 1; b <= 15; b++) {
                for (int c = 0; c < height + 2; c++) {
                    if (a == 1 || a == 15 || b == 1 || b == 15) {
                        place(x + a, y + c, z + b, BEDROCK);
                    }
                }
            }
        }
        for (int a = 2; a <= 14; a++) {
            for (int b = 2; b <= 14; b++) {
                for (int c = 1; c < height + 1; c++) {
                    if ((a == 2 || a == 14 || b == 2 || b == 14)
                            && (a != 2 || b <= 3 || b >= 12 || !cell.west || c >= 10)
                            && (a != 14 || b <= 3 || b >= 12 || !cell.east || c >= 10)
                            && (b != 2 || a <= 3 || a >= 12 || !cell.north || c >= 10)
                            && (b != 14 || a <= 3 || a >= 12 || !cell.south || c >= 10)) {
                        place(x + a, y + c, z + b, VOID);
                    }
                }
            }
        }
    }

    private void floorStairs(int x, int y, int z, int height, int type) {
        for (int g = 0; g < 5; g++) {
            place(x + 6 + g, y + height, z + 4, type, Direction.NORTH);
            place(x + 6 + g, y + height, z + 12, type, Direction.SOUTH);
            place(x + 12, y + height, z + 6 + g, type, Direction.EAST);
            place(x + 4, y + height, z + 6 + g, type, Direction.WEST);
        }
    }

    // GenKeyRoom and GenPortal: floors stepped down to the middle
    private void steppedFloor(int x, int y, int z, int floor, int ceiling) {
        for (int a = 2; a <= 14; a++) {
            for (int b = 2; b <= 14; b++) {
                place(x + a, y - 1, z + b, BEDROCK);
                place(x + a, y, z + b, VOID);
                place(x + a, y + 1, z + b, floor);
                place(x + a, y + 13, z + b, BEDROCK);
                place(x + a, y + 12, z + b, VOID);
                place(x + a, y + 11, z + b, ceiling);
                int step = Math.min(Math.abs(8 - a), Math.abs(8 - b));
                for (int g = 0; g < step - 1; g++) {
                    place(x + a, y + 1 + g, z + b, floor);
                }
                if (a > 3 && a < 13 && b > 3 && b < 13) {
                    for (int g = 0; g < step; g++) {
                        place(x + a, y + 11 - g, z + b, floor);
                    }
                }
            }
        }
    }

    private int byDifficulty() {
        Difficulty difficulty = level.getDifficulty();
        return difficulty == Difficulty.HARD ? 2 : difficulty == Difficulty.NORMAL ? 1 : 0;
    }

    private void keyRoom(int cx, int cz) {
        int x = cx * 16;
        int z = cz * 16;
        int y = Y;
        roomShell(x, y, z, 11);
        for (int a = 3; a <= 13; a++) {
            for (int b = 3; b <= 13; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 3 || a == 13 || b == 3 || b == 13) {
                        if (c > 3 && c < 9 && (a == 8 || b == 8)
                                || c > 4 && c < 8 && (a == 7 || b == 7 || a == 9 || b == 9)) {
                            if (a != 8 && b != 8 || c != 6) {
                                place(x + a, y + c, z + b, STONE_NO_SPAWN);
                            }
                        } else {
                            place(x + a, y + c, z + b, ROCK);
                        }
                    }
                }
            }
        }
        steppedFloor(x, y, z, STONE, STONE);
        floorStairs(x, y, z, 2, STAIRS);
        connections(cx, cz, y, 3, true);
        set(new BlockPos(x + 8, y + 2, z + 8), ModBlocks.ELDRITCH_CAP.get().defaultBlockState());
        // the tablet floats over the cap and never despawns
        var tablet = me.moonscenty.thaumicrekindled.entity.PermanentItem.at(level.getLevel(), x + 8.5, y + 3.5, z + 8.5,
                new ItemStack(ModItems.RUNED_TABLET.get()));
        tablet.setDeltaMovement(0.0, 0.0, 0.0);
        level.addFreshEntity(tablet);
        int count = 2 + byDifficulty();
        for (int i = 0; i < count; i++) {
            guardian(x, y, z, i == 0 && count >= 4);
        }
    }

    private void guardian(int x, int y, int z, boolean champion) {
        EldritchGuardian guardian = ModEntities.ELDRITCH_GUARDIAN.get().create(level.getLevel());
        if (guardian == null) {
            return;
        }
        double gx = x + 8.5 + between(1, 3) * between(-1, 1);
        double gz = z + 8.5 + between(1, 3) * between(-1, 1);
        guardian.moveTo(gx, y + 2, gz, 0.0F, 0.0F);
        guardian.finalizeSpawn(level, level.getCurrentDifficultyAt(guardian.blockPosition()),
                MobSpawnType.STRUCTURE, null);
        guardian.restrictTo(new BlockPos(x + 8, y + 2, z + 8), 16);
        guardian.setPersistenceRequired();
        if (champion) {
            Champions.makeRandom(guardian);
        }
        level.addFreshEntity(guardian);
    }

    private void library(int cx, int cz) {
        int x = cx * 16;
        int z = cz * 16;
        int y = Y;
        roomShell(x, y, z, 11);
        for (int a = 3; a <= 13; a++) {
            for (int b = 3; b <= 13; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 3 || a == 13 || b == 3 || b == 13) {
                        place(x + a, y + c, z + b, STONE);
                    }
                }
            }
        }
        for (int a = 2; a <= 14; a++) {
            for (int b = 2; b <= 14; b++) {
                place(x + a, y - 1, z + b, BEDROCK);
                place(x + a, y, z + b, VOID);
                place(x + a, y + 1, z + b, STONE);
                place(x + a, y + 12, z + b, BEDROCK);
                place(x + a, y + 11, z + b, VOID);
                place(x + a, y + 10, z + b, STONE);
                if (a > 3 && a < 13 && b > 3 && b < 13) {
                    if (a <= 5 && b <= 5 || a <= 5 && b >= 11 || a >= 11 && b <= 5 || a >= 11 && b >= 11) {
                        place(x + a, y + 2, z + b, STONE);
                        place(x + a, y + 9, z + b, STONE);
                    }
                    if (a == 5 && b == 5 || a == 5 && b == 11 || a == 11 && b == 5 || a == 11 && b == 11) {
                        set(new BlockPos(x + a, y + 3, z + b), pedestal());
                        set(new BlockPos(x + a, y + 8, z + b), pedestal());
                    }
                }
            }
        }
        for (int g = 0; g < 5; g++) {
            place(x + 6 + g, y + 2, z + 4, STAIRS, Direction.NORTH);
            place(x + 6 + g, y + 2, z + 12, STAIRS, Direction.SOUTH);
            place(x + 12, y + 2, z + 6 + g, STAIRS, Direction.EAST);
            place(x + 4, y + 2, z + 6 + g, STAIRS, Direction.WEST);
            place(x + 6 + g, y + 9, z + 4, STAIRS_HIGH, Direction.NORTH);
            place(x + 6 + g, y + 9, z + 12, STAIRS_HIGH, Direction.SOUTH);
            place(x + 12, y + 9, z + 6 + g, STAIRS_HIGH, Direction.EAST);
            place(x + 4, y + 9, z + 6 + g, STAIRS_HIGH, Direction.WEST);
        }
        int[][] corners = {{5, 5}, {5, 11}, {11, 5}, {11, 11}};
        for (int[] at : corners) {
            set(new BlockPos(x + at[0], y + 4, z + at[1]), glyphed());
            set(new BlockPos(x + at[0], y + 5, z + at[1]), slab(false));
        }
        for (int[] at : corners) {
            set(new BlockPos(x + at[0], y + 7, z + at[1]), glyphed());
            set(new BlockPos(x + at[0], y + 6, z + at[1]), slab(true));
        }
        set(new BlockPos(x + 8, y + 2, z + 8), pedestal());
        set(new BlockPos(x + 8, y + 3, z + 8), glyphed());
        set(new BlockPos(x + 8, y + 4, z + 8), slab(false));
        set(new BlockPos(x + 8, y + 9, z + 8), pedestal());
        set(new BlockPos(x + 8, y + 8, z + 8), glyphed());
        set(new BlockPos(x + 8, y + 7, z + 8), slab(true));
        connections(cx, cz, y, 3, true);
    }

    private void nest(int cx, int cz) {
        int x = cx * 16;
        int z = cz * 16;
        int y = Y;
        roomShell(x, y, z, 9);
        for (int a = 3; a <= 13; a++) {
            for (int b = 3; b <= 13; b++) {
                for (int c = 2; c < 9; c++) {
                    if (a == 3 || a == 13 || b == 3 || b == 13) {
                        place(x + a, y + c, z + b, CRUST);
                    }
                    if ((a == 4 && !cell.west || a == 12 && !cell.east || b == 4 && !cell.north
                            || b == 12 && !cell.south) && random.nextBoolean()) {
                        place(x + a, y + c, z + b, CRUST);
                    }
                }
            }
        }
        for (int a = 2; a <= 14; a++) {
            for (int b = 2; b <= 14; b++) {
                place(x + a, y - 1, z + b, BEDROCK);
                place(x + a, y, z + b, VOID);
                place(x + a, y + 1, z + b, CRUST);
                place(x + a, y + 11, z + b, BEDROCK);
                place(x + a, y + 10, z + b, VOID);
                place(x + a, y + 9, z + b, CRUST);
                BlockPos hanging = new BlockPos(x + a, y + 8, z + b);
                if (random.nextBoolean()) {
                    place(x + a, y + 8, z + b, CRUST);
                } else if (random.nextBoolean() && level.isEmptyBlock(hanging)) {
                    level.setBlock(hanging, strangeCrystals(Direction.DOWN), Block.UPDATE_CLIENTS);
                }
            }
        }
        place(x + 8, y + 2, z + 8, CRUST);
        place(x + 8, y + 3, z + 8, CRUST);
        place(x + 8, y + 4, z + 8, CRUST);
        place(x + 7, y + 2, z + 8, CRUST);
        place(x + 8, y + 2, z + 7, CRUST);
        place(x + 9, y + 2, z + 8, CRUST);
        place(x + 8, y + 2, z + 9, CRUST);
        if (random.nextBoolean()) {
            place(x + 7, y + 3, z + 8, CRUST);
        }
        if (random.nextBoolean()) {
            place(x + 8, y + 3, z + 7, CRUST);
        }
        if (random.nextBoolean()) {
            place(x + 9, y + 3, z + 8, CRUST);
        }
        if (random.nextBoolean()) {
            place(x + 8, y + 3, z + 9, CRUST);
        }
        if (random.nextBoolean()) {
            place(x + 8, y + 5, z + 8, GLOW);
        }
        place(x + 8, y + 8, z + 8, CRUST);
        place(x + 8, y + 7, z + 8, CRUST);
        place(x + 8, y + 6, z + 8, CRUST);
        place(x + 7, y + 8, z + 8, CRUST);
        place(x + 8, y + 8, z + 7, CRUST);
        place(x + 9, y + 8, z + 8, CRUST);
        place(x + 8, y + 8, z + 9, CRUST);
        if (random.nextBoolean()) {
            place(x + 7, y + 7, z + 8, CRUST);
        }
        if (random.nextBoolean()) {
            place(x + 8, y + 7, z + 7, CRUST);
        }
        if (random.nextBoolean()) {
            place(x + 9, y + 7, z + 8, CRUST);
        }
        if (random.nextBoolean()) {
            place(x + 8, y + 7, z + 9, CRUST);
        }
        connections(cx, cz, y, 3, true);
        for (int a = -5; a <= 5; a++) {
            for (int b = -5; b <= 5; b++) {
                BlockPos at = new BlockPos(x + 8 + a, y + 2, z + 8 + b);
                if (random.nextFloat() < 0.15F && level.isEmptyBlock(at)) {
                    float roll = random.nextFloat();
                    int rarity = roll < 0.15F ? 2 : roll < 0.4F ? 1 : 0;
                    Block loot = random.nextFloat() < 0.2F ? ModBlocks.LOOT_CRATE.get() : ModBlocks.LOOT_URN.get();
                    set(at, loot.defaultBlockState().setValue(LootBlock.RARITY, rarity));
                }
            }
        }
    }

    private void portal(int cx, int cz) {
        int x = cx * 16;
        int z = cz * 16;
        int y = Y;
        roomShell(x, y, z, 11);
        for (int a = 3; a <= 13; a++) {
            for (int b = 3; b <= 13; b++) {
                for (int c = 2; c < 11; c++) {
                    if ((a == 3 || a == 13 || b == 3 || b == 13) && (a > 4 || b > 4) && (a > 4 || b < 12)
                            && (a < 12 || b > 4) && (a < 12 || b < 12)) {
                        place(x + a, y + c, z + b, STONE);
                    }
                }
            }
        }
        steppedFloor(x, y, z, STONE_NO_SPAWN, STONE);
        floorStairs(x, y, z, 2, STAIRS);
        connections(cx, cz, y, 3, true);
        for (int a = 3; a <= 13; a++) {
            for (int b = 3; b <= 13; b++) {
                for (int c = 1; c < 12; c++) {
                    if (a <= 4 && b <= 4 || a <= 4 && b >= 12 || a >= 12 && b <= 4 || a >= 12 && b >= 12) {
                        place(x + a, y + c, z + b, AIR);
                    }
                }
            }
        }
        int[][][] wraps = {
                {{5, 5, 2}, {4, 5, 2}, {5, 4, 4}},
                {{12, 5, 2}, {11, 5, 2}, {11, 4, 5}},
                {{5, 11, 3}, {4, 11, 3}, {5, 12, 4}},
                {{12, 11, 3}, {11, 11, 3}, {11, 12, 5}}};
        for (int[][] corner : wraps) {
            for (int[] at : corner) {
                place(x + at[0], y + 3, z + at[1], STAIRS, Direction.from3DDataValue(at[2]));
            }
            for (int[] at : corner) {
                place(x + at[0], y + 8, z + at[1], STAIRS_HIGH, Direction.from3DDataValue(at[2]));
            }
        }
        set(new BlockPos(x + 8, y + 2, z + 8), ModBlocks.ELDRITCH_CAP.get().defaultBlockState());
        set(new BlockPos(x + 8, y + 3, z + 8), ModBlocks.ELDRITCH_PORTAL.get().defaultBlockState());
        obelisk(new BlockPos(x + 8, y + 4, z + 8));
    }

    // the original also built a stray door frame for a quarter with no way in; skipped here
    private void bossRoom(int cx, int cz) {
        int x = cx * 16;
        int z = cz * 16;
        int y = Y;
        switch (cell.feature) {
            case Cell.BOSS_UPPER_LEFT -> upperLeft(cx, cz, y);
            case Cell.BOSS_UPPER_RIGHT -> upperRight(cx, cz, y);
            case Cell.BOSS_LOWER_LEFT -> lowerLeft(cx, cz, y);
            default -> lowerRight(cx, cz, y);
        }
        Direction dir = null;
        if (cell.north) {
            dir = Direction.NORTH;
        }
        if (cell.south) {
            dir = Direction.SOUTH;
        }
        if (cell.east) {
            dir = Direction.EAST;
        }
        if (cell.west) {
            dir = Direction.WEST;
        }
        if (dir == null) {
            return;
        }
        for (int a = 0; a < 7; a++) {
            for (int b = 0; b < 7; b++) {
                int xx = switch (dir) {
                    case EAST -> x + 13;
                    case WEST -> x + 3;
                    default -> x + 5 + a;
                };
                int zz = switch (dir) {
                    case NORTH -> z + 3;
                    case SOUTH -> z + 13;
                    default -> z + 5 + a;
                };
                switch (DOORWAY_PATTERN[a][b]) {
                    case 1 -> {
                        place(xx, y + 2 + b, zz, LOCK);
                        if (level.getBlockEntity(new BlockPos(xx, y + 2 + b, zz)) instanceof EldritchLockBlockEntity lock) {
                            lock.setFacing(dir);
                        }
                    }
                    case 2 -> place(xx, y + 2 + b, zz, DOORWAY);
                    case 9 -> place(xx, y + 2 + b, zz, IMPASSABLE);
                    default -> {
                    }
                }
            }
        }
    }

    // Gen2x2: each quarter of the hall
    private void hallFloor(int x, int y, int z, int aLow, int aHigh, int bLow, int bHigh) {
        for (int a = aLow; a <= aHigh; a++) {
            for (int b = bLow; b <= bHigh; b++) {
                place(x + a, y - 1, z + b, BEDROCK);
                place(x + a, y, z + b, VOID);
                place(x + a, y + 1, z + b, STONE_NO_SPAWN);
                place(x + a, y + 13, z + b, BEDROCK);
                place(x + a, y + 12, z + b, VOID);
                place(x + a, y + 11, z + b, STONE);
            }
        }
    }

    private void upperLeft(int cx, int cz, int y) {
        int x = cx * 16;
        int z = cz * 16;
        for (int a = 1; a <= 15; a++) {
            for (int b = 1; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (a == 1 || b == 1) {
                        place(x + a, y + c, z + b, BEDROCK);
                    }
                }
            }
        }
        for (int a = 2; a <= 15; a++) {
            for (int b = 2; b <= 15; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((a == 2 || b == 2) && (a != 2 || b <= 4 || b >= 12 || !cell.west || c >= 10)
                            && (b != 2 || a <= 4 || a >= 12 || !cell.north || c >= 10)) {
                        place(x + a, y + c, z + b, VOID);
                    }
                }
            }
        }
        for (int a = 3; a <= 15; a++) {
            for (int b = 3; b <= 15; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 3 || b == 3) {
                        place(x + a, y + c, z + b, ROCK);
                    }
                }
            }
        }
        hallFloor(x, y, z, 2, 15, 2, 15);
        for (int g = 4; g <= 15; g++) {
            place(x + g, y + 2, z + 4, STAIRS, Direction.NORTH);
            place(x + g, y + 10, z + 4, STAIRS_HIGH, Direction.NORTH);
        }
        for (int g = 4; g <= 15; g++) {
            place(x + 4, y + 2, z + g, STAIRS, Direction.WEST);
            place(x + 4, y + 10, z + g, STAIRS_HIGH, Direction.WEST);
        }
        connections(cx, cz, y, 3, true);
    }

    private void upperRight(int cx, int cz, int y) {
        int x = cx * 16;
        int z = cz * 16;
        for (int a = 0; a <= 15; a++) {
            for (int b = 1; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (a == 15 || b == 1) {
                        place(x + a, y + c, z + b, BEDROCK);
                    }
                }
            }
        }
        for (int a = 0; a <= 14; a++) {
            for (int b = 2; b <= 15; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((a == 14 || b == 2) && (a != 14 || b <= 4 || b >= 12 || !cell.east || c >= 10)
                            && (b != 2 || a <= 4 || a >= 12 || !cell.north || c >= 10)) {
                        place(x + a, y + c, z + b, VOID);
                    }
                }
            }
        }
        for (int a = 0; a <= 13; a++) {
            for (int b = 3; b <= 15; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 13 || b == 3) {
                        place(x + a, y + c, z + b, ROCK);
                    }
                }
            }
        }
        hallFloor(x, y, z, 0, 14, 2, 15);
        for (int g = 0; g <= 11; g++) {
            place(x + g, y + 2, z + 4, STAIRS, Direction.NORTH);
            place(x + g, y + 10, z + 4, STAIRS_HIGH, Direction.NORTH);
        }
        for (int g = 4; g <= 15; g++) {
            place(x + 12, y + 2, z + g, STAIRS, Direction.EAST);
            place(x + 12, y + 10, z + g, STAIRS_HIGH, Direction.EAST);
        }
        connections(cx, cz, y, 3, true);
    }

    private void lowerLeft(int cx, int cz, int y) {
        int x = cx * 16;
        int z = cz * 16;
        for (int a = 1; a <= 15; a++) {
            for (int b = 0; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (a == 1 || b == 15) {
                        place(x + a, y + c, z + b, BEDROCK);
                    }
                }
            }
        }
        for (int a = 2; a <= 15; a++) {
            for (int b = 0; b <= 14; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((a == 2 || b == 14) && (a != 2 || b <= 4 || b >= 12 || !cell.west || c >= 10)
                            && (b != 14 || a <= 4 || a >= 12 || !cell.south || c >= 10)) {
                        place(x + a, y + c, z + b, VOID);
                    }
                }
            }
        }
        for (int a = 3; a <= 15; a++) {
            for (int b = 0; b <= 13; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 3 || b == 13) {
                        place(x + a, y + c, z + b, ROCK);
                    }
                }
            }
        }
        hallFloor(x, y, z, 2, 15, 0, 14);
        for (int g = 4; g <= 15; g++) {
            place(x + g, y + 2, z + 12, STAIRS, Direction.SOUTH);
            place(x + g, y + 10, z + 12, STAIRS_HIGH, Direction.SOUTH);
        }
        for (int g = 0; g <= 11; g++) {
            place(x + 4, y + 2, z + g, STAIRS, Direction.WEST);
            place(x + 4, y + 10, z + g, STAIRS_HIGH, Direction.WEST);
        }
        connections(cx, cz, y, 3, true);
    }

    private void lowerRight(int cx, int cz, int y) {
        int x = cx * 16;
        int z = cz * 16;
        for (int a = 0; a <= 15; a++) {
            for (int b = 0; b <= 15; b++) {
                for (int c = 0; c < 13; c++) {
                    if (a == 15 || b == 15) {
                        place(x + a, y + c, z + b, BEDROCK);
                    }
                }
            }
        }
        for (int a = 0; a <= 14; a++) {
            for (int b = 0; b <= 14; b++) {
                for (int c = 1; c < 12; c++) {
                    if ((a == 14 || b == 14) && (a != 14 || b <= 4 || b >= 12 || !cell.east || c >= 10)
                            && (b != 14 || a <= 4 || a >= 12 || !cell.south || c >= 10)) {
                        place(x + a, y + c, z + b, VOID);
                    }
                }
            }
        }
        for (int a = 0; a <= 13; a++) {
            for (int b = 0; b <= 13; b++) {
                for (int c = 2; c < 11; c++) {
                    if (a == 13 || b == 13) {
                        place(x + a, y + c, z + b, ROCK);
                    }
                }
            }
        }
        hallFloor(x, y, z, 0, 14, 0, 14);
        for (int g = 0; g <= 11; g++) {
            place(x + g, y + 2, z + 12, STAIRS, Direction.SOUTH);
            place(x + g, y + 10, z + 12, STAIRS_HIGH, Direction.SOUTH);
        }
        for (int g = 0; g <= 12; g++) {
            place(x + 12, y + 2, z + g, STAIRS, Direction.EAST);
            place(x + 12, y + 10, z + g, STAIRS_HIGH, Direction.EAST);
        }
        connections(cx, cz, y, 3, true);
    }
}
