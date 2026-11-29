package com.immersiveconvergence.core.manual.layout;

import com.immersiveconvergence.core.manual.format.InlineParser;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public final class BoxLayout {
    public static final int PADDING = 4;
    public static final int HEADER = 12;
    public static final int INNER_WIDTH = PageGeometry.PAGE_WIDTH - 2 * PADDING;

    private final String kind;
    private final String title;
    private final List<List<LineBreaker.Line>> paragraphs;
    private final int height;

    private BoxLayout(String kind, String title, List<List<LineBreaker.Line>> paragraphs, int height) {
        this.kind = kind;
        this.title = title;
        this.paragraphs = paragraphs;
        this.height = height;
    }

    public static BoxLayout of(WidgetSyntax syntax, List<String> body, FontMetrics metrics, Function<ManualSpan, String> display) {
        String first = syntax.positional().isEmpty() ? "" : syntax.positional().get(0);
        String kind = first.equals("warning") ? "warning" : "tip";
        List<List<LineBreaker.Line>> paragraphs = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : body) {
            if (line.trim().isEmpty()) {
                flush(current, paragraphs, metrics, display);
                continue;
            }
            if (current.length() > 0) { current.append(' '); }
            current.append(line.trim());
        }
        flush(current, paragraphs, metrics, display);
        int lines = 0;
        for (List<LineBreaker.Line> paragraph : paragraphs) { lines += paragraph.size(); }
        int gaps = Math.max(0, paragraphs.size() - 1);
        int height = 2 * PADDING + HEADER + lines * PageGeometry.LINE_HEIGHT + gaps * PageGeometry.PARAGRAPH_GAP_PX;
        return new BoxLayout(kind, titleOf(syntax.rawArgs()), Collections.unmodifiableList(paragraphs), height);
    }

    private static void flush(StringBuilder current, List<List<LineBreaker.Line>> paragraphs, FontMetrics metrics, Function<ManualSpan, String> display) {
        if (current.length() == 0) { return; }
        paragraphs.add(LineBreaker.wrap(InlineParser.parse(current.toString()), INNER_WIDTH, metrics, display));
        current.setLength(0);
    }

    private static String titleOf(String rawArgs) {
        int split = 0;
        while (split < rawArgs.length() && !Character.isWhitespace(rawArgs.charAt(split))) { split++; }
        return rawArgs.substring(split).trim();
    }

    public String kind() { return kind; }

    public String title() { return title; }

    public List<List<LineBreaker.Line>> paragraphs() { return paragraphs; }

    public int height() { return height; }
}
