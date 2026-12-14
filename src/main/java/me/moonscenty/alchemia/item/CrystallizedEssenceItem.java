package me.moonscenty.alchemia.item;

import java.util.Optional;

import me.moonscenty.alchemia.aspect.Aspect;
import me.moonscenty.alchemia.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CrystallizedEssenceItem extends Item implements me.moonscenty.alchemia.aspect.ContainedAspects {
    public CrystallizedEssenceItem(Properties properties) {
        super(properties);
    }

    public static Optional<Holder<Aspect>> inside(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.ESSENTIA.get()));
    }

    public static ItemStack of(Holder<Aspect> aspect) {
        ItemStack crystal = new ItemStack(me.moonscenty.alchemia.registry.ModItems.CRYSTALLIZED_ESSENCE.get());
        crystal.set(ModDataComponents.ESSENTIA.get(), aspect);
        return crystal;
    }

    @Override
    public me.moonscenty.alchemia.aspect.AspectList contained(ItemStack stack) {
        return inside(stack).map(aspect -> me.moonscenty.alchemia.aspect.AspectList.of(aspect, 1))
                .orElse(me.moonscenty.alchemia.aspect.AspectList.EMPTY);
    }

    // original ItemCrystalEssence.onUpdate: a crystal with no aspect takes one at random
    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity holder,
            int slot, boolean selected) {
        if (!level.isClientSide && inside(stack).isEmpty()) {
            var all = me.moonscenty.alchemia.registry.ModAspects.REGISTRY.holders().toList();
            if (!all.isEmpty()) {
                stack.set(ModDataComponents.ESSENTIA.get(), all.get(level.random.nextInt(all.size())));
            }
        }
    }
}
