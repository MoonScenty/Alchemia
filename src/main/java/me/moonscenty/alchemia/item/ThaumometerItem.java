package me.moonscenty.alchemia.item;

import me.moonscenty.alchemia.registry.ModSounds;
import me.moonscenty.alchemia.research.ScanTarget;
import me.moonscenty.alchemia.research.Scanning;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class ThaumometerItem extends Item {
    // original: a 25-tick use that scans with 5 left
    public static final int SCAN_TICKS = 20;
    private static final java.util.Map<java.util.UUID, ScanTarget> STARTED = new java.util.HashMap<>();

    public ThaumometerItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        if (!level.isClientSide) {
            // original isValidScanTarget: something already read does not start a scan
            Scanning.lookingAt(player)
                    .filter(target -> !me.moonscenty.alchemia.player.PlayerKnowledge.of(player)
                            .hasScanned(Scanning.key(target)))
                    .ifPresentOrElse(target -> STARTED.put(player.getUUID(), target),
                            () -> STARTED.remove(player.getUUID()));
        }
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remaining) {
        if (level.isClientSide || !(entity instanceof Player player)) {
            return;
        }
        int used = getUseDuration(stack, entity) - remaining;
        ScanTarget started = STARTED.get(player.getUUID());
        ScanTarget target = Scanning.lookingAt(player).orElse(null);
        // original: looking away drops the scan until the next use
        if (started == null || target == null || !started.sameAs(target)) {
            STARTED.remove(player.getUUID());
            return;
        }
        if (used % 2 == 0) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.CAMERA_TICKS.get(),
                    SoundSource.PLAYERS, 0.2F, 0.45F + level.random.nextFloat() * 0.1F);
        }
        if (used != SCAN_TICKS) {
            return;
        }
        STARTED.remove(player.getUUID());
        if (!Scanning.scan(player, target).isEmpty()) {
            level.playSound(null, player.blockPosition(), ModSounds.LEARN.get(), SoundSource.PLAYERS, 0.3F,
                    1.0F + level.random.nextFloat() * 0.1F);
        }
        player.stopUsingItem();
        player.getCooldowns().addCooldown(this, 10);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int remaining) {
        STARTED.remove(entity.getUUID());
    }

}
