package com.immersiveconvergence.core.manual.format;

import java.util.LinkedHashMap;
import java.util.Map;

public final class TranslationMerger {
    private static final String CONFIG_PREFIX = "config:";

    private TranslationMerger() {
    }

    public static ManualDocument merge(ManualDocument source, ManualDocument translation) {
        FrontMatter sourceMeta = source.frontMatter();
        FrontMatter translationMeta = translation.frontMatter();
        Map<String, String> values = new LinkedHashMap<>();
        put(values, "title", firstPresent(translationMeta.title(), sourceMeta.title()));
        put(values, "subtitle", firstPresent(translationMeta.subtitle(), sourceMeta.subtitle()));
        put(values, "category", sourceMeta.category());
        put(values, "order", String.valueOf(sourceMeta.order()));
        put(values, "icon", sourceMeta.icon());
        put(values, "enabled", sourceMeta.enabledConfigKey() == null ? null : CONFIG_PREFIX + sourceMeta.enabledConfigKey());
        put(values, "hash", translationMeta.sourceHash());
        FrontMatter merged = new FrontMatter(values, sourceMeta.order(), sourceMeta.see());
        return new ManualDocument(merged, translation.blocks());
    }

    private static String firstPresent(String translated, String fallback) {
        if (translated == null || translated.trim().isEmpty()) { return fallback; }
        return translated;
    }

    private static void put(Map<String, String> values, String key, String value) {
        if (value != null) { values.put(key, value); }
    }
}
