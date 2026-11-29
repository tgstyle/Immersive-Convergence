package com.immersiveconvergence.common.recipes;

import com.google.gson.JsonObject;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.crafting.IRecipeFactory;
import net.minecraftforge.common.crafting.JsonContext;
import net.minecraftforge.oredict.ShapelessOreRecipe;

import javax.annotation.Nonnull;

@SuppressWarnings("unused") public final class ManualRecipeFactory implements IRecipeFactory {
    @Override public IRecipe parse(JsonContext context, JsonObject json) {
        ShapelessOreRecipe base = ShapelessOreRecipe.factory(context, json);
        return new ConsumingRecipe(base);
    }

    private static final class ConsumingRecipe extends ShapelessOreRecipe {
        private ConsumingRecipe(ShapelessOreRecipe base) { super(base.getGroup().isEmpty() ? null : new ResourceLocation(base.getGroup()), base.getIngredients(), base.getRecipeOutput()); }

        @Override @Nonnull public NonNullList<ItemStack> getRemainingItems(@Nonnull InventoryCrafting inv) { return NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY); }
    }
}
