package com.immersiveconvergence.api.worldgen;

import net.minecraft.block.state.IBlockState;

public final class ICOreVein {
    public final String name;
    public final IBlockState state;
    public final int size;
    public final int minY;
    public final int maxY;
    public final int veinsPerChunk;
    public final int chance;

    public ICOreVein(String name, IBlockState state, int size, int minY, int maxY, int veinsPerChunk, int chance) {
        this.name = name;
        this.state = state;
        this.size = size;
        this.minY = minY;
        this.maxY = maxY;
        this.veinsPerChunk = veinsPerChunk;
        this.chance = chance;
    }
}
