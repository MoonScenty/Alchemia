package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.BarrierStoneBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.phys.AABB;

public class BarrierStoneBlock extends BaseEntityBlock {
    public static final MapCodec<BarrierStoneBlock> CODEC = simpleCodec(BarrierStoneBlock::new);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;


    public BarrierStoneBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos from,
            boolean moving) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_ALL);
        }
    }

    public static boolean warding(BlockGetter level, BlockPos ward) {
        for (int down = 1; down <= 2; down++) {
            BlockState below = level.getBlockState(ward.below(down));
            if (below.is(ModBlocks.BARRIER_STONE.get())) {
                return !below.getValue(POWERED);
            }
        }
        return false;
    }




    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BarrierStoneBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.BARRIER_STONE.get(), BarrierStoneBlockEntity::serverTick);
    }

    // original BlockCosmeticSolid meta 3: blue runes when powered, red when the way up is shut,
    // purple beside the first creature it would push
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double x = pos.getX() + 0.5;
        double z = pos.getZ() + 0.5;
        if (state.getValue(POWERED)) {
            for (int i = 0; i < me.moonscenty.thaumicrekindled.client.particle.ParticleBudget.scale(2); i++) {
                me.moonscenty.thaumicrekindled.client.EldritchEffects.rune(level, x, pos.getY() + 1.2, z,
                        0.2F + random.nextFloat() * 0.4F, random.nextFloat() * 0.3F, 0.8F + random.nextFloat() * 0.2F,
                        20, -0.02F);
            }
        } else if (blocked(level, pos.above())) {
            for (int i = 0; i < me.moonscenty.thaumicrekindled.client.particle.ParticleBudget.scale(3); i++) {
                me.moonscenty.thaumicrekindled.client.EldritchEffects.rune(level, x, pos.getY() + 1.2, z,
                        0.9F + random.nextFloat() * 0.1F, random.nextFloat() * 0.3F, random.nextFloat() * 0.3F,
                        24, -0.02F);
            }
        } else {
            for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(1.0),
                    living -> !(living instanceof Player))) {
                me.moonscenty.thaumicrekindled.client.EldritchEffects.rune(level, x,
                        pos.getY() + 1.1 + random.nextFloat() * Math.max(0.8F, living.getEyeHeight()), z,
                        0.6F + random.nextFloat() * 0.4F, 0.0F, 0.3F + random.nextFloat() * 0.7F, 20, 0.0F);
                break;
            }
        }
    }

    // original: only the block right above counts, and only if it stops movement
    private static boolean blocked(Level level, BlockPos at) {
        BlockState there = level.getBlockState(at);
        return !there.is(ModBlocks.WARDING_AURA.get()) && there.blocksMotion();
    }
}
