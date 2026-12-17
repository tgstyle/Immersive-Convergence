package com.immersiveconvergence.core.integration.immersiveengineering;

import com.immersiveconvergence.api.crafting.ICFurnaceRecipe;

import blusunrize.immersiveengineering.api.crafting.AlloyRecipe;
import blusunrize.immersiveengineering.api.crafting.ArcFurnaceRecipe;
import blusunrize.immersiveengineering.api.crafting.IngredientWithSize;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;

public final class IEFurnaceBridge {
    private IEFurnaceBridge() {}

    public static List<ICFurnaceRecipe> recipes(Level level) {
        List<ICFurnaceRecipe> list = new ArrayList<>();
        for (AlloyRecipe recipe : AlloyRecipe.RECIPES.getRecipes(level)) { list.add(new ICFurnaceRecipe(input(recipe.input0), 1, input(recipe.input1), recipe.output.get(), ItemStack.EMPTY, null)); }
        for (ArcFurnaceRecipe recipe : ArcFurnaceRecipe.RECIPES.getRecipes(level)) {
            if (recipe.input == null) { continue; }
            IngredientWithSize first = recipe.additives.length > 0 && recipe.additives[0] != null ? recipe.additives[0] : null;
            ItemStack output = recipe.getBaseOutputs().isEmpty() ? ItemStack.EMPTY : recipe.getBaseOutputs().get(0);
            list.add(new ICFurnaceRecipe(input(recipe.input), recipe.additives.length, first == null ? null : input(first), output, recipe.slag.get(), recipe.specialRecipeType));
        }
        return list;
    }

    private static ICFurnaceRecipe.Input input(IngredientWithSize ingredient) { return new ICFurnaceRecipe.Input(ingredient.getBaseIngredient(), ingredient.getRandomizedExampleStack(0), ingredient.getCount()); }
}
