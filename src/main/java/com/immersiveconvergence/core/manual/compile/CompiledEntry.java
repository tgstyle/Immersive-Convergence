package com.immersiveconvergence.core.manual.compile;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class CompiledEntry {

    private final String id;
    private final String name;
    private final String title;
    private final String category;
    private final List<CompiledPage> pages;
    private final Map<String, Integer> anchorPages;
    private final int order;

    public CompiledEntry(String id, String name, String title, String category, List<CompiledPage> pages, Map<String, Integer> anchorPages, int order) {
        this.id = id;
        this.name = name;
        this.title = title;
        this.category = category;
        this.pages = Collections.unmodifiableList(pages);
        this.anchorPages = Collections.unmodifiableMap(anchorPages);
        this.order = order;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String title() {
        return title;
    }

    public String category() {
        return category;
    }

    public List<CompiledPage> pages() {
        return pages;
    }

    public Map<String, Integer> anchorPages() {
        return anchorPages;
    }

    public int order() {
        return order;
    }

    public CompiledEntry withPages(List<CompiledPage> newPages) {
        return new CompiledEntry(id, name, title, category, newPages, anchorPages, order);
    }
}
