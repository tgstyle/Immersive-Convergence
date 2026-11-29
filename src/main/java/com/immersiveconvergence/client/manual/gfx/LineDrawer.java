package com.immersiveconvergence.client.manual.gfx;

import com.immersiveconvergence.core.manual.format.LinkTarget;
import com.immersiveconvergence.core.manual.layout.PageItem;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;

import java.util.List;
import java.util.Set;

public final class LineDrawer {
    private static final int MARKER_GAP = 2;
    private static final float ICON_SCALE = 0.5f;

    private final ManualCanvas canvas;
    private final FontRenderer font;
    private final RunDrawer runs;

    public LineDrawer(ManualCanvas canvas, FontRenderer font) {
        this.canvas = canvas;
        this.font = font;
        this.runs = new RunDrawer(canvas);
    }

    public void draw(PageItem line, int x, int y, Set<Long> deadLinks, int mouseX, int mouseY, List<LinkHit> hits) {
        draw(line, x, y, deadLinks, mouseX, mouseY, hits, null);
    }

    public void draw(PageItem line, int x, int y, Set<Long> deadLinks, int mouseX, int mouseY, List<LinkHit> hits, List<ItemHit> itemHits) {
        int cursor = x + line.indent();
        if (line.marker() != null) { canvas.drawString(line.marker(), cursor - font.getStringWidth(line.marker()) - MARKER_GAP, y, ManualColors.TEXT); }
        runs.draw(line.runs(), line.sourceSpans(), line.blockIndex(), cursor, y, deadLinks, mouseX, mouseY, hits, itemHits, (stack, iconX, iconY) -> canvas.drawItemScaled(stack, iconX, iconY, ICON_SCALE));
    }

    public static final class ItemHit {
        public final int x, y, w, h;
        public final ItemStack stack;

        public ItemHit(int x, int y, int w, int h, ItemStack stack) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.stack = stack;
        }

        public boolean contains(int mx, int my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    public static final class LinkHit {
        public final int x, y, w, h;
        public final LinkTarget target;
        public final boolean dead;

        public LinkHit(int x, int y, int w, int h, LinkTarget target, boolean dead) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.target = target;
            this.dead = dead;
        }

        public boolean contains(int mx, int my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }
}
