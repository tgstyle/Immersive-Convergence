package com.immersiveconvergence.api.block;

import net.minecraft.nbt.CompoundTag;

public interface IOSDSyncSource {
    CompoundTag osdSyncTag();

    void receiveOSDSync(CompoundTag tag);
}
