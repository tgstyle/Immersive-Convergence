package com.immersiveconvergence.core.manual.format;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class ManualBlock {
    public enum Kind { PARAGRAPH, HEADING, LIST_ITEM, WIDGET }

    private final Kind kind;
    private final List<ManualSpan> spans;
    private final String anchor;
    private final int depth;
    private final String marker;
    private final WidgetSyntax widget;
    private final List<String> body;

    private ManualBlock(Kind kind, List<ManualSpan> spans, String anchor, int depth, String marker, WidgetSyntax widget, List<String> body) {
        this.kind = kind;
        this.spans = spans;
        this.anchor = anchor;
        this.depth = depth;
        this.marker = marker;
        this.widget = widget;
        this.body = body;
    }

    public static ManualBlock paragraph(List<ManualSpan> spans) {
        return new ManualBlock(Kind.PARAGRAPH, copy(spans), null, 0, null, null, Collections.emptyList());
    }

    public static ManualBlock heading(List<ManualSpan> spans, String anchor) {
        List<ManualSpan> copy = copy(spans);
        String resolved = anchor == null ? slug(text(copy)) : anchor;
        return new ManualBlock(Kind.HEADING, copy, resolved, 0, null, null, Collections.emptyList());
    }

    public static ManualBlock listItem(int depth, String marker, List<ManualSpan> spans) {
        return new ManualBlock(Kind.LIST_ITEM, copy(spans), null, depth, marker, null, Collections.emptyList());
    }

    public static ManualBlock widget(WidgetSyntax syntax, List<String> body) {
        List<String> lines = body == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(body));
        return new ManualBlock(Kind.WIDGET, Collections.emptyList(), null, 0, null, syntax, lines);
    }

    public static String slug(String headingText) {
        String text = headingText == null ? "" : headingText;
        String decomposed = Normalizer.normalize(text.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        String folded = decomposed.replaceAll("\\p{M}+", "");
        String dashed = folded.replaceAll("[^\\p{L}\\p{N}]+", "-");
        return dashed.replaceAll("^-+", "").replaceAll("-+$", "");
    }

    private static List<ManualSpan> copy(List<ManualSpan> spans) {
        return spans == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(spans));
    }

    private static String text(List<ManualSpan> spans) {
        StringBuilder builder = new StringBuilder();
        for (ManualSpan span : spans) {
            if (span.text() != null) { builder.append(span.text()); }
        }
        return builder.toString();
    }

    public Kind kind() {
        return kind;
    }

    public List<ManualSpan> spans() {
        return spans;
    }

    public String anchor() {
        return anchor;
    }

    public int depth() {
        return depth;
    }

    public String marker() {
        return marker;
    }

    public WidgetSyntax widget() {
        return widget;
    }

    public List<String> body() {
        return body;
    }
}
