package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.core.util.ICLib;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class PackResourceSource implements ManualResourceSource {
    private static final String ROOT = "manual";
    private final ResourceManager manager;

    public PackResourceSource(ResourceManager manager) {
        this.manager = manager;
    }

    @Override public List<String> list(String modId, String folder, String extension) {
        List<String> names = new ArrayList<>();
        for (ResourceLocation found : manager.listResources(ROOT + "/" + folder, location -> location.getNamespace().equals(modId) && location.getPath().endsWith(extension)).keySet()) { names.add(found.getPath().substring(ROOT.length() + 1)); }
        Collections.sort(names);
        return names;
    }

    @Override public InputStream open(String modId, String path) {
        Optional<Resource> resource = manager.getResource(ResourceLocation.fromNamespaceAndPath(modId, ROOT + "/" + path));
        if (resource.isEmpty()) { return null; }
        try {
            return resource.get().open();
        } catch (IOException e) {
            ICLib.IC_LOGGER.error("Manual resource {}/{} could not be opened", modId, path, e);
            return null;
        }
    }

    @Override public List<String> namespaces() { return new ArrayList<>(manager.getNamespaces()); }
}
