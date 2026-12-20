package me.moonscenty.thaumicrekindled.item;

import java.util.Map;
import java.util.Optional;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.essentia.EssentiaHolder;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

// a phial is always either a full DRAUGHT or empty
public class PhialItem extends Item implements me.moonscenty.thaumicrekindled.aspect.ContainedAspects {
    public static final int DRAUGHT = 8;

    public PhialItem(Properties properties) {
        super(properties);
    }

    public static Optional<Holder<Aspect>> inside(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.ESSENTIA.get()));
    }

    @Override
    public me.moonscenty.thaumicrekindled.aspect.AspectList contained(ItemStack stack) {
        return inside(stack).map(aspect -> me.moonscenty.thaumicrekindled.aspect.AspectList.of(aspect, DRAUGHT))
                .orElse(me.moonscenty.thaumicrekindled.aspect.AspectList.EMPTY);
    }

    public static ItemStack filled(ItemStack from, Holder<Aspect> aspect) {
        ItemStack full = from.copyWithCount(1);
        full.set(ModDataComponents.ESSENTIA.get(), aspect);
        return full;
    }

    public static ItemStack emptied(ItemStack from) {
        ItemStack empty = from.copyWithCount(1);
        empty.remove(ModDataComponents.ESSENTIA.get());
        return empty;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        // original ItemEssence: filled from an alembic or a jar, poured only into a jar with room
        var there = level.getBlockEntity(context.getClickedPos());
        if (player == null || !(there instanceof me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity
                || there instanceof me.moonscenty.thaumicrekindled.block.entity.AlembicBlockEntity)) {
            return InteractionResult.PASS;
        }
        EssentiaHolder vessel = (EssentiaHolder) there;
        ItemStack held = context.getItemInHand();
        Optional<Holder<Aspect>> carrying = inside(held);
        if (carrying.isPresent() && !(there instanceof me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity jar
                && jar.amount() <= me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity.CAPACITY - DRAUGHT)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            // client-side guess so the arm swings; the server decides
            return carrying.map(vessel::wants).orElseGet(() -> aFullDraughtIn(vessel).isPresent())
                    ? InteractionResult.SUCCESS
                    : InteractionResult.PASS;
        }

        ItemStack back;
        if (carrying.isPresent()) {
            if (!moved(vessel, carrying.get(), true)) {
                return InteractionResult.PASS;
            }
            back = emptied(held);
        } else {
            Optional<Holder<Aspect>> drawn = aFullDraughtIn(vessel);
            if (drawn.isEmpty() || !moved(vessel, drawn.get(), false)) {
                return InteractionResult.PASS;
            }
            back = filled(held, drawn.get());
        }
        swap(player, context.getHand(), held, back);
        level.playSound(null, context.getClickedPos(), SoundEvents.GENERIC_SWIM, SoundSource.BLOCKS, 0.25F, 1.0F);
        return InteractionResult.CONSUME;
    }

    private static Optional<Holder<Aspect>> aFullDraughtIn(EssentiaHolder vessel) {
        return vessel.held().asMap().entrySet().stream()
                .filter(entry -> entry.getValue() >= DRAUGHT)
                .map(Map.Entry::getKey)
                .findFirst();
    }

    // tried rather than checked first: vessels may refuse for their own reasons, so shortfalls are handed back
    private static boolean moved(EssentiaHolder vessel, Holder<Aspect> aspect, boolean pouring) {
        int done = 0;
        while (done < DRAUGHT && (pouring ? vessel.accept(aspect) : vessel.release(aspect))) {
            done++;
        }
        if (done == DRAUGHT) {
            return true;
        }
        for (int one = 0; one < done; one++) {
            if (pouring) {
                vessel.release(aspect);
            } else {
                vessel.accept(aspect);
            }
        }
        return false;
    }

    private static void swap(Player player, InteractionHand hand, ItemStack held, ItemStack back) {
        held.shrink(1);
        if (held.isEmpty()) {
            player.setItemInHand(hand, back);
        } else if (!player.getInventory().add(back)) {
            player.drop(back, false);
        }
    }

}
