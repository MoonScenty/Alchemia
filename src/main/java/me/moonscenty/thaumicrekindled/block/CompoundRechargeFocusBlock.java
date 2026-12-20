package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

// original: sits on a recharge pedestal and lets it draw compound vis, and hands clicks down to it
public class CompoundRechargeFocusBlock extends Block {
    public static final MapCodec<CompoundRechargeFocusBlock> CODEC = simpleCodec(CompoundRechargeFocusBlock::new);
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 7.0, 15.0);

    public CompoundRechargeFocusBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        BlockState below = level.getBlockState(pos.below());
        if (!(below.getBlock() instanceof RechargePedestalBlock)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return below.useItemOn(stack, level, player, hand, hit.withPosition(pos.below()));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        BlockState below = level.getBlockState(pos.below());
        if (!(below.getBlock() instanceof RechargePedestalBlock)) {
            return InteractionResult.PASS;
        }
        return below.useWithoutItem(level, player, hit.withPosition(pos.below()));
    }
}
