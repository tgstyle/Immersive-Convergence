package com.immersiveconvergence.client.integration.jei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import javax.annotation.Nonnull;
import java.text.DecimalFormat;

public final class ICTimeText {
    private static final int COLOR = 0x8B8B8B;

    private ICTimeText() { }

    public static String getTimeText(int ticks) { return GuiScreen.isShiftKeyDown() ? I18n.format("gui.immersiveconvergence.jei.ticks", ticks) : I18n.format("gui.immersiveconvergence.jei.seconds", ((float) ticks) / 20); }

    public static String getTimeText(float ticks, DecimalFormat format) { return GuiScreen.isShiftKeyDown() ? I18n.format("gui.immersiveconvergence.jei.ticks", Math.round(ticks)) : I18n.format("gui.immersiveconvergence.jei.seconds", format.format(ticks / 20)); }

    public static void drawTimeText(@Nonnull Minecraft minecraft, int ticks, int x, int y) { minecraft.fontRenderer.drawString(getTimeText(ticks), x, y, COLOR, true); }

    public static void drawTimeText(@Nonnull Minecraft minecraft, float ticks, DecimalFormat format, int x, int y) { minecraft.fontRenderer.drawString(getTimeText(ticks, format), x, y, COLOR, true); }
}
