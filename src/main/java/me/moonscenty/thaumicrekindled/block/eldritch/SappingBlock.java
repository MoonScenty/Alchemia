package me.moonscenty.thaumicrekindled.block.eldritch;

import me.moonscenty.thaumicrekindled.entity.EldritchMob;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SappingBlock extends Block {
    public SappingBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.removeBlock(pos, false);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // original: now and then a point of wither, a third off the sideways speed, hunger, weakness II
        if (entity instanceof EldritchMob) {
            return;
        }
        if (level.random.nextInt(100) == 0) {
            entity.hurt(level.damageSources().wither(), 1.0F);
        }
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.66, 1.0, 0.66));
        if (entity instanceof net.minecraft.world.entity.player.Player player) {
            player.causeFoodExhaustion(0.05F);
        }
        if (!level.isClientSide && entity instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1, true, true));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        float rise = random.nextFloat() * 0.33F;
        me.moonscenty.thaumicrekindled.client.CrystalSparks.spark(level, pos.getX() + random.nextFloat(),
                pos.getY() + 0.1515F + rise / 2.0F, pos.getZ() + random.nextFloat(), 0.33F + rise,
                0.3F - random.nextFloat() * 0.1F, 0.0F, 0.5F + random.nextFloat() * 0.2F, 1.0F);
        if (random.nextInt(50) == 0) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), me.moonscenty.thaumicrekindled.registry.ModSounds.JACOBS
                    .get(), net.minecraft.sounds.SoundSource.BLOCKS, 0.5F,
                    1.0F + (random.nextFloat() - random.nextFloat()) * 0.2F, false);
        }
    }
}
