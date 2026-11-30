package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.api.manual.ICManualMaterial;
import com.immersiveconvergence.client.manual.CodeEntryDocuments;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.widget.multiblock.MaterialList;
import com.immersiveconvergence.core.manual.layout.PageGeometry;
import com.immersiveconvergence.core.manual.nav.RowPager;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.ManualRecipes;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

public final class RowList {
    private static final int LEFT_X = PageGeometry.LEFT_X, RIGHT_X = PageGeometry.RIGHT_X, TOP_Y = 33, PAGE_H = 135, ROW_W = 116, TEXT_X = 11, TEXT_W = 104;
    private static final int CONTEXT_W = 24;
    public static final int FOOTER_H = 9;
    public static final int FOOT_Y = TOP_Y + PAGE_H - FOOTER_H + 3;

    public static final class Row {
        public final SpreadRef target;
        public String sublabel;
        public String tooltip;
        private final String label;
        private final String iconItem;
        private final ICManualMaterial material;
        private int hitStart, hitEnd;
        private boolean labelTrimmed;

        public Row(String label, String iconItem, SpreadRef target) {
            this.label = label;
            this.iconItem = iconItem;
            this.target = target;
            this.material = null;
        }

        public Row(ICManualMaterial material) {
            this.label = null;
            this.iconItem = null;
            this.target = null;
            this.material = material;
        }

        private String text() { return material == null ? label : material.count() + "x " + MaterialList.current(material).getHoverName().getString(); }

        private ItemStack icon() { return material == null ? ManualRecipes.icon(iconItem, CodeEntryDocuments::registries) : MaterialList.current(material); }

        private String tip() { return material == null ? tooltip : MaterialList.current(material).getHoverName().getString(); }

        public Row sub(String s) {
            sublabel = s;
            return this;
        }

        public Row hit(int start, int end) {
            hitStart = start;
            hitEnd = end;
            return this;
        }
    }

    private final ManualContext ctx;
    private final List<Row> rows;
    private final int rowHeight;
    private final String emptyKey;
    private final RowPager pager;

    public RowList(ManualContext ctx, List<Row> rows, int rowHeight) { this(ctx, rows, rowHeight, "manual.ui.noresults"); }

    public RowList(ManualContext ctx, List<Row> rows, int rowHeight, String emptyKey) { this(ctx, rows, rowHeight, emptyKey, 0); }

    public RowList(ManualContext ctx, List<Row> rows, int rowHeight, String emptyKey, int footerH) {
        this.ctx = ctx;
        this.rows = rows;
        this.rowHeight = rowHeight;
        this.emptyKey = emptyKey;
        this.pager = new RowPager(rows.size(), (PAGE_H - footerH) / rowHeight);
    }

    public int spreadCount() { return pager.spreadCount(); }

    public void draw(ManualCanvas c, int sx, int sy, int spread, int mouseX, int mouseY) {
        if (rows.isEmpty()) {
            c.drawString(I18n.get(emptyKey), sx + LEFT_X, sy + TOP_Y, ManualColors.DIM);
            return;
        }
        int hovered = rowAt(sx, sy, spread, mouseX, mouseY);
        for (int side = 0; side < 2; side++) {
            int page = spread * 2 + side;
            int x = sx + (side == 0 ? LEFT_X : RIGHT_X);
            int first = pager.firstRow(page);
            int count = pager.rowCount(page);
            for (int i = 0; i < count; i++) {
                drawRow(c, rows.get(first + i), x, sy + TOP_Y + i * rowHeight, first + i == hovered);
            }
        }
    }

    public SpreadRef click(int sx, int sy, int spread, double mouseX, double mouseY) {
        int index = rowAt(sx, sy, spread, mouseX, mouseY);
        return index < 0 ? null : rows.get(index).target;
    }

    public List<String> tooltip(int sx, int sy, int spread, int mouseX, int mouseY) {
        int index = rowAt(sx, sy, spread, mouseX, mouseY);
        if (index < 0) { return Collections.emptyList(); }
        Row row = rows.get(index);
        String tip = row.tip();
        if (tip != null) { return Collections.singletonList(tip); }
        return row.labelTrimmed ? Collections.singletonList(row.text()) : Collections.emptyList();
    }

    private int rowAt(int sx, int sy, int spread, double mouseX, double mouseY) {
        int localY = (int) Math.floor(mouseY - sy - TOP_Y);
        if (localY < 0 || localY >= pager.rowsPerPage() * rowHeight) { return -1; }
        for (int side = 0; side < 2; side++) {
            int localX = (int) Math.floor(mouseX - sx - (side == 0 ? LEFT_X : RIGHT_X));
            if (localX < 0 || localX >= ROW_W) { continue; }
            int page = spread * 2 + side;
            int line = localY / rowHeight;
            return line < pager.rowCount(page) ? pager.firstRow(page) + line : -1;
        }
        return -1;
    }

    private void drawRow(ManualCanvas c, Row row, int x, int y, boolean hovered) {
        if (hovered) {
            for (int bar = 0; bar < rowHeight; bar += 9) { ctx.painter().blit(ManualTextures.ROW_HOVER, x, y + bar); }
        }
        drawIcon(c, row.icon(), x + 1, y + 1);
        row.labelTrimmed = c.drawFitted(row.text(), x + TEXT_X, y + 1, TEXT_W, ManualColors.TEXT);
        if (row.sublabel != null && rowHeight > 9) { drawSublabel(c, row, x + TEXT_X, y + 10); }
    }

    private static void drawIcon(ManualCanvas c, ItemStack stack, int x, int y) {
        if (!stack.isEmpty()) { c.drawItemScaled(stack, x, y, 0.5F); }
    }

    private static void drawSublabel(ManualCanvas c, Row row, int x, int y) {
        String full = row.sublabel;
        int hitStart = Math.clamp(row.hitStart, 0, full.length());
        int hitEnd = Math.clamp(row.hitEnd, hitStart, full.length());
        int from = hitStart;
        while (from > 0 && c.stringWidth(full.substring(from - 1, hitStart)) <= CONTEXT_W) { from--; }
        String lead = from > 0 && c.stringWidth(full) > TEXT_W ? "..." : "";
        if (lead.isEmpty()) { from = 0; }
        String text = c.trim(lead + full.substring(from), TEXT_W - (hitEnd - hitStart));
        int shift = lead.length() - from;
        int start = Math.clamp(hitStart + shift, 0, text.length());
        int end = Math.clamp(hitEnd + shift, start, text.length());
        if (start == end) {
            c.drawString(text, x, y, ManualColors.DIM);
            return;
        }
        String before = text.substring(0, start);
        String hit = "§l" + text.substring(start, end);
        c.drawString(before, x, y, ManualColors.DIM);
        int hitX = x + c.stringWidth(before);
        c.drawString(hit, hitX, y, ManualColors.HIGHLIGHT);
        c.drawString(text.substring(end), hitX + c.stringWidth(hit), y, ManualColors.DIM);
    }
}
