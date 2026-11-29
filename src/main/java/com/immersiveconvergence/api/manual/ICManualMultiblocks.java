package com.immersiveconvergence.api.manual;

import com.immersiveconvergence.core.manual.registry.ManualRegistry;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;

public final class ICManualMultiblocks {
    private ICManualMultiblocks() {
    }

    public static void register(ResourceLocation id, ICManualMultiblock multiblock) { ManualRegistry.get().registerMultiblock(id.toString(), multiblock); }

    @Nullable public static ICManualMultiblock get(String id) { return ManualRegistry.get().multiblock(id); }
}
