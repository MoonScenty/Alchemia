package me.moonscenty.thaumicrekindled.item;

import java.util.Optional;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.aspect.ContainedAspects;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class WispyEssenceItem extends Item implements ContainedAspects {
    // original's value
    public static final int HOLDS = 2;

    public WispyEssenceItem(Properties properties) {
        super(properties);
    }

    public static Optional<Holder<Aspect>> inside(ItemStack stack) {
        return Optional.ofNullable(stack.get(ModDataComponents.ESSENTIA.get()));
    }

    public static ItemStack of(Holder<Aspect> aspect) {
        ItemStack essence = new ItemStack(ModItems.WISPY_ESSENCE.get());
        essence.set(ModDataComponents.ESSENTIA.get(), aspect);
        return essence;
    }

    @Override
    public AspectList contained(ItemStack stack) {
        return inside(stack).map(aspect -> AspectList.of(aspect, HOLDS)).orElse(AspectList.EMPTY);
    }

}
