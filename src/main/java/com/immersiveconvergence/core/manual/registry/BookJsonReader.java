package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.api.manual.ICManualCategory;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class BookJsonReader {
    private static final int DEFAULT_ORDER = 1000;

    private BookJsonReader() {
    }

    static List<ICManualCategory> readCategories(InputStream stream) {
        return read(stream, root -> {
            List<ICManualCategory> categories = new ArrayList<>();
            for (JsonElement element : root.getAsJsonArray()) {
                categories.add(categoryOf(element.getAsJsonObject()));
            }
            return categories;
        });
    }

    private static <T> T read(InputStream stream, Function<JsonElement, T> mapper) {
        JsonElement root;
        try {
            root = new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8));
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("Malformed manual JSON: " + e.getMessage(), e);
        }
        try {
            return mapper.apply(root);
        } catch (IllegalStateException | UnsupportedOperationException e) {
            throw new IllegalArgumentException("Manual JSON has the wrong shape: " + e.getMessage(), e);
        }
    }

    private static ICManualCategory categoryOf(JsonObject object) {
        String id = optionalString(object, "id");
        if (id == null) { throw new IllegalArgumentException("Manual category has no 'id' key"); }
        JsonElement order = object.get("order");
        int value = order == null || order.isJsonNull() ? DEFAULT_ORDER : order.getAsInt();
        return new ICManualCategory(id, value, optionalString(object, "icon"));
    }

    private static String optionalString(JsonObject object, String key) {
        JsonElement element = object.get(key);
        return element == null || element.isJsonNull() ? null : element.getAsString();
    }
}
