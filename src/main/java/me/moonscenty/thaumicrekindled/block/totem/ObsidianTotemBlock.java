package me.moonscenty.thaumicrekindled.block.totem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

// original BlockCosmeticSolid 0: the sides show a plain base, a shaded one under more totem,
// and a carved face on the top of a stack, the face chosen by position
public class ObsidianTotemBlock extends Block {
    public static final int BASE = 0;
    public static final int SHADED = 1;
    // carved forms run on from here, one for each sum of the coordinates' remainders by four, -9 to 9
    public static final int CARVED = 2;
    public static final int CARVINGS = 19;
    public static final IntegerProperty FORM = IntegerProperty.create("form", 0, CARVED + CARVINGS - 1);

    public ObsidianTotemBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FORM, BASE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORM);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return fitted(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level,
            BlockPos pos, BlockPos otherPos) {
        return side.getAxis() == Direction.Axis.Y ? fitted(level, pos, state) : state;
    }

    // set by other means than a player's hand, as by a command
    @Override
    protected void onPlace(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, BlockState old,
            boolean moved) {
        BlockState fitted = fitted(level, pos, state);
        if (fitted != state) {
            level.setBlock(pos, fitted, UPDATE_CLIENTS);
        }
    }

    public static BlockState fitted(LevelReader level, BlockPos pos, BlockState state) {
        int form;
        if (level.getBlockState(pos.above()).getBlock() instanceof ObsidianTotemBlock) {
            form = SHADED;
        } else if (level.getBlockState(pos.below()).getBlock() instanceof ObsidianTotemBlock) {
            form = CARVED + carving(pos) + 9;
        } else {
            form = BASE;
        }
        return state.setValue(FORM, form);
    }

    // Java remainders, as the original
    public static int carving(BlockPos pos) {
        return pos.getX() % 4 + pos.getZ() % 4 + pos.getY() % 4;
    }

    // which of the four carved faces a side shows; sides numbered as the original's 2 to 5
    public static int face(int carving, Direction side) {
        int number = switch (side) {
            case NORTH -> 2;
            case SOUTH -> 3;
            case WEST -> 4;
            default -> 5;
        };
        return Math.abs((number + carving) % 4);
    }
}
