package me.moonscenty.alchemia.block;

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
        if (entity instanceof LivingEntity living) {
            if (level.isClientSide) {
                if (level.random.nextBoolean()) {
                    me.moonscenty.alchemia.client.MagicalForestEffects.travelMote(level, pos.above(), level.random);
                }
            } else {
                hasten(living);
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    public static void hasten(LivingEntity living) {
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, LASTS, 1, true, false));
        living.addEffect(new MobEffectInstance(MobEffects.JUMP, LASTS, 0, true, false));
    }



}
