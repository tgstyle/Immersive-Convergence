package com.immersiveconvergence.core.manual.nav;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class BookmarkStore {
    public static final int MAX = 10;

    public static final class Bookmark {
        public final String entryId;
        public final String anchor;

        private Bookmark(String entryId, String anchor) {
            this.entryId = entryId;
            this.anchor = anchor;
        }
    }

    private final Path file;
    private final List<Bookmark> items = new ArrayList<>();

    public BookmarkStore(Path file) {
        this.file = file;
    }

    public void load() {
        items.clear();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            JsonElement root = new JsonParser().parse(reader);
            if (!root.isJsonObject() || !root.getAsJsonObject().has("bookmarks")) { return; }
            for (JsonElement element : root.getAsJsonObject().getAsJsonArray("bookmarks")) {
                JsonObject object = element.getAsJsonObject();
                String entry = object.get("entry").getAsString();
                JsonElement anchor = object.get("anchor");
                String anchorText = anchor == null || anchor.isJsonNull() ? null : anchor.getAsString();
                if (items.size() < MAX && indexOf(entry, anchorText) < 0) {
                    items.add(new Bookmark(entry, anchorText));
                }
            }
        } catch (IOException | RuntimeException e) {
            items.clear();
        }
    }

    public void save() {
        JsonArray array = new JsonArray();
        for (Bookmark bookmark : items) {
            JsonObject object = new JsonObject();
            object.addProperty("entry", bookmark.entryId);
            object.addProperty("anchor", bookmark.anchor);
            array.add(object);
        }
        JsonObject root = new JsonObject();
        root.add("bookmarks", array);
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) { Files.createDirectories(parent); }
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                new Gson().toJson(root, writer);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public List<Bookmark> all() { return Collections.unmodifiableList(new ArrayList<>(items)); }

    public boolean add(String entryId, String anchor) {
        if (full() || indexOf(entryId, anchor) >= 0) { return false; }
        items.add(new Bookmark(entryId, anchor));
        return true;
    }

    public void remove(int index) {
        if (index >= 0 && index < items.size()) { items.remove(index); }
    }

    public int indexOf(String entryId, String anchor) {
        for (int i = 0; i < items.size(); i++) {
            Bookmark bookmark = items.get(i);
            if (Objects.equals(bookmark.entryId, entryId) && Objects.equals(bookmark.anchor, anchor)) {
                return i;
            }
        }
        return -1;
    }

    public boolean full() {
        return items.size() >= MAX;
    }
}
