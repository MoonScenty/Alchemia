package me.moonscenty.thaumicrekindled.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TravelStoneBlock extends Block {
    public static final int LASTS = 40;

    public TravelStoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (entity instanceof LivingEntity living && Steps.takesStep(entity)) {
            if (level.isClientSide) {
                // original: a green block sparkle with every step
                me.moonscenty.thaumicrekindled.client.BlockSparkles.at(level, pos, GREEN, SPARKLES);
            } else {
                hasten(living);
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    private static final int GREEN = 0x008000;
    private static final int SPARKLES = 5;

    public static void hasten(LivingEntity living) {
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, LASTS, 1));
        living.addEffect(new MobEffectInstance(MobEffects.JUMP, LASTS, 0));
    }



}
