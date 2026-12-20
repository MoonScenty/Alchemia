package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.block.entity.FurnaceNozzleBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// original BlockArcaneFurnace metas 1..10: 1 + x + 3z in the layer, 10 where the iron bars were
public class FurnaceShellBlock extends Block implements EntityBlock {
    public static final MapCodec<FurnaceShellBlock> CODEC = simpleCodec(FurnaceShellBlock::new);
    public static final IntegerProperty CELL = IntegerProperty.create("cell", 1, 10);
    public static final int BARS = 10;

    public FurnaceShellBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CELL, 1));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CELL);
    }

    // original createTileEntity: the edge middles and the floor middle become nozzles
    public static boolean nozzle(int cell) {
        return cell == 2 || cell == 4 || cell == 5 || cell == 6 || cell == 8;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return nozzle(state.getValue(CELL)) ? new FurnaceNozzleBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide || type != ModBlockEntities.FURNACE_NOZZLE.get() ? null
                : (at, pos, here, nozzle) -> FurnaceNozzleBlockEntity.tick(at, pos, here, (FurnaceNozzleBlockEntity) nozzle);
    }

    // original getItemDropped
    public static BlockState original(int cell) {
        if (cell == BARS) {
            return Blocks.IRON_BARS.defaultBlockState();
        }
        return cell % 2 != 0 && cell != 5 ? Blocks.NETHER_BRICKS.defaultBlockState()
                : Blocks.OBSIDIAN.defaultBlockState();
    }

    // the cell number, 0 for the heart, -1 for anything else
    public static int cellAt(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof FurnaceShellBlock) {
            return state.getValue(CELL);
        }
        return state.is(ModBlocks.INFERNAL_FURNACE.get()) ? 0 : -1;
    }

    public static Direction heartSide(BlockGetter level, BlockPos pos) {
        for (Direction side : new Direction[] {Direction.WEST, Direction.EAST, Direction.NORTH}) {
            if (cellAt(level, pos.relative(side)) == 0) {
                return side;
            }
        }
        return Direction.SOUTH;
    }

    // original addCollisionBoxesToList: the bars cell only blocks the half against the heart
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        if (state.getValue(CELL) != BARS) {
            return Shapes.block();
        }
        return switch (heartSide(level, pos)) {
            case WEST -> Block.box(0, 0, 0, 8, 16, 16);
            case EAST -> Block.box(8, 0, 0, 16, 16, 16);
            case NORTH -> Block.box(0, 0, 0, 16, 16, 8);
            default -> Block.box(0, 0, 8, 16, 16, 16);
        };
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && !replacement.is(Blocks.OBSIDIAN)
                && !replacement.is(Blocks.NETHER_BRICKS) && !replacement.is(Blocks.IRON_BARS)) {
            for (BlockPos at : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                BlockState there = level.getBlockState(at);
                if (there.is(ModBlocks.INFERNAL_FURNACE.get())) {
                    InfernalFurnaceBlock.undo(level, at.immutable(), there, false);
                    break;
                }
            }
        }
        super.onRemove(state, level, pos, replacement, moving);
    }
}
