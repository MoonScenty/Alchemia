package me.moonscenty.thaumicrekindled.aspect;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import me.moonscenty.thaumicrekindled.ThaumicRekindled;
import me.moonscenty.thaumicrekindled.crafting.ArcaneRecipe;
import me.moonscenty.thaumicrekindled.crafting.CrucibleRecipe;
import me.moonscenty.thaumicrekindled.crafting.InfusionRecipe;
import me.moonscenty.thaumicrekindled.registry.ModAspects;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

// Data-map aspects first; anything else is traced back through the recipes that make it.
public final class Aspects {
    private static final float CRAFTING_LOSS = 0.75F;
    private static final int MAX_PER_ASPECT = 64;
    private static final int MAX_DEPTH = 32;

    private static final Map<Item, AspectList> CACHE = new ConcurrentHashMap<>();
    // original getObjectTags: what recipes pass on, before getBonusTags
    private static final Map<Item, AspectList> RAW = new ConcurrentHashMap<>();
    private static Map<Item, List<RecipeHolder<?>>> byResult = Map.of();
    private static HolderLookup.Provider registries;

    private Aspects() {
    }

    public static void bind(RecipeManager recipes, HolderLookup.Provider lookup) {
        registries = lookup;
        byResult = indexByResult(recipes, lookup);
        CACHE.clear();
        RAW.clear();
        ThaumicRekindled.LOGGER.debug("Aspect lookup bound to {} recipes with results", byResult.size());
    }

    public static AspectList of(ItemStack stack) {
        if (stack.isEmpty()) {
            return AspectList.EMPTY;
        }
        int growth = me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.growthOf(stack);
        AspectList base = growth != 0 ? me.moonscenty.thaumicrekindled.block.taint.TaintFibreBlock.grownAspects(growth)
                : of(stack.getItem());
        if (stack.getItem() instanceof ContainedAspects holder) {
            base = base.add(holder.contained(stack));
        }
        // original getBonusTags: the six strongest are kept only here, at the end
        return AspectBonuses.ofStack(stack, base).cull();
    }

    public static AspectList of(Item item) {
        AspectList known = CACHE.get(item);
        if (known != null) {
            return known;
        }
        AspectList bonused = AspectBonuses.ofItem(item, lookup(item, new HashSet<>())).cull();
        CACHE.put(item, bonused);
        return bonused;
    }

    private static AspectList lookup(Item item, Set<Item> visiting) {
        AspectList known = RAW.get(item);
        if (known != null) {
            return known;
        }
        AspectList resolved = resolve(item, visiting);
        RAW.put(item, resolved);
        return resolved;
    }

    public static AspectList of(net.minecraft.world.entity.Entity entity) {
        if (entity instanceof net.minecraft.world.entity.player.Player player) {
            return ofPlayer(player.getGameProfile().getName());
        }
        // original getScanAspects: a dropped item is read as one of its stack
        if (entity instanceof net.minecraft.world.entity.item.ItemEntity item) {
            return of(item.getItem().copyWithCount(1));
        }
        // original: a powered creeper has its own entry
        if (entity instanceof net.minecraft.world.entity.monster.Creeper creeper && creeper.isPowered()) {
            return AspectList.of(ModAspects.PLANT, 3).add(ModAspects.FIRE, 3).add(ModAspects.ENERGY, 3);
        }
        AspectList kind = of(entity.getType());
        return entity instanceof OwnAspects own ? kind.add(own.ownAspects()) : kind;
    }

    // original ScanManager.generateEntityAspects: humanus 4 and three aspects picked by the name
    public static AspectList ofPlayer(String name) {
        AspectList man = AspectList.of(ModAspects.MAN, 4);
        switch (name.toLowerCase(java.util.Locale.ROOT)) {
            case "azanor" -> {
                return man.add(ModAspects.ELDRITCH, 20);
            }
            case "direwolf20" -> {
                return man.add(ModAspects.BEAST, 20);
            }
            case "pahimar" -> {
                return man.add(ModAspects.EXCHANGE, 20);
            }
            default -> {
                java.util.Random random = new java.util.Random(("player_" + name).hashCode());
                var all = ModAspects.REGISTRY.holders().toList();
                for (int i = 0; i < 3; i++) {
                    man = man.add(all.get(random.nextInt(all.size())), 4);
                }
                return man;
            }
        }
    }

    public static AspectList of(net.minecraft.world.level.block.Block block) {
        if (block.asItem() != net.minecraft.world.item.Items.AIR) {
            return of(block.asItem());
        }
        AspectList listed = block.builtInRegistryHolder().getData(ModDataMaps.BLOCK_ASPECTS);
        return listed == null ? AspectList.EMPTY : listed;
    }

    public static AspectList of(EntityType<?> type) {
        AspectList listed = type.builtInRegistryHolder().getData(ModDataMaps.ENTITY_ASPECTS);
        return listed == null ? AspectList.EMPTY : listed;
    }

    private static AspectList resolve(Item item, Set<Item> visiting) {
        AspectList listed = item.builtInRegistryHolder().getData(ModDataMaps.ITEM_ASPECTS);
        if (listed != null) {
            return listed;
        }

        AspectRule rule = item.builtInRegistryHolder().getData(ModDataMaps.ITEM_ASPECT_RULES);
        // original generateTags: capAspects(64) on what recipes give
        AspectList base = rule == null || rule.derive() ? derive(item, visiting).capAt(MAX_PER_ASPECT) : AspectList.EMPTY;
        if (rule == null) {
            return base;
        }
        if (rule.like().isPresent()) {
            base = base.add(lookup(rule.like().get().value(), visiting));
        }
        base = base.add(rule.add());
        for (var aspect : rule.take().sortedByName()) {
            base = base.reduce(aspect, rule.take().get(aspect));
        }
        return base;
    }

    private static AspectList derive(Item item, Set<Item> visiting) {
        // recipe cycles, and trees too deep to bother with
        if (visiting.size() >= MAX_DEPTH || !visiting.add(item)) {
            return AspectList.EMPTY;
        }

        try {
            return fromRecipes(byResult.getOrDefault(item, List.of()), visiting);
        } finally {
            visiting.remove(item);
        }
    }

    // original's order: the crucible's word, then the arcane table, the altar, and last the cheapest plain recipe
    private static AspectList fromRecipes(List<RecipeHolder<?>> recipes, Set<Item> visiting) {
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value() instanceof CrucibleRecipe boiled && boiled.catalyst().getItems().length > 0) {
                return lookup(boiled.catalyst().getItems()[0].getItem(), visiting)
                        .add(rooted(boiled.aspects(), boiled.result().getCount()));
            }
        }
        AspectList arcane = null;
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value() instanceof ArcaneRecipe recipe) {
                int makes = resultOf(recipe).getCount();
                arcane = fromIngredients(recipe, makes, false, visiting).add(rooted(recipe.cost(), makes));
            }
        }
        if (arcane != null) {
            return arcane;
        }
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value() instanceof InfusionRecipe infused) {
                int makes = infused.result().getCount();
                return fromIngredients(infused, makes, true, visiting).add(rooted(infused.essentia(), makes));
            }
        }
        AspectList cheapest = AspectList.EMPTY;
        for (RecipeHolder<?> holder : recipes) {
            if (holder.value().getType() == RecipeType.CRAFTING) {
                AspectList made = fromIngredients(holder.value(), resultOf(holder.value()).getCount(), false, visiting);
                if (made.total() > 0 && (cheapest.isEmpty() || made.total() < cheapest.total())) {
                    cheapest = made;
                }
            }
        }
        return cheapest;
    }

    private static AspectList rooted(AspectList paid, int makes) {
        AspectList out = AspectList.EMPTY;
        for (var aspect : paid.sortedByName()) {
            out = out.add(aspect, (int) (Math.sqrt(paid.get(aspect)) / makes));
        }
        return out;
    }

    private static AspectList fromIngredients(Recipe<?> recipe, int makes, boolean cheapestChoice, Set<Item> visiting) {
        AspectList total = AspectList.EMPTY;
        for (Ingredient ingredient : recipe.getIngredients()) {
            if (!ingredient.isEmpty()) {
                total = total.add(carried(ingredient, cheapestChoice, visiting));
            }
        }
        return total.scale(CRAFTING_LOSS / makes);
    }

    // a tag ingredient speaks through its first choice with aspects, or at the altar its cheapest
    private static AspectList carried(Ingredient ingredient, boolean cheapestChoice, Set<Item> visiting) {
        AspectList picked = AspectList.EMPTY;
        for (ItemStack choice : ingredient.getItems()) {
            AspectList carried = lookup(choice.getItem(), visiting);
            if (!carried.isEmpty() && (picked.isEmpty() || carried.total() < picked.total())) {
                picked = carried;
                if (!cheapestChoice) {
                    break;
                }
            }
        }
        return picked;
    }

    private static ItemStack resultOf(Recipe<?> recipe) {
        try {
            return recipe.getResultItem(registries);
        } catch (Exception failed) {
            // special recipes have no fixed result
            return ItemStack.EMPTY;
        }
    }

    private static Map<Item, List<RecipeHolder<?>>> indexByResult(RecipeManager recipes, HolderLookup.Provider lookup) {
        Map<Item, List<RecipeHolder<?>>> index = new HashMap<>();
        for (RecipeHolder<?> holder : recipes.getRecipes()) {
            // original ArcaneWandRecipe and ArcaneSceptreRecipe have no output, so nothing is traced through them
            if (holder.value() instanceof me.moonscenty.thaumicrekindled.crafting.UnitArcaneRecipe) {
                continue;
            }
            ItemStack result;
            try {
                result = holder.value().getResultItem(lookup);
            } catch (Exception failed) {
                continue;
            }
            if (!result.isEmpty()) {
                index.computeIfAbsent(result.getItem(), item -> new ArrayList<>()).add(holder);
            }
        }
        index.values().forEach(made -> made.sort(java.util.Comparator.comparing(holder -> holder.id().toString())));
        return index;
    }
}
