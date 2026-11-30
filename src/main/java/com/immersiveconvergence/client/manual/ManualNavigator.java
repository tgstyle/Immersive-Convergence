package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.api.manual.client.ICLayout;
import com.immersiveconvergence.api.util.ICLogger;
import com.immersiveconvergence.client.manual.gfx.ManualCanvas;
import com.immersiveconvergence.client.manual.gfx.SheetPainter;
import com.immersiveconvergence.client.manual.view.CategoryView;
import com.immersiveconvergence.client.manual.view.EntryView;
import com.immersiveconvergence.client.manual.view.HistoryView;
import com.immersiveconvergence.client.manual.view.IndexView;
import com.immersiveconvergence.client.manual.view.LandingView;
import com.immersiveconvergence.client.manual.view.ManualContext;
import com.immersiveconvergence.client.manual.view.MaterialsView;
import com.immersiveconvergence.client.manual.view.SearchView;
import com.immersiveconvergence.client.manual.view.SpreadView;
import com.immersiveconvergence.core.manual.format.LinkTarget;
import com.immersiveconvergence.core.manual.nav.SpreadHistory;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedBook;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;

public final class ManualNavigator implements ManualContext {
    private final LoadedBook book;
    private final ManualSession session;
    private final FontRenderer font;
    private final SheetPainter painter;
    private final SpreadHistory history;
    private SpreadView view;
    private boolean failureLogged;

    public ManualNavigator(LoadedBook book, ManualSession session, FontRenderer font, SheetPainter painter) {
        this.book = book;
        this.session = session;
        this.font = font;
        this.painter = painter;
        this.history = session.history();
    }

    public SpreadView view() { return view; }

    public void start(String entryId, String anchor) {
        if (entryId != null) { openAt(entryId, anchor); }
        else if (history.log().isEmpty()) { open(SpreadRef.landing()); }
        else { show(history.current()); }
    }

    public void drawView(ManualCanvas canvas, int sx, int sy, int mouseX, int mouseY, float partial) {
        try { view.draw(canvas, sx, sy, mouseX, mouseY, partial); }
        catch (RuntimeException e) { fail(e); }
    }

    public void clickView(int sx, int sy, int mouseX, int mouseY, int button) {
        try { view.mouseClicked(sx, sy, mouseX, mouseY, button); }
        catch (RuntimeException e) { fail(e); }
    }

    @Override public LoadedBook book() { return book; }

    @Override public ICLayout layout() { return ManualClientLoader.layout(); }

    @Override public FontRenderer font() { return font; }

    @Override public SheetPainter painter() { return painter; }

    @Override public void open(SpreadRef ref) {
        show(ref);
        history.visit(view.ref());
    }

    public void openAt(String entryId, String anchor) {
        LoadedEntry entry = book.entry(entryId);
        int spread = anchor == null || entry == null ? 0 : Math.max(0, entry.pages().spreadOfAnchor(anchor));
        open(SpreadRef.entry(entryId, spread));
    }

    @Override public void openLink(String fromEntryId, LinkTarget target) { openAt(target.entry() == null ? fromEntryId : target.entry(), target.anchor()); }

    public void back(boolean toLanding) {
        if (toLanding) { show(history.toLanding()); }
        else if (history.canBack()) { show(history.back()); }
    }

    public void forward() {
        if (history.canForward()) { show(history.forward()); }
    }

    @Override public void turn(int delta) {
        view.setSpread(view.spread() + delta);
        history.replaceCurrent(view.ref());
    }

    @Override public String search() { return session.lastSearch(); }

    @Override public boolean shiftDown() { return GuiScreen.isShiftKeyDown(); }

    public void search(String text) {
        session.lastSearch(text);
        if (!view.wantsLiveSearch()) {
            view.onSearch(text);
            return;
        }
        if (text == null || text.trim().isEmpty()) {
            closeSearch();
            return;
        }
        SpreadRef ref = SpreadRef.search(text, 0);
        if (view instanceof SearchView) {
            show(ref);
            history.replaceCurrent(view.ref());
        }
        else { open(ref); }
    }

    public void searchSubmit(String text) {
        if (text == null || text.trim().isEmpty() || !(view instanceof SearchView)) { return; }
        SpreadRef hit = ((SearchView) view).firstHit();
        if (hit != null) { open(hit); }
    }

    public void closeSearch() {
        if (!(view instanceof SearchView)) { return; }
        if (history.canBack()) { show(history.back()); }
        else { open(SpreadRef.landing()); }
    }

    public String activeCategoryId() {
        if (view instanceof EntryView) { return ((EntryView) view).entry().categoryId(); }
        return view.ref().kind() == SpreadRef.Kind.CATEGORY ? view.ref().id() : null;
    }

    public boolean canBack() { return history.canBack(); }

    public boolean canForward() { return history.canForward(); }

    private void show(SpreadRef ref) {
        try { view = build(ref); }
        catch (RuntimeException e) { fail(e); }
    }

    private SpreadView build(SpreadRef ref) {
        switch (ref.kind()) {
            case CATEGORY:
                return new CategoryView(this, ref.id(), ref.page());
            case INDEX:
                return new IndexView(this, session.lastSearch(), ref.page());
            case ENTRY:
                LoadedEntry entry = book.entry(ref.id());
                return entry == null ? new LandingView(this, 0) : new EntryView(this, entry, ref.page());
            case SEARCH:
                return new SearchView(this, ref.query(), ref.page());
            case HISTORY:
                return new HistoryView(this, ref.page());
            case MATERIALS:
                return new MaterialsView(this, ref.id(), ref.page());
            default:
                return new LandingView(this, ref.page());
        }
    }

    private void fail(RuntimeException e) {
        if (!failureLogged) {
            failureLogged = true;
            ICLogger.error("Manual view failed, showing the landing page: " + e);
        }
        try { view = new LandingView(this, 0); }
        catch (RuntimeException ignored) { return; }
        history.replaceCurrent(SpreadRef.landing());
    }
}
