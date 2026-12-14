package me.moonscenty.alchemia;

import net.neoforged.neoforge.common.ModConfigSpec;

public class AlchemiaConfig {
    private static final ModConfigSpec.Builder COMMON_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue TAINT_SPREADS = COMMON_BUILDER
            .comment("Whether taint creeps across tainted land and the land itself spreads.")
            .define("taintSpreads", true);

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

    public static final ModConfigSpec.BooleanValue ALLOW_CHEAT_SHEET = COMMON_BUILDER
            .comment("Whether the Thaumonomicon cheat sheet is in the creative list and, read, teaches every",
                    "piece of research and every aspect.")
            .define("allowCheatSheet", false);

    static final ModConfigSpec COMMON_SPEC = COMMON_BUILDER.build();

    private static final ModConfigSpec.Builder CLIENT_BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ALWAYS_SHOW_ASPECTS = CLIENT_BUILDER
            .comment("Item aspects are hidden until you hold sneak. Turn this on to reverse that:",
                    "aspects are always shown, and holding sneak hides them.")
            .define("alwaysShowAspects", false);

    static final ModConfigSpec CLIENT_SPEC = CLIENT_BUILDER.build();
}
