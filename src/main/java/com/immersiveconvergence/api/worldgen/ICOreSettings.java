package com.immersiveconvergence.api.worldgen;

public interface ICOreSettings {
    int[] dimensions();

    boolean retrogen();

    String retrogenKey();

    int retrogenPerTick();
}
