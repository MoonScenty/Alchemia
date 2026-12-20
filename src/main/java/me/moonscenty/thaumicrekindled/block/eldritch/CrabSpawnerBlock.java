package me.moonscenty.thaumicrekindled.block.eldritch;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CrabSpawnerBlock extends BaseEntityBlock {
    public static final MapCodec<CrabSpawnerBlock> CODEC = simpleCodec(CrabSpawnerBlock::new);

    public CrabSpawnerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<CrabSpawnerBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrabSpawnerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.CRAB_SPAWNER.get(), CrabSpawnerBlockEntity::tick);
    }

    // original getExpDrop: six to ten
    @Override
    public int getExpDrop(BlockState state, LevelAccessor level, BlockPos pos, BlockEntity blockEntity,
            Entity breaker, ItemStack tool) {
        return 6 + level.getRandom().nextInt(5);
    }
}
