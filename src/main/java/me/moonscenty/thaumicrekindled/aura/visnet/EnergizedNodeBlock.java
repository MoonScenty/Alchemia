package me.moonscenty.thaumicrekindled.aura.visnet;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.NodeStabilizerBlockEntity;
import me.moonscenty.thaumicrekindled.block.taint.FluxGasBlock;
import me.moonscenty.thaumicrekindled.block.taint.FluxGooBlock;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// TC4 BlockAiry, metadata 5
public class EnergizedNodeBlock extends BaseEntityBlock {
    public static final MapCodec<EnergizedNodeBlock> CODEC = simpleCodec(EnergizedNodeBlock::new);
    private static final VoxelShape SHAPE = Block.box(4.8, 4.8, 4.8, 11.2, 11.2, 11.2);

    public EnergizedNodeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<EnergizedNodeBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    // original: it holds only between an unpowered stabilizer and a transducer
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from,
            boolean moving) {
        if (!held(level, pos)) {
            explodify(level, pos);
        }
    }

    static boolean held(Level level, BlockPos pos) {
        return !level.hasNeighborSignal(pos.below())
                && level.getBlockEntity(pos.below()) instanceof NodeStabilizerBlockEntity
                && level.getBlockEntity(pos.above()) instanceof NodeTransducerBlockEntity;
    }

    public static void explodify(Level level, BlockPos pos) {
        if (level.isClientSide) {
            return;
        }
        level.removeBlock(pos, false);
        // original's explosion hurts but breaks no blocks
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3.0F, false,
                Level.ExplosionInteraction.NONE);
        RandomSource random = level.random;
        for (int i = 0; i < 50; i++) {
            BlockPos at = pos.offset(random.nextInt(8) - random.nextInt(8), random.nextInt(8) - random.nextInt(8),
                    random.nextInt(8) - random.nextInt(8));
            if (level.isEmptyBlock(at)) {
                level.setBlock(at, at.getY() < pos.getY()
                        ? FluxGooBlock.of(ModBlocks.FLUX_GOO.get(), FluxGooBlock.FULL)
                        : FluxGasBlock.of(ModBlocks.FLUX_GAS.get(), FluxGasBlock.FULL), Block.UPDATE_ALL);
            }
        }
    }

    @Override
    public void initializeClient(
            java.util.function.Consumer<net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions> consumer) {
        consumer.accept(me.moonscenty.thaumicrekindled.client.NodeEffects.BLOCK);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergizedNodeBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.ENERGIZED_NODE.get(), EnergizedNodeBlockEntity::tick);
    }
}
