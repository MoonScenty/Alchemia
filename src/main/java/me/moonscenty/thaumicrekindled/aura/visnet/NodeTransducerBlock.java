package me.moonscenty.thaumicrekindled.aura.visnet;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

// TC4 BlockStoneDevice, metadata 11
public class NodeTransducerBlock extends BaseEntityBlock {
    public static final MapCodec<NodeTransducerBlock> CODEC = simpleCodec(NodeTransducerBlock::new);

    public NodeTransducerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<NodeTransducerBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from,
            boolean moving) {
        if (level.getBlockEntity(pos) instanceof NodeTransducerBlockEntity transducer) {
            transducer.checkStatus();
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NodeTransducerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.NODE_TRANSDUCER.get(), NodeTransducerBlockEntity::tick);
    }
}
