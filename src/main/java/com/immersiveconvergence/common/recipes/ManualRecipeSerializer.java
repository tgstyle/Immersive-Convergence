package com.immersiveconvergence.common.recipes;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;

import javax.annotation.Nonnull;
import java.util.Objects;

public class ManualRecipeSerializer implements RecipeSerializer<ManualRecipe> {
    @Override @Nonnull public ManualRecipe fromJson(@Nonnull ResourceLocation id, @Nonnull JsonObject json) { return new ManualRecipe(RecipeSerializer.SHAPELESS_RECIPE.fromJson(id, json)); }

    @Override public ManualRecipe fromNetwork(@Nonnull ResourceLocation id, @Nonnull FriendlyByteBuf buf) { return new ManualRecipe(Objects.requireNonNull(RecipeSerializer.SHAPELESS_RECIPE.fromNetwork(id, buf))); }

    @Override public void toNetwork(@Nonnull FriendlyByteBuf buf, @Nonnull ManualRecipe recipe) { RecipeSerializer.SHAPELESS_RECIPE.toNetwork(buf, recipe); }
}
