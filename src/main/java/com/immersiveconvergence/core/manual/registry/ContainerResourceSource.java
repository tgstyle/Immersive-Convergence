package com.immersiveconvergence.core.manual.registry;

import com.immersiveconvergence.api.util.ICLogger;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class ContainerResourceSource implements ManualResourceSource {
    private static final String MANUAL_ROOT = "assets/%s/manual";

    @Override public List<String> list(String modId, String folder, String extension) {
        ModContainer container = Loader.instance().getIndexedModList().get(modId);
        if (container == null) { return Collections.emptyList(); }
        String manualRoot = String.format(MANUAL_ROOT, modId);
        try {
            File source = container.getSource();
            List<String> names;
            if (!source.isDirectory()) { names = listJar(source, manualRoot, folder, extension); }
            else if (new File(source, "assets").isDirectory()) { names = listTree(source.toPath().resolve(manualRoot).resolve(folder), folder, extension); }
            else { names = listClassPath(container, manualRoot, folder, extension); }
            Collections.sort(names);
            return names;
        } catch (IOException | URISyntaxException e) {
            ICLogger.error("Manual resources of " + modId + " under " + folder + " could not be listed: " + e);
            return Collections.emptyList();
        }
    }

    @Override public InputStream open(String modId, String path) {
        ModContainer container = Loader.instance().getIndexedModList().get(modId);
        if (container == null || container.getMod() == null) { return null; }
        return container.getMod().getClass().getResourceAsStream("/" + String.format(MANUAL_ROOT, modId) + "/" + path);
    }

    @Override public List<String> namespaces() { return new ArrayList<>(Loader.instance().getIndexedModList().keySet()); }

    private static List<String> listClassPath(ModContainer container, String manualRoot, String folder, String extension) throws IOException, URISyntaxException {
        URL url = container.getMod().getClass().getClassLoader().getResource(manualRoot + "/" + folder);
        if (url == null || !"file".equals(url.getProtocol())) { return new ArrayList<>(); }
        return listTree(Paths.get(url.toURI()), folder, extension);
    }

    private static List<String> listTree(Path root, String folder, String extension) throws IOException {
        if (!Files.isDirectory(root)) { return new ArrayList<>(); }
        try (Stream<Path> walk = Files.walk(root)) {
            return walk.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(extension))
                    .map(path -> folder + "/" + root.relativize(path).toString().replace('\\', '/'))
                    .collect(Collectors.toList());
        }
    }

    private static List<String> listJar(File source, String manualRoot, String folder, String extension) throws IOException {
        String prefix = manualRoot + "/" + folder + "/";
        List<String> names = new ArrayList<>();
        try (ZipFile zip = new ZipFile(source)) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                if (!entry.isDirectory() && name.startsWith(prefix) && name.endsWith(extension)) { names.add(name.substring(manualRoot.length() + 1)); }
            }
        }
        return names;
    }
}
