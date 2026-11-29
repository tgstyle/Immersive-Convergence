package com.immersiveconvergence.api.manual.client;

import net.minecraft.resources.ResourceLocation;

public final class ICRecipeFrame {
    public static final ResourceLocation SHEET = ResourceLocation.fromNamespaceAndPath("immersiveconvergence", "textures/gui/manual/widgets.png");
    public static final int SLOT_SIZE = 18;
    public static final int OUTPUT_SIZE = 26;
    public static final int SLOT_ITEM_INSET = 1;
    public static final int OUTPUT_ITEM_INSET = 5;
    public static final int TANK_WIDTH = 18;
    public static final int TANK_HEIGHT = 34;
    public static final int ARROW_WIDTH = 22;
    public static final int ARROW_HEIGHT = 15;
    public static final int FLAME_SIZE = 14;
    public static final int SYMBOL_SIZE = 9;
    public static final int CRAFTING_WIDTH = 116;
    public static final int CRAFTING_HEIGHT = 64;
    public static final int CRAFTING_GRID_X = 4;
    public static final int CRAFTING_GRID_Y = 5;
    public static final int CRAFTING_OUTPUT_X = 88;
    public static final int CRAFTING_OUTPUT_Y = 19;
    public static final int COMPACT_WIDTH = 116;
    public static final int COMPACT_HEIGHT = 34;
    public static final int COMPACT_INPUT_X = 4;
    public static final int COMPACT_INPUT_Y = 8;
    public static final int COMPACT_OUTPUT_X = 88;
    public static final int COMPACT_OUTPUT_Y = 4;
    public static final int MACHINE_CORNER = 8;
    private static final int SHEET_SIZE = 256;
    private static final int MACHINE_U = 0;
    private static final int MACHINE_V = 108;

    private ICRecipeFrame() {}

    public static void slot(ICCanvas canvas, int x, int y) { draw(canvas, x, y, 0, 0, SLOT_SIZE, SLOT_SIZE); }

    public static void outputSlot(ICCanvas canvas, int x, int y) { draw(canvas, x, y, 18, 0, OUTPUT_SIZE, OUTPUT_SIZE); }

    public static void tank(ICCanvas canvas, int x, int y) { draw(canvas, x, y, 44, 0, TANK_WIDTH, TANK_HEIGHT); }

    public static void progressArrow(ICCanvas canvas, int x, int y, float progress) {
        draw(canvas, x, y, 78, 0, ARROW_WIDTH, ARROW_HEIGHT);
        int width = scaled(ARROW_WIDTH, progress);
        if (width > 0) { draw(canvas, x, y, 78, ARROW_HEIGHT, width, ARROW_HEIGHT); }
    }

    public static void flame(ICCanvas canvas, int x, int y, float fill) {
        draw(canvas, x, y, 100, 0, FLAME_SIZE, FLAME_SIZE);
        int height = scaled(FLAME_SIZE, fill);
        if (height > 0) { draw(canvas, x, y + FLAME_SIZE - height, 114, FLAME_SIZE - height, FLAME_SIZE, height); }
    }

    public static void equals(ICCanvas canvas, int x, int y) { draw(canvas, x, y, 137, 0, SYMBOL_SIZE, SYMBOL_SIZE); }

    public static void craftingBackdrop(ICCanvas canvas, int x, int y) { draw(canvas, x, y, 0, 40, CRAFTING_WIDTH, CRAFTING_HEIGHT); }

    public static void compactBackdrop(ICCanvas canvas, int x, int y) { draw(canvas, x, y, 0, 136, COMPACT_WIDTH, COMPACT_HEIGHT); }

    public static void machineBackdrop(ICCanvas canvas, int x, int y, int w, int h) {
        int c = MACHINE_CORNER;
        if (w < 2 * c || h < 2 * c) { return; }
        int innerW = w - 2 * c;
        int innerH = h - 2 * c;
        int right = x + w - c;
        int bottom = y + h - c;
        tile(canvas, x + c, y + c, innerW, innerH, c, c);
        tile(canvas, x + c, y, innerW, c, c, 0);
        tile(canvas, x + c, bottom, innerW, c, c, 2 * c);
        tile(canvas, x, y + c, c, innerH, 0, c);
        tile(canvas, right, y + c, c, innerH, 2 * c, c);
        tile(canvas, x, y, c, c, 0, 0);
        tile(canvas, right, y, c, c, 2 * c, 0);
        tile(canvas, x, bottom, c, c, 0, 2 * c);
        tile(canvas, right, bottom, c, c, 2 * c, 2 * c);
    }

    private static int scaled(int size, float fraction) {
        if (!(fraction > 0.0F)) { return 0; }
        return fraction >= 1.0F ? size : Math.round(size * fraction);
    }

    private static void tile(ICCanvas canvas, int x, int y, int w, int h, int u, int v) {
        for (int dy = 0; dy < h; dy += MACHINE_CORNER) {
            for (int dx = 0; dx < w; dx += MACHINE_CORNER) {
                draw(canvas, x + dx, y + dy, MACHINE_U + u, MACHINE_V + v, Math.min(MACHINE_CORNER, w - dx), Math.min(MACHINE_CORNER, h - dy));
            }
        }
    }

    private static void draw(ICCanvas canvas, int x, int y, int u, int v, int w, int h) { canvas.drawTexture(SHEET, x, y, u, v, w, h, SHEET_SIZE, SHEET_SIZE); }
}
