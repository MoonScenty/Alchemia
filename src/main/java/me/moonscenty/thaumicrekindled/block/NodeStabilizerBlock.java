package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.NodeStabilizerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NodeStabilizerBlock extends BaseEntityBlock {
    public static final MapCodec<NodeStabilizerBlock> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder
            .mapCodec(instance -> instance.group(propertiesCodec(),
                    com.mojang.serialization.Codec.INT.fieldOf("lock").forGetter(NodeStabilizerBlock::lock))
                    .apply(instance, NodeStabilizerBlock::new));

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 12, 16);

    // original nodeLock: 1 keeps the node from being drained, 2 also lets it drain lesser nodes
    private final int lock;

    public NodeStabilizerBlock(Properties properties, int lock) {
        super(properties);
        this.lock = lock;
    }

    public int lock() {
        return lock;
    }

    @Override
    protected MapCodec<NodeStabilizerBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NodeStabilizerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.NODE_STABILIZER.get(), NodeStabilizerBlockEntity::tick);
    }
}
