package me.moonscenty.thaumicrekindled.item.tool;

import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ElementalPickaxeItem extends PickaxeItem {
    // original's values: seconds alight, wear per tap, and how far and long a tap is heard
    private static final int BURNS = 2;
    private static final int TAP_WEARS = 5;
    public static final int HEARS = 8;
    public static final long HEARD_FOR = 5000L;

    public ElementalPickaxeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity struck, LivingEntity striker) {
        if (!(struck instanceof Player other) || !(striker instanceof Player self) || self.canHarmPlayer(other)) {
            struck.igniteForSeconds(BURNS);
        }
        return super.hurtEnemy(stack, struck, striker);
    }

    // original: tapping stone shows the ores, water and lava behind it to the tapper alone
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos at = context.getClickedPos();
        context.getItemInHand().hurtAndBreak(TAP_WEARS, player, LivingEntity.getSlotForHand(context.getHand()));
        if (level.isClientSide) {
            me.moonscenty.thaumicrekindled.client.PickScan.start(level, at);
        } else {
            level.playSound(null, at, ModSounds.WAND_FAIL.get(), SoundSource.PLAYERS, 0.2F,
                    0.2F + level.random.nextFloat() * 0.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
