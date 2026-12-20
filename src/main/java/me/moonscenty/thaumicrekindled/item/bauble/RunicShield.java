package me.moonscenty.thaumicrekindled.item.bauble;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.item.Worn;
import me.moonscenty.thaumicrekindled.network.ShieldRunes;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class RunicShield {
    // the charged ring's speed-up in ticks; the original counted 500 ms
    public static final int CHARGED_RING_QUICKER = 10;
    private static final int RECOUNT = 100;

    public enum Upgrade {
        NONE, CHARGED, KINETIC, HEALING, EMERGENCY
    }

    private static final class State {
        int most;
        int charged;
        int kinetic;
        int healing;
        int emergency;
        int charge;
        int sent = -1;
        long next;
        boolean dirty = true;
        final long[] cooldown = new long[Upgrade.values().length];
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    private RunicShield() {
    }

    public static void markDirty(LivingEntity wearer) {
        if (wearer instanceof Player player && !player.level().isClientSide) {
            STATES.computeIfAbsent(player.getUUID(), id -> new State()).dirty = true;
        }
    }

    public static int most(Player player) {
        State state = STATES.get(player.getUUID());
        return state == null ? 0 : state.most;
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        STATES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void ticked(PlayerTickEvent.Post event) {
        tick(event.getEntity());
    }

    public static void tick(Player player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        State state = STATES.computeIfAbsent(player.getUUID(), id -> new State());
        if (state.dirty || player.tickCount % RECOUNT == 0) {
            state.dirty = false;
            recount(player, state);
        }
        if (state.most <= 0) {
            state.charge = 0;
            tell(player, state);
            return;
        }
        long now = level.getGameTime();
        // TC4 shieldCost, shieldRecharge (ms) and shieldWait
        int cost = me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.RUNIC_COST);
        AspectList recharge = AspectList.of(ModAspects.AIR, cost).add(ModAspects.EARTH, cost);
        if (state.charge > state.most) {
            state.charge = state.most;
        } else if (state.charge < state.most && state.next < now
                && me.moonscenty.thaumicrekindled.item.VisInventory.consume(player, recharge)) {
            int every = me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.RUNIC_RECHARGE_SPEED) / 50;
            state.next = now + Math.max(0, every - state.charged * CHARGED_RING_QUICKER);
            state.charge++;
        }
        tell(player, state);
    }

    public static int charge(Player player) {
        State state = STATES.get(player.getUUID());
        return state == null ? 0 : state.charge;
    }

    private static void tell(Player player, State state) {
        if (state.sent != state.charge && player instanceof net.minecraft.server.level.ServerPlayer served) {
            PacketDistributor.sendToPlayer(served, new me.moonscenty.thaumicrekindled.network.RunicCharge(state.charge,
                    state.most));
        }
        state.sent = state.charge;
    }

    private static void recount(Player player, State state) {
        int most = 0;
        int charged = 0;
        int kinetic = 0;
        int healing = 0;
        int emergency = 0;
        for (EquipmentSlot slot : Worn.ARMOUR) {
            most += RunicGear.charge(player.getItemBySlot(slot));
        }
        for (ItemStack bauble : Worn.baubles(player)) {
            most += RunicGear.charge(bauble);
            if (bauble.getItem() instanceof RunicGear gear) {
                switch (gear.upgrade(bauble)) {
                    case CHARGED -> charged++;
                    case KINETIC -> kinetic++;
                    case HEALING -> healing++;
                    case EMERGENCY -> emergency++;
                    default -> {
                    }
                }
            }
        }
        state.most = most;
        state.charged = charged;
        state.kinetic = kinetic;
        state.healing = healing;
        state.emergency = emergency;
    }

    @SubscribeEvent
    public static void struck(LivingIncomingDamageEvent event) {
        LivingEntity struck = event.getEntity();
        if (!(struck.level() instanceof ServerLevel level)) {
            return;
        }
        int target = event.getSource().getEntity() != null ? event.getSource().getEntity().getId() : -1;
        if (event.getSource().is(DamageTypes.FALL)) {
            target = -2;
        }
        if (event.getSource().is(DamageTypes.FALLING_BLOCK) || event.getSource().is(DamageTypes.FALLING_ANVIL)) {
            target = -3;
        }
        if (!(struck instanceof Player player)) {
            if (struck.getAbsorptionAmount() <= 0) {
                return;
            }
            // warded champions and eldritch mobs flash runes on their own absorption
            if (struck instanceof net.minecraft.world.entity.monster.Monster && (me.moonscenty.thaumicrekindled.entity.Champions
                    .modifier(struck) == me.moonscenty.thaumicrekindled.entity.ChampionModifier.WARDED
                    || struck instanceof me.moonscenty.thaumicrekindled.entity.EldritchMob)) {
                PacketDistributor.sendToPlayersNear(level, null, struck.getX(), struck.getY(), struck.getZ(), 32.0,
                        new ShieldRunes(struck.getId(), target));
                level.playSound(null, struck.getX(), struck.getY(), struck.getZ(), ModSounds.RUNIC_SHIELD_EFFECT.get(),
                        SoundSource.HOSTILE, 0.66F, 1.1F + level.random.nextFloat() * 0.1F);
            }
            return;
        }
        // original: drowning, withering, the void and hunger go straight through
        var source = event.getSource();
        if (source.is(DamageTypes.DROWN) || source.is(DamageTypes.WITHER) || source.is(DamageTypes.FELL_OUT_OF_WORLD)
                || source.is(DamageTypes.STARVE)) {
            return;
        }
        State state = STATES.get(player.getUUID());
        if (state == null || state.most <= 0 || state.charge <= 0) {
            return;
        }
        PacketDistributor.sendToPlayersNear(level, null, player.getX(), player.getY(), player.getZ(), 64.0,
                new ShieldRunes(player.getId(), target));
        int charge = state.charge;
        if (charge > event.getAmount()) {
            charge = (int) (charge - event.getAmount());
            event.setAmount(0.0F);
        } else {
            event.setAmount(event.getAmount() - charge);
            charge = 0;
        }
        long now = level.getGameTime();
        if (charge <= 0 && state.kinetic > 0 && ready(state, Upgrade.KINETIC, now, 400)) {
            level.explode(player, player.getX(), player.getY() + player.getBbHeight() / 2.0, player.getZ(),
                    1.5F + state.kinetic * 0.5F, false, Level.ExplosionInteraction.NONE);
        }
        if (charge <= 0 && state.healing > 0 && ready(state, Upgrade.HEALING, now, 400)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 240, state.healing));
            level.playSound(null, player, ModSounds.RUNIC_SHIELD_EFFECT.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        if (charge <= 0 && state.emergency > 0 && ready(state, Upgrade.EMERGENCY, now, 1200)) {
            charge = Math.min(state.most, 8 * state.emergency);
            state.dirty = true;
            level.playSound(null, player, ModSounds.RUNIC_SHIELD_CHARGE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        if (charge <= 0) {
            state.next = now + me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.server(me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.RUNIC_RECHARGE_DELAY);
        }
        state.charge = charge;
        tell(player, state);
    }

    @SubscribeEvent
    public static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        int charge = RunicGear.charge(event.getItemStack());
        if (charge > 0) {
            event.getToolTip().add(net.minecraft.network.chat.Component.translatable("item.thaumicrekindled.runic_charge", charge)
                    .withStyle(net.minecraft.ChatFormatting.GOLD));
        }
    }

    private static boolean ready(State state, Upgrade upgrade, long now, int cooldown) {
        if (state.cooldown[upgrade.ordinal()] >= now) {
            return false;
        }
        state.cooldown[upgrade.ordinal()] = now + cooldown;
        return true;
    }
}
