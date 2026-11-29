package com.immersiveconvergence.api.manual;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface ICManualMultiblock {
    String id();

    int sizeX();

    int sizeY();

    int sizeZ();

    ItemStack stackAt(int x, int y, int z);

    List<ICManualMaterial> materials();

    float scale();
}
