package me.moonscenty.thaumicrekindled.item;

import me.moonscenty.thaumicrekindled.registry.ModSounds;
import me.moonscenty.thaumicrekindled.research.ResearchCompletion;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ThaumonomiconItem extends Item {
    // set by the client at startup; stays a no-op on the server
    public static Runnable opener = () -> {
    };

    private final boolean cheat;

    public ThaumonomiconItem(Properties properties, boolean cheat) {
        super(properties);
        this.cheat = cheat;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            opener.run();
            level.playLocalSound(player.getX(), player.getY(), player.getZ(), ModSounds.PAGE.get(),
                    SoundSource.PLAYERS, 1.0F, 1.0F, false);
        } else if (cheat && me.moonscenty.thaumicrekindled.ThaumicRekindledConfig.ALLOW_CHEAT_SHEET.get()) {
            cheat(player);
        } else {
            ResearchCompletion.collectSiblings(player);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    // original: every research, and fifty points of each aspect not yet found
    private static void cheat(Player player) {
        var entries = player.level().registryAccess().registryOrThrow(me.moonscenty.thaumicrekindled.research.ModResearch.ENTRY_KEY);
        for (var entry : entries.entrySet()) {
            if (entry.getValue().present()) {
                ResearchCompletion.learn(player, entry.getKey().location());
            }
        }
        me.moonscenty.thaumicrekindled.player.PlayerKnowledge.update(player, knowledge -> {
            for (var aspect : me.moonscenty.thaumicrekindled.registry.ModAspects.REGISTRY.holders().toList()) {
                if (!knowledge.knows(aspect)) {
                    knowledge = knowledge.withAspect(aspect).withPoints(aspect, CHEAT_POINTS);
                }
            }
            return knowledge;
        });
    }

    private static final int CHEAT_POINTS = 50;

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines,
            net.minecraft.world.item.TooltipFlag flag) {
        if (cheat) {
            lines.add(net.minecraft.network.chat.Component.translatable("item.thaumicrekindled.thaumonomicon_cheat.tooltip"));
        }
    }
}