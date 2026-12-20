package me.moonscenty.thaumicrekindled.village;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

// original VillageWizardManager and VillageBankerManager. The original drew each new trade from the whole list,
// so every level here offers the whole list again.
@EventBusSubscriber(modid = ThaumicRekindled.MODID)
public final class VillageTrades {
    // original MerchantRecipe's default
    private static final int USES = 7;
    private static final int XP = 2;
    private static final float PRICE_MULTIPLIER = 0.05F;
    private static final int RESTOCK_CHECK_TICKS = 100;

    private VillageTrades() {
    }

    @SubscribeEvent
    public static void trades(VillagerTradesEvent event) {
        List<VillagerTrades.ItemListing> listings;
        if (event.getType() == ModProfessions.WIZARD.get()) {
            listings = wizard();
        } else if (event.getType() == ModProfessions.BANKER.get()) {
            listings = banker();
        } else {
            return;
        }
        for (int level = 1; level <= 5; level++) {
            event.getTrades().get(level).addAll(listings);
        }
    }

    // with no workplace to go back to, they restock where they stand
    @SubscribeEvent
    public static void restock(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Villager villager && !villager.level().isClientSide
                && villager.tickCount % RESTOCK_CHECK_TICKS == 0 && ours(villager.getVillagerData().getProfession())
                && villager.shouldRestock()) {
            villager.restock();
        }
    }

    private static boolean ours(VillagerProfession profession) {
        return profession == ModProfessions.WIZARD.get() || profession == ModProfessions.BANKER.get();
    }

    private static List<VillagerTrades.ItemListing> wizard() {
        List<VillagerTrades.ItemListing> all = new ArrayList<>();
        all.add(buy(ModItems.COIN.get(), 20, 3, Items.EMERALD));
        all.add(sell(1, 1, ModItems.KNOWLEDGE_FRAGMENT.get(), 1, 1));
        all.add(buy(ModItems.QUICKSILVER.get(), 4, 3, Items.EMERALD));
        all.add(sell(1, 1, ModItems.ALUMENTUM.get(), 1, 1));
        all.add(buy(ModItems.AMBER.get(), 4, 3, Items.EMERALD));
        all.add(sell(1, 1, ModBlocks.NITOR.get(), 1, 1));
        all.add(buy(ModItems.MEAT_CHUNKS.get("chicken").get(), 24, 8, Items.EMERALD));
        all.add(offer(random -> new MerchantOffer(new ItemCost(Items.BOOK, 4 + random.nextInt(3)),
                new ItemStack(ModItems.KNOWLEDGE_FRAGMENT.get()), USES, XP, PRICE_MULTIPLIER)));
        all.add(buy(ModItems.MEAT_CHUNKS.get("beef").get(), 24, 8, Items.EMERALD));
        all.add(offer(random -> new MerchantOffer(new ItemCost(Items.EMERALD),
                new ItemStack(ModItems.SHARDS.get(CrystalType.values()[random.nextInt(6)]).get(),
                        2 + random.nextInt(2)), USES, XP, PRICE_MULTIPLIER)));
        all.add(sell(1, 1, ModItems.MANA_BEAN.get(), 1, 2));
        all.add(sell(5, 3, ModItems.BATH_SALTS.get(), 1, 1));
        all.add(sell(5, 3, ModItems.RUNIC_RING.get(), 1, 1));
        all.add(sell(5, 3, ModItems.VIS_AMULET.get(), 1, 1));
        all.add(offer(random -> {
            List<Item> rings = ModItems.APPRENTICE_RINGS.values().stream().map(ring -> (Item) ring.get()).toList();
            return new MerchantOffer(new ItemCost(Items.EMERALD, 5 + random.nextInt(3)),
                    new ItemStack(rings.get(random.nextInt(rings.size()))), USES, XP, PRICE_MULTIPLIER);
        }));
        return all;
    }

    private static List<VillagerTrades.ItemListing> banker() {
        List<VillagerTrades.ItemListing> all = new ArrayList<>();
        all.add(coins(20, 3, Items.EMERALD));
        all.add(coins(2, 2, Items.ARROW));
        all.add(coins(6, 3, Items.WHITE_WOOL));
        all.add(coins(3, 2, Items.PAPER));
        all.add(coins(7, 3, Items.BOOK));
        all.add(coins(16, 5, Items.EXPERIENCE_BOTTLE));
        all.add(coins(9, 4, Items.GLOWSTONE));
        all.add(coins(2, 2, Items.COAL));
        all.add(coins(22, 3, Items.DIAMOND));
        all.add(coins(6, 3, Items.IRON_INGOT));
        all.add(coins(10, 3, ModItems.THAUMIUM_INGOT.get()));
        all.add(coins(25, 8, Items.SADDLE));
        return all;
    }

    private static VillagerTrades.ItemListing coins(int least, int spread, ItemLike result) {
        return buy(ModItems.COIN.get(), least, spread, result);
    }

    // least + nextInt(spread) of the price for one of the result
    private static VillagerTrades.ItemListing buy(ItemLike price, int least, int spread, ItemLike result) {
        return offer(random -> new MerchantOffer(new ItemCost(price, least + random.nextInt(spread)),
                new ItemStack(result), USES, XP, PRICE_MULTIPLIER));
    }

    // emeralds for least + nextInt(spread) of the result
    private static VillagerTrades.ItemListing sell(int emeralds, int emeraldSpread, ItemLike result, int least,
            int spread) {
        return offer(random -> new MerchantOffer(
                new ItemCost(Items.EMERALD, emeralds + random.nextInt(emeraldSpread)),
                new ItemStack(result, least + random.nextInt(spread)), USES, XP, PRICE_MULTIPLIER));
    }

    private static VillagerTrades.ItemListing offer(Function<RandomSource, MerchantOffer> make) {
        return (trader, random) -> make.apply(random);
    }
}
