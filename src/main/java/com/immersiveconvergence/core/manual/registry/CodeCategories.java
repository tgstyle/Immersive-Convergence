package com.immersiveconvergence.core.manual.registry;

import java.util.Map;

public final class CodeCategories {
    private static final int NEW_CATEGORY_WEIGHT = 100;
    private static final Map<String, Integer> WEIGHTS = Map.of("general", 0, "construction", 20, "energy", 30, "tools", 40, "machines", 50);

    private CodeCategories() {}

    public static String qualify(String bookId, String raw) { return raw.indexOf(':') >= 0 ? raw : bookId + ":" + raw; }

    public static boolean known(String raw) { return WEIGHTS.containsKey(raw); }

    public static int weight(String raw) { return WEIGHTS.getOrDefault(raw.indexOf(':') >= 0 ? raw.substring(raw.indexOf(':') + 1) : raw, NEW_CATEGORY_WEIGHT); }
}
