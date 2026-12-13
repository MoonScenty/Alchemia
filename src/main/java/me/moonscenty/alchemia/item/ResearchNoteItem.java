package me.moonscenty.alchemia.item;

import java.util.List;

import me.moonscenty.alchemia.registry.ModDataComponents;
import me.moonscenty.alchemia.registry.ModItems;
import me.moonscenty.alchemia.research.ModResearch;
import me.moonscenty.alchemia.research.NoteGeneration;
import net.minecraft.resources.ResourceLocation;
import me.moonscenty.alchemia.registry.ModSounds;
import me.moonscenty.alchemia.research.ResearchEntry;
import me.moonscenty.alchemia.research.ResearchNote;
import me.moonscenty.alchemia.player.PlayerKnowledge;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ResearchNoteItem extends Item {
    public ResearchNoteItem(Properties properties) {
        super(properties);
    }

    public static ResearchNote noteOn(ItemStack stack) {
        return stack.get(ModDataComponents.RESEARCH_NOTE.get());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.has(ModDataComponents.UNKNOWN_NOTE.get())) {
            if (player instanceof ServerPlayer server) {
                reveal(server, held);
            }
            return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
        }
        ResearchNote note = noteOn(held);
        if (note == null || !note.complete()) {
            return InteractionResultHolder.pass(held);
        }
        if (!level.isClientSide && player instanceof ServerPlayer server) {
            PlayerKnowledge knowledge = PlayerKnowledge.of(server);
            if (knowledge.hasResearch(note.research())) {
                server.displayClientMessage(Component.translatable("note.alchemia.already_known"), true);
                return InteractionResultHolder.fail(held);
            }
            ResearchEntry entry = server.registryAccess()
                    .registryOrThrow(me.moonscenty.alchemia.research.ModResearch.ENTRY_KEY).get(note.research());
            if (entry != null && !entry.isAvailableTo(knowledge)) {
                server.displayClientMessage(Component.translatable("research.alchemia.cant_understand"), false);
                return InteractionResultHolder.fail(held);
            }
            me.moonscenty.alchemia.research.ResearchCompletion.complete(server, note.research());
            level.playSound(null, server.blockPosition(), ModSounds.LEARN.get(), SoundSource.PLAYERS, 0.75F, 1.0F);
            held.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }

    // original: the fragments point at some hidden research, or prove a false lead and are mostly given back
    private static void reveal(ServerPlayer player, ItemStack held) {
        ResourceLocation found = hiddenResearch(player);
        if (found == null) {
            held.shrink(1);
            ItemStack fragments = new ItemStack(ModItems.KNOWLEDGE_FRAGMENT.get(), 7 + player.getRandom().nextInt(3));
            player.spawnAtLocation(fragments, player.getEyeHeight() / 2.0F);
            player.level().playSound(null, player.blockPosition(), ModSounds.ERASE.get(), SoundSource.PLAYERS, 0.75F, 1.0F);
            return;
        }
        ResearchEntry entry = player.registryAccess().registryOrThrow(ModResearch.ENTRY_KEY).get(found);
        held.remove(ModDataComponents.UNKNOWN_NOTE.get());
        held.set(ModDataComponents.RESEARCH_NOTE.get(), NoteGeneration.draw(found, entry, player.getRandom()));
        player.level().playSound(null, player.blockPosition(), ModSounds.WRITE.get(), SoundSource.PLAYERS, 0.75F, 1.0F);
    }

    // original findHiddenResearch: the pick holds for a few seconds of world time
    private static ResourceLocation hiddenResearch(ServerPlayer player) {
        PlayerKnowledge knowledge = PlayerKnowledge.of(player);
        List<ResourceLocation> open = new java.util.ArrayList<>();
        player.registryAccess().registryOrThrow(ModResearch.ENTRY_KEY).entrySet().forEach(found -> {
            ResourceLocation id = found.getKey().location();
            ResearchEntry entry = found.getValue();
            if (entry.flags().hidden() && !entry.requirements().isEmpty() && !knowledge.hasResearch(id)
                    && entry.isAvailableTo(knowledge) && entry.triggers().any()) {
                open.add(id);
            }
        });
        if (open.isEmpty()) {
            return null;
        }
        open.sort(java.util.Comparator.comparing(ResourceLocation::toString));
        return open.get(net.minecraft.util.RandomSource.create(player.level().getGameTime() / 50L).nextInt(open.size()));
    }

    @Override
    public Component getName(ItemStack stack) {
        ResearchNote note = noteOn(stack);
        if (note == null) {
            return super.getName(stack);
        }
        return Component.translatable("item.alchemia.research_notes.on", ResearchEntry.displayName(note.research()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (stack.has(ModDataComponents.UNKNOWN_NOTE.get())) {
            lines.add(Component.translatable("item.alchemia.research_notes.unknown").withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("item.alchemia.research_notes.reveal").withStyle(ChatFormatting.BLUE));
            return;
        }
        ResearchNote note = noteOn(stack);
        if (note == null) {
            return;
        }
        lines.add(Component.translatable(note.complete()
                ? "item.alchemia.research_notes.solved"
                : "item.alchemia.research_notes.unsolved")
                .withStyle(note.complete() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
    }
}
