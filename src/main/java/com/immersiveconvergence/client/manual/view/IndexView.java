package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;
import com.immersiveconvergence.core.manual.search.SearchIndex;

import net.minecraft.client.resources.language.I18n;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class IndexView implements SpreadView {
    private final ManualContext ctx;
    private final List<LoadedEntry> entries = new ArrayList<>();
    private RowList list;
    private int spread;

    public IndexView(ManualContext ctx, String filter, int spread) {
        this.ctx = ctx;
        for (LoadedEntry entry : ctx.book().entries()) {
            if (entry.enabled()) { entries.add(entry); }
        }
        entries.sort(Comparator.comparing((LoadedEntry entry) -> SearchIndex.foldKey(ManualText.entryTitle(entry))).thenComparing(LoadedEntry::id));
        filter(filter);
        setSpread(spread);
    }

    @Override
    public SpreadRef ref() { return SpreadRef.index(spread); }

    @Override
    public int spreadCount() { return list.spreadCount(); }

    @Override
    public int spread() { return spread; }

    @Override
    public void setSpread(int spread) { this.spread = Math.clamp(spread, 0, Math.max(0, spreadCount() - 1)); }

    @Override
    public boolean showsPageArrows() { return spreadCount() > 1; }

    @Override
    public boolean wantsLiveSearch() { return false; }

    @Override
    public void onSearch(String query) {
        filter(query);
        spread = 0;
    }

    @Override
    public void draw(ManualCanvas canvas, int sx, int sy, int mouseX, int mouseY, float partial) { list.draw(canvas, sx, sy, spread, mouseX, mouseY); }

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
    public String title() { return I18n.get("manual.ui.title.index"); }

    private void filter(String query) {
        String key = query == null ? "" : SearchIndex.foldKey(query);
        List<RowList.Row> rows = new ArrayList<>();
        for (LoadedEntry entry : entries) {
            String title = ManualText.entryTitle(entry);
            if (SearchIndex.foldKey(title).contains(key)) { rows.add(new RowList.Row(title, entry.document().frontMatter().icon(), SpreadRef.entry(entry.id(), 0))); }
        }
        list = new RowList(ctx, rows, 9);
    }
}
