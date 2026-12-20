package me.moonscenty.thaumicrekindled.item.tool;

import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ElementalHoeItem extends HoeItem {
    // original's values: enchantability, sparkle colour, and wear for a greatwood or a silverwood, each only
    // while that much more wear is left
    private static final int ENCHANTS = 5;
    private static final int TILLED = 0x803000;
    private static final int GREATWOOD_WEARS = 5;
    private static final int GREATWOOD_NEEDS = 20;
    private static final int SILVERWOOD_WEARS = 25;
    private static final int SILVERWOOD_NEEDS = 150;

    public ElementalHoeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public int getEnchantmentValue() {
        return ENCHANTS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isShiftKeyDown()) {
            return super.useOn(context);
        }
        Level level = context.getLevel();
        boolean tilled = false;
        BlockPos middle = context.getClickedPos();
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                BlockPos at = middle.offset(x, 0, z);
                UseOnContext there = new UseOnContext(level, player, context.getHand(), context.getItemInHand(),
                        new BlockHitResult(context.getClickLocation().add(x, 0, z), context.getClickedFace(), at,
                                context.isInside()));
                if (super.useOn(there).consumesAction()) {
                    tilled = true;
                    if (level.isClientSide) {
                        me.moonscenty.thaumicrekindled.client.BlockSparkles.at(level, at, TILLED, 2);
                    }
                }
            }
        }
        if (tilled) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return grow(context, player);
    }

    // original: a greatwood or silverwood sapling is grown whole at once; anything else is bonemealed
    private InteractionResult grow(UseOnContext context, Player player) {
        Level level = context.getLevel();
        BlockPos at = context.getClickedPos();
        ItemStack hoe = context.getItemInHand();
        BlockState state = level.getBlockState(at);
        int wears;
        int sparkles = 2;
        if (state.is(ModBlocks.GREATWOOD.sapling()) && left(hoe) >= GREATWOOD_NEEDS) {
            wears = GREATWOOD_WEARS;
        } else if (state.is(ModBlocks.SILVERWOOD.sapling()) && left(hoe) >= SILVERWOOD_NEEDS) {
            wears = SILVERWOOD_WEARS;
        } else if (!state.is(ModBlocks.GREATWOOD.sapling()) && !state.is(ModBlocks.SILVERWOOD.sapling())
                && BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, at)) {
            wears = 1;
            sparkles = 3;
        } else {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            if (wears > 1 && state.getBlock() instanceof SaplingBlock sapling) {
                sapling.advanceTree(server, at, state.setValue(SaplingBlock.STAGE, 1), server.random);
            }
            hoe.hurtAndBreak(wears, player, LivingEntity.getSlotForHand(context.getHand()));
            level.playSound(null, at, ModSounds.WAND.get(), SoundSource.PLAYERS, 0.75F,
                    0.9F + level.random.nextFloat() * 0.2F);
        } else {
            me.moonscenty.thaumicrekindled.client.BlockSparkles.at(level, at, 0, sparkles);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static int left(ItemStack hoe) {
        return hoe.getMaxDamage() - hoe.getDamageValue();
    }
}
