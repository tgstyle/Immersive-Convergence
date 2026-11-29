package com.immersiveconvergence.core.manual.layout;

public final class PageGeometry {
    public static final int PAGE_WIDTH = 116;
    public static final int PAGE_HEIGHT = 156;
    public static final int LEFT_X = 15;
    public static final int RIGHT_X = 147;
    public static final int TOP_Y = 12;
    public static final int NAV_TOP_PX = 149;
    public static final int SPREAD_WIDTH = 272;
    public static final int LINE_HEIGHT = 9;
    public static final int TITLE_BOX_H = 25;
    public static final int HEADER_PX = 30;
    public static final int HEADING_KEEP_LINES = 2;
    public static final int MIN_SPLIT_LINES = 2;
    public static final int PARAGRAPH_GAP_PX = 4;
    public static final int HEADING_ABOVE_PX = 4;
    public static final int HEADING_BELOW_PX = 2;
    public static final int WIDGET_ABOVE_PX = 4;
    public static final int WIDGET_BELOW_PX = 5;
    public static final int LIST_ITEM_GAP_PX = 0;
    public static final int LIST_INDENT_PX = 10;

    private PageGeometry() {
    }

    public static int gap(int below, int above) { return Math.max(below, above); }
}
