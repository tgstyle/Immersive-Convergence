package com.immersiveconvergence.api.crafting;

import net.minecraft.item.ItemStack;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;

public final class ICFurnaceRecipe {
    public final Input input;
    public final int additiveCount;
    @Nullable public final Input additive;
    public final ItemStack output;
    public final ItemStack slag;
    @Nullable public final String specialType;

    public ICFurnaceRecipe(@Nonnull Input input, int additiveCount, @Nullable Input additive, @Nonnull ItemStack output, @Nonnull ItemStack slag, @Nullable String specialType) {
        this.input = input;
        this.additiveCount = additiveCount;
        this.additive = additive;
        this.output = output;
        this.slag = slag;
        this.specialType = specialType;
    }

    public static final class Input {
        public final Predicate<ItemStack> matcher;
        public final List<ItemStack> stacks;
        public final ItemStack example;
        public final int size;

        public Input(@Nonnull Predicate<ItemStack> matcher, @Nonnull List<ItemStack> stacks, @Nonnull ItemStack example, int size) {
            this.matcher = matcher;
            this.stacks = stacks;
            this.example = example;
            this.size = size;
        }
    }
}
