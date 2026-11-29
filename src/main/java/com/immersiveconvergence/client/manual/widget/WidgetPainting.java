package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.RunDrawer;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;
import com.immersiveconvergence.core.manual.layout.LineBreaker;
import com.immersiveconvergence.core.manual.format.ManualSpan;

import javax.annotation.Nullable;
import java.util.List;

final class WidgetPainting {
    private WidgetPainting() {
    }

    @Nullable static SheetPainter painter(ICCanvas canvas) { return canvas instanceof ManualCanvas ? new SheetPainter((ManualCanvas) canvas) : null; }

    @Nullable static RunDrawer.ItemIcon icon(ICCanvas canvas) { return canvas instanceof ManualCanvas ? (stack, x, y) -> ((ManualCanvas) canvas).drawItemScaled(stack, x, y, 0.5F) : null; }

    static void line(ICCanvas canvas, LineBreaker.Line line, List<ManualSpan> runs, int x, int y) {
        new RunDrawer(canvas).draw(runs, line.sourceSpans(), 0, x, y, null, Integer.MIN_VALUE, Integer.MIN_VALUE, null, null, icon(canvas));
    }
}
