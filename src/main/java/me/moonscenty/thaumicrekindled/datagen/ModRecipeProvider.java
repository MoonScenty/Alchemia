package me.moonscenty.thaumicrekindled.datagen;

import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.util.Optional;
import java.util.Map;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.crafting.ArcaneShapedRecipe;
import me.moonscenty.thaumicrekindled.crafting.ArcaneShapelessRecipe;
import me.moonscenty.thaumicrekindled.crafting.InfusionRecipe;
import me.moonscenty.thaumicrekindled.crafting.LabelRecipe;
import me.moonscenty.thaumicrekindled.crafting.CrucibleRecipe;
import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.crafting.ArcaneWandRecipe;
import me.moonscenty.thaumicrekindled.block.CrystalType;
import me.moonscenty.thaumicrekindled.golem.GolemParts;
import me.moonscenty.thaumicrekindled.registry.ModBlocks;
import me.moonscenty.thaumicrekindled.item.HelmFitting;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import me.moonscenty.thaumicrekindled.registry.ModDataComponents;
import me.moonscenty.thaumicrekindled.registry.ModItems;
import me.moonscenty.thaumicrekindled.registry.ModTags;
import me.moonscenty.thaumicrekindled.registry.StoneSet;
import me.moonscenty.thaumicrekindled.registry.WoodSet;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;

public class ModRecipeProvider extends RecipeProvider {
    private static final int VOID_ROBE_UNSTABLE = 6;
    private static final int FORTRESS_UNSTABLE = 3;
    private static final int HELM_GOGGLES_UNSTABLE = 5;
    private static final int MASK_UNSTABLE = 8;
    private static final int ELEMENTAL_UNSTABLE = 1;
    private static final int CRUSHER_UNSTABLE = 6;
    private static final int PEDESTAL_UNSTABLE = 3;
    private static final int LAMP_UNSTABLE = 4;

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        baubles(output);
        cook(output, "amber_from_ore", Ingredient.of(ModTags.Items.ORES_AMBER), has(ModTags.Items.ORES_AMBER), new ItemStack(ModItems.AMBER.get()));
        cook(output, "quicksilver_from_ore", Ingredient.of(ModTags.Items.ORES_CINNABAR), has(ModTags.Items.ORES_CINNABAR), new ItemStack(ModItems.QUICKSILVER.get()));
        cook(output, "quicksilver_from_raw_cinnabar", Ingredient.of(ModItems.RAW_CINNABAR), has(ModItems.RAW_CINNABAR), new ItemStack(ModItems.QUICKSILVER.get()));

        compress(output, ModItems.THAUMIUM_NUGGET, ModTags.Items.NUGGETS_THAUMIUM, ModItems.THAUMIUM_INGOT, ModTags.Items.INGOTS_THAUMIUM);
        compress(output, ModItems.COPPER_NUGGET, ModTags.Items.NUGGETS_COPPER, Items.COPPER_INGOT, Tags.Items.INGOTS_COPPER);
        compress(output, ModItems.THAUMIUM_INGOT, ModTags.Items.INGOTS_THAUMIUM, ModBlocks.THAUMIUM_BLOCK, ModTags.Items.STORAGE_BLOCKS_THAUMIUM);
        compress(output, ModItems.QUICKSILVER_DROP, ModTags.Items.NUGGETS_QUICKSILVER, ModItems.QUICKSILVER, ModTags.Items.GEMS_QUICKSILVER);
        ItemStack unknown = new ItemStack(ModItems.RESEARCH_NOTES.get());
        unknown.set(me.moonscenty.thaumicrekindled.registry.ModDataComponents.UNKNOWN_NOTE.get(), net.minecraft.util.Unit.INSTANCE);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, unknown)
                .pattern("KKK").pattern("KKK").pattern("KKK")
                .define('K', ModItems.KNOWLEDGE_FRAGMENT)
                .unlockedBy("has_fragment", has(ModItems.KNOWLEDGE_FRAGMENT))
                .save(output, ThaumicRekindled.id("unknown_research_notes"));
        // original: magical logs give charcoal and half a point of experience
        for (me.moonscenty.thaumicrekindled.registry.WoodSet wood : ModBlocks.WOODS) {
            SimpleCookingRecipeBuilder.smelting(Ingredient.of(wood.logsItemTag()), RecipeCategory.MISC, Items.CHARCOAL,
                            0.5F, 200)
                    .unlockedBy("has_log", has(wood.logsItemTag()))
                    .save(output, ThaumicRekindled.id("charcoal_from_" + wood.name() + "_logs"));
        }
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.COIN), RecipeCategory.MISC, Items.GOLD_NUGGET,
                        0.0F, 200)
                .unlockedBy("has_coin", has(ModItems.COIN))
                .save(output, ThaumicRekindled.id("gold_nugget_from_smelting_coin"));

        ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, ModBlocks.ITEM_GRATE.get())
                .pattern("#").pattern("T")
                .define('#', Items.IRON_BARS).define('T', net.minecraft.tags.ItemTags.WOODEN_TRAPDOORS)
                .unlockedBy("has_iron_bars", has(Items.IRON_BARS)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.WOODEN_TABLE.get())
                .pattern("SSS").pattern("W W")
                .define('S', net.minecraft.tags.ItemTags.WOODEN_SLABS).define('W', net.minecraft.tags.ItemTags.PLANKS)
                .unlockedBy("has_planks", has(net.minecraft.tags.ItemTags.PLANKS)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.SCRIBING_TOOLS.get())
                .requires(net.neoforged.neoforge.common.crafting.DataComponentIngredient.of(true,
                        net.minecraft.core.component.DataComponentPredicate.EMPTY, ModItems.PHIAL.get()))
                .requires(Items.FEATHER).requires(Tags.Items.DYES_BLACK)
                .unlockedBy("has_feather", has(Items.FEATHER)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.SCRIBING_TOOLS.get())
                .requires(Items.GLASS_BOTTLE).requires(Items.FEATHER).requires(Tags.Items.DYES_BLACK)
                .unlockedBy("has_feather", has(Items.FEATHER)).save(output, ThaumicRekindled.id("scribing_tools_from_bottle"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, ModItems.SCRIBING_TOOLS.get())
                .requires(ModItems.SCRIBING_TOOLS.get()).requires(Tags.Items.DYES_BLACK)
                .unlockedBy("has_tools", has(ModItems.SCRIBING_TOOLS.get())).save(output, ThaumicRekindled.id("scribing_tools_refill"));
        // original Clusters0-6
        ShapelessRecipeBuilder mixed = ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS,
                ModBlocks.MIXED_CRYSTAL.get());
        for (CrystalType type : CrystalType.values()) {
            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModBlocks.CRYSTALS.get(type).get())
                    .requires(ModItems.SHARDS.get(type).get(), 6)
                    .unlockedBy("has_shard", has(ModItems.SHARDS.get(type).get())).save(output);
            mixed.requires(ModItems.SHARDS.get(type).get());
        }
        mixed.unlockedBy("has_shard", has(ModItems.SHARDS.get(CrystalType.AIR).get())).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.THAUMOMETER.get())
                .pattern(" 1 ").pattern("IGI").pattern(" 1 ")
                .define('I', Tags.Items.INGOTS_GOLD).define('G', Tags.Items.GLASS_BLOCKS_COLORLESS)
                .define('1', ModTags.Items.SHARDS)
                .unlockedBy("has_shard", has(ModTags.Items.SHARDS)).save(output);

        cook(output, "salis_mundus", Ingredient.of(ModItems.BALANCED_SHARD), has(ModItems.BALANCED_SHARD),
                new ItemStack(ModItems.SALIS_MUNDUS.get()));

        wand(output);
        arcane(output);
        crucible(output);
        metalGear(output);
        distillery(output);
        voidMetal(output);
        infusion(output);
        golemancy(output);
        enchantments(output);

        quadrupleFrom(output, ModBlocks.ARCANE_STONE_BRICKS.block(), ModBlocks.ARCANE_STONE);
        quadrupleFrom(output, ModBlocks.OBSIDIAN_TILE, net.minecraft.world.item.Items.OBSIDIAN);
        // original ArcaneStone3-4; the ancient stairs and slab have no recipe
        StoneSet bricks = ModBlocks.ARCANE_STONE_BRICKS;
        stairBuilder(bricks.stairs(), Ingredient.of(bricks.block())).unlockedBy("has_input", has(bricks.block())).save(output);
        slab(output, RecipeCategory.BUILDING_BLOCKS, bricks.slab(), bricks.block());

        nodeStabilizer(output);
        visNet(output);

        // original: four amber make a block, a block or bricks give four back, four blocks make four bricks
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.AMBER_BLOCK.get())
                .pattern("##").pattern("##").define('#', ModTags.Items.GEMS_AMBER)
                .unlockedBy("has_amber", has(ModTags.Items.GEMS_AMBER)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.AMBER.get(), 4)
                .requires(ModBlocks.AMBER_BLOCK.get())
                .unlockedBy("has_block", has(ModBlocks.AMBER_BLOCK.get())).save(output, ThaumicRekindled.id("amber_from_block"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.AMBER.get(), 4)
                .requires(ModBlocks.AMBER_BRICKS.get())
                .unlockedBy("has_bricks", has(ModBlocks.AMBER_BRICKS.get())).save(output, ThaumicRekindled.id("amber_from_bricks"));
        quadrupleFrom(output, ModBlocks.AMBER_BRICKS, ModBlocks.AMBER_BLOCK);
        // original BlockTallow
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.TALLOW_BLOCK.get())
                .pattern("###").pattern("###").pattern("###").define('#', ModItems.TALLOW)
                .unlockedBy("has_tallow", has(ModItems.TALLOW)).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TALLOW.get(), 9)
                .requires(ModBlocks.TALLOW_BLOCK.get())
                .unlockedBy("has_block", has(ModBlocks.TALLOW_BLOCK.get())).save(output, ThaumicRekindled.id("tallow_from_block"));

        distill(output, ModBlocks.SHIMMERLEAF, ModItems.QUICKSILVER);
        distill(output, ModBlocks.CINDERPEARL, Items.BLAZE_POWDER);

        for (WoodSet wood : ModBlocks.WOODS) {
            planksFromLogs(output, wood.planks(), wood.logsItemTag(), 4);
            stairBuilder(wood.stairs(), Ingredient.of(wood.planks())).group("wooden_stairs")
                    .unlockedBy("has_planks", has(wood.planks())).save(output);
            slab(output, RecipeCategory.BUILDING_BLOCKS, wood.slab(), wood.planks());
        }

        cluster(output, "iron_ingot", ModItems.IRON_CLUSTER, Items.IRON_INGOT);
        cluster(output, "gold_ingot", ModItems.GOLD_CLUSTER, Items.GOLD_INGOT);
        cluster(output, "copper_ingot", ModItems.COPPER_CLUSTER, Items.COPPER_INGOT);
        foreignIngots(output);
        cluster(output, "quicksilver", ModItems.CINNABAR_CLUSTER, ModItems.QUICKSILVER);
    }

    private static void quadrupleFrom(RecipeOutput output, ItemLike result, ItemLike input) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result, 4)
                .pattern("##").pattern("##")
                .define('#', input)
                .unlockedBy("has_input", has(input))
                .save(output, conversion(result, input));
    }

    private static void distill(RecipeOutput output, ItemLike plant, ItemLike result) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, result)
                .requires(plant)
                .unlockedBy("has_input", has(plant))
                .save(output, conversion(result, plant));
    }

    // original's NodeTransducer, NodeRelay and NodeChargeRelay
    private void visNet(RecipeOutput output) {
        arcane(output, "deconstruction_table", "deconstructor", new ItemStack(ModBlocks.DECONSTRUCTION_TABLE.get()),
                AspectList.of(ModAspects.ENTROPY, 20),
                Map.of('S', Ingredient.of(ModItems.THAUMOMETER),
                        'A', Ingredient.of(Items.GOLDEN_AXE),
                        'T', Ingredient.of(ModBlocks.WOODEN_TABLE),
                        'P', Ingredient.of(Items.GOLDEN_PICKAXE)),
                " S ", "ATP");
        arcane(output, "node_transducer", "vis_power", new ItemStack(ModBlocks.NODE_TRANSDUCER.get()),
                AspectList.of(ModAspects.FIRE, 32).add(ModAspects.AIR, 32).add(ModAspects.ENTROPY, 32),
                Map.of('S', Ingredient.of(ModBlocks.NODE_STABILIZER.get()),
                        'C', Ingredient.of(Items.COMPARATOR),
                        'I', Ingredient.of(Items.IRON_INGOT),
                        'R', Ingredient.of(Blocks.REDSTONE_BLOCK),
                        'A', Ingredient.of(ModTags.Items.NITOR)),
                "RCR", "ISI", "RAR");
        arcane(output, "vis_relay", "vis_power", new ItemStack(ModBlocks.VIS_RELAY.get(), 2),
                AspectList.of(ModAspects.FIRE, 8).add(ModAspects.ORDER, 8),
                Map.of('I', Ingredient.of(Items.IRON_INGOT),
                        'S', Ingredient.of(ModItems.BALANCED_SHARD.get())),
                " I ", "ISI", " I ");
        arcane(output, "workbench_charger", "vis_charge_relay", new ItemStack(ModBlocks.WORKBENCH_CHARGER.get()),
                AspectList.of(ModAspects.FIRE, 16).add(ModAspects.ORDER, 16).add(ModAspects.AIR, 16),
                Map.of('I', Ingredient.of(Items.IRON_INGOT),
                        'R', Ingredient.of(ModBlocks.VIS_RELAY.get()),
                        'W', Ingredient.of(ModItems.WAND_RODS.get("greatwood").get())),
                " R ", "W W", "I I");
    }

    private void nodeStabilizer(RecipeOutput output) {
        arcane(output, "node_stabilizer", "node_stabilizer", new ItemStack(ModBlocks.NODE_STABILIZER.get()),
                AspectList.of(ModAspects.WATER, 32).add(ModAspects.EARTH, 32).add(ModAspects.ORDER, 32),
                Map.of('G', Ingredient.of(Items.GOLD_INGOT),
                        'Q', Ingredient.of(Blocks.QUARTZ_BLOCK),
                        'P', Ingredient.of(Blocks.PISTON),
                        'S', Ingredient.of(ModBlocks.ARCANE_STONE_BRICKS.block()),
                        'N', Ingredient.of(ModTags.Items.NITOR)),
                " G ", "QPQ", "SNS");
    }

    private void staffCore(RecipeOutput output, String stuff, String research, AspectList cost) {
        arcane(output, "wand_rod_" + stuff + "_staff", research,
                new ItemStack(ModItems.WAND_RODS.get(stuff + "_staff").get()), cost,
                Map.of('S', Ingredient.of(ModItems.PRIMAL_CHARM), 'G', Ingredient.of(ModItems.WAND_RODS.get(stuff))),
                "  S", " G ", "G  ");
    }

    private static void compress(RecipeOutput output, ItemLike small, TagKey<Item> smallTag, ItemLike big, TagKey<Item> bigTag) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, big)
                .pattern("###").pattern("###").pattern("###")
                .define('#', smallTag)
                .unlockedBy("has_input", has(smallTag))
                .save(output, conversion(big, small));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, small, 9)
                .requires(bigTag)
                .unlockedBy("has_input", has(bigTag))
                .save(output, conversion(small, big));
    }

    private static ResourceLocation conversion(ItemLike result, ItemLike input) {
        return ThaumicRekindled.id(getConversionRecipeName(result, input));
    }

    private static void cluster(RecipeOutput output, String resultName, ItemLike cluster, ItemLike result) {
        cook(output, resultName + "_from_cluster", Ingredient.of(cluster), has(cluster), new ItemStack(result, 2));
    }

    private static void cook(RecipeOutput output, String name, Ingredient input, Criterion<?> unlockedBy, ItemStack result) {
        SimpleCookingRecipeBuilder.smelting(input, RecipeCategory.MISC, result, 1.0F, 200)
                .unlockedBy("has_input", unlockedBy)
                .save(output, ThaumicRekindled.id(name + "_smelting"));
    }

    // no components: the result must stack with a wooden/iron wand built at the arcane workbench
    private void wand(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.WAND_CAPS.get("iron").get())
                .pattern("NNN")
                .pattern("N N")
                .define('N', Tags.Items.NUGGETS_IRON)
                .unlockedBy("has_nugget", has(Tags.Items.NUGGETS_IRON))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.WAND.get())
                .pattern("  C")
                .pattern(" S ")
                .pattern("C  ")
                .define('C', ModItems.WAND_CAPS.get("iron").get())
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy("has_cap", has(ModItems.WAND_CAPS.get("iron").get()))
                .save(output);

        SpecialRecipeBuilder.special(category -> ArcaneWandRecipe.INSTANCE)
                .save(output, ThaumicRekindled.id("arcane_wand").toString());
        SpecialRecipeBuilder.special(category -> me.moonscenty.thaumicrekindled.crafting.ArcaneSceptreRecipe.INSTANCE)
                .save(output, ThaumicRekindled.id("arcane_sceptre").toString());
    }

    private void arcane(RecipeOutput output) {
        arcane(output, "wand_cap_copper", "cap_copper", new ItemStack(ModItems.WAND_CAPS.get("copper").get()),
                AspectList.of(ModAspects.ORDER, 2).add(ModAspects.FIRE, 2).add(ModAspects.AIR, 2),
                Map.of('N', Ingredient.of(ModTags.Items.NUGGETS_COPPER)), "NNN", "N N");
        arcane(output, "wand_cap_gold", "cap_gold", new ItemStack(ModItems.WAND_CAPS.get("gold").get()),
                AspectList.of(ModAspects.ORDER, 3).add(ModAspects.FIRE, 3).add(ModAspects.AIR, 3),
                Map.of('N', Ingredient.of(Tags.Items.NUGGETS_GOLD)), "NNN", "N N");

        arcane(output, "wand_cap_silver_inert", "cap_silver", new ItemStack(ModItems.INERT_CAPS.get("silver").get()),
                AspectList.of(ModAspects.ORDER, 4).add(ModAspects.FIRE, 4).add(ModAspects.AIR, 4),
                Map.of('N', Ingredient.of(me.moonscenty.thaumicrekindled.item.ForeignMetal.SILVER.nuggets)), "NNN", "N N");
        arcane(output, "wand_cap_thaumium_inert", "cap_thaumium", new ItemStack(ModItems.INERT_CAPS.get("thaumium").get()),
                AspectList.of(ModAspects.ORDER, 6).add(ModAspects.FIRE, 6).add(ModAspects.AIR, 6),
                Map.of('N', Ingredient.of(ModTags.Items.NUGGETS_THAUMIUM)), "NNN", "N N");

        arcane(output, "wand_rod_greatwood", "rod_greatwood", new ItemStack(ModItems.WAND_RODS.get("greatwood").get()),
                AspectList.of(ModAspects.ENTROPY, 3),
                Map.of('G', Ingredient.of(ModBlocks.GREATWOOD.log())), " G", "G ");

        staffCore(output, "greatwood", "rod_greatwood_staff", AspectList.of(ModAspects.ORDER, 8));
        staffCore(output, "silverwood", "rod_silverwood_staff", AspectList.of(ModAspects.ORDER, 24));
        for (String primal : new String[] {"reed", "obsidian", "blaze", "ice", "quartz", "bone"}) {
            staffCore(output, primal, "rod_" + primal + "_staff", AspectList.of(ModAspects.ORDER, 14));
        }

        arcane(output, "arcane_stone", "arcane_stone", new ItemStack(ModBlocks.ARCANE_STONE, 9),
                AspectList.of(ModAspects.EARTH, 1).add(ModAspects.FIRE, 1),
                Map.of('S', Ingredient.of(Tags.Items.STONES), 'C', Ingredient.of(ModTags.Items.SHARDS)),
                "SSS", "SCS", "SSS");

        arcane(output, "enchanted_fabric", "ench_fabric", new ItemStack(ModItems.ENCHANTED_FABRIC.get()),
                AspectList.eachPrimal(1),
                Map.of('S', Ingredient.of(Items.STRING), 'C', Ingredient.of(ItemTags.WOOL)),
                " S ", "SCS", " S ");

        arcane(output, "cloth_chest", "ench_fabric", new ItemStack(ModItems.ROBES.get("cloth_chest").get()),
                AspectList.of(ModAspects.AIR, 5),
                Map.of('I', Ingredient.of(ModItems.ENCHANTED_FABRIC)), "I I", "III", "III");
        arcane(output, "cloth_legs", "ench_fabric", new ItemStack(ModItems.ROBES.get("cloth_legs").get()),
                AspectList.of(ModAspects.WATER, 5),
                Map.of('I', Ingredient.of(ModItems.ENCHANTED_FABRIC)), "III", "I I", "I I");
        arcane(output, "cloth_boots", "ench_fabric", new ItemStack(ModItems.ROBES.get("cloth_boots").get()),
                AspectList.of(ModAspects.EARTH, 3),
                Map.of('I', Ingredient.of(ModItems.ENCHANTED_FABRIC)), "I I", "I I");

        arcane(output, "focus_pouch", "focus_pouch", new ItemStack(ModItems.FOCUS_POUCH.get()),
                AspectList.of(ModAspects.EARTH, 10).add(ModAspects.ORDER, 10).add(ModAspects.ENTROPY, 10),
                Map.of('L', Ingredient.of(Items.LEATHER),
                        'G', Ingredient.of(Items.GOLD_INGOT),
                        'B', Ingredient.of(ModItems.MUNDANE_BELT)),
                "LGL", "LBL", "LLL");

        arcane(output, "goggles_of_revealing", "goggles",
                new ItemStack(ModItems.GOGGLES.get()),
                AspectList.of(ModAspects.AIR, 5).add(ModAspects.FIRE, 5).add(ModAspects.WATER, 5)
                        .add(ModAspects.EARTH, 5).add(ModAspects.ENTROPY, 3).add(ModAspects.ORDER, 3),
                Map.of('T', Ingredient.of(ModItems.THAUMOMETER),
                        'G', Ingredient.of(Items.GOLD_INGOT),
                        'L', Ingredient.of(Items.LEATHER)),
                "LGL", "L L", "TGT");

        arcane(output, "focal_manipulator", "focal_manipulation",
                new ItemStack(ModBlocks.FOCAL_MANIPULATOR.get()),
                AspectList.of(ModAspects.FIRE, 32).add(ModAspects.AIR, 32).add(ModAspects.ENTROPY, 32)
                        .add(ModAspects.EARTH, 32).add(ModAspects.WATER, 32).add(ModAspects.ORDER, 32),
                Map.of('I', Ingredient.of(Items.IRON_INGOT),
                        'Q', Ingredient.of(ModBlocks.ARCANE_STONE_BRICKS.slab()),
                        'S', Ingredient.of(ModBlocks.ARCANE_STONE),
                        'T', Ingredient.of(ModBlocks.WOODEN_TABLE),
                        'G', Ingredient.of(Items.GOLD_INGOT),
                        'P', Ingredient.of(ModItems.PRIMAL_CHARM)),
                "IQI", "SPS", "GTG");

        arcane(output, "primal_charm", "basic_artiface", new ItemStack(ModItems.PRIMAL_CHARM.get()),
                AspectList.of(ModAspects.EARTH, 25).add(ModAspects.FIRE, 25).add(ModAspects.AIR, 25)
                        .add(ModAspects.WATER, 25).add(ModAspects.ORDER, 25).add(ModAspects.ENTROPY, 25),
                Map.of('1', shard(CrystalType.AIR), '2', shard(CrystalType.FIRE), '3', shard(CrystalType.WATER),
                        '4', shard(CrystalType.EARTH), '5', shard(CrystalType.ORDER), '6', shard(CrystalType.ENTROPY),
                        'I', Ingredient.of(Items.GOLD_INGOT), 'S', Ingredient.of(ModItems.BALANCED_SHARD)),
                "123", "ISI", "456");
        shapeless(output, "mirrored_glass", "basic_artiface", new ItemStack(ModItems.MIRRORED_GLASS.get()),
                AspectList.of(ModAspects.FIRE, 10).add(ModAspects.EARTH, 10),
                Ingredient.of(ModItems.QUICKSILVER), Ingredient.of(net.neoforged.neoforge.common.Tags.Items.GLASS_PANES));
        arcane(output, "arcane_lamp", "arcane_lamp", new ItemStack(ModBlocks.ARCANE_LAMP.get()),
                AspectList.of(ModAspects.FIRE, 8).add(ModAspects.AIR, 8).add(ModAspects.WATER, 4).add(ModAspects.ENTROPY, 4),
                Map.of('S', Ingredient.of(Items.DAYLIGHT_DETECTOR),
                        'I', Ingredient.of(Items.IRON_INGOT),
                        'A', Ingredient.of(ModBlocks.AMBER_BLOCK.get()),
                        'N', Ingredient.of(ModTags.Items.NITOR)),
                " S ", "IAI", " N ");
        arcane(output, "hungry_chest", "hungry_chest", new ItemStack(ModBlocks.HUNGRY_CHEST.get()),
                AspectList.of(ModAspects.AIR, 5).add(ModAspects.ORDER, 3).add(ModAspects.ENTROPY, 3),
                Map.of('W', Ingredient.of(net.minecraft.tags.ItemTags.PLANKS),
                        'T', Ingredient.of(net.minecraft.tags.ItemTags.WOODEN_TRAPDOORS)),
                "WTW", "W W", "WWW");

        arcane(output, "flux_scrubber", "flux_scrub", new ItemStack(ModBlocks.FLUX_SCRUBBER.get()),
                AspectList.of(ModAspects.WATER, 16).add(ModAspects.ORDER, 16).add(ModAspects.AIR, 8),
                Map.of('B', Ingredient.of(ModBlocks.BELLOWS),
                        'G', Ingredient.of(Items.IRON_BARS),
                        'T', Ingredient.of(ModBlocks.TUBE),
                        'O', Ingredient.of(ModItems.FILTER),
                        'S', Ingredient.of(ModBlocks.ARCANE_STONE_BRICKS.block())),
                " B ", "GOG", "STS");
        arcane(output, "arcane_door", "warded_arcana", new ItemStack(ModBlocks.ARCANE_DOOR.get()),
                AspectList.of(ModAspects.WATER, 20).add(ModAspects.ORDER, 10).add(ModAspects.EARTH, 10)
                        .add(ModAspects.FIRE, 5),
                Map.of('T', Ingredient.of(ModTags.Items.INGOTS_THAUMIUM),
                        'B', Ingredient.of(ModItems.ZOMBIE_BRAIN),
                        'D', Ingredient.of(ModBlocks.GREATWOOD.planks())),
                "TDT", "DBD", "TDT");
        arcane(output, "warded_glass", "warded_arcana", new ItemStack(ModBlocks.WARDED_GLASS.get(), 8),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 10).add(ModAspects.EARTH, 5)
                        .add(ModAspects.FIRE, 5),
                Map.of('B', Ingredient.of(ModItems.ZOMBIE_BRAIN),
                        'G', Ingredient.of(Items.GLASS),
                        'W', Ingredient.of(ModBlocks.GREATWOOD.planks())),
                "GGG", "WBW", "GGG");
        arcane(output, "iron_arcane_key", "warded_arcana", new ItemStack(ModItems.IRON_ARCANE_KEY.get(), 2),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 5),
                Map.of('I', Ingredient.of(Items.IRON_INGOT),
                        'N', Ingredient.of(net.neoforged.neoforge.common.Tags.Items.NUGGETS_IRON)),
                "NNI", "N  ");
        arcane(output, "gold_arcane_key", "warded_arcana", new ItemStack(ModItems.GOLD_ARCANE_KEY.get(), 2),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 5),
                Map.of('I', Ingredient.of(Items.GOLD_INGOT),
                        'N', Ingredient.of(Items.GOLD_NUGGET)),
                "NNI", "N  ");
        arcane(output, "arcane_pressure_plate", "warded_arcana", new ItemStack(ModBlocks.ARCANE_PRESSURE_PLATE.get()),
                AspectList.of(ModAspects.WATER, 20).add(ModAspects.ORDER, 10).add(ModAspects.FIRE, 5)
                        .add(ModAspects.EARTH, 10),
                Map.of('T', Ingredient.of(ModItems.THAUMIUM_INGOT),
                        'B', Ingredient.of(ModItems.ZOMBIE_BRAIN),
                        'D', Ingredient.of(ModBlocks.GREATWOOD.planks())),
                " B ", "TDT");
        arcane(output, "levitator", "levitator", new ItemStack(ModBlocks.LEVITATOR.get()),
                AspectList.of(ModAspects.AIR, 10).add(ModAspects.EARTH, 5),
                Map.of('W', Ingredient.of(ModBlocks.GREATWOOD.planks()),
                        'E', Ingredient.of(ModItems.SHARDS.get(CrystalType.EARTH)),
                        'B', Ingredient.of(Items.IRON_INGOT),
                        'N', Ingredient.of(ModTags.Items.NITOR),
                        'A', Ingredient.of(ModItems.SHARDS.get(CrystalType.AIR))),
                "WEW", "BNB", "WAW");
        arcane(output, "barrier_stone", "pave_ward", new ItemStack(ModBlocks.BARRIER_STONE.get(), 4),
                AspectList.of(ModAspects.FIRE, 10).add(ModAspects.ORDER, 10),
                Map.of('S', Ingredient.of(ModBlocks.ARCANE_STONE_BRICKS.block()),
                        'A', Ingredient.of(ModItems.SHARDS.get(CrystalType.FIRE)),
                        'B', Ingredient.of(ModItems.SHARDS.get(CrystalType.ORDER))),
                "SAS", "SBS");
        arcane(output, "travel_stone", "pave_travel", new ItemStack(ModBlocks.TRAVEL_STONE.get(), 4),
                AspectList.of(ModAspects.EARTH, 10).add(ModAspects.AIR, 10),
                Map.of('S', Ingredient.of(ModBlocks.ARCANE_STONE_BRICKS.block()),
                        'A', Ingredient.of(ModItems.SHARDS.get(CrystalType.AIR)),
                        'B', Ingredient.of(ModItems.SHARDS.get(CrystalType.EARTH))),
                "SAS", "SBS");
        arcane(output, "arcane_ear", "arcane_ear", new ItemStack(ModBlocks.ARCANE_EAR.get()),
                AspectList.of(ModAspects.AIR, 10).add(ModAspects.ORDER, 10),
                Map.of('G', Ingredient.of(Items.GOLD_INGOT),
                        'I', Ingredient.of(Items.IRON_INGOT),
                        'B', Ingredient.of(ModItems.ZOMBIE_BRAIN),
                        'W', Ingredient.of(ModBlocks.GREATWOOD.planks()),
                        'R', Ingredient.of(Items.REDSTONE)),
                "GIG", "GBG", "WRW");

        arcane(output, "spa", "arcane_spa", new ItemStack(ModBlocks.SPA.get()),
                AspectList.of(ModAspects.WATER, 16).add(ModAspects.ORDER, 8).add(ModAspects.EARTH, 4),
                Map.of('Q', Ingredient.of(Items.QUARTZ_BLOCK),
                        'I', Ingredient.of(Items.IRON_BARS),
                        'S', Ingredient.of(ModBlocks.ARCANE_STONE),
                        'J', Ingredient.of(ModBlocks.JAR),
                        'P', Ingredient.of(Items.PISTON)),
                "QIQ", "SJS", "SPS");

        arcane(output, "bellows", "bellows", new ItemStack(ModBlocks.BELLOWS.get()),
                AspectList.of(ModAspects.AIR, 10).add(ModAspects.ORDER, 5),
                Map.of('W', Ingredient.of(net.minecraft.tags.ItemTags.PLANKS),
                        'L', Ingredient.of(Items.LEATHER),
                        'C', Ingredient.of(ModItems.SHARDS.get(CrystalType.AIR)),
                        'I', Ingredient.of(Items.IRON_INGOT)),
                "WW ", "LCI", "WW ");
    }

    private static Ingredient potion(net.minecraft.world.item.Item bottle,
            net.minecraft.core.Holder<net.minecraft.world.item.alchemy.Potion> potion) {
        return net.neoforged.neoforge.common.crafting.DataComponentIngredient.of(false,
                net.minecraft.world.item.alchemy.PotionContents.createItemStack(bottle, potion));
    }

    private void baubles(RecipeOutput output) {
        SpecialRecipeBuilder.special(me.moonscenty.thaumicrekindled.crafting.TripleMeatTreatRecipe::new)
                .save(output, ThaumicRekindled.id("triple_meat_treat").toString());
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MUNDANE_AMULET.get())
                .pattern(" S ").pattern("S S").pattern(" I ")
                .define('S', Items.STRING).define('I', Items.GOLD_INGOT)
                .unlockedBy("has_input", has(Items.GOLD_INGOT)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MUNDANE_RING.get())
                .pattern(" N ").pattern("N N").pattern(" N ")
                .define('N', Items.GOLD_NUGGET)
                .unlockedBy("has_input", has(Items.GOLD_NUGGET)).save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MUNDANE_BELT.get())
                .pattern(" L ").pattern("L L").pattern(" I ")
                .define('L', Items.LEATHER).define('I', Items.GOLD_INGOT)
                .unlockedBy("has_input", has(Items.GOLD_INGOT)).save(output);

        Ingredient charm = Ingredient.of(ModItems.PRIMAL_CHARM);
        Ingredient amber = Ingredient.of(ModItems.AMBER);
        Ingredient fabric = Ingredient.of(ModItems.ENCHANTED_FABRIC);
        Ingredient nitor = Ingredient.of(ModTags.Items.NITOR);
        Ingredient scribing = Ingredient.of(ModItems.SCRIBING_TOOLS);
        Ingredient balanced = Ingredient.of(ModItems.BALANCED_SHARD);
        Ingredient air = Ingredient.of(ModItems.SHARDS.get(me.moonscenty.thaumicrekindled.block.CrystalType.AIR).get());
        Ingredient earth = Ingredient.of(ModItems.SHARDS.get(me.moonscenty.thaumicrekindled.block.CrystalType.EARTH).get());
        Ingredient fire = Ingredient.of(ModItems.SHARDS.get(me.moonscenty.thaumicrekindled.block.CrystalType.FIRE).get());
        Ingredient water = Ingredient.of(ModItems.SHARDS.get(me.moonscenty.thaumicrekindled.block.CrystalType.WATER).get());

        infusion(output, "thaumostatic_girdle", Ingredient.of(ModItems.MUNDANE_BELT),
                List.of(air, Ingredient.of(Items.FEATHER), Ingredient.of(Items.GOLD_INGOT), earth,
                        Ingredient.of(Items.FEATHER), Ingredient.of(Items.GOLD_INGOT)),
                new ItemStack(ModItems.THAUMOSTATIC_GIRDLE.get()), AspectList.of(ModAspects.FLIGHT, 16)
                        .add(ModAspects.ENERGY, 32).add(ModAspects.AIR, 32).add(ModAspects.TRAVEL, 16),
                8, "hover_girdle");
        Ingredient mixedCluster = Ingredient.of(ModBlocks.MIXED_CRYSTAL);
        infusion(output, "vis_amulet", Ingredient.of(ModItems.MUNDANE_AMULET),
                List.of(charm, mixedCluster, mixedCluster, charm, mixedCluster, mixedCluster),
                new ItemStack(ModItems.VIS_AMULET.get()), AspectList.of(ModAspects.AURA, 24)
                        .add(ModAspects.ENERGY, 64).add(ModAspects.MAGIC, 64).add(ModAspects.VOID, 24),
                6, "vis_amulet");
        infusion(output, "runic_amulet", Ingredient.of(ModItems.MUNDANE_AMULET),
                List.of(charm, amber, fabric, nitor, nitor, scribing),
                new ItemStack(ModItems.RUNIC_AMULET.get()), AspectList.of(ModAspects.ARMOR, 20).add(ModAspects.MAGIC, 35).add(ModAspects.ENERGY, 35), 4, "runic_armor");
        infusion(output, "runic_ring", Ingredient.of(ModItems.MUNDANE_RING),
                List.of(charm, amber, fabric, nitor, scribing),
                new ItemStack(ModItems.RUNIC_RING.get()), AspectList.of(ModAspects.ARMOR, 10).add(ModAspects.MAGIC, 25).add(ModAspects.ENERGY, 25), 3, "runic_armor");
        infusion(output, "runic_girdle", Ingredient.of(ModItems.MUNDANE_BELT),
                List.of(charm, amber, fabric, nitor, nitor, nitor, scribing),
                new ItemStack(ModItems.RUNIC_GIRDLE.get()), AspectList.of(ModAspects.ARMOR, 30).add(ModAspects.MAGIC, 50).add(ModAspects.ENERGY, 50), 4, "runic_armor");
        infusion(output, "emergency_runic_amulet", Ingredient.of(ModItems.RUNIC_AMULET),
                List.of(balanced, earth, earth, potion(Items.POTION, net.minecraft.world.item.alchemy.Potions.STRONG_STRENGTH),
                        earth, earth),
                new ItemStack(ModItems.EMERGENCY_RUNIC_AMULET.get()), AspectList.of(ModAspects.ARMOR, 20).add(ModAspects.MAGIC, 35).add(ModAspects.EARTH, 32).add(ModAspects.VOID, 32), 7, "runic_emergency");
        infusion(output, "charged_runic_ring", Ingredient.of(ModItems.RUNIC_RING),
                List.of(balanced, fire, fire, potion(Items.POTION, net.minecraft.world.item.alchemy.Potions.STRONG_SWIFTNESS),
                        fire, fire),
                new ItemStack(ModItems.CHARGED_RUNIC_RING.get()), AspectList.of(ModAspects.ARMOR, 16).add(ModAspects.MAGIC, 16).add(ModAspects.ENERGY, 64), 6, "runic_charged");
        infusion(output, "revitalizing_runic_ring", Ingredient.of(ModItems.RUNIC_RING),
                List.of(balanced, water, water, potion(Items.POTION, net.minecraft.world.item.alchemy.Potions.LONG_REGENERATION),
                        water, water),
                new ItemStack(ModItems.REVITALIZING_RUNIC_RING.get()), AspectList.of(ModAspects.ARMOR, 16).add(ModAspects.MAGIC, 16).add(ModAspects.WATER, 32).add(ModAspects.HEAL, 32), 6, "runic_healing");
        infusion(output, "kinetic_runic_girdle", Ingredient.of(ModItems.RUNIC_GIRDLE),
                List.of(balanced, air, air, potion(Items.SPLASH_POTION, net.minecraft.world.item.alchemy.Potions.STRONG_HARMING),
                        air, air),
                new ItemStack(ModItems.KINETIC_RUNIC_GIRDLE.get()), AspectList.of(ModAspects.ARMOR, 33).add(ModAspects.MAGIC, 55).add(ModAspects.AIR, 64), 7, "runic_kinetic");
        // the altar works the real inputs out from what is on it; this ring and essentia are for the book
        output.accept(ThaumicRekindled.id("runic_augmentation"), new InfusionRecipe(
                Ingredient.of(ModTags.Items.RUNIC_AUGMENTABLE),
                List.of(Ingredient.of(Items.DIAMOND), Ingredient.of(ModItems.SALIS_MUNDUS)), ItemStack.EMPTY,
                AspectList.of(ModAspects.ARMOR, 16).add(ModAspects.MAGIC, 16).add(ModAspects.ENERGY, 32), 5,
                Optional.of(ThaumicRekindled.id("runic_augmentation")), Optional.empty(), Optional.empty(), true), null);
    }

    private void arcane(RecipeOutput output, String name, String research, ItemStack result, AspectList cost,
            Map<Character, Ingredient> key, String... pattern) {
        gated(output, research).accept(ThaumicRekindled.id(name), new ArcaneShapedRecipe("",
                ShapedRecipePattern.of(key, pattern), result, cost, Optional.ofNullable(research).map(ThaumicRekindled::id)),
                null);
    }

    private void shapeless(RecipeOutput output, String name, String research, ItemStack result, AspectList cost,
            Ingredient... ingredients) {
        NonNullList<Ingredient> laid = NonNullList.of(Ingredient.EMPTY, ingredients);
        output.accept(ThaumicRekindled.id(name), new ArcaneShapelessRecipe("", laid, result, cost,
                Optional.ofNullable(research).map(ThaumicRekindled::id)), null);
    }

    private void distillery(RecipeOutput output) {
        arcane(output, "filter", "distil_essentia", new ItemStack(ModItems.FILTER.get(), 2),
                AspectList.of(ModAspects.ORDER, 5).add(ModAspects.WATER, 5),
                Map.of('G', Ingredient.of(Tags.Items.INGOTS_GOLD),
                        'W', Ingredient.of(ModBlocks.SILVERWOOD.planks())), "GWG");

        arcane(output, "alchemical_furnace", "distil_essentia", new ItemStack(ModBlocks.ALCHEMICAL_FURNACE.get()),
                AspectList.of(ModAspects.FIRE, 5).add(ModAspects.WATER, 5),
                Map.of('C', Ingredient.of(ModBlocks.CRUCIBLE),
                        'F', Ingredient.of(Items.FURNACE),
                        'S', Ingredient.of(ModBlocks.ARCANE_STONE)),
                "SCS", "SFS", "SSS");

        arcane(output, "advanced_alchemical_construct", "adv_alchemy_furnace",
                new ItemStack(ModBlocks.ADVANCED_ALCHEMICAL_CONSTRUCT.get(), 4),
                AspectList.of(ModAspects.WATER, 10).add(ModAspects.ORDER, 30).add(ModAspects.EARTH, 10),
                Map.of('A', Ingredient.of(ModBlocks.ALCHEMICAL_CONSTRUCT), 'V', Ingredient.of(ModItems.VOID_INGOT),
                        'P', Ingredient.of(ModItems.PRIMORDIAL_PEARL)),
                "VAV", "APA", "VAV");
        arcane(output, "alchemical_construct", "distil_essentia", new ItemStack(ModBlocks.ALCHEMICAL_CONSTRUCT.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 5),
                Map.of('F', Ingredient.of(ModItems.FILTER), 'V', Ingredient.of(ModBlocks.TUBE_VALVE),
                        'T', Ingredient.of(ModBlocks.TUBE), 'W', Ingredient.of(ModBlocks.GREATWOOD.planks())),
                "VTF", "TWT", "FTV");
        arcane(output, "arcane_bore_base", "arcane_bore", new ItemStack(ModBlocks.ARCANE_BORE_BASE.get()),
                AspectList.of(ModAspects.AIR, 10).add(ModAspects.ORDER, 10),
                Map.of('W', Ingredient.of(ModBlocks.GREATWOOD.planks()),
                        'I', Ingredient.of(Tags.Items.INGOTS_IRON),
                        'D', Ingredient.of(Items.DISPENSER)),
                "WIW", "IDI", "WIW");
        arcane(output, "mnemonic_matrix", "thaumatorium", new ItemStack(ModBlocks.MNEMONIC_MATRIX.get()),
                AspectList.of(ModAspects.FIRE, 5).add(ModAspects.WATER, 5).add(ModAspects.ORDER, 5),
                Map.of('I', Ingredient.of(Tags.Items.INGOTS_IRON),
                        'A', Ingredient.of(ModItems.AMBER),
                        'B', Ingredient.of(ModItems.ZOMBIE_BRAIN)),
                "IAI", "ABA", "IAI");
        arcane(output, "centrifuge", "centrifuge", new ItemStack(ModBlocks.CENTRIFUGE.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 5).add(ModAspects.ENTROPY, 5),
                Map.of('T', Ingredient.of(ModBlocks.TUBE),
                        'A', Ingredient.of(ModBlocks.ALEMBIC),
                        'C', Ingredient.of(ModBlocks.ALCHEMICAL_CONSTRUCT),
                        'P', Ingredient.of(Items.PISTON)),
                " T ", "ACP", " T ");
        arcane(output, "crystallizer", "essentia_crystal", new ItemStack(ModBlocks.CRYSTALLIZER.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.EARTH, 15).add(ModAspects.ORDER, 5),
                Map.of('I', Ingredient.of(Tags.Items.INGOTS_IRON),
                        'D', Ingredient.of(Items.DISPENSER),
                        'Q', Ingredient.of(ModItems.BALANCED_SHARD),
                        'C', Ingredient.of(ModBlocks.ALCHEMICAL_CONSTRUCT),
                        'W', Ingredient.of(net.minecraft.tags.ItemTags.PLANKS),
                        'T', Ingredient.of(ModBlocks.TUBE)),
                "IDI", "QCQ", "WTW");

        arcane(output, "alembic", "distil_essentia", new ItemStack(ModBlocks.ALEMBIC.get()),
                AspectList.of(ModAspects.AIR, 5).add(ModAspects.WATER, 5),
                Map.of('F', Ingredient.of(ModItems.FILTER),
                        'I', Ingredient.of(Items.IRON_INGOT),
                        'G', Ingredient.of(Items.GOLD_INGOT),
                        'B', Ingredient.of(Items.BUCKET)),
                "FIG", "IBI", "I I");

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PHIAL.get(), 8)
                .pattern(" C ").pattern("G G").pattern(" G ")
                .define('G', Tags.Items.GLASS_BLOCKS)
                .define('C', Items.CLAY_BALL)
                .unlockedBy("has_glass", has(Tags.Items.GLASS_BLOCKS))
                .save(output);

        arcane(output, "void_jar", "jar_void", new ItemStack(ModBlocks.VOID_JAR.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ENTROPY, 15),
                Map.of('O', Ingredient.of(Items.OBSIDIAN), 'J', Ingredient.of(ModBlocks.JAR),
                        'P', Ingredient.of(Items.BLAZE_POWDER)),
                "O", "J", "P");
        arcane(output, "jar", "jar_label", new ItemStack(ModBlocks.JAR.get()),
                AspectList.of(ModAspects.WATER, 1),
                Map.of('G', Ingredient.of(Tags.Items.GLASS_PANES),
                        'W', Ingredient.of(ItemTags.WOODEN_SLABS)),
                "GWG", "G G", "GGG");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.JAR_LABEL.get(), 4)
                .requires(Tags.Items.DYES_BLACK)
                .requires(Tags.Items.SLIME_BALLS)
                .requires(Items.PAPER, 4)
                .unlockedBy("has_paper", has(Items.PAPER))
                .save(output);

        SpecialRecipeBuilder.special(LabelRecipe::writing).save(output, ThaumicRekindled.id("jar_label_writing").toString());
        SpecialRecipeBuilder.special(LabelRecipe::wiping).save(output, ThaumicRekindled.id("jar_label_wiping").toString());

        tubes(output);
    }

    private void tubes(RecipeOutput output) {
        arcane(output, "tube", "tubes", new ItemStack(ModBlocks.TUBE.get(), 8),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 5),
                Map.of('I', Ingredient.of(Tags.Items.INGOTS_IRON),
                        'B', Ingredient.of(Tags.Items.NUGGETS_GOLD),
                        'G', Ingredient.of(Tags.Items.GLASS_BLOCKS),
                        'Q', Ingredient.of(ModTags.Items.NUGGETS_QUICKSILVER)),
                " Q ", "IGI", " B ");

        arcane(output, "essentia_resonator", "tubes", new ItemStack(ModItems.ESSENTIA_RESONATOR.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.AIR, 5),
                Map.of('I', Ingredient.of(Tags.Items.INGOTS_IRON),
                        'N', Ingredient.of(Tags.Items.GEMS_QUARTZ),
                        'S', Ingredient.of(Tags.Items.RODS_WOODEN)),
                "I I", "INI", " S ");

        shapeless(output, "tube_valve", "tubes", new ItemStack(ModBlocks.TUBE_VALVE.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 5),
                Ingredient.of(ModBlocks.TUBE), Ingredient.of(Items.LEVER));

        shapeless(output, "tube_filter", "tube_filter", new ItemStack(ModBlocks.TUBE_FILTER.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 16),
                Ingredient.of(ModBlocks.TUBE), Ingredient.of(ModItems.FILTER));

        shapeless(output, "tube_restrict", "tube_filter", new ItemStack(ModBlocks.TUBE_RESTRICT.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.EARTH, 16),
                Ingredient.of(ModBlocks.TUBE), Ingredient.of(Tags.Items.STONES));

        shapeless(output, "tube_oneway", "tube_filter", new ItemStack(ModBlocks.TUBE_ONEWAY.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 8).add(ModAspects.ENTROPY, 8),
                Ingredient.of(ModBlocks.TUBE), Ingredient.of(Tags.Items.DYES_BLUE));

        arcane(output, "tube_buffer", "centrifuge", new ItemStack(ModBlocks.TUBE_BUFFER.get()),
                AspectList.of(ModAspects.WATER, 5).add(ModAspects.ORDER, 5),
                Map.of('P', Ingredient.of(ModItems.PHIAL),
                        'V', Ingredient.of(ModBlocks.TUBE_VALVE),
                        'R', Ingredient.of(ModBlocks.TUBE_RESTRICT),
                        'T', Ingredient.of(ModBlocks.TUBE)),
                "PVP", "T T", "PRP");
    }

    private void infusion(RecipeOutput output) {
        arcane(output, "infusion_matrix", "infusion", new ItemStack(ModBlocks.INFUSION_MATRIX.get()),
                AspectList.of(ModAspects.ORDER, 40),
                Map.of('S', Ingredient.of(ModBlocks.ARCANE_STONE),
                        'B', Ingredient.of(ModTags.Items.SHARDS),
                        'E', Ingredient.of(Items.ENDER_PEARL)),
                "SBS", "BEB", "SBS");

        for (net.minecraft.world.item.DyeColor dye : net.minecraft.world.item.DyeColor.values()) {
            arcane(output, "banner_" + dye.getName(), "banners",
                    me.moonscenty.thaumicrekindled.block.BannerItem.of(dye, null),
                    AspectList.of(ModAspects.WATER, 5).add(ModAspects.EARTH, 5),
                    Map.of('W', Ingredient.of(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                                    net.minecraft.resources.ResourceLocation.withDefaultNamespace(dye.getName() + "_wool"))),
                            'S', Ingredient.of(Items.STICK),
                            'B', Ingredient.of(net.minecraft.tags.ItemTags.WOODEN_SLABS)),
                    "WS", "WS", "WB");
        }
        infusion(output, "eldritch_eye", Ingredient.of(Items.ENDER_EYE),
                List.of(Ingredient.of(ModItems.VOID_SEED), Ingredient.of(Items.GOLD_INGOT)),
                new ItemStack(ModItems.ELDRITCH_EYE.get()),
                AspectList.of(ModAspects.ELDRITCH, 64).add(ModAspects.VOID, 16).add(ModAspects.DARKNESS, 16)
                        .add(ModAspects.TRAVEL, 16), 5, "oculus");
        arcane(output, "arcane_pedestal", "infusion", new ItemStack(ModBlocks.ARCANE_PEDESTAL.get(), 2),
                AspectList.of(ModAspects.AIR, 5),
                Map.of('S', Ingredient.of(ModBlocks.ARCANE_STONE)),
                "SSS", " S ", "SSS");

        rod(output, "obsidian", Ingredient.of(Items.OBSIDIAN), 3,
                AspectList.of(ModAspects.EARTH, 12).add(ModAspects.MAGIC, 6).add(ModAspects.DARKNESS, 6),
                CrystalType.EARTH);
        rod(output, "ice", Ingredient.of(Items.ICE), 3,
                AspectList.of(ModAspects.WATER, 12).add(ModAspects.MAGIC, 6).add(ModAspects.COLD, 6),
                CrystalType.WATER);
        rod(output, "quartz", Ingredient.of(Items.QUARTZ_BLOCK), 3,
                AspectList.of(ModAspects.ORDER, 12).add(ModAspects.MAGIC, 6).add(ModAspects.CRYSTAL, 6),
                CrystalType.ORDER);
        rod(output, "reed", Ingredient.of(Items.SUGAR_CANE), 3,
                AspectList.of(ModAspects.AIR, 12).add(ModAspects.MAGIC, 6).add(ModAspects.MOTION, 6),
                CrystalType.AIR);
        rod(output, "blaze", Ingredient.of(Items.BLAZE_ROD), 3,
                AspectList.of(ModAspects.FIRE, 12).add(ModAspects.MAGIC, 6).add(ModAspects.BEAST, 6),
                CrystalType.FIRE);
        rod(output, "bone", Ingredient.of(Items.BONE), 3,
                AspectList.of(ModAspects.ENTROPY, 12).add(ModAspects.MAGIC, 6).add(ModAspects.UNDEAD, 6),
                CrystalType.ENTROPY);

        List<Ingredient> around = new java.util.ArrayList<>();
        around.add(Ingredient.of(ModItems.BALANCED_SHARD));
        AspectList evenly = AspectList.of(ModAspects.MAGIC, 9);
        for (CrystalType type : CrystalType.values()) {
            around.add(Ingredient.of(ModItems.SHARDS.get(type)));
            evenly = evenly.add(type.aspect(), 9);
        }
        infusion(output, "wand_rod_silverwood", Ingredient.of(ModBlocks.SILVERWOOD.log()), around,
                new ItemStack(ModItems.WAND_RODS.get("silverwood").get()), evenly, 5, "rod_silverwood");

        AspectList eachPrimal = AspectList.EMPTY;
        for (var primal : ModAspects.primals()) {
            eachPrimal = eachPrimal.add(primal, 32);
        }
        infusion(output, "wand_rod_primal_staff", Ingredient.of(ModItems.WAND_RODS.get("silverwood")),
                List.of(Ingredient.of(ModItems.PRIMAL_CHARM), Ingredient.of(ModItems.WAND_RODS.get("obsidian")),
                        Ingredient.of(ModItems.WAND_RODS.get("ice")), Ingredient.of(ModItems.WAND_RODS.get("quartz")),
                        Ingredient.of(ModItems.PRIMAL_CHARM), Ingredient.of(ModItems.WAND_RODS.get("reed")),
                        Ingredient.of(ModItems.WAND_RODS.get("blaze")), Ingredient.of(ModItems.WAND_RODS.get("bone"))),
                new ItemStack(ModItems.WAND_RODS.get("primal_staff").get()),
                eachPrimal.add(ModAspects.MAGIC, 64), 8, "rod_primal_staff");

        infusion(output, "traveller_boots", Ingredient.of(Items.LEATHER_BOOTS),
                List.of(Ingredient.of(ModItems.SHARDS.get(CrystalType.AIR)),
                        Ingredient.of(ModItems.SHARDS.get(CrystalType.AIR)),
                        Ingredient.of(ModItems.ENCHANTED_FABRIC), Ingredient.of(ModItems.ENCHANTED_FABRIC),
                        Ingredient.of(Items.FEATHER),
                        Ingredient.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH, Items.PUFFERFISH)),
                new ItemStack(ModItems.TRAVELLER_BOOTS.get()),
                AspectList.of(ModAspects.FLIGHT, 25).add(ModAspects.TRAVEL, 25), 1, "boots_traveller");

        voidRobe(output, "void_robe_helm", "void_helmet",
                List.of(Ingredient.of(ModItems.GOGGLES), Ingredient.of(ModItems.ENCHANTED_FABRIC),
                        Ingredient.of(ModItems.ENCHANTED_FABRIC), Ingredient.of(ModItems.SALIS_MUNDUS),
                        Ingredient.of(ModItems.ENCHANTED_FABRIC), Ingredient.of(ModItems.ENCHANTED_FABRIC)),
                AspectList.of(ModAspects.METAL, 16).add(ModAspects.SENSES, 16).add(ModAspects.ARMOR, 16).add(ModAspects.CLOTH, 16).add(ModAspects.MAGIC, 16).add(ModAspects.ELDRITCH, 16).add(ModAspects.VOID, 16));
        voidRobe(output, "void_robe_chest", "void_chestplate",
                List.of(Ingredient.of(ModItems.ROBES.get("cloth_chest")), Ingredient.of(ModItems.VOID_INGOT),
                        Ingredient.of(ModItems.THAUMIUM_INGOT), Ingredient.of(ModItems.SALIS_MUNDUS),
                        Ingredient.of(ModItems.ENCHANTED_FABRIC), Ingredient.of(Items.LEATHER)),
                AspectList.of(ModAspects.METAL, 24).add(ModAspects.ARMOR, 24).add(ModAspects.CLOTH, 24).add(ModAspects.MAGIC, 16).add(ModAspects.ELDRITCH, 16).add(ModAspects.VOID, 24));
        voidRobe(output, "void_robe_legs", "void_leggings",
                List.of(Ingredient.of(ModItems.ROBES.get("cloth_legs")), Ingredient.of(ModItems.VOID_INGOT),
                        Ingredient.of(ModItems.THAUMIUM_INGOT), Ingredient.of(ModItems.SALIS_MUNDUS),
                        Ingredient.of(ModItems.ENCHANTED_FABRIC), Ingredient.of(Items.LEATHER)),
                AspectList.of(ModAspects.METAL, 20).add(ModAspects.ARMOR, 20).add(ModAspects.CLOTH, 20).add(ModAspects.MAGIC, 16).add(ModAspects.ELDRITCH, 16).add(ModAspects.VOID, 20));

        fortress(output, "fortress_helm", "thaumium_helmet", 2,
                List.of(Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Items.GOLD_INGOT),
                        Ingredient.of(Items.EMERALD)),
                AspectList.of(ModAspects.METAL, 24).add(ModAspects.ARMOR, 16).add(ModAspects.MAGIC, 16));
        fortress(output, "fortress_chest", "thaumium_chestplate", 4,
                List.of(Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Items.LEATHER)),
                AspectList.of(ModAspects.METAL, 24).add(ModAspects.ARMOR, 24).add(ModAspects.MAGIC, 16));
        fortress(output, "fortress_legs", "thaumium_leggings", 3,
                List.of(Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Items.LEATHER)),
                AspectList.of(ModAspects.METAL, 24).add(ModAspects.ARMOR, 20).add(ModAspects.MAGIC, 16));

        // the input helm itself comes back, keeping its enchantments and wear
        helmFitting(output, "helm_goggles", HelmFitting.GOGGLES,
                List.of(Ingredient.of(Items.SLIME_BALL), Ingredient.of(ModItems.GOGGLES)),
                AspectList.of(ModAspects.SENSES, 32).add(ModAspects.AURA, 16).add(ModAspects.ARMOR, 16),
                HELM_GOGGLES_UNSTABLE);

        mask(output, "mask_grinning_devil", HelmFitting.GRINNING_DEVIL,
                List.of(Ingredient.of(Items.INK_SAC), Ingredient.of(ModBlocks.SHIMMERLEAF.get()),
                        Ingredient.of(ModItems.ZOMBIE_BRAIN)),
                AspectList.of(ModAspects.MIND, 64).add(ModAspects.HEAL, 64).add(ModAspects.ARMOR, 16));
        mask(output, "mask_angry_ghost", HelmFitting.ANGRY_GHOST,
                List.of(Ingredient.of(Items.BONE_MEAL), Ingredient.of(Items.POISONOUS_POTATO),
                        Ingredient.of(Items.WITHER_SKELETON_SKULL)),
                AspectList.of(ModAspects.ENTROPY, 64).add(ModAspects.DEATH, 64).add(ModAspects.ARMOR, 16));
        mask(output, "mask_sipping_fiend", HelmFitting.SIPPING_FIEND,
                List.of(Ingredient.of(Items.RED_DYE), Ingredient.of(Items.GHAST_TEAR),
                        Ingredient.of(Items.MILK_BUCKET)),
                AspectList.of(ModAspects.UNDEAD, 64).add(ModAspects.LIFE, 64).add(ModAspects.ARMOR, 16));

        infusion(output, "mirror", Ingredient.of(ModItems.MIRRORED_GLASS),
                List.of(Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Items.GOLD_INGOT),
                        Ingredient.of(Items.ENDER_PEARL)),
                new ItemStack(ModBlocks.MIRROR.get()),
                AspectList.of(ModAspects.TRAVEL, 8).add(ModAspects.DARKNESS, 8).add(ModAspects.EXCHANGE, 8), 1, "mirror");
        infusion(output, "hand_mirror", Ingredient.of(ModBlocks.MIRROR),
                List.of(Ingredient.of(Items.STICK), Ingredient.of(Items.COMPASS), Ingredient.of(Items.MAP)),
                new ItemStack(ModItems.HAND_MIRROR.get()),
                AspectList.of(ModAspects.TOOL, 16).add(ModAspects.TRAVEL, 16), 5, "mirror_hand");
        infusion(output, "mirror_essentia", Ingredient.of(ModItems.MIRRORED_GLASS),
                List.of(Ingredient.of(Tags.Items.INGOTS_IRON), Ingredient.of(Tags.Items.INGOTS_IRON),
                        Ingredient.of(Tags.Items.INGOTS_IRON), Ingredient.of(Items.ENDER_PEARL)),
                new ItemStack(ModBlocks.MIRROR_ESSENTIA.get()),
                AspectList.of(ModAspects.TRAVEL, 8).add(ModAspects.WATER, 8).add(ModAspects.EXCHANGE, 8), 2,
                "mirror_essentia");

        infusion(output, "arcane_bore", Ingredient.of(Items.PISTON),
                List.of(Ingredient.of(ModBlocks.GREATWOOD.planks()), Ingredient.of(ModBlocks.GREATWOOD.planks()),
                        Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Items.GOLD_INGOT),
                        Ingredient.of(Items.DIAMOND_PICKAXE), Ingredient.of(Items.DIAMOND_SHOVEL),
                        Ingredient.of(ModItems.SHARDS.get(me.moonscenty.thaumicrekindled.block.CrystalType.AIR)),
                        Ingredient.of(ModItems.SHARDS.get(me.moonscenty.thaumicrekindled.block.CrystalType.EARTH))),
                new ItemStack(ModBlocks.ARCANE_BORE.get()),
                AspectList.of(ModAspects.ENERGY, 16).add(ModAspects.MINE, 32).add(ModAspects.MECHANISM, 32)
                        .add(ModAspects.VOID, 16).add(ModAspects.MOTION, 16),
                4, "arcane_bore");

        infusion(output, "brain_jar", Ingredient.of(ModBlocks.JAR),
                List.of(Ingredient.of(ModItems.ZOMBIE_BRAIN), Ingredient.of(Items.SPIDER_EYE),
                        Ingredient.of(Items.WATER_BUCKET), Ingredient.of(Items.SPIDER_EYE)),
                new ItemStack(ModBlocks.BRAIN_JAR.get()),
                AspectList.of(ModAspects.MIND, 10).add(ModAspects.SENSES, 10).add(ModAspects.UNDEAD, 20),
                4, "jar_brain");

        infusion(output, "compound_recharge_focus", Ingredient.of(Items.COMPARATOR),
                List.of(Ingredient.of(ModItems.SHARDS.get(CrystalType.EARTH)), Ingredient.of(ModItems.FILTER),
                        Ingredient.of(ModItems.SHARDS.get(CrystalType.EARTH)), Ingredient.of(ModItems.FILTER),
                        Ingredient.of(ModItems.SHARDS.get(CrystalType.EARTH)), Ingredient.of(ModItems.FILTER),
                        Ingredient.of(ModItems.SHARDS.get(CrystalType.EARTH)), Ingredient.of(ModItems.FILTER)),
                new ItemStack(ModBlocks.COMPOUND_RECHARGE_FOCUS.get()),
                AspectList.of(ModAspects.ORDER, 10).add(ModAspects.MAGIC, 15).add(ModAspects.EXCHANGE, 10), 4,
                "wand_ped_foc");

        infusion(output, "essentia_reservoir", Ingredient.of(ModBlocks.TUBE_BUFFER),
                List.of(Ingredient.of(ModItems.VOID_INGOT), Ingredient.of(ModBlocks.JAR), Ingredient.of(ModBlocks.JAR),
                        Ingredient.of(ModItems.VOID_INGOT), Ingredient.of(ModBlocks.JAR), Ingredient.of(ModBlocks.JAR)),
                new ItemStack(ModBlocks.ESSENTIA_RESERVOIR.get()),
                AspectList.of(ModAspects.WATER, 8).add(ModAspects.VOID, 8).add(ModAspects.MAGIC, 8)
                        .add(ModAspects.EXCHANGE, 8), 6, "essentia_reservoir");

        infusion(output, "advanced_node_stabilizer", Ingredient.of(ModBlocks.NODE_STABILIZER),
                List.of(Ingredient.of(ModTags.Items.NITOR), Ingredient.of(Blocks.REDSTONE_BLOCK),
                        Ingredient.of(ModItems.ALUMENTUM), Ingredient.of(Blocks.REDSTONE_BLOCK),
                        Ingredient.of(ModTags.Items.NITOR), Ingredient.of(Blocks.REDSTONE_BLOCK),
                        Ingredient.of(ModItems.ALUMENTUM), Ingredient.of(Blocks.REDSTONE_BLOCK)),
                new ItemStack(ModBlocks.ADVANCED_NODE_STABILIZER.get()),
                AspectList.of(ModAspects.AURA, 32).add(ModAspects.MAGIC, 16).add(ModAspects.ORDER, 16)
                        .add(ModAspects.ENERGY, 16), 10, "node_stabilizer_adv");

        infusion(output, "recharge_pedestal", Ingredient.of(ModBlocks.ARCANE_PEDESTAL),
                List.of(Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Items.DIAMOND),
                        Ingredient.of(ModItems.PRIMAL_CHARM), Ingredient.of(Items.DIAMOND)),
                new ItemStack(ModBlocks.RECHARGE_PEDESTAL.get()),
                AspectList.of(ModAspects.AURA, 10).add(ModAspects.MAGIC, 15).add(ModAspects.EXCHANGE, 15),
                PEDESTAL_UNSTABLE, "wand_ped");

        infusion(output, "growth_lamp", Ingredient.of(ModBlocks.ARCANE_LAMP.get()),
                List.of(Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Items.BONE_MEAL),
                        Ingredient.of(ModItems.SHARDS.get(CrystalType.EARTH)), Ingredient.of(Items.GOLD_INGOT),
                        Ingredient.of(Items.BONE_MEAL), Ingredient.of(ModItems.SHARDS.get(CrystalType.EARTH))),
                new ItemStack(ModBlocks.GROWTH_LAMP.get()),
                AspectList.of(ModAspects.PLANT, 16).add(ModAspects.LIGHT, 8).add(ModAspects.LIFE, 16), LAMP_UNSTABLE, "lamp_growth");
        infusion(output, "fertility_lamp", Ingredient.of(ModBlocks.ARCANE_LAMP.get()),
                List.of(Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Items.WHEAT),
                        Ingredient.of(ModItems.SHARDS.get(CrystalType.FIRE)), Ingredient.of(Items.GOLD_INGOT),
                        Ingredient.of(Items.CARROT), Ingredient.of(ModItems.SHARDS.get(CrystalType.FIRE))),
                new ItemStack(ModBlocks.FERTILITY_LAMP.get()),
                AspectList.of(ModAspects.BEAST, 16).add(ModAspects.LIFE, 16).add(ModAspects.LIGHT, 8), LAMP_UNSTABLE, "lamp_fertility");

        elemental(output, "elemental_axe", "thaumium_axe", CrystalType.WATER, CrystalType.WATER,
                AspectList.of(ModAspects.WATER, 16).add(ModAspects.TREE, 8));
        elemental(output, "elemental_pickaxe", "thaumium_pickaxe", CrystalType.FIRE, CrystalType.FIRE,
                AspectList.of(ModAspects.FIRE, 8).add(ModAspects.MINE, 8).add(ModAspects.SENSES, 8));
        elemental(output, "elemental_sword", "thaumium_sword", CrystalType.AIR, CrystalType.AIR,
                AspectList.of(ModAspects.AIR, 8).add(ModAspects.MOTION, 8).add(ModAspects.ENERGY, 8));
        elemental(output, "elemental_shovel", "thaumium_shovel", CrystalType.EARTH, CrystalType.EARTH,
                AspectList.of(ModAspects.EARTH, 16).add(ModAspects.CRAFT, 8));
        elemental(output, "elemental_hoe", "thaumium_hoe", CrystalType.ORDER, CrystalType.ENTROPY,
                AspectList.of(ModAspects.HARVEST, 8).add(ModAspects.PLANT, 8).add(ModAspects.EARTH, 8));

        infusion(output, "primal_crusher", Ingredient.of(ModItems.PRIMORDIAL_PEARL),
                List.of(Ingredient.of(ModItems.PRIMAL_CHARM),
                        Ingredient.of(ModItems.METAL_TOOLS.get("void_pickaxe")),
                        Ingredient.of(ModItems.METAL_TOOLS.get("void_shovel")),
                        Ingredient.of(ModItems.PRIMAL_CHARM),
                        Ingredient.of(ModItems.ELEMENTAL_TOOLS.get("elemental_pickaxe")),
                        Ingredient.of(ModItems.ELEMENTAL_TOOLS.get("elemental_shovel"))),
                new ItemStack(ModItems.PRIMAL_CRUSHER.get()),
                AspectList.of(ModAspects.MINE, 24).add(ModAspects.TOOL, 24).add(ModAspects.ENTROPY, 16).add(ModAspects.VOID, 16).add(ModAspects.WEAPON, 16).add(ModAspects.ELDRITCH, 16).add(ModAspects.GREED, 16),
                CRUSHER_UNSTABLE, "primal_crusher");

        infusion(output, "wand_cap_silver", Ingredient.of(ModItems.INERT_CAPS.get("silver")),
                salis(2), new ItemStack(ModItems.WAND_CAPS.get("silver").get()),
                AspectList.of(ModAspects.ENERGY, 8).add(ModAspects.AURA, 4), 4, "cap_silver");
        infusion(output, "wand_cap_thaumium", Ingredient.of(ModItems.INERT_CAPS.get("thaumium")),
                salis(3), new ItemStack(ModItems.WAND_CAPS.get("thaumium").get()),
                AspectList.of(ModAspects.ENERGY, 12).add(ModAspects.AURA, 6), 5, "cap_thaumium");
        infusion(output, "wand_cap_void", Ingredient.of(ModItems.INERT_CAPS.get("void")),
                salis(4), new ItemStack(ModItems.WAND_CAPS.get("void").get()),
                AspectList.of(ModAspects.ENERGY, 18).add(ModAspects.VOID, 18)
                        .add(ModAspects.ELDRITCH, 18).add(ModAspects.AURA, 18), 8, "cap_void");
    }

    private void elemental(RecipeOutput output, String made, String from, CrystalType one, CrystalType two,
            AspectList essentia) {
        infusion(output, made, Ingredient.of(ModItems.METAL_TOOLS.get(from)),
                List.of(Ingredient.of(ModItems.SHARDS.get(one)), Ingredient.of(ModItems.SHARDS.get(two)),
                        Ingredient.of(Items.DIAMOND), Ingredient.of(ModBlocks.GREATWOOD.log())),
                new ItemStack(ModItems.ELEMENTAL_TOOLS.get(made).get()), essentia, ELEMENTAL_UNSTABLE,
                made.replace("pickaxe", "pick"));
    }

    // original's ConfigRecipes.initializeInfusionEnchantmentRecipes; every ring also takes a Salis Mundus
    private void enchantments(RecipeOutput output) {
        enchantment(output, me.moonscenty.thaumicrekindled.enchantment.ModEnchantments.REPAIR,
                ModTags.Items.REPAIR_ENCHANTABLE, 4,
                AspectList.of(ModAspects.MAGIC, 8).add(ModAspects.CRAFT, 10).add(ModAspects.ORDER, 10),
                Items.ANVIL);
        enchantment(output, me.moonscenty.thaumicrekindled.enchantment.ModEnchantments.HASTE,
                ModTags.Items.HASTE_ENCHANTABLE, 3,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.TRAVEL, 8).add(ModAspects.FLIGHT, 8),
                ModBlocks.NITOR);
        enchantment(output, Enchantments.PROTECTION, ItemTags.ARMOR_ENCHANTABLE, 1,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.ARMOR, 8), Items.IRON_INGOT);
        enchantment(output, Enchantments.FIRE_PROTECTION, ItemTags.ARMOR_ENCHANTABLE, 1,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.ARMOR, 4).add(ModAspects.FIRE, 4),
                Items.IRON_INGOT, Items.MAGMA_CREAM);
        enchantment(output, Enchantments.BLAST_PROTECTION, ItemTags.ARMOR_ENCHANTABLE, 1,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.ARMOR, 4).add(ModAspects.ENTROPY, 4),
                Items.IRON_INGOT, Items.GUNPOWDER);
        enchantment(output, Enchantments.PROJECTILE_PROTECTION, ItemTags.ARMOR_ENCHANTABLE, 1,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.ARMOR, 4).add(ModAspects.FLIGHT, 4),
                Items.IRON_INGOT, Items.ARROW);
        enchantment(output, Enchantments.FEATHER_FALLING, ItemTags.FOOT_ARMOR_ENCHANTABLE, 1,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.AIR, 4).add(ModAspects.FLIGHT, 4),
                Items.FEATHER);
        enchantment(output, Enchantments.RESPIRATION, ItemTags.HEAD_ARMOR_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.AIR, 8).add(ModAspects.WATER, 8),
                Items.SUGAR_CANE);
        enchantment(output, Enchantments.AQUA_AFFINITY, ItemTags.HEAD_ARMOR_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.MOTION, 8).add(ModAspects.WATER, 8),
                Items.SUGAR_CANE, Items.SLIME_BALL);
        enchantment(output, Enchantments.THORNS, ItemTags.ARMOR_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 8).add(ModAspects.PLANT, 8),
                Items.DEAD_BUSH, Items.QUARTZ);
        enchantment(output, Enchantments.SHARPNESS, ItemTags.SHARP_WEAPON_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 8), Items.IRON_SWORD);
        enchantment(output, Enchantments.SMITE, ItemTags.WEAPON_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 4).add(ModAspects.UNDEAD, 4),
                Items.IRON_SWORD, Items.GLOWSTONE_DUST);
        enchantment(output, Enchantments.BANE_OF_ARTHROPODS, ItemTags.WEAPON_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 4).add(ModAspects.BEAST, 4),
                Items.IRON_SWORD, ModItems.AMBER);
        enchantment(output, Enchantments.KNOCKBACK, ItemTags.SWORD_ENCHANTABLE, 1,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 3).add(ModAspects.MOTION, 3),
                Items.PISTON);
        enchantment(output, Enchantments.FIRE_ASPECT, ItemTags.FIRE_ASPECT_ENCHANTABLE, 3,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 4).add(ModAspects.FIRE, 8),
                Items.IRON_SWORD, Items.BLAZE_POWDER);
        enchantment(output, Enchantments.LOOTING, ItemTags.SWORD_ENCHANTABLE, 3,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 4).add(ModAspects.GREED, 8),
                Items.IRON_SWORD, Items.DIAMOND);
        enchantment(output, Enchantments.EFFICIENCY, ItemTags.MINING_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.TOOL, 4).add(ModAspects.ORDER, 4),
                Items.IRON_PICKAXE);
        enchantment(output, Enchantments.SILK_TOUCH, ItemTags.MINING_LOOT_ENCHANTABLE, 5,
                AspectList.of(ModAspects.MAGIC, 16).add(ModAspects.TOOL, 16).add(ModAspects.ORDER, 16)
                        .add(ModAspects.HARVEST, 16).add(ModAspects.MINE, 16),
                Items.IRON_PICKAXE, Items.COBWEB);
        enchantment(output, Enchantments.UNBREAKING, ItemTags.DURABILITY_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.TOOL, 4).add(ModAspects.ORDER, 8),
                Items.IRON_PICKAXE, Items.OBSIDIAN);
        enchantment(output, Enchantments.FORTUNE, ItemTags.MINING_LOOT_ENCHANTABLE, 3,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.TOOL, 4).add(ModAspects.GREED, 8),
                Items.IRON_PICKAXE, Items.DIAMOND);
        enchantment(output, Enchantments.POWER, ItemTags.BOW_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 8), Items.BOW);
        enchantment(output, Enchantments.PUNCH, ItemTags.BOW_ENCHANTABLE, 2,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 3).add(ModAspects.MOTION, 3),
                Items.PISTON);
        enchantment(output, Enchantments.FLAME, ItemTags.BOW_ENCHANTABLE, 3,
                AspectList.of(ModAspects.MAGIC, 4).add(ModAspects.WEAPON, 4).add(ModAspects.FIRE, 8),
                Items.BOW, Items.BLAZE_POWDER);
        enchantment(output, Enchantments.INFINITY, ItemTags.BOW_ENCHANTABLE, 5,
                AspectList.of(ModAspects.MAGIC, 8).add(ModAspects.WEAPON, 16).add(ModAspects.VOID, 16)
                        .add(ModAspects.EXCHANGE, 16),
                Items.BOW, Items.ARROW);
    }

    private void enchantment(RecipeOutput output, net.minecraft.resources.ResourceKey<
            net.minecraft.world.item.enchantment.Enchantment> which, TagKey<Item> takes, int instability,
            AspectList essentia, net.minecraft.world.level.ItemLike... ring) {
        List<Ingredient> wanted = new java.util.ArrayList<>();
        for (var item : ring) {
            wanted.add(Ingredient.of(item));
        }
        wanted.add(Ingredient.of(ModItems.SALIS_MUNDUS));
        output.accept(ThaumicRekindled.id("infusion_enchantment_" + which.location().getPath()),
                new InfusionRecipe(Ingredient.of(takes), wanted, ItemStack.EMPTY, essentia, instability,
                        Optional.of(ThaumicRekindled.id("infusion_enchantment")), Optional.of(which)), null);
    }

    private static List<Ingredient> salis(int many) {
        return java.util.Collections.nCopies(many, Ingredient.of(ModItems.SALIS_MUNDUS));
    }

    private void rod(RecipeOutput output, String name, Ingredient from, int instability, AspectList cost,
            CrystalType element) {
        infusion(output, "wand_rod_" + name, from,
                List.of(Ingredient.of(ModItems.BALANCED_SHARD), Ingredient.of(ModItems.SHARDS.get(element))),
                new ItemStack(ModItems.WAND_RODS.get(name).get()), cost, instability, "rod_" + name);
    }

    private static RecipeOutput gated(RecipeOutput output, String research) {
        return ModResearchProvider.gate(research).<RecipeOutput>map(output::withConditions).orElse(output);
    }

    private void infusion(RecipeOutput output, String name, Ingredient central, List<Ingredient> ring,
            ItemStack result, AspectList essentia, int instability, String research) {
        gated(output, research).accept(ThaumicRekindled.id(name), new InfusionRecipe(central, ring, result, essentia,
                instability,
                Optional.ofNullable(research).map(ThaumicRekindled::id)), null);
    }

    private void infusion(RecipeOutput output, String name, Ingredient central, List<Ingredient> ring,
            ItemStack result, AspectList essentia, int instability) {
        infusion(output, name, central, ring, result, essentia, instability, null);
    }

    private void mask(RecipeOutput output, String name, HelmFitting face, List<Ingredient> own,
            AspectList essentia) {
        List<Ingredient> ring = List.of(own.get(0), Ingredient.of(Items.IRON_INGOT), Ingredient.of(Items.LEATHER),
                own.get(1), own.get(2), Ingredient.of(Items.IRON_INGOT));
        helmFitting(output, name, face, ring, essentia, MASK_UNSTABLE);
    }

    private void helmFitting(RecipeOutput output, String name, HelmFitting face, List<Ingredient> ring,
            AspectList essentia, int instability) {
        output.accept(ThaumicRekindled.id(name), new InfusionRecipe(
                Ingredient.of(ModItems.FORTRESS.get("fortress_helm")), ring, ItemStack.EMPTY, essentia,
                instability, Optional.of(ThaumicRekindled.id(name.startsWith("mask_") ? name : "helm_goggles")),
                Optional.empty(), Optional.of(face)), null);
    }

    private void fortress(RecipeOutput output, String name, String from, int plates, List<Ingredient> rest,
            AspectList essentia) {
        List<Ingredient> ring = new java.util.ArrayList<>();
        for (int beaten = 0; beaten < plates; beaten++) {
            ring.add(Ingredient.of(ModItems.THAUMIUM_INGOT));
        }
        ring.addAll(rest);
        infusion(output, name, Ingredient.of(ModItems.METAL_ARMOUR.get(from)), ring,
                new ItemStack(ModItems.FORTRESS.get(name).get()), essentia, FORTRESS_UNSTABLE, "armor_fortress");
    }

    private void voidRobe(RecipeOutput output, String name, String from, List<Ingredient> ring,
            AspectList essentia) {
        infusion(output, name, Ingredient.of(ModItems.METAL_ARMOUR.get(from)), ring,
                new ItemStack(ModItems.ROBES.get(name).get()), essentia, VOID_ROBE_UNSTABLE, "armor_void_fortress");
    }

    private void metalGear(RecipeOutput output) {
        forge(output, "thaumium", ModTags.Items.INGOTS_THAUMIUM);
        forge(output, "void", ModTags.Items.INGOTS_VOID);
    }

    private void forge(RecipeOutput output, String metal, net.minecraft.tags.TagKey<Item> of) {
        Ingredient bar = Ingredient.of(of);
        Ingredient haft = Ingredient.of(Items.STICK);
        shape(output, metal + "_pickaxe", bar, haft, "III", " S ", " S ");
        shape(output, metal + "_axe", bar, haft, "II", "SI", "S ");
        shape(output, metal + "_shovel", bar, haft, "I", "S", "S");
        shape(output, metal + "_sword", bar, haft, "I", "I", "S");
        shape(output, metal + "_hoe", bar, haft, "II", "S ", "S ");
        shape(output, metal + "_helmet", bar, haft, "III", "I I");
        shape(output, metal + "_chestplate", bar, haft, "I I", "III", "III");
        shape(output, metal + "_leggings", bar, haft, "III", "I I", "I I");
        shape(output, metal + "_boots", bar, haft, "I I", "I I");
    }

    private void shape(RecipeOutput output, String name, Ingredient bar, Ingredient haft, String... rows) {
        Item made = ModItems.METAL_TOOLS.containsKey(name)
                ? ModItems.METAL_TOOLS.get(name).get() : ModItems.METAL_ARMOUR.get(name).get();
        var builder = ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, made)
                .define('I', bar)
                .unlockedBy("has_ingot", has(bar.getItems()[0].getItem()));
        if (String.join("", rows).indexOf('S') >= 0) {
            builder.define('S', haft);
        }
        for (String row : rows) {
            builder.pattern(row);
        }
        builder.save(output, ThaumicRekindled.id(name));
    }

    private void crucible(RecipeOutput output) {
        // original's Alt recipes
        crucible(output, "gunpowder_duplication", Ingredient.of(Items.GUNPOWDER), AspectList.of(ModAspects.FIRE, 4).add(ModAspects.ENTROPY, 4),
                new ItemStack(Items.GUNPOWDER, 2), "alchemical_duplication");
        crucible(output, "slime_ball_duplication", Ingredient.of(Items.SLIME_BALL), AspectList.of(ModAspects.WATER, 2).add(ModAspects.LIFE, 2),
                new ItemStack(Items.SLIME_BALL, 2), "alchemical_duplication");
        crucible(output, "clay_ball_duplication", Ingredient.of(Items.CLAY_BALL), AspectList.of(ModAspects.WATER, 1).add(ModAspects.EARTH, 2),
                new ItemStack(Items.CLAY_BALL, 2), "alchemical_duplication");
        crucible(output, "glowstone_dust_duplication", Ingredient.of(Tags.Items.DUSTS_GLOWSTONE), AspectList.of(ModAspects.LIGHT, 3).add(ModAspects.SENSES, 1),
                new ItemStack(Items.GLOWSTONE_DUST, 2), "alchemical_duplication");
        crucible(output, "ink_sac_duplication", Ingredient.of(Items.INK_SAC), AspectList.of(ModAspects.WATER, 2).add(ModAspects.SENSES, 2),
                new ItemStack(Items.INK_SAC, 2), "alchemical_duplication");
        crucible(output, "cobweb_from_string", Ingredient.of(Items.STRING), AspectList.of(ModAspects.TRAP, 2).add(ModAspects.CLOTH, 2),
                new ItemStack(Items.COBWEB), "alchemical_manufacture");
        crucible(output, "mossy_cobblestone_from_cobblestone", Ingredient.of(Items.COBBLESTONE), AspectList.of(ModAspects.PLANT, 2).add(ModAspects.MAGIC, 1),
                new ItemStack(Items.MOSSY_COBBLESTONE), "alchemical_manufacture");
        crucible(output, "ice_from_snow", Ingredient.of(Items.SNOW_BLOCK), AspectList.of(ModAspects.ORDER, 1).add(ModAspects.COLD, 1),
                new ItemStack(Items.ICE), "alchemical_manufacture");
        crucible(output, "cracked_stone_bricks_from_stone_bricks", Ingredient.of(Items.STONE_BRICKS), AspectList.of(ModAspects.ENTROPY, 2),
                new ItemStack(Items.CRACKED_STONE_BRICKS), "entropic_processing");
        crucible(output, "bone_meal_from_bone", Ingredient.of(Items.BONE), AspectList.of(ModAspects.ENTROPY, 1),
                new ItemStack(Items.BONE_MEAL, 4), "entropic_processing");
        crucible(output, "iron_cluster_from_ore", Ingredient.of(Tags.Items.ORES_IRON), AspectList.of(ModAspects.METAL, 1).add(ModAspects.ORDER, 1),
                new ItemStack(ModItems.IRON_CLUSTER.get()), "pure_iron");
        crucible(output, "gold_cluster_from_ore", Ingredient.of(Tags.Items.ORES_GOLD), AspectList.of(ModAspects.METAL, 1).add(ModAspects.ORDER, 1),
                new ItemStack(ModItems.GOLD_CLUSTER.get()), "pure_gold");
        crucible(output, "copper_cluster_from_ore", Ingredient.of(Tags.Items.ORES_COPPER), AspectList.of(ModAspects.METAL, 1).add(ModAspects.ORDER, 1),
                new ItemStack(ModItems.COPPER_CLUSTER.get()), "pure_copper");
        crucible(output, "iron_nugget_transmutation", Ingredient.of(Tags.Items.NUGGETS_IRON), AspectList.of(ModAspects.METAL, 2),
                new ItemStack(Items.IRON_NUGGET, 3), "trans_iron");
        crucible(output, "gold_nugget_transmutation", Ingredient.of(Tags.Items.NUGGETS_GOLD), AspectList.of(ModAspects.METAL, 2).add(ModAspects.GREED, 1),
                new ItemStack(Items.GOLD_NUGGET, 3), "trans_gold");
        crucible(output, "copper_nugget_transmutation", Ingredient.of(ModTags.Items.NUGGETS_COPPER),
                AspectList.of(ModAspects.METAL, 2).add(ModAspects.EXCHANGE, 1),
                new ItemStack(ModItems.COPPER_NUGGET.get(), 3), "trans_copper");
        foreignCrucible(output, me.moonscenty.thaumicrekindled.item.ForeignMetal.TIN, ModAspects.CRYSTAL);
        foreignCrucible(output, me.moonscenty.thaumicrekindled.item.ForeignMetal.SILVER, ModAspects.GREED);
        foreignCrucible(output, me.moonscenty.thaumicrekindled.item.ForeignMetal.LEAD, ModAspects.ORDER);
        crucible(output, "ethereal_bloom", Ingredient.of(ModBlocks.SHIMMERLEAF),
                AspectList.of(ModAspects.MAGIC, 16).add(ModAspects.PLANT, 16).add(ModAspects.HEAL, 16)
                        .add(ModAspects.TAINT, 8),
                new ItemStack(ModBlocks.ETHEREAL_BLOOM.get()), "ethereal_bloom");
        for (CrystalType from : new CrystalType[] {CrystalType.AIR, CrystalType.FIRE, CrystalType.WATER,
                CrystalType.EARTH, CrystalType.ORDER, CrystalType.ENTROPY}) {
            AspectList others = AspectList.EMPTY;
            for (CrystalType other : new CrystalType[] {CrystalType.AIR, CrystalType.FIRE, CrystalType.WATER,
                    CrystalType.EARTH, CrystalType.ORDER, CrystalType.ENTROPY}) {
                if (other != from) {
                    others = others.add(other.aspect(), 2);
                }
            }
            crucible(output, "balanced_shard_from_" + from.getName(),
                    Ingredient.of(ModItems.SHARDS.get(from)), others, new ItemStack(ModItems.BALANCED_SHARD.get()),
                    "crucible");
        }
        crucible(output, "thaumium_ingot_from_iron", Ingredient.of(Tags.Items.INGOTS_IRON),
                AspectList.of(ModAspects.MAGIC, 4),
                new ItemStack(ModItems.THAUMIUM_INGOT.get()), "thaumium");

        crucible(output, "bottle_taint", net.neoforged.neoforge.common.crafting.DataComponentIngredient.of(false,
                        me.moonscenty.thaumicrekindled.item.PhialItem.filled(new ItemStack(ModItems.PHIAL.get()),
                                ModAspects.TAINT)),
                AspectList.of(ModAspects.TAINT, 8).add(ModAspects.MAGIC, 8),
                new ItemStack(ModItems.BOTTLE_TAINT.get()), "bottle_taint");
        crucible(output, "liquid_death", Ingredient.of(Items.BUCKET),
                AspectList.of(ModAspects.DEATH, 32).add(ModAspects.POISON, 32).add(ModAspects.ENTROPY, 32),
                new ItemStack(ModItems.LIQUID_DEATH_BUCKET.get()), "liquid_death");
        crucible(output, "tallow", Ingredient.of(Items.ROTTEN_FLESH), AspectList.of(ModAspects.MAGIC, 2),
                new ItemStack(ModItems.TALLOW.get()), "tallow");

        crucible(output, "bath_salts", Ingredient.of(ModItems.SALIS_MUNDUS),
                AspectList.of(ModAspects.MIND, 6).add(ModAspects.AURA, 6).add(ModAspects.ORDER, 6)
                        .add(ModAspects.HEAL, 6),
                new ItemStack(ModItems.BATH_SALTS.get()), "bath_salts");
        crucible(output, "alumentum", Ingredient.of(ItemTags.COALS),
                AspectList.of(ModAspects.ENERGY, 3).add(ModAspects.FIRE, 3).add(ModAspects.ENTROPY, 3),
                new ItemStack(ModItems.ALUMENTUM.get()), "alumentum");
        crucible(output, "nitor", Ingredient.of(Items.GLOWSTONE_DUST),
                AspectList.of(ModAspects.ENERGY, 3).add(ModAspects.FIRE, 3).add(ModAspects.LIGHT, 3),
                new ItemStack(ModBlocks.NITOR.get()), "nitor");
        leftovers(output);
        foci(output);
    }

    private Ingredient shard(me.moonscenty.thaumicrekindled.block.CrystalType type) {
        return Ingredient.of(ModItems.SHARDS.get(type));
    }

    // original's golemancy recipes
    private void golemancy(RecipeOutput output) {
        var types = me.moonscenty.thaumicrekindled.golem.GolemType.class;
        Object[][] bodies = {
                {"STRAW", Ingredient.of(Items.HAY_BLOCK), 4},
                {"WOOD", Ingredient.of(ModBlocks.GREATWOOD.log()), 4},
                {"TALLOW", Ingredient.of(ModBlocks.TALLOW_BLOCK), 8},
                {"CLAY", Ingredient.of(Items.BRICKS), 4},
                {"FLESH", Ingredient.of(ModBlocks.FLESH_BLOCK), 8},
                {"STONE", Ingredient.of(Items.STONE_BRICKS), 4},
                {"IRON", Ingredient.of(Items.IRON_BLOCK), 4},
                {"THAUMIUM", Ingredient.of(ModBlocks.THAUMIUM_BLOCK), 8}};
        for (Object[] body : bodies) {
            var type = Enum.valueOf(types, (String) body[0]);
            int amount = (Integer) body[2];
            crucible(output, type.id() + "_golem", (Ingredient) body[1], AspectList.of(ModAspects.MAN, amount)
                    .add(ModAspects.MOTION, amount).add(ModAspects.SOUL, amount),
                    new ItemStack(ModItems.GOLEM_PLACERS.get(type).get()), "golem_" + type.id());
        }

        Ingredient blank = Ingredient.of(ModItems.GOLEM_CORE_BLANK);
        arcane(output, "golem_core_blank", "core_gather", new ItemStack(ModItems.GOLEM_CORE_BLANK.get()),
                AspectList.of(ModAspects.ORDER, 5).add(ModAspects.FIRE, 5),
                Map.of('C', Ingredient.of(Items.BRICK), 'N', Ingredient.of(ModTags.Items.NITOR)), " C ", "CNC", " C ");
        Object[][] cores = {
                {GolemParts.GATHER, blank, ModAspects.GREED, ModAspects.EARTH, "core_gather"},
                {GolemParts.FILL, blank, ModAspects.HUNGER, ModAspects.VOID, "core_fill"},
                {GolemParts.EMPTY, blank, ModAspects.GREED, ModAspects.VOID, "core_empty"},
                {GolemParts.HARVEST, blank, ModAspects.HARVEST, ModAspects.CROP, "core_harvest"},
                {GolemParts.GUARD, blank, ModAspects.WEAPON, ModAspects.TRAP, "core_guard"},
                {GolemParts.BUTCHER, Ingredient.of(core(GolemParts.GUARD)), ModAspects.FLESH, ModAspects.BEAST,
                        "core_butcher"},
                {GolemParts.LIQUID, blank, ModAspects.WATER, ModAspects.VOID, "core_liquid"}};
        for (Object[] core : cores) {
            @SuppressWarnings("unchecked")
            var first = (net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>) core[2];
            @SuppressWarnings("unchecked")
            var second = (net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect>) core[3];
            int index = (Integer) core[0];
            crucible(output, "golem_core_" + GolemParts.CORE_NAMES[index], (Ingredient) core[1],
                    AspectList.of(first, 5).add(second, 5), new ItemStack(core(index)), (String) core[4]);
        }
        infusion(output, "golem_core_essentia", Ingredient.of(core(GolemParts.LIQUID)),
                List.of(Ingredient.of(ModBlocks.JAR), potion(Items.POTION, Potions.WATER),
                        potion(Items.POTION, Potions.WATER), potion(Items.POTION, Potions.WATER)),
                new ItemStack(core(GolemParts.ESSENTIA)), AspectList.of(ModAspects.MAGIC, 15)
                        .add(ModAspects.WATER, 15).add(ModAspects.MOTION, 15), 2, "core_alchemy");
        infusion(output, "golem_core_sorting", Ingredient.of(ModItems.ZOMBIE_BRAIN),
                List.of(Ingredient.of(core(GolemParts.FILL)), Ingredient.of(Items.COMPARATOR),
                        Ingredient.of(core(GolemParts.EMPTY)), Ingredient.of(Items.PAPER)),
                new ItemStack(core(GolemParts.SORTING)), AspectList.of(ModAspects.VOID, 16)
                        .add(ModAspects.EXCHANGE, 16).add(ModAspects.HUNGER, 16).add(ModAspects.GREED, 16), 3,
                "core_sorting");
        infusion(output, "golem_core_lumber", Ingredient.of(core(GolemParts.HARVEST)),
                List.of(Ingredient.of(ModItems.ELEMENTAL_TOOLS.get("elemental_axe")), Ingredient.of(Items.IRON_AXE),
                        Ingredient.of(Items.IRON_AXE), Ingredient.of(Items.IRON_AXE)),
                new ItemStack(core(GolemParts.LUMBER)), AspectList.of(ModAspects.TOOL, 16)
                        .add(ModAspects.TREE, 16).add(ModAspects.HARVEST, 16), 2, "core_lumber");
        infusion(output, "golem_core_fish", Ingredient.of(core(GolemParts.HARVEST)),
                List.of(Ingredient.of(Items.FISHING_ROD), Ingredient.of(Items.COD), Ingredient.of(Items.PUFFERFISH),
                        Ingredient.of(Items.SALMON)),
                new ItemStack(core(GolemParts.FISH)), AspectList.of(ModAspects.WATER, 16)
                        .add(ModAspects.HARVEST, 16).add(ModAspects.BEAST, 16), 3, "core_fishing");
        infusion(output, "golem_core_use", Ingredient.of(core(GolemParts.EMPTY)),
                List.of(Ingredient.of(Items.COMPARATOR), Ingredient.of(Items.FLINT_AND_STEEL),
                        Ingredient.of(Items.SHEARS), Ingredient.of(Items.LEVER)),
                new ItemStack(core(GolemParts.USE)), AspectList.of(ModAspects.TOOL, 20)
                        .add(ModAspects.MECHANISM, 20).add(ModAspects.MAN, 20), 3, "core_use");

        var shards = new CrystalType[] {CrystalType.AIR, CrystalType.EARTH, CrystalType.FIRE, CrystalType.WATER,
                CrystalType.ORDER, CrystalType.ENTROPY};
        var primals = List.of(ModAspects.AIR, ModAspects.EARTH, ModAspects.FIRE, ModAspects.WATER, ModAspects.ORDER,
                ModAspects.ENTROPY);
        for (int upgrade = 0; upgrade < shards.length; upgrade++) {
            String name = GolemParts.UPGRADE_NAMES[upgrade];
            arcane(output, "golem_upgrade_" + name, "upgrade_" + name,
                    new ItemStack(ModItems.GOLEM_UPGRADES.get(upgrade).get()), AspectList.of(primals.get(upgrade), 10),
                    Map.of('N', Ingredient.of(Items.GOLD_NUGGET), 'C', Ingredient.of(ModItems.SHARDS.get(
                            shards[upgrade]))), "NNN", "NCN", "NNN");
        }

        Ingredient anyGolem = Ingredient.of(ModItems.GOLEM_PLACERS.values().stream()
                .map(net.neoforged.neoforge.registries.DeferredItem::get).toArray(ItemLike[]::new));
        ItemStack advanced = new ItemStack(ModItems.GOLEM_PLACERS.get(me.moonscenty.thaumicrekindled.golem.GolemType.STRAW)
                .get());
        advanced.set(ModDataComponents.GOLEM_BUILD.get(), me.moonscenty.thaumicrekindled.golem.GolemBuild.PLAIN.asAdvanced());
        gated(output, "advanced_golem").accept(ThaumicRekindled.id("advanced_golem"), new InfusionRecipe(anyGolem,
                List.of(Ingredient.of(Items.REDSTONE), Ingredient.of(Items.GLOWSTONE_DUST),
                        Ingredient.of(Items.GUNPOWDER), Ingredient.of(ModBlocks.JAR),
                        Ingredient.of(ModItems.ZOMBIE_BRAIN)),
                advanced, AspectList.of(ModAspects.MIND, 8).add(ModAspects.SENSES, 8).add(ModAspects.LIFE, 8), 3,
                Optional.of(ThaumicRekindled.id("advanced_golem")), Optional.empty(), Optional.empty(), false, true), null);

        infusion(output, "traveling_trunk", Ingredient.of(ModBlocks.HUNGRY_CHEST),
                List.of(Ingredient.of(Items.IRON_INGOT), Ingredient.of(ModBlocks.GREATWOOD.planks()),
                        Ingredient.of(ModItems.GOLEM_PLACERS.get(me.moonscenty.thaumicrekindled.golem.GolemType.WOOD)),
                        Ingredient.of(ModBlocks.GREATWOOD.planks())),
                new ItemStack(ModItems.TRAVELING_TRUNK.get()), AspectList.of(ModAspects.MOTION, 4)
                        .add(ModAspects.SOUL, 4).add(ModAspects.TRAVEL, 4).add(ModAspects.VOID, 16), 3,
                "travel_trunk");
        arcane(output, "golemancers_bell", "golem_bell", new ItemStack(ModItems.GOLEMANCERS_BELL.get()),
                AspectList.of(ModAspects.ORDER, 5), Map.of('S', Ingredient.of(net.neoforged.neoforge.common.Tags.Items
                        .RODS_WOODEN), 'Q', Ingredient.of(Items.QUARTZ)), " QQ", " QQ", "S  ");
        arcane(output, "golem_fetter", "golem_fetter", new ItemStack(ModBlocks.GOLEM_FETTER.get()),
                AspectList.of(ModAspects.EARTH, 5).add(ModAspects.ORDER, 5),
                Map.of('S', Ingredient.of(ModBlocks.ARCANE_STONE), 'I', Ingredient.of(Items.IRON_INGOT),
                        'B', Ingredient.of(ModBlocks.ARCANE_STONE_BRICKS.block()),
                        'R', Ingredient.of(Items.REDSTONE_BLOCK)), "SSS", "IRI", "BBB");

        accessory(output, 0, "tiny_hat", AspectList.of(ModAspects.ORDER, 8).add(ModAspects.FIRE, 8),
                Map.of('C', Ingredient.of(Items.BLACK_WOOL), 'G', Ingredient.of(Items.GOLD_INGOT)), " C ", " G ", "CCC");
        accessory(output, 1, "tiny_glasses", AspectList.of(ModAspects.AIR, 4).add(ModAspects.WATER, 4),
                Map.of('G', Ingredient.of(Items.GLASS), 'I', Ingredient.of(Items.IRON_INGOT)), "GIG");
        accessory(output, 2, "tiny_bowtie", AspectList.of(ModAspects.AIR, 4).add(ModAspects.ORDER, 4),
                Map.of('C', Ingredient.of(Items.BLACK_WOOL), 'S', Ingredient.of(Items.STRING)), "CSC", "C C");
        accessory(output, 3, "tiny_fez", AspectList.of(ModAspects.WATER, 4).add(ModAspects.EARTH, 4),
                Map.of('C', Ingredient.of(Items.RED_WOOL), 'S', Ingredient.of(Items.STRING)), "CCS", "CCS", "  S");
        accessory(output, 4, "tiny_dart", AspectList.of(ModAspects.AIR, 4).add(ModAspects.FIRE, 4),
                Map.of('I', Ingredient.of(Items.IRON_INGOT), 'D', Ingredient.of(Items.DISPENSER),
                        'A', Ingredient.of(Items.ARROW)), "AIA", "ADA", "AIA");
        accessory(output, 5, "tiny_visor", AspectList.of(ModAspects.EARTH, 4).add(ModAspects.WATER, 4),
                Map.of('I', Ingredient.of(Items.IRON_INGOT), 'H', Ingredient.of(Items.IRON_HELMET)), "IHI");
        accessory(output, 6, "tiny_armor", AspectList.of(ModAspects.EARTH, 8),
                Map.of('I', Ingredient.of(Items.IRON_INGOT), 'A', Ingredient.of(Items.IRON_CHESTPLATE)), "I I", "IAI");
        accessory(output, 7, "tiny_hammer", AspectList.of(ModAspects.EARTH, 4).add(ModAspects.FIRE, 4),
                Map.of('I', Ingredient.of(Items.IRON_INGOT)), "III", "III", " I ");
    }

    private static net.minecraft.world.item.Item core(int core) {
        return ModItems.GOLEM_CORES.get(core).get();
    }

    private void accessory(RecipeOutput output, int index, String research, AspectList cost,
            Map<Character, Ingredient> key, String... pattern) {
        arcane(output, "golem_" + GolemParts.ACCESSORY_NAMES[index], research,
                new ItemStack(ModItems.GOLEM_ACCESSORIES.get(index).get()), cost, key, pattern);
    }

    private void leftovers(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.FLESH_BLOCK.get())
                .define('F', Items.ROTTEN_FLESH).pattern("FFF").pattern("FFF").pattern("FFF")
                .unlockedBy("has_flesh", has(Items.ROTTEN_FLESH)).save(output, ThaumicRekindled.id("flesh_block"));
        crucible(output, "sanity_soap", Ingredient.of(ModBlocks.TALLOW_BLOCK.get()),
                AspectList.of(ModAspects.MIND, 16).add(ModAspects.ELDRITCH, 16).add(ModAspects.ORDER, 16)
                        .add(ModAspects.HEAL, 16),
                new ItemStack(ModItems.SANITY_SOAP.get()), "sane_soap");

        var white = ModBlocks.TALLOW_CANDLES.get(DyeColor.WHITE).get();
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, white, 3)
                .define('S', Items.STRING).define('T', ModItems.TALLOW.get()).pattern("S").pattern("T").pattern("T")
                .unlockedBy("has_tallow", has(ModItems.TALLOW.get())).save(output, ThaumicRekindled.id("tallow_candle"));
        for (DyeColor colour : DyeColor.values()) {
            if (colour == DyeColor.WHITE) {
                continue;
            }
            ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModBlocks.TALLOW_CANDLES.get(colour).get())
                    .requires(white).requires(colour.getTag())
                    .unlockedBy("has_candle", has(white))
                    .save(output, ThaumicRekindled.id(colour.getSerializedName() + "_tallow_candle"));
        }
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, white)
                .requires(Ingredient.of(ModBlocks.TALLOW_CANDLES.values().stream()
                        .map(candle -> new ItemStack(candle.get())))).requires(Items.BONE_MEAL)
                .unlockedBy("has_candle", has(white)).save(output, ThaumicRekindled.id("white_tallow_candle_bleached"));

        arcane(output, "bone_bow", "bone_bow", new ItemStack(ModItems.BONE_BOW.get()),
                AspectList.of(ModAspects.AIR, 16).add(ModAspects.ENTROPY, 32),
                Map.of('S', Ingredient.of(Items.STRING), 'B', Ingredient.of(Items.BONE),
                        'E', shard(me.moonscenty.thaumicrekindled.block.CrystalType.ENTROPY)),
                "SB ", "SEB", "SB ");

        ModItems.PRIMAL_ARROWS.forEach((type, arrow) -> arcane(output, "primal_arrow_" + type.getName(),
                "primal_arrow", new ItemStack(arrow.get(), 8), AspectList.of(type.aspect(), 8),
                Map.of('A', Ingredient.of(Items.ARROW), 'S', shard(type)), "AAA", "ASA", "AAA"));

        infusion(output, "thaumostatic_harness", Ingredient.of(Items.LEATHER_CHESTPLATE),
                List.of(shard(me.moonscenty.thaumicrekindled.block.CrystalType.AIR),
                        shard(me.moonscenty.thaumicrekindled.block.CrystalType.AIR),
                        Ingredient.of(ModBlocks.GREATWOOD.planks()), Ingredient.of(ModBlocks.GREATWOOD.planks()),
                        Ingredient.of(Items.COMPARATOR), Ingredient.of(Items.GOLD_INGOT),
                        Ingredient.of(Items.GOLD_INGOT), Ingredient.of(Tags.Items.INGOTS_IRON),
                        Ingredient.of(Tags.Items.INGOTS_IRON)),
                new ItemStack(ModItems.THAUMOSTATIC_HARNESS.get()),
                AspectList.of(ModAspects.FLIGHT, 32).add(ModAspects.ENERGY, 32).add(ModAspects.MECHANISM, 32)
                        .add(ModAspects.TRAVEL, 16), 6, "hover_harness");

        infusion(output, "sinister_stone", Ingredient.of(Items.FLINT),
                List.of(Ingredient.of(ModTags.Items.NITOR), shard(me.moonscenty.thaumicrekindled.block.CrystalType.ORDER),
                        Ingredient.of(ModItems.KNOWLEDGE_FRAGMENT),
                        shard(me.moonscenty.thaumicrekindled.block.CrystalType.ENTROPY)),
                new ItemStack(ModItems.SINISTER_STONE.get()),
                AspectList.of(ModAspects.SENSES, 8).add(ModAspects.DARKNESS, 8).add(ModAspects.ELDRITCH, 8)
                        .add(ModAspects.AURA, 8), 5, "sin_stone");
        infusion(output, "sanity_checker", Ingredient.of(ModItems.THAUMOMETER),
                List.of(Ingredient.of(ModItems.MIRRORED_GLASS), Ingredient.of(ModItems.ZOMBIE_BRAIN),
                        Ingredient.of(Items.DIAMOND)),
                new ItemStack(ModItems.SANITY_CHECKER.get()),
                AspectList.of(ModAspects.MIND, 24).add(ModAspects.SENSES, 24).add(ModAspects.ELDRITCH, 8), 4,
                "sanity_check");
    }

    private void foci(RecipeOutput output) {
        Ingredient quartz = Ingredient.of(Items.QUARTZ);
        var air = shard(me.moonscenty.thaumicrekindled.block.CrystalType.AIR);
        var earth = shard(me.moonscenty.thaumicrekindled.block.CrystalType.EARTH);
        var fire = shard(me.moonscenty.thaumicrekindled.block.CrystalType.FIRE);
        var water = shard(me.moonscenty.thaumicrekindled.block.CrystalType.WATER);
        var entropy = shard(me.moonscenty.thaumicrekindled.block.CrystalType.ENTROPY);
        focus(output, "fire", AspectList.of(ModAspects.FIRE, 20).add(ModAspects.ENTROPY, 10),
                Map.of('C', fire, 'Q', quartz, '#', Ingredient.of(Items.FIRE_CHARGE)), "CQC", "Q#Q", "CQC");
        focus(output, "shock", AspectList.of(ModAspects.AIR, 10).add(ModAspects.ORDER, 10).add(ModAspects.ENTROPY, 10),
                Map.of('C', air, 'Q', quartz, '#', Ingredient.of(Items.POTATO)), "CQC", "Q#Q", "CQC");
        focus(output, "frost", AspectList.of(ModAspects.WATER, 10).add(ModAspects.ORDER, 10).add(ModAspects.ENTROPY, 10),
                Map.of('C', water, 'Q', quartz, '#', Ingredient.of(Items.DIAMOND)), "CQC", "Q#Q", "CQC");
        focus(output, "excavation", AspectList.of(ModAspects.EARTH, 20).add(ModAspects.ENTROPY, 5).add(ModAspects.ORDER, 5),
                Map.of('C', earth, 'Q', quartz, '#', Ingredient.of(Tags.Items.GEMS_EMERALD)), "CQC", "Q#Q", "CQC");
        focus(output, "trade", AspectList.of(ModAspects.ORDER, 15).add(ModAspects.ENTROPY, 15).add(ModAspects.EARTH, 10),
                Map.of('C', Ingredient.of(ModItems.BALANCED_SHARD), 'Q', quartz,
                        '#', Ingredient.of(ModItems.QUICKSILVER)), "CQC", "Q#Q", "CQC");
        AspectList primals = AspectList.of(ModAspects.EARTH, 25).add(ModAspects.ENTROPY, 25)
                .add(ModAspects.ORDER, 25).add(ModAspects.AIR, 25).add(ModAspects.FIRE, 25)
                .add(ModAspects.WATER, 25);
        focus(output, "primal", primals, Map.of('C', Ingredient.of(Items.DIAMOND), 'Q', quartz,
                '#', Ingredient.of(ModItems.PRIMAL_CHARM)), "CQC", "Q#Q", "CQC");
        infusion(output, "focus_hole", Ingredient.of(Items.ENDER_PEARL),
                List.of(quartz, earth, quartz, air, quartz, entropy), new ItemStack(ModItems.FOCI.get("hole").get()),
                AspectList.of(ModAspects.TRAVEL, 25).add(ModAspects.ELDRITCH, 10).add(ModAspects.EXCHANGE, 10)
                        .add(ModAspects.ENTROPY, 25), 3, "focus_portable_hole");
        Ingredient quicksilver = Ingredient.of(ModItems.QUICKSILVER);
        var order = shard(me.moonscenty.thaumicrekindled.block.CrystalType.ORDER);
        infusion(output, "focus_warding", Ingredient.of(Items.NETHER_STAR),
                List.of(quicksilver, earth, quartz, order, quicksilver, earth, quartz, order),
                new ItemStack(ModItems.FOCI.get("warding").get()),
                AspectList.of(ModAspects.EARTH, 25).add(ModAspects.ARMOR, 25).add(ModAspects.ORDER, 25)
                        .add(ModAspects.MIND, 10), 4, "focus_warding");
        infusion(output, "focus_hellbat", Ingredient.of(Items.MAGMA_CREAM),
                List.of(quartz, fire, quartz, air, quartz, entropy),
                new ItemStack(ModItems.FOCI.get("hellbat").get()),
                AspectList.of(ModAspects.FIRE, 25).add(ModAspects.AIR, 15).add(ModAspects.BEAST, 15)
                        .add(ModAspects.ENTROPY, 25), 3, "focus_hellbat");
    }

    private void focus(RecipeOutput output, String name, AspectList cost, Map<Character, Ingredient> key,
            String... pattern) {
        arcane(output, "focus_" + name, "focus_" + name, new ItemStack(ModItems.FOCI.get(name).get()), cost, key,
                pattern);
    }

    private void voidMetal(RecipeOutput output) {
        crucible(output, "void_seed", Ingredient.of(Items.WHEAT_SEEDS),
                AspectList.of(ModAspects.DARKNESS, 8).add(ModAspects.VOID, 8).add(ModAspects.ELDRITCH, 2),
                new ItemStack(ModItems.VOID_SEED.get()), "void_metal");
        crucible(output, "void_ingot", Ingredient.of(ModItems.VOID_SEED),
                AspectList.of(ModAspects.METAL, 8),
                new ItemStack(ModItems.VOID_INGOT.get()), "void_metal");

        compress(output, ModItems.VOID_NUGGET, ModTags.Items.NUGGETS_VOID,
                ModItems.VOID_INGOT, ModTags.Items.INGOTS_VOID);

        arcane(output, "wand_cap_void_inert", "cap_void",
                new ItemStack(ModItems.INERT_CAPS.get("void").get()),
                AspectList.of(ModAspects.ENTROPY, 27).add(ModAspects.ORDER, 27)
                        .add(ModAspects.FIRE, 18).add(ModAspects.AIR, 18),
                Map.of('N', Ingredient.of(ModTags.Items.NUGGETS_VOID)), "NNN", "N N");
    }

    private void foreignCrucible(RecipeOutput output, me.moonscenty.thaumicrekindled.item.ForeignMetal metal,
            net.minecraft.core.Holder<me.moonscenty.thaumicrekindled.aspect.Aspect> own) {
        String name = metal.getSerializedName();
        crucible(output, name + "_cluster_from_ore", Ingredient.of(metal.ores),
                AspectList.of(ModAspects.METAL, 1).add(ModAspects.ORDER, 1), new ItemStack(metal.cluster()),
                "pure_" + name);
        crucible(output, name + "_nugget_transmutation", Ingredient.of(metal.nuggets),
                AspectList.of(ModAspects.METAL, 2).add(own, 1), new ItemStack(metal.nugget(), 3), "trans_" + name);
    }

    // original Config.initModCompatibility: nuggets, ingots and clusters, made only once the ingot is found
    private static void foreignIngots(RecipeOutput output) {
        for (me.moonscenty.thaumicrekindled.item.ForeignMetal metal : me.moonscenty.thaumicrekindled.item.ForeignMetal.values()) {
            String name = metal.getSerializedName();
            RecipeOutput found = output.withConditions(metal.ingotsFound());
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, metal.nugget(), 9)
                    .requires(metal.ingots)
                    .unlockedBy("has_input", has(metal.ingots))
                    .save(found, ThaumicRekindled.id(name + "_nugget_from_ingot"));
            found.accept(ThaumicRekindled.id(name + "_ingot_from_nuggets"), new me.moonscenty.thaumicrekindled.crafting
                    .ForeignIngotRecipes.Shaped(net.minecraft.world.item.crafting.ShapedRecipePattern.of(
                            Map.of('#', Ingredient.of(metal.nugget())), "###", "###", "###"), metal), null);
            found.accept(ThaumicRekindled.id(name + "_ingot_from_cluster_smelting"), new me.moonscenty.thaumicrekindled.crafting
                    .ForeignIngotRecipes.Smelting(Ingredient.of(metal.cluster()), metal), null);
        }
    }

    private void crucible(RecipeOutput output, String name, Ingredient catalyst, AspectList aspects,
            ItemStack result, String research) {
        gated(output, research).accept(ThaumicRekindled.id(name),
                new CrucibleRecipe(catalyst, aspects, result, Optional.of(ThaumicRekindled.id(research))), null);
    }
}
