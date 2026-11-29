package com.immersiveconvergence.core.manual.layout;

import com.immersiveconvergence.core.manual.format.ManualSpan;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class LineBreaker {
    private static final String CLOSING = "。、，．）」』】！？；：";
    private static final String OPENING = "（「『【";
    private static final int BREAK_MARK = -1;

    private LineBreaker() {
    }

    public static final class Line {
        private final List<ManualSpan> runs;
        private final int[] sourceSpans;

        private Line(List<ManualSpan> runs, int[] sourceSpans) {
            this.runs = runs;
            this.sourceSpans = sourceSpans;
        }

        public List<ManualSpan> runs() { return runs; }

        public int[] sourceSpans() { return sourceSpans; }
    }

    public static List<Line> wrap(List<ManualSpan> spans, int maxWidth, FontMetrics metrics, Function<ManualSpan, String> display) {
        List<ManualSpan> sources = new ArrayList<>();
        List<Integer> codes = new ArrayList<>();
        List<Integer> owners = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (ManualSpan span : spans) {
            int owner = sources.size();
            sources.add(span);
            if (span.kind() == ManualSpan.Kind.BREAK) {
                codes.add(BREAK_MARK);
                owners.add(owner);
                texts.add("");
                continue;
            }
            String shown = span.kind() == ManualSpan.Kind.TEXT ? span.text() : display.apply(span);
            if (shown == null) { shown = ""; }
            int index = 0;
            while (index < shown.length()) {
                int code = shown.codePointAt(index);
                index += Character.charCount(code);
                codes.add(code);
                owners.add(owner);
                texts.add(new String(Character.toChars(code)));
            }
        }
        int count = codes.size();
        int[] code = new int[count];
        int[] owner = new int[count];
        int[] width = new int[count];
        for (int i = 0; i < count; i++) {
            code[i] = codes.get(i);
            owner[i] = owners.get(i);
            if (code[i] == BREAK_MARK) { continue; }
            boolean bold = (sources.get(owner[i]).styleBits() & ManualSpan.BOLD) != 0;
            width[i] = metrics.width(texts.get(i)) + (bold ? 1 : 0);
        }
        return layout(sources, code, owner, width, maxWidth);
    }

    private static List<Line> layout(List<ManualSpan> sources, int[] code, int[] owner, int[] width, int maxWidth) {
        List<Line> lines = new ArrayList<>();
        int count = code.length;
        int start = 0;
        int index = 0;
        int used = 0;
        int lastBreak = -1;
        while (index < count) {
            if (code[index] == BREAK_MARK) {
                lines.add(build(sources, code, owner, start, index));
                start = index + 1;
                index = start;
                used = 0;
                lastBreak = -1;
                continue;
            }
            if (code[index] == ' ') {
                used += width[index];
                lastBreak = index + 1;
                index++;
                continue;
            }
            if (used + width[index] > maxWidth) {
                int end = lastBreak > start ? lastBreak : index > start ? index : index + 1;
                lines.add(build(sources, code, owner, start, end));
                start = skipSpaces(code, end);
                index = start;
                used = 0;
                lastBreak = -1;
                continue;
            }
            used += width[index];
            if (breakAfter(code, index)) { lastBreak = index + 1; }
            index++;
        }
        if (start < count) {
            Line rest = build(sources, code, owner, start, count);
            if (!rest.runs.isEmpty()) { lines.add(rest); }
        }
        return lines;
    }

    private static int skipSpaces(int[] code, int from) {
        int index = from;
        while (index < code.length && code[index] == ' ') { index++; }
        return index;
    }

    private static boolean breakAfter(int[] code, int index) {
        if (index + 1 >= code.length) { return false; }
        int current = code[index];
        int next = code[index + 1];
        if (next == BREAK_MARK || next == ' ') { return false; }
        if (isOpening(current) || isClosing(next)) { return false; }
        return current == '-' || isWide(current) || isWide(next);
    }

    private static boolean isClosing(int code) { return code >= 0 && CLOSING.indexOf(code) >= 0; }

    private static boolean isOpening(int code) { return code >= 0 && OPENING.indexOf(code) >= 0; }

    private static boolean isWide(int code) { return code >= 0x3000 && code <= 0x9FFF || code >= 0xAC00 && code <= 0xD7AF || code >= 0xFF00 && code <= 0xFFEF || code >= 0x20000 && code <= 0x2FFFF; }

    private static Line build(List<ManualSpan> sources, int[] code, int[] owner, int from, int to) {
        int end = to;
        while (end > from && code[end - 1] == ' ') { end--; }
        List<ManualSpan> line = new ArrayList<>();
        List<Integer> origins = new ArrayList<>();
        int index = from;
        while (index < end) {
            int current = owner[index];
            StringBuilder text = new StringBuilder();
            while (index < end && owner[index] == current) {
                text.appendCodePoint(code[index]);
                index++;
            }
            line.add(piece(sources.get(current), text.toString()));
            origins.add(current);
        }
        return new Line(line, origins.stream().mapToInt(Integer::intValue).toArray());
    }

    private static ManualSpan piece(ManualSpan source, String text) {
        if (source.kind() == ManualSpan.Kind.LINK) { return ManualSpan.link(text, source.target(), source.styleBits(), source.color()); }
        if (source.kind() == ManualSpan.Kind.ITEM) { return ManualSpan.itemPiece(text, source.text(), source.styleBits(), source.color()); }
        return ManualSpan.text(text, source.styleBits(), source.color());
    }
}
