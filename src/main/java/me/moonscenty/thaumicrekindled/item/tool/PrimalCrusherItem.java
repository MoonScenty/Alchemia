package me.moonscenty.thaumicrekindled.item.tool;

import me.moonscenty.thaumicrekindled.item.WarpingGear;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

public class PrimalCrusherItem extends DiggerItem implements WarpingGear {
    // original's values
    private static final int WARP = 2;
    private static final int MENDS_EVERY = 20;

    public PrimalCrusherItem(Tier tier, Properties properties) {
        super(tier, ModTags.Blocks.MINEABLE_PRIMAL_CRUSHER, properties);
    }

    // original: three by three across the face struck, as the earthmover's shovel
    @Override
    public boolean mineBlock(ItemStack stack, Level level, net.minecraft.world.level.block.state.BlockState state,
            net.minecraft.core.BlockPos at, net.minecraft.world.entity.LivingEntity miner) {
        if (miner.isShiftKeyDown() || !(miner instanceof Player player)) {
            return super.mineBlock(stack, level, state, at, miner);
        }
        if (level instanceof net.minecraft.server.level.ServerLevel server && digs(stack, state)) {
            ElementalTools.dig(server, player, stack, at, TRAIL, PrimalCrusherItem::digs);
        }
        return true;
    }

    private static final int TRAIL = 2;

    private static boolean digs(ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
        return stack.isCorrectToolForDrops(state) || state.is(ModTags.Blocks.MINEABLE_PRIMAL_CRUSHER);
    }

    @Override
    public int warp(ItemStack stack, Player holder) {
        return WARP;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        super.inventoryTick(stack, level, holder, slot, selected);
        if (!level.isClientSide && stack.isDamaged() && holder.tickCount % MENDS_EVERY == 0) {
            stack.setDamageValue(stack.getDamageValue() - 1);
        }
    }
}
