package me.moonscenty.thaumicrekindled.wand;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.item.FocusItem;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.ALCHEMISTS_FIRE;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.ALCHEMISTS_FROST;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.ARCHITECT;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.BAT_BOMBS;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.CHAIN_LIGHTNING;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.DEVIL_BATS;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.DOWSING;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.EARTH_SHOCK;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.ENLARGE;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.EXTEND;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.FIREBALL;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.FIREBEAM;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.FRUGAL;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.ICE_BOULDER;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.NIGHTSHADE;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.POTENCY;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.SCATTERSHOT;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.SEEKER;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.SILK_TOUCH;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.TREASURE;
import static me.moonscenty.thaumicrekindled.wand.FocusUpgrade.VAMPIRE_BATS;

// offer table is the original's; ranks fill in order, so list position is the rank
public final class FocusUpgrades {
    public static final int RANKS = 5;

    // TC4's upgrade costs, the vis in hundredths
    private static final int LEVELS_A_RANK = 8;
    private static final int VIS_AT_FIRST = 200;
    private static final double DEARER = 2.0;

    private static final List<FocusUpgrade> PLAIN = List.of(FRUGAL, POTENCY);

    private static final Map<String, List<List<FocusUpgrade>>> OFFERED = offered();

    private FocusUpgrades() {
    }

    private static Map<String, List<List<FocusUpgrade>>> offered() {
        Map<String, List<List<FocusUpgrade>>> table = new LinkedHashMap<>();
        table.put("fire", List.of(
                PLAIN,
                List.of(FRUGAL, POTENCY, ALCHEMISTS_FIRE),
                List.of(FRUGAL, POTENCY, FIREBALL, FIREBEAM),
                List.of(FRUGAL, POTENCY, ALCHEMISTS_FIRE),
                PLAIN));
        table.put("frost", List.of(
                List.of(FRUGAL, POTENCY, ALCHEMISTS_FROST),
                PLAIN,
                List.of(FRUGAL, POTENCY, SCATTERSHOT, ICE_BOULDER, ALCHEMISTS_FROST),
                PLAIN,
                List.of(FRUGAL, POTENCY, ALCHEMISTS_FROST)));
        table.put("shock", List.of(
                PLAIN,
                PLAIN,
                List.of(FRUGAL, POTENCY, CHAIN_LIGHTNING, EARTH_SHOCK),
                List.of(FRUGAL, POTENCY, ENLARGE),
                List.of(FRUGAL, POTENCY, ENLARGE)));
        table.put("excavation", List.of(
                List.of(FRUGAL, POTENCY, TREASURE),
                List.of(FRUGAL, POTENCY, ENLARGE),
                List.of(FRUGAL, POTENCY, TREASURE, DOWSING),
                List.of(FRUGAL, POTENCY, ENLARGE),
                List.of(FRUGAL, POTENCY, TREASURE, SILK_TOUCH)));
        table.put("hellbat", List.of(
                PLAIN,
                PLAIN,
                List.of(FRUGAL, POTENCY, BAT_BOMBS, DEVIL_BATS),
                PLAIN,
                List.of(FRUGAL, POTENCY, VAMPIRE_BATS)));
        table.put("pech", List.of(
                PLAIN,
                List.of(FRUGAL, POTENCY, EXTEND),
                PLAIN,
                List.of(FRUGAL, POTENCY, EXTEND),
                List.of(FRUGAL, POTENCY, NIGHTSHADE)));
        List<FocusUpgrade> hole = List.of(FRUGAL, ENLARGE, EXTEND);
        table.put("hole", List.of(hole, hole, hole, hole, hole));
        List<FocusUpgrade> thrift = List.of(FRUGAL);
        table.put("primal", List.of(thrift, thrift, List.of(FRUGAL, SEEKER), thrift, thrift));
        table.put("trade", List.of(
                List.of(FRUGAL, ENLARGE),
                List.of(FRUGAL, ENLARGE),
                List.of(FRUGAL, ENLARGE, TREASURE, ARCHITECT),
                List.of(FRUGAL, ENLARGE),
                List.of(FRUGAL, ENLARGE, SILK_TOUCH)));
        table.put("warding", List.of(
                List.of(FRUGAL),
                List.of(FRUGAL, ARCHITECT),
                List.of(FRUGAL, ENLARGE),
                List.of(FRUGAL, ENLARGE),
                List.of(FRUGAL, ENLARGE)));
        // not Map.copyOf: iteration order matters
        return Collections.unmodifiableMap(table);
    }

    public static List<FocusUpgrade> on(ItemStack focus) {
        return focus.getOrDefault(ModDataComponents.FOCUS_UPGRADES.get(), List.of());
    }

    public static int level(ItemStack focus, FocusUpgrade upgrade) {
        int found = 0;
        for (FocusUpgrade fitted : on(focus)) {
            if (fitted == upgrade) {
                found++;
            }
        }
        return found;
    }

    public static boolean has(ItemStack focus, FocusUpgrade upgrade) {
        return level(focus, upgrade) > 0;
    }

    public static int nextRank(ItemStack focus) {
        int filled = on(focus).size();
        return filled >= RANKS ? 0 : filled + 1;
    }

    public static void apply(ItemStack focus, FocusUpgrade upgrade) {
        List<FocusUpgrade> fitted = on(focus);
        if (fitted.size() >= RANKS) {
            return;
        }
        List<FocusUpgrade> more = new ArrayList<>(fitted);
        more.add(upgrade);
        focus.set(ModDataComponents.FOCUS_UPGRADES.get(), List.copyOf(more));
    }

    public static List<FocusUpgrade> offers(ItemStack focus, int rank) {
        if (rank < 1 || rank > RANKS || !(focus.getItem() instanceof FocusItem)) {
            return List.of();
        }
        List<List<FocusUpgrade>> ranks = OFFERED.get(kind(focus));
        return ranks == null ? List.of() : ranks.get(rank - 1).stream().filter(upgrade -> fits(focus, upgrade)).toList();
    }

    // original's canApplyUpgrade
    private static boolean fits(ItemStack focus, FocusUpgrade upgrade) {
        if (upgrade == ENLARGE && kind(focus).equals("warding")) {
            return has(focus, ARCHITECT);
        }
        if (upgrade == ENLARGE && kind(focus).equals("shock")) {
            return has(focus, CHAIN_LIGHTNING) || has(focus, EARTH_SHOCK);
        }
        return upgrade != ALCHEMISTS_FIRE || !has(focus, FIREBALL) || !has(focus, ALCHEMISTS_FIRE);
    }

    public static List<FocusUpgrade> offers(ItemStack focus, int rank, net.minecraft.world.entity.player.Player who) {
        List<FocusUpgrade> all = offers(focus, rank);
        if (!all.contains(FocusUpgrade.VAMPIRE_BATS) || who == null || me.moonscenty.thaumicrekindled.player.PlayerKnowledge
                .of(who).hasResearch(me.moonscenty.thaumicrekindled.ThaumicRekindled.id(VAMPIRE_RESEARCH))) {
            return all;
        }
        return all.stream().filter(upgrade -> upgrade != FocusUpgrade.VAMPIRE_BATS).toList();
    }

    public static final String VAMPIRE_RESEARCH = "vamp_bat";

    public static boolean takes(ItemStack focus, FocusUpgrade upgrade) {
        int rank = nextRank(focus);
        return rank > 0 && offers(focus, rank).contains(upgrade);
    }

    public static AspectList price(FocusUpgrade upgrade, int rank) {
        int each = VIS_AT_FIRST;
        for (int deeper = 1; deeper < rank; deeper++) {
            each = (int) (each * DEARER);
        }
        AspectList quoted = AspectList.EMPTY;
        for (var aspect : upgrade.aspects().sortedByName()) {
            quoted = quoted.add(aspect, each);
        }
        return quoted.toPrimals();
    }

    public static int levels(int rank) {
        return rank * LEVELS_A_RANK;
    }

    // frugal is applied at payment (WandItem), not here
    public static Focus tuned(ItemStack focus) {
        if (!(focus.getItem() instanceof FocusItem item)) {
            return null;
        }
        Focus base = item.base();
        List<FocusUpgrade> fitted = on(focus);
        if (fitted.isEmpty()) {
            return base;
        }
        return switch (kind(focus)) {
            case "fire" -> fire(base, focus);
            case "frost" -> frost(base, focus);
            case "shock" -> shock(base, focus);
            case "excavation" -> excavation(base, focus);
            case "hellbat" -> hellbat(base, focus);
            case "pech" -> has(focus, NIGHTSHADE)
                    ? base.costing(AspectList.eachPrimal(10))
                    : base;
            case "trade" -> has(focus, SILK_TOUCH)
                    ? base.costing(base.cost().add(AspectList.eachPrimal(1)))
                    : base;
            default -> base;
        };
    }

    private static Focus fire(Focus base, ItemStack focus) {
        if (has(focus, FIREBALL)) {
            return base.costing(AspectList.of(ModAspects.FIRE, 66).add(ModAspects.ENTROPY, 33))
                    .letGo().cooldown(1000);
        }
        if (has(focus, FIREBEAM)) {
            return base.costing(AspectList.of(ModAspects.FIRE, 10).add(ModAspects.ORDER, 3));
        }
        return base;
    }

    private static Focus frost(Focus base, ItemStack focus) {
        if (has(focus, SCATTERSHOT)) {
            return base.costing(AspectList.of(ModAspects.WATER, 20).add(ModAspects.FIRE, 2)
                            .add(ModAspects.ENTROPY, 2).add(ModAspects.AIR, 5))
                    .cooldown(500);
        }
        if (has(focus, ICE_BOULDER)) {
            return base.costing(AspectList.of(ModAspects.WATER, 20).add(ModAspects.FIRE, 2)
                            .add(ModAspects.ENTROPY, 2).add(ModAspects.EARTH, 5))
                    .cooldown(500);
        }
        return base;
    }

    private static Focus shock(Focus base, ItemStack focus) {
        if (has(focus, CHAIN_LIGHTNING)) {
            return base.costing(AspectList.of(ModAspects.AIR, 40).add(ModAspects.WATER, 10)).cooldown(500);
        }
        if (has(focus, EARTH_SHOCK)) {
            return base.costing(AspectList.of(ModAspects.AIR, 75).add(ModAspects.EARTH, 25))
                    .letGo().cooldown(1000);
        }
        return base;
    }

    private static Focus excavation(Focus base, ItemStack focus) {
        // original: enlarge costs nothing more here; each extra block broken pays again
        if (has(focus, SILK_TOUCH)) {
            return base.costing(base.cost().add(AspectList.eachPrimal(1)));
        }
        if (has(focus, DOWSING)) {
            return base.costing(base.cost().add(ModAspects.FIRE, 2).add(ModAspects.ORDER, 2));
        }
        return base;
    }

    private static Focus hellbat(Focus base, ItemStack focus) {
        if (has(focus, BAT_BOMBS)) {
            return base.costing(AspectList.of(ModAspects.FIRE, 100).add(ModAspects.ENTROPY, 200)
                    .add(ModAspects.AIR, 100));
        }
        if (has(focus, DEVIL_BATS)) {
            return base.costing(AspectList.of(ModAspects.FIRE, 100).add(ModAspects.ENTROPY, 100)
                    .add(ModAspects.AIR, 100).add(ModAspects.EARTH, 100));
        }
        return base;
    }

    private static String kind(ItemStack focus) {
        return BuiltInRegistries.ITEM.getKey(focus.getItem()).getPath().replaceFirst("^focus_", "");
    }
}
