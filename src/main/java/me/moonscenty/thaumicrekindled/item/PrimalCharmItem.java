package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.player.PlayerKnowledge;
import me.moonscenty.thaumicrekindled.research.Clues;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class PrimalCharmItem extends Item {
    // original's odds per tick carried
    private static final int ONE_IN = 20000;
    private static final int MOTES = 20;
    private static final int HINTS = 42;

    public PrimalCharmItem(Properties properties) {
        super(properties);
    }

    private static final net.minecraft.resources.ResourceLocation FOCUS_PRIMAL = ThaumicRekindled.id("focus_primal");

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (level.isClientSide) {
            return;
        }
        int roll = level.random.nextInt(ONE_IN);
        if (roll < MOTES) {
            level.addFreshEntity(new me.moonscenty.thaumicrekindled.entity.AspectOrb(level, holder.getX(), holder.getY(),
                    holder.getZ(), me.moonscenty.thaumicrekindled.registry.ModAspects.randomPrimal(level.random), 1));
            return;
        }
        if (roll != HINTS || !(holder instanceof Player player)) {
            return;
        }
        PlayerKnowledge knowledge = PlayerKnowledge.of(player);
        if (knowledge.hasResearch(FOCUS_PRIMAL)
                || knowledge.hasResearch(me.moonscenty.thaumicrekindled.research.ResearchEntry.found(FOCUS_PRIMAL))) {
            return;
        }
        player.sendSystemMessage(Component.translatable("message.thaumicrekindled.primal_charm")
                .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC));
        Clues.give(player, FOCUS_PRIMAL);
    }
}
