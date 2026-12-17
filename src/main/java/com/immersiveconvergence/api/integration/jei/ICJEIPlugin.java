package com.immersiveconvergence.api.integration.jei;

import com.immersiveconvergence.core.util.ICLib;

import javax.annotation.Nonnull;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import net.minecraft.resources.ResourceLocation;

@SuppressWarnings("unused") @JeiPlugin public class ICJEIPlugin implements IModPlugin {
    private static final ResourceLocation ID = ICLib.rl("main");

    @Override @Nonnull public ResourceLocation getPluginUid() { return ID; }
}
