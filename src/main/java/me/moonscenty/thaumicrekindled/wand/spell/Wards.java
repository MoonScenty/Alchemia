package me.moonscenty.thaumicrekindled.wand.spell;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import me.moonscenty.thaumicrekindled.block.entity.WardedBlockEntity;
import me.moonscenty.thaumicrekindled.item.VisHolder;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.network.BlockSparkle;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModSounds;
import me.moonscenty.thaumicrekindled.wand.ArchitectArea;
import me.moonscenty.thaumicrekindled.wand.Casting;
import me.moonscenty.thaumicrekindled.wand.Focus;
import me.moonscenty.thaumicrekindled.wand.FocusUpgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

// original ItemFocusWarding: wards solid blocks, or lifts its owner's wards, each block paid for by itself
public final class Wards {
    // original values
    private static final int SPARKLE = 0xFC9F00;
    private static final long REST_MS = 500L;
    private static final int AREA = 3;

    private static final Map<String, Long> RESTING = new HashMap<>();

    private Wards() {
    }

    // returns false: the blocks were paid for one by one
    public static boolean cast(ServerLevel level, LivingEntity who, ItemStack wand, HitResult aim, int heldFor) {
        if (!(who instanceof Player caster) || !(aim instanceof BlockHitResult struck)
                || aim.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        BlockPos at = struck.getBlockPos();
        String key = level.dimension().location() + ":" + at.asLong();
        long now = System.currentTimeMillis();
        Long until = RESTING.get(key);
        if (until != null && until > now) {
            return false;
        }
        RESTING.put(key, now + REST_MS);

        boolean lifting = level.getBlockEntity(at) instanceof WardedBlockEntity;
        if (lifting ? !(level.getBlockEntity(at) instanceof WardedBlockEntity ward && ward.ownedBy(caster))
                : !wardable(level, at) || !caster.mayInteract(level, at)) {
            return false;
        }
        Focus focus = Casting.fitted(wand);
        VisHolder holder = VisHolder.of(wand);
        for (BlockPos one : area(level, caster, wand, at, struck.getDirection())) {
            if (lifting) {
                lift(level, one, caster);
                continue;
            }
            if (focus == null || holder == null || !holder.holds(wand, focus.cost(), caster, VisHolder.Spending.WORKING)) {
                break;
            }
            holder.take(wand, focus.cost(), caster, VisHolder.Spending.WORKING);
            ward(level, one, caster);
        }
        level.playSound(null, at, ModSounds.ZAP.get(), SoundSource.PLAYERS, 0.25F, 1.0F);
        return false;
    }

    // original isBlockNormalCubeDefault, and no tile entity
    public static boolean wardable(Level level, BlockPos at) {
        BlockState there = level.getBlockState(at);
        return !there.isAir() && level.getBlockEntity(at) == null && there.isSolidRender(level, at)
                && !there.isSignalSource();
    }

    public static void ward(ServerLevel level, BlockPos at, Player owner) {
        if (!wardable(level, at)) {
            return;
        }
        BlockState was = level.getBlockState(at);
        int light = was.getLightEmission(level, at);
        level.setBlock(at, ModBlocks.WARDED.get().defaultBlockState(), Block.UPDATE_ALL);
        if (level.getBlockEntity(at) instanceof WardedBlockEntity ward) {
            ward.hold(was, light, owner);
            level.getLightEngine().checkBlock(at);
            BlockSparkle.send(level, at, SPARKLE);
        }
    }

    public static void lift(ServerLevel level, BlockPos at, Player owner) {
        if (level.getBlockEntity(at) instanceof WardedBlockEntity ward && ward.ownedBy(owner)) {
            level.setBlock(at, ward.held(), Block.UPDATE_ALL);
            BlockSparkle.send(level, at, SPARKLE);
        }
    }

    private static int widest(ItemStack wand) {
        return AREA + Casting.worked(wand, FocusUpgrade.ENLARGE);
    }

    public static boolean architect(ItemStack wand) {
        return WandItem.focus(wand).is(ModItems.FOCI.get("warding").get())
                && Casting.has(wand, FocusUpgrade.ARCHITECT);
    }

    public static ArchitectArea chosen(ItemStack wand) {
        int most = widest(wand);
        ArchitectArea set = WandItem.focus(wand).get(ModDataComponents.FOCUS_AREA.get());
        return set == null ? new ArchitectArea(most, most, most, 0)
                : new ArchitectArea(Math.min(most, set.first()), Math.min(most, set.second()),
                        Math.min(most, set.third()), set.changing());
    }

    // original toggleMisc: sneaking picks the sides, otherwise they widen by one and wrap to nothing past the most
    public static void setArea(Player caster, ItemStack wand) {
        if (!architect(wand)) {
            return;
        }
        ArchitectArea was = chosen(wand);
        int most = widest(wand);
        ArchitectArea now;
        if (caster.isShiftKeyDown()) {
            now = new ArchitectArea(was.first(), was.second(), was.third(), (was.changing() + 1) % 4);
        } else {
            int c = was.changing();
            int first = c == 0 || c == 1 ? was.first() + 1 : was.first();
            int second = c == 0 || c == 2 ? was.second() + 1 : was.second();
            int third = c == 0 || c == 3 ? was.third() + 1 : was.third();
            now = new ArchitectArea(first > most ? 0 : first, second > most ? 0 : second, third > most ? 0 : third, c);
        }
        ItemStack focus = WandItem.focus(wand).copy();
        focus.set(ModDataComponents.FOCUS_AREA.get(), now);
        WandItem.setFocus(wand, focus);
        caster.displayClientMessage(caster.isShiftKeyDown()
                ? Component.translatable("item.thaumicrekindled.focus.changing3." + now.changing())
                : Component.translatable("item.thaumicrekindled.focus.volume", now.first() * 2 + 1,
                        now.second() * 2 + 1, now.third() * 2 + 1), true);
    }

    // original checkNeighbours: blocks joined to the struck one, the third width running along the struck face
    public static List<BlockPos> area(Level level, Player caster, ItemStack wand, BlockPos centre, Direction face) {
        ArchitectArea chosen = architect(wand) ? chosen(wand) : new ArchitectArea(0, 0, 0, 0);
        boolean lifting = level.getBlockEntity(centre) instanceof WardedBlockEntity;
        int dx;
        int dy;
        int dz;
        switch (face.getAxis()) {
            case Y -> {
                dx = chosen.first();
                dz = chosen.second();
                dy = chosen.third();
            }
            // original quirk: on a north or south face the first and second widths swap
            case Z -> {
                dx = chosen.second();
                dy = chosen.first();
                dz = chosen.third();
            }
            default -> {
                dy = chosen.first();
                dz = chosen.second();
                dx = chosen.third();
            }
        }
        List<BlockPos> found = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> open = new ArrayDeque<>();
        open.push(centre.immutable());
        while (!open.isEmpty()) {
            BlockPos at = open.pop();
            if (!seen.add(at) || Math.abs(at.getX() - centre.getX()) > dx || Math.abs(at.getY() - centre.getY()) > dy
                    || Math.abs(at.getZ() - centre.getZ()) > dz) {
                continue;
            }
            boolean fits = lifting
                    ? level.getBlockEntity(at) instanceof WardedBlockEntity ward && ward.ownedBy(caster)
                    : wardable(level, at) && caster.mayInteract(level, at);
            if (!fits) {
                continue;
            }
            found.add(at);
            for (Direction step : Direction.values()) {
                open.push(at.relative(step));
            }
        }
        return found;
    }
}
