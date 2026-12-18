package com.immersiveconvergence.api.integration.jei;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.text.DecimalFormat;

public final class JeiTimeText {
    private static final int COLOR = 0x8B8B8B;

    private JeiTimeText() { }

    public static Component text(int ticks) { return Screen.hasShiftDown() ? Component.translatable("gui.immersiveconvergence.jei.ticks", ticks) : Component.translatable("gui.immersiveconvergence.jei.seconds", ticks / 20f); }

    public static Component text(float ticks, DecimalFormat format) { return Screen.hasShiftDown() ? Component.translatable("gui.immersiveconvergence.jei.ticks", Math.round(ticks)) : Component.translatable("gui.immersiveconvergence.jei.seconds", format.format(ticks / 20)); }

    public static void draw(GuiGraphics graphics, Font font, int ticks, int x, int y) { graphics.drawString(font, text(ticks), x, y, COLOR, true); }

    public static void draw(GuiGraphics graphics, Font font, float ticks, DecimalFormat format, int x, int y) { graphics.drawString(font, text(ticks, format), x, y, COLOR, true); }
}
