package com.immersiveconvergence.core.integration.immersiveengineering;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.crafting.ICCokeOvenRecipe;
import com.immersiveconvergence.api.crafting.ICIngredientWithSize;
import com.immersiveconvergence.api.crafting.ICRecipeType;
import com.immersiveconvergence.api.crafting.ICTagOutput;

import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import blusunrize.immersiveengineering.api.crafting.IERecipeTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import javax.annotation.Nullable;
import java.util.List;

public final class IECokeOvenBridge {
    private IECokeOvenBridge() {}

    public static List<ICCokeOvenRecipe> recipes(Level level) { return CokeOvenRecipe.RECIPES.getRecipes(level).stream().map(holder -> copyOf(holder.id(), holder.value())).toList(); }

    @Nullable public static ICCokeOvenRecipe getById(Level level, ResourceLocation id) {
        CokeOvenRecipe recipe = CokeOvenRecipe.RECIPES.getById(level, id);
        return recipe != null ? copyOf(id, recipe) : null;
    }

    public static ICRecipeType<?> recipeType() { return new ICRecipeType<>(IERecipeTypes.COKE_OVEN.type(), IERecipeTypes.COKE_OVEN.recipeClass()); }

    public static ItemStack cokeBlock() {
        Block block = BuiltInRegistries.BLOCK.get(ICMods.ie("coke"));
        return block == Blocks.AIR ? ItemStack.EMPTY : new ItemStack(block);
    }

    private static ICCokeOvenRecipe copyOf(ResourceLocation id, CokeOvenRecipe recipe) { return new ICCokeOvenRecipe(id, new ICIngredientWithSize(recipe.input.getBaseIngredient(), recipe.input.getCount()), new ICTagOutput(recipe.output.get()), recipe.time, recipe.creosoteOutput); }
}
