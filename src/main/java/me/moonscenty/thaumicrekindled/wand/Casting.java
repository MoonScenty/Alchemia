package me.moonscenty.thaumicrekindled.wand;

import java.util.function.Predicate;

import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.item.FocusItem;
import me.moonscenty.thaumicrekindled.item.VisHolder;
import me.moonscenty.thaumicrekindled.item.WandItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// price is checked before the spell and taken only if it did something; original's order
public final class Casting {
    // original's value
    public static final double REACH = 20.0;
    // an unaided hand, for the foci that use the wand's own ray
    public static final double HAND = 5.0;
    private static final double SLACK = 1.1;

    // focus cooldowns are in milliseconds
    private static final int A_SECOND = 1000;
    private static final int TICKS_A_SECOND = 20;

    private Casting() {
    }

    public static FocusItem fittedTo(ItemStack wand) {
        return WandItem.focus(wand).getItem() instanceof FocusItem focus ? focus : null;
    }

    public static Focus fitted(ItemStack wand) {
        ItemStack focus = WandItem.focus(wand);
        return focus.getItem() instanceof FocusItem item ? item.focus(focus) : null;
    }

    public static int worked(ItemStack wand, FocusUpgrade upgrade) {
        ItemStack focus = WandItem.focus(wand);
        int level = FocusUpgrades.level(focus, upgrade);
        if (upgrade == FocusUpgrade.POTENCY && !focus.isEmpty() && wand.getItem() instanceof WandItem
                && WandItem.rod(wand).potent()) {
            level++;
        }
        return level;
    }

    public static boolean has(ItemStack wand, FocusUpgrade upgrade) {
        return worked(wand, upgrade) > 0;
    }

    public static boolean cast(ServerLevel level, Player caster, ItemStack wand, int heldFor) {
        Focus focus = fitted(wand);
        if (focus == null || caster.getCooldowns().isOnCooldown(wand.getItem())) {
            return false;
        }
        // original: the wait starts before the spell, so a cast that fails still waits
        waitAfter(caster, wand, focus);
        if (!VisHolder.canPay(wand, focus.cost(), caster, VisHolder.Spending.WORKING)) {
            return false;
        }
        if (!focus.spell().cast(level, caster, wand, aim(caster, focus), heldFor)) {
            return false;
        }

        VisHolder holder = VisHolder.of(wand);
        if (holder != null && !focus.paysItself()) {
            holder.take(wand, focus.cost(), caster, VisHolder.Spending.WORKING);
        }
        return true;
    }

    private static void waitAfter(Player caster, ItemStack wand, Focus focus) {
        if (focus.cooldown() <= 0) {
            return;
        }
        int ticks = Math.max(1, focus.cooldown() * TICKS_A_SECOND / A_SECOND);
        caster.getCooldowns().addCooldown(wand.getItem(), ticks);
    }

    public static HitResult aim(LivingEntity caster) {
        return aim(caster, REACH, SLACK, Casting::catchable);
    }

    public static HitResult aim(LivingEntity caster, Focus focus) {
        return aim(caster, focus.reach(), SLACK, focus.blocksOnly() ? entity -> false : Casting::catchable,
                focus.seesLiquids() ? ClipContext.Fluid.ANY : ClipContext.Fluid.NONE);
    }

    // slack: how far either side of the line of sight an entity is still caught
    public static HitResult aim(LivingEntity caster, double reach, double slack, Predicate<Entity> filter) {
        return aim(caster, reach, slack, filter, ClipContext.Fluid.NONE);
    }

    public static HitResult aim(LivingEntity caster, double reach, double slack, Predicate<Entity> filter,
            ClipContext.Fluid fluids) {
        Vec3 eye = caster.getEyePosition();
        Vec3 along = caster.getViewVector(1.0F).scale(reach);
        Vec3 far = eye.add(along);

        BlockHitResult blocks = caster.level().clip(new ClipContext(eye, far,
                ClipContext.Block.COLLIDER, fluids, caster));
        Vec3 stop = blocks.getType() == HitResult.Type.MISS ? far : blocks.getLocation();

        AABB swept = caster.getBoundingBox().expandTowards(along).inflate(slack);
        EntityHitResult struck = pointed(caster, eye, stop, swept, filter);
        return struck != null ? struck : blocks;
    }

    // original getPointedEntity: every box grown by at least 0.8, the nearest crossing wins
    private static EntityHitResult pointed(LivingEntity caster, Vec3 eye, Vec3 stop, AABB swept,
            Predicate<Entity> filter) {
        Entity nearest = null;
        Vec3 where = null;
        double best = Double.MAX_VALUE;
        for (Entity entity : caster.level().getEntities(caster, swept, filter)) {
            AABB box = entity.getBoundingBox().inflate(Math.max(0.8F, entity.getPickRadius()));
            if (box.contains(eye)) {
                if (best > 0.0) {
                    nearest = entity;
                    where = eye;
                    best = 0.0;
                }
                continue;
            }
            var crossing = box.clip(eye, stop);
            if (crossing.isPresent()) {
                double distance = eye.distanceToSqr(crossing.get());
                if (distance < best) {
                    nearest = entity;
                    where = crossing.get();
                    best = distance;
                }
            }
        }
        return nearest == null ? null : new EntityHitResult(nearest, where);
    }

    private static boolean catchable(Entity entity) {
        return !entity.isSpectator() && entity.isAlive() && entity.isPickable();
    }

    // for spells that pay as they go; false when the wand cannot afford it
    public static boolean pay(Player caster, ItemStack wand, AspectList cost) {
        VisHolder holder = VisHolder.of(wand);
        if (holder == null || !holder.holds(wand, cost, caster, VisHolder.Spending.WORKING)) {
            return false;
        }
        holder.take(wand, cost, caster, VisHolder.Spending.WORKING);
        return true;
    }

    public static ServerLevel served(Level level) {
        return level instanceof ServerLevel server ? server : null;
    }
}
