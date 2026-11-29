package com.immersiveconvergence.api.manual;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public final class ICManualTokens {
    private static final Map<String, Function<String, Object>> configGetters = new LinkedHashMap<>();

    private ICManualTokens() {
    }

    public static void registerConfigGetter(String modId, Function<String, Object> getter) { configGetters.put(modId, getter); }

    public static Object configValue(String key) {
        for (Function<String, Object> getter : configGetters.values()) {
            Object value = getter.apply(key);
            if (value != null) { return value; }
        }
        return null;
    }
}
