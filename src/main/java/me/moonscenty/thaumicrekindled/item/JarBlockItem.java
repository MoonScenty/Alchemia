package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.block.entity.JarBlockEntity;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.core.Holder;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import me.moonscenty.thaumicrekindled.block.entity.AlembicBlockEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class JarBlockItem extends BlockItem implements me.moonscenty.thaumicrekindled.aspect.ContainedAspects {
    public JarBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public AspectList contained(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.CONTENTS.get(), AspectList.EMPTY);
    }

    // original: a jar held against an alembic scoops it out
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null || !(level.getBlockEntity(context.getClickedPos()) instanceof AlembicBlockEntity alembic)
                || alembic.amount() <= 0) {
            return InteractionResult.PASS;
        }
        Holder<Aspect> kind = alembic.holding().orElseThrow();
        Holder<Aspect> label = stack.get(ModDataComponents.ESSENTIA.get());
        AspectList inside = stack.getOrDefault(ModDataComponents.CONTENTS.get(), AspectList.EMPTY);
        // original: a void jar takes all of it and lets the overflow go
        boolean voids = stack.is(me.moonscenty.thaumicrekindled.registry.ModBlocks.VOID_JAR.get().asItem());
        int taken = voids ? alembic.amount() : Math.min(alembic.amount(), JarBlockEntity.CAPACITY - inside.total());
        if (label != null && label.value() != kind.value() || !inside.isEmpty() && inside.get(kind) <= 0 || taken <= 0) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        alembic.draw(taken);
        ItemStack filled = stack.copyWithCount(1);
        filled.set(ModDataComponents.CONTENTS.get(),
                AspectList.of(kind, Math.min(JarBlockEntity.CAPACITY, inside.total() + taken)));
        if (stack.getCount() > 1) {
            stack.shrink(1);
            if (!player.getInventory().add(filled)) {
                player.drop(filled, false);
            }
        } else {
            player.setItemInHand(context.getHand(), filled);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_SWIM, SoundSource.PLAYERS, 0.25F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    // original ItemJarFilled: a jar with anything in it, or a label, is its own item and does not stack
    @Override
    public int getMaxStackSize(ItemStack stack) {
        return stack.has(ModDataComponents.CONTENTS.get()) && !contained(stack).isEmpty()
                || stack.has(ModDataComponents.ESSENTIA.get()) ? 1 : super.getMaxStackSize(stack);
    }
}
