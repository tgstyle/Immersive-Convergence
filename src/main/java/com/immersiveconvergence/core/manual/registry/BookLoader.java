package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.manual.ICBook;
import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.api.manual.ICManualTokens;
import com.immersiveconvergence.core.manual.format.FrontMatter;
import com.immersiveconvergence.core.manual.format.ManualDocument;
import com.immersiveconvergence.core.manual.format.ManualParser;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.TranslationMerger;
import com.immersiveconvergence.core.manual.layout.FontMetrics;
import com.immersiveconvergence.core.manual.layout.WidgetSizer;
import com.immersiveconvergence.core.manual.validate.ManualValidator;
import com.immersiveconvergence.core.manual.validate.StaleCheck;
import com.immersiveconvergence.core.manual.validate.ValidationContext;
import com.immersiveconvergence.core.manual.validate.ValidationIssue;
import com.immersiveconvergence.core.manual.validate.ValidationIssue.Severity;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;

public final class BookLoader {
    private static final String SOURCE_LANGUAGE = "en_us";
    private static final String EXTENSION = ".txt";
    private static final String CATEGORIES_FILE = "categories.json";

    private BookLoader() {
    }

    public static LoadedBook load(ICBook book, ManualResourceSource source, String language, ValidationContext ctx, Consumer<ValidationIssue> log, FontMetrics metrics, WidgetSizer sizer, Function<ManualSpan, String> display, CodeContent code) {
        String modId = book.id();
        Map<String, ICManualCategory> byId = new LinkedHashMap<>();
        Map<String, ManualDocument> sources = new LinkedHashMap<>();
        Map<String, String[]> origins = new HashMap<>();
        for (String namespace : namespaces(modId, source)) {
            for (ICManualCategory category : readCategories(namespace, source, log)) { byId.putIfAbsent(category.id(), category); }
            for (Map.Entry<String, ManualDocument> found : parseSources(namespace, source, log).entrySet()) {
                String id = namespace.equals(modId) ? found.getKey() : namespace + "/" + found.getKey();
                sources.put(id, found.getValue());
                origins.put(id, new String[] {namespace, found.getKey()});
            }
        }
        for (ICManualCategory category : code.categories()) { byId.putIfAbsent(category.id(), category); }
        sources.putAll(code.documents());
        List<ICManualCategory> categories = new ArrayList<>(byId.values());
        ValidationContext context = new LoadContext(ctx, sources, byId.keySet());
        List<LoadedEntry> entries = new ArrayList<>();
        for (Map.Entry<String, ManualDocument> found : sources.entrySet()) { entries.add(loadEntry(source, language, context, log, metrics, sizer, display, found.getKey(), origins.get(found.getKey()), found.getValue())); }
        return new LoadedBook(book, categories, entries);
    }

    private static List<String> namespaces(String modId, ManualResourceSource source) {
        if (!ImmersiveConvergence.MODID.equals(modId)) { return Collections.singletonList(modId); }
        List<String> counted = new ArrayList<>();
        for (String namespace : source.namespaces()) {
            if (namespace.equals(modId) || (shipsCategories(namespace, source) && ManualRegistry.get().book(namespace) == null)) { counted.add(namespace); }
        }
        return counted;
    }

    private static boolean shipsCategories(String namespace, ManualResourceSource source) {
        try (InputStream stream = source.open(namespace, CATEGORIES_FILE)) {
            return stream != null;
        } catch (IOException e) {
            return false;
        }
    }

    private static LoadedEntry loadEntry(ManualResourceSource source, String language, ValidationContext context, Consumer<ValidationIssue> log, FontMetrics metrics, WidgetSizer sizer, Function<ManualSpan, String> display, String id, String[] origin, ManualDocument base) {
        Map<String, ManualDocument> documents = new LinkedHashMap<>();
        documents.put(SOURCE_LANGUAGE, base);
        List<ValidationIssue> issues = new ArrayList<>(ManualValidator.validate(id, SOURCE_LANGUAGE, base, context));
        boolean stale = false;
        if (origin != null && !SOURCE_LANGUAGE.equals(language)) {
            ManualDocument translation = parse(origin[0], source, language, origin[1], log);
            if (translation != null) {
                ManualDocument merged = TranslationMerger.merge(base, translation);
                documents.put(language, merged);
                stale = StaleCheck.isStale(translation, base);
                issues.addAll(ManualValidator.validate(id, language, merged, context));
            }
        }
        issues.forEach(log);
        FrontMatter meta = base.frontMatter();
        return new LoadedEntry(id, documents, language, issues, stale, enabled(meta.enabledConfigKey()), metrics, sizer, !meta.see().isEmpty(), display, origin == null);
    }

    private static BooleanSupplier enabled(String key) {
        if (key == null) { return () -> true; }
        return () -> {
            Object value = ICManualTokens.configValue(key);
            return !(value instanceof Boolean) || (Boolean) value;
        };
    }

    private static List<ICManualCategory> readCategories(String modId, ManualResourceSource source, Consumer<ValidationIssue> log) {
        try (InputStream stream = source.open(modId, CATEGORIES_FILE)) {
            if (stream == null) { return Collections.emptyList(); }
            return BookJsonReader.readCategories(stream);
        } catch (IOException | IllegalArgumentException e) {
            log.accept(new ValidationIssue(Severity.ERROR, CATEGORIES_FILE, SOURCE_LANGUAGE, -1, -1, e.getMessage()));
            return Collections.emptyList();
        }
    }

    private static Map<String, ManualDocument> parseSources(String modId, ManualResourceSource source, Consumer<ValidationIssue> log) {
        Map<String, ManualDocument> sources = new LinkedHashMap<>();
        for (String path : source.list(modId, SOURCE_LANGUAGE, EXTENSION)) {
            String id = idOf(path);
            ManualDocument document = parse(modId, source, SOURCE_LANGUAGE, id, log);
            if (document != null) { sources.put(id, document); }
        }
        return sources;
    }

    private static ManualDocument parse(String modId, ManualResourceSource source, String language, String id, Consumer<ValidationIssue> log) {
        String text;
        try (InputStream stream = source.open(modId, language + "/" + id + EXTENSION)) {
            if (stream == null) { return null; }
            text = read(stream);
        } catch (IOException e) {
            log.accept(new ValidationIssue(Severity.ERROR, id, language, -1, -1, "Could not read the entry: " + e.getMessage()));
            return null;
        }
        try {
            return ManualParser.parse(text);
        } catch (ManualParser.ManualFormatException e) {
            log.accept(new ValidationIssue(Severity.ERROR, id, language, -1, -1, e.getMessage()));
            return null;
        }
    }

    private static String idOf(String path) {
        String name = path.substring(path.lastIndexOf('/') + 1);
        return name.endsWith(EXTENSION) ? name.substring(0, name.length() - EXTENSION.length()) : name;
    }

    private static String read(InputStream stream) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int count;
        while ((count = stream.read(buffer)) != -1) { bytes.write(buffer, 0, count); }
        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }

    private static final class LoadContext implements ValidationContext {
        private final ValidationContext delegate;
        private final Map<String, ManualDocument> sources;
        private final Set<String> categoryIds;

        private LoadContext(ValidationContext delegate, Map<String, ManualDocument> sources, Set<String> categoryIds) {
            this.delegate = delegate;
            this.sources = sources;
            this.categoryIds = categoryIds;
        }

        @Override public boolean entryMissing(String entryId) { return !sources.containsKey(entryId); }

        @Override public boolean categoryExists(String id) { return categoryIds.contains(id); }

        @Override public boolean widgetTypeKnown(String typeId) { return delegate.widgetTypeKnown(typeId); }

        @Override public boolean recipeTypeKnown(String type) { return delegate.recipeTypeKnown(type); }

        @Override public boolean imageExists(String path) { return delegate.imageExists(path); }

        @Override public boolean configKeyKnown(String key) { return delegate.configKeyKnown(key); }

        @Override public boolean multiblockKnown(String id) { return delegate.multiblockKnown(id); }

        @Override public boolean itemKnown(String id) { return delegate.itemKnown(id); }

        @Override public boolean keyKnown(String name) { return delegate.keyKnown(name); }

        @Override public Set<String> anchorsOf(String entryId) {
            ManualDocument document = sources.get(entryId);
            return document == null ? Collections.emptySet() : document.anchors();
        }
    }
}
