package com.immersiveconvergence.client.manual.view;

import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.client.manual.ManualSession;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedBook;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;

import net.minecraft.client.resources.language.I18n;

import java.util.ArrayList;
import java.util.List;

public final class HistoryView implements SpreadView {
    private final ManualContext ctx;
    private final RowList list;
    private int spread;

    public HistoryView(ManualContext ctx, int spread) {
        this.ctx = ctx;
        LoadedBook book = ctx.book();
        List<RowList.Row> rows = new ArrayList<>();
        for (SpreadRef ref : ManualSession.of(book.book().id()).history().log()) {
            RowList.Row row = rowOf(book, ref);
            if (row != null) { rows.add(row); }
        }
        this.list = new RowList(ctx, rows, 9, "manual.ui.nohistory");
        setSpread(spread);
    }

    @Override
    public SpreadRef ref() { return SpreadRef.history(spread); }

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
    public String title() { return I18n.get("manual.ui.title.history"); }

    private static RowList.Row rowOf(LoadedBook book, SpreadRef ref) {
        return switch (ref.kind()) {
            case LANDING -> new RowList.Row(LandingView.bookTitle(book.book()), null, ref);
            case INDEX -> new RowList.Row(I18n.get("manual.ui.title.index"), null, ref);
            case CATEGORY -> hasCategory(book, ref.id()) ? new RowList.Row(ManualText.categoryName(book.book().id(), ref.id()), null, ref) : null;
            case ENTRY -> entryRow(book, ref);
            default -> null;
        };
    }

    private static RowList.Row entryRow(LoadedBook book, SpreadRef ref) {
        LoadedEntry entry = book.entry(ref.id());
        return entry == null || !hasCategory(book, entry.categoryId()) ? null : new RowList.Row(ManualText.entryTitle(entry), entry.document().frontMatter().icon(), ref);
    }

    private static boolean hasCategory(LoadedBook book, String categoryId) {
        for (ICManualCategory category : book.categories()) {
            if (category.id().equals(categoryId)) { return true; }
        }
        return false;
    }
}
