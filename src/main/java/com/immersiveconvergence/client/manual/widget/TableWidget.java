package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.api.manual.ICManualWidget;
import com.immersiveconvergence.api.manual.ICManualWidgetType;
import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;
import com.immersiveconvergence.core.manual.layout.LineBreaker;
import com.immersiveconvergence.core.manual.layout.PageGeometry;
import com.immersiveconvergence.core.manual.layout.TableLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TableWidget implements ICManualWidget {
    private final WidgetSyntax syntax;
    private final List<String> body;
    private TableLayout layout;

    private TableWidget(WidgetSyntax syntax, List<String> body) {
        this.syntax = syntax;
        this.body = body;
    }

    @Override public int height(ICLayout page) { return layout(page).height(); }

    @Override public void render(ICCanvas canvas, int x, int y, int mouseX, int mouseY, float partial) {
        if (layout == null) { return; }
        for (int row = 0; row < layout.rowCount(); row++) {
            boolean head = row == 0 && layout.header();
            int top = y + layout.rowY(row);
            if (head) {
                SheetPainter painter = WidgetPainting.painter(canvas);
                if (painter != null) { painter.nineSlice(ManualTextures.TABLE_CELL, x, top - 1, PageGeometry.PAGE_WIDTH, layout.rowHeight(row)); }
            }
            else if (row > 0) { canvas.fill(x, top - 1, PageGeometry.PAGE_WIDTH, 1, 0xFF000000 | ManualColors.DIM); }
            for (int col = 0; col < layout.columns(); col++) {
                int cellX = x + layout.columnX(col);
                int lineY = top;
                for (LineBreaker.Line line : layout.cell(row, col)) {
                    WidgetPainting.line(canvas, line, head ? bold(line.runs()) : line.runs(), cellX, lineY);
                    lineY += PageGeometry.LINE_HEIGHT;
                }
            }
        }
    }

    private TableLayout layout(ICLayout page) {
        if (layout == null) { layout = TableLayout.of(syntax, body, page::textWidth, ManualText::display); }
        return layout;
    }

    private static List<ManualSpan> bold(List<ManualSpan> runs) {
        List<ManualSpan> out = new ArrayList<>(runs.size());
        for (ManualSpan run : runs) {
            if (run.kind() == ManualSpan.Kind.TEXT) { out.add(ManualSpan.text(run.text(), run.styleBits() | ManualSpan.BOLD, run.color())); }
            else if (run.kind() == ManualSpan.Kind.LINK) { out.add(ManualSpan.link(run.text(), run.target(), run.styleBits() | ManualSpan.BOLD, run.color())); }
            else { out.add(run); }
        }
        return out;
    }

    public static final class Type implements ICManualWidgetType {
        @Override public String id() { return "table"; }

        @Override public ICManualWidget parse(String args) { return parse(args, Collections.emptyList()); }

        @Override public ICManualWidget parse(String args, List<String> body) { return new TableWidget(WidgetSyntax.parse("table " + args), body); }
    }
}
