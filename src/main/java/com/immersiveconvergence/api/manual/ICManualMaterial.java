package com.immersiveconvergence.api.manual;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public record ICManualMaterial(ItemStack stack, List<ItemStack> alternatives, int count) {
    public ICManualMaterial {
        alternatives = alternatives == null ? List.of() : List.copyOf(alternatives);
    }
}
