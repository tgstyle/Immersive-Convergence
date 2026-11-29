package com.immersiveconvergence.core.manual.layout;

import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PageItem {
    public enum Kind { HEADER, LINE, WIDGET }

    private final Kind kind;
    private final int y;
    private final int height;
    private final String title;
    private final String subtitle;
    private final List<ManualSpan> runs;
    private final int blockIndex;
    private final WidgetSyntax syntax;
    private List<String> body = Collections.emptyList();
    private int indent;
    private String marker;
    private int[] sourceSpans = new int[0];

    private PageItem(Kind kind, int y, int height, String title, String subtitle, List<ManualSpan> runs, int blockIndex, WidgetSyntax syntax) {
        this.kind = kind;
        this.y = y;
        this.height = height;
        this.title = title;
        this.subtitle = subtitle;
        this.runs = runs;
        this.blockIndex = blockIndex;
        this.syntax = syntax;
    }

    public static PageItem header(String title, String subtitle) { return new PageItem(Kind.HEADER, 0, PageGeometry.HEADER_PX, title, subtitle, Collections.emptyList(), 0, null); }

    static PageItem line(int y, List<ManualSpan> runs, int[] sourceSpans, int blockIndex, int indent, String marker) {
        List<ManualSpan> copy = runs == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(runs));
        PageItem item = new PageItem(Kind.LINE, y, PageGeometry.LINE_HEIGHT, null, null, copy, blockIndex, null);
        item.sourceSpans = sourceSpans == null ? new int[0] : sourceSpans.clone();
        item.indent = indent;
        item.marker = marker;
        return item;
    }

    public String marker() { return marker; }

    public int indent() { return indent; }

    public int[] sourceSpans() { return sourceSpans.clone(); }

    public static PageItem widget(int y, int height, int blockIndex, WidgetSyntax syntax) { return widget(y, height, blockIndex, syntax, Collections.emptyList()); }

    public static PageItem widget(int y, int height, int blockIndex, WidgetSyntax syntax, List<String> body) {
        PageItem item = new PageItem(Kind.WIDGET, y, height, null, null, Collections.emptyList(), blockIndex, syntax);
        item.body = body == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(body));
        return item;
    }

    public List<String> body() { return body; }

    public Kind kind() { return kind; }

    public int y() { return y; }

    public int height() { return height; }

    public String title() { return title; }

    public String subtitle() { return subtitle; }

    public List<ManualSpan> runs() { return runs; }

    public int blockIndex() { return blockIndex; }

    public WidgetSyntax syntax() { return syntax; }
}
