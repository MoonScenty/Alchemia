package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// original: an open grate lets dropped items fall through and takes items fed in from above
public class ItemGrateBlock extends Block {
    public static final MapCodec<ItemGrateBlock> CODEC = simpleCodec(ItemGrateBlock::new);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    private static final VoxelShape SHAPE = Block.box(0.0, 13.0, 0.0, 16.0, 16.0, 16.0);

    public ItemGrateBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(OPEN, true));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(OPEN);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        if (!state.getValue(OPEN)) {
            return SHAPE;
        }
        Entity entity = context instanceof EntityCollisionContext by ? by.getEntity() : null;
        return entity == null || entity instanceof ItemEntity ? Shapes.empty() : SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        swing(level, pos, state, !state.getValue(OPEN));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // original: a signal shuts it, and it opens again only when a power source beside it changes
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour,
            BlockPos neighbourPos, boolean moved) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered || neighbour.defaultBlockState().isSignalSource()) {
            if (state.getValue(OPEN) == powered) {
                swing(level, pos, state, !powered);
            }
        }
    }

    private static void swing(Level level, BlockPos pos, BlockState state, boolean open) {
        level.setBlock(pos, state.setValue(OPEN, open), Block.UPDATE_CLIENTS);
        if (!level.isClientSide) {
            level.playSound(null, pos, level.random.nextBoolean() ? SoundEvents.WOODEN_DOOR_OPEN
                    : SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, level.random.nextFloat() * 0.1F + 0.9F);
        }
    }

    // original: what is fed in from above drops out underneath
    public static net.neoforged.neoforge.items.IItemHandler feed(Level level, BlockPos pos, BlockState state) {
        return new net.neoforged.neoforge.items.IItemHandler() {
            @Override
            public int getSlots() {
                return 1;
            }

            @Override
            public net.minecraft.world.item.ItemStack getStackInSlot(int slot) {
                return net.minecraft.world.item.ItemStack.EMPTY;
            }

            @Override
            public net.minecraft.world.item.ItemStack insertItem(int slot, net.minecraft.world.item.ItemStack stack,
                    boolean simulate) {
                if (!simulate && !level.isClientSide) {
                    ItemEntity drop = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5,
                            stack.copy());
                    drop.setDeltaMovement(0.0, -0.1, 0.0);
                    level.addFreshEntity(drop);
                }
                return net.minecraft.world.item.ItemStack.EMPTY;
            }

            @Override
            public net.minecraft.world.item.ItemStack extractItem(int slot, int amount, boolean simulate) {
                return net.minecraft.world.item.ItemStack.EMPTY;
            }

            @Override
            public int getSlotLimit(int slot) {
                return 64;
            }

            @Override
            public boolean isItemValid(int slot, net.minecraft.world.item.ItemStack stack) {
                return true;
            }
        };
    }
}
