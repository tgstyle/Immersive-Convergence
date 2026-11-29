package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.api.manual.ICBook;
import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.core.manual.format.LinkTarget;
import com.immersiveconvergence.core.manual.format.ManualBlock;
import com.immersiveconvergence.core.manual.format.ManualDocument;
import com.immersiveconvergence.core.manual.format.ManualSpan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public final class LoadedBook {
    private static final String FALLBACK = "en_us";
    private static final Comparator<LoadedEntry> ENTRY_ORDER = Comparator.comparingInt(LoadedEntry::order).thenComparing(LoadedEntry::id);
    private static final Comparator<ICManualCategory> CATEGORY_ORDER = Comparator.comparingInt(ICManualCategory::order).thenComparing(ICManualCategory::id);
    private final ICBook book;
    private final List<ICManualCategory> categories;
    private final List<LoadedEntry> entries;
    private final Map<String, LoadedEntry> byId;
    private final Map<String, List<String>> usedIn;

    LoadedBook(ICBook book, List<ICManualCategory> categories, List<LoadedEntry> entries) {
        this.book = book;
        List<ICManualCategory> sortedCategories = new ArrayList<>(categories);
        sortedCategories.sort(CATEGORY_ORDER);
        this.categories = Collections.unmodifiableList(sortedCategories);
        this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
        Map<String, LoadedEntry> index = new LinkedHashMap<>();
        for (LoadedEntry entry : this.entries) { index.put(entry.id(), entry); }
        this.byId = Collections.unmodifiableMap(index);
        Map<String, Set<String>> sources = new HashMap<>();
        for (LoadedEntry entry : this.entries) {
            for (String target : referencedIds(entry)) {
                if (!target.equals(entry.id())) { sources.computeIfAbsent(target, key -> new TreeSet<>()).add(entry.id()); }
            }
        }
        Map<String, List<String>> used = new HashMap<>();
        for (Map.Entry<String, Set<String>> source : sources.entrySet()) { used.put(source.getKey(), Collections.unmodifiableList(new ArrayList<>(source.getValue()))); }
        this.usedIn = Collections.unmodifiableMap(used);
        for (LoadedEntry entry : this.entries) { entry.seeRowLines((seeAlso(entry.id()).isEmpty() ? 0 : 1) + (usedIn(entry.id()).isEmpty() ? 0 : 1)); }
    }

    private static List<String> referencedIds(LoadedEntry entry) {
        ManualDocument doc = entry.document(FALLBACK);
        List<String> ids = new ArrayList<>(doc.frontMatter().see());
        for (ManualBlock block : doc.blocks()) {
            if (block.kind() == ManualBlock.Kind.WIDGET) { continue; }
            for (ManualSpan span : block.spans()) {
                LinkTarget target = span.target();
                if (span.kind() == ManualSpan.Kind.LINK && target != null && !target.sameEntry() && target.entry() != null) { ids.add(target.entry()); }
            }
        }
        return ids;
    }

    public ICBook book() { return book; }

    public List<ICManualCategory> categories() { return categories; }

    public List<LoadedEntry> entries() { return entries; }

    public LoadedEntry entry(String id) { return byId.get(id); }

    public List<LoadedEntry> entriesOf(String categoryId) {
        return entries.stream()
                .filter(entry -> Objects.equals(entry.categoryId(), categoryId))
                .sorted(ENTRY_ORDER)
                .collect(Collectors.toList());
    }

    public List<String> seeAlso(String id) {
        LoadedEntry entry = byId.get(id);
        return entry == null ? Collections.emptyList() : entry.document().frontMatter().see();
    }

    public List<String> usedIn(String id) {
        List<String> ids = usedIn.get(id);
        return ids == null ? Collections.emptyList() : ids;
    }
}
