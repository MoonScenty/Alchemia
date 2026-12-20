package me.moonscenty.thaumicrekindled.crafting;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.thaumicrekindled.aspect.AspectList;
import me.moonscenty.thaumicrekindled.item.FortressArmorItem;
import me.moonscenty.thaumicrekindled.item.HelmFitting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

// The ring matches as a bag, never by position. With enchants or fits set, the result is the central item itself
// with one more level of that enchantment or a helm fitting; augments adds one runic hardening, costs scaling with
// what it holds. With advances, the central golem placer comes back advanced.
public record InfusionRecipe(Ingredient central, List<Ingredient> ring, ItemStack result, AspectList essentia,
                             int instability, Optional<ResourceLocation> research,
                             Optional<ResourceKey<Enchantment>> enchants,
                             Optional<HelmFitting> fits, boolean augments, boolean advances)
        implements Recipe<InfusionInput> {

    public InfusionRecipe(Ingredient central, List<Ingredient> ring, ItemStack result, AspectList essentia,
            int instability, Optional<ResourceLocation> research, Optional<ResourceKey<Enchantment>> enchants,
            Optional<HelmFitting> fits, boolean augments) {
        this(central, ring, result, essentia, instability, research, enchants, fits, augments, false);
    }

    public InfusionRecipe(Ingredient central, List<Ingredient> ring, ItemStack result, AspectList essentia,
            int instability, Optional<ResourceLocation> research, Optional<ResourceKey<Enchantment>> enchants,
            Optional<HelmFitting> fits) {
        this(central, ring, result, essentia, instability, research, enchants, fits, false);
    }

    public InfusionRecipe(Ingredient central, List<Ingredient> ring, ItemStack result, AspectList essentia,
            int instability, Optional<ResourceLocation> research) {
        this(central, ring, result, essentia, instability, research, Optional.empty(), Optional.empty(), false);
    }

    public InfusionRecipe(Ingredient central, List<Ingredient> ring, ItemStack result, AspectList essentia,
            int instability, Optional<ResourceLocation> research, Optional<ResourceKey<Enchantment>> enchants) {
        this(central, ring, result, essentia, instability, research, enchants, Optional.empty(), false);
    }

    private static int held(ItemStack central) {
        return me.moonscenty.thaumicrekindled.item.bauble.RunicGear.charge(central);
    }

    // augmentation's essentia doubles with every shield point already held
    public AspectList essentiaFor(ItemStack central) {
        if (enchants.isPresent()) {
            // original: the level already held, plus a tenth for each level of every other enchantment
            float more = 0.0F;
            for (var held : central.getEnchantments().entrySet()) {
                more += held.getKey().is(enchants.get()) ? held.getIntValue() : held.getIntValue() * 0.1F;
            }
            AspectList scaled = AspectList.EMPTY;
            for (var aspect : essentia.sortedByName()) {
                int amount = essentia.get(aspect) + (int) (essentia.get(aspect) * more);
                if (amount > 0) {
                    scaled = scaled.add(aspect, amount);
                }
            }
            return scaled;
        }
        if (!augments) {
            return essentia;
        }
        int vis = (int) (32 * Math.pow(2, held(central)));
        return AspectList.of(me.moonscenty.thaumicrekindled.registry.ModAspects.ARMOR, vis / 2)
                .add(me.moonscenty.thaumicrekindled.registry.ModAspects.MAGIC, vis / 2)
                .add(me.moonscenty.thaumicrekindled.registry.ModAspects.ENERGY, vis);
    }

    // augmentation's grows by one with every second point; enchanting's by half of every level already held
    public int instabilityFor(ItemStack central) {
        if (enchants.isPresent()) {
            int levels = 0;
            for (var held : central.getEnchantments().entrySet()) {
                levels += held.getIntValue();
            }
            return levels / 2 + instability;
        }
        return augments ? 5 + held(central) / 2 : instability;
    }

    // original: a third of the first level's least cost, again for each level already held
    public int experienceFor(ItemStack central, HolderLookup.Provider registries) {
        return enchantment(registries)
                .map(found -> Math.max(1, found.value().getMinCost(1) / 3)
                        * (1 + central.getEnchantments().getLevel(found)))
                .orElse(0);
    }

    private Optional<Holder.Reference<Enchantment>> enchantment(HolderLookup.Provider registries) {
        return enchants.flatMap(key -> registries.lookupOrThrow(Registries.ENCHANTMENT).get(key));
    }

    // original: only a single damageable item, short of the top level, holding nothing it clashes with
    private boolean takes(ItemStack held, Holder<Enchantment> enchantment) {
        if (held.getMaxStackSize() != 1 || !held.isDamageableItem() || !enchantment.value().canEnchant(held)) {
            return false;
        }
        for (var on : held.getEnchantments().entrySet()) {
            if (on.getKey().equals(enchantment)) {
                if (on.getIntValue() >= enchantment.value().getMaxLevel()) {
                    return false;
                }
            } else if (!Enchantment.areCompatible(enchantment, on.getKey())) {
                return false;
            }
        }
        return true;
    }

    // original getComponents: the ring in the recipe's order; an augment asks a diamond, then its salis
    public List<Ingredient> components(ItemStack central) {
        if (!augments) {
            return ring;
        }
        List<Ingredient> wanted = new ArrayList<>();
        wanted.add(Ingredient.of(net.minecraft.world.item.Items.DIAMOND));
        for (int salt = 0; salt < 1 + held(central); salt++) {
            wanted.add(Ingredient.of(me.moonscenty.thaumicrekindled.registry.ModItems.SALIS_MUNDUS.get()));
        }
        return List.copyOf(wanted);
    }

    @Override
    public boolean matches(InfusionInput input, Level level) {
        if (augments) {
            if (!me.moonscenty.thaumicrekindled.item.bauble.RunicGear.augmentable(input.central())) {
                return false;
            }
            int salis = 1 + held(input.central());
            long diamonds = input.ring().stream().filter(stack -> stack.is(net.minecraft.world.item.Items.DIAMOND))
                    .count();
            long salt = input.ring().stream()
                    .filter(stack -> stack.is(me.moonscenty.thaumicrekindled.registry.ModItems.SALIS_MUNDUS.get())).count();
            return diamonds == 1 && salt == salis && input.ring().size() == 1 + salis;
        }
        if (!central.test(input.central()) || input.ring().size() != ring.size()) {
            return false;
        }
        if (enchants.isPresent() && !enchantment(level.registryAccess())
                .filter(found -> takes(input.central(), found)).isPresent()) {
            return false;
        }
        // one fitting per helm
        if (fits.isPresent() && FortressArmorItem.fitting(input.central()).isPresent()) {
            return false;
        }
        // each ring item must match exactly one ingredient, with none left over
        List<Ingredient> wanted = new ArrayList<>(ring);
        for (ItemStack standing : input.ring()) {
            int found = -1;
            for (int which = 0; which < wanted.size(); which++) {
                if (wanted.get(which).test(standing)) {
                    found = which;
                    break;
                }
            }
            if (found < 0) {
                return false;
            }
            wanted.remove(found);
        }
        return wanted.isEmpty();
    }

    @Override
    public ItemStack assemble(InfusionInput input, HolderLookup.Provider registries) {
        if (advances) {
            ItemStack golem = input.central().copyWithCount(1);
            golem.set(me.moonscenty.thaumicrekindled.registry.ModDataComponents.GOLEM_BUILD.get(),
                    me.moonscenty.thaumicrekindled.item.golem.GolemPlacerItem.build(golem).asAdvanced());
            return golem;
        }
        if (augments) {
            ItemStack hardened = input.central().copy();
            hardened.set(me.moonscenty.thaumicrekindled.registry.ModDataComponents.RUNIC_HARDENING.get(),
                    me.moonscenty.thaumicrekindled.item.bauble.RunicGear.hardening(hardened) + 1);
            return hardened;
        }
        if (fits.isPresent()) {
            return FortressArmorItem.wearing(input.central(), fits.get());
        }
        return enchantment(registries).map(found -> {
            ItemStack raised = input.central().copy();
            raised.enchant(found, raised.getEnchantments().getLevel(found) + 1);
            return raised;
        }).orElseGet(result::copy);
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> all = NonNullList.create();
        all.add(central);
        all.addAll(ring);
        return all;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.INFUSION.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.INFUSION_SERIALIZER.get();
    }

    public static class Serializer implements RecipeSerializer<InfusionRecipe> {
        private static final MapCodec<InfusionRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                        Ingredient.CODEC_NONEMPTY.fieldOf("central").forGetter(InfusionRecipe::central),
                        Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ring").forGetter(InfusionRecipe::ring),
                        // enchanting recipes make nothing new, so no result is written
                        ItemStack.OPTIONAL_CODEC.optionalFieldOf("result", ItemStack.EMPTY)
                                .forGetter(InfusionRecipe::result),
                        AspectList.CODEC.fieldOf("essentia").forGetter(InfusionRecipe::essentia),
                        com.mojang.serialization.Codec.INT.optionalFieldOf("instability", 0)
                                .forGetter(InfusionRecipe::instability),
                        Codecs.RESEARCH.forGetter(InfusionRecipe::research),
                        ResourceKey.codec(Registries.ENCHANTMENT).optionalFieldOf("enchants")
                                .forGetter(InfusionRecipe::enchants),
                        HelmFitting.CODEC.optionalFieldOf("fits").forGetter(InfusionRecipe::fits),
                        com.mojang.serialization.Codec.BOOL.optionalFieldOf("augments", false)
                                .forGetter(InfusionRecipe::augments),
                        com.mojang.serialization.Codec.BOOL.optionalFieldOf("advances", false)
                                .forGetter(InfusionRecipe::advances))
                .apply(instance, InfusionRecipe::new));

        // written by hand: StreamCodec.composite stops at six fields and this has ten
        private static final StreamCodec<RegistryFriendlyByteBuf, InfusionRecipe> STREAM_CODEC =
                new StreamCodec<>() {
                    @Override
                    public InfusionRecipe decode(RegistryFriendlyByteBuf buffer) {
                        Ingredient central = Ingredient.CONTENTS_STREAM_CODEC.decode(buffer);
                        List<Ingredient> ring =
                                Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buffer);
                        ItemStack result = ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer);
                        AspectList essentia = AspectList.STREAM_CODEC.decode(buffer);
                        int instability = ByteBufCodecs.VAR_INT.decode(buffer);
                        Optional<ResourceLocation> research =
                                ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC).decode(buffer);
                        Optional<ResourceKey<Enchantment>> enchants =
                                ByteBufCodecs.optional(ResourceKey.streamCodec(Registries.ENCHANTMENT)).decode(buffer);
                        Optional<HelmFitting> fits =
                                ByteBufCodecs.optional(HelmFitting.STREAM_CODEC).decode(buffer);
                        boolean augments = ByteBufCodecs.BOOL.decode(buffer);
                        boolean advances = ByteBufCodecs.BOOL.decode(buffer);
                        return new InfusionRecipe(central, ring, result, essentia, instability, research,
                                enchants, fits, augments, advances);
                    }

                    @Override
                    public void encode(RegistryFriendlyByteBuf buffer, InfusionRecipe recipe) {
                        Ingredient.CONTENTS_STREAM_CODEC.encode(buffer, recipe.central());
                        Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buffer, recipe.ring());
                        ItemStack.OPTIONAL_STREAM_CODEC.encode(buffer, recipe.result());
                        AspectList.STREAM_CODEC.encode(buffer, recipe.essentia());
                        ByteBufCodecs.VAR_INT.encode(buffer, recipe.instability());
                        ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC).encode(buffer, recipe.research());
                        ByteBufCodecs.optional(ResourceKey.streamCodec(Registries.ENCHANTMENT))
                                .encode(buffer, recipe.enchants());
                        ByteBufCodecs.optional(HelmFitting.STREAM_CODEC).encode(buffer, recipe.fits());
                        ByteBufCodecs.BOOL.encode(buffer, recipe.augments());
                        ByteBufCodecs.BOOL.encode(buffer, recipe.advances());
                    }
                };

        @Override
        public MapCodec<InfusionRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, InfusionRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
