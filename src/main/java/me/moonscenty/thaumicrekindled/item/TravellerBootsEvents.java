package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

// polled per player tick: there is no per-armour-piece tick hook for players
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class TravellerBootsEvents {
    // ground push, and the share left when wading
    private static final float PUSHES = 0.055F;
    private static final float WADING = 4.0F;
    // air control; a falling player normally has a fifth of this
    private static final float IN_AIR = 0.05F;
    private static final float HOVERING = 0.03F;
    private static final net.minecraft.resources.ResourceLocation STRIDE = ThaumicRekindled.id("traveller_stride");
    // original's value
    public static final double JUMPS = 0.275;
    // share of fall distance forgotten per tick
    private static final float FALLS_LESS = 0.25F;

    private TravellerBootsEvents() {
    }

    @SubscribeEvent
    public static void onJump(net.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent event) {
        jumped(event.getEntity());
    }

    public static void jumped(net.minecraft.world.entity.LivingEntity jumper) {
        if (jumper instanceof Player && jumper.getItemBySlot(EquipmentSlot.FEET).is(ModItems.TRAVELLER_BOOTS.get())) {
            jumper.setDeltaMovement(jumper.getDeltaMovement().add(0.0, JUMPS, 0.0));
        }
    }

    @SubscribeEvent
    public static void onWalking(PlayerTickEvent.Post event) {
        walked(event.getEntity());
    }

    public static void walked(Player walker) {
        boolean shod = walker.getItemBySlot(EquipmentSlot.FEET).is(ModItems.TRAVELLER_BOOTS.get());
        var step = walker.getAttribute(Attributes.STEP_HEIGHT);
        // original: the long stride starts when walking forward and stays until sneaking or unshod
        if (step != null && (!shod || walker.isShiftKeyDown())) {
            step.removeModifier(STRIDE);
        }
        if (!shod) {
            return;
        }

        if (walker.fallDistance > 0.0F) {
            walker.fallDistance = Math.max(0.0F, walker.fallDistance - FALLS_LESS);
        }

        if (walker.getAbilities().flying || walker.zza <= 0.0F) {
            return;
        }
        if (step != null && !walker.isShiftKeyDown() && !step.hasModifier(STRIDE)) {
            step.addTransientModifier(new AttributeModifier(STRIDE, TravellerBootsItem.STRIDES,
                    AttributeModifier.Operation.ADD_VALUE));
        }
        if (walker.onGround()) {
            walker.moveRelative(walker.isInWater() ? PUSHES / WADING : PUSHES, new Vec3(0.0, 0.0, 1.0));
        } else {
            // original jumpMovementFactor; 1.21 steers in the air by getFlyingSpeed, so add the difference
            ItemStack harness = Hover.worn(walker);
            float wanted = !harness.isEmpty() && ThaumostaticHarnessItem.hovering(harness) ? HOVERING : IN_AIR;
            float vanilla = walker.isSprinting() ? 0.026F : 0.02F;
            if (wanted > vanilla) {
                walker.moveRelative(wanted - vanilla, new Vec3(walker.xxa, 0.0, walker.zza));
            }
        }
    }
}
