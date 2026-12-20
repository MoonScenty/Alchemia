package me.moonscenty.thaumicrekindled.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import me.moonscenty.thaumicrekindled.item.ForeignMetal;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;

// original Config.initModCompatibility: what makes an ingot is whichever ingot the other mod brought
public final class ForeignIngotRecipes {
    private static final Codec<ForeignMetal> METAL = ForeignMetal.CODEC;
    private static final StreamCodec<io.netty.buffer.ByteBuf, ForeignMetal> METAL_STREAM =
            ByteBufCodecs.idMapper(index -> ForeignMetal.values()[index], ForeignMetal::ordinal);

    private ForeignIngotRecipes() {
    }

    private static ItemStack ingots(ForeignMetal metal, int count) {
        return metal.ingot().map(item -> new ItemStack(item, count)).orElse(ItemStack.EMPTY);
    }

    public static final class Shaped extends ShapedRecipe {
        private final ForeignMetal metal;

        public Shaped(ShapedRecipePattern pattern, ForeignMetal metal) {
            super("", CraftingBookCategory.MISC, pattern, ItemStack.EMPTY);
            this.metal = metal;
        }

        @Override
        public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
            return ingots(metal, 1);
        }

        @Override
        public ItemStack getResultItem(HolderLookup.Provider registries) {
            return ingots(metal, 1);
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return ModRecipes.FOREIGN_INGOT.get();
        }

        public static final class Serializer implements RecipeSerializer<Shaped> {
            private static final MapCodec<Shaped> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
                    METAL.fieldOf("metal").forGetter(recipe -> recipe.metal)).apply(instance, Shaped::new));
            private static final StreamCodec<RegistryFriendlyByteBuf, Shaped> STREAM_CODEC = StreamCodec.composite(
                    ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
                    METAL_STREAM.cast(), recipe -> recipe.metal, Shaped::new);

            @Override
            public MapCodec<Shaped> codec() {
                return CODEC;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, Shaped> streamCodec() {
                return STREAM_CODEC;
            }
        }
    }

    // original: a native cluster smelts into two
    public static final class Smelting extends SmeltingRecipe {
        private final ForeignMetal metal;

        public Smelting(Ingredient ingredient, ForeignMetal metal) {
            super("", CookingBookCategory.MISC, ingredient, ItemStack.EMPTY, 1.0F, 200);
            this.metal = metal;
        }

        @Override
        public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
            return ingots(metal, 2);
        }

        @Override
        public ItemStack getResultItem(HolderLookup.Provider registries) {
            return ingots(metal, 2);
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return ModRecipes.FOREIGN_SMELTING.get();
        }

        public static final class Serializer implements RecipeSerializer<Smelting> {
            private static final MapCodec<Smelting> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(recipe -> recipe.getIngredients().getFirst()),
                    METAL.fieldOf("metal").forGetter(recipe -> recipe.metal)).apply(instance, Smelting::new));
            private static final StreamCodec<RegistryFriendlyByteBuf, Smelting> STREAM_CODEC = StreamCodec.composite(
                    Ingredient.CONTENTS_STREAM_CODEC, recipe -> recipe.getIngredients().getFirst(),
                    METAL_STREAM.cast(), recipe -> recipe.metal, Smelting::new);

            @Override
            public MapCodec<Smelting> codec() {
                return CODEC;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, Smelting> streamCodec() {
                return STREAM_CODEC;
            }
        }
    }
}
