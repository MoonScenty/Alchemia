package me.moonscenty.thaumicrekindled.item;

import java.util.Optional;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CrystallizedEssenceItem extends Item implements me.moonscenty.thaumicrekindled.aspect.ContainedAspects {
    public CrystallizedEssenceItem(Properties properties) {
        super(properties);
    }

    public static Optional<Holder<Aspect>> inside(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.ESSENTIA.get()));
    }

    public static ItemStack of(Holder<Aspect> aspect) {
        ItemStack crystal = new ItemStack(me.moonscenty.thaumicrekindled.registry.ModItems.CRYSTALLIZED_ESSENCE.get());
        crystal.set(ModDataComponents.ESSENTIA.get(), aspect);
        return crystal;
    }

    @Override
    public me.moonscenty.thaumicrekindled.aspect.AspectList contained(ItemStack stack) {
        return inside(stack).map(aspect -> me.moonscenty.thaumicrekindled.aspect.AspectList.of(aspect, 1))
                .orElse(me.moonscenty.thaumicrekindled.aspect.AspectList.EMPTY);
    }

    // original ItemCrystalEssence.onUpdate: a crystal with no aspect takes one at random
    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity holder,
            int slot, boolean selected) {
        if (!level.isClientSide && inside(stack).isEmpty()) {
            var all = me.moonscenty.thaumicrekindled.registry.ModAspects.REGISTRY.holders().toList();
            if (!all.isEmpty()) {
                stack.set(ModDataComponents.ESSENTIA.get(), all.get(level.random.nextInt(all.size())));
            }
        }
    }
}
