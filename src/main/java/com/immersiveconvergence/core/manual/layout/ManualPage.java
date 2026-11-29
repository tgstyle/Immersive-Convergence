package com.immersiveconvergence.core.manual.layout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ManualPage {
    public enum Filler { NONE, SEE_ALSO, DECORATION }

    private final int index;
    private final List<PageItem> items = new ArrayList<>();
    private int usedHeight;
    private Filler filler = Filler.NONE;
    private boolean blankReserved;
    private int seeRowY = -1;

    ManualPage(int index) { this.index = index; }

    void seeRow(int y) {
        this.seeRowY = y;
    }

    void add(PageItem item) {
        items.add(item);
        usedHeight = Math.max(usedHeight, item.y() + item.height());
    }

    void filler(Filler f) { this.filler = f; }

    void reserveBlank() { this.blankReserved = true; }

    public List<PageItem> items() { return Collections.unmodifiableList(items); }

    public int usedHeight() { return usedHeight; }

    public Filler filler() { return filler; }

    public boolean blankReserved() { return blankReserved; }

    public int index() { return index; }

    public int seeRowY() { return seeRowY; }
}
