package com.immersiveconvergence.core.integration.immersiveengineering;

import blusunrize.immersiveengineering.api.crafting.cache.CachedRecipeList;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;

public final class IERecipeMissMemo {
    private static final int MAX_MISSES = 12;
    private final List<Miss> misses = new ArrayList<>();
    private List<ItemStack> context = List.of();
    private int reloadCount = CachedRecipeList.INVALID_RELOAD_COUNT;

    @Nullable public <R> R find(List<ItemStack> currentContext, List<ItemStack> items, List<FluidStack> fluids, Supplier<R> lookup) {
        if (reloadCount != CachedRecipeList.getReloadCount() || !same(context, currentContext, ItemStack::matches)) { reset(currentContext); }
        for (Miss miss : misses) { if (same(miss.items(), items, ItemStack::matches) && same(miss.fluids(), fluids, FluidStack::matches)) { return null; } }
        R found = lookup.get();
        if (found == null) {
            if (misses.size() == MAX_MISSES) { misses.clear(); }
            misses.add(new Miss(items.stream().map(ItemStack::copy).toList(), fluids.stream().map(FluidStack::copy).toList()));
        }
        return found;
    }

    private void reset(List<ItemStack> currentContext) {
        misses.clear();
        context = currentContext.stream().map(ItemStack::copy).toList();
        reloadCount = CachedRecipeList.getReloadCount();
    }

    private static <T> boolean same(List<T> stored, List<T> current, BiPredicate<T, T> match) {
        if (stored.size() != current.size()) { return false; }
        for (int i = 0; i < stored.size(); i++) { if (!match.test(stored.get(i), current.get(i))) { return false; } }
        return true;
    }

    private record Miss(List<ItemStack> items, List<FluidStack> fluids) {}
}
