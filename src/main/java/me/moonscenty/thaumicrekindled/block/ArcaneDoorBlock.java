package me.moonscenty.thaumicrekindled.block;

import java.util.function.BiConsumer;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.OwnedBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import java.util.UUID;

public class ArcaneDoorBlock extends DoorBlock implements EntityBlock {
    public static final float UNWARDED = 15.0F;

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return Warding.destroyProgress(state, player, pos, UNWARDED);
    }

    @Override
    protected java.util.List<ItemStack> getDrops(BlockState state,
            net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        return state.getValue(HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER
                ? Warding.drops(this) : java.util.List.of();
    }

    public static final MapCodec<ArcaneDoorBlock> CODEC = simpleCodec(ArcaneDoorBlock::new);

    public ArcaneDoorBlock(Properties properties) {
        super(BlockSetType.IRON, properties);
    }

    @Override
    public MapCodec<? extends DoorBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OwnedBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(OPEN, false).setValue(POWERED, false);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        Warding.claim(level, pos, placer);
        Warding.claim(level, pos.above(), placer);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        OwnedBlockEntity owned = Warding.owned(level, pos);
        if (owned == null || !owned.canUse(player)) {
            player.sendSystemMessage(Component.translatable("message.thaumicrekindled.door_refuses"));
            level.playSound(null, pos, ModSounds.DOOR_FAIL.get(), SoundSource.BLOCKS, 0.66F, 1.0F);
            return InteractionResult.CONSUME;
        }
        swing(level, pos, state, !state.getValue(OPEN), player);
        return InteractionResult.CONSUME;
    }

    // original: no redstone, only a pressure plate of the owner's or of someone the door lets in
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour,
            BlockPos neighbourPos, boolean moved) {
        if (!(neighbour instanceof ArcanePressurePlateBlock)) {
            return;
        }
        OwnedBlockEntity owned = Warding.owned(level, pos);
        if (owned == null) {
            return;
        }
        int open = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos at = pos.relative(side);
            BlockState plate = level.getBlockState(at);
            OwnedBlockEntity plateOwner = Warding.owned(level, at);
            if (!(plate.getBlock() instanceof ArcanePressurePlateBlock) || plateOwner == null
                    || !sharedBy(owned, plateOwner.owner())) {
                continue;
            }
            if (plate.getValue(ArcanePressurePlateBlock.PRESSED)) {
                open = 1;
                break;
            }
            open = -1;
        }
        if (open != 0 && state.getValue(OPEN) != (open == 1)) {
            swing(level, pos, state, open == 1, null);
        }
    }

    // original also looked the door's users up in the plate's list, where its prefixed names never matched
    private static boolean sharedBy(OwnedBlockEntity door, @Nullable UUID plateOwner) {
        if (plateOwner == null) {
            return false;
        }
        for (UUID user : door.users()) {
            if (user.equals(plateOwner)) {
                return true;
            }
        }
        return false;
    }

    private void swing(Level level, BlockPos pos, BlockState state, boolean open, @Nullable Entity by) {
        level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        level.playSound(null, pos, level.random.nextBoolean() ? SoundEvents.WOODEN_DOOR_OPEN
                : SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, level.random.nextFloat() * 0.1F + 0.9F);
        level.gameEvent(by, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }

    @Override
    public boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
        return false;
    }

    @Override
    protected void onExplosionHit(BlockState state, Level level, BlockPos pos, Explosion explosion,
            BiConsumer<ItemStack, BlockPos> drops) {
    }
}
