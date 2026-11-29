package com.immersiveconvergence.client.manual.bar;

import com.immersiveconvergence.api.util.ICLogger;
import com.immersiveconvergence.client.manual.ManualText;
import com.immersiveconvergence.client.manual.gfx.ManualTextures;
import com.immersiveconvergence.client.manual.view.ManualContext;
import com.immersiveconvergence.core.manual.format.ManualBlock;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.nav.BookmarkStore;
import com.immersiveconvergence.core.manual.nav.SpreadRef;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;

import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Mouse;

import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class BookmarkRibbon {
    private static final int X = 272;
    private static final int Y = 14;
    private static final int PITCH = 21;
    private static final int RIBBON_W = 13;
    private static final int RIBBON_H = 20;
    private static final int PLUS_W = 13;
    private static final int PLUS_H = 13;

    private final ManualContext ctx;
    private final BookmarkStore store;
    private SpreadRef drawn;

    public BookmarkRibbon(ManualContext ctx, BookmarkStore store) {
        this.ctx = ctx;
        this.store = store;
    }

    public void draw(int sx, int sy, SpreadRef current, int mouseX, int mouseY) {
        drawn = current;
        int count = visible().size();
        for (int i = 0; i < count; i++) {
            boolean hover = inside(mouseX, mouseY, sx + X, sy + Y + PITCH * i, RIBBON_W, RIBBON_H);
            ctx.painter().blitState(ManualTextures.BOOKMARK, hover ? 2 : 1, 3, sx + X, sy + Y + PITCH * i);
        }
        if (plusShown(current)) {
            int y = sy + Y + PITCH * count;
            boolean hover = inside(mouseX, mouseY, sx + X, y, PLUS_W, PLUS_H);
            int state = hover ? (Mouse.isButtonDown(0) ? 2 : 1) : 0;
            ctx.painter().blitState(ManualTextures.BOOKMARK_PLUS, state, 3, sx + X, y);
        }
    }

    public SpreadRef click(int sx, int sy, int mouseX, int mouseY, int button, boolean shift, SpreadRef current) {
        if (button != 0) { return null; }
        List<Integer> shown = visible();
        int slot = ribbonAt(sx, sy, mouseX, mouseY, shown.size());
        if (slot >= 0) {
            int index = shown.get(slot);
            BookmarkStore.Bookmark bookmark = store.all().get(index);
            if (shift) {
                store.remove(index);
                save();
                return null;
            }
            return SpreadRef.entry(bookmark.entryId, spreadOf(bookmark));
        }
        if (plusShown(current) && inside(mouseX, mouseY, sx + X, sy + Y + PITCH * shown.size(), PLUS_W, PLUS_H)) {
            if (store.add(current.id(), anchorOf(current))) { save(); }
        }
        return null;
    }

    public List<String> tooltip(int sx, int sy, int mouseX, int mouseY, boolean shift) {
        List<Integer> shown = visible();
        int slot = ribbonAt(sx, sy, mouseX, mouseY, shown.size());
        if (slot >= 0) {
            BookmarkStore.Bookmark bookmark = store.all().get(shown.get(slot));
            List<String> lines = new ArrayList<>();
            LoadedEntry entry = ctx.book().entry(bookmark.entryId);
            lines.add(ManualText.entryTitle(entry));
            String heading = headingOf(entry, bookmark.anchor);
            if (!heading.isEmpty()) { lines.add(heading); }
            if (!shift) { lines.add(I18n.format("manual.ui.bookmark.remove")); }
            return lines;
        }
        if (plusShown(drawn) && inside(mouseX, mouseY, sx + X, sy + Y + PITCH * shown.size(), PLUS_W, PLUS_H)) {
            return Collections.singletonList(I18n.format("manual.ui.bookmark.add"));
        }
        return Collections.emptyList();
    }

    private static String headingOf(LoadedEntry entry, String anchor) {
        if (anchor == null) { return ""; }
        for (ManualBlock block : entry.document().blocks()) {
            if (block.kind() != ManualBlock.Kind.HEADING || !anchor.equals(block.anchor())) { continue; }
            StringBuilder text = new StringBuilder();
            for (ManualSpan span : block.spans()) {
                if (span.kind() != ManualSpan.Kind.BREAK) { text.append(ManualText.display(span)); }
            }
            return text.toString().trim();
        }
        return "";
    }

    private List<Integer> visible() {
        List<Integer> shown = new ArrayList<>();
        List<BookmarkStore.Bookmark> all = store.all();
        for (int i = 0; i < all.size(); i++) {
            if (ctx.book().entry(all.get(i).entryId) != null) { shown.add(i); }
        }
        return shown;
    }

    private boolean plusShown(SpreadRef current) {
        return current != null && !store.full() && current.kind() == SpreadRef.Kind.ENTRY && ctx.book().entry(current.id()) != null;
    }

    private int ribbonAt(int sx, int sy, int mouseX, int mouseY, int count) {
        for (int i = 0; i < count; i++) {
            if (inside(mouseX, mouseY, sx + X, sy + Y + PITCH * i, RIBBON_W, RIBBON_H)) { return i; }
        }
        return -1;
    }

    private int spreadOf(BookmarkStore.Bookmark bookmark) {
        if (bookmark.anchor == null) { return 0; }
        LoadedEntry entry = ctx.book().entry(bookmark.entryId);
        return Math.max(0, entry.pages().spreadOfAnchor(bookmark.anchor));
    }

    private String anchorOf(SpreadRef current) {
        int firstPage = current.page() * 2;
        String best = null;
        int bestPage = -1;
        for (Map.Entry<String, Integer> anchor : ctx.book().entry(current.id()).pages().anchorPages().entrySet()) {
            int page = anchor.getValue();
            if (page <= firstPage && page > bestPage) {
                best = anchor.getKey();
                bestPage = page;
            }
        }
        return best;
    }

    private void save() {
        try {
            store.save();
        } catch (UncheckedIOException e) {
            ICLogger.error("Could not save manual bookmarks: " + e.getMessage());
        }
    }

    private static boolean inside(int mouseX, int mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
