package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.LineDrawer;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.PageRenderer;
import com.immersiveconvergence.core.manual.layout.ManualPage;
import com.immersiveconvergence.core.manual.layout.PageGeometry;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;

public final class EntryView implements SpreadView {
    private final ManualContext ctx;
    private final LoadedEntry entry;
    private int spread;
    private PageRenderer left;
    private PageRenderer right;

    public EntryView(ManualContext ctx, LoadedEntry entry, int spread) {
        this.ctx = ctx;
        this.entry = entry;
        setSpread(spread);
    }

    public LoadedEntry entry() { return entry; }

    @Override
    public SpreadRef ref() { return SpreadRef.entry(entry.id(), spread); }

    @Override
    public int spreadCount() { return Math.max(1, entry.pages().spreadCount()); }

    @Override
    public int spread() { return spread; }

    @Override
    public void setSpread(int spread) { this.spread = Math.clamp(spread, 0, Math.max(0, spreadCount() - 1)); }

    @Override
    public boolean showsPageArrows() { return true; }

    @Override
    public String title() { return ManualText.entryTitle(entry); }

    @Override
    public void draw(ManualCanvas canvas, int sx, int sy, int mouseX, int mouseY, float partial) {
        if (left == null) {
            left = new PageRenderer(ctx, ctx.painter(), canvas);
            right = new PageRenderer(ctx, ctx.painter(), canvas);
        }
        List<ManualPage> pages = entry.pages().pages();
        int index = spread * 2;
        if (index + 1 >= pages.size()) { return; }
        left.draw(entry, pages.get(index), sx + PageGeometry.LEFT_X, sy + PageGeometry.TOP_Y, mouseX, mouseY, partial);
        right.draw(entry, pages.get(index + 1), sx + PageGeometry.RIGHT_X, sy + PageGeometry.TOP_Y, mouseX, mouseY, partial);
    }

    @Override
    public boolean mouseClicked(int sx, int sy, double mouseX, double mouseY, int button) {
        if (left == null) { return false; }
        int mx = (int) Math.floor(mouseX);
        int my = (int) Math.floor(mouseY);
        if (button == 0) {
            LineDrawer.LinkHit hit = linkAt(mx, my);
            if (hit != null) {
                if (!hit.dead()) { ctx.openLink(entry.id(), hit.target()); }
                return true;
            }
            PageRenderer.SeeRow row = seeRowAt(left, mx, my);
            if (row == null) { row = seeRowAt(right, mx, my); }
            if (row != null) {
                ctx.open(SpreadRef.entry(row.entryId(), 0));
                return true;
            }
        }
        int y = sy + PageGeometry.TOP_Y;
        return left.mouseClicked(sx + PageGeometry.LEFT_X, y, mx, my, button) || right.mouseClicked(sx + PageGeometry.RIGHT_X, y, mx, my, button);
    }

    @Override
    public void mouseDragged(int sx, int sy, double mouseX, double mouseY, int button, double dx, double dy) {
        if (left == null) { return; }
        int y = sy + PageGeometry.TOP_Y;
        int mx = (int) Math.floor(mouseX);
        int my = (int) Math.floor(mouseY);
        left.mouseDragged(sx + PageGeometry.LEFT_X, y, mx, my, button, (int) dx, (int) dy);
        right.mouseDragged(sx + PageGeometry.RIGHT_X, y, mx, my, button, (int) dx, (int) dy);
    }

    @Override
    public void mouseReleased(int sx, int sy, double mouseX, double mouseY, int button) {
        if (left == null) { return; }
        int y = sy + PageGeometry.TOP_Y;
        int mx = (int) Math.floor(mouseX);
        int my = (int) Math.floor(mouseY);
        left.mouseReleased(sx + PageGeometry.LEFT_X, y, mx, my, button);
        right.mouseReleased(sx + PageGeometry.RIGHT_X, y, mx, my, button);
    }

    @Override
    public boolean mouseScrolled(int sx, int sy, double mouseX, double mouseY, double delta) {
        if (left == null) { return false; }
        int y = sy + PageGeometry.TOP_Y;
        int mx = (int) Math.floor(mouseX);
        int my = (int) Math.floor(mouseY);
        int step = (int) Math.signum(delta);
        return left.mouseScrolled(sx + PageGeometry.LEFT_X, y, mx, my, step) || right.mouseScrolled(sx + PageGeometry.RIGHT_X, y, mx, my, step);
    }

    @Override
    public List<String> tooltip(int sx, int sy, int mouseX, int mouseY) {
        if (left == null) { return Collections.emptyList(); }
        LineDrawer.LinkHit hit = linkAt(mouseX, mouseY);
        if (hit != null) {
            if (hit.dead()) { return Collections.singletonList(I18n.get("manual.ui.link.dead")); }
            return Collections.singletonList(linkTitle(hit));
        }
        List<String> tip = left.tooltipAt(mouseX, mouseY);
        return tip.isEmpty() ? right.tooltipAt(mouseX, mouseY) : tip;
    }

    @Override
    public ItemStack itemTooltip(int mouseX, int mouseY) {
        if (left == null) { return ItemStack.EMPTY; }
        ItemStack stack = left.itemTooltipAt(mouseX, mouseY);
        return stack.isEmpty() ? right.itemTooltipAt(mouseX, mouseY) : stack;
    }

    private String linkTitle(LineDrawer.LinkHit hit) {
        if (hit.target().sameEntry()) { return ManualText.entryTitle(entry); }
        LoadedEntry target = ctx.book().entry(hit.target().entry());
        return target == null ? hit.target().toString() : ManualText.entryTitle(target);
    }

    private LineDrawer.LinkHit linkAt(int mouseX, int mouseY) {
        LineDrawer.LinkHit hit = linkIn(left, mouseX, mouseY);
        return hit != null ? hit : linkIn(right, mouseX, mouseY);
    }

    private static LineDrawer.LinkHit linkIn(PageRenderer renderer, int mouseX, int mouseY) {
        for (LineDrawer.LinkHit hit : renderer.hits()) {
            if (hit.contains(mouseX, mouseY)) { return hit; }
        }
        return null;
    }

    private static PageRenderer.SeeRow seeRowAt(PageRenderer renderer, int mouseX, int mouseY) {
        for (PageRenderer.SeeRow row : renderer.seeRows()) {
            if (mouseX >= row.x() && mouseX < row.x() + row.w() && mouseY >= row.y() && mouseY < row.y() + row.h()) { return row; }
        }
        return null;
    }
}
