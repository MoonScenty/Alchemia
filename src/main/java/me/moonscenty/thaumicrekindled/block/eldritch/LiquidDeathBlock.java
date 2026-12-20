package me.moonscenty.thaumicrekindled.block.eldritch;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.Aspects;
import me.moonscenty.thaumicrekindled.client.EldritchEffects;
import me.moonscenty.thaumicrekindled.item.CrystallizedEssenceItem;
import me.moonscenty.thaumicrekindled.registry.ModDamageTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public class LiquidDeathBlock extends LiquidBlock {
    public LiquidDeathBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity) {
            // original: hurts by meta + 1, one for each quantum
            entity.hurt(ModDamageTypes.dissolve(level), LiquidDeathFluid.quanta(state));
        }
    }

    // what dissolves leaves crystals of what it was made of, each aspect half the time
    @SubscribeEvent
    public static void dissolved(LivingDropsEvent event) {
        if (!event.getSource().is(ModDamageTypes.DISSOLVE)) {
            return;
        }
        LivingEntity dead = event.getEntity();
        RandomSource random = dead.level().random;
        AspectList made = Aspects.of(dead);
        for (var aspect : made.sortedByName()) {
            if (random.nextBoolean()) {
                continue;
            }
            ItemStack crystals = CrystallizedEssenceItem.of(aspect);
            crystals.setCount(Math.max(1, (1 + random.nextInt(made.get(aspect))) / 2));
            event.getDrops().add(new ItemEntity(dead.level(), dead.getX(), dead.getEyeY(), dead.getZ(), crystals));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        EldritchEffects.deathBubble(level, pos, LiquidDeathFluid.quanta(state) - 1, random);
        if (random.nextInt(50) == 0) {
            level.playLocalSound(pos.getX() + random.nextFloat(), pos.getY() + 0.5, pos.getZ() + random.nextFloat(),
                    SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.1F + random.nextFloat() * 0.1F,
                    0.9F + random.nextFloat() * 0.15F, false);
        }
    }
}
