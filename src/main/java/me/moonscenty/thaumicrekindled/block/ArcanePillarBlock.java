package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.InfusionMatrixBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class ArcanePillarBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    public static final MapCodec<ArcanePillarBlock> CODEC = simpleCodec(ArcanePillarBlock::new);

    // matrix is two above the foot or one above the head; either half may be broken
    private static final Vec3i[] MATRICES = {
            new Vec3i(1, 2, 1), new Vec3i(1, 2, -1), new Vec3i(-1, 2, 1), new Vec3i(-1, 2, -1),
            new Vec3i(1, 1, 1), new Vec3i(1, 1, -1), new Vec3i(-1, 1, 1), new Vec3i(-1, 1, -1)};

    // original: the lower half was arcane stone bricks, the upper half arcane stone
    public static final BooleanProperty TOP = BooleanProperty.create("top");
    // original TileInfusionPillar.orientation, as quarter turns
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty TURN =
            net.minecraft.world.level.block.state.properties.IntegerProperty.create("turn", 0, 3);

    public ArcanePillarBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TOP, false).setValue(TURN, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TOP, TURN);
    }

    @Override
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(TOP) ? null
                : new me.moonscenty.thaumicrekindled.block.entity.ArcanePillarBlockEntity(pos, state);
    }

    @Override
    protected MapCodec<ArcanePillarBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())) {
            // original onNeighborBlockChange: the other half comes down with it
            BlockPos other = state.getValue(TOP) ? pos.below() : pos.above();
            BlockState there = level.getBlockState(other);
            if (there.is(this) && there.getValue(TOP) != state.getValue(TOP)) {
                level.destroyBlock(other, true);
            }
            for (Vec3i where : MATRICES) {
                if (level.getBlockEntity(pos.offset(where)) instanceof InfusionMatrixBlockEntity matrix
                        && matrix.awake()) {
                    matrix.sleep(level);
                }
            }
        }
        super.onRemove(state, level, pos, replacement, moving);
    }
}
