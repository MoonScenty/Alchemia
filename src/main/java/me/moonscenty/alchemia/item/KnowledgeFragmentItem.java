package me.moonscenty.alchemia.item;

import java.util.List;

import me.moonscenty.alchemia.player.PlayerKnowledge;
import me.moonscenty.alchemia.registry.ModAspects;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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
            PlayerKnowledge.update(player, known -> {
                for (var primal : ModAspects.primals()) {
                    known = known.withPoints(primal, level.random.nextInt(2) + 1);
                }
                return known;
            });
        }
        return InteractionResultHolder.sidedSuccess(fragment, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("item.alchemia.knowledge_fragment.help").withStyle(ChatFormatting.GOLD));
    }
}
