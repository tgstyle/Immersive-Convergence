package com.immersiveconvergence.api.bridge;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public interface IICClientBridge {
    @Nullable Level clientLevel();

    @Nonnull RenderType translucentFullbright();
}
