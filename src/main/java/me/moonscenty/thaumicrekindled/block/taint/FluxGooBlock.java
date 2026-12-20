package me.moonscenty.thaumicrekindled.block.taint;

import me.moonscenty.thaumicrekindled.ThaumicRekindledConfig;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FluxGooBlock extends SettlingLayerBlock implements me.moonscenty.thaumicrekindled.block.FluidProof {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 7);
    public static final int FULL = 7;

    // original viscosity 6000: a flow tick every 30
    private static final int FLOW_EVERY = 30;

    private static final VoxelShape[] SHAPES = new VoxelShape[FULL + 1];

    static {
        for (int level = 0; level <= FULL; level++) {
            SHAPES[level] = Block.box(0, 0, 0, 16, 2 + level * 2, 16);
        }
    }

    public FluxGooBlock(Properties properties) {
        super(properties, FLOW_EVERY);
    }

    @Override
    protected IntegerProperty depthProperty() {
        return LEVEL;
    }

    @Override
    protected int full() {
        return FULL;
    }

    public static BlockState of(Block goo, int level) {
        return goo.defaultBlockState().setValue(LEVEL, Math.clamp(level, 0, FULL));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        int depth = state.getValue(LEVEL);
        if (random.nextInt(50 - me.moonscenty.thaumicrekindled.client.particle.ParticleBudget.scale(10)) <= depth) {
            me.moonscenty.thaumicrekindled.client.BlockBubbles.faint(level, pos.getX() + random.nextFloat(),
                    pos.getY() + 0.125F * depth, pos.getZ() + random.nextFloat(), 0xFF0080);
        }
    }

    // TC4 BlockFluxGoo.updateTick
    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int depth = state.getValue(LEVEL);
        boolean open = level.isEmptyBlock(pos.above());
        if (depth >= 2 && depth < 6 && open && random.nextInt(25) == 0) {
            slime(level, pos, 1);
        } else if (depth >= 6 && open) {
            if (random.nextInt(25) == 0) {
                slime(level, pos, 2);
            } else if (ThaumicRekindledConfig.BIOME_TAINT_FROM_FLUX.get() && random.nextInt(50) == 0) {
                TaintSpread.spoil(level, pos, true);
                level.setBlock(pos, TaintSpread.fibres(level, pos), Block.UPDATE_ALL);
            }
        } else if (random.nextInt(30) == 0) {
            if (depth == 0) {
                level.removeBlock(pos, false);
            } else {
                level.setBlock(pos, of(this, depth - 1), Block.UPDATE_ALL);
                if (random.nextBoolean() && open) {
                    level.setBlock(pos.above(), FluxGasBlock.of(ModBlocks.FLUX_GAS.get(), 0), Block.UPDATE_ALL);
                }
            }
        }
    }

    private static void slime(ServerLevel level, BlockPos pos, int size) {
        level.removeBlock(pos, false);
        var slime = new me.moonscenty.thaumicrekindled.entity.ThaumicSlime(level);
        slime.setSlimeSize(size);
        slime.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        level.addFreshEntity(slime);
        level.playSound(null, pos, me.moonscenty.thaumicrekindled.registry.ModSounds.GORE.get(),
                net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof me.moonscenty.thaumicrekindled.entity.ThaumicSlime slime) {
            int depth = state.getValue(LEVEL);
            if (!level.isClientSide && slime.slimeSize() < depth && level.random.nextBoolean()) {
                slime.setSlimeSize(slime.slimeSize() + 1);
                if (depth > 1) {
                    level.setBlock(pos, of(this, depth - 1), Block.UPDATE_ALL);
                } else {
                    level.removeBlock(pos, false);
                }
            }
            return;
        }
        // the original's: sideways speed falls with depth, to nothing in a full block; the fall is not broken
        double held = 1.0 - (state.getValue(LEVEL) + 1) / (double) (FULL + 1);
        Vec3 moving = entity.getDeltaMovement();
        entity.setDeltaMovement(moving.x * held, moving.y, moving.z * held);
        if (!level.isClientSide && entity instanceof net.minecraft.world.entity.LivingEntity living) {
            var flu = new net.minecraft.world.effect.MobEffectInstance(
                    me.moonscenty.thaumicrekindled.player.effect.ModEffects.FLUX_FLU, 600, state.getValue(LEVEL) / 3, true,
                    true);
            flu.getCures().clear();
            living.addEffect(flu);
        }
    }

    // original isReplaceable: only the two shallowest levels give way to a placed block
    @Override
    protected boolean canBeReplaced(BlockState state, net.minecraft.world.item.context.BlockPlaceContext context) {
        return state.getValue(LEVEL) < 2 && super.canBeReplaced(state, context);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(LEVEL)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }
}
