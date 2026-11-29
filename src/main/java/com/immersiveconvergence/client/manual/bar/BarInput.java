package com.immersiveconvergence.client.manual.bar;

import net.minecraft.client.Minecraft;

final class BarInput {
    private BarInput() {}

    static boolean leftDown() { return Minecraft.getInstance().mouseHandler.isLeftPressed(); }

    static boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) { return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h; }
}
