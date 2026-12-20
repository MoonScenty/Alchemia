package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.LevitatorBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

// original BlockLifter
public class LevitatorBlock extends BaseEntityBlock {
    public static final MapCodec<LevitatorBlock> CODEC = simpleCodec(LevitatorBlock::new);
    public static final BooleanProperty ENABLED = BlockStateProperties.ENABLED;

    public LevitatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ENABLED, true));
    }

    @Override
    protected MapCodec<LevitatorBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ENABLED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(ENABLED,
                !LevitatorBlockEntity.powered(context.getLevel(), context.getClickedPos()));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        LevitatorBlockEntity.recountBelow(level, pos);
        super.onPlace(state, level, pos, old, moving);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
        if (!state.is(now.getBlock())) {
            LevitatorBlockEntity.recountBelow(level, pos);
        }
        super.onRemove(state, level, pos, now, moving);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block from, BlockPos fromPos,
            boolean moving) {
        boolean enabled = !LevitatorBlockEntity.powered(level, pos);
        if (enabled != state.getValue(ENABLED)) {
            level.setBlock(pos, state.setValue(ENABLED, enabled), Block.UPDATE_ALL);
            LevitatorBlockEntity.recountBelow(level, pos);
        }
        super.neighborChanged(state, level, pos, from, fromPos, moving);
    }

    // original: redstone joins only at the sides
    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos,
            @org.jetbrains.annotations.Nullable Direction direction) {
        return direction != null && direction.getAxis().isHorizontal();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(ENABLED) && level.getBlockEntity(pos) instanceof LevitatorBlockEntity levitator
                && levitator.reach() > 0) {
            me.moonscenty.thaumicrekindled.client.CrystalSparks.sparkle((net.minecraft.client.multiplayer.ClientLevel) level,
                    pos.getX() + 0.2 + random.nextFloat() * 0.6, pos.getY() + 1,
                    pos.getZ() + 0.2 + random.nextFloat() * 0.6, 1.0F, 3, -0.3F);
        }
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LevitatorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.LEVITATOR.get(), LevitatorBlockEntity::tick);
    }
}
