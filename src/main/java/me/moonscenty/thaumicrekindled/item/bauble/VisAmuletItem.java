package me.moonscenty.thaumicrekindled.item.bauble;

import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aura.visnet.VisRelayBlockEntity;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import top.theillusivec4.curios.api.SlotContext;

// TC4 ItemAmuletVis: holds vis of its own, fills the wand in hand and tops up at a vis relay
public class VisAmuletItem extends BaubleItem {
    public static final int EVERY = 5;
    public static final int STEP = 5;
    private static final double RELAY_REACH = 26.0;

    private final int capacity;
    private final boolean found;

    public VisAmuletItem(Properties properties, int capacity, boolean found) {
        super(properties);
        this.capacity = capacity;
        this.found = found;
    }

    // in hundredths
    public static int capacity(ItemStack stack) {
        return stack.getItem() instanceof VisAmuletItem amulet ? amulet.capacity : 0;
    }

    public static AspectList stored(ItemStack stack) {
        AspectList stored = stack.get(ModDataComponents.VIS.get());
        return stored == null ? AspectList.EMPTY : stored;
    }

    public static int room(ItemStack stack, Holder<Aspect> aspect) {
        return Math.max(0, capacity(stack) - stored(stack).get(aspect));
    }

    public static void add(ItemStack stack, Holder<Aspect> aspect, int amount) {
        AspectList stored = stored(stack);
        stack.set(ModDataComponents.VIS.get(), stored.withAmount(aspect,
                Math.max(0, Math.min(capacity(stack), stored.get(aspect) + amount))));
    }

    // all of it or none, as the original's consumeAllVis
    public static boolean spend(ItemStack stack, AspectList cost) {
        AspectList stored = stored(stack);
        for (Holder<Aspect> aspect : cost.sortedByName()) {
            if (stored.get(aspect) < cost.get(aspect)) {
                return false;
            }
        }
        for (Holder<Aspect> aspect : cost.sortedByName()) {
            stored = stored.withAmount(aspect, stored.get(aspect) - cost.get(aspect));
        }
        stack.set(ModDataComponents.VIS.get(), stored);
        return true;
    }

    @Override
    public void curioTick(SlotContext slot, ItemStack stack) {
        if (!(slot.entity() instanceof Player player) || player.level().isClientSide
                || player.tickCount % EVERY != 0) {
            return;
        }
        ItemStack wand = player.getMainHandItem();
        if (wand.getItem() instanceof WandItem) {
            for (Holder<Aspect> aspect : ModAspects.primals()) {
                int moved = Math.min(STEP, Math.min(WandItem.room(wand, aspect), stored(stack).get(aspect)));
                if (moved > 0) {
                    add(stack, aspect, -moved);
                    WandItem.addFine(wand, aspect, moved);
                }
            }
        }
        VisRelayBlockEntity relay = VisRelayBlockEntity.nearest(player);
        if (relay == null) {
            return;
        }
        if (relay.getBlockPos().getCenter().distanceTo(player.position()) >= RELAY_REACH) {
            VisRelayBlockEntity.forget(player);
            return;
        }
        for (Holder<Aspect> aspect : ModAspects.primals()) {
            int room = room(stack, aspect);
            if (room <= 0) {
                continue;
            }
            int drawn = relay.consumeVis(aspect, Math.min(STEP, room));
            if (drawn > 0) {
                add(stack, aspect, drawn);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (found) {
            tooltip.add(Component.translatable("item.thaumicrekindled.vis_stone.text").withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable("item.thaumicrekindled.vis_amulet.capacity", capacity / WandItem.FINE)
                .withStyle(ChatFormatting.GOLD));
        for (Holder<Aspect> aspect : ModAspects.primals()) {
            int have = stored(stack).get(aspect);
            if (have > 0) {
                tooltip.add(Component.translatable("item.thaumicrekindled.vis_amulet.vis", aspect.value().displayName(),
                        String.format(java.util.Locale.ROOT, "%.1f", have / (float) WandItem.FINE))
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }
}
