package com.immersiveconvergence.core.manual.compile;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public record CompiledEntry(String id, String name, String title, String subtitle, String category, List<CompiledPage> pages, Map<String, Integer> anchorPages, int order) {

    public CompiledEntry {
        pages = Collections.unmodifiableList(pages);
        anchorPages = Collections.unmodifiableMap(anchorPages);
    }

    public CompiledEntry withPages(List<CompiledPage> newPages) {
        return new CompiledEntry(id, name, title, subtitle, category, newPages, anchorPages, order);
    }
}
