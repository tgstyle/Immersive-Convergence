package com.immersiveconvergence.client.manual;

import com.immersiveconvergence.api.manual.ICManualWidgetType;
import com.immersiveconvergence.core.manual.format.ManualBlock;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;
import com.immersiveconvergence.core.manual.registry.LoadedBook;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;
import com.immersiveconvergence.core.manual.registry.ManualRegistry;
import com.immersiveconvergence.core.manual.search.SearchIndex;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BookSearch {
    private static final Map<String, BookSearch> CACHE = new HashMap<>();

    private final LoadedBook book;
    private final String language;
    private SearchIndex index;

    private BookSearch(LoadedBook book, String language) {
        this.book = book;
        this.language = language;
    }

    public static synchronized BookSearch of(LoadedBook book, String language) {
        String bookId = book.book().id();
        String key = bookId + "\n" + language;
        BookSearch cached = CACHE.get(key);
        if (cached == null || cached.book != book || ManualRegistry.get().dirty(bookId)) {
            cached = new BookSearch(book, language);
            CACHE.put(key, cached);
        }
        return cached;
    }

    public List<SearchIndex.SearchHit> search(String query, int limit) {
        if (query == null || query.trim().isEmpty()) { return Collections.emptyList(); }
        return built().search(query, limit);
    }

    public LoadedEntry entry(SearchIndex.SearchHit hit) { return book.entry(hit.entryId()); }

    private static String widgetText(ManualBlock block) {
        WidgetSyntax widget = block.widget();
        ICManualWidgetType type = widget == null ? null : ManualRegistry.get().widgetType(widget.typeId());
        if (type == null) { return ""; }
        try { return type.parse(widget.rawArgs(), block.body()).searchText(); }
        catch (RuntimeException e) { return ""; }
    }

    private synchronized SearchIndex built() {
        if (index == null) {
            SearchIndex built = new SearchIndex();
            for (LoadedEntry entry : book.entries()) {
                if (entry.enabled()) { built.add(entry.id(), entry.document(language), ManualText::itemName, BookSearch::widgetText); }
            }
            index = built;
        }
        return index;
    }
}
