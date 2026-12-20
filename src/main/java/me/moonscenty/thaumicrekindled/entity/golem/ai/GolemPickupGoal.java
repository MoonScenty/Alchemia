package me.moonscenty.thaumicrekindled.entity.golem.ai;

import javax.annotation.Nullable;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Original AIItemPickup: walks to the nearest wanted item lying within range of home. */
public class GolemPickupGoal extends GolemGoal {
    @Nullable
    private ItemEntity item;
    private int count;

    public GolemPickupGoal(Golem golem) {
        super(golem);
    }

    @Override
    public boolean canUse() {
        return golem.due() && find();
    }

    private boolean find() {
        float range = golem.range();
        BlockPos home = golem.home();
        double closest = Double.MAX_VALUE;
        boolean fuzzy = golem.fuzzy();
        for (ItemEntity lying : golem.level().getEntitiesOfClass(ItemEntity.class, new AABB(home).inflate(range))) {
            ItemStack stack = lying.getItem();
            if (lying.pickupDelay < 5
                    && (!golem.inventory.anything() || GolemWork.amountNeeded(golem, stack, fuzzy) > 0)
                    && (golem.carried().isEmpty() || GolemStacks.strict(golem.carried(), stack)
                            && stack.getCount() <= golem.carrySpace())) {
                double fromHome = lying.distanceToSqr(home.getX() + 0.5, home.getY() + 0.5, home.getZ() + 0.5);
                double fromGolem = lying.distanceToSqr(golem);
                if (fromGolem < closest && fromHome <= range * range) {
                    closest = fromGolem;
                    item = lying;
                }
            }
        }
        return item != null;
    }

    @Override
    public boolean canContinueToUse() {
        return count > 0 && !idle() && item != null && item.isAlive();
    }

    @Override
    public void start() {
        count = 200;
        golem.getNavigation().moveTo(item, 1.0);
    }

    @Override
    public void tick() {
        count--;
        // goals tick between continue checks, so a gone item is skipped here
        if (item == null || !item.isAlive()) {
            return;
        }
        golem.getLookControl().setLookAt(item, 30.0F, 30.0F);
        if (golem.distanceToSqr(item) <= 2.0) {
            pickUp(item);
        }
    }

    private void pickUp(ItemEntity lying) {
        ItemStack stack = lying.getItem();
        int amount = Math.min(stack.getCount(), golem.carrySpace());
        if (amount == 0) {
            return;
        }
        if (golem.carried().isEmpty()) {
            golem.setCarried(stack.copyWithCount(amount));
        } else {
            golem.carried().grow(amount);
            golem.updateCarried();
        }
        ItemStack left = stack.copyWithCount(stack.getCount() - amount);
        if (left.isEmpty()) {
            lying.discard();
        } else {
            lying.setItem(left);
        }
        lying.playSound(SoundEvents.ITEM_PICKUP, 0.2F,
                ((golem.getRandom().nextFloat() - golem.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
    }

    @Override
    public void stop() {
        count = 0;
        item = null;
        golem.getNavigation().stop();
        super.stop();
    }
}
