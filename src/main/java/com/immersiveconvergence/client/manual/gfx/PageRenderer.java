package com.immersiveconvergence.client.manual.gfx;

import com.immersiveconvergence.api.manual.ICManualWidget;
import com.immersiveconvergence.api.manual.ICManualWidgetType;
import com.immersiveconvergence.api.util.ICLogger;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.view.ManualContext;
import com.immersiveconvergence.client.manual.widget.OpensSpread;
import com.immersiveconvergence.core.manual.layout.ManualPage;
import com.immersiveconvergence.core.manual.layout.PageGeometry;
import com.immersiveconvergence.core.manual.layout.PageItem;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PageRenderer {
    private static final int PLACEHOLDER_COLOR = 0x808080;
    private static final int PAGE_W = PageGeometry.PAGE_WIDTH;
    private static final int WIDE_W = PageGeometry.RIGHT_X - PageGeometry.LEFT_X + PAGE_W;
    private static final int ROW_LIMIT = 6;
    private static final int ROW_H = 9;
    private static final int SEE_GAP = 4;

    private final ManualContext ctx;
    private final SheetPainter painter;
    private final ManualCanvas canvas;
    private final LineDrawer lines;
    private final Map<String, ICManualWidget> widgets = new HashMap<>();
    private final List<LineDrawer.LinkHit> hits = new ArrayList<>();
    private final List<SeeRow> seeRows = new ArrayList<>();
    private final List<LineDrawer.ItemHit> itemHits = new ArrayList<>();
    private final Set<String> failedHooks = new HashSet<>();
    private final List<Slot> slots = new ArrayList<>();
    private final List<Tip> tips = new ArrayList<>();
    private int originX, originY;

    public PageRenderer(ManualContext ctx, SheetPainter painter, ManualCanvas canvas) {
        this.ctx = ctx;
        this.painter = painter;
        this.canvas = canvas;
        this.lines = new LineDrawer(canvas, ctx.font());
    }

    public void draw(LoadedEntry entry, ManualPage page, int px, int py, int mouseX, int mouseY, float partial) {
        hits.clear();
        itemHits.clear();
        seeRows.clear();
        slots.clear();
        tips.clear();
        originX = px;
        originY = py;
        if (page.blankReserved()) { return; }
        for (PageItem item : page.items()) {
            int y = py + item.y();
            if (item.kind() == PageItem.Kind.HEADER) { drawHeader(entry, item, px, y); }
            else if (item.kind() == PageItem.Kind.LINE) { lines.draw(item, px, y, entry.deadLinks(), mouseX, mouseY, hits, itemHits); }
            else { drawWidget(entry, item, px, y, mouseX, mouseY, partial); }
        }
        if (page.filler() == ManualPage.Filler.SEE_ALSO) { drawSeeAlso(entry, page, px, py, mouseX, mouseY); }
        else if (page.filler() == ManualPage.Filler.DECORATION) { painter.blit(ManualTextures.PAGE_FILLER_ART, px, py + 20); }
        if (page.seeRowY() >= 0) { drawSeeRow(entry, px, py + page.seeRowY(), mouseX, mouseY); }
    }

    private void drawSeeRow(LoadedEntry entry, int x, int y, int mouseX, int mouseY) {
        List<String> see = ctx.book().seeAlso(entry.id());
        List<String> used = ctx.book().usedIn(entry.id());
        int lineY = y;
        if (!see.isEmpty()) {
            drawSeeLine("manual.ui.seealso", see, x, lineY, mouseX, mouseY);
            lineY += PageGeometry.LINE_HEIGHT;
        }
        if (!used.isEmpty()) { drawSeeLine("manual.ui.usedin", used, x, lineY, mouseX, mouseY); }
    }

    private void drawSeeLine(String key, List<String> ids, int x, int y, int mouseX, int mouseY) {
        String label = I18n.format(key);
        canvas.drawString(label, x, y, ManualColors.DIM);
        int cursor = x + canvas.stringWidth(label) + SEE_GAP;
        int limit = x + PAGE_W;
        int ellipsis = canvas.stringWidth("...");
        for (int i = 0; i < ids.size(); i++) {
            LoadedEntry target = ctx.book().entry(ids.get(i));
            if (target == null) { continue; }
            String title = ManualText.entryTitle(target);
            int width = canvas.stringWidth(title);
            boolean more = i < ids.size() - 1;
            if (cursor + width + (more ? SEE_GAP + ellipsis : 0) > limit) {
                if (cursor + ellipsis <= limit) { canvas.drawString("...", cursor, y, ManualColors.DIM); }
                return;
            }
            SeeRow row = new SeeRow(cursor, y, width, ROW_H, target.id());
            boolean hover = mouseX >= row.x && mouseX < row.x + row.w && mouseY >= row.y && mouseY < row.y + row.h;
            canvas.drawString(title, row.x, row.y, hover ? ManualColors.LINK_HOVER : ManualColors.LINK);
            seeRows.add(row);
            cursor += width + SEE_GAP;
        }
    }

    private void drawHeader(LoadedEntry entry, PageItem item, int x, int y) {
        painter.nineSlice(ManualTextures.ENTRY_TITLE_HEADER, x, y, PAGE_W, PageGeometry.TITLE_BOX_H);
        String title = item.title() == null ? "" : item.title();
        String subtitle = item.subtitle();
        boolean hasSubtitle = subtitle != null && !subtitle.isEmpty();
        int titleY = hasSubtitle ? y + 4 : y + (PageGeometry.TITLE_BOX_H - canvas.fontHeight()) / 2;
        canvas.drawFittedCentered("§l" + title, x + PAGE_W / 2, titleY, PAGE_W - 8, ManualColors.TEXT);
        if (hasSubtitle) { canvas.drawFittedCentered(subtitle, x + PAGE_W / 2, y + 13, PAGE_W - 8, ManualColors.DIM); }
        painter.blit(ManualTextures.TITLE_SEPARATOR, x + (PAGE_W - ManualTextures.TITLE_SEPARATOR.w) / 2, y + PageGeometry.TITLE_BOX_H);
        if (!entry.enabled()) {
            painter.blit(ManualTextures.STATUS_DISABLED, x + 105, y + 2);
            tips.add(new Tip(x + 105, y + 2, 9, 9, I18n.format("manual.ui.entry.disabled")));
        }
        if (entry.stale()) {
            painter.blit(ManualTextures.STATUS_STALE, x + 95, y + 2);
            tips.add(new Tip(x + 95, y + 2, 9, 9, I18n.format("manual.ui.entry.stale")));
        }
    }

    private void drawWidget(LoadedEntry entry, PageItem item, int x, int y, int mouseX, int mouseY, float partial) {
        String typeId = item.syntax().typeId();
        String key = entry.id() + "#" + item.blockIndex();
        ICManualWidget widget = widget(key, typeId, item);
        int width = item.syntax().flag("wide") ? WIDE_W : PAGE_W;
        boolean drawn = false;
        if (widget != null) {
            canvas.reset();
            canvas.pushScissor(x, y, width, item.height());
            try {
                widget.render(canvas, x, y, mouseX, mouseY, partial);
                drawn = true;
            }
            catch (RuntimeException e) {
                widgets.put(key, null);
                ICLogger.error("Manual widget " + typeId + " in " + key + " failed to render: " + e);
            }
            finally {
                canvas.popScissor();
                canvas.reset();
            }
        }
        if (drawn) { slots.add(new Slot(key, item.y(), width, item.height(), widget)); }
        else {
            painter.nineSlice(ManualTextures.IMAGE_FRAME, x, y, PAGE_W, item.height());
            canvas.drawCentered(typeId, x + PAGE_W / 2, y + (item.height() - canvas.fontHeight()) / 2, PLACEHOLDER_COLOR);
            tips.add(new Tip(x, y, PAGE_W, item.height(), I18n.format("manual.ui.widget.missing", typeId)));
        }
    }

    private ICManualWidget widget(String key, String typeId, PageItem item) {
        if (!widgets.containsKey(key)) {
            ICManualWidget instance = null;
            ICManualWidgetType type = ManualRegistry.get().widgetType(typeId);
            if (type != null) {
                try {
                    instance = type.parse(item.syntax().rawArgs(), item.body());
                    instance.height(ctx.layout());
                }
                catch (RuntimeException e) { ICLogger.error("Manual widget " + typeId + " in " + key + " failed to parse: " + e); }
            }
            widgets.put(key, instance);
        }
        return widgets.get(key);
    }

    private List<LoadedEntry> rows(List<String> ids) {
        List<LoadedEntry> found = new ArrayList<>();
        for (String id : ids) {
            LoadedEntry target = ctx.book().entry(id);
            if (target != null && found.size() < ROW_LIMIT) { found.add(target); }
        }
        return found;
    }

    private void drawSeeAlso(LoadedEntry entry, ManualPage page, int px, int py, int mouseX, int mouseY) {
        List<LoadedEntry> see = rows(ctx.book().seeAlso(entry.id()));
        List<LoadedEntry> used = rows(ctx.book().usedIn(entry.id()));
        if (see.isEmpty() && used.isEmpty()) { return; }
        int top = page.items().isEmpty() ? py + PageGeometry.TOP_Y : py + page.usedHeight() + PageGeometry.WIDGET_ABOVE_PX;
        int height = 7 + block(see) + block(used);
        painter.nineSlice(ManualTextures.IMAGE_FRAME, px, top, PAGE_W, height);
        int y = top + 5;
        y = drawList("manual.ui.seealso", see, px + 5, y, mouseX, mouseY);
        drawList("manual.ui.usedin", used, px + 5, y, mouseX, mouseY);
    }

    private static int block(List<LoadedEntry> list) { return list.isEmpty() ? 0 : 13 + list.size() * ROW_H; }

    private int drawList(String key, List<LoadedEntry> list, int x, int y, int mouseX, int mouseY) {
        if (list.isEmpty()) { return y; }
        canvas.drawString(I18n.format(key), x, y, ManualColors.DIM);
        int cy = y + 10;
        for (LoadedEntry target : list) {
            SeeRow row = new SeeRow(x, cy, PAGE_W - 10, ROW_H, target.id());
            boolean hover = mouseX >= row.x && mouseX < row.x + row.w && mouseY >= row.y && mouseY < row.y + row.h;
            canvas.drawString(canvas.trim(ManualText.entryTitle(target), row.w), row.x, row.y, hover ? ManualColors.LINK_HOVER : ManualColors.LINK);
            seeRows.add(row);
            cy += ROW_H;
        }
        return cy + 3;
    }

    public List<LineDrawer.LinkHit> hits() { return hits; }

    public List<SeeRow> seeRows() { return seeRows; }

    private Slot slotAt(int px, int py, int mouseX, int mouseY) {
        for (Slot slot : slots) {
            if (mouseX >= px && mouseX < px + slot.w && mouseY >= py + slot.y && mouseY < py + slot.y + slot.h) { return slot; }
        }
        return null;
    }

    private void hookFailed(Slot slot, String hook, RuntimeException e) {
        if (failedHooks.add(slot.key + "/" + hook)) { ICLogger.error("Manual widget " + slot.key + " failed in " + hook + ": " + e); }
    }

    public boolean mouseClicked(int px, int py, int mouseX, int mouseY, int button) {
        Slot slot = slotAt(px, py, mouseX, mouseY);
        if (slot == null) { return false; }
        if (button == 0 && slot.widget instanceof OpensSpread) {
            SpreadRef target = ((OpensSpread) slot.widget).spreadAt(px, py + slot.y, mouseX, mouseY);
            if (target != null) {
                ctx.open(target);
                return true;
            }
        }
        return slot.widget.mouseClicked(px, py + slot.y, mouseX, mouseY, button);
    }

    public void mouseDragged(int px, int py, int mouseX, int mouseY, int button, int dx, int dy) {
        Slot slot = slotAt(px, py, mouseX, mouseY);
        if (slot == null) { return; }
        try { slot.widget.mouseDragged(px, py + slot.y, mouseX, mouseY, button, dx, dy); }
        catch (RuntimeException e) { hookFailed(slot, "mouseDragged", e); }
    }

    public void mouseReleased(int px, int py, int mouseX, int mouseY, int button) {
        Slot slot = slotAt(px, py, mouseX, mouseY);
        if (slot == null) { return; }
        try { slot.widget.mouseReleased(px, py + slot.y, mouseX, mouseY, button); }
        catch (RuntimeException e) { hookFailed(slot, "mouseReleased", e); }
    }

    public boolean mouseScrolled(int px, int py, int mouseX, int mouseY, int delta) {
        Slot slot = slotAt(px, py, mouseX, mouseY);
        if (slot == null) { return false; }
        try { return slot.widget.mouseScrolled(px, py + slot.y, mouseX, mouseY, delta); }
        catch (RuntimeException e) {
            hookFailed(slot, "mouseScrolled", e);
            return false;
        }
    }

    public List<String> tooltipAt(int mouseX, int mouseY) {
        for (Tip tip : tips) {
            if (mouseX >= tip.x && mouseX < tip.x + tip.w && mouseY >= tip.y && mouseY < tip.y + tip.h) { return Collections.singletonList(tip.text); }
        }
        for (Slot slot : slots) {
            int y = originY + slot.y;
            if (mouseX >= originX && mouseX < originX + slot.w && mouseY >= y && mouseY < y + slot.h) { return slot.widget.tooltip(originX, y, mouseX, mouseY); }
        }
        for (LineDrawer.ItemHit hit : itemHits) {
            if (hit.contains(mouseX, mouseY)) { return hit.stack.getTooltip(Minecraft.getMinecraft().player, ITooltipFlag.TooltipFlags.NORMAL); }
        }
        return Collections.emptyList();
    }

    private static final class Slot {
        final String key;
        final int y, w, h;
        final ICManualWidget widget;

        Slot(String key, int y, int w, int h, ICManualWidget widget) {
            this.key = key;
            this.y = y;
            this.w = w;
            this.h = h;
            this.widget = widget;
        }
    }

    private static final class Tip {
        final int x, y, w, h;
        final String text;

        Tip(int x, int y, int w, int h, String text) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.text = text;
        }
    }

    public static final class SeeRow {
        public final int x, y, w, h;
        public final String entryId;

        public SeeRow(int x, int y, int w, int h, String entryId) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.entryId = entryId;
        }
    }
}
