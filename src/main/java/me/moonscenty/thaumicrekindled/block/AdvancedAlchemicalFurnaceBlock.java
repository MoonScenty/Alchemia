package me.moonscenty.thaumicrekindled.block;

import java.util.Locale;

import com.mojang.serialization.MapCodec;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.entity.AdvancedAlchemicalFurnaceBlockEntity;
import me.moonscenty.thaumicrekindled.block.entity.AdvancedAlchemicalFurnaceNozzleBlockEntity;
import me.moonscenty.thaumicrekindled.client.BlockSparkles;
import me.moonscenty.thaumicrekindled.item.VisHolder;
import me.moonscenty.thaumicrekindled.network.BlockSparkle;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlockEntities;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

// original BlockAlchemyFurnace: the 3x2x3 machine a wand makes from a furnace, constructs and alembics
public class AdvancedAlchemicalFurnaceBlock extends BaseEntityBlock {
    public static final MapCodec<AdvancedAlchemicalFurnaceBlock> CODEC =
            simpleCodec(AdvancedAlchemicalFurnaceBlock::new);
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final java.util.function.Supplier<AspectList> COSTS = () -> AspectList.of(ModAspects.FIRE, 50)
            .add(ModAspects.WATER, 50).add(ModAspects.ORDER, 50);
    // items fall into the vat; anything alive stands on its rim
    private static final VoxelShape VAT = Block.box(0, 0, 0, 16, 11.2, 16);

    public enum Part implements StringRepresentable {
        CORE,
        NOZZLE,
        TOP_CORNER,
        TOP_EDGE,
        BOTTOM_CORNER;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        BlockState original() {
            return switch (this) {
                case CORE -> ModBlocks.ALCHEMICAL_FURNACE.get().defaultBlockState();
                case NOZZLE, BOTTOM_CORNER -> ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get().defaultBlockState();
                case TOP_EDGE -> ModBlocks.ALCHEMICAL_CONSTRUCT.get().defaultBlockState();
                case TOP_CORNER -> ModBlocks.ALEMBIC.get().defaultBlockState();
            };
        }
    }

    public AdvancedAlchemicalFurnaceBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PART, Part.CORE));
    }

    @Override
    protected MapCodec<AdvancedAlchemicalFurnaceBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        if (state.getValue(PART) == Part.CORE && context instanceof EntityCollisionContext entity
                && entity.getEntity() != null && !(entity.getEntity() instanceof LivingEntity)) {
            return VAT;
        }
        return super.getCollisionShape(state, level, pos, context);
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(PART) == Part.CORE
                && level.getBlockEntity(pos) instanceof AdvancedAlchemicalFurnaceBlockEntity furnace
                ? furnace.light() : 0;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || state.getValue(PART) != Part.CORE || !(entity instanceof ItemEntity item)
                || !(level.getBlockEntity(pos) instanceof AdvancedAlchemicalFurnaceBlockEntity furnace)) {
            return;
        }
        ItemStack stack = item.getItem();
        if (furnace.process(stack)) {
            ItemStack left = stack.copy();
            left.shrink(1);
            level.playSound(null, item.getX(), item.getY(), item.getZ(), ModSounds.BUBBLE.get(), SoundSource.BLOCKS,
                    0.2F, 1.0F + level.random.nextFloat() * 0.4F);
            if (left.isEmpty()) {
                item.discard();
            } else {
                item.setItem(left);
            }
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    // original's sum binds before its test, so a nozzle only says whether anything is inside
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof AdvancedAlchemicalFurnaceNozzleBlockEntity nozzle
                && nozzle.furnace() != null) {
            return nozzle.furnace().vis() > 0 ? 1 : 0;
        }
        return 0;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (!state.is(replacement.getBlock()) && !level.isClientSide) {
            if (state.getValue(PART) == Part.CORE) {
                for (BlockPos at : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 1, 1))) {
                    BlockState part = level.getBlockState(at);
                    if (!at.equals(pos) && part.is(this)) {
                        level.setBlock(at, part.getValue(PART).original(), Block.UPDATE_ALL);
                    }
                }
            } else {
                for (BlockPos at : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                    if (level.getBlockEntity(at) instanceof AdvancedAlchemicalFurnaceBlockEntity furnace) {
                        furnace.destroy();
                        break;
                    }
                }
            }
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(PART) == Part.CORE
                && level.getBlockEntity(pos) instanceof AdvancedAlchemicalFurnaceBlockEntity furnace
                && furnace.vis() > 0) {
            me.moonscenty.thaumicrekindled.client.FurnaceBubbles.rise(level, pos, random);
            if (random.nextInt(50) == 0) {
                level.playLocalSound(pos.getX() + random.nextFloat(), pos.getY() + 1.0,
                        pos.getZ() + random.nextFloat(), SoundEvents.LAVA_POP, SoundSource.BLOCKS,
                        0.1F + random.nextFloat() * 0.1F, 0.9F + random.nextFloat() * 0.15F, false);
            }
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (state.getValue(PART)) {
            case CORE -> new AdvancedAlchemicalFurnaceBlockEntity(pos, state);
            case NOZZLE -> new AdvancedAlchemicalFurnaceNozzleBlockEntity(pos, state);
            default -> null;
        };
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type,
                ModBlockEntities.ADVANCED_ALCHEMICAL_FURNACE.get(), AdvancedAlchemicalFurnaceBlockEntity::serverTick);
    }

    // original blueprint, bottom layer then top, rows along x: 4 advanced construct, 3 furnace,
    // 1 alembic, 2 construct, 0 anything
    private static final int[][][] BLUEPRINT = {{{4, 4, 4}, {4, 3, 4}, {4, 4, 4}}, {{1, 2, 1}, {2, 0, 2}, {1, 2, 1}}};

    public static boolean form(Level level, BlockPos clicked, Player player, ItemStack wand) {
        if (!PlayerKnowledge.of(player).hasResearch(ThaumicRekindled.id("adv_alchemy_furnace"))) {
            return false;
        }
        for (BlockPos core : BlockPos.betweenClosed(clicked.offset(-1, -1, -1), clicked.offset(1, 1, 1))) {
            if (!level.getBlockState(core).is(ModBlocks.ALCHEMICAL_FURNACE.get())) {
                continue;
            }
            BlockPos found = core.immutable();
            // original gives up at the first furnace whose surroundings do not fit
            if (!fits(level, found) || !VisHolder.pay(wand, COSTS.get(), player, VisHolder.Spending.CRAFTING)) {
                return false;
            }
            if (!level.isClientSide) {
                build(level, found);
            }
            return true;
        }
        return false;
    }

    private static boolean fits(Level level, BlockPos core) {
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    BlockState state = level.getBlockState(core.offset(x, y, z));
                    boolean fine = switch (BLUEPRINT[y][x + 1][z + 1]) {
                        case 1 -> state.is(ModBlocks.ALEMBIC.get());
                        case 2 -> state.is(ModBlocks.ALCHEMICAL_CONSTRUCT.get());
                        case 3 -> state.is(ModBlocks.ALCHEMICAL_FURNACE.get());
                        case 4 -> state.is(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get());
                        default -> true;
                    };
                    if (!fine) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static void build(Level level, BlockPos core) {
        BlockState furnace = ModBlocks.ADVANCED_ALCHEMICAL_FURNACE.get().defaultBlockState();
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    boolean corner = x != 0 && z != 0;
                    Part part = y == 0 ? (x == 0 && z == 0 ? Part.CORE : corner ? Part.BOTTOM_CORNER : Part.NOZZLE)
                            : (x == 0 && z == 0 ? null : corner ? Part.TOP_CORNER : Part.TOP_EDGE);
                    if (part != null) {
                        level.setBlock(core.offset(x, y, z), furnace.setValue(PART, part), Block.UPDATE_ALL);
                    }
                    if (level instanceof net.minecraft.server.level.ServerLevel server) {
                        BlockSparkle.send(server, core.offset(x, y, z), BlockSparkles.ANY_COLOUR);
                    }
                }
            }
        }
        level.playSound(null, core, ModSounds.WAND.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
