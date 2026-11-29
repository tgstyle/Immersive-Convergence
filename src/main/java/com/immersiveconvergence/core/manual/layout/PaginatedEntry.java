package com.immersiveconvergence.core.manual.layout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PaginatedEntry {
    private final List<ManualPage> pages;
    private final Map<String, Integer> anchorPages;

    PaginatedEntry(List<ManualPage> pages, Map<String, Integer> anchorPages) {
        if (pages.size() % 2 != 0) { throw new IllegalArgumentException("Paginated entry has an odd page count: " + pages.size()); }
        this.pages = Collections.unmodifiableList(new ArrayList<>(pages));
        this.anchorPages = Collections.unmodifiableMap(new LinkedHashMap<>(anchorPages));
    }

    public List<ManualPage> pages() { return pages; }

    public int spreadCount() { return pages.size() / 2; }

    public int pageOfAnchor(String anchor) {
        Integer page = anchorPages.get(anchor);
        return page == null ? -1 : page;
    }

    public int spreadOfAnchor(String anchor) {
        int page = pageOfAnchor(anchor);
        return page < 0 ? -1 : page / 2;
    }

    public Map<String, Integer> anchorPages() { return anchorPages; }
}
