package com.immersiveconvergence.client.manual.gfx;

import net.minecraft.resources.ResourceLocation;

public record Region(ResourceLocation sheet, int sheetW, int sheetH, int u, int v, int w, int h, int border) {
    public Region(ResourceLocation sheet, int sheetW, int sheetH, int u, int v, int w, int h) { this(sheet, sheetW, sheetH, u, v, w, h, 0); }

    public Region state(int index, int count) {
        int cell = w / count;
        return new Region(sheet, sheetW, sheetH, u + index * cell, v, cell, h, border);
    }

    public Region row(int index, int rows) {
        int cell = h / rows;
        return new Region(sheet, sheetW, sheetH, u, v + index * cell, w, cell, border);
    }
}
