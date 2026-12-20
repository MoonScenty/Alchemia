package me.moonscenty.thaumicrekindled.player;

import java.util.List;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.research.ModResearch;
import me.moonscenty.thaumicrekindled.research.ResearchCompletion;
import me.moonscenty.thaumicrekindled.research.ResearchEntry;
import me.moonscenty.thaumicrekindled.research.StartingResearch;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public class ThaumcraftCommand {
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        var main = event.getDispatcher().register(Commands.literal("thaumcraft")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("help").executes(context -> help(context.getSource())))
                .then(research())
                .then(aspect())
                .then(warp()));
        // original aliases
        for (String alias : new String[] {"thaum", "tc"}) {
            event.getDispatcher().register(Commands.literal(alias)
                    .requires(source -> source.hasPermission(2))
                    .redirect(main));
        }
    }

    private static int help(CommandSourceStack source) {
        for (String line : new String[] {
                "/thaum and /tc work as well as /thaumcraft.",
                "Give a player research, every entry, or set them back to the start:",
                "  /thaumcraft research <list|player> <all|reset|research>",
                "Give a player research points of one aspect or of all:",
                "  /thaumcraft aspect <player> <aspect|all> <amount>",
                "Add to or set a player's warp; without PERM or TEMP it is the ordinary kind:",
                "  /thaumcraft warp <player> <add|set> <amount> [PERM|TEMP]"}) {
            source.sendSystemMessage(Component.literal(line).withStyle(ChatFormatting.DARK_AQUA));
        }
        return 1;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> research() {
        return Commands.literal("research")
                .then(Commands.literal("list").executes(context -> listResearch(context.getSource())))
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("all").executes(context -> grantAll(context.getSource(),
                                EntityArgument.getPlayer(context, "player"))))
                        .then(Commands.literal("reset").executes(context -> reset(context.getSource(),
                                EntityArgument.getPlayer(context, "player"))))
                        .then(Commands.argument("research", ResourceLocationArgument.id())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(
                                        entries(context.getSource()).keySet(), builder))
                                .executes(context -> grant(context.getSource(),
                                        EntityArgument.getPlayer(context, "player"),
                                        ResourceLocationArgument.getId(context, "research")))));
    }

    private static Registry<ResearchEntry> entries(CommandSourceStack source) {
        return source.registryAccess().registryOrThrow(ModResearch.ENTRY_KEY);
    }

    private static void done(CommandSourceStack source, ServerPlayer player, String told) {
        player.sendSystemMessage(Component.literal(source.getTextName() + " " + told).withStyle(ChatFormatting.DARK_PURPLE));
        source.sendSuccess(() -> Component.literal("Success!").withStyle(ChatFormatting.DARK_PURPLE), true);
    }

    private static int listResearch(CommandSourceStack source) {
        entries(source).keySet().stream().sorted().forEach(id ->
                source.sendSystemMessage(Component.literal(id.toString()).withStyle(ChatFormatting.DARK_PURPLE)));
        return entries(source).size();
    }

    private static int grant(CommandSourceStack source, ServerPlayer player, ResourceLocation id) {
        if (!entries(source).containsKey(id)) {
            source.sendFailure(Component.literal("No such research: " + id));
            return 0;
        }
        grantWithRequisites(source, player, id);
        done(source, player, "gave you " + id + " and all it rests on.");
        return 1;
    }

    // original giveRecursiveResearch: parents, hidden parents and siblings too
    private static void grantWithRequisites(CommandSourceStack source, ServerPlayer player, ResourceLocation id) {
        if (PlayerKnowledge.of(player).hasResearch(id)) {
            return;
        }
        ResearchCompletion.learn(player, id);
        entries(source).getOptional(id).ifPresent(entry -> {
            for (List<ResourceLocation> next : List.of(entry.parents(), entry.hiddenParents(), entry.siblings())) {
                for (ResourceLocation other : next) {
                    grantWithRequisites(source, player, other);
                }
            }
        });
    }

    private static int grantAll(CommandSourceStack source, ServerPlayer player) {
        Registry<ResearchEntry> entries = entries(source);
        for (var entry : entries.entrySet()) {
            if (entry.getValue().present()) {
                ResearchCompletion.learn(player, entry.getKey().location());
            }
        }
        done(source, player, "gave you all research.");
        return entries.size();
    }

    // original resetResearch: back to the entries a reader starts with
    private static int reset(CommandSourceStack source, ServerPlayer player) {
        PlayerKnowledge.update(player, PlayerKnowledge::withoutResearch);
        StartingResearch.grant(player);
        done(source, player, "set your research back to the start.");
        return 1;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> aspect() {
        return Commands.literal("aspect")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("aspect", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                        java.util.stream.Stream.concat(java.util.stream.Stream.of("all"),
                                                ModAspects.REGISTRY.keySet().stream().map(ResourceLocation::getPath)),
                                        builder))
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(context -> giveAspect(context.getSource(),
                                                EntityArgument.getPlayer(context, "player"),
                                                StringArgumentType.getString(context, "aspect"),
                                                IntegerArgumentType.getInteger(context, "amount"))))));
    }

    // original giveAspect: points in the pool, which is also what discovers it
    private static int giveAspect(CommandSourceStack source, ServerPlayer player, String named, int amount) {
        List<Holder<Aspect>> given = new java.util.ArrayList<>();
        if (named.equalsIgnoreCase("all")) {
            ModAspects.REGISTRY.holders().forEach(given::add);
        } else {
            ModAspects.REGISTRY.holders().filter(aspect -> aspect.key().location().getPath()
                    .equalsIgnoreCase(named) || aspect.value().displayName().getString().equalsIgnoreCase(named))
                    .findFirst().ifPresent(given::add);
        }
        if (given.isEmpty()) {
            source.sendFailure(Component.literal("Aspect does not exist."));
            return 0;
        }
        PlayerKnowledge.update(player, knowledge -> {
            for (Holder<Aspect> aspect : given) {
                knowledge = knowledge.withAspect(aspect).withPoints(aspect, amount);
            }
            return knowledge;
        });
        done(source, player, "gave you " + amount + " of "
                + (given.size() > 1 ? "all the aspects." : given.getFirst().value().displayName().getString() + "."));
        return given.size();
    }

    private static LiteralArgumentBuilder<CommandSourceStack> warp() {
        return Commands.literal("warp")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("add")
                                .then(warpAmount(IntegerArgumentType.integer(-100, 100), true)))
                        .then(Commands.literal("set")
                                .then(warpAmount(IntegerArgumentType.integer(0), false))));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, Integer> warpAmount(
            IntegerArgumentType range, boolean adding) {
        var amount = Commands.argument("amount", range)
                .executes(context -> warp(context.getSource(), EntityArgument.getPlayer(context, "player"),
                        IntegerArgumentType.getInteger(context, "amount"), WarpData.Kind.STICKY, adding));
        for (WarpData.Kind kind : new WarpData.Kind[] {WarpData.Kind.PERMANENT, WarpData.Kind.TEMPORARY}) {
            amount.then(Commands.literal(kind == WarpData.Kind.PERMANENT ? "PERM" : "TEMP")
                    .executes(context -> warp(context.getSource(), EntityArgument.getPlayer(context, "player"),
                            IntegerArgumentType.getInteger(context, "amount"), kind, adding)));
        }
        return amount;
    }

    // original: straight into the player's knowledge, the counter untouched
    private static int warp(CommandSourceStack source, ServerPlayer player, int amount, WarpData.Kind kind,
            boolean adding) {
        WarpData was = WarpData.of(player);
        int now = Math.max(0, adding ? was.of(kind) + amount : amount);
        WarpData set = switch (kind) {
            case PERMANENT -> new WarpData(now, was.sticky(), was.temporary(), was.counter());
            case STICKY -> new WarpData(was.permanent(), now, was.temporary(), was.counter());
            case TEMPORARY -> new WarpData(was.permanent(), was.sticky(), now, was.counter());
        };
        player.setData(ModAttachments.WARP, set);
        if (adding) {
            WarpHandler.told(player, kind, amount);
        }
        done(source, player, adding ? "added " + amount + " warp to your total." : "set your warp to " + amount);
        return now;
    }
}
