package com.immersiveconvergence.api.block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import javax.annotation.Nonnull;

public interface IOSDSyncSource {
    CompoundTag osdSyncTag(@Nonnull HolderLookup.Provider registries);

    void receiveOSDSync(@Nonnull CompoundTag tag, @Nonnull HolderLookup.Provider registries);
}
