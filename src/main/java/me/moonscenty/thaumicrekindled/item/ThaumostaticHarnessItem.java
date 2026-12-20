package me.moonscenty.thaumicrekindled.item;

import java.util.List;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.menu.HarnessMenu;
import me.moonscenty.thaumicrekindled.registry.ModArmorMaterials;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

public class ThaumostaticHarnessItem extends ArmorItem implements VisDiscount {
    // original: ticks of flight a point of potentia buys, cut by the girdle
    public static final int TICKS_A_POINT = 360;
    public static final float GIRDLE = 0.8F;
    private static final int DISCOUNT = 2;
    private static final int AIR_DISCOUNT = 5;

    public ThaumostaticHarnessItem(Properties properties) {
        super(ModArmorMaterials.HARNESS, Type.CHESTPLATE, properties.durability(400).rarity(Rarity.EPIC));
    }

    public static ItemStack jar(ItemStack harness) {
        ItemContainerContents stored = harness.get(ModDataComponents.HARNESS_JAR.get());
        return stored == null ? ItemStack.EMPTY : stored.copyOne();
    }

    public static void setJar(ItemStack harness, ItemStack jar) {
        if (jar.isEmpty()) {
            harness.remove(ModDataComponents.HARNESS_JAR.get());
        } else {
            harness.set(ModDataComponents.HARNESS_JAR.get(), ItemContainerContents.fromItems(List.of(jar.copy())));
        }
    }

    public static boolean fuels(ItemStack jar) {
        return jar.getItem() instanceof JarBlockItem
                && jar.getOrDefault(ModDataComponents.CONTENTS.get(), AspectList.EMPTY).get(ModAspects.ENERGY) > 0;
    }

    public static int fuel(ItemStack harness) {
        ItemStack jar = jar(harness);
        return jar.getItem() instanceof JarBlockItem
                ? jar.getOrDefault(ModDataComponents.CONTENTS.get(), AspectList.EMPTY).get(ModAspects.ENERGY) : 0;
    }

    // original expendCharge: a tick of flight, a point from the jar each time the charge runs out
    public static boolean burn(ItemStack harness, boolean girdle) {
        int fuel = fuel(harness);
        if (fuel <= 0) {
            return false;
        }
        int charge = harness.getOrDefault(ModDataComponents.HARNESS_CHARGE.get(), 0);
        if (charge < TICKS_A_POINT * (girdle ? GIRDLE : 1.0F)) {
            harness.set(ModDataComponents.HARNESS_CHARGE.get(), charge + 1);
            return true;
        }
        harness.set(ModDataComponents.HARNESS_CHARGE.get(), 0);
        ItemStack jar = jar(harness);
        if (--fuel > 0) {
            jar.set(ModDataComponents.CONTENTS.get(), AspectList.of(ModAspects.ENERGY, fuel));
        } else {
            jar.remove(ModDataComponents.CONTENTS.get());
        }
        setJar(harness, jar);
        return fuel > 0;
    }

    public static boolean hovering(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.HOVERING.get(), false);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(held);
        }
        if (!level.isClientSide) {
            int slot = player.getInventory().selected;
            player.openMenu(new SimpleMenuProvider((id, inventory, opener) -> new HarnessMenu(id, inventory, slot),
                    held.getHoverName()), buffer -> buffer.writeVarInt(slot));
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }

    @Override
    public int visDiscount(ItemStack stack, Player wearer) {
        return DISCOUNT;
    }

    @Override
    public int visDiscount(ItemStack stack, Player wearer, Holder<Aspect> aspect) {
        return aspect.value() == ModAspects.AIR.value() ? AIR_DISCOUNT - DISCOUNT : 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(discountLine(stack));
        lines.add(Component.translatable("item.thaumicrekindled.vis_discount.aspect", AIR_DISCOUNT,
                ModAspects.AIR.value().displayName()).withStyle(ChatFormatting.AQUA));
    }
}
