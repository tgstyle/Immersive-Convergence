package com.immersiveconvergence.core.manual.layout;

import com.immersiveconvergence.core.manual.format.ManualBlock;
import com.immersiveconvergence.core.manual.format.ManualDocument;
import com.immersiveconvergence.core.manual.format.ManualSpan;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class ManualPaginator {
    private static final int NO_GAP = -1;

    private ManualPaginator() {
    }

    public static PaginatedEntry paginate(ManualDocument doc, FontMetrics metrics, WidgetSizer sizer, boolean hasSeeAlso, int seeRowLines, Function<ManualSpan, String> display) {
        PaginatedEntry whole = run(doc, metrics, sizer, hasSeeAlso, seeRowLines, display, PageGeometry.PAGE_HEIGHT);
        return whole.spreadCount() > 1 ? run(doc, metrics, sizer, hasSeeAlso, seeRowLines, display, PageGeometry.NAV_TOP_PX) : whole;
    }

    private static PaginatedEntry run(ManualDocument doc, FontMetrics metrics, WidgetSizer sizer, boolean hasSeeAlso, int seeRowLines, Function<ManualSpan, String> display, int limit) {
        Run run = new Run(doc, metrics, sizer, display, limit);
        run.layout();
        return run.finish(hasSeeAlso, seeRowLines);
    }

    private static int above(ManualBlock.Kind kind) {
        switch (kind) {
            case HEADING:
                return PageGeometry.HEADING_ABOVE_PX;
            case WIDGET:
                return PageGeometry.WIDGET_ABOVE_PX;
            case LIST_ITEM:
                return PageGeometry.LIST_ITEM_GAP_PX;
            default:
                return PageGeometry.PARAGRAPH_GAP_PX;
        }
    }

    private static int below(ManualBlock.Kind kind) {
        switch (kind) {
            case HEADING:
                return PageGeometry.HEADING_BELOW_PX;
            case WIDGET:
                return PageGeometry.WIDGET_BELOW_PX;
            case LIST_ITEM:
                return PageGeometry.LIST_ITEM_GAP_PX;
            default:
                return PageGeometry.PARAGRAPH_GAP_PX;
        }
    }

    private static final class Run {
        private final ManualDocument doc;
        private final FontMetrics metrics;
        private final WidgetSizer sizer;
        private final Function<ManualSpan, String> display;
        private final List<ManualBlock> blocks;
        private final int limit;
        private final List<ManualPage> pages = new ArrayList<>();
        private final Map<String, Integer> anchors = new LinkedHashMap<>();
        private int page;
        private int y;
        private boolean fresh;
        private int prevBelow = NO_GAP;

        Run(ManualDocument doc, FontMetrics metrics, WidgetSizer sizer, Function<ManualSpan, String> display, int limit) {
            this.limit = limit;
            this.doc = doc;
            this.metrics = metrics;
            this.sizer = sizer;
            this.display = display;
            this.blocks = doc.blocks();
        }

        void layout() {
            ensure(0);
            pages.get(0).add(PageItem.header(doc.frontMatter().title(), doc.frontMatter().subtitle()));
            y = PageGeometry.HEADER_PX;
            fresh = true;
            for (int i = 0; i < blocks.size(); i++) {
                ManualBlock block = blocks.get(i);
                switch (block.kind()) {
                    case WIDGET:
                        placeWidget(i, block);
                        break;
                    case HEADING:
                        placeHeading(i, block);
                        break;
                    default:
                        placeText(i, block);
                        break;
                }
            }
        }

        PaginatedEntry finish(boolean hasSeeAlso, int seeRowLines) {
            if (pages.size() % 2 != 0) {
                ensure(pages.size());
                pages.get(pages.size() - 1).filler(hasSeeAlso ? ManualPage.Filler.SEE_ALSO : ManualPage.Filler.DECORATION);
            }
            else if (seeRowLines > 0) {
                ManualPage last = pages.get(pages.size() - 1);
                if (last.usedHeight() + PageGeometry.WIDGET_ABOVE_PX + PageGeometry.LINE_HEIGHT * seeRowLines <= limit) { last.seeRow(last.usedHeight() + PageGeometry.WIDGET_ABOVE_PX); }
            }
            return new PaginatedEntry(pages, anchors);
        }

        private void ensure(int index) {
            while (pages.size() <= index) { pages.add(new ManualPage(pages.size())); }
        }

        private void flip() {
            page++;
            y = 0;
            fresh = true;
            ensure(page);
        }

        private int gapBefore(ManualBlock.Kind kind) {
            if (fresh || prevBelow == NO_GAP) { return 0; }
            return PageGeometry.gap(prevBelow, above(kind));
        }

        private int indent(ManualBlock block) { return block.kind() == ManualBlock.Kind.LIST_ITEM ? (block.depth() + 1) * PageGeometry.LIST_INDENT_PX : 0; }

        private List<LineBreaker.Line> lines(ManualBlock block) { return LineBreaker.wrap(block.spans(), PageGeometry.PAGE_WIDTH - indent(block), metrics, display); }

        private void placeText(int index, ManualBlock block) {
            List<LineBreaker.Line> lines = lines(block);
            if (lines.isEmpty()) { return; }
            int indent = indent(block);
            int total = lines.size();
            int start = 0;
            while (start < total) {
                int top = y + gapBefore(block.kind());
                int fit = Math.max(0, (limit - top) / PageGeometry.LINE_HEIGHT);
                int remaining = total - start;
                int take = remaining;
                if (remaining > fit) {
                    take = Math.min(fit, remaining - PageGeometry.MIN_SPLIT_LINES);
                    if (take < PageGeometry.MIN_SPLIT_LINES) {
                        if (!fresh) {
                            flip();
                            continue;
                        }
                        take = Math.max(1, fit);
                    }
                }
                ManualPage target = pages.get(page);
                for (int k = 0; k < take; k++) { target.add(PageItem.line(top + k * PageGeometry.LINE_HEIGHT, lines.get(start + k).runs(), lines.get(start + k).sourceSpans(), index, indent, start + k == 0 ? block.marker() : null)); }
                start += take;
                y = top + take * PageGeometry.LINE_HEIGHT;
                fresh = false;
                if (start < total) { flip(); }
            }
            prevBelow = below(block.kind());
        }

        private void placeHeading(int index, ManualBlock block) {
            List<LineBreaker.Line> lines = lines(block);
            if (lines.isEmpty()) {
                anchors.putIfAbsent(block.anchor(), page);
                return;
            }
            int height = lines.size() * PageGeometry.LINE_HEIGHT;
            if (!fresh && !headingFits(index, height)) { flip(); }
            int top = y + gapBefore(ManualBlock.Kind.HEADING);
            ManualPage target = pages.get(page);
            for (int k = 0; k < lines.size(); k++) { target.add(PageItem.line(top + k * PageGeometry.LINE_HEIGHT, lines.get(k).runs(), lines.get(k).sourceSpans(), index, 0, null)); }
            anchors.putIfAbsent(block.anchor(), page);
            y = top + height;
            fresh = false;
            prevBelow = PageGeometry.HEADING_BELOW_PX;
        }

        private boolean headingFits(int index, int height) {
            int end = y + gapBefore(ManualBlock.Kind.HEADING) + height;
            if (end > limit) { return false; }
            if (index + 1 >= blocks.size()) { return true; }
            ManualBlock next = blocks.get(index + 1);
            if (next.kind() == ManualBlock.Kind.WIDGET) {
                int widgetHeight = sizer.height(next.widget(), next.body());
                if (widgetHeight == WidgetSizer.FULL_PAGE || widgetHeight == WidgetSizer.SPREAD) { return true; }
                int widgetTop = end + PageGeometry.gap(PageGeometry.HEADING_BELOW_PX, PageGeometry.WIDGET_ABOVE_PX);
                return WidgetPlacer.place(widgetHeight, page, widgetTop, limit).page == page;
            }
            int keep = Math.min(PageGeometry.HEADING_KEEP_LINES, lines(next).size());
            if (keep == 0) { return true; }
            int gap = PageGeometry.gap(PageGeometry.HEADING_BELOW_PX, above(next.kind()));
            return end + gap + keep * PageGeometry.LINE_HEIGHT <= limit;
        }

        private void placeWidget(int index, ManualBlock block) {
            int heightPx = sizer.height(block.widget(), block.body());
            int top = y + gapBefore(ManualBlock.Kind.WIDGET);
            WidgetPlacer.Placement placed = WidgetPlacer.place(heightPx, page, top, limit);
            ensure(placed.page);
            if (heightPx == WidgetSizer.SPREAD) { ensure(placed.page + 1); }
            if (placed.reserveRightBlank) { pages.get(page + 1).reserveBlank(); }
            pages.get(placed.page).add(PageItem.widget(placed.y, placed.height, index, block.widget(), block.body()));
            if (heightPx == WidgetSizer.FULL_PAGE) {
                page = placed.page;
                y = limit;
            }
            else if (heightPx == WidgetSizer.SPREAD) {
                page = placed.page + 1;
                y = limit;
            }
            else {
                page = placed.page;
                y = placed.y + placed.height;
            }
            fresh = false;
            prevBelow = PageGeometry.WIDGET_BELOW_PX;
        }
    }
}
