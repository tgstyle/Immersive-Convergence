package com.immersiveconvergence.client.manual.gfx;

import net.minecraft.resources.ResourceLocation;

public final class ManualTextures {
    public static final ResourceLocation BOOK = ResourceLocation.fromNamespaceAndPath("immersiveconvergence", "textures/gui/manual/book.png");
    public static final ResourceLocation WIDGETS = ResourceLocation.fromNamespaceAndPath("immersiveconvergence", "textures/gui/manual/widgets.png");
    public static final ResourceLocation PAGE_FILLER = ResourceLocation.fromNamespaceAndPath("immersiveconvergence", "textures/gui/manual/page_filler.png");
    public static final int BOOK_W = 512, BOOK_H = 256, WIDGETS_W = 256, WIDGETS_H = 256, FILLER_W = 128, FILLER_H = 128;
    public static final Region PAGE_FILLER_ART = new Region(PAGE_FILLER, FILLER_W, FILLER_H, 6, 6, 116, 116);
    public static final Region SPREAD = book(0, 0, 272, 180, 0);
    public static final Region HEADER_RIBBON = book(0, 180, 70, 16, 5);
    public static final Region TITLE_SEPARATOR = book(0, 212, 108, 5, 6);
    public static final Region BOTTOM_RIBBON = book(140, 180, 180, 14, 0);
    public static final Region BOTTOM_RIBBON_FOCUSED = book(140, 195, 180, 14, 0);
    public static final Region MAGNIFIER = book(380, 40, 9, 9, 0);
    public static final Region CLEAR_X = book(390, 40, 21, 7, 0);
    public static final Region RIBBON_BUTTONS = book(140, 210, 150, 10, 0);
    public static final Region PAGE_TURN_LEFT = book(296, 0, 54, 10, 0);
    public static final Region PAGE_TURN_RIGHT = book(296, 10, 54, 10, 0);
    public static final Region TAB_INACTIVE = book(0, 220, 28, 24, 8);
    public static final Region TAB_HOVER = book(28, 220, 28, 24, 8);
    public static final Region TAB_ACTIVE = book(56, 220, 32, 24, 8);
    public static final Region TAB_ARROW_UP = book(88, 220, 27, 5, 0);
    public static final Region TAB_ARROW_DOWN = book(88, 225, 27, 5, 0);
    public static final Region BOOKMARK = book(300, 40, 39, 20, 0);
    public static final Region BOOKMARK_PLUS = book(339, 40, 39, 13, 0);
    public static final Region PAGE_NUMBER_PLATE = book(0, 244, 44, 12, 3);
    public static final Region ENTRY_TITLE_HEADER = book(330, 180, 116, 22, 4);
    public static final Region LANDING_INDEX = book(220, 220, 168, 14, 4);
    public static final Region LANDING_HISTORY = book(220, 234, 168, 14, 4);
    public static final Region CATEGORY_CELL = book(340, 64, 168, 28, 4);
    public static final Region ROW_HOVER = widgets(0, 232, 116, 9, 0);
    public static final Region IMAGE_FRAME = widgets(160, 40, 24, 24, 3);
    public static final Region VIEW_PANEL = widgets(0, 176, 24, 24, 8);
    public static final Region CONTROL_STRIP = widgets(24, 176, 116, 20, 0);
    public static final Region CONTROL_ICONS_ROW1 = widgets(0, 204, 144, 12, 0);
    public static final Region CONTROL_ICONS_ROW2 = widgets(0, 216, 144, 12, 0);
    public static final Region SCROLLBAR_TRACK = widgets(160, 156, 6, 40, 2);
    public static final Region SCROLLBAR_THUMB_NORMAL = widgets(166, 156, 6, 14, 0);
    public static final Region SCROLLBAR_THUMB_HOVER = widgets(172, 156, 6, 14, 0);
    public static final Region SCROLLBAR_THUMB_PRESSED = widgets(178, 156, 6, 14, 0);
    public static final Region CALLOUT_TIP = widgets(160, 72, 24, 24, 4);
    public static final Region CALLOUT_WARNING = widgets(188, 72, 24, 24, 4);
    public static final Region CALLOUT_ICON_TIP = widgets(160, 100, 12, 12, 0);
    public static final Region CALLOUT_ICON_WARNING = widgets(172, 100, 12, 12, 0);
    public static final Region TABLE_CELL = widgets(160, 116, 9, 9, 3);
    public static final Region STATUS_DISABLED = widgets(160, 142, 9, 9, 0);
    public static final Region STATUS_STALE = widgets(169, 142, 9, 9, 0);

    private ManualTextures() {}

    private static Region book(int u, int v, int w, int h, int border) { return new Region(BOOK, BOOK_W, BOOK_H, u, v, w, h, border); }

    private static Region widgets(int u, int v, int w, int h, int border) { return new Region(WIDGETS, WIDGETS_W, WIDGETS_H, u, v, w, h, border); }
}
