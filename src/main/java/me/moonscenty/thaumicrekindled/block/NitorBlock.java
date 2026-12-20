package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.NitorBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NitorBlock extends BaseEntityBlock implements FluidProof {
    public static final MapCodec<NitorBlock> CODEC =
            simpleCodec(NitorBlock::new);

    private static final VoxelShape SHAPE = Block.box(5.0, 5.0, 5.0, 11.0, 11.0, 11.0);

    public NitorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    // original BlockAiry.randomDisplayTick: a white glint drifting off the flame
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource random) {
        if (level instanceof net.minecraft.client.multiplayer.ClientLevel client) {
            me.moonscenty.thaumicrekindled.client.CrystalSparks.drift(client, pos.getX() + 0.5, pos.getY() + 0.5,
                    pos.getZ() + 0.5, pos.getX() + 0.5 + (random.nextFloat() - random.nextFloat()) / 3.0F,
                    pos.getY() + 0.5 + (random.nextFloat() - random.nextFloat()) / 3.0F,
                    pos.getZ() + 0.5 + (random.nextFloat() - random.nextFloat()) / 3.0F, 1.0F, 6, 3, 0.05F);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NitorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide
                ? createTickerHelper(type, ModBlockEntities.NITOR.get(), NitorBlockEntity::tick)
                : null;
    }


    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState beside, Direction side) {
        return beside.is(this) || super.skipRendering(state, beside, side);
    }
}
