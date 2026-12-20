package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.AlchemicalFurnaceBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.phys.BlockHitResult;

public class AlchemicalFurnaceBlock extends BaseEntityBlock {
    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return net.minecraft.world.inventory.AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    // original shows al_furnace_top_filled while it holds anything
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");
    public static final MapCodec<AlchemicalFurnaceBlock> CODEC = simpleCodec(AlchemicalFurnaceBlock::new);

    public AlchemicalFurnaceBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false).setValue(FILLED, false));
    }

    @Override
    protected MapCodec<AlchemicalFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, FILLED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AlchemicalFurnaceBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof AlchemicalFurnaceBlockEntity smelter)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.openMenu(smelter, buffer -> buffer.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // original BlockStoneDevice: smoke and flame out of all four sides
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) {
            return;
        }
        double y = pos.getY() + 0.2 + random.nextFloat() * 5.0F / 16.0F;
        double across = random.nextFloat() * 0.5F - 0.25F;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            double x = pos.getX() + 0.5 + side.getStepX() * 0.52 + side.getStepZ() * across;
            double z = pos.getZ() + 0.5 + side.getStepZ() * 0.52 + side.getStepX() * across;
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock())
                && level.getBlockEntity(pos) instanceof AlchemicalFurnaceBlockEntity smelter) {
            smelter.spill();
            Containers.dropContents(level, pos, smelter.contents());
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.ALCHEMICAL_FURNACE.get(),
                        AlchemicalFurnaceBlockEntity::tick);
    }
}
