package me.moonscenty.alchemia.client;

import me.moonscenty.alchemia.Alchemia;
import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.item.VisHolder;
import me.moonscenty.alchemia.item.WandItem;
import me.moonscenty.alchemia.item.WarpingGear;
import me.moonscenty.alchemia.registry.ModAspects;
import me.moonscenty.alchemia.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

// original's extra tooltip lines
@EventBusSubscriber(modid = Alchemia.MODID, value = Dist.CLIENT)
public final class ItemTooltips {
    private static final java.text.DecimalFormat TENTHS = new java.text.DecimalFormat("#######.#");
    private static final java.text.DecimalFormat HUNDREDTHS = new java.text.DecimalFormat("#####.##");
    private static final int CHARM_LINES = 5;

    private ItemTooltips() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        var lines = event.getToolTip();
        if (player != null) {
            int warp = WarpingGear.of(stack, player);
            if (warp > 0) {
                lines.add(Component.translatable("item.alchemia.warping", warp).withStyle(ChatFormatting.DARK_PURPLE));
            }
        }
        if (stack.getItem() instanceof me.moonscenty.alchemia.item.ManaBeanItem && player != null) {
            var knowledge = me.moonscenty.alchemia.player.PlayerKnowledge.of(player);
            me.moonscenty.alchemia.item.ManaBeanItem.inside(stack).ifPresent(aspect -> lines.add(
                    knowledge.knows(aspect) ? Component.translatable("item.alchemia.thaumostatic_harness.holds",
                            aspect.value().displayName(), 1) : Component.translatable("item.alchemia.unknown_aspect")));
        }
        if (stack.getItem() instanceof me.moonscenty.alchemia.item.ThaumostaticHarnessItem && player != null) {
            harnessJar(lines, stack, player);
        }
        var jarred = stack.get(me.moonscenty.alchemia.registry.ModDataComponents.JARRED_NODE.get());
        if (jarred != null && player != null) {
            jarredNode(lines, jarred, player);
        }
        if (stack.getItem() instanceof WandItem wand && player != null) {
            wandCosts(lines, wand, stack, player);
        }
        if (stack.is(ModItems.METAL_TOOLS.get("void_sword").get())) {
            lines.add(Component.translatable("item.alchemia.sapless").withStyle(ChatFormatting.GOLD));
        }
        if (stack.getItem() instanceof me.moonscenty.alchemia.item.LootBagItem) {
            lines.add(Component.translatable("item.alchemia.loot_bag.use").withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.PRIMAL_CHARM.get()) && player != null) {
            // original: the line changes every few seconds
            var roll = net.minecraft.util.RandomSource.create(player.getId() + player.tickCount / 120);
            if (roll.nextInt(200) < 25) {
                lines.add(Component.translatable("item.alchemia.primal_charm." + roll.nextInt(CHARM_LINES))
                        .withStyle(ChatFormatting.GOLD));
            }
        }
        if (stack.getItem() instanceof me.moonscenty.alchemia.item.ThaumometerItem) {
            lines.add(Component.translatable("item.alchemia.thaumometer.key",
                    WandKeys.CHANGE_FOCUS.getTranslatedKeyMessage()).withStyle(ChatFormatting.DARK_PURPLE));
        }
    }

    // original: what the wand charges for each primal, as a share of the price, and what the fitted focus costs
    // original: what the stored jar holds, unknown aspects hidden
    private static void harnessJar(java.util.List<Component> lines, ItemStack harness, Player player) {
        ItemStack jar = me.moonscenty.alchemia.item.ThaumostaticHarnessItem.jar(harness);
        var inside = jar.get(me.moonscenty.alchemia.registry.ModDataComponents.CONTENTS.get());
        if (inside == null) {
            return;
        }
        var knowledge = me.moonscenty.alchemia.player.PlayerKnowledge.of(player);
        for (Holder<Aspect> aspect : inside.sortedByAmount()) {
            lines.add(knowledge.knows(aspect)
                    ? Component.translatable("item.alchemia.thaumostatic_harness.holds", aspect.value().displayName(),
                            inside.get(aspect))
                    : Component.translatable("item.alchemia.unknown_aspect"));
        }
    }

    // original ItemJarNode: the node's kind, then its aspects, unknown ones hidden
    private static void jarredNode(java.util.List<Component> lines, me.moonscenty.alchemia.aura.node.JarredNode node,
            Player player) {
        Component kind = node.type().displayName();
        lines.add(node.modifier().map(modifier -> Component.empty().append(kind).append(", ")
                .append(modifier.displayName())).orElse(Component.empty().append(kind)).withStyle(ChatFormatting.BLUE));
        var knowledge = me.moonscenty.alchemia.player.PlayerKnowledge.of(player);
        for (Holder<Aspect> aspect : node.aspects().sortedByName()) {
            lines.add(knowledge.knows(aspect)
                    ? Component.translatable("item.alchemia.thaumostatic_harness.holds", aspect.value().displayName(),
                            node.aspects().get(aspect))
                    : Component.translatable("item.alchemia.unknown_aspect"));
        }
    }

    private static void wandCosts(java.util.List<Component> lines, WandItem wand, ItemStack stack, Player player) {
        ItemStack fitted = WandItem.focus(stack);
        var focus = fitted.getItem() instanceof me.moonscenty.alchemia.item.FocusItem item ? item.focus(fitted) : null;
        int total = 0;
        int counted = 0;
        for (Holder<Aspect> primal : ModAspects.primals()) {
            float rate = wand.priceRate(stack, player, VisHolder.Spending.WORKING, primal);
            total += Math.round(rate * 100.0F);
            counted++;
            if (Screen.hasShiftDown()) {
                Component line = Component.translatable("item.alchemia.wand.vis_cost", primal.value().displayName(),
                        TENTHS.format(rate * 100.0F));
                if (focus != null && focus.cost().get(primal) > 0) {
                    line = Component.empty().append(line).append(Component.translatable(focus.perTick()
                                    ? "item.alchemia.wand.focus_cost_tick" : "item.alchemia.wand.focus_cost",
                            HUNDREDTHS.format(focus.cost().get(primal) * rate / WandItem.FINE)));
                }
                lines.add(Component.empty().append(line).withStyle(ChatFormatting.GRAY));
            }
        }
        if (!Screen.hasShiftDown() && counted > 0) {
            lines.add(Component.translatable("item.alchemia.wand.vis_cost_average", total / counted)
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        }
    }
}
