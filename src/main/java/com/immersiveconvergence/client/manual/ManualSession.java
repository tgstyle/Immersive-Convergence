package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.core.manual.nav.BookmarkStore;
import com.immersiveconvergence.core.manual.nav.SpreadHistory;

import net.minecraftforge.fml.common.Loader;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public final class ManualSession {
    private static final Map<String, ManualSession> SESSIONS = new HashMap<>();

    private final SpreadHistory history = new SpreadHistory();
    private final BookmarkStore bookmarks;
    private String lastSearch = "";

    private ManualSession(String bookId) {
        File file = new File(new File(Loader.instance().getConfigDir(), "immersiveconvergence/manual"), bookId + "-bookmarks.json");
        this.bookmarks = new BookmarkStore(file.toPath());
        this.bookmarks.load();
    }

    public static synchronized ManualSession of(String bookId) {
        ManualSession session = SESSIONS.get(bookId);
        if (session == null) {
            session = new ManualSession(bookId);
            SESSIONS.put(bookId, session);
        }
        return session;
    }

    public static synchronized void resetAll() {
        for (ManualSession session : SESSIONS.values()) {
            session.history.clear();
            session.lastSearch = "";
        }
    }

    public SpreadHistory history() { return history; }

    public BookmarkStore bookmarks() { return bookmarks; }

    public String lastSearch() { return lastSearch; }

    public void lastSearch(String q) { this.lastSearch = q == null ? "" : q; }
}
