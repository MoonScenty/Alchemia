package me.moonscenty.thaumicrekindled.block;

import net.minecraft.core.Direction;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.block.entity.FilterTubeBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class FilterTubeBlock extends TubeBlock {
    public static final MapCodec<FilterTubeBlock> CODEC = simpleCodec(FilterTubeBlock::new);

    public FilterTubeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<FilterTubeBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FilterTubeBlockEntity(pos, state);
    }

    // original BlockTube meta 3: a written jar label sets it, crouching takes the label back off blank
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FilterTubeBlockEntity filter)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (player.isShiftKeyDown() && filter.only().isPresent()) {
            clear(level, pos, filter, hit);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        Holder<Aspect> written = stack.is(ModItems.JAR_LABEL.get()) ? stack.get(ModDataComponents.ESSENTIA.get()) : null;
        if (written == null || filter.only().isPresent()) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide) {
            filter.only(written);
            stack.consume(1, player);
            level.playSound(null, pos, ModSounds.PAGE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!player.isShiftKeyDown() || !(level.getBlockEntity(pos) instanceof FilterTubeBlockEntity filter)
                || filter.only().isEmpty()) {
            return InteractionResult.PASS;
        }
        clear(level, pos, filter, hit);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void clear(Level level, BlockPos pos, FilterTubeBlockEntity filter, BlockHitResult hit) {
        if (level.isClientSide) {
            return;
        }
        filter.only(null);
        level.playSound(null, pos, ModSounds.PAGE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        Direction face = hit.getDirection();
        level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level,
                pos.getX() + 0.5 + face.getStepX() / 3.0, pos.getY() + 0.5, pos.getZ() + 0.5 + face.getStepZ() / 3.0,
                new ItemStack(ModItems.JAR_LABEL.get())));
    }
}
