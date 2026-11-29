package com.immersiveconvergence.core.manual.layout;

import com.immersiveconvergence.core.manual.format.InlineParser;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public final class TableLayout {
    private static final int GAP = 3;
    private static final int INSET = 2;
    private static final int ROW_PADDING = 2;

    private final boolean header;
    private final int columns;
    private final int[] columnWidths;
    private final int[] rowY;
    private final int[] rowHeight;
    private final List<List<List<LineBreaker.Line>>> cells;
    private final int height;

    private TableLayout(boolean header, int columns, int[] columnWidths, int[] rowY, int[] rowHeight, List<List<List<LineBreaker.Line>>> cells, int height) {
        this.header = header;
        this.columns = columns;
        this.columnWidths = columnWidths;
        this.rowY = rowY;
        this.rowHeight = rowHeight;
        this.cells = cells;
        this.height = height;
    }

    public static TableLayout of(WidgetSyntax syntax, List<String> body, FontMetrics metrics, Function<ManualSpan, String> display) {
        List<List<String>> rows = new ArrayList<>();
        int widest = 0;
        for (String line : body) {
            if (line.trim().isEmpty()) { continue; }
            List<String> row = split(line.trim());
            widest = Math.max(widest, row.size());
            rows.add(row);
        }
        int columns = Math.max(1, columnCount(syntax.option("cols"), widest));
        boolean header = syntax.flag("header") || syntax.option("header") != null && !"false".equals(syntax.option("header"));
        FontMetrics bold = text -> metrics.width(text) + text.length();
        int[] widths = widths(rows, columns, header, metrics, bold, display);
        List<List<List<LineBreaker.Line>>> cells = new ArrayList<>();
        int[] rowY = new int[rows.size()];
        int[] rowHeight = new int[rows.size()];
        int y = 1;
        for (int r = 0; r < rows.size(); r++) {
            List<List<LineBreaker.Line>> wrapped = new ArrayList<>();
            int tallest = 0;
            for (int c = 0; c < columns; c++) {
                String text = c < rows.get(r).size() ? rows.get(r).get(c) : "";
                List<LineBreaker.Line> lines = LineBreaker.wrap(InlineParser.parse(text), widths[c], header && r == 0 ? bold : metrics, display);
                tallest = Math.max(tallest, lines.size());
                wrapped.add(Collections.unmodifiableList(lines));
            }
            cells.add(wrapped);
            rowY[r] = y;
            rowHeight[r] = tallest * PageGeometry.LINE_HEIGHT + ROW_PADDING;
            y += rowHeight[r];
        }
        return new TableLayout(header, columns, widths, rowY, rowHeight, cells, y - 1 + ROW_PADDING);
    }

    private static int columnCount(String option, int widest) {
        if (option == null) { return widest; }
        try {
            return Integer.parseInt(option.trim());
        }
        catch (NumberFormatException e) {
            return widest;
        }
    }

    private static int[] widths(List<List<String>> rows, int columns, boolean header, FontMetrics metrics, FontMetrics bold, Function<ManualSpan, String> display) {
        int[] widths = new int[columns];
        int[] minimums = new int[columns];
        for (int r = 0; r < rows.size(); r++) {
            FontMetrics used = header && r == 0 ? bold : metrics;
            List<String> row = rows.get(r);
            for (int c = 0; c < columns && c < row.size(); c++) {
                String shown = shownText(row.get(c), display);
                widths[c] = Math.max(widths[c], used.width(shown));
                int lead = 0;
                while (lead < shown.length() && shown.charAt(lead) == ' ') { lead++; }
                int leadWidth = used.width(shown.substring(0, lead));
                for (String word : shown.substring(lead).split(" ")) {
                    minimums[c] = Math.max(minimums[c], used.width(word) + leadWidth);
                    leadWidth = 0;
                }
            }
        }
        int available = PageGeometry.PAGE_WIDTH - INSET - (columns - 1) * GAP;
        int total = 0;
        int minTotal = 0;
        for (int c = 0; c < columns; c++) {
            minimums[c] = Math.max(minimums[c], 1);
            widths[c] = Math.max(widths[c], minimums[c]);
            total += widths[c];
            minTotal += minimums[c];
        }
        if (total <= available) { return widths; }
        if (minTotal > available) {
            System.arraycopy(minimums, 0, widths, 0, columns);
            for (int deficit = minTotal - available; deficit > 0; deficit--) {
                int c = widest(widths);
                if (widths[c] <= 1) { break; }
                widths[c]--;
            }
            return widths;
        }
        int excess = total - minTotal;
        int budget = available - minTotal;
        for (int c = 0; c < columns; c++) { widths[c] = minimums[c] + (excess == 0 ? 0 : (widths[c] - minimums[c]) * budget / excess); }
        return widths;
    }

    private static int widest(int[] widths) {
        int best = 0;
        for (int c = 1; c < widths.length; c++) { if (widths[c] > widths[best]) { best = c; } }
        return best;
    }

    private static String shownText(String text, Function<ManualSpan, String> display) {
        StringBuilder shown = new StringBuilder();
        for (ManualSpan span : InlineParser.parse(text)) {
            if (span.kind() == ManualSpan.Kind.BREAK) { continue; }
            String part = span.kind() == ManualSpan.Kind.TEXT ? span.text() : display.apply(span);
            if (part != null) { shown.append(part); }
        }
        return shown.toString();
    }

    public static List<String> split(String line) {
        List<String> cells = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int length = line.length();
        boolean trailing = false;
        for (int i = 0; i < length; i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < length && line.charAt(i + 1) == '|') {
                current.append('|');
                i++;
                continue;
            }
            boolean separator = c == '|' && (i == 0 || Character.isWhitespace(line.charAt(i - 1))) && (i == length - 1 || Character.isWhitespace(line.charAt(i + 1)));
            if (!separator) {
                current.append(c);
                continue;
            }
            if (i > 0) { cells.add(current.toString().trim()); }
            current.setLength(0);
            trailing = i == length - 1;
        }
        if (!trailing) { cells.add(current.toString().trim()); }
        return cells;
    }

    public boolean header() { return header; }

    public int columns() { return columns; }

    public int columnX(int col) {
        int x = INSET;
        for (int c = 0; c < col; c++) { x += columnWidths[c] + GAP; }
        return x;
    }

    public int rowCount() { return rowY.length; }

    public int rowY(int row) { return rowY[row]; }

    public int rowHeight(int row) { return rowHeight[row]; }

    public List<LineBreaker.Line> cell(int row, int col) { return cells.get(row).get(col); }

    public int height() { return height; }
}
