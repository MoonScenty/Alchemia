package me.moonscenty.thaumicrekindled;

import net.neoforged.neoforge.common.ModConfigSpec;

public class ThaumicRekindledConfig {
    private static final ModConfigSpec.Builder COMMON_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue BIOME_TAINT_SPREAD = COMMON_BUILDER
            .comment("Each time taint grows, one chance in five times this that the tainted land beside it spreads.",
                    "0 keeps the tainted land where it is.")
            .defineInRange("biomeTaintSpread", 200, 0, 100000);
    public static final ModConfigSpec.BooleanValue BIOME_TAINT_FROM_FLUX = COMMON_BUILDER
            .comment("Whether flux goo can turn into taint.")
            .define("biomeTaintFromFlux", true);

    public static final ModConfigSpec.BooleanValue SPAWN_TAINT_SPORES = COMMON_BUILDER
            .comment("Whether spore stalks bear taint spores and crusted taint grows into spore swarmers.")
            .define("spawnTaintSpores", true);

    public static final ModConfigSpec.BooleanValue CHAMPION_MOBS = COMMON_BUILDER
            .comment("Whether monsters are sometimes champions: stronger, named, and with a gift of their own.",
                    "Even when off there is a slight chance of them in the Nether, the End and spooky places.")
            .define("championMobs", true);

    public static final ModConfigSpec.IntValue MAGICAL_FOREST_WEIGHT = COMMON_BUILDER
            .comment("How large a share of the overworld has magical forest where forest would be, against the",
                    "game's own share of ten. Nought leaves it out. Takes effect for land not yet made.")
            .defineInRange("magicalForestWeight", 2, 0, 50);
    public static final ModConfigSpec.IntValue TAINTED_LAND_WEIGHT = COMMON_BUILDER
            .comment("How large a share of the overworld has tainted land where plains would be, against the",
                    "game's own share of ten. Nought leaves it out. Takes effect for land not yet made.")
            .defineInRange("taintedLandWeight", 1, 0, 50);

    public static final ModConfigSpec.BooleanValue GENERATE_AURA_NODES = COMMON_BUILDER
            .comment("Whether new land gets wild aura nodes and nodes over temples.")
            .define("generateAuraNodes", true);
    public static final ModConfigSpec.BooleanValue GENERATE_STRUCTURES = COMMON_BUILDER
            .comment("Whether new land gets mounds, eldritch rings, hilltop stones and obsidian totems.")
            .define("generateStructures", true);
    public static final ModConfigSpec.BooleanValue GENERATE_CINNABAR_ORE = COMMON_BUILDER
            .comment("Whether new land gets cinnabar ore.")
            .define("generateCinnabarOre", true);
    public static final ModConfigSpec.BooleanValue GENERATE_AMBER_ORE = COMMON_BUILDER
            .comment("Whether new land gets amber ore.")
            .define("generateAmberOre", true);
    public static final ModConfigSpec.BooleanValue GENERATE_INFUSED_STONE = COMMON_BUILDER
            .comment("Whether new land gets infused stone.")
            .define("generateInfusedStone", true);
    public static final ModConfigSpec.BooleanValue GENERATE_TREES = COMMON_BUILDER
            .comment("Whether greatwood and silverwood grow wild.")
            .define("generateTrees", true);

    // original World_Regeneration
    public static final ModConfigSpec.ConfigValue<String> REGEN_KEY = COMMON_BUILDER
            .comment("Marks the land already gone over. Land saved without this mark is gone over again with",
                    "whatever is turned on below, so change it to run that once more.")
            .define("regenKey", "DEFAULT");
    public static final ModConfigSpec.BooleanValue REGEN_AURA_NODES = COMMON_BUILDER
            .comment("Whether land made earlier gets aura nodes added.")
            .define("regenAuraNodes", false);
    public static final ModConfigSpec.BooleanValue REGEN_STRUCTURES = COMMON_BUILDER
            .comment("Whether land made earlier gets mounds, eldritch rings and hilltop stones added.")
            .define("regenStructures", false);
    public static final ModConfigSpec.BooleanValue REGEN_CINNABAR_ORE = COMMON_BUILDER
            .comment("Whether land made earlier gets cinnabar ore added.")
            .define("regenCinnabarOre", false);
    public static final ModConfigSpec.BooleanValue REGEN_AMBER_ORE = COMMON_BUILDER
            .comment("Whether land made earlier gets amber ore added.")
            .define("regenAmberOre", false);
    public static final ModConfigSpec.BooleanValue REGEN_INFUSED_STONE = COMMON_BUILDER
            .comment("Whether land made earlier gets infused stone added.")
            .define("regenInfusedStone", false);
    public static final ModConfigSpec.BooleanValue REGEN_TREES = COMMON_BUILDER
            .comment("Whether land made earlier gets greatwood and silverwood added.")
            .define("regenTrees", false);

    public static final ModConfigSpec.IntValue NODE_RARITY = COMMON_BUILDER
            .comment("About one chunk in this many gets an aura node. Totems are ten times rarer still.")
            .defineInRange("nodeRarity", 36, 1, 10000);
    public static final ModConfigSpec.IntValue SPECIAL_NODE_RARITY = COMMON_BUILDER
            .comment("About one node in this many is of a special kind: pure, dark, hungry, unstable or tainted.")
            .defineInRange("specialNodeRarity", 18, 3, 10000);

    public static final ModConfigSpec.BooleanValue SPAWN_ANGRY_ZOMBIES = COMMON_BUILDER
            .comment("Whether angry zombies spawn by themselves.")
            .define("spawnAngryZombies", true);
    public static final ModConfigSpec.BooleanValue SPAWN_FIRE_BATS = COMMON_BUILDER
            .comment("Whether fire bats spawn by themselves.")
            .define("spawnFireBats", true);
    public static final ModConfigSpec.BooleanValue SPAWN_WISPS = COMMON_BUILDER
            .comment("Whether wisps spawn by themselves.")
            .define("spawnWisps", true);
    public static final ModConfigSpec.BooleanValue SPAWN_TAINTACLES = COMMON_BUILDER
            .comment("Whether taintacles spawn by themselves.")
            .define("spawnTaintacles", true);
    public static final ModConfigSpec.BooleanValue SPAWN_PECHS = COMMON_BUILDER
            .comment("Whether pechs spawn by themselves.")
            .define("spawnPechs", true);
    public static final ModConfigSpec.BooleanValue SPAWN_ELDER_CREATURES = COMMON_BUILDER
            .comment("Whether eldritch guardians spawn by themselves in eerie places.")
            .define("spawnElderCreatures", true);

    public static final ModConfigSpec.BooleanValue BLUE_MAGICAL_FOREST = COMMON_BUILDER
            .comment("Whether the magical forest has its old blue grass and leaves.")
            .define("blueMagicalForest", false);

    public static final ModConfigSpec.BooleanValue ALLOW_CHEAT_SHEET = COMMON_BUILDER
            .comment("Whether the Thaumonomicon cheat sheet is in the creative list and, read, teaches every",
                    "piece of research and every aspect.")
            .define("allowCheatSheet", false);

    public static final ModConfigSpec.ConfigValue<java.util.List<? extends String>> PORTABLE_HOLE_BLACKLIST =
            COMMON_BUILDER
                    .comment("Blocks the portable hole focus never opens up, besides those in the",
                            "thaumicrekindled:portable_hole_blacklist block tag.")
                    .defineListAllowEmpty("portableHoleBlacklist", java.util.List.of("minecraft:iron_door"), () -> "",
                            o -> o instanceof String s && net.minecraft.resources.ResourceLocation.tryParse(s) != null);

    static final ModConfigSpec COMMON_SPEC = COMMON_BUILDER.build();

    public static boolean holeRefuses(net.minecraft.world.level.block.state.BlockState state) {
        net.minecraft.resources.ResourceLocation key = net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getKey(state.getBlock());
        return PORTABLE_HOLE_BLACKLIST.get().stream()
                .anyMatch(name -> key.equals(net.minecraft.resources.ResourceLocation.tryParse(name)));
    }

    // read once at start-up: blocks and data depend on these
    private static final ModConfigSpec.Builder STARTUP_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ALLOW_MIRRORS = STARTUP_BUILDER
            .comment("Whether mirrors can be researched and made.")
            .define("allowMirrors", true);
    public static final ModConfigSpec.BooleanValue ALLOW_WARDED_STONE = STARTUP_BUILDER
            .comment("Whether arcane doors, arcane pressure plates and warded glass are unbreakable, and only",
                    "their owner's wand takes them back. Off, they break like other blocks, anyone's wand takes",
                    "them, and their research is gone.")
            .define("allowWardedStone", true);

    static final ModConfigSpec STARTUP_SPEC = STARTUP_BUILDER.build();

    // the server's own, sent to everyone who joins
    private static final ModConfigSpec.Builder SERVER_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue RESEARCH_DIFFICULTY = SERVER_BUILDER
            .comment("-1: every piece of research is bought with aspect points.",
                    "0: some research is bought with points, the rest needs research notes.",
                    "1: every piece of research needs research notes.")
            .defineInRange("researchDifficulty", 0, -1, 1);
    public static final ModConfigSpec.IntValue ASPECT_TOTAL_CAP = SERVER_BUILDER
            .comment("Past this many points of an aspect, scanning gives far fewer of it.")
            .defineInRange("aspectTotalCap", 100, 1, 100000);
    public static final ModConfigSpec.BooleanValue HARD_MODE_NODES = SERVER_BUILDER
            .comment("Whether hungry nodes pull things in, tainted nodes spread fibres and dark nodes call up zombies.")
            .define("hardModeNodes", true);
    public static final ModConfigSpec.BooleanValue WUSS_MODE = SERVER_BUILDER
            .comment("Whether research and crafting leave no warp, and warp brings no events.",
                    "Warp from other things still comes.")
            .define("wussMode", false);
    public static final ModConfigSpec.IntValue RUNIC_RECHARGE_SPEED = SERVER_BUILDER
            .comment("Milliseconds between runic shielding recharge ticks; lower is faster.")
            .defineInRange("runicRechargeSpeed", 2000, 500, 1000000);
    public static final ModConfigSpec.IntValue RUNIC_RECHARGE_DELAY = SERVER_BUILDER
            .comment("Ticks after a shield is broken before it starts recharging again.")
            .defineInRange("runicRechargeDelay", 80, 0, 1000000);
    public static final ModConfigSpec.IntValue RUNIC_COST = SERVER_BUILDER
            .comment("Hundredths of aer and terra vis it costs to recharge one point of shielding.")
            .defineInRange("runicCost", 50, 0, 100000);
    public static final ModConfigSpec.IntValue GOLEM_DELAY = SERVER_BUILDER
            .comment("Ticks a golem waits between looking for work. Higher saves server time but golems react slower.")
            .defineInRange("golemDelay", 5, 1, 1000);
    public static final ModConfigSpec.IntValue GOLEM_IGNORE_DELAY = SERVER_BUILDER
            .comment("Milliseconds a golem leaves an item alone after finding nowhere to take it or no use for it.")
            .defineInRange("golemIgnoreDelay", 10000, 1000, 10000000);
    public static final ModConfigSpec.BooleanValue GOLEM_CHEST_INTERACT = SERVER_BUILDER
            .comment("Whether chests open and close, with their sounds, when a golem uses them.")
            .define("golemChestInteract", true);

    static final ModConfigSpec SERVER_SPEC = SERVER_BUILDER.build();

    // before a world is open the server values are not there, so the defaults stand in
    public static int server(ModConfigSpec.IntValue value) {
        return SERVER_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static boolean server(ModConfigSpec.BooleanValue value) {
        return SERVER_SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ALWAYS_SHOW_ASPECTS = CLIENT_BUILDER
            .comment("Item aspects are hidden until you hold sneak. Turn this on to reverse that:",
                    "aspects are always shown, and holding sneak hides them.")
            .define("alwaysShowAspects", false);

    public static final ModConfigSpec.BooleanValue WAND_DIAL_BOTTOM = CLIENT_BUILDER
            .comment("Whether the wand's vis dial sits at the bottom left of the screen rather than the top left.")
            .define("wandDialBottom", false);
    public static final ModConfigSpec.BooleanValue COLOR_BLIND = CLIENT_BUILDER
            .comment("Whether the research table's glowing orbs are dimmed so the aspects stand out.")
            .define("colorBlind", false);
    public static final ModConfigSpec.BooleanValue SHADERS = CLIENT_BUILDER
            .comment("Whether some warp effects tint or blur the whole screen.")
            .define("shaders", true);
    public static final ModConfigSpec.BooleanValue CROOKED = CLIENT_BUILDER
            .comment("Whether jar labels sit a little crooked.")
            .define("crooked", true);
    public static final ModConfigSpec.BooleanValue GLOWING_TAINT = CLIENT_BUILDER
            .comment("Whether taint fibres have glowing purple nodules. Takes effect once resources are reloaded.")
            .define("glowingTaint", true);

    public static final ModConfigSpec.IntValue NOTIFICATION_DELAY = CLIENT_BUILDER
            .comment("Milliseconds each notification in the lower right corner stays on screen.")
            .defineInRange("notificationDelay", 5000, 100, 100000);
    public static final ModConfigSpec.IntValue NOTIFICATION_MAX = CLIENT_BUILDER
            .comment("How many notifications show in the lower right corner at once.")
            .defineInRange("notificationMax", 15, 1, 100);

    public static final ModConfigSpec.IntValue GOLEM_LINK_QUALITY = CLIENT_BUILDER
            .comment("How finely the line from a golem to its marked blocks is drawn. Below 4 the line is not drawn.")
            .defineInRange("golemLinkQuality", 16, 0, 64);

    static final ModConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();
}
