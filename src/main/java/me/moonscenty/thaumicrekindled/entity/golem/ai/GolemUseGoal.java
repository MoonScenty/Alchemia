package me.moonscenty.thaumicrekindled.entity.golem.ai;

import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import me.moonscenty.thaumicrekindled.entity.golem.Golem;
import me.moonscenty.thaumicrekindled.golem.GolemMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Original AIUseItem: a stand-in player clicks the carried item on a marked block or the space before it. */
public class GolemUseGoal extends GolemGoal {
    public static final GameProfile PROFILE = new GameProfile(
            UUID.nameUUIDFromBytes("ThaumicGolem".getBytes()), "ThaumicGolem");
    public static final int USE_ON_EMPTY = Golem.TOGGLE_FIRST;
    public static final int LEFT_CLICK = 1;
    public static final int SNEAK = 2;

    private BlockPos target = BlockPos.ZERO;
    private BlockState targetState;
    private int colour = GolemMarker.ANY;
    private int count;
    private int nextTick;

    public GolemUseGoal(Golem golem) {
        super(golem);
        nextTick = golem.tickCount + golem.getRandom().nextInt(6);
    }

    @Override
    public boolean canUse() {
        boolean noHome = GolemWork.homeHandler(golem) == null;
        if ((golem.carried().isEmpty() && !noHome) || golem.tickCount < nextTick || !idle()) {
            return false;
        }
        nextTick = golem.tickCount + Math.max(1, 5 - golem.tickCount) * 3;
        return find();
    }

    private boolean find() {
        for (int wanted : golem.coloursMatching(golem.carried())) {
            for (GolemMarker marker : golem.markers()) {
                if ((marker.colour() == wanted || wanted == GolemMarker.ANY)
                        && golem.toggle(USE_ON_EMPTY) == golem.level().isEmptyBlock(marker.pos())
                        && golem.level().isEmptyBlock(marker.pos().relative(marker.side()))) {
                    colour = wanted;
                    target = marker.pos();
                    targetState = golem.level().getBlockState(target);
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean canContinueToUse() {
        return golem.level().getBlockState(target) == targetState && count > 0 && !idle();
    }

    @Override
    public void start() {
        count = 200;
        golem.getNavigation().moveTo(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 1.0);
    }

    @Override
    public void tick() {
        if (count <= 0) {
            return;
        }
        count--;
        golem.getLookControl().setLookAt(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 30.0F, 30.0F);
        if (golem.distanceToSqr(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5) <= 4.0) {
            click();
        }
    }

    private void click() {
        if (!(golem.level() instanceof ServerLevel level)) {
            return;
        }
        boolean noHome = GolemWork.homeHandler(golem) == null;
        List<Direction> sides = GolemWork.markedSides(golem, target, colour);
        if (sides.isEmpty()) {
            return;
        }
        if (golem.carried().isEmpty() && !noHome) {
            finish();
            return;
        }
        Direction side = sides.get(0);
        BlockPos at = level.isEmptyBlock(target) ? target.relative(side.getOpposite()) : target;
        FakePlayer player = FakePlayerFactory.get(level, PROFILE);
        player.moveTo(golem.getX(), golem.getY(), golem.getZ(), golem.getYRot(), golem.getXRot());
        player.getInventory().selected = 0;
        player.setItemInHand(InteractionHand.MAIN_HAND, golem.carried());
        player.setShiftKeyDown(golem.toggle(SNEAK));
        try {
            if (golem.toggle(LEFT_CLICK)) {
                golem.startLeftArm();
                // original's left click got only as far as the block's own click
                level.getBlockState(at).attack(level, at, player);
            } else if (player.gameMode.useItemOn(player, level, golem.carried(), InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(at), side, at, false)).consumesAction()) {
                golem.startRightArm();
            }
            ItemStack held = player.getMainHandItem();
            ItemStack carried = held.isEmpty() ? ItemStack.EMPTY : held;
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            for (int slot = 1; slot < player.getInventory().items.size(); slot++) {
                ItemStack extra = player.getInventory().items.get(slot);
                if (!extra.isEmpty()) {
                    if (carried.isEmpty()) {
                        carried = extra.copy();
                    } else {
                        player.drop(extra.copy(), false);
                    }
                    player.getInventory().items.set(slot, ItemStack.EMPTY);
                }
            }
            golem.setCarried(carried);
        } catch (RuntimeException ignored) {
            // original drops the task on any failure
        }
        finish();
    }

    private void finish() {
        count = 0;
        golem.getNavigation().stop();
    }

    @Override
    public void stop() {
        finish();
        super.stop();
    }
}
