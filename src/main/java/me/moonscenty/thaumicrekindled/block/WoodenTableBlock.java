package me.moonscenty.thaumicrekindled.block;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.block.entity.ArcaneWorkbenchBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.ResearchTableBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.TableBlockEntity;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

// original BlockTable 0/1, and 6..9 for the far half of a research table
public class WoodenTableBlock extends BaseEntityBlock {
    public static final MapCodec<WoodenTableBlock> CODEC = simpleCodec(WoodenTableBlock::new);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty JOINED = BooleanProperty.create("joined");

    public WoodenTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(JOINED, false));
    }

    @Override
    protected MapCodec<WoodenTableBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, JOINED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    // a free table turns a quarter when set down along x
    public static boolean turned(BlockState state) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(JOINED) ? ResearchTableBlock.spanning(state.getValue(FACING))
                : net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.block();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(JOINED)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (held.is(ModItems.SCRIBING_TOOLS.get())) {
            return join(held, level, pos, player) ? ItemInteractionResult.sidedSuccess(level.isClientSide)
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(held.getItem() instanceof WandItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        // original onWandRightClick: a staff makes the bench but stays in hand
        level.setBlockAndUpdate(pos, ModBlocks.ARCANE_WORKBENCH.get().defaultBlockState());
        if (!WandItem.isStaff(held) && level.getBlockEntity(pos) instanceof ArcaneWorkbenchBlockEntity bench) {
            bench.setItem(ArcaneWorkbenchBlockEntity.SLOT_WAND, held.copyWithCount(1));
            held.consume(1, player);
        }
        level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.15F, 0.5F);
        return ItemInteractionResult.CONSUME;
    }

    // original ItemInkwell.onItemUseFirst: the first free table beside it, in the order north, south, west, east
    private static boolean join(ItemStack held, Level level, BlockPos pos, Player player) {
        for (Direction side : new Direction[] {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            BlockPos other = pos.relative(side);
            BlockState there = level.getBlockState(other);
            if (!there.is(ModBlocks.WOODEN_TABLE.get()) || there.getValue(JOINED)) {
                continue;
            }
            if (level.isClientSide) {
                return true;
            }
            level.setBlock(pos, ModBlocks.RESEARCH_TABLE.get().defaultBlockState()
                    .setValue(ResearchTableBlock.FACING, side), Block.UPDATE_ALL);
            level.setBlock(other, there.setValue(JOINED, true).setValue(FACING, side.getOpposite()),
                    Block.UPDATE_ALL);
            if (level.getBlockEntity(pos) instanceof ResearchTableBlockEntity table) {
                table.put(ResearchTableBlockEntity.SLOT_TOOLS, held.copyWithCount(1));
            }
            held.consume(1, player);
            return true;
        }
        return false;
    }

    // original onBlockActivated: the far half opens the table beside it
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!state.getValue(JOINED) || player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        BlockPos desk = pos.relative(state.getValue(FACING));
        if (!(level.getBlockEntity(desk) instanceof ResearchTableBlockEntity table)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            player.openMenu(table, desk);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // original onNeighborBlockChange: a far half left alone is a plain table again
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block from, BlockPos fromPos,
            boolean moving) {
        if (state.getValue(JOINED) && !level.getBlockState(pos.relative(state.getValue(FACING)))
                .is(ModBlocks.RESEARCH_TABLE.get())) {
            level.setBlock(pos, state.setValue(JOINED, false).setValue(FACING, Direction.NORTH), Block.UPDATE_ALL);
        }
        super.neighborChanged(state, level, pos, from, fromPos, moving);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TableBlockEntity(pos, state);
    }
}
