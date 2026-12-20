package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.EssentiaReservoirBlockEntity;
import me.moonscenty.thaumicrekindled.block.taint.FluxGasBlock;
import me.moonscenty.thaumicrekindled.block.taint.FluxGooBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;

public class EssentiaReservoirBlock extends BaseEntityBlock {
    public static final MapCodec<EssentiaReservoirBlock> CODEC = simpleCodec(EssentiaReservoirBlock::new);
    // the one face tubes reach it through
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public EssentiaReservoirBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.DOWN));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite());
    }

    // original wand click: the face opposite the one struck, or that face itself when sneaking
    public static void turn(Level level, BlockPos pos, BlockState state, Direction struck, boolean sneaking) {
        level.setBlockAndUpdate(pos, state.setValue(FACING, sneaking ? struck : struck.getOpposite()));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof EssentiaReservoirBlockEntity reservoir)) {
            return 0;
        }
        int held = reservoir.total();
        return Mth.floor(held / (float) EssentiaReservoirBlockEntity.CAPACITY * 14.0F) + (held > 0 ? 1 : 0);
    }

    // original: whatever was inside bursts out as flux, one block per sixteen held
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof EssentiaReservoirBlockEntity reservoir) {
            burst(level, pos, reservoir.total() / 16);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    private static void burst(Level level, BlockPos pos, int size) {
        if (size <= 0) {
            return;
        }
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.0F, false,
                Level.ExplosionInteraction.NONE);
        RandomSource random = level.random;
        int placed = 0;
        for (int i = 0; i < 50; i++) {
            BlockPos at = pos.offset(random.nextInt(5) - random.nextInt(5), random.nextInt(5) - random.nextInt(5),
                    random.nextInt(5) - random.nextInt(5));
            if (level.isEmptyBlock(at)) {
                level.setBlock(at, at.getY() < pos.getY()
                        ? FluxGooBlock.of(ModBlocks.FLUX_GOO.get(), FluxGooBlock.FULL)
                        : FluxGasBlock.of(ModBlocks.FLUX_GAS.get(), FluxGasBlock.FULL), Block.UPDATE_ALL);
                if (placed++ >= size) {
                    break;
                }
            }
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EssentiaReservoirBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.ESSENTIA_RESERVOIR.get(), level.isClientSide
                ? EssentiaReservoirBlockEntity::clientTick : EssentiaReservoirBlockEntity::serverTick);
    }
}
