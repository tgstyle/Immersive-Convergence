package com.immersiveconvergence.api.manual.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface ICCanvas {
    void drawTexture(ResourceLocation texture, int x, int y, int u, int v, int w, int h, int sheetW, int sheetH);

    void drawItem(ItemStack stack, int x, int y);

    void drawItemDecorations(ItemStack stack, int x, int y);

    void drawString(String text, int x, int y, int color);

    void drawWrapped(String text, int x, int y, int width, int color);

    void fill(int x, int y, int w, int h, int argb);

    void pushScissor(int x, int y, int w, int h);

    void popScissor();

    void translate(float x, float y);

    void scale(float factor);

    int stringWidth(String text);

    void tooltip(List<String> lines);
}
