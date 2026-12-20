package me.moonscenty.thaumicrekindled.network;

import java.util.function.BiConsumer;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.aspect.Aspect;
import me.moonscenty.thaumicrekindled.menu.ResearchTableMenu;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.research.NoteRequests;
import net.minecraft.core.Holder;
import me.moonscenty.thaumicrekindled.item.WandItem;
import me.moonscenty.thaumicrekindled.wand.Foci;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public class ModNetwork {
    private ModNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(RequestNote.TYPE, RequestNote.STREAM_CODEC, ModNetwork::onRequestNote);
        registrar.playToServer(BuyResearch.TYPE, BuyResearch.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> {
                    if (context.player() instanceof ServerPlayer player) {
                        me.moonscenty.thaumicrekindled.research.ResearchPurchase.buy(player, payload.research());
                    }
                }));
        registrar.playToServer(PlaceAspect.TYPE, PlaceAspect.STREAM_CODEC, ModNetwork::onPlaceAspect);
        registrar.playToServer(MixAspects.TYPE, MixAspects.STREAM_CODEC, ModNetwork::onMixAspects);
        registrar.playToServer(ChangeFocus.TYPE, ChangeFocus.STREAM_CODEC, ModNetwork::onChangeFocus);
        registrar.playToServer(ToolSetting.TYPE, ToolSetting.STREAM_CODEC, ModNetwork::onToolSetting);
        registrar.playToServer(ClearGolemMarkers.TYPE, ClearGolemMarkers.STREAM_CODEC, (payload, context) ->
                context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player && player.getMainHandItem().getItem()
                            instanceof me.moonscenty.thaumicrekindled.item.golem.GolemBellItem) {
                        me.moonscenty.thaumicrekindled.item.golem.GolemBellItem.clearMarkers(player.getMainHandItem(),
                                player);
                    }
                }));
        registrar.playToServer(ChooseFocus.TYPE, ChooseFocus.STREAM_CODEC, ModNetwork::onChooseFocus);
        registrar.playToServer(ToggleHover.TYPE, ToggleHover.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> {
                    if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                        me.moonscenty.thaumicrekindled.item.Hover.toggle(player);
                    }
                }));
        registrar.playToClient(RunicCharge.TYPE, RunicCharge.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.RunicShieldBar.set(payload.charge(), payload.most())));
        registrar.playToClient(ShieldRunes.TYPE, ShieldRunes.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.ShieldRunesRenderer.flare(payload.shielded(), payload.from())));
        registrar.playToClient(WardingSync.TYPE, WardingSync.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.block.Warding.told(payload.wards())));
        registrar.playToClient(TaintLanding.TYPE, TaintLanding.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.TaintEffects.landing(context.player().level(), payload.x(),
                        payload.y(), payload.z())));
        registrar.playToClient(EssentiaSource.TYPE, EssentiaSource.STREAM_CODEC, (payload, context) -> context
                .enqueueWork(() -> me.moonscenty.thaumicrekindled.client.EssentiaStreams.start(payload)));
        registrar.playToClient(BlockSparkle.TYPE, BlockSparkle.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.BlockSparkles.at(context.player().level(), payload.at(),
                        payload.colour(), payload.count())));
        registrar.playToClient(BoreDug.TYPE, BoreDug.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.BoreEffects.dug(payload.front(), payload.at(), payload.state())));
        registrar.playToClient(BlockBubble.TYPE, BlockBubble.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.BlockBubbles.around(payload.at(), payload.colour())));
        registrar.playToClient(NodeZap.TYPE, NodeZap.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.NodeEffects.zap(payload.from(), payload.to())));
        registrar.playToClient(WispZap.TYPE, WispZap.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.WispEffects.zap(payload)));
        registrar.playToClient(BlockArc.TYPE, BlockArc.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.EldritchEffects.blockArc(payload)));
        registrar.playToClient(ResearchLearned.TYPE, ResearchLearned.STREAM_CODEC, (payload, context) -> context
                .enqueueWork(() -> me.moonscenty.thaumicrekindled.client.ResearchPopup.show(payload.research())));
        registrar.playToClient(Notice.TYPE, Notice.STREAM_CODEC, (payload, context) -> context
                .enqueueWork(() -> me.moonscenty.thaumicrekindled.client.Notifications.receive(payload)));
        registrar.playToClient(WarpVignette.TYPE, WarpVignette.STREAM_CODEC, (payload, context) -> context
                .enqueueWork(() -> me.moonscenty.thaumicrekindled.client.WarpScreenEffects.darken(payload.ticks())));
        registrar.playToClient(Mist.TYPE, Mist.STREAM_CODEC, (payload, context) -> context.enqueueWork(
                () -> me.moonscenty.thaumicrekindled.client.WarpFog.bring(payload.ticks(), payload.topUp())));
    }

    // the wand comes from the server-side hand, not the packet, so a lagging client cannot target the wrong item
    private static void onChangeFocus(ChangeFocus payload, IPayloadContext context) {
        withWand(context, (player, wand) -> {
            if (!WandItem.isSceptre(wand)) {
                Foci.remove(player, wand);
            }
        });
    }

    private static void onChooseFocus(ChooseFocus payload, IPayloadContext context) {
        withWand(context, (player, wand) -> {
            if (!WandItem.isSceptre(wand)) {
                Foci.fit(player, wand, payload.focus());
            }
        });
    }

    private static void withWand(IPayloadContext context, BiConsumer<ServerPlayer, ItemStack> work) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.getMainHandItem().getItem() instanceof WandItem) {
                work.accept(player, player.getMainHandItem());
            }
        });
    }

    private static void onToolSetting(ToolSetting payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            ItemStack held = player.getMainHandItem();
            if (held.getItem() instanceof WandItem) {
                me.moonscenty.thaumicrekindled.wand.spell.Swapping.setArea(player, held);
                me.moonscenty.thaumicrekindled.wand.spell.Wards.setArea(player, held);
            } else if (held.getItem() instanceof me.moonscenty.thaumicrekindled.item.tool.ElementalShovelItem) {
                me.moonscenty.thaumicrekindled.item.tool.ElementalShovelItem.turn(player, held);
            }
        });
    }

    private static void onPlaceAspect(PlaceAspect payload, IPayloadContext context) {
        atTable(context, (player, table) ->
                table.place(player, payload.at(), payload.aspect().flatMap(ModNetwork::aspect)));
    }

    private static void onMixAspects(MixAspects payload, IPayloadContext context) {
        atTable(context, (player, table) -> aspect(payload.one()).ifPresent(one ->
                aspect(payload.other()).ifPresent(other -> table.mix(player, one, other))));
    }

    private static void atTable(IPayloadContext context, BiConsumer<ServerPlayer, ResearchTableMenu> work) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof ResearchTableMenu table) {
                work.accept(player, table);
            }
        });
    }

    private static java.util.Optional<Holder<Aspect>> aspect(net.minecraft.resources.ResourceLocation id) {
        return ModAspects.REGISTRY.getHolder(id).map(holder -> (Holder<Aspect>) holder);
    }

    private static void onRequestNote(RequestNote payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                NoteRequests.give(player, payload.research());
            }
        });
    }
}
