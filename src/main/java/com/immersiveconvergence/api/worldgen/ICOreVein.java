package com.immersiveconvergence.api.worldgen;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public record ICOreVein(String name, ResourceKey<PlacedFeature> feature) {}
