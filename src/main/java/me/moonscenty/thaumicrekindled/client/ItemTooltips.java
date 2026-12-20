package me.moonscenty.thaumicrekindled.client;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.item.VisHolder;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.item.WarpingGear;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

// original's extra tooltip lines
@EventBusSubscriber(modid = ThaumicRekindled.MODID, value = Dist.CLIENT)
public final class ItemTooltips {
    private static final java.text.DecimalFormat HUNDREDTHS = new java.text.DecimalFormat("#######.##");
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
                lines.add(Component.translatable("item.thaumicrekindled.warping", warp).withStyle(ChatFormatting.DARK_PURPLE));
            }
        }
        if (stack.getItem() instanceof me.moonscenty.thaumicrekindled.item.ManaBeanItem && player != null) {
            var knowledge = me.moonscenty.thaumicrekindled.player.PlayerKnowledge.of(player);
            me.moonscenty.thaumicrekindled.item.ManaBeanItem.inside(stack).ifPresent(aspect -> lines.add(
                    knowledge.knows(aspect) ? Component.translatable("item.thaumicrekindled.thaumostatic_harness.holds",
                            aspect.value().displayName(), 1) : Component.translatable("item.thaumicrekindled.unknown_aspect")));
        }
        if (stack.getItem() instanceof me.moonscenty.thaumicrekindled.item.JarBlockItem && player != null) {
            jar(lines, stack, player);
        }
        if (stack.getItem() instanceof me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem && player != null) {
            harnessJar(lines, stack, player);
        }
        var jarred = stack.get(me.moonscenty.thaumicrekindled.registry.ModDataComponents.JARRED_NODE.get());
        if (jarred != null && player != null) {
            jarredNode(lines, jarred, player);
        }
        if (player != null) {
            essence(lines, stack, player);
        }
        if (stack.getItem() instanceof WandItem wand && player != null) {
            wand(lines, wand, stack, player);
        }
        if (stack.is(ModItems.ELDRITCH_EYE.get())) {
            lines.add(Component.translatable("item.thaumicrekindled.eldritch_eye.tooltip").withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (stack.is(ModItems.METAL_TOOLS.get("void_sword").get())) {
            lines.add(Component.translatable("item.thaumicrekindled.sapless").withStyle(ChatFormatting.GOLD));
        }
        if (stack.getItem() instanceof me.moonscenty.thaumicrekindled.item.LootBagItem) {
            lines.add(Component.translatable("item.thaumicrekindled.loot_bag.use").withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.PRIMAL_CHARM.get()) && player != null) {
            // original: the line changes every few seconds
            var roll = net.minecraft.util.RandomSource.create(player.getId() + player.tickCount / 120);
            if (roll.nextInt(200) < 25) {
                lines.add(Component.translatable("item.thaumicrekindled.primal_charm." + roll.nextInt(CHARM_LINES))
                        .withStyle(ChatFormatting.GOLD));
            }
        }
    }

    // original: what the wand charges for each primal, as a share of the price, and what the fitted focus costs
    // original: what the stored jar holds, unknown aspects hidden
    private static void harnessJar(java.util.List<Component> lines, ItemStack harness, Player player) {
        ItemStack jar = me.moonscenty.thaumicrekindled.item.ThaumostaticHarnessItem.jar(harness);
        var inside = jar.get(me.moonscenty.thaumicrekindled.registry.ModDataComponents.CONTENTS.get());
        if (inside == null) {
            return;
        }
        var knowledge = me.moonscenty.thaumicrekindled.player.PlayerKnowledge.of(player);
        // original addInformation: by name, above the discount lines
        int at = Math.min(1, lines.size());
        for (Holder<Aspect> aspect : inside.sortedByName()) {
            lines.add(at++, knowledge.knows(aspect)
                    ? Component.translatable("item.thaumicrekindled.thaumostatic_harness.holds", aspect.value().displayName(),
                            inside.get(aspect))
                    : Component.translatable("item.thaumicrekindled.unknown_aspect"));
        }
    }

    // original ItemJarFilled: each aspect and amount, then the label in purple; unknown ones hidden
    private static void jar(java.util.List<Component> lines, ItemStack jar, Player player) {
        var knowledge = me.moonscenty.thaumicrekindled.player.PlayerKnowledge.of(player);
        var inside = jar.get(me.moonscenty.thaumicrekindled.registry.ModDataComponents.CONTENTS.get());
        if (inside != null) {
            for (Holder<Aspect> aspect : inside.sortedByName()) {
                lines.add(knowledge.knows(aspect)
                        ? Component.translatable("item.thaumicrekindled.thaumostatic_harness.holds",
                                aspect.value().displayName(), inside.get(aspect))
                        : Component.translatable("item.thaumicrekindled.unknown_aspect"));
            }
        }
        Holder<Aspect> label = jar.get(me.moonscenty.thaumicrekindled.registry.ModDataComponents.ESSENTIA.get());
        if (label != null) {
            lines.add((knowledge.knows(label) ? Component.empty().append(label.value().displayName())
                    : Component.translatable("item.thaumicrekindled.unknown_aspect")).withStyle(ChatFormatting.DARK_PURPLE));
        }
    }

    // original ItemJarNode: the node's kind, then its aspects, unknown ones hidden
    private static void jarredNode(java.util.List<Component> lines, me.moonscenty.thaumicrekindled.aura.node.JarredNode node,
            Player player) {
        Component kind = node.type().displayName();
        lines.add(node.modifier().map(modifier -> Component.empty().append(kind).append(", ")
                .append(modifier.displayName())).orElse(Component.empty().append(kind)).withStyle(ChatFormatting.BLUE));
        var knowledge = me.moonscenty.thaumicrekindled.player.PlayerKnowledge.of(player);
        for (Holder<Aspect> aspect : node.aspects().sortedByName()) {
            lines.add(knowledge.knows(aspect)
                    ? Component.translatable("item.thaumicrekindled.thaumostatic_harness.holds", aspect.value().displayName(),
                            node.aspects().get(aspect))
                    : Component.translatable("item.thaumicrekindled.unknown_aspect"));
        }
    }

    // original ItemWandCasting.addInformation: gold capacity first, then the vis, then the focus
    private static void wand(java.util.List<Component> lines, WandItem wand, ItemStack stack, Player player) {
        ItemStack fitted = WandItem.focus(stack);
        var focus = fitted.getItem() instanceof me.moonscenty.thaumicrekindled.item.FocusItem item ? item.focus(fitted) : null;
        int at = Math.min(1, lines.size());
        java.util.List<Component> added = new java.util.ArrayList<>();
        MutableComponent amounts = Component.empty();
        int total = 0;
        int counted = 0;
        if (WandItem.hasVis(stack)) {
            for (var primal : PRIMAL_COLOURS.entrySet()) {
                Holder<Aspect> aspect = primal.getKey().get();
                float rate = wand.priceRate(stack, player, VisHolder.Spending.WORKING, aspect);
                String amount = HUNDREDTHS.format(WandItem.heldFine(stack, aspect) / (double) WandItem.FINE);
                counted++;
                total += (int) (rate * 100.0F);
                if (Screen.hasShiftDown()) {
                    MutableComponent line = Component.literal(" ")
                            .append(aspect.value().displayName().copy().withStyle(primal.getValue()))
                            .append(" x " + amount + ", ")
                            .append(Component.translatable("item.thaumicrekindled.wand.vis_cost", HUNDREDTHS.format(rate * 100.0F))
                                    .withStyle(ChatFormatting.ITALIC));
                    int each = focus == null ? 0 : focus.cost().get(aspect);
                    if (each > 0) {
                        line.append(Component.translatable(focus.chargedByTheTick()
                                        ? "item.thaumicrekindled.wand.focus_cost_tick" : "item.thaumicrekindled.wand.focus_cost",
                                HUNDREDTHS.format(each * rate / 100.0F)));
                    }
                    added.add(line);
                } else {
                    if (counted > 1) {
                        amounts.append(" | ");
                    }
                    amounts.append(Component.literal(amount).withStyle(primal.getValue()));
                }
            }
        }
        MutableComponent capacity = Component.translatable("item.thaumicrekindled.wand.capacity", WandItem.capacity(stack))
                .withStyle(ChatFormatting.GOLD);
        if (!Screen.hasShiftDown() && counted > 0) {
            added.add(amounts);
            capacity.append(Component.translatable("item.thaumicrekindled.wand.vis_cost_average", total / counted)
                    .withStyle(ChatFormatting.WHITE));
        }
        added.add(0, capacity);
        if (!fitted.isEmpty()) {
            added.add(fitted.getHoverName().copy().withStyle(ChatFormatting.BOLD, ChatFormatting.ITALIC,
                    ChatFormatting.GREEN));
            if (Screen.hasShiftDown()) {
                me.moonscenty.thaumicrekindled.item.FocusItem.worked(fitted, added);
            }
        }
        lines.addAll(at, added);
    }

    private static final java.util.Map<java.util.function.Supplier<Holder<Aspect>>, ChatFormatting> PRIMAL_COLOURS =
            new java.util.LinkedHashMap<>();

    static {
        PRIMAL_COLOURS.put(() -> ModAspects.AIR, ChatFormatting.YELLOW);
        PRIMAL_COLOURS.put(() -> ModAspects.EARTH, ChatFormatting.DARK_GREEN);
        PRIMAL_COLOURS.put(() -> ModAspects.FIRE, ChatFormatting.RED);
        PRIMAL_COLOURS.put(() -> ModAspects.WATER, ChatFormatting.DARK_AQUA);
        PRIMAL_COLOURS.put(() -> ModAspects.ORDER, ChatFormatting.GRAY);
        PRIMAL_COLOURS.put(() -> ModAspects.ENTROPY, ChatFormatting.DARK_GRAY);
    }


    // original ItemEssence, ItemWispEssence, ItemCrystalEssence: "aspect x amount", unknown ones hidden
    private static void essence(java.util.List<Component> lines, ItemStack stack, Player player) {
        int amount;
        String key;
        if (stack.is(ModItems.PHIAL.get())) {
            amount = me.moonscenty.thaumicrekindled.item.PhialItem.DRAUGHT;
            key = "item.thaumicrekindled.aspect_amount";
        } else if (stack.is(ModItems.WISPY_ESSENCE.get())) {
            amount = me.moonscenty.thaumicrekindled.item.WispyEssenceItem.HOLDS;
            key = "item.thaumicrekindled.aspect_amount_tight";
        } else if (stack.is(ModItems.CRYSTALLIZED_ESSENCE.get())) {
            amount = 1;
            key = "item.thaumicrekindled.aspect_amount_tight";
        } else {
            return;
        }
        Holder<Aspect> aspect = stack.get(me.moonscenty.thaumicrekindled.registry.ModDataComponents.ESSENTIA.get());
        if (aspect == null) {
            return;
        }
        lines.add(me.moonscenty.thaumicrekindled.player.PlayerKnowledge.of(player).knows(aspect)
                ? Component.translatable(key, aspect.value().displayName(), amount)
                : Component.translatable("item.thaumicrekindled.unknown_aspect"));
    }
}