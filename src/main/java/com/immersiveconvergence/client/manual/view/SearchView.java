package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.client.manual.BookSearch;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;
import com.immersiveconvergence.core.manual.search.SearchIndex;

import net.minecraft.client.resources.language.I18n;

import java.util.ArrayList;
import java.util.List;

public final class SearchView implements SpreadView {
    private static final int LIMIT = 28;

    private final ManualContext ctx;
    private final List<SpreadRef> targets = new ArrayList<>();
    private String query;
    private RowList list;
    private int spread;

    public SearchView(ManualContext ctx, String query, int spread) {
        this.ctx = ctx;
        rebuild(query);
        setSpread(spread);
    }

    public SpreadRef firstHit() { return targets.isEmpty() ? null : targets.getFirst(); }

    @Override
    public SpreadRef ref() { return SpreadRef.search(query, spread); }

    @Override
    public int spreadCount() { return list.spreadCount(); }

    @Override
    public int spread() { return spread; }

    @Override
    public void setSpread(int spread) { this.spread = Math.clamp(spread, 0, Math.max(0, spreadCount() - 1)); }

    @Override
    public boolean showsPageArrows() { return spreadCount() > 1; }

    @Override
    public void onSearch(String query) {
        rebuild(query);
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
    public String title() { return I18n.get("manual.ui.title.search"); }

    private void rebuild(String newQuery) {
        query = newQuery == null ? "" : newQuery;
        String bookId = ctx.book().book().id();
        List<RowList.Row> rows = new ArrayList<>();
        targets.clear();
        BookSearch search = BookSearch.of(ctx.book(), ManualText.language());
        for (SearchIndex.SearchHit hit : search.search(query, LIMIT)) {
            LoadedEntry entry = search.entry(hit);
            if (entry == null) { continue; }
            String category = entry.categoryId() == null ? "" : " - " + ManualText.categoryName(bookId, entry.categoryId());
            SpreadRef target = SpreadRef.entry(entry.id(), 0);
            rows.add(new RowList.Row(ManualText.entryTitle(entry) + category, entry.document().frontMatter().icon(), target).sub(hit.snippet()).hit(hit.hitStart(), hit.hitEnd()));
            targets.add(target);
        }
        list = new RowList(ctx, rows, 18);
    }
}
