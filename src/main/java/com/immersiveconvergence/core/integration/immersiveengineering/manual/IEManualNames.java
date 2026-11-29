package com.immersiveconvergence.core.integration.immersiveengineering.manual;

import blusunrize.lib.manual.ManualInstance.ManualEntry;
import com.google.common.collect.ArrayListMultimap;
import com.immersiveconvergence.core.manual.compile.CompiledEntry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class IEManualNames {

    private static final Map<String, String> NAMES = new HashMap<>();
    private static final Map<String, CompiledEntry> ENTRIES = new HashMap<>();
    private static final List<ManualEntry> ADDED = new ArrayList<>();
    private static final List<String> ADDED_CATEGORIES = new ArrayList<>();
    private static final Set<String> OWN_NAMES = new HashSet<>();
    private static final Set<String> OWN_NAMES_VIEW = Collections.unmodifiableSet(OWN_NAMES);

    private IEManualNames() {
    }

    public static void record(CompiledEntry entry, ManualEntry added) {
        String lower = entry.name().toLowerCase(Locale.ROOT);
        NAMES.put(entry.id(), entry.name());
        ENTRIES.put(lower, entry);
        OWN_NAMES.add(lower);
        ADDED.add(added);
        ADDED_CATEGORIES.add(entry.category());
    }

    public static void retire(ArrayListMultimap<String, ManualEntry> contents) {
        for (int i = 0; i < ADDED.size(); i++) {
            contents.remove(ADDED_CATEGORIES.get(i), ADDED.get(i));
        }
        NAMES.clear();
        ENTRIES.clear();
        OWN_NAMES.clear();
        ADDED.clear();
        ADDED_CATEGORIES.clear();
    }

    public static String name(String id) {
        return NAMES.get(id);
    }

    public static CompiledEntry entry(String name) {
        return name == null ? null : ENTRIES.get(name.toLowerCase(Locale.ROOT));
    }

    public static int page(String id, String anchor) {
        String name = NAMES.get(id);
        if (name == null) {
            return -1;
        }
        CompiledEntry entry = entry(name);
        if (entry == null || anchor == null || anchor.isEmpty()) {
            return 0;
        }
        Integer page = entry.anchorPages().get(anchor);
        return page == null ? 0 : page;
    }

    public static Set<String> ownNames() {
        return OWN_NAMES_VIEW;
    }
}
