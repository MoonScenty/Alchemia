package me.moonscenty.thaumicrekindled.entity;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.player.effect.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class TaintConversion {
    private static final String RISEN = ThaumicRekindled.MODID + ".risen_tainted";

    private TaintConversion() {
    }

    // original EventHandlerEntity: whatever dies poisoned rises tainted; the body vanishes at once, its loot still falls
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        // original EntityInhabitedZombie.onDeath is empty, so it never raises the death event
        if (!(dead.level() instanceof ServerLevel level) || !rises(dead) || dead instanceof InhabitedZombie) {
            return;
        }
        Mob made = madeOver(level, dead);
        if (made == null) {
            ThaumicSlime slime = new ThaumicSlime(level);
            slime.setSlimeSize((int) (1.0F + Math.min(dead.getMaxHealth() / 10.0F, 6.0F)));
            made = slime;
        }
        made.moveTo(dead.getX(), dead.getY(), dead.getZ(), dead.getYRot(), 0.0F);
        level.addFreshEntity(made);
        if (!(dead instanceof Player)) {
            dead.addTag(RISEN);
        }
    }

    public static boolean rises(LivingEntity dead) {
        return !(dead instanceof TaintedMob) && dead.hasEffect(ModEffects.TAINT_POISON);
    }

    // gone once its loot is out, before it can give experience
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (event.getEntity().getTags().contains(RISEN)) {
            event.getEntity().discard();
        }
    }

    @SubscribeEvent
    public static void onExperience(LivingExperienceDropEvent event) {
        if (event.getEntity().getTags().contains(RISEN)) {
            event.setCanceled(true);
        }
    }

    private static Mob madeOver(ServerLevel level, LivingEntity dead) {
        if (dead instanceof Creeper) {
            return new TaintedCreeper(level);
        }
        if (dead instanceof Sheep) {
            return new TaintedSheep(level);
        }
        if (dead instanceof Cow) {
            return new TaintedCow(level);
        }
        if (dead instanceof Pig) {
            return new TaintedPig(level);
        }
        if (dead instanceof Chicken) {
            return new TaintedChicken(level);
        }
        if (dead instanceof Villager) {
            return new TaintedVillager(level);
        }
        return null;
    }
}
