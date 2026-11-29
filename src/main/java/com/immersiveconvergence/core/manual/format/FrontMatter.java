package com.immersiveconvergence.core.manual.format;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FrontMatter {
    private static final int DEFAULT_ORDER = 1000;
    private static final String CONFIG_PREFIX = "config:";
    private final Map<String, String> values;
    private final int order;
    private final List<String> see;

    FrontMatter(Map<String, String> values, int order, List<String> see) {
        this.values = values;
        this.order = order;
        this.see = see;
    }

    public static FrontMatter parse(List<String> lines) {
        Map<String, String> values = new LinkedHashMap<>();
        for (String line : lines) {
            if (line.trim().isEmpty()) { continue; }
            int colon = line.indexOf(':');
            if (colon <= 0) { throw new IllegalArgumentException("Front matter line is not key: value: " + line); }
            values.put(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
        }
        return new FrontMatter(values, parseOrder(values.get("order")), parseList(values.get("see")));
    }

    private static int parseOrder(String text) {
        if (text == null) { return DEFAULT_ORDER; }
        try { return Integer.parseInt(text); } catch (NumberFormatException e) { throw new IllegalArgumentException("Front matter order is not an integer: " + text, e); }
    }

    private static List<String> parseList(String text) {
        List<String> result = new ArrayList<>();
        if (text != null) {
            for (String part : text.split(",")) {
                String item = part.trim();
                if (!item.isEmpty()) { result.add(item); }
            }
        }
        return Collections.unmodifiableList(result);
    }

    public String title() {
        return values.get("title");
    }

    public String subtitle() {
        return values.get("subtitle");
    }

    public String category() {
        return values.get("category");
    }

    public int order() {
        return order;
    }

    public String icon() {
        return values.get("icon");
    }

    public String enabledConfigKey() {
        String enabled = values.get("enabled");
        if (enabled == null || !enabled.startsWith(CONFIG_PREFIX)) { return null; }
        return enabled.substring(CONFIG_PREFIX.length()).trim();
    }

    public List<String> see() {
        return see;
    }

    public String sourceHash() {
        return values.get("hash");
    }

    public boolean hasKey(String key) {
        return values.containsKey(key);
    }
}
