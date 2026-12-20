package me.moonscenty.thaumicrekindled.block.taint;

import me.moonscenty.thaumicrekindled.entity.TaintedMob;
import me.moonscenty.thaumicrekindled.player.effect.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// TC4 BlockFluxGas: a finite gas that rises and wears off on whoever breathes it
public class FluxGasBlock extends SettlingLayerBlock implements me.moonscenty.thaumicrekindled.block.FluidProof {
    public static final IntegerProperty LEVEL = FluxGooBlock.LEVEL;
    public static final int FULL = FluxGooBlock.FULL;

    // original fluid viscosity 2500, ticking every viscosity / 200
    private static final int FLOW_EVERY = 12;

    public FluxGasBlock(Properties properties) {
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

    @Override
    protected Direction settlesTowards() {
        return Direction.UP;
    }

    public static BlockState of(Block gas, int level) {
        return gas.defaultBlockState().setValue(LEVEL, Math.clamp(level, 0, FULL));
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (level.isClientSide || level.random.nextInt(10) != 0 || !(entity instanceof LivingEntity living)
                || living instanceof TaintedMob || living.getType().is(EntityTypeTags.UNDEAD)
                || living.hasEffect(ModEffects.FLUX_FLU) || living.hasEffect(MobEffects.CONFUSION)) {
            return;
        }
        int depth = state.getValue(LEVEL);
        if (level.random.nextBoolean()) {
            living.addEffect(new MobEffectInstance(ModEffects.FLUX_FLU, 1200, depth / 3, true, true));
        } else {
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80 + depth * 20, 0, false, true));
        }
        if (depth > 0) {
            level.setBlock(pos, of(this, depth - 1), Block.UPDATE_ALL);
        } else {
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return state.getValue(LEVEL) < 2;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
