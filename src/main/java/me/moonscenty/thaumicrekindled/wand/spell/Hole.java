package me.moonscenty.thaumicrekindled.wand.spell;

import me.moonscenty.thaumicrekindled.block.HoleBlock;
import me.moonscenty.thaumicrekindled.block.entity.HoleBlockEntity;
import me.moonscenty.thaumicrekindled.outer.OuterLands;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

// blocks are set aside and restored when the hole closes; nothing drops
public final class Hole {
    // original's value
    private static final int LOOKS_IN = 33;
    private static final int STAYS_OPEN = 120;
    // per rank of enlarge (depth) and of extend (duration)
    private static final int DEEPER = 8;
    private static final int LONGER = 60;

    private Hole() {
    }

    public static boolean cast(ServerLevel level, LivingEntity who, ItemStack wand, HitResult aim, int heldFor) {
        if (!(who instanceof Player caster)) {
            return false;
        }
        // original: only the outer lands refuse; any other failure still costs vis
        if (!(aim instanceof BlockHitResult struck) || aim.getType() != HitResult.Type.BLOCK) {
            return true;
        }
        BlockPos face = struck.getBlockPos();
        Direction in = struck.getDirection().getOpposite();
        if (level.dimension() == OuterLands.LEVEL) {
            level.playSound(null, face, ModSounds.WAND_FAIL.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            return false;
        }
        if (!caster.mayInteract(level, face)) {
            return true;
        }

        int looks = LOOKS_IN + me.moonscenty.thaumicrekindled.wand.Casting.worked(wand,
                me.moonscenty.thaumicrekindled.wand.FocusUpgrade.ENLARGE) * DEEPER;
        int holds = STAYS_OPEN + me.moonscenty.thaumicrekindled.wand.Casting.worked(wand,
                me.moonscenty.thaumicrekindled.wand.FocusUpgrade.EXTEND) * LONGER;
        int thick = thickness(level, face, in, looks);
        // original: the price is paid once per block the hole goes through
        var focus = me.moonscenty.thaumicrekindled.wand.Casting.fitted(wand);
        // original merge: never below the plain price, even for a wall it cannot open
        if (focus != null && me.moonscenty.thaumicrekindled.wand.Casting.pay(caster, wand,
                focus.cost().scale(Math.max(1, thick)))) {
            // original count distance + 1: every layer of the wall gets its ring
            HoleBlockEntity.bore(level, face, holds, thick + 1, in);
            level.playSound(null, face, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return true;
    }

    // measured before anything opens; as the original, blocks the hole will not take
    // (those holding a tile, or replaceable ones) are still counted and paid for
    private static int thickness(ServerLevel level, BlockPos face, Direction in, int looks) {
        BlockPos at = face;
        int deep = 0;
        while (deep < looks) {
            BlockState there = level.getBlockState(at);
            if (there.isAir() || HoleBlock.isHole(there) || HoleBlock.refuses(there)
                    || there.getDestroySpeed(level, at) < 0.0F) {
                break;
            }
            deep++;
            at = at.relative(in);
        }
        return deep;
    }
}
