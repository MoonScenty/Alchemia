package me.moonscenty.thaumicrekindled.item.tool;

import java.util.List;

import me.moonscenty.thaumicrekindled.entity.FollowingItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

// original's BlockUtils, shared by the elemental tools and the Primal Crusher
public final class ElementalTools {
    public static final int HELD_FOREVER = 72000;
    // how far the struck face is looked for, and how far fresh drops are gathered up to follow; original's values
    private static final double SIGHT = 10.0;
    private static final double GATHERS = 2.0;

    private ElementalTools() {
    }

    public static Direction struckFace(Player player) {
        HitResult hit = player.level().clip(new ClipContext(player.getEyePosition(),
                player.getEyePosition().add(player.getViewVector(1.0F).scale(SIGHT)), ClipContext.Block.OUTLINE,
                ClipContext.Fluid.ANY, player));
        return hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK
                ? block.getDirection() : Direction.DOWN;
    }

    // the eight around the struck block, across the face it was struck on
    public static List<BlockPos> square(BlockPos struck, Direction face) {
        List<BlockPos> all = new java.util.ArrayList<>();
        for (int one = -1; one <= 1; one++) {
            for (int other = -1; other <= 1; other++) {
                all.add(switch (face.getAxis()) {
                    case Y -> struck.offset(one, 0, other);
                    case Z -> struck.offset(one, other, 0);
                    case X -> struck.offset(0, other, one);
                });
            }
        }
        return all;
    }

    // the eight around a block just broken, across the face it was struck on, each worth one wear
    public static void dig(ServerLevel level, Player player, ItemStack tool, BlockPos struck, int trail,
            java.util.function.BiPredicate<ItemStack, BlockState> digs) {
        for (BlockPos at : square(struck, struckFace(player))) {
            BlockState there = level.getBlockState(at);
            if (at.equals(struck) || tool.isEmpty() || !level.mayInteract(player, at) || there.isAir()
                    || there.getDestroySpeed(level, at) < 0.0F || !digs.test(tool, there)) {
                continue;
            }
            tool.hurtAndBreak(1, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            harvest(level, player, at, tool, trail);
        }
    }

    // breaks without a break event of its own; what drops flies to the breaker trailing the given sparkle
    public static boolean harvest(ServerLevel level, Player player, BlockPos at, ItemStack tool, int trail) {
        BlockState state = level.getBlockState(at);
        if (state.getDestroySpeed(level, at) < 0.0F) {
            return false;
        }
        var entity = level.getBlockEntity(at);
        level.levelEvent(2001, at, net.minecraft.world.level.block.Block.getId(state));
        boolean drops = !player.getAbilities().instabuild && state.canHarvestBlock(level, at, player);
        if (!level.removeBlock(at, false)) {
            return false;
        }
        if (drops) {
            state.getBlock().playerDestroy(level, player, at, state, entity, tool);
            for (ItemEntity dropped : level.getEntitiesOfClass(ItemEntity.class,
                    new AABB(at).inflate(GATHERS - 0.5), loose -> loose.tickCount == 0 && loose.isAlive()
                            && !(loose instanceof FollowingItem))) {
                FollowingItem following = new FollowingItem(level, dropped, player, trail);
                level.addFreshEntity(following);
                dropped.discard();
            }
        }
        return true;
    }
}
