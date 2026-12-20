package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.entity.ThrownTaintBottle;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TaintBottleItem extends Item {
    // original's values
    private static final float SPEED = 0.5F;
    private static final float LOFT = -20.0F;

    public TaintBottleItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT,
                SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide) {
            ThrownTaintBottle bottle = new ThrownTaintBottle(level, player);
            bottle.setItem(held);
            me.moonscenty.thaumicrekindled.wand.spell.Thrown.launch(bottle, player, player.getXRot() + LOFT, SPEED, 1.0F);
            level.addFreshEntity(bottle);
        }
        held.consume(1, player);
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }
}
