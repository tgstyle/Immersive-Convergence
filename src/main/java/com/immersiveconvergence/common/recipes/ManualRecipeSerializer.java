package com.immersiveconvergence.common.recipes;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

import javax.annotation.Nonnull;

public class ManualRecipeSerializer implements RecipeSerializer<ManualRecipe> {
    private static final MapCodec<ManualRecipe> CODEC = RecipeSerializer.SHAPELESS_RECIPE.codec().xmap(ManualRecipe::new, recipe -> recipe);
    private static final StreamCodec<RegistryFriendlyByteBuf, ManualRecipe> STREAM_CODEC = RecipeSerializer.SHAPELESS_RECIPE.streamCodec().map(ManualRecipe::new, recipe -> recipe);

    @Override @Nonnull public MapCodec<ManualRecipe> codec() { return CODEC; }

    @Override @Nonnull public StreamCodec<RegistryFriendlyByteBuf, ManualRecipe> streamCodec() { return STREAM_CODEC; }
}
