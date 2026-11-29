package com.immersiveconvergence.core.integration.immersiveengineering.manual;

import com.immersiveconvergence.core.manual.compile.CompiledEntry;

import blusunrize.lib.manual.ManualEntry;
import blusunrize.lib.manual.Tree;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class IEManualNames {
    private static final Map<String, ResourceLocation> LOCATIONS = new HashMap<>();
    private static final Map<String, CompiledEntry> ENTRIES = new HashMap<>();
    private static final Map<String, String> IDS_BY_NAME = new HashMap<>();
    private static final List<Tree.InnerNode<ResourceLocation, ManualEntry>> ADDED_NODES = new ArrayList<>();
    private static final List<ManualEntry> ADDED = new ArrayList<>();

    private IEManualNames() {}

    public static void record(CompiledEntry entry) {
        String id = entry.id();
        int colon = id.indexOf(':');
        String namespace = (colon < 0 ? "immersiveconvergence" : id.substring(0, colon)).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
        String path = id.substring(colon + 1).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_./-]", "_");
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(namespace, path);
        for (int suffix = 2; LOCATIONS.containsValue(location); suffix++) { location = ResourceLocation.fromNamespaceAndPath(namespace, path + "_" + suffix); }
        LOCATIONS.put(id, location);
        ENTRIES.put(id, entry);
        IDS_BY_NAME.put(entry.name().toLowerCase(Locale.ROOT), id);
    }

    public static void added(Tree.InnerNode<ResourceLocation, ManualEntry> node, ManualEntry entry) {
        ADDED_NODES.add(node);
        ADDED.add(entry);
    }

    public static void retire() {
        for (int i = 0; i < ADDED.size(); i++) { ADDED_NODES.get(i).removeLeaf(ADDED.get(i)); }
        LOCATIONS.clear();
        ENTRIES.clear();
        IDS_BY_NAME.clear();
        ADDED_NODES.clear();
        ADDED.clear();
    }

    @Nullable public static ResourceLocation location(String id) { return LOCATIONS.get(id); }

    @Nullable public static ResourceLocation locationByName(String name) {
        String id = IDS_BY_NAME.get(name.toLowerCase(Locale.ROOT));
        return id == null ? null : LOCATIONS.get(id);
    }

    public static boolean hasName(String name) { return IDS_BY_NAME.containsKey(name.toLowerCase(Locale.ROOT)); }

    public static int page(String id, @Nullable String anchor) {
        CompiledEntry entry = ENTRIES.get(id);
        if (entry == null) { return -1; }
        Integer page = anchor == null || anchor.isEmpty() ? null : entry.anchorPages().get(anchor);
        return page == null ? 0 : page;
    }
}
