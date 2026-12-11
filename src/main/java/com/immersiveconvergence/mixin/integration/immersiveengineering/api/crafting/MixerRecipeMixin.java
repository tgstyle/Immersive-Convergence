package com.immersiveconvergence.mixin.integration.immersiveengineering.api.crafting;

import com.immersiveconvergence.api.util.ICUtils;

import blusunrize.immersiveengineering.api.crafting.IngredientWithSize;
import blusunrize.immersiveengineering.api.crafting.MixerRecipe;
import blusunrize.immersiveengineering.api.crafting.cache.CachedRecipeList;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;

@Mixin(MixerRecipe.class) public abstract class MixerRecipeMixin {
    @Unique private static final Set<List<Object>> IC$MISSES = new HashSet<>();
    @Unique private static long ic$missesAt = -1;
    @Unique private static int ic$missesReload = -1;

    @Inject(method = "findRecipe(Lnet/minecraft/world/level/Level;Lnet/minecraftforge/fluids/FluidStack;Lnet/minecraft/core/NonNullList;)Lblusunrize/immersiveengineering/api/crafting/MixerRecipe;", at = @At("HEAD"), cancellable = true, remap = false) private static void ic$prioritizeHigherIngredients(Level level, FluidStack fluid, NonNullList<ItemStack> components, CallbackInfoReturnable<MixerRecipe> cir) { cir.setReturnValue(fluid.isEmpty() ? null : level.isClientSide() ? ic$bestMatch(level, fluid, components) : ic$memoMatch(level, fluid, components)); }

    @Unique @Nullable private static MixerRecipe ic$memoMatch(Level level, FluidStack fluid, NonNullList<ItemStack> components) {
        long now = level.getGameTime();
        int reload = CachedRecipeList.getReloadCount();
        if (!IC$MISSES.isEmpty() && (now < ic$missesAt || now >= ic$missesAt + ICUtils.RECIPE_MEMO_TICKS || reload != ic$missesReload)) { IC$MISSES.clear(); }
        List<Object> key = ic$inputKey(fluid, components);
        if (IC$MISSES.contains(key)) { return null; }
        MixerRecipe found = ic$bestMatch(level, fluid, components);
        if (found != null) { return found; }
        if (IC$MISSES.isEmpty()) {
            ic$missesAt = now;
            ic$missesReload = reload;
        }
        IC$MISSES.add(key);
        return null;
    }

    @Unique @Nullable private static MixerRecipe ic$bestMatch(Level level, FluidStack fluid, NonNullList<ItemStack> components) {
        List<MixerRecipe> allMatching = MixerRecipe.RECIPES.getRecipes(level).stream().filter(r -> r.matches(fluid, components)).toList();
        return allMatching.stream().max(Comparator.comparingInt((MixerRecipe r) -> ic$ingredientSum(r.itemInputs)).thenComparingInt(r -> ic$ingredientCount(r.itemInputs))).orElse(null);
    }

    @Unique private static List<Object> ic$inputKey(FluidStack fluid, NonNullList<ItemStack> components) {
        List<Object> key = new ArrayList<>(3 + 3 * components.size());
        key.add(fluid.getFluid());
        key.add(fluid.getAmount());
        key.add(ic$copy(fluid.getTag()));
        for (ItemStack stack : components) {
            key.add(stack.getItem());
            key.add(stack.getCount());
            key.add(ic$copy(stack.getTag()));
        }
        return key;
    }

    @Unique @Nullable private static CompoundTag ic$copy(@Nullable CompoundTag tag) { return tag == null ? null : tag.copy(); }

    @Unique private static int ic$ingredientSum(IngredientWithSize[] inputs) {
        int sum = 0;
        for (IngredientWithSize input : inputs) {
            if (input != null) { sum += input.getCount(); }
        }
        return sum;
    }

    @Unique private static int ic$ingredientCount(IngredientWithSize[] inputs) {
        int count = 0;
        for (IngredientWithSize input : inputs) {
            if (input != null) { count++; }
        }
        return count;
    }
}
