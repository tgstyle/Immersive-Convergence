package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.core.manual.format.ManualDocument;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.layout.FontMetrics;
import com.immersiveconvergence.core.manual.layout.ManualPaginator;
import com.immersiveconvergence.core.manual.layout.PaginatedEntry;
import com.immersiveconvergence.core.manual.layout.WidgetSizer;
import com.immersiveconvergence.core.manual.validate.ManualValidator;
import com.immersiveconvergence.core.manual.validate.ValidationIssue;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

public final class LoadedEntry {
    private static final String FALLBACK = "en_us";
    private final String id;
    private final Map<String, ManualDocument> documents;
    private final ManualDocument document;
    private final Set<Long> deadLinks;
    private final boolean stale;
    private final BooleanSupplier enabled;
    private final FontMetrics metrics;
    private final WidgetSizer sizer;
    private final boolean hasSeeAlso;
    private final Function<ManualSpan, String> display;
    private final boolean code;
    private int seeRowLines;
    private PaginatedEntry pages;

    LoadedEntry(String id, Map<String, ManualDocument> documents, String language, List<ValidationIssue> issues, boolean stale, BooleanSupplier enabled, FontMetrics metrics, WidgetSizer sizer, boolean hasSeeAlso, Function<ManualSpan, String> display, boolean code) {
        this.id = id;
        this.documents = Collections.unmodifiableMap(new HashMap<>(documents));
        this.document = this.documents.get(this.documents.containsKey(language) ? language : FALLBACK);
        this.deadLinks = ManualValidator.deadLinks(issues);
        this.stale = stale;
        this.enabled = enabled;
        this.metrics = metrics;
        this.sizer = sizer;
        this.hasSeeAlso = hasSeeAlso;
        this.display = display;
        this.code = code;
    }

    public String id() { return id; }

    public ManualDocument document(String lang) {
        ManualDocument found = documents.get(lang);
        return found != null ? found : documents.get(FALLBACK);
    }

    public ManualDocument document() { return document; }

    public PaginatedEntry pages() {
        if (pages == null) { pages = ManualPaginator.paginate(document, metrics, sizer, hasSeeAlso, seeRowLines, display); }
        return pages;
    }

    void seeRowLines(int lines) { this.seeRowLines = lines; }

    public Set<Long> deadLinks() { return deadLinks; }

    public boolean stale() { return stale; }

    public boolean enabled() { return enabled.getAsBoolean(); }

    public boolean code() { return code; }

    public String categoryId() { return document.frontMatter().category(); }

    public int order() { return document.frontMatter().order(); }
}
