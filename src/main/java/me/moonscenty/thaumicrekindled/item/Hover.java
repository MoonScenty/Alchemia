package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class Hover {
    private static final String LIFTED = ThaumicRekindled.MODID + ":hover_lifted";
    // original: share of speed a flier keeps, and what the girdle gives back
    private static final float DRAG = 0.7F;
    private static final float GIRDLE = 0.21F;
    private static final float HASTE = 0.075F;
    private static final int HUM_EVERY = 24;

    private Hover() {
    }

    public static ItemStack worn(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return chest.getItem() instanceof ThaumostaticHarnessItem ? chest : ItemStack.EMPTY;
    }

    public static void toggle(Player player) {
        ItemStack harness = worn(player);
        if (harness.isEmpty() || player.getAbilities().instabuild) {
            return;
        }
        boolean on = !ThaumostaticHarnessItem.hovering(harness);
        if (on && ThaumostaticHarnessItem.fuel(harness) <= 0) {
            return;
        }
        harness.set(ModDataComponents.HOVERING.get(), on);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                on ? ModSounds.HH_ON.get() : ModSounds.HH_OFF.get(), SoundSource.PLAYERS, 0.33F, 1.0F);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.getAbilities().instabuild || player.isSpectator()) {
            return;
        }
        ItemStack harness = worn(player);
        if (player.level().isClientSide) {
            if (player.isLocalPlayer() && !harness.isEmpty() && ThaumostaticHarnessItem.hovering(harness)
                    && ThaumostaticHarnessItem.fuel(harness) > 0) {
                drag(player);
            }
            return;
        }
        groundedIfOuter(player, harness);
        boolean lifted = player.getPersistentData().getBoolean(LIFTED);
        boolean hover = !harness.isEmpty() && ThaumostaticHarnessItem.hovering(harness);
        if (hover && !ThaumostaticHarnessItem.burn(harness, wearsGirdle(player))) {
            harness.set(ModDataComponents.HOVERING.get(), false);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), ModSounds.HH_OFF.get(),
                    SoundSource.PLAYERS, 0.33F, 1.0F);
            hover = false;
        }
        if (hover) {
            player.resetFallDistance();
            lift(player, true);
        } else {
            if (!harness.isEmpty()) {
                player.fallDistance *= 0.75F;
            }
            if (lifted) {
                lift(player, false);
            }
        }
    }

    private static void lift(Player player, boolean up) {
        player.getPersistentData().putBoolean(LIFTED, up);
        if (player.getAbilities().mayfly == up && (!up || player.getAbilities().flying)) {
            return;
        }
        player.getAbilities().mayfly = up;
        player.getAbilities().flying = up;
        player.onUpdateAbilities();
    }

    // nothing flies in the Outer Lands
    private static void groundedIfOuter(Player player, ItemStack harness) {
        boolean hovering = !harness.isEmpty() && ThaumostaticHarnessItem.hovering(harness);
        if (player.level().dimension() != me.moonscenty.thaumicrekindled.outer.OuterLands.LEVEL || player.tickCount % 20 != 0
                || !hovering && !player.getAbilities().flying) {
            return;
        }
        if (hovering) {
            harness.set(ModDataComponents.HOVERING.get(), false);
        }
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.thaumicrekindled.no_flight")
                .withStyle(net.minecraft.ChatFormatting.ITALIC, net.minecraft.ChatFormatting.GRAY));
    }

    // cancels the penalty for digging with no ground underfoot
    @SubscribeEvent
    public static void digsAloft(net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed event) {
        ItemStack harness = worn(event.getEntity());
        if (!event.getEntity().onGround() && !harness.isEmpty() && ThaumostaticHarnessItem.hovering(harness)) {
            event.setNewSpeed(event.getOriginalSpeed() * 5.0F);
        }
    }

    private static void drag(Player player) {
        float keep = DRAG + HASTE * me.moonscenty.thaumicrekindled.enchantment.ModEnchantments.haste(player, worn(player));
        if (wearsGirdle(player)) {
            keep += GIRDLE;
        }
        keep = Math.min(1.0F, keep);
        Vec3 motion = player.getDeltaMovement();
        player.setDeltaMovement(motion.x * keep, motion.y, motion.z * keep);
        long now = player.level().getGameTime();
        if (now >= player.getPersistentData().getLong(LIFTED + "_hum")) {
            player.getPersistentData().putLong(LIFTED + "_hum", now + HUM_EVERY);
            player.level().playLocalSound(player.getX(), player.getY(), player.getZ(), ModSounds.JACOBS.get(),
                    SoundSource.PLAYERS, 0.05F, 1.0F + player.getRandom().nextFloat() * 0.05F, false);
        }
    }

    private static boolean wearsGirdle(Player player) {
        return top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player)
                .flatMap(curios -> curios.findFirstCurio(stack ->
                        stack.getItem() instanceof me.moonscenty.thaumicrekindled.item.bauble.HoverGirdleItem))
                .isPresent();
    }
}
