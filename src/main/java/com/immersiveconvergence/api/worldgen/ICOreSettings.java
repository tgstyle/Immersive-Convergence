package com.immersiveconvergence.api.worldgen;

import net.minecraft.resources.ResourceLocation;
import java.util.List;

public interface ICOreSettings {
    List<ResourceLocation> dimensions();

    boolean retrogen();

    String retrogenKey();

    int retrogenPerTick();
}
