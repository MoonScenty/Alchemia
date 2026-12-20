package me.moonscenty.thaumicrekindled.block.eldritch;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.item.ItemStack;

// Unbreakable; only a face left open shows the void, which is drawn by its block entity.
public class EldritchNothingBlock extends BaseEntityBlock {
    public static final MapCodec<EldritchNothingBlock> CODEC = simpleCodec(EldritchNothingBlock::new);
    // original metadata 1
    public static final BooleanProperty EXPOSED = BooleanProperty.create("exposed");
    private static final VoxelShape INSET = box(2.0, 2.0, 2.0, 14.0, 14.0, 14.0);

    public EldritchNothingBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(EXPOSED, false));
    }

    @Override
    protected MapCodec<EldritchNothingBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(EXPOSED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(EXPOSED) ? new EldritchNothingBlockEntity(pos, state) : null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return INSET;
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.block();
    }

    public static boolean opaque(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.is(ModBlocks.ELDRITCH_NOTHING.get()) || state.isSolidRender(level, pos);
    }

    public static boolean exposed(BlockGetter level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (!opaque(level, pos.relative(side))) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbour,
            LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return state.setValue(EXPOSED, exposed(level, pos));
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (newState.is(this) && !newState.getValue(EXPOSED)) {
            level.removeBlockEntity(pos);
            return;
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.tickCount > 20 && !(entity instanceof Player player && player.getAbilities().instabuild)) {
            entity.hurt(level.damageSources().fellOutOfWorld(), 8.0F);
        }
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
            Player player) {
        return ItemStack.EMPTY;
    }
}
