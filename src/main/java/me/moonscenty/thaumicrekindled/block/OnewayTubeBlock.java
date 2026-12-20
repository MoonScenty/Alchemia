package me.moonscenty.thaumicrekindled.block;

import me.moonscenty.thaumicrekindled.essentia.EssentiaTransport;
import me.moonscenty.thaumicrekindled.block.entity.TubeBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

public class OnewayTubeBlock extends TubeBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public static final MapCodec<OnewayTubeBlock> CODEC = simpleCodec(OnewayTubeBlock::new);

    public OnewayTubeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<OnewayTubeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    protected boolean turns() {
        return true;
    }

    // original: on to the next side, by the original's order, that has something to let out into
    @Override
    protected void turn(Level level, BlockPos pos, BlockState state) {
        int a = state.getValue(FACING).getOpposite().ordinal();
        while (++a < 20) {
            Direction out = Direction.from3DDataValue(a % 6).getOpposite();
            if (level.getBlockEntity(pos.relative(out)) instanceof EssentiaTransport
                    && level.getBlockEntity(pos) instanceof TubeBlockEntity tube && tube.connectable(out)) {
                level.setBlock(pos, state.setValue(FACING, out), Block.UPDATE_ALL);
                return;
            }
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // original BlockTubeItem: it lets out into the block it was placed against
        return super.getStateForPlacement(context).setValue(FACING, context.getClickedFace().getOpposite());
    }
}
