package com.immersiveconvergence.client.util;

import net.minecraft.client.gui.screens.Screen;

public final class ICClientInput {
    private ICClientInput() {}

    public static boolean isShiftDown() { return Screen.hasShiftDown(); }
}
