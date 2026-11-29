package com.immersiveconvergence.core.manual.registry;

import java.util.HashMap;
import java.util.Map;

public final class CodeCategories {
    private static final int NEW_CATEGORY_WEIGHT = 100;
    private static final Map<String, Integer> WEIGHTS = new HashMap<>();

    static {
        WEIGHTS.put("general", 0);
        WEIGHTS.put("construction", 20);
        WEIGHTS.put("energy", 30);
        WEIGHTS.put("tools", 40);
        WEIGHTS.put("machines", 50);
    }

    private CodeCategories() {}

    public static String qualify(String bookId, String raw) { return raw.indexOf(':') >= 0 ? raw : bookId + ":" + raw; }

    public static int weight(String raw) { return WEIGHTS.getOrDefault(raw.indexOf(':') >= 0 ? raw.substring(raw.indexOf(':') + 1) : raw, NEW_CATEGORY_WEIGHT); }
}
