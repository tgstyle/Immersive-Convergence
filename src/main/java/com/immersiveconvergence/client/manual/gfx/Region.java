package com.immersiveconvergence.client.manual.gfx;

import net.minecraft.util.ResourceLocation;

public final class Region {
    public final ResourceLocation sheet;
    public final int sheetW, sheetH, u, v, w, h, border;

    public Region(ResourceLocation sheet, int sheetW, int sheetH, int u, int v, int w, int h) {
        this(sheet, sheetW, sheetH, u, v, w, h, 0);
    }

    public Region(ResourceLocation sheet, int sheetW, int sheetH, int u, int v, int w, int h, int border) {
        this.sheet = sheet;
        this.sheetW = sheetW;
        this.sheetH = sheetH;
        this.u = u;
        this.v = v;
        this.w = w;
        this.h = h;
        this.border = border;
    }

    public Region state(int index, int count) {
        int cell = w / count;
        return new Region(sheet, sheetW, sheetH, u + index * cell, v, cell, h, border);
    }

    public Region row(int index, int rows) {
        int cell = h / rows;
        return new Region(sheet, sheetW, sheetH, u, v + index * cell, w, cell, border);
    }
}
