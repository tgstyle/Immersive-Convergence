package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.ManualColors;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;
import com.immersiveconvergence.core.manual.search.SearchIndex;

import net.minecraft.client.resources.language.I18n;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class CategoryView implements SpreadView {

    private final ManualContext ctx;
    private final String categoryId;
    private final RowList list;
    private final int entryCount;
    private int spread;

    public CategoryView(ManualContext ctx, String categoryId, int spread) {
        this.ctx = ctx;
        this.categoryId = categoryId;
        List<LoadedEntry> entries = new ArrayList<>();
        for (LoadedEntry entry : ctx.book().entriesOf(categoryId)) {
            if (entry.enabled()) { entries.add(entry); }
        }
        entries.sort(Comparator.comparingInt(LoadedEntry::order).thenComparing(entry -> SearchIndex.foldKey(ManualText.entryTitle(entry))));
        List<RowList.Row> rows = new ArrayList<>();
        for (LoadedEntry entry : entries) {
            rows.add(new RowList.Row(ManualText.entryTitle(entry), entry.document().frontMatter().icon(), SpreadRef.entry(entry.id(), 0)));
        }
        this.list = new RowList(ctx, rows, 9, "manual.ui.noresults", RowList.FOOTER_H);
        this.entryCount = rows.size();
        setSpread(spread);
    }

    @Override
    public SpreadRef ref() { return SpreadRef.category(categoryId, spread); }

    @Override
    public int spreadCount() { return list.spreadCount(); }

    @Override
    public int spread() { return spread; }

    @Override
    public void setSpread(int spread) { this.spread = Math.clamp(spread, 0, Math.max(0, spreadCount() - 1)); }

    @Override
    public boolean showsPageArrows() { return spreadCount() > 1; }

    @Override
    public void draw(ManualCanvas canvas, int sx, int sy, int mouseX, int mouseY, float partial) {
        list.draw(canvas, sx, sy, spread, mouseX, mouseY);
        canvas.drawString(I18n.get("manual.ui.entries", entryCount), sx + 15, sy + RowList.FOOT_Y, ManualColors.DIM);
    }

    @Override
    public boolean mouseClicked(int sx, int sy, double mouseX, double mouseY, int button) {
        if (button != 0) { return false; }
        SpreadRef target = list.click(sx, sy, spread, mouseX, mouseY);
        if (target == null) { return false; }
        ctx.open(target);
        return true;
    }

    @Override
    public List<String> tooltip(int sx, int sy, int mouseX, int mouseY) { return list.tooltip(sx, sy, spread, mouseX, mouseY); }

    @Override
    public String title() { return ManualText.categoryName(ctx.book().book().id(), categoryId); }
}
