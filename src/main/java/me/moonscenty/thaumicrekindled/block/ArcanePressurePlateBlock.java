package me.moonscenty.thaumicrekindled.block;

import java.util.function.BiConsumer;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.OwnedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ArcanePressurePlateBlock extends Block implements EntityBlock {
    public static final float UNWARDED = 2.0F;

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return Warding.destroyProgress(state, player, pos, UNWARDED);
    }

    @Override
    protected java.util.List<ItemStack> getDrops(BlockState state,
            net.minecraft.world.level.storage.loot.LootParams.Builder params) {
        return Warding.drops(this);
    }

    public static final MapCodec<ArcanePressurePlateBlock> CODEC = simpleCodec(ArcanePressurePlateBlock::new);
    public static final BooleanProperty PRESSED = BlockStateProperties.POWERED;
    // 0 everything, 1 everything but its people, 2 only its people
    public static final IntegerProperty SETTING = IntegerProperty.create("setting", 0, 2);
    private static final VoxelShape UP = Block.box(1.0, 0.0, 1.0, 15.0, 1.0, 15.0);
    private static final VoxelShape DOWN = Block.box(1.0, 0.0, 1.0, 15.0, 0.5, 15.0);
    private static final int TICK_RATE = 20;

    public ArcanePressurePlateBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PRESSED, false).setValue(SETTING, 0));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PRESSED, SETTING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OwnedBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(PRESSED) ? DOWN : UP;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
            ItemStack stack) {
        Warding.claim(level, pos, placer);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        OwnedBlockEntity owned = Warding.owned(level, pos);
        if (owned != null && owned.canGrant(player)) {
            int setting = (state.getValue(SETTING) + 1) % 3;
            level.setBlock(pos, state.setValue(SETTING, setting), Block.UPDATE_ALL);
            player.sendSystemMessage(Component.translatable("message.thaumicrekindled.plate_setting." + setting));
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5,
                    SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.1F, 0.9F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && !state.getValue(PRESSED)) {
            check(level, pos, state);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(PRESSED)) {
            check(level, pos, state);
        }
    }

    private void check(Level level, BlockPos pos, BlockState state) {
        boolean was = state.getValue(PRESSED);
        boolean now = triggered(level, pos, state.getValue(SETTING));
        if (now != was) {
            level.setBlock(pos, state.setValue(PRESSED, now), Block.UPDATE_CLIENTS);
            updateNeighbours(level, pos);
            level.setBlocksDirty(pos, state, state.setValue(PRESSED, now));
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5,
                    SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.2F, now ? 0.6F : 0.5F);
        }
        if (now) {
            level.scheduleTick(pos, this, TICK_RATE);
        }
    }

    private static boolean triggered(Level level, BlockPos pos, int setting) {
        OwnedBlockEntity owned = Warding.owned(level, pos);
        AABB area = new AABB(pos.getX() + 0.125, pos.getY(), pos.getZ() + 0.125,
                pos.getX() + 0.875, pos.getY() + 0.25, pos.getZ() + 0.875);
        Class<? extends Entity> kind = setting == 2 ? Player.class : Entity.class;
        for (Entity entity : level.getEntitiesOfClass(kind, area, EntitySelector.NO_SPECTATORS)) {
            if (entity.isIgnoringBlockTriggers()) {
                continue;
            }
            boolean known = entity instanceof Player player && owned != null && owned.canUse(player);
            if (setting == 1 && known || setting == 2 && !known) {
                continue;
            }
            return true;
        }
        return false;
    }

    private void updateNeighbours(Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.below(), this);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!moved && !state.is(newState.getBlock()) && state.getValue(PRESSED)) {
            updateNeighbours(level, pos);
        }
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(PRESSED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return direction == Direction.UP && state.getValue(PRESSED) ? 15 : 0;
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
