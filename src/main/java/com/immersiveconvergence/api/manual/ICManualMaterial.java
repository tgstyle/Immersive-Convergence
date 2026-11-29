package com.immersiveconvergence.api.manual;

import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ICManualMaterial {
    private final ItemStack stack;
    private final List<ItemStack> alternatives;
    private final int count;

    public ICManualMaterial(ItemStack stack, @Nullable List<ItemStack> alternatives, int count) {
        this.stack = stack;
        this.alternatives = alternatives == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(alternatives));
        this.count = count;
    }

    public ItemStack stack() { return stack; }

    public List<ItemStack> alternatives() { return alternatives; }

    public int count() { return count; }
}
