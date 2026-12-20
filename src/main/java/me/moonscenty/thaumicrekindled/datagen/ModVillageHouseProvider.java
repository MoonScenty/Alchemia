package me.moonscenty.thaumicrekindled.datagen;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.google.common.hash.Hashing;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.village.ModProfessions;
import me.moonscenty.thaumicrekindled.village.VillageHouses;
import me.moonscenty.thaumicrekindled.village.VillageHouses.Kind;
import net.minecraft.SharedConstants;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.WallSide;

// original ComponentWizardTower and ComponentBankerHome, written out as village house templates; the desert
// kind swaps blocks as the original's desert villages did
public class ModVillageHouseProvider implements DataProvider {
    private final PackOutput output;

    public ModVillageHouseProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (Kind kind : Kind.values()) {
            writes.add(write(cache, VillageHouses.wizardTower(kind), wizardTower(kind)));
            for (boolean tall : new boolean[] {false, true}) {
                for (int table = 0; table < VillageHouses.TABLES; table++) {
                    writes.add(write(cache, VillageHouses.bankerHome(kind, tall, table), bankerHome(kind, tall, table)));
                }
            }
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Thaumic Rekindled village houses";
    }

    private CompletableFuture<?> write(CachedOutput cache, String name, House house) {
        return CompletableFuture.runAsync(() -> {
            try {
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                NbtIo.writeCompressed(house.save(), bytes);
                byte[] data = bytes.toByteArray();
                Path path = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                        .resolve(ThaumicRekindled.MODID).resolve("structure").resolve(name + ".nbt");
                cache.writeIfNeeded(path, data, Hashing.sha1().hashBytes(data));
            } catch (IOException failed) {
                throw new RuntimeException(failed);
            }
        });
    }

    private static House wizardTower(Kind kind) {
        // two empty columns to the east, so the wizard can stand outside as in the original
        House house = new House(kind, 8, 12, 6, 0);
        BlockState cobble = Blocks.COBBLESTONE.defaultBlockState();
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
        house.fill(2, 1, 2, 4, 11, 4, Blocks.AIR.defaultBlockState());
        house.fill(2, 0, 2, 4, 0, 4, planks);
        house.fill(2, 5, 2, 4, 5, 4, planks);
        house.fill(2, 10, 2, 4, 10, 4, planks);
        house.fill(1, 0, 2, 1, 11, 4, cobble);
        house.fill(2, 0, 1, 4, 11, 1, cobble);
        house.fill(5, 0, 2, 5, 11, 4, cobble);
        house.fill(2, 0, 5, 4, 11, 5, cobble);
        for (int y : new int[] {0, 5, 10}) {
            for (int x : new int[] {1, 5}) {
                for (int z : new int[] {1, 5}) {
                    house.set(x, y, z, cobble);
                }
            }
        }
        BlockState pane = Blocks.GLASS_PANE.defaultBlockState().setValue(CrossCollisionBlock.EAST, true)
                .setValue(CrossCollisionBlock.WEST, true);
        house.set(3, 7, 1, pane);
        house.set(3, 8, 1, pane);
        house.set(3, 7, 5, pane);
        house.set(3, 8, 5, pane);
        house.set(3, 2, 5, pane);
        house.set(3, 3, 5, pane);
        for (int y = 1; y <= 9; y++) {
            house.set(4, y, 3, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
        }
        house.set(4, 10, 3, Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.FACING, Direction.WEST)
                .setValue(TrapDoorBlock.OPEN, true));
        house.set(3, 5, 3, Blocks.GLOWSTONE.defaultBlockState());
        CompoundTag loot = new CompoundTag();
        loot.putString("id", "minecraft:chest");
        loot.putString("LootTable", ModChestLootProvider.WIZARD_TOWER.location().toString());
        house.set(2, 6, 2, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), loot);
        house.door(3, 1, 1);
        house.entrance(3, 0, 0);
        // original spawnVillagers(7, 1, 1): beside the tower, not in it
        house.villager(7, 1, 1, ModProfessions.WIZARD.getId().toString());
        return house;
    }

    private static House bankerHome(Kind kind, boolean tall, int table) {
        // the original's front step sits at z -1
        House house = new House(kind, 4, 6, 6, 1);
        BlockState log = Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState planks = Blocks.OAK_PLANKS.defaultBlockState();
        house.fill(1, 1, 1, 3, 5, 4, Blocks.AIR.defaultBlockState());
        house.fill(0, 0, 0, 3, 0, 4, Blocks.COBBLESTONE.defaultBlockState());
        house.fill(1, 0, 1, 2, 0, 3, Blocks.DIRT.defaultBlockState());
        int roof = tall ? 4 : 5;
        house.fill(1, roof, 1, 2, roof, 3, log);
        for (int[] at : new int[][] {{1, 0}, {2, 0}, {1, 4}, {2, 4}, {0, 1}, {0, 2}, {0, 3}, {3, 1}, {3, 2},
                {3, 3}}) {
            house.set(at[0], 4, at[1], log);
        }
        house.fill(0, 1, 0, 0, 3, 0, log);
        house.fill(3, 1, 0, 3, 3, 0, log);
        house.fill(0, 1, 4, 0, 3, 4, log);
        house.fill(3, 1, 4, 3, 3, 4, log);
        house.fill(0, 1, 1, 0, 3, 3, planks);
        house.fill(3, 1, 1, 3, 3, 3, planks);
        house.fill(1, 1, 0, 2, 3, 0, planks);
        house.fill(1, 1, 4, 2, 3, 4, planks);
        BlockState bars = Blocks.IRON_BARS.defaultBlockState().setValue(CrossCollisionBlock.NORTH, true)
                .setValue(CrossCollisionBlock.SOUTH, true);
        house.set(0, 2, 2, bars);
        house.set(3, 2, 2, bars);
        if (table > 0) {
            house.set(table, 1, 3, Blocks.COBBLESTONE_WALL.defaultBlockState().setValue(WallBlock.UP, true)
                    .setValue(WallBlock.SOUTH_WALL, WallSide.LOW));
            house.set(table, 2, 3, Blocks.STONE_PRESSURE_PLATE.defaultBlockState());
        }
        house.door(1, 1, 0);
        house.entrance(1, 0, -1);
        house.villager(1, 1, 2, ModProfessions.BANKER.getId().toString());
        return house;
    }

    private static final class House {
        private final Kind kind;
        private final int[] size;
        private final int shiftZ;
        private final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        private final Map<BlockPos, CompoundTag> data = new LinkedHashMap<>();
        private final ListTag entities = new ListTag();

        House(Kind kind, int x, int y, int z, int shiftZ) {
            this.kind = kind;
            this.size = new int[] {x, y, z};
            this.shiftZ = shiftZ;
        }

        void fill(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
            for (int x = x1; x <= x2; x++) {
                for (int y = y1; y <= y2; y++) {
                    for (int z = z1; z <= z2; z++) {
                        set(x, y, z, state);
                    }
                }
            }
        }

        void set(int x, int y, int z, BlockState state) {
            BlockPos at = new BlockPos(x, y, z + shiftZ);
            blocks.put(at, styled(state));
            data.remove(at);
        }

        void set(int x, int y, int z, BlockState state, CompoundTag tag) {
            set(x, y, z, state);
            data.put(new BlockPos(x, y, z + shiftZ), tag);
        }

        void door(int x, int y, int z) {
            BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.SOUTH);
            set(x, y, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            set(x, y + 1, z, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        }

        // where the street joins on; it leaves the original's stone step up to the door
        void entrance(int x, int y, int z) {
            CompoundTag jigsaw = new CompoundTag();
            jigsaw.putString("id", "minecraft:jigsaw");
            jigsaw.putString("name", "minecraft:building_entrance");
            jigsaw.putString("target", "minecraft:building_entrance");
            jigsaw.putString("pool", "minecraft:village/" + kind.id() + "/streets");
            jigsaw.putString("joint", "aligned");
            BlockState step = styled(Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,
                    Direction.SOUTH));
            jigsaw.putString("final_state", BlockStateParser.serialize(step));
            set(x, y, z, Blocks.JIGSAW.defaultBlockState().setValue(JigsawBlock.ORIENTATION, FrontAndTop.NORTH_UP),
                    jigsaw);
        }

        void villager(int x, int y, int z, String profession) {
            CompoundTag villager = new CompoundTag();
            villager.putString("id", "minecraft:villager");
            CompoundTag info = new CompoundTag();
            info.putString("type", "minecraft:" + (kind == Kind.SNOWY ? "snow" : kind.id()));
            info.putString("profession", profession);
            info.putInt("level", 1);
            villager.put("VillagerData", info);
            // a profession with no workplace is kept only once it has traded
            villager.putInt("Xp", 1);
            CompoundTag entity = new CompoundTag();
            ListTag pos = new ListTag();
            pos.add(DoubleTag.valueOf(x + 0.5));
            pos.add(DoubleTag.valueOf(y));
            pos.add(DoubleTag.valueOf(z + shiftZ + 0.5));
            entity.put("pos", pos);
            entity.put("blockPos", ints(x, y, z + shiftZ));
            entity.put("nbt", villager);
            entities.add(entity);
        }

        // original Village.func_151558_b and func_151557_c: the desert swaps
        private BlockState styled(BlockState state) {
            if (kind != Kind.DESERT) {
                return state;
            }
            if (state.is(Blocks.COBBLESTONE) || state.is(Blocks.OAK_LOG)) {
                return Blocks.SANDSTONE.defaultBlockState();
            }
            if (state.is(Blocks.OAK_PLANKS)) {
                return Blocks.CUT_SANDSTONE.defaultBlockState();
            }
            if (state.is(Blocks.STONE_STAIRS)) {
                return Blocks.SANDSTONE_STAIRS.withPropertiesOf(state);
            }
            return state;
        }

        CompoundTag save() {
            List<BlockState> palette = new ArrayList<>();
            ListTag placed = new ListTag();
            blocks.forEach((at, state) -> {
                int index = palette.indexOf(state);
                if (index < 0) {
                    index = palette.size();
                    palette.add(state);
                }
                CompoundTag block = new CompoundTag();
                block.put("pos", ints(at.getX(), at.getY(), at.getZ()));
                block.putInt("state", index);
                if (data.containsKey(at)) {
                    block.put("nbt", data.get(at));
                }
                placed.add(block);
            });
            ListTag states = new ListTag();
            palette.forEach(state -> states.add(NbtUtils.writeBlockState(state)));
            CompoundTag root = new CompoundTag();
            root.put("size", ints(size[0], size[1], size[2]));
            root.put("palette", states);
            root.put("blocks", placed);
            root.put("entities", entities);
            root.putInt("DataVersion", SharedConstants.getCurrentVersion().getDataVersion().getVersion());
            return root;
        }

        private static ListTag ints(int x, int y, int z) {
            ListTag list = new ListTag();
            list.add(IntTag.valueOf(x));
            list.add(IntTag.valueOf(y));
            list.add(IntTag.valueOf(z));
            return list;
        }
    }
}
