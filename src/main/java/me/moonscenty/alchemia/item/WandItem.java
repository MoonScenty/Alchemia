package me.moonscenty.alchemia.item;

import net.minecraft.world.level.block.state.BlockState;
import java.util.List;


import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.aspect.AspectList;
import me.moonscenty.alchemia.registry.ModAspects;
import me.moonscenty.alchemia.registry.ModBlocks;
import me.moonscenty.alchemia.registry.ModDataComponents;
import me.moonscenty.alchemia.registry.ModItems;
import me.moonscenty.alchemia.registry.ModSounds;
import me.moonscenty.alchemia.registry.ModWandParts;
import me.moonscenty.alchemia.wand.WandCap;
import me.moonscenty.alchemia.wand.WandRod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import me.moonscenty.alchemia.wand.Casting;
import me.moonscenty.alchemia.wand.Focus;
import me.moonscenty.alchemia.wand.FocusUpgrade;
import me.moonscenty.alchemia.wand.FocusUpgrades;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Blocks;

public class WandItem extends Item implements VisHolder {
    // vis is stored in hundredths so fractional cap discounts are not rounded away
    public static final int FINE = 100;
    // original WandRodPrimalOnUpdate: one vis per this many ticks, only below a tenth of capacity
    private static final int TRICKLE_EVERY = 200;
    private static final int PRIMAL_TRICKLE_EVERY = 50;
    private static final int TRICKLES_BELOW = 10;
    // per rank of frugal, and for a sceptre; original's value
    private static final float THRIFT = 0.1F;
    // original's value
    private static final double STAFF_HITS = 6.0;

    private static final int HELD_FOREVER = 72000;

    public WandItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static WandRod rod(ItemStack stack) {
        Holder<WandRod> rod = stack.get(ModDataComponents.WAND_ROD.get());
        return rod == null ? ModWandParts.WOOD.get() : rod.value();
    }

    public static boolean isStaff(ItemStack stack) {
        return stack.getItem() instanceof WandItem && rod(stack).staff();
    }

    public static WandCap cap(ItemStack stack) {
        Holder<WandCap> cap = stack.get(ModDataComponents.WAND_CAP.get());
        return cap == null ? ModWandParts.IRON.get() : cap.value();
    }

    // returns a copy; the component's stack must not be mutated
    public static ItemStack focus(ItemStack stack) {
        ItemContainerContents fitted = stack.get(ModDataComponents.WAND_FOCUS.get());
        return fitted == null ? ItemStack.EMPTY : fitted.copyOne();
    }

    public static void setFocus(ItemStack stack, ItemStack focus) {
        if (focus.isEmpty()) {
            stack.remove(ModDataComponents.WAND_FOCUS.get());
        } else {
            stack.set(ModDataComponents.WAND_FOCUS.get(),
                    ItemContainerContents.fromItems(java.util.List.of(focus.copy())));
        }
    }

    public static boolean isSceptre(ItemStack stack) {
        return stack.getItem() instanceof WandItem && stack.has(ModDataComponents.SCEPTRE.get());
    }

    public static ItemStack sceptre(Holder<WandRod> rod, Holder<WandCap> cap) {
        ItemStack sceptre = of(rod, cap);
        sceptre.set(ModDataComponents.SCEPTRE.get(), net.minecraft.util.Unit.INSTANCE);
        return sceptre;
    }

    public static ItemStack of(Holder<WandRod> rod, Holder<WandCap> cap) {
        ItemStack wand = new ItemStack(ModItems.WAND.get());
        wand.set(ModDataComponents.WAND_ROD.get(), rod);
        wand.set(ModDataComponents.WAND_CAP.get(), cap);
        return wand;
    }

    public static int capacity(ItemStack stack) {
        return isSceptre(stack) ? rod(stack).capacity() * 3 / 2 : rod(stack).capacity();
    }

    private static AspectList fine(ItemStack stack) {
        AspectList stored = stack.get(ModDataComponents.VIS.get());
        return stored == null ? AspectList.EMPTY : stored;
    }

    @Override
    public int held(ItemStack stack, Holder<Aspect> aspect) {
        return fine(stack).get(aspect) / FINE;
    }

    // discounts are applied at payment, so quoted prices stay the base cost
    @Override
    public void take(ItemStack stack, AspectList cost, Player player, Spending why) {
        AspectList left = fine(stack);
        for (Holder<Aspect> aspect : cost.sortedByName()) {
            left = left.withAmount(aspect, Math.max(0, left.get(aspect) - asked(stack, cost, player, why, aspect)));
        }
        stack.set(ModDataComponents.VIS.get(), left);
    }

    @Override
    public boolean holds(ItemStack stack, AspectList cost, Player player, Spending why) {
        AspectList have = fine(stack);
        for (Holder<Aspect> aspect : cost.sortedByName()) {
            if (have.get(aspect) < asked(stack, cost, player, why, aspect)) {
                return false;
            }
        }
        return true;
    }

    // original: crafting prices are whole vis (consumeAllVisCrafting), focus prices already hundredths
    private static int asked(ItemStack stack, AspectList cost, Player player, Spending why, Holder<Aspect> aspect) {
        int base = cost.get(aspect) * (why == Spending.CRAFTING ? FINE : 1);
        return (int) (base * rate(stack, player, why, aspect));
    }

    @Override
    public float priceRate(ItemStack stack, Player player, Spending why, Holder<Aspect> aspect) {
        return rate(stack, player, why, aspect);
    }

    private static float rate(ItemStack stack, Player player, Spending why, Holder<Aspect> aspect) {
        float rate = VisDiscount.rate(cap(stack).discount(aspect), player, aspect);
        if (isSceptre(stack)) {
            rate -= THRIFT;
        }
        if (why == Spending.WORKING) {
            rate -= FocusUpgrades.level(focus(stack), FocusUpgrade.FRUGAL) * THRIFT;
        }
        return Math.max(VisDiscount.LEAST, rate);
    }

    // original consumeAllVis for crafting: hundredths, discounted, all or none
    public static boolean spendFine(ItemStack stack, AspectList cost, Player player) {
        AspectList have = fine(stack);
        AspectList asked = AspectList.EMPTY;
        for (Holder<Aspect> aspect : cost.sortedByName()) {
            int each = (int) (cost.get(aspect) * rate(stack, player, Spending.CRAFTING, aspect));
            if (have.get(aspect) < each) {
                return false;
            }
            asked = asked.add(aspect, each);
        }
        for (Holder<Aspect> aspect : asked.sortedByName()) {
            have = have.withAmount(aspect, have.get(aspect) - asked.get(aspect));
        }
        stack.set(ModDataComponents.VIS.get(), have);
        return true;
    }

    public static ItemStack brimming(ItemStack stack) {
        AspectList full = AspectList.EMPTY;
        for (Holder<Aspect> aspect : ModAspects.primals()) {
            full = full.add(aspect, capacity(stack) * FINE);
        }
        stack.set(ModDataComponents.VIS.get(), full);
        return stack;
    }

    public static void addVis(ItemStack stack, Holder<Aspect> aspect, int points) {
        put(stack, aspect, points * FINE);
    }

    // original addVis(stack, aspect, amount, doit): what would not fit, in whole points
    public static int addVis(ItemStack stack, Holder<Aspect> aspect, int points, boolean doIt) {
        if (!aspect.value().isPrimal()) {
            return points;
        }
        int store = fine(stack).get(aspect) + points * FINE;
        int leftover = Math.max(store - capacity(stack) * FINE, 0);
        if (doIt) {
            put(stack, aspect, points * FINE);
        }
        return leftover / FINE;
    }

    public static java.util.List<Holder<Aspect>> withRoom(ItemStack stack) {
        return ModAspects.primals().stream()
                .filter(aspect -> fine(stack).get(aspect) < capacity(stack) * FINE).toList();
    }

    // in hundredths, as the vis net counts
    public static int room(ItemStack stack, Holder<Aspect> aspect) {
        return Math.max(0, capacity(stack) * FINE - fine(stack).get(aspect));
    }

    public static void addFine(ItemStack stack, Holder<Aspect> aspect, int amount) {
        put(stack, aspect, amount);
    }

    private static int put(ItemStack stack, Holder<Aspect> aspect, int amount) {
        if (!aspect.value().isPrimal()) {
            return amount;
        }
        int room = capacity(stack) * FINE;
        AspectList stored = fine(stack);
        int after = Math.min(room, stored.get(aspect) + amount);
        stack.set(ModDataComponents.VIS.get(), stored.withAmount(aspect, after));
        return Math.max(0, stored.get(aspect) + amount - room);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (level.isClientSide || !(holder instanceof Player player)) {
            return;
        }
        trickle(stack, player);
    }

    private static void trickle(ItemStack stack, Player player) {
        java.util.List<Holder<Aspect>> trickles = rod(stack).trickles();
        if (trickles.isEmpty()
                || player.tickCount % (trickles.size() > 1 ? PRIMAL_TRICKLE_EVERY : TRICKLE_EVERY) != 0) {
            return;
        }
        java.util.List<Holder<Aspect>> low = trickles.stream()
                .filter(aspect -> fine(stack).get(aspect) < capacity(stack) * FINE / TRICKLES_BELOW).toList();
        if (!low.isEmpty()) {
            put(stack, low.get(player.getRandom().nextInt(low.size())), FINE);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack wand = player.getItemInHand(hand);
        Focus focus = Casting.fitted(wand);
        if (focus == null || player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(wand);
        }
        if (focus.perTick()) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(wand);
        }
        ServerLevel served = Casting.served(level);
        boolean went = served != null && Casting.cast(served, player, wand, 0);
        if (went) {
            player.swing(hand, true);
        }
        // consume even when nothing fired, so the use doesn't fall through to block placement
        return InteractionResultHolder.sidedSuccess(wand, level.isClientSide);
    }

    @Override
    public boolean onEntitySwing(ItemStack wand, LivingEntity swinger, net.minecraft.world.InteractionHand hand) {
        if (swinger.level() instanceof ServerLevel served && swinger instanceof Player player
                && focus(wand).is(ModItems.FOCI.get("trade").get())) {
            me.moonscenty.alchemia.wand.spell.Swapping.swing(served, player, wand);
        }
        return false;
    }

    @Override
    public void onUseTick(Level level, LivingEntity using, ItemStack wand, int remaining) {
        if (!(using instanceof Player caster)) {
            return;
        }
        if (me.moonscenty.alchemia.aura.node.NodeTapping.tapping(caster)) {
            me.moonscenty.alchemia.aura.node.NodeTapping.tick(caster, wand, remaining);
            return;
        }
        ServerLevel served = Casting.served(level);
        if (served == null) {
            return;
        }
        Focus focus = Casting.fitted(wand);
        if (focus == null || !VisHolder.canPay(wand, focus.cost(), caster, Spending.WORKING)) {
            caster.stopUsingItem();
            return;
        }
        Casting.cast(served, caster, wand, getUseDuration(wand, using) - remaining);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity using) {
        if (me.moonscenty.alchemia.aura.node.NodeTapping.tapping(using)) {
            return HELD_FOREVER;
        }
        Focus focus = Casting.fitted(stack);
        return focus != null && focus.perTick() ? HELD_FOREVER : 0;
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity using, int remaining) {
        me.moonscenty.alchemia.aura.node.NodeTapping.stop(using);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (context.getPlayer() != null && me.moonscenty.alchemia.block.Warding.unward(context.getLevel(),
                context.getClickedPos(), context.getPlayer())) {
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        if (context.getPlayer() != null
                && me.moonscenty.alchemia.aura.node.NodeTapping.start(context.getPlayer(), context.getHand(), pos)) {
            return InteractionResult.CONSUME;
        }

        if (level.getBlockState(pos).is(Blocks.BOOKSHELF) && focus(context.getItemInHand()).isEmpty()) {
            if (!level.isClientSide) {
                level.removeBlock(pos, false);
                drop(level, pos, new ItemStack(ModItems.THAUMONOMICON.get()));
                level.playSound(null, pos, ModSounds.WAND.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                level.playSound(null, pos, ModSounds.POOF.get(), SoundSource.BLOCKS, 0.4F,
                        1.0F + (float) level.random.nextGaussian() * 0.05F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        BlockState reservoir = level.getBlockState(pos);
        if (reservoir.getBlock() instanceof me.moonscenty.alchemia.block.EssentiaReservoirBlock) {
            if (!level.isClientSide) {
                me.moonscenty.alchemia.block.EssentiaReservoirBlock.turn(level, pos, reservoir, context.getClickedFace(),
                        context.getPlayer() != null && context.getPlayer().isShiftKeyDown());
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (level.getBlockEntity(pos) instanceof me.moonscenty.alchemia.block.entity.ArcaneBoreBlockEntity bore) {
            if (!level.isClientSide) {
                bore.aim(context.getClickedFace());
                level.playSound(null, pos, ModSounds.TOOL.get(), SoundSource.BLOCKS, 0.5F,
                        0.9F + level.random.nextFloat() * 0.2F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.getBlockState(pos).getBlock() instanceof me.moonscenty.alchemia.block.ArcaneBoreBaseBlock
                && context.getClickedFace().getAxis().isHorizontal()) {
            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(
                        me.moonscenty.alchemia.block.ArcaneBoreBaseBlock.FACING, context.getClickedFace()));
                level.playSound(null, pos, ModSounds.TOOL.get(), SoundSource.BLOCKS, 0.3F,
                        1.9F + level.random.nextFloat() * 0.2F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        BlockState clicked = level.getBlockState(pos);
        if (context.getPlayer() != null && clicked.is(ModBlocks.ELDRITCH_ALTAR.get())
                && me.moonscenty.alchemia.block.eldritch.Oculus.open(level, pos, context.getPlayer(),
                        context.getItemInHand())) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (context.getPlayer() != null
                && (clicked.is(Blocks.OBSIDIAN) || clicked.is(Blocks.NETHER_BRICKS) || clicked.is(Blocks.IRON_BARS))
                && me.moonscenty.alchemia.block.InfernalFurnaceBlock.form(level, pos, context.getPlayer(),
                        context.getItemInHand())) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (context.getPlayer() != null && clicked.is(ModBlocks.NODE_JAR.get())
                && me.moonscenty.alchemia.block.NodeJarBlock.release(level, pos, context.getPlayer())) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (context.getPlayer() != null && clicked.is(Blocks.GLASS)
                && me.moonscenty.alchemia.block.NodeJarBlock.form(level, pos, context.getPlayer(),
                        context.getItemInHand())) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // original triggers on either kind of construct
        if (context.getPlayer() != null
                && (level.getBlockState(pos).is(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get())
                        || level.getBlockState(pos).is(ModBlocks.ALCHEMICAL_CONSTRUCT.get()))
                && me.moonscenty.alchemia.block.AdvancedAlchemicalFurnaceBlock.form(level, pos, context.getPlayer(),
                        context.getItemInHand())) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (context.getPlayer() != null && me.moonscenty.alchemia.block.ThaumatoriumBlock.form(level, pos,
                context.getClickedFace(), context.getPlayer(), context.getItemInHand())) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // any cauldron, full or empty; its contents are discarded
        if (level.getBlockState(pos).getBlock() instanceof AbstractCauldronBlock) {
            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, ModBlocks.CRUCIBLE.get().defaultBlockState());
                level.playSound(null, pos, ModSounds.WAND.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                level.blockEvent(pos, ModBlocks.CRUCIBLE.get(), me.moonscenty.alchemia.block.entity.CrucibleBlockEntity.FORMED, 1);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    private static void drop(Level level, BlockPos pos, ItemStack stack) {
        ItemEntity item = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, stack);
        item.setDeltaMovement(0, 0, 0);
        level.addFreshEntity(item);
    }

    @Override
    public Component getName(ItemStack stack) {
        String kind = isStaff(stack) ? "item.alchemia.staff.named"
                : isSceptre(stack) ? "item.alchemia.sceptre.named" : "item.alchemia.wand.named";
        return Component.translatable(kind,
                cap(stack).displayName(), rod(stack).displayName());
    }

    @Override
    public net.minecraft.world.item.component.ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        if (!isStaff(stack)) {
            return super.getDefaultAttributeModifiers(stack);
        }
        return net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                        new net.minecraft.world.entity.ai.attributes.AttributeModifier(BASE_ATTACK_DAMAGE_ID,
                                STAFF_HITS, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation
                                        .ADD_VALUE),
                        net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        ItemStack fitted = focus(stack);
        if (!fitted.isEmpty()) {
            lines.add(Component.translatable("item.alchemia.wand.focus", fitted.getHoverName())
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        int room = capacity(stack);
        for (Holder<Aspect> aspect : ModAspects.primals()) {
            int have = held(stack, aspect);
            if (have > 0) {
                lines.add(Component.translatable("item.alchemia.wand.vis",
                                aspect.value().displayName(), have, room)
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        if (cap(stack).discount() != 1.0F) {
            lines.add(Component.translatable("item.alchemia.wand.discount",
                            Math.round((cap(stack).discount() - 1.0F) * 100))
                    .withStyle(cap(stack).discount() < 1.0F ? ChatFormatting.GREEN : ChatFormatting.RED));
        }
        WandCap cap = cap(stack);
        if (!cap.special().isEmpty() && cap.specialDiscount() != cap.discount()) {
            Component named = cap.special().stream()
                    .map(key -> ModAspects.REGISTRY.getHolder(key).map(aspect -> aspect.value().displayName())
                            .orElse(Component.literal(key.location().getPath())))
                    .reduce((a, b) -> a.copy().append(", ").append(b)).orElse(Component.empty());
            lines.add(Component.translatable("item.alchemia.wand.discount_for", named,
                            Math.round((cap.specialDiscount() - 1.0F) * 100))
                    .withStyle(cap.specialDiscount() < 1.0F ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !fine(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int room = capacity(stack) * FINE;
        int most = 0;
        for (Holder<Aspect> aspect : ModAspects.primals()) {
            most = Math.max(most, fine(stack).get(aspect));
        }
        return Math.round(13.0F * most / room);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        Holder<Aspect> fullest = ModAspects.primals().get(0);
        for (Holder<Aspect> aspect : ModAspects.primals()) {
            if (fine(stack).get(aspect) > fine(stack).get(fullest)) {
                fullest = aspect;
            }
        }
        return fullest.value().color();
    }
}
