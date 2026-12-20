package me.moonscenty.thaumicrekindled.block.taint;

import java.util.EnumMap;
import java.util.Map;

import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import me.moonscenty.thaumicrekindled.entity.TaintSpore;
import me.moonscenty.thaumicrekindled.registry.ModEntities;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TaintFibreBlock extends Block implements Tainted, me.moonscenty.thaumicrekindled.block.FluidProof {
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    // original metas: bare fibres, two grasses, a spore stalk and one bearing a spore
    public static final IntegerProperty GROWTH = IntegerProperty.create("growth", 0, 4);
    public static final int FIBRE = 0;
    public static final int GRASS = 1;
    public static final int PLANT = 2;
    public static final int STALK = 3;
    public static final int MATURE = 4;

    private static final Map<Direction, BooleanProperty> FACES = new EnumMap<>(Map.of(
            Direction.NORTH, NORTH, Direction.EAST, EAST, Direction.SOUTH, SOUTH,
            Direction.WEST, WEST, Direction.UP, UP, Direction.DOWN, DOWN));
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Map.of(
            Direction.NORTH, Block.box(0, 0, 0, 16, 16, 1), Direction.SOUTH, Block.box(0, 0, 15, 16, 16, 16),
            Direction.WEST, Block.box(0, 0, 0, 1, 16, 16), Direction.EAST, Block.box(15, 0, 0, 16, 16, 16),
            Direction.UP, Block.box(0, 15, 0, 16, 16, 16), Direction.DOWN, Block.box(0, 0, 0, 16, 1, 16)));
    private static final VoxelShape SPROUT = Block.box(3.2, 0, 3.2, 12.8, 12.8, 12.8);

    public TaintFibreBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false)
                .setValue(UP, false).setValue(DOWN, false).setValue(GROWTH, 0));
    }

    public static BooleanProperty face(Direction side) {
        return FACES.get(side);
    }

    // original ConfigAspects: the grown kinds are tagged apart from bare fibres
    public static me.moonscenty.thaumicrekindled.aspect.AspectList grownAspects(int growth) {
        var aspects = me.moonscenty.thaumicrekindled.aspect.AspectList.of(me.moonscenty.thaumicrekindled.registry.ModAspects.PLANT, 1);
        return growth >= STALK
                ? aspects.add(me.moonscenty.thaumicrekindled.registry.ModAspects.BEAST, 1)
                        .add(me.moonscenty.thaumicrekindled.registry.ModAspects.TAINT, 2)
                : aspects.add(me.moonscenty.thaumicrekindled.registry.ModAspects.TAINT, 1);
    }

    // the original's metas 1 to 4 as items: the fibre item carrying its growth
    public static int growthOf(net.minecraft.world.item.ItemStack stack) {
        var state = stack.get(net.minecraft.core.component.DataComponents.BLOCK_STATE);
        Integer growth = state == null || !stack.is(me.moonscenty.thaumicrekindled.registry.ModBlocks.TAINT_FIBRE.get().asItem())
                ? null : state.get(GROWTH);
        return growth == null ? FIBRE : growth;
    }

    public static net.minecraft.world.item.ItemStack grown(int growth) {
        var stack = new net.minecraft.world.item.ItemStack(me.moonscenty.thaumicrekindled.registry.ModBlocks.TAINT_FIBRE.get());
        if (growth != FIBRE) {
            stack.set(net.minecraft.core.component.DataComponents.BLOCK_STATE,
                    net.minecraft.world.item.component.BlockItemStateProperties.EMPTY.with(GROWTH, growth));
        }
        return stack;
    }

    public static int lightOf(BlockState state) {
        int growth = state.getValue(GROWTH);
        return growth == PLANT ? 8 : growth == MATURE ? 10 : 0;
    }

    @Override
    public void die(ServerLevel level, BlockPos pos, BlockState state) {
        level.removeBlock(pos, false);
    }

    // full-face check as glow lichen uses, not sturdy-face, so leaves count
    public static boolean clingsTo(LevelReader level, BlockPos pos, Direction side) {
        BlockPos next = pos.relative(side);
        return MultifaceBlock.canAttachTo(level, side, next, level.getBlockState(next));
    }

    public static BlockState fitted(LevelReader level, BlockPos pos, BlockState state) {
        for (Direction side : Direction.values()) {
            state = state.setValue(FACES.get(side), clingsTo(level, pos, side));
        }
        return state;
    }

    private static boolean holdsOn(BlockState state) {
        for (BooleanProperty face : FACES.values()) {
            if (state.getValue(face)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        // original canPlaceBlockAt: only in tainted land
        if (!TaintSpread.inTaintedLand(context.getLevel(), context.getClickedPos())) {
            return null;
        }
        return fitted(context.getLevel(), context.getClickedPos(), defaultBlockState());
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return holdsOn(fitted(level, pos, state));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        // original onNeighborBlockChange: losing the faces it lies on does not end it, only being left among taint
        BlockState refitted = fitted(level, pos, state);
        if (TaintSpread.onlyBesideTaint(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return refitted;
    }

    @Override
    // original BlockTaintFibres.updateTick
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int growth = state.getValue(GROWTH);
        TaintSpread.spreadLand(level, pos, random);
        if (growth == FIBRE && TaintSpread.onlyBesideTaint(level, pos) || !TaintSpread.inTaintedLand(level, pos)) {
            die(level, pos, state);
            return;
        }
        BlockPos at = TaintSpread.target(pos, random);
        if (!TaintSpread.inTaintedLand(level, at) || TaintSpread.spreadFibres(level, at)) {
            return;
        }
        TaintSpread.rot(level, at, random);
        if (growth == STALK && ThaumicRekindledConfig.SPAWN_TAINT_SPORES.get() && random.nextInt(10) == 0
                && level.isEmptyBlock(pos.above())) {
            level.setBlock(pos, state.setValue(GROWTH, MATURE), Block.UPDATE_ALL);
            TaintSpore spore = new TaintSpore(ModEntities.TAINT_SPORE.get(), level);
            spore.moveTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0.0F, 0.0F);
            level.addFreshEntity(spore);
        } else if (growth == MATURE && level.getEntitiesOfClass(TaintSpore.class, new AABB(pos.above())).isEmpty()) {
            level.setBlock(pos, state.setValue(GROWTH, STALK), Block.UPDATE_ALL);
        }
    }

    // original: players one in a thousand for 80 ticks, the rest one in five hundred for 160
    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity living && !living.isInvertedHealAndHarm()) {
            TaintGroundBlock.poisonSometimes(living, 1000, 500);
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = Shapes.empty();
        for (Map.Entry<Direction, BooleanProperty> face : FACES.entrySet()) {
            if (state.getValue(face.getValue())) {
                shape = Shapes.or(shape, SHAPES.get(face.getKey()));
            }
        }
        if (state.getValue(GROWTH) != 0) {
            shape = Shapes.or(shape, SPROUT);
        }
        return shape.isEmpty() ? Shapes.block() : shape;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, GROWTH);
    }
}
