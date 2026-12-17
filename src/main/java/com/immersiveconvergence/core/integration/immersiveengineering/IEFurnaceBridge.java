package com.immersiveconvergence.core.integration.immersiveengineering;

import com.immersiveconvergence.api.crafting.ICFurnaceRecipe;

import blusunrize.immersiveengineering.api.crafting.AlloyRecipe;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientWithSize;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;

public final class IEFurnaceBridge {
    private IEFurnaceBridge() {}

    public static List<ICFurnaceRecipe> recipes(Level level) {
        List<ICFurnaceRecipe> list = new ArrayList<>();
        for (RecipeHolder<AlloyRecipe> holder : AlloyRecipe.RECIPES.getRecipes(level)) {
            AlloyRecipe recipe = holder.value();
            list.add(new ICFurnaceRecipe(input(recipe.input0), 1, input(recipe.input1), recipe.output.get(), ItemStack.EMPTY, null));
        }
        for (RecipeHolder<ArcFurnaceRecipe> holder : ArcFurnaceRecipe.RECIPES.getRecipes(level)) {
            ArcFurnaceRecipe recipe = holder.value();
            IngredientWithSize first = recipe.additives.isEmpty() ? null : recipe.additives.getFirst();
            ItemStack output = recipe.getBaseOutputs().isEmpty() ? ItemStack.EMPTY : recipe.getBaseOutputs().getFirst();
            String type = recipe.specialRecipeType;
            list.add(new ICFurnaceRecipe(input(recipe.input), recipe.additives.size(), first == null ? null : input(first), output, recipe.slag.get(), type.isEmpty() ? null : type));
        }
        return list;
    }

    private static ICFurnaceRecipe.Input input(IngredientWithSize ingredient) { return new ICFurnaceRecipe.Input(ingredient.getBaseIngredient(), ingredient.getRandomizedExampleStack(0), ingredient.getCount()); }
}
