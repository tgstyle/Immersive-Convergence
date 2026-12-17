package com.immersiveconvergence.core.manual.compile;

import com.immersiveconvergence.api.manual.ICBook;
import com.immersiveconvergence.api.manual.ICManual;
import com.immersiveconvergence.api.manual.ICManualCategory;
import com.immersiveconvergence.api.manual.ICManualEntry;
import com.immersiveconvergence.api.manual.ICManualPage;
import com.immersiveconvergence.core.manual.format.ManualDocument;
import com.immersiveconvergence.core.manual.registry.LoadedBook;
import com.immersiveconvergence.core.manual.registry.LoadedEntry;
import com.immersiveconvergence.core.util.ICLib;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class BookCompiler {

    private static final Pattern LINK = Pattern.compile("@\\{([^#|}]*)#([^|}]*)\\|([^}]*)}");
    private static final List<String> IE_CATEGORIES = Arrays.asList(ICManual.CAT_GENERAL, ICManual.CAT_CONSTRUCTION, ICManual.CAT_ENERGY, ICManual.CAT_MACHINES, ICManual.CAT_TOOLS);
    private static final String SEE_ALSO = "See also: ";
    private static final String USED_IN = "Used in: ";
    private static final String LINE_BREAK = "<br>";
    private static final String PARAGRAPH_BREAK = "<br><br>";
    private static final int PAGE_WIDTH = 120;
    private static final int LINE_STEP = 9;

    private static final class Item {

        private final String bookId;
        private final String entryId;
        private final String fullId;
        private final LoadedBook book;
        private final LoadedEntry loaded;
        private final ICManualEntry code;
        private String title;
        private String subtitle;
        private String name;
        private String category;

        private Item(String bookId, String entryId, LoadedBook book, LoadedEntry loaded, ICManualEntry code) {
            this.bookId = bookId;
            this.entryId = entryId;
            this.fullId = bookId + ":" + entryId;
            this.book = book;
            this.loaded = loaded;
            this.code = code;
        }
    }

    private final class Collector implements CompileEnv {

        @Override public int wrap(String ieText, int width) {
            return env.wrap(ieText, width);
        }

        @Override public int tableHeight(String[][] rows, String text) {
            return env.tableHeight(rows, text);
        }

        @Override public String itemName(String id) {
            return env.itemName(id);
        }

        @Override public boolean entryCompiled(String name) {
            return env.entryCompiled(name);
        }

        @Override public String config(String key, String format) {
            return env.config(key, format);
        }

        @Override public String keybind(String name) {
            return env.keybind(name);
        }

        @Override public Set<String> takenNames() {
            return env.takenNames();
        }

        @Override public String codeTitle(String id) {
            return env.codeTitle(id);
        }

        @Override public boolean ensureCategoryKey(String bookId, String rawCategory, String category) {
            return env.ensureCategoryKey(bookId, rawCategory, category);
        }

        @Override public void warn(String message) {
            env.warn(current + ": " + message);
        }
    }

    private final CompileEnv env;
    private final String lang;
    private final Collector collector = new Collector();
    private final PageSplitter splitter;
    private final Set<String> warnedCategories = new HashSet<>();
    private String current = "";

    public BookCompiler(CompileEnv env, String lang) {
        this.env = env;
        this.lang = lang;
        this.splitter = new PageSplitter(collector, new TextEmitter(collector));
    }

    public List<CompiledEntry> compile(Collection<ICBook> books, Function<String, LoadedBook> loaded, Function<String, List<ICManualEntry>> codeEntries) {
        List<Item> items = collect(books, loaded, codeEntries);
        name(items);
        Map<String, String> titles = new HashMap<>();
        for (Item item : items) { titles.put(item.fullId, item.title); }
        List<CompiledEntry> compiled = new ArrayList<>();
        Map<String, CompiledEntry> byId = new HashMap<>();
        for (Item item : items) {
            CompiledEntry entry = build(item, compiled.size(), titles);
            compiled.add(entry);
            byId.put(item.fullId, entry);
        }
        List<CompiledEntry> linked = new ArrayList<>();
        for (int i = 0; i < compiled.size(); i++) { linked.add(link(compiled.get(i), items.get(i), byId)); }
        return linked;
    }

    private List<Item> collect(Collection<ICBook> books, Function<String, LoadedBook> loaded, Function<String, List<ICManualEntry>> codeEntries) {
        List<Item> items = new ArrayList<>();
        for (ICBook book : books) {
            LoadedBook loadedBook = loaded.apply(book.id());
            if (loadedBook != null) {
                for (ICManualCategory category : loadedBook.categories()) {
                    for (LoadedEntry entry : loadedBook.entriesOf(category.id())) {
                        if (entry.enabled() && !entry.code()) { items.add(new Item(book.id(), entry.id(), loadedBook, entry, null)); }
                    }
                }
            }
            for (ICManualEntry entry : codeEntries.apply(book.id())) {
                if (entry.enabled().getAsBoolean()) { items.add(new Item(book.id(), entry.id(), loadedBook, null, entry)); }
            }
        }
        return items;
    }

    private void name(List<Item> items) {
        Set<String> taken = new HashSet<>();
        for (String name : env.takenNames()) { taken.add(name.toLowerCase(Locale.ROOT)); }
        for (Item item : items) {
            String title = item.loaded != null ? item.loaded.document(lang).frontMatter().title() : env.codeTitle(item.entryId);
            item.title = title == null || title.isEmpty() ? item.entryId : title;
            item.subtitle = item.loaded != null ? item.loaded.document(lang).frontMatter().subtitle() : null;
            String base = TextEmitter.sanitizeName(item.title);
            if (base.isEmpty()) { base = TextEmitter.sanitizeName(item.entryId); }
            String candidate = base;
            for (int suffix = 2; !taken.add(candidate.toLowerCase(Locale.ROOT)); suffix++) { candidate = base + " " + suffix; }
            item.name = candidate;
        }
    }

    private static String category(String raw) {
        if (raw == null) { return ""; }
        int colon = raw.indexOf(':');
        if (colon < 0) { return raw; }
        String namespace = raw.substring(0, colon);
        String path = raw.substring(colon + 1).replace('/', '_');
        return namespace.equals(ICLib.MODID) && IE_CATEGORIES.contains(path) ? path : raw;
    }

    private CompiledEntry build(Item item, int order, Map<String, String> titles) {
        current = item.fullId;
        List<CompiledPage> pages = new ArrayList<>();
        Map<String, Integer> anchors = new HashMap<>();
        String rawCategory;
        if (item.loaded != null) {
            ManualDocument document = item.loaded.document(lang);
            rawCategory = document.frontMatter().category();
            item.category = category(rawCategory);
            PageSplitter.Result result = splitter.split(document.blocks());
            pages.addAll(result.pages());
            anchors.putAll(result.anchorPages());
            trailer(pages, item, document, titles);
        }
        else {
            rawCategory = item.code.category();
            item.category = category(rawCategory);
            for (ICManualPage page : item.code.pages()) { pages.add(CompiledPage.code(page.key() == null ? "" : page.key(), page.arguments(), page)); }
        }
        if (!env.ensureCategoryKey(item.bookId, rawCategory, item.category) && warnedCategories.add(item.category)) { collector.warn("category " + item.category + " has no lang key"); }
        return new CompiledEntry(item.fullId, item.name, item.title, item.subtitle, item.category, pages, anchors, order);
    }

    private void trailer(List<CompiledPage> pages, Item item, ManualDocument document, Map<String, String> titles) {
        String see = placeholders(item, document.frontMatter().see(), titles);
        String used = placeholders(item, item.book.usedIn(item.entryId), titles);
        List<String> lines = new ArrayList<>();
        if (!see.isEmpty()) { lines.add(SEE_ALSO + see); }
        if (!used.isEmpty()) { lines.add(USED_IN + used); }
        if (lines.isEmpty()) { return; }
        String text = String.join(LINE_BREAK, lines);
        int last = pages.size() - 1;
        if (last >= 0 && pages.get(last).kind() == CompiledPage.Kind.TEXT) {
            String joined = pages.get(last).text() + PARAGRAPH_BREAK + text;
            if (collector.wrap(joined, PAGE_WIDTH) * LINE_STEP <= PageSplitter.BODY_HEIGHT) {
                pages.set(last, pages.get(last).withText(joined));
                return;
            }
        }
        pages.add(CompiledPage.text(text));
    }

    private static String placeholders(Item item, List<String> ids, Map<String, String> titles) {
        List<String> parts = new ArrayList<>();
        for (String id : ids) {
            String label = titles.get(qualify(item.bookId, id));
            parts.add("@{" + id + "#|" + TextEmitter.sanitizeLabel(label == null ? id : label) + "}");
        }
        return String.join(", ", parts);
    }

    private static String qualify(String bookId, String id) {
        return id.indexOf(':') >= 0 ? id : bookId + ":" + id;
    }

    private CompiledEntry link(CompiledEntry entry, Item item, Map<String, CompiledEntry> byId) {
        List<CompiledPage> pages = new ArrayList<>();
        for (CompiledPage page : entry.pages()) { pages.add(page.withText(resolve(page.text(), item, byId))); }
        return entry.withPages(pages);
    }

    private static String resolve(String text, Item item, Map<String, CompiledEntry> byId) {
        Matcher matcher = LINK.matcher(text);
        StringBuilder out = new StringBuilder();
        int from = 0;
        while (matcher.find()) {
            out.append(text, from, matcher.start());
            from = matcher.end();
            String target = matcher.group(1).isEmpty() ? item.fullId : qualify(item.bookId, matcher.group(1));
            CompiledEntry found = byId.get(target);
            if (found == null) { out.append(matcher.group(3)); }
            else {
                Integer page = found.anchorPages().get(matcher.group(2));
                out.append("<link;").append(found.name()).append(';').append(matcher.group(3)).append(';').append(page == null ? 0 : page).append('>');
            }
        }
        return out.append(text.substring(from)).toString();
    }
}
