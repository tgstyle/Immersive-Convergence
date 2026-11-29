package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.api.manual.ICBook;
import com.immersiveconvergence.api.manual.ICManualEntry;
import com.immersiveconvergence.api.manual.ICManualEvents;
import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.manual.ICManualWidgetType;
import com.immersiveconvergence.api.manual.client.ICRecipeRenderer;
import com.immersiveconvergence.core.manual.format.ManualSpan;
import com.immersiveconvergence.core.manual.format.WidgetSyntax;
import com.immersiveconvergence.core.manual.layout.BoxLayout;
import com.immersiveconvergence.core.manual.layout.DefaultLayout;
import com.immersiveconvergence.core.manual.layout.FontMetrics;
import com.immersiveconvergence.core.manual.layout.ImageLayout;
import com.immersiveconvergence.core.manual.layout.TableLayout;
import com.immersiveconvergence.core.manual.layout.WidgetSizer;
import com.immersiveconvergence.core.manual.validate.ValidationContext;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ManualRegistry {
    private static final ManualRegistry INSTANCE = new ManualRegistry();
    private static final Set<String> BUILT_IN_WIDGETS = new HashSet<>(Arrays.asList("multiblock", "image", "recipe", "box", "table", "item"));
    private static final Set<String> BUILT_IN_RECIPE_TYPES = new HashSet<>(Arrays.asList("crafting", "smelting", "machine"));
    private static final int RECIPE_HEIGHT = 64;
    private static final int RECIPE_SMALL_HEIGHT = 34;
    private static final int ITEM_HEIGHT = 18;

    private final Map<String, ICBook> books = new LinkedHashMap<>();
    private final Map<String, List<ICManualEntry>> entries = new LinkedHashMap<>();
    private final Map<String, ICManualWidgetType> widgetTypes = new LinkedHashMap<>();
    private final List<ICRecipeRenderer> recipeRenderers = new ArrayList<>();
    private final Map<String, ICManualMultiblock> multiblocks = new LinkedHashMap<>();
    private final Map<String, LoadedBook> loadedBooks = new LinkedHashMap<>();
    private final Set<String> dirty = new HashSet<>();
    private boolean reloaded;
    private Consumer<ManualRegistry> loaderHook;
    private ManualOpener opener;

    private ManualRegistry() {
    }

    public static ManualRegistry get() { return INSTANCE; }

    public synchronized void loaderHook(@Nullable Consumer<ManualRegistry> loaderHook) { this.loaderHook = loaderHook; }

    public synchronized void opener(@Nullable ManualOpener opener) { this.opener = opener; }

    @Nullable public synchronized ManualOpener opener() { return opener; }

    public synchronized void loaded(String bookId, LoadedBook book) { loadedBooks.put(bookId, book); }

    @Nullable public synchronized LoadedBook loaded(String bookId) { return loadedBooks.get(bookId); }

    public synchronized void registerBook(ICBook book) {
        if (books.containsKey(book.id())) { throw new IllegalStateException("Manual book " + book.id() + " is already registered"); }
        books.put(book.id(), book);
        entries.put(book.id(), new ArrayList<>());
        markDirty(book.id());
    }

    public synchronized void registerEntry(String bookId, ICManualEntry entry) {
        List<ICManualEntry> list = entries.get(bookId);
        if (list == null) { throw new IllegalArgumentException("Manual book " + bookId + " is not registered"); }
        list.add(entry);
        markDirty(bookId);
    }

    public synchronized void registerWidgetType(ICManualWidgetType type) {
        widgetTypes.put(type.id(), type);
        markAllDirty();
    }

    public synchronized void registerRecipeRenderer(ICRecipeRenderer renderer) {
        recipeRenderers.add(renderer);
        markAllDirty();
    }

    public synchronized void registerMultiblock(String id, ICManualMultiblock multiblock) {
        multiblocks.put(id, multiblock);
        markAllDirty();
    }

    @Nullable public synchronized ICBook book(String id) { return books.get(id); }

    public synchronized Collection<ICBook> books() { return Collections.unmodifiableList(new ArrayList<>(books.values())); }

    public synchronized List<ICManualEntry> codeEntries(String bookId) {
        List<ICManualEntry> list = entries.get(bookId);
        return list == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(list));
    }

    @Nullable public synchronized ICManualWidgetType widgetType(String id) { return widgetTypes.get(id); }

    @Nullable public synchronized ICManualMultiblock multiblock(String id) { return multiblocks.get(id); }

    public WidgetSizer sizer(FontMetrics metrics, Function<ManualSpan, String> display) { return (syntax, body) -> sizeOf(syntax, body, metrics, display); }

    public ValidationContext validationContext() { return new Context(); }

    public void reload() {
        Consumer<ManualRegistry> hook;
        synchronized (this) {
            hook = loaderHook;
        }
        if (hook != null) { hook.accept(this); }
        synchronized (this) {
            dirty.clear();
            reloaded = true;
        }
        ICManualEvents.fireReload();
    }

    public synchronized boolean dirty(String bookId) { return dirty.contains(bookId); }

    private void markDirty(String bookId) {
        if (reloaded) { dirty.add(bookId); }
    }

    private void markAllDirty() {
        if (reloaded) { dirty.addAll(books.keySet()); }
    }

    private synchronized int sizeOf(WidgetSyntax syntax, List<String> body, FontMetrics metrics, Function<ManualSpan, String> display) {
        switch (syntax.typeId()) {
            case "multiblock":
                return syntax.flag("wide") ? WidgetSizer.SPREAD : WidgetSizer.FULL_PAGE;
            case "recipe":
                return recipeHeight(syntax);
            case "image":
                return ImageLayout.of(syntax, "immersiveconvergence", metrics).height();
            case "box":
                return BoxLayout.of(syntax, body, metrics, display).height();
            case "table":
                return TableLayout.of(syntax, body, metrics, display).height();
            case "item":
                return ITEM_HEIGHT;
            default:
                ICManualWidgetType type = widgetTypes.get(syntax.typeId());
                return type == null || BUILT_IN_WIDGETS.contains(syntax.typeId()) ? WidgetSizer.FULL_PAGE : customHeight(type, syntax, body, metrics);
        }
    }

    @Nullable public synchronized ICRecipeRenderer recipeRenderer(String recipeId) {
        for (ICRecipeRenderer renderer : recipeRenderers) {
            if (renderer.matches(recipeId)) { return renderer; }
        }
        return null;
    }

    public static int recipeHeightOf(WidgetSyntax syntax) { return INSTANCE.recipeHeight(syntax); }

    private int recipeHeight(WidgetSyntax syntax) {
        List<String> args = syntax.positional();
        if (args.size() > 1) {
            ICRecipeRenderer renderer = recipeRenderer(args.get(1));
            if (renderer != null) { return renderer.size(); }
        }
        return "small".equals(syntax.option("size")) ? RECIPE_SMALL_HEIGHT : RECIPE_HEIGHT;
    }

    private int customHeight(ICManualWidgetType type, WidgetSyntax syntax, List<String> body, FontMetrics metrics) {
        int height;
        try {
            height = type.parse(syntax.rawArgs(), body).height(new DefaultLayout(metrics));
        } catch (RuntimeException e) {
            return WidgetSizer.FULL_PAGE;
        }
        return height < WidgetSizer.SPREAD ? WidgetSizer.FULL_PAGE : height;
    }

    private final class Context implements ValidationContext {
        @Override public boolean entryMissing(String entryId) { return false; }

        @Override public boolean categoryExists(String id) { return true; }

        @Override public boolean widgetTypeKnown(String typeId) {
            synchronized (ManualRegistry.this) {
                return BUILT_IN_WIDGETS.contains(typeId) || widgetTypes.containsKey(typeId);
            }
        }

        @Override public boolean recipeTypeKnown(String type) { return BUILT_IN_RECIPE_TYPES.contains(type); }

        @Override public boolean imageExists(String path) { return true; }

        @Override public boolean configKeyKnown(String key) { return true; }

        @Override public boolean multiblockKnown(String id) {
            synchronized (ManualRegistry.this) {
                return multiblocks.containsKey(id);
            }
        }

        @Override public boolean itemKnown(String id) { return true; }

        @Override public boolean keyKnown(String name) { return true; }

        @Override public Set<String> anchorsOf(String entryId) { return Collections.emptySet(); }
    }
}
