package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.FocalManipulatorBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FocalManipulatorBlock extends BaseEntityBlock {
    public static final MapCodec<FocalManipulatorBlock> CODEC = simpleCodec(FocalManipulatorBlock::new);

    public FocalManipulatorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FocalManipulatorBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FocalManipulatorBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide
                ? createTickerHelper(type, ModBlockEntities.FOCAL_MANIPULATOR.get(),
                        (at, pos, here, bench) -> {
                            if (bench.working() != null) {
                                me.moonscenty.thaumicrekindled.client.DeviceEffects.focalWork(at, pos);
                            }
                        })
                : createTickerHelper(type, ModBlockEntities.FOCAL_MANIPULATOR.get(),
                        FocalManipulatorBlockEntity::serverTick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FocalManipulatorBlockEntity bench)) {
            return InteractionResult.PASS;
        }
        // original: only with focal manipulation known; otherwise a red line in chat
        if (!me.moonscenty.thaumicrekindled.player.PlayerKnowledge.of(player)
                .hasResearch(me.moonscenty.thaumicrekindled.ThaumicRekindled.id("focal_manipulation"))) {
            if (!level.isClientSide) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("gui.thaumicrekindled.research_missing")
                        .withStyle(net.minecraft.ChatFormatting.RED));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            player.openMenu(bench, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        net.minecraft.world.Containers.dropContentsOnDestroy(state, replacement, level, pos);
        super.onRemove(state, level, pos, replacement, moving);
    }
}
