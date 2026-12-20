package me.moonscenty.thaumicrekindled.item;

import java.util.List;
import java.util.Optional;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.ContainedAspects;
import me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlock;
import me.moonscenty.thaumicrekindled.block.manapod.ManaPodBlockEntity;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

// original ItemManaBean: a snack that holds one aspect; eaten it gives a random effect and now and then
// a point of that aspect, set under a log in a magical biome it grows a pod
public class ManaBeanItem extends Item implements ContainedAspects {
    private static final int EATING_TICKS = 10;

    public ManaBeanItem(Properties properties) {
        super(properties);
    }

    public static Optional<Holder<Aspect>> inside(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.ESSENTIA.get()));
    }

    public static ItemStack of(Holder<Aspect> aspect) {
        ItemStack bean = new ItemStack(ModItems.MANA_BEAN.get());
        bean.set(ModDataComponents.ESSENTIA.get(), aspect);
        return bean;
    }

    @Override
    public AspectList contained(ItemStack stack) {
        return inside(stack).map(aspect -> AspectList.of(aspect, 1)).orElse(AspectList.EMPTY);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity user) {
        return EATING_TICKS;
    }

    // original onUpdate: a bean without an aspect takes any one
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (!level.isClientSide && inside(stack).isEmpty()) {
            stack.set(ModDataComponents.ESSENTIA.get(), anyAspect(level));
        }
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        if (inside(stack).isEmpty()) {
            stack.set(ModDataComponents.ESSENTIA.get(), anyAspect(level));
        }
    }

    private static Holder<Aspect> anyAspect(Level level) {
        List<Holder<Aspect>> all = ModAspects.REGISTRY.holders().map(holder -> (Holder<Aspect>) holder).toList();
        return all.get(level.random.nextInt(all.size()));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
        if (!level.isClientSide) {
            List<Holder.Reference<MobEffect>> effects = BuiltInRegistries.MOB_EFFECT.holders().toList();
            Holder<MobEffect> effect = effects.get(level.random.nextInt(effects.size()));
            if (effect.value().isInstantenous()) {
                effect.value().applyInstantenousEffect(eater, eater, eater, 2, 3.0);
            } else {
                eater.addEffect(new MobEffectInstance(effect, 160 + level.random.nextInt(80), 0));
            }
            if (eater instanceof Player player && level.random.nextFloat() < 0.25F) {
                inside(stack).ifPresent(aspect -> {
                    PlayerKnowledge.update(player, known -> known.withPoints(aspect, 1));
                    me.moonscenty.thaumicrekindled.network.Notice.points(player, aspect, 1);
                });
            }
        }
        return super.finishUsingItem(stack, level, eater);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos log = context.getClickedPos();
        BlockPos at = log.below();
        Player player = context.getPlayer();
        if (context.getClickedFace() != Direction.DOWN || player == null
                || !player.mayUseItemAt(log, Direction.DOWN, context.getItemInHand())
                || !ManaPodBlock.canHang(level, at)) {
            return InteractionResult.PASS;
        }
        if (level.isEmptyBlock(at)) {
            if (!level.isClientSide) {
                level.setBlock(at, ModBlocks.MANA_POD.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                if (level.getBlockEntity(at) instanceof ManaPodBlockEntity pod) {
                    inside(context.getItemInHand()).ifPresent(pod::setAspect);
                }
            }
            context.getItemInHand().consume(1, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
