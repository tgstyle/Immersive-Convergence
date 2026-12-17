package com.immersiveconvergence.api.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;

public final class GuiFill {
    private GuiFill() {}

    public static void fillUp(GuiGraphics graphics, AbstractContainerScreen<?> gui, ResourceLocation texture, int x, int y, int u, int v, int w, int h, float fraction) {
        int height = Math.round(h * fraction);
        if (height > 0) { graphics.blit(texture, gui.getGuiLeft() + x, gui.getGuiTop() + y + h - height, u, v + h - height, w, height); }
    }

    public static void fillRight(GuiGraphics graphics, AbstractContainerScreen<?> gui, ResourceLocation texture, int x, int y, int u, int v, int w, int h, float fraction) {
        int width = Math.round(w * fraction);
        if (width > 0) { graphics.blit(texture, gui.getGuiLeft() + x, gui.getGuiTop() + y, u, v, width, h); }
    }
}
