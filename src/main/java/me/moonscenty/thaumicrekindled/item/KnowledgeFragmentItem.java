package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class KnowledgeFragmentItem extends Item {
    public KnowledgeFragmentItem(Properties properties) {
        super(properties);
    }

    // original: one or two research points of every primal
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack fragment = player.getItemInHand(hand);
        if (!player.getAbilities().instabuild) {
            fragment.shrink(1);
        }
        if (!level.isClientSide) {
            for (var primal : ModAspects.primals()) {
                int amount = level.random.nextInt(2) + 1;
                PlayerKnowledge.update(player, known -> known.withPoints(primal, amount));
                me.moonscenty.thaumicrekindled.network.Notice.points(player, primal, amount);
            }
        }
        return InteractionResultHolder.sidedSuccess(fragment, level.isClientSide);
    }
}
