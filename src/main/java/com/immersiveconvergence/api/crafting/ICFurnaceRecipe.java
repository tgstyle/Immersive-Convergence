package com.immersiveconvergence.api.crafting;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public record ICFurnaceRecipe(@Nonnull Input input, int additiveCount, @Nullable Input additive, @Nonnull ItemStack output, @Nonnull ItemStack slag, @Nullable String specialType) {
    public record Input(@Nonnull Ingredient matcher, @Nonnull ItemStack example, int size) {}
}
