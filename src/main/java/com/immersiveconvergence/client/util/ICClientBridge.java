package com.immersiveconvergence.client.util;

import com.immersiveconvergence.api.bridge.IICClientBridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.Level;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public final class ICClientBridge implements IICClientBridge {
    @Override @Nullable public Level clientLevel() { return Minecraft.getInstance().level; }

    @Override @Nonnull public RenderType translucentFullbright() { return IERenderBridge.translucentFullbright(); }
}
