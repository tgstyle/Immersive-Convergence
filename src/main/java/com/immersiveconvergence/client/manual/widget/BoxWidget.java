package com.immersiveconvergence.client.manual.widget;

import com.immersiveconvergence.api.manual.ICManualWidget;
import com.immersiveconvergence.api.manual.ICManualWidgetType;
import com.immersiveconvergence.api.manual.client.ICCanvas;
import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.gfx.Region;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;
import com.immersiveconvergence.core.manual.layout.BoxLayout;
import com.immersiveconvergence.core.manual.layout.LineBreaker;
import com.immersiveconvergence.core.manual.layout.PageGeometry;
import net.minecraft.client.resources.language.I18n;

import java.util.Collections;
import java.util.List;

public final class BoxWidget implements ICManualWidget {
    private static final int TITLE_X = 16;
    private static final int TITLE_DROP = 2;

    private final WidgetSyntax syntax;
    private final List<String> body;
    private BoxLayout layout;

    private BoxWidget(WidgetSyntax syntax, List<String> body) {
        this.syntax = syntax;
        this.body = body;
    }

    @Override public int height(ICLayout page) { return layout(page).height(); }

    @Override public void render(ICCanvas canvas, int x, int y, int mouseX, int mouseY, float partial) {
        if (layout == null) { return; }
        boolean warning = "warning".equals(layout.kind());
        SheetPainter painter = WidgetPainting.painter(canvas);
        if (painter != null) {
            painter.nineSlice(warning ? ManualTextures.CALLOUT_WARNING : ManualTextures.CALLOUT_TIP, x, y, PageGeometry.PAGE_WIDTH, layout.height());
            Region icon = warning ? ManualTextures.CALLOUT_ICON_WARNING : ManualTextures.CALLOUT_ICON_TIP;
            painter.blit(icon, x + BoxLayout.PADDING, y + BoxLayout.PADDING);
        }
        String title = layout.title().isEmpty() ? I18n.get("manual.widget.box." + layout.kind()) : layout.title();
        canvas.drawString("§l" + title, x + TITLE_X, y + BoxLayout.PADDING + TITLE_DROP, ManualColors.TEXT);
        int lineY = y + BoxLayout.PADDING + BoxLayout.HEADER;
        boolean first = true;
        for (List<LineBreaker.Line> paragraph : layout.paragraphs()) {
            if (!first) { lineY += PageGeometry.PARAGRAPH_GAP_PX; }
            first = false;
            for (LineBreaker.Line line : paragraph) {
                WidgetPainting.line(canvas, line, line.runs(), x + BoxLayout.PADDING, lineY);
                lineY += PageGeometry.LINE_HEIGHT;
            }
        }
    }

    private BoxLayout layout(ICLayout page) {
        if (layout == null) { layout = BoxLayout.of(syntax, body, page::textWidth, ManualText::display); }
        return layout;
    }

    public static final class Type implements ICManualWidgetType {
        @Override public String id() { return "box"; }

        @Override public ICManualWidget parse(String args) { return parse(args, Collections.emptyList()); }

        @Override public ICManualWidget parse(String args, List<String> body) { return new BoxWidget(WidgetSyntax.parse("box " + args), body); }
    }
}
