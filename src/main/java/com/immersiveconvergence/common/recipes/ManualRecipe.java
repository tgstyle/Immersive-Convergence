package com.immersiveconvergence.common.recipes;

import com.immersiveconvergence.core.registration.ICRecipeSerializers;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import javax.annotation.Nonnull;

public class ManualRecipe extends ShapelessRecipe {
    public ManualRecipe(ShapelessRecipe base) { super(base.getGroup(), base.category(), base.getResultItem(RegistryAccess.EMPTY), base.getIngredients()); }

    @Override @Nonnull public NonNullList<ItemStack> getRemainingItems(@Nonnull CraftingInput input) { return NonNullList.withSize(input.size(), ItemStack.EMPTY); }

    @Override @Nonnull public RecipeSerializer<?> getSerializer() { return ICRecipeSerializers.MANUAL_BOOK.get(); }
}
