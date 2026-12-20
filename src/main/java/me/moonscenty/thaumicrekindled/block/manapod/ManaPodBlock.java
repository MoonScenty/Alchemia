package me.moonscenty.thaumicrekindled.block.manapod;

import java.util.List;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.item.ManaBeanItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;

// original BlockManaPod: hangs under a log in a magical biome, ripening over eight stages
public class ManaPodBlock extends BaseEntityBlock {
    public static final MapCodec<ManaPodBlock> CODEC = simpleCodec(ManaPodBlock::new);
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    public static final int RIPE = 7;
    private static final VoxelShape[] SHAPES = new VoxelShape[RIPE + 1];

    static {
        int[] bottoms = {12, 10, 8, 6, 5, 4, 3, 2};
        for (int age = 0; age <= RIPE; age++) {
            SHAPES[age] = Block.box(4, bottoms[age], 4, 12, 16, 12);
        }
    }

    public ManaPodBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ManaPodBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(AGE)];
    }

    public static boolean canHang(LevelReader level, BlockPos pos) {
        if (!level.getBiome(pos).is(Tags.Biomes.IS_MAGICAL)) {
            return false;
        }
        BlockState above = level.getBlockState(pos.above());
        return above.is(Blocks.OAK_LOG) || above.is(Blocks.SPRUCE_LOG) || above.is(Blocks.BIRCH_LOG)
                || above.is(Blocks.JUNGLE_LOG) || above.is(Blocks.ACACIA_LOG) || above.is(Blocks.DARK_OAK_LOG)
                || above.is(ModBlocks.GREATWOOD.log().get()) || above.is(ModBlocks.SILVERWOOD.log().get())
                || above.is(ModBlocks.SILVERWOOD_KNOT.get());
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canHang(level, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level,
            BlockPos pos, BlockPos otherPos) {
        return canHang(level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canHang(level, pos)) {
            level.destroyBlock(pos, true);
        } else if (random.nextInt(30) == 0 && level.getBlockEntity(pos) instanceof ManaPodBlockEntity pod) {
            pod.grow(random);
        }
    }

    // original getBlockHardness: half a second, divided by eight less the stage
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return super.getDestroyProgress(state, player, level, pos) * (8 - state.getValue(AGE));
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        int age = state.getValue(AGE);
        if (age < 2) {
            return List.of();
        }
        int count = age == RIPE && params.getLevel().random.nextFloat() > 0.33F ? 2 : 1;
        Holder<Aspect> aspect = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY)
                instanceof ManaPodBlockEntity pod && pod.aspect() != null ? pod.aspect() : ModAspects.PLANT;
        ItemStack bean = ManaBeanItem.of(aspect);
        bean.setCount(count);
        return List.of(bean);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.MANA_BEAN.get());
    }
}
