package me.moonscenty.alchemia.block.eldritch;

import com.mojang.serialization.MapCodec;

import me.moonscenty.alchemia.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RunedStoneBlock extends BaseEntityBlock {
    public static final MapCodec<RunedStoneBlock> CODEC = simpleCodec(RunedStoneBlock::new);

    public RunedStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<RunedStoneBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RunedStoneBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.RUNED_STONE.get(), RunedStoneBlockEntity::tick);
    }

    @Override
    protected void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool,
            boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, tool, dropExperience);
        if (dropExperience) {
            tryDropExperience(level, pos, tool, UniformInt.of(1, 4));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int x = pos.getX() + random.nextInt(2) - random.nextInt(2);
        int y = pos.getY() + random.nextInt(2) - random.nextInt(2);
        int z = pos.getZ() + random.nextInt(2) - random.nextInt(2);
        if (level.isEmptyBlock(new BlockPos(x, y, z))) {
            me.moonscenty.alchemia.client.EldritchEffects.rune(level, x + random.nextFloat(), y + random.nextFloat(), z + random.nextFloat(),
                    0.5F + random.nextFloat() * 0.5F, random.nextFloat() * 0.3F, 0.9F + random.nextFloat() * 0.1F,
                    16 + random.nextInt(4));
        }
    }
}
