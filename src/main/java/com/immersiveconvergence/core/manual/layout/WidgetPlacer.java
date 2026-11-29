package com.immersiveconvergence.core.manual.layout;

final class WidgetPlacer {
    private WidgetPlacer() {
    }

    static Placement place(int heightPx, int cursorPage, int cursorY) {
        boolean onLeft = cursorPage % 2 == 0;
        if (heightPx == WidgetSizer.FULL_PAGE) { return new Placement(cursorPage + 1, 0, PageGeometry.PAGE_HEIGHT, false, false); }
        if (heightPx == WidgetSizer.SPREAD) {
            boolean sameSpread = onLeft && cursorY == 0 && cursorPage != 0;
            int page = sameSpread ? cursorPage : onLeft ? cursorPage + 2 : cursorPage + 1;
            return new Placement(page, 0, PageGeometry.PAGE_HEIGHT, onLeft && !sameSpread, false);
        }
        boolean scaled = heightPx > PageGeometry.PAGE_HEIGHT;
        int height = Math.min(heightPx, PageGeometry.PAGE_HEIGHT);
        if (cursorY + height <= PageGeometry.PAGE_HEIGHT) { return new Placement(cursorPage, cursorY, height, false, scaled); }
        return new Placement(cursorPage + 1, 0, height, false, scaled);
    }

    static final class Placement {
        final int page;
        final int y;
        final int height;
        final boolean reserveRightBlank;
        final boolean scaled;

        Placement(int page, int y, int height, boolean reserveRightBlank, boolean scaled) {
            this.page = page;
            this.y = y;
            this.height = height;
            this.reserveRightBlank = reserveRightBlank;
            this.scaled = scaled;
        }
    }
}
