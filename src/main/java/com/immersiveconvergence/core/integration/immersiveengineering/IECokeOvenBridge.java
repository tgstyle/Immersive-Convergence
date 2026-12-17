package com.immersiveconvergence.core.integration.immersiveengineering;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.crafting.ICCokeOvenRecipe;
import com.immersiveconvergence.api.crafting.ICIngredientWithSize;
import com.immersiveconvergence.api.crafting.ICRecipeType;

import blusunrize.immersiveengineering.api.crafting.CokeOvenRecipe;
import blusunrize.immersiveengineering.api.crafting.IERecipeTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.registries.ForgeRegistries;
import javax.annotation.Nullable;
import java.util.List;

public final class IECokeOvenBridge {
    private IECokeOvenBridge() {}

    public static List<ICCokeOvenRecipe> recipes(Level level) { return CokeOvenRecipe.RECIPES.getRecipes(level).stream().map(IECokeOvenBridge::copyOf).toList(); }

    @Nullable public static ICCokeOvenRecipe getById(Level level, ResourceLocation id) {
        CokeOvenRecipe recipe = CokeOvenRecipe.RECIPES.getById(level, id);
        return recipe != null ? copyOf(recipe) : null;
    }

    public static ICRecipeType<?> recipeType() { return new ICRecipeType<>(IERecipeTypes.COKE_OVEN.type(), IERecipeTypes.COKE_OVEN.recipeClass()); }

    public static ItemStack cokeBlock() {
        Block block = ForgeRegistries.BLOCKS.getValue(ICMods.ie("coke"));
        return block == null || block == Blocks.AIR ? ItemStack.EMPTY : new ItemStack(block);
    }

    private static ICCokeOvenRecipe copyOf(CokeOvenRecipe recipe) { return new ICCokeOvenRecipe(recipe.getId(), new ICIngredientWithSize(recipe.input.getBaseIngredient(), recipe.input.getCount()), recipe.output, recipe.time, recipe.creosoteOutput); }
}
